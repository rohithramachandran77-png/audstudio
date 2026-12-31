package com.audstudio.app.audio

import android.media.audiofx.BassBoost
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import android.os.Build
import com.audstudio.app.model.AudioSessionInfo
import com.audstudio.app.model.DspSettings
import com.audstudio.app.model.StudioPresets
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

/**
 * Manages system-wide Android audio effects for external music apps
 * (Spotify, YouTube Music, Apple Music, etc.) via audio session binding
 * and optional Legacy Global Mix (session 0).
 *
 * Uses DynamicsProcessing (API 28+) with 10-band PreEQ, 3-band MBC
 * tuned for upward micro-detail clarity, PostEQ air correction, and Limiter,
 * plus Virtualizer surround. Falls back cleanly to Equalizer + BassBoost +
 * Virtualizer + LoudnessEnhancer on devices that reject DynamicsProcessing.
 */
class SystemFxController {

    private class SessionBundle(
        val sessionId: Int,
        val packageName: String,
        var backend: String,
        var dynamics: DynamicsProcessing? = null,
        var eq: Equalizer? = null,
        var bass: BassBoost? = null,
        var virtualizer: Virtualizer? = null,
        var loudness: LoudnessEnhancer? = null,
        val timestampMs: Long = System.currentTimeMillis()
    ) {
        fun release() {
            runCatching { dynamics?.release() }
            runCatching { eq?.release() }
            runCatching { bass?.release() }
            runCatching { virtualizer?.release() }
            runCatching { loudness?.release() }
            dynamics = null; eq = null; bass = null; virtualizer = null; loudness = null
        }
    }

    private val bundles = ConcurrentHashMap<Int, SessionBundle>()
    @Volatile private var currentSettings = DspSettings()
    @Volatile var statusText: String = "STANDBY"
        private set
    @Volatile var activeBackend: String = if (Build.VERSION.SDK_INT >= 28) "DynamicsProcessing" else "Standard FX"
        private set
    @Volatile var lastPackage: String = "Waiting for music app…"
        private set

    fun getSessionsSnapshot(): List<AudioSessionInfo> =
        bundles.values.sortedByDescending { it.timestampMs }.map {
            AudioSessionInfo(
                packageName = it.packageName,
                sessionId = it.sessionId,
                engineBackend = it.backend,
                attached = true,
                timestampMs = it.timestampMs
            )
        }

    fun sessionCount(): Int = bundles.size

    @Synchronized
    fun attachSession(sessionId: Int, packageName: String) {
        if (!currentSettings.systemFxEnabled) return
        if (sessionId < 0) return
        if (bundles.containsKey(sessionId)) {
            applyToBundle(bundles[sessionId]!!, currentSettings)
            return
        }

        val bundle = createBundle(sessionId, packageName)
        if (bundle != null) {
            bundles[sessionId] = bundle
            applyToBundle(bundle, currentSettings)
            lastPackage = if (sessionId == 0) "Global Mix (Session 0)" else packageName
            activeBackend = bundle.backend
            statusText = if (currentSettings.masterEnabled) "ACTIVE" else "BYPASSED"
        } else {
            statusText = "UNSUPPORTED"
        }
    }

    @Synchronized
    fun detachSession(sessionId: Int) {
        bundles.remove(sessionId)?.release()
        if (bundles.isEmpty()) {
            statusText = if (currentSettings.systemFxEnabled) "LISTENING" else "OFF"
            lastPackage = "Waiting for music app…"
        }
    }

    @Synchronized
    fun applySettings(settings: DspSettings) {
        currentSettings = settings

        if (!settings.systemFxEnabled) {
            releaseAll()
            statusText = "OFF"
            return
        }

        // Manage legacy global mix (session 0)
        if (settings.legacyGlobalMix && !bundles.containsKey(0)) {
            attachSession(0, "Global Mix")
        } else if (!settings.legacyGlobalMix && bundles.containsKey(0)) {
            detachSession(0)
        }

        if (bundles.isEmpty()) {
            statusText = "LISTENING"
            return
        }

        bundles.values.forEach { applyToBundle(it, settings) }
        statusText = if (settings.masterEnabled) "ACTIVE" else "BYPASSED"
    }

