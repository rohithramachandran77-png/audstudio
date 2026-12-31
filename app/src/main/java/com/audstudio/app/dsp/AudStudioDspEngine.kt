package com.audstudio.app.dsp

import com.audstudio.app.model.DspSettings
import com.audstudio.app.model.StudioPresets
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * High-precision real-time stereo DSP engine engineered to reveal subtle,
 * masked instrument layers and create a natural studio soundstage on earbuds.
 *
 * Processing chain per stereo frame:
 *   1. Auto-Headroom Pre-Amp
 *   2. Sub-Bass Harmonic Punch (tiny-driver bass extension)
 *   3. 10-Band RBJ Biquad EQ (Mode EQ + Earbud Profile Correction)
 *   4. Mid/Side Matrix + Side-Channel Hidden Instrument Boost + Stereo Width
 *   5. Upward Micro-Detail Parallel Compressor (lifts quiet reverb & background notes)
 *   6. Transient Clarity Shaper (fast vs slow envelope pluck emphasis)
 *   7. High-Frequency Aural Harmonic Exciter (3.2 kHz+ overtone sparkle)
 *   8. Acoustic Nearfield Crossfeed + Studio Early Reflections (room depth)
 *   9. Peak-Safe Soft Limiter (zero digital clipping)
 */
class AudStudioDspEngine(
    @Volatile var sampleRate: Float = 48000f
) {
    private val eqFilters = Array(10) { BiquadFilter() }
    private val bassLpf = BiquadFilter()
    private val exciterHpf = BiquadFilter()
    private val detailHpf = BiquadFilter()
    private val crossfeedLpf = BiquadFilter()
    private val reflectionLpf = BiquadFilter()

    private val fft = SimpleFft(512)
    private val fftBuffer = FloatArray(512)
    private var fftWriteIdx = 0
    val spectrumBands = FloatArray(32)

    // Delay lines for crossfeed (~0.32 ms ITD) and 4-tap early reflections (up to 60 ms @ 48 kHz)
    private val maxDelay = 4096
    private val delayL = FloatArray(maxDelay)
    private val delayR = FloatArray(maxDelay)
    private var delayIdx = 0

    // Envelope followers
    private var envFast = 0f
    private var envSlow = 0f
    private var envDetail = 0f
    private var envLimiter = 1f

    // Telemetry accumulators (lock-free volatile snapshots)
    @Volatile var peakLeft = 0f; private set
    @Volatile var peakRight = 0f; private set
    @Volatile var rmsDb = -60f; private set
    @Volatile var stereoCorrelation = 0.5f; private set
    @Volatile var sideEnergy = 0f; private set
    @Volatile var gainReductionDb = 0f; private set

    // Cached parameters updated safely when settings change
    @Volatile private var currentSettings = DspSettings()
    @Volatile private var preAmpLinear = 1f
    @Volatile private var ceilingLinear = 0.944f
    @Volatile private var tap1 = 528
    @Volatile private var tap2 = 816
    @Volatile private var tap3 = 1152
    @Volatile private var tap4 = 1584
    @Volatile private var crossTap = 16

    init {
        reconfigure(sampleRate, DspSettings())
    }

    fun reconfigure(newSampleRate: Float, settings: DspSettings) {
        val sr = newSampleRate.coerceIn(16000f, 192000f)
        val srChanged = abs(sr - sampleRate) > 1f
        sampleRate = sr
        currentSettings = settings

        val combined = StudioPresets.combinedEqDb(settings)
        val freqs = StudioPresets.EQ_FREQUENCIES_HZ
        for (i in 0 until 10) {
            val g = combined[i]
            when (i) {
                0 -> eqFilters[i].configureLowShelf(sr, freqs[i], g, 0.85f)
                9 -> eqFilters[i].configureHighShelf(sr, freqs[i], g, 0.85f)
                else -> eqFilters[i].configurePeaking(sr, freqs[i], g, 1.35f)
            }
        }

        if (srChanged || tap1 == 528) {
            bassLpf.configureLowPass(sr, 115f, 0.707f)
            exciterHpf.configureHighPass(sr, 3200f, 0.707f)
            detailHpf.configureHighPass(sr, 1100f, 0.65f)
            crossfeedLpf.configureLowPass(sr, 720f, 0.707f)
            reflectionLpf.configureLowPass(sr, 4800f, 0.707f)

            tap1 = ((sr * 0.0113f).toInt()).coerceIn(64, maxDelay - 1)
            tap2 = ((sr * 0.0179f).toInt()).coerceIn(64, maxDelay - 1)
            tap3 = ((sr * 0.0257f).toInt()).coerceIn(64, maxDelay - 1)
            tap4 = ((sr * 0.0341f).toInt()).coerceIn(64, maxDelay - 1)
            crossTap = ((sr * 0.00032f).toInt()).coerceIn(2, 128)
        }

        val effPreDb = StudioPresets.effectivePreAmpDb(settings)
        preAmpLinear = 10.0.pow(effPreDb / 20.0).toFloat()
        ceilingLinear = 10.0.pow(settings.limiterCeilingDb.coerceIn(-3f, 0f) / 20.0).toFloat()
    }

    fun resetState() {
        eqFilters.forEach { it.reset() }
        bassLpf.reset()
        exciterHpf.reset()
        detailHpf.reset()
        crossfeedLpf.reset()
        reflectionLpf.reset()
        delayL.fill(0f)
        delayR.fill(0f)
        envFast = 0f
        envSlow = 0f
        envDetail = 0f
        envLimiter = 1f
        spectrumBands.fill(0f)
    }

    /**
     * Processes interleaved stereo PCM shorts in-place and updates live telemetry.
     */
    fun processBuffer(pcmInterleaved: ShortArray, sampleCount: Int) {
        val frames = sampleCount / 2
        if (frames <= 0) return

        val s = currentSettings
        val bypassed = !s.masterEnabled
        val sr = sampleRate

        val pre = preAmpLinear
        val ceil = ceilingLinear
        val invCeil = 1f / ceil.coerceAtLeast(0.1f)
        val bassAmount = s.bassPunch
        val reveal = s.revealDetail
        val exciter = s.harmonicExciter
        val transient = s.transientClarity
        val sideBoost = s.sideDetailBoost
        val width = s.stereoWidth
        val room = s.roomReflections
        val cross = s.crossfeed

        // Envelope coefficients
        val atkFast = exp(-1f / (sr * 0.0022f))
        val relFast = exp(-1f / (sr * 0.035f))
        val atkSlow = exp(-1f / (sr * 0.024f))
        val relSlow = exp(-1f / (sr * 0.190f))
        val atkDetail = exp(-1f / (sr * 0.008f))
        val relDetail = exp(-1f / (sr * 0.110f))
        val limRel = exp(-1f / (sr * 0.085f))

        var pkL = 0f
        var pkR = 0f
        var sumSq = 0.0
        var sumLR = 0.0
        var sumL2 = 0.0
        var sumR2 = 0.0
        var sumSide2 = 0.0
        var minLimGain = 1f

        val mask = maxDelay - 1
        var dIdx = delayIdx

        for (f in 0 until frames) {
            val iL = f * 2
            val iR = iL + 1
            var l = pcmInterleaved[iL] / 32768f
            var r = pcmInterleaved[iR] / 32768f

            if (!bypassed) {
                // 1. Auto-Headroom Pre-Amp
                l *= pre
                r *= pre

                // 2. Tight Sub-Bass Harmonic Punch (adds audible 2nd/3rd harmonics for tiny earbuds)
                if (bassAmount > 0.01f) {
                    val subL = bassLpf.processLeft(l)
                    val subR = bassLpf.processRight(r)
                    val harmL = tanh((subL * 2.4f).toDouble()).toFloat() * 0.52f
                    val harmR = tanh((subR * 2.4f).toDouble()).toFloat() * 0.52f
                    val k = bassAmount * 0.65f
                    l += harmL * k
                    r += harmR * k
                }

                // 3. 10-Band Precision EQ (Mode + Earbud Compensation)
                for (b in 0 until 10) {
                    l = eqFilters[b].processLeft(l)
                    r = eqFilters[b].processRight(r)
                }

                // 4. Mid / Side Matrix + Hidden Side-Instrument Reveal + Stereo Width
                val mid = (l + r) * 0.5f
                var side = (l - r) * 0.5f
                val sideScale = width + sideBoost * 0.45f
                side *= sideScale
                l = mid + side
                r = mid - side

                // 5. Upward Micro-Detail Parallel Compressor (reveals quiet background layers)
                val absLevel = maxOf(abs(l), abs(r))
                envDetail = if (absLevel > envDetail) {
                    envDetail * atkDetail + absLevel * (1f - atkDetail)
                } else {
                    envDetail * relDetail + absLevel * (1f - relDetail)
                }
                if (reveal > 0.01f) {
                    // Upward lift strongest between -48 dBFS and -16 dBFS (quiet instrument zone)
                    val detL = detailHpf.processLeft(l)
                    val detR = detailHpf.processRight(r)
                    val quietZone = when {
                        envDetail < 0.004f -> 0f // avoid lifting pure noise floor
                        envDetail < 0.18f -> {
                            val norm = (0.18f - envDetail) / 0.176f
                            norm * norm
                        }
                        else -> 0f
                    }
                    val liftGain = reveal * (0.28f + quietZone * 1.45f)
                    l += detL * liftGain
                    r += detR * liftGain
                }

                // 6. Transient Clarity Shaper (brings out pluck/percussion attacks)
                envFast = if (absLevel > envFast) {
                    envFast * atkFast + absLevel * (1f - atkFast)
                } else {
                    envFast * relFast + absLevel * (1f - relFast)
                }
                envSlow = if (absLevel > envSlow) {
                    envSlow * atkSlow + absLevel * (1f - atkSlow)
                } else {
                    envSlow * relSlow + absLevel * (1f - relSlow)
                }
                if (transient > 0.01f) {
                    val delta = (envFast - envSlow).coerceIn(0f, 0.25f)
                    val tGain = 1f + delta * transient * 3.2f
                    l *= tGain
                    r *= tGain
                }

                // 7. High-Frequency Aural Harmonic Exciter (synthesizes airy studio overtones)
                if (exciter > 0.01f) {
                    val hiL = exciterHpf.processLeft(l)
                    val hiR = exciterHpf.processRight(r)
                    val drive = 1.6f + exciter * 3.6f
                    val exL = tanh((hiL * drive).toDouble()).toFloat() - hiL * 0.45f
                    val exR = tanh((hiR * drive).toDouble()).toFloat() - hiR * 0.45f
                    val blend = exciter * 0.34f
                    l += exL * blend
                    r += exR * blend
                }

                // Store into ring buffer for crossfeed & studio early reflections
                delayL[dIdx] = l
                delayR[dIdx] = r

                // 8a. Nearfield Studio Crossfeed (removes harsh in-head L/R isolation)
                if (cross > 0.01f) {
                    val cIdx = (dIdx - crossTap) and mask
                    val cfL = crossfeedLpf.processLeft(delayR[cIdx])
                    val cfR = crossfeedLpf.processRight(delayL[cIdx])
                    val cfMix = cross * 0.22f
                    l = l * (1f - cfMix * 0.35f) + cfL * cfMix
                    r = r * (1f - cfMix * 0.35f) + cfR * cfMix
                }

                // 8b. Studio Early Reflections (subtle decorrelated room acoustic space)
                if (room > 0.01f) {
                    val d1L = delayL[(dIdx - tap1) and mask]
                    val d2R = delayR[(dIdx - tap2) and mask]
                    val d3L = delayL[(dIdx - tap3) and mask]
                    val d4R = delayR[(dIdx - tap4) and mask]
                    val refL = reflectionLpf.processLeft(d1L * 0.38f + d2R * 0.32f - d3L * 0.22f + d4R * 0.16f)
                    val refR = reflectionLpf.processRight(d2R * 0.38f + d1L * 0.32f + d4R * 0.22f - d3L * 0.16f)
                    val rMix = room * 0.24f
                    l += refL * rMix
                    r += refR * rMix
                }

                dIdx = (dIdx + 1) and mask

                // 9. Peak-Safe Soft Limiter (smooth saturation + envelope catch)
                val outPk = maxOf(abs(l), abs(r))
                val targetGain = if (outPk > ceil) ceil / outPk else 1f
                envLimiter = if (targetGain < envLimiter) {
                    targetGain
                } else {
                    envLimiter * limRel + targetGain * (1f - limRel)
                }
                if (envLimiter < minLimGain) minLimGain = envLimiter

                l = tanh((l * envLimiter * invCeil * 1.04f).toDouble()).toFloat() * ceil
                r = tanh((r * envLimiter * invCeil * 1.04f).toDouble()).toFloat() * ceil
            } else {
                // Keep delay buffer warm for click-free A/B bypass toggle
                delayL[dIdx] = l
                delayR[dIdx] = r
                dIdx = (dIdx + 1) and mask
            }

            // Clamp safely & write back
            val outL = l.coerceIn(-1f, 1f)
            val outR = r.coerceIn(-1f, 1f)
            pcmInterleaved[iL] = (outL * 32767f).toInt().toShort()
            pcmInterleaved[iR] = (outR * 32767f).toInt().toShort()

            // Telemetry
            val al = abs(outL)
            val ar = abs(outR)
            if (al > pkL) pkL = al
            if (ar > pkR) pkR = ar
            sumSq += (outL * outL + outR * outR) * 0.5
            sumLR += (outL * outR)
            sumL2 += (outL * outL)
            sumR2 += (outR * outR)
            val sd = (outL - outR) * 0.5f
            sumSide2 += (sd * sd)

            fftBuffer[fftWriteIdx] = (outL + outR) * 0.5f
            fftWriteIdx++
            if (fftWriteIdx >= fft.size) {
                fftWriteIdx = 0
                fft.computeBands(fftBuffer, spectrumBands)
            }
        }

        delayIdx = dIdx
        peakLeft = peakLeft * 0.45f + pkL * 0.55f
        peakRight = peakRight * 0.45f + pkR * 0.55f
        val rms = sqrt((sumSq / frames).toFloat()).coerceAtLeast(1e-4f)
        rmsDb = (20f * log10(rms)).coerceIn(-60f, 0f)
        val denom = sqrt(sumL2 * sumR2).coerceAtLeast(1e-6)
        stereoCorrelation = (sumLR / denom).toFloat().coerceIn(-1f, 1f)
        sideEnergy = sqrt((sumSide2 / frames).toFloat()).coerceIn(0f, 1f)
        gainReductionDb = (20f * log10(minLimGain.coerceAtLeast(0.05f))).coerceIn(-18f, 0f)
    }
}
