package com.audstudio.app.audio

import android.media.audiofx.BassBoost
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.PresetReverb
import android.media.audiofx.Virtualizer
import android.os.Build
import com.audstudio.app.model.AudioSessionInfo
import com.audstudio.app.model.DspSettings
import com.audstudio.app.model.StudioPresets
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

/**
 * Clean, zero-distortion system-wide Android audio FX controller (v2.0).
 *
 * Fixed v1.2 issues:
 *   - No more double-stacked PreEQ + PostEQ ear-piercing treble screech
 *   - Gentle transparent 3-band mastering MBC (warm punch, ZERO pumping!)
 *   - Real PresetReverb room stage + Virtualizer binaural surround for Atmos immersion
 *   - Balanced loudness so external streaming apps sound RICHER & FULLER, never quieter!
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
        var reverb: PresetReverb? = null,
        var loudness: LoudnessEnhancer? = null,
        val timestampMs: Long = System.currentTimeMillis()
    ) {
        fun release() {
            runCatching { dynamics?.release() }
            runCatching { eq?.release() }
            runCatching { bass?.release() }
            runCatching { virtualizer?.release() }
            runCatching { reverb?.release() }
            runCatching { loudness?.release() }
            dynamics = null; eq = null; bass = null; virtualizer = null; reverb = null; loudness = null
        }
    }

    private val bundles = ConcurrentHashMap<Int, SessionBundle>()
    @Volatile private var currentSettings = DspSettings()
    @Volatile var statusText: String = "STANDBY"
        private set
    @Volatile var activeBackend: String = if (Build.VERSION.SDK_INT >= 28) "Atmos DynamicsFX" else "Standard AudioFX"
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val dp = try {
                val cfg = DynamicsProcessing.Config.Builder(
                    DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                    2,
                    true, 10,   // PreEQ: clean musical 10-band EQ + Earbud curve
                    true, 3,    // MBC: transparent mastering glue compressor
                    true, 2,    // PostEQ: gentle bass/air polish ONLY (no double treble screech!)
                    true        // Limiter: transparent true-peak protection
                ).build()
                DynamicsProcessing(Int.MAX_VALUE / 4, sessionId, cfg)
            } catch (_: Throwable) {
                null
            }
            if (dp != null) {
                val virt = runCatching { Virtualizer(0, sessionId) }.getOrNull()
                val rev = runCatching { PresetReverb(0, sessionId) }.getOrNull()
                return SessionBundle(
                    sessionId = sessionId,
                    packageName = packageName,
                    backend = "Atmos DP + Spatial",
                    dynamics = dp,
                    virtualizer = virt,
                    reverb = rev
                )
            }
        }

        val eq = runCatching { Equalizer(0, sessionId) }.getOrNull()
        val bass = runCatching { BassBoost(0, sessionId) }.getOrNull()
        val virt = runCatching { Virtualizer(0, sessionId) }.getOrNull()
        val rev = runCatching { PresetReverb(0, sessionId) }.getOrNull()
        val loud = runCatching { LoudnessEnhancer(sessionId) }.getOrNull()

        if (eq == null && bass == null && virt == null && rev == null && loud == null) {
            return null
        }

        return SessionBundle(
            sessionId = sessionId,
            packageName = packageName,
            backend = "Standard AudioFX",
            eq = eq,
            bass = bass,
            virtualizer = virt,
            reverb = rev,
            loudness = loud
        )
    }

    private fun applyToBundle(bundle: SessionBundle, settings: DspSettings) {
        val active = settings.masterEnabled && settings.systemFxEnabled
        val combinedDb = StudioPresets.combinedEqDb(settings)
        val effPreDb = StudioPresets.effectivePreAmpDb(settings)
        val atmosOn = settings.atmosSpatialEnabled
        val intensity = settings.masterIntensity.coerceIn(0.5f, 1.35f)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            bundle.dynamics?.let { dp ->
                runCatching {
                    dp.enabled = active
                    if (active) {
                        dp.setInputGainAllChannelsTo(effPreDb)
                        val freqs = StudioPresets.EQ_FREQUENCIES_HZ

                        // PreEQ: clean musical 10-band curve + earbud profile
                        for (i in 0 until 10) {
                            dp.setPreEqBandAllChannelsTo(
                                i, DynamicsProcessing.EqBand(true, freqs[i], combinedDb[i])
                            )
                        }

                        // MBC: smooth transparent mastering glue (NO pumping, warm punch!)
                        val punch = (settings.bassPunch * intensity).coerceIn(0f, 1.2f)
                        val reveal = (settings.revealDetail * intensity).coerceIn(0f, 1.2f)
                        val air = (settings.harmonicExciter * intensity).coerceIn(0f, 1.2f)

                        val mbcLow = DynamicsProcessing.MbcBand(
                            true, 200f,
                            18f, 160f,
                            1.45f, -18f,
                            8f, -65f, 1.0f,
                            punch * 2.2f, 0f
                        )
                        val mbcMid = DynamicsProcessing.MbcBand(
                            true, 3400f,
                            16f, 140f,
                            1.35f + reveal * 0.35f, -20f,
                            8f, -65f, 1.0f,
                            reveal * 1.6f, 0.8f
                        )
                        val mbcHigh = DynamicsProcessing.MbcBand(
                            true, 18000f,
                            12f, 110f,
                            1.30f + air * 0.30f, -21f,
                            8f, -65f, 1.0f,
                            air * 1.5f, 0.8f
                        )
                        dp.setMbcBandAllChannelsTo(0, mbcLow)
                        dp.setMbcBandAllChannelsTo(1, mbcMid)
                        dp.setMbcBandAllChannelsTo(2, mbcHigh)

                        // PostEQ: ONLY subtle final bass warmth & silk air polish
                        dp.setPostEqBandAllChannelsTo(
                            0, DynamicsProcessing.EqBand(true, 95f, (punch * 1.4f).coerceIn(0f, 1.8f))
                        )
                        dp.setPostEqBandAllChannelsTo(
                            1, DynamicsProcessing.EqBand(true, 12500f, (air * 1.6f).coerceIn(0f, 2.0f))
                        )

                        // Clean peak limiter
                        dp.setLimiterAllChannelsTo(
                            DynamicsProcessing.Limiter(
                                true, true, 0,
                                2f, 95f, 8f,
                                settings.limiterCeilingDb.coerceIn(-3f, 0f),
                                0f
                            )
                        )
                    }
                }
            }
        }

        // Fallback Equalizer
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

        // Smooth BassBoost
        bundle.bass?.let { bass ->
            runCatching {
                val bStrength = (settings.bassPunch * intensity * 620f).roundToInt().coerceIn(0, 850)
                bass.enabled = active && bStrength > 30
                if (bass.strengthSupported) bass.setStrength(bStrength.toShort())
            }
        }

        // Realistic Atmos Virtualizer surround stage
        bundle.virtualizer?.let { virt ->
            runCatching {
                val norm = if (atmosOn) {
                    (settings.atmosImmersion * 0.65f + ((settings.stereoWidth - 0.8f) / 1.2f) * 0.35f)
                        .coerceIn(0f, 1f)
                } else 0f
                virt.enabled = active && norm > 0.05f
                if (virt.strengthSupported) {
                    virt.setStrength((norm * 1000f).roundToInt().coerceIn(0, 1000).toShort())
                }
            }
        }

        // Subtle acoustic room PresetReverb (gives real Atmos cinema depth on supported phones)
        bundle.reverb?.let { rev ->
            runCatching {
                val enableRev = active && atmosOn && settings.roomReflections > 0.25f
                rev.enabled = enableRev
                if (enableRev) {
                    rev.preset = when {
                        settings.atmosImmersion >= 0.85f -> PresetReverb.PRESET_LARGEHALL
                        settings.atmosImmersion >= 0.58f -> PresetReverb.PRESET_MEDIUMROOM
                        else -> PresetReverb.PRESET_SMALLROOM
                    }
                }
            }
        }

        // Gentle loudness boost on fallback-only devices
        bundle.loudness?.let { loud ->
            runCatching {
                val targetMb = (settings.revealDetail * intensity * 260f).roundToInt().coerceIn(0, 400)
                loud.enabled = active && targetMb > 15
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