    @Synchronized
    fun releaseAll() {
        bundles.values.forEach { it.release() }
        bundles.clear()
        statusText = "OFF"
    }

    private fun createBundle(sessionId: Int, packageName: String): SessionBundle? {
        // Attempt modern DynamicsProcessing pipeline first (API 28+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val dp = try {
                val cfg = DynamicsProcessing.Config.Builder(
                    DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                    2,
                    true, 10,   // PreEQ: 10 bands
                    true, 3,    // MBC: 3-band detail compressor
                    true, 10,   // PostEQ: 10-band air & correction EQ
                    true        // Limiter enabled
                ).build()
                DynamicsProcessing(Int.MAX_VALUE / 4, sessionId, cfg)
            } catch (_: Throwable) {
                null
            }
            if (dp != null) {
                val virt = runCatching { Virtualizer(0, sessionId) }.getOrNull()
                return SessionBundle(
                    sessionId = sessionId,
                    packageName = packageName,
                    backend = "DynamicsProcessing + M/S",
                    dynamics = dp,
                    virtualizer = virt
                )
            }
        }

        // Fallback to classic Android AudioEffect stack
        val eq = runCatching { Equalizer(0, sessionId) }.getOrNull()
        val bass = runCatching { BassBoost(0, sessionId) }.getOrNull()
        val virt = runCatching { Virtualizer(0, sessionId) }.getOrNull()
        val loud = runCatching { LoudnessEnhancer(sessionId) }.getOrNull()

        if (eq == null && bass == null && virt == null && loud == null) {
            return null
        }

        return SessionBundle(
            sessionId = sessionId,
            packageName = packageName,
            backend = "Standard AudioFX",
            eq = eq,
            bass = bass,
            virtualizer = virt,
            loudness = loud
        )
    }

    private fun applyToBundle(bundle: SessionBundle, settings: DspSettings) {
        val active = settings.masterEnabled && settings.systemFxEnabled
        val combinedDb = StudioPresets.combinedEqDb(settings)
        val effPreDb = StudioPresets.effectivePreAmpDb(settings)

        // Apply DynamicsProcessing (API 28+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            bundle.dynamics?.let { dp ->
                runCatching {
                    dp.enabled = active
                    if (active) {
                        dp.setInputGainAllChannelsTo(effPreDb)
                        val freqs = StudioPresets.EQ_FREQUENCIES_HZ

                        // PreEQ: mode + earbud correction
                        for (i in 0 until 10) {
                            val preBand = DynamicsProcessing.EqBand(true, freqs[i], combinedDb[i])
                            dp.setPreEqBandAllChannelsTo(i, preBand)
                        }

                        // MBC: 3-band dynamics tuned to lift quiet micro-instruments (v1.2 boosted specs)
                        val intensity = settings.masterIntensity.coerceIn(0.5f, 1.5f)
                        val reveal = (settings.revealDetail * intensity).coerceIn(0f, 1.4f)
                        val punch = (settings.bassPunch * intensity).coerceIn(0f, 1.4f)
                        val exciter = (settings.harmonicExciter * intensity).coerceIn(0f, 1.4f)
                        val mbcLow = DynamicsProcessing.MbcBand(
                            true, 220f,
                            8f, 115f,
                            2.0f, -20f,
                            6f, -55f, 1.0f,
                            punch * 3.4f, 0.5f
                        )
                        val mbcMid = DynamicsProcessing.MbcBand(
                            true, 3000f,
                            10f, 90f,
                            1.8f + reveal * 1.6f, -27f,
                            8f, -52f, 1.0f,
                            reveal * 2.9f, reveal * 3.1f
                        )
                        val mbcHigh = DynamicsProcessing.MbcBand(
                            true, 18000f,
                            5f, 70f,
                            1.7f + reveal * 1.4f, -29f,
                            8f, -54f, 1.0f,
                            (reveal * 2.4f + exciter * 3.1f), (exciter * 2.6f + reveal * 2.3f)
                        )
                        dp.setMbcBandAllChannelsTo(0, mbcLow)
                        dp.setMbcBandAllChannelsTo(1, mbcMid)
                        dp.setMbcBandAllChannelsTo(2, mbcHigh)

                        // PostEQ: enhanced air & transient clarity shelf (v1.2)
                        for (i in 0 until 10) {
                            val extra = when (i) {
                                6 -> settings.transientClarity * 1.4f * intensity
                                7 -> settings.transientClarity * 2.4f * intensity
                                8 -> settings.harmonicExciter * 3.2f * intensity
                                9 -> settings.harmonicExciter * 4.0f * intensity
                                else -> 0f
                            }.coerceIn(-12f, 12f)
                            val postBand = DynamicsProcessing.EqBand(true, freqs[i], extra)
                            dp.setPostEqBandAllChannelsTo(i, postBand)
                        }

                        // Peak Limiter
                        val limiter = DynamicsProcessing.Limiter(
                            true, true, 0,
                            2f, 60f, 10f,
                            settings.limiterCeilingDb.coerceIn(-3f, 0f),
                            0f
                        )
                        dp.setLimiterAllChannelsTo(limiter)
                    }
                }
            }
        }

        // Apply fallback Equalizer
        bundle.eq?.let { eq ->
            runCatching {
                eq.enabled = active
                if (active) {
                    val range = eq.bandLevelRange
                    val minMb = range[0].toInt()
                    val maxMb = range[1].toInt()
                    val numBands = eq.numberOfBands.toInt()
                    for (b in 0 until numBands) {
                        val centerHz = eq.getCenterFreq(b.toShort()) / 1000f
                        val targetDb = interpolateEqDb(centerHz, combinedDb)
                        val mb = (targetDb * 100f).roundToInt().coerceIn(minMb, maxMb).toShort()
                        eq.setBandLevel(b.toShort(), mb)
                    }
                }
            }
        }

        // Apply BassBoost (v1.2 stronger tight bass)
        bundle.bass?.let { bass ->
            runCatching {
                val bStrength = (settings.bassPunch * settings.masterIntensity * 820f).roundToInt().coerceIn(0, 1000)
                bass.enabled = active && bStrength > 40
                if (bass.strengthSupported) {
                    bass.setStrength(bStrength.toShort())
                }
            }
        }

        // Apply Virtualizer (v1.2 wide studio surround)
        bundle.virtualizer?.let { virt ->
            runCatching {
                val surroundNorm = (((settings.stereoWidth - 0.7f) / 1.3f * 0.72f +
                    settings.roomReflections * 0.34f) * settings.masterIntensity).coerceIn(0f, 1f)
                virt.enabled = active && surroundNorm > 0.05f
                if (virt.strengthSupported) {
                    virt.setStrength((surroundNorm * 1000f).roundToInt().coerceIn(0, 1000).toShort())
                }
            }
        }

        // Apply LoudnessEnhancer (v1.2 micro-detail makeup lift on legacy devices)
        bundle.loudness?.let { loud ->
            runCatching {
                val targetMb = (settings.revealDetail * settings.masterIntensity * 520f).roundToInt().coerceIn(0, 850)
                loud.enabled = active && targetMb > 10
                loud.setTargetGain(targetMb)
            }
        }
    }

    private fun interpolateEqDb(freqHz: Float, combinedDb: FloatArray): Float {
        val freqs = StudioPresets.EQ_FREQUENCIES_HZ
        if (freqHz <= freqs.first()) return combinedDb.first()
        if (freqHz >= freqs.last()) return combinedDb.last()
        for (i in 0 until freqs.size - 1) {
            if (freqHz in freqs[i]..freqs[i + 1]) {
                val t = (freqHz - freqs[i]) / (freqs[i + 1] - freqs[i])
                return combinedDb[i] * (1f - t) + combinedDb[i + 1] * t
            }
        }
        return 0f
    }
}
