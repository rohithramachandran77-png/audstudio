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
 * High-precision real-time stereo DSP engine (v1.2 upgraded specs).
 * Engineered to reveal subtle masked instrument layers and deliver
 * an expansive, clean studio soundstage on mid-range earbuds & AirPods.
 *
 * Processing chain per stereo frame:
 *   1. Auto-Headroom Pre-Amp
 *   2. Sub-Bass Harmonic Punch (tiny-driver bass extension)
 *   3. 10-Band RBJ Biquad EQ (Mode EQ * Intensity + Earbud Profile)
 *   4. Mono-Bass-Safe Mid/Side Matrix + Side-Channel Hidden Instrument Boost + Stereo Width (up to 220%)
 *   5. Upward Micro-Detail Parallel Compressor (stronger v1.2 quiet-detail lift)
 *   6. Transient Clarity Shaper (fast vs slow envelope pluck emphasis)
 *   7. High-Frequency Aural Harmonic Exciter (2.8 kHz+ overtone sparkle)
 *   8. Acoustic Nearfield Crossfeed + 4-Tap Studio Early Reflections
 *   9. Peak-Safe Analog Soft Limiter (zero digital clipping)
 */
class AudStudioDspEngine(
    @Volatile var sampleRate: Float = 48000f
) {
    private val eqFilters = Array(10) { BiquadFilter() }
    private val bassLpf = BiquadFilter()
    private val sideBassHpf = BiquadFilter()
    private val exciterHpf = BiquadFilter()
    private val detailHpf = BiquadFilter()
    private val crossfeedLpf = BiquadFilter()
    private val reflectionLpf = BiquadFilter()

    private val fft = SimpleFft(512)
    private val fftBuffer = FloatArray(512)
    private var fftWriteIdx = 0
    val spectrumBands = FloatArray(32)

    // Delay lines for crossfeed (~0.34 ms ITD) and 4-tap early reflections (up to ~85 ms @ 48 kHz)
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
    @Volatile private var ceilingLinear = 0.966f
    @Volatile private var tap1 = 560
    @Volatile private var tap2 = 880
    @Volatile private var tap3 = 1280
    @Volatile private var tap4 = 1792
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
                else -> eqFilters[i].configurePeaking(sr, freqs[i], g, 1.32f)
            }
        }

        if (srChanged || tap1 == 560) {
            bassLpf.configureLowPass(sr, 120f, 0.707f)
            // Keep sub-bass tight & centered while wide instruments soar cleanly in stereo
            sideBassHpf.configureHighPass(sr, 115f, 0.707f)
            exciterHpf.configureHighPass(sr, 2800f, 0.707f)
            detailHpf.configureHighPass(sr, 950f, 0.65f)
            crossfeedLpf.configureLowPass(sr, 760f, 0.707f)
            reflectionLpf.configureLowPass(sr, 5400f, 0.707f)

            tap1 = ((sr * 0.0117f).toInt()).coerceIn(64, maxDelay - 1)
            tap2 = ((sr * 0.0185f).toInt()).coerceIn(64, maxDelay - 1)
            tap3 = ((sr * 0.0271f).toInt()).coerceIn(64, maxDelay - 1)
            tap4 = ((sr * 0.0373f).toInt()).coerceIn(64, maxDelay - 1)
            crossTap = ((sr * 0.00034f).toInt()).coerceIn(2, 128)
        }

        val effPreDb = StudioPresets.effectivePreAmpDb(settings)
        preAmpLinear = 10.0.pow(effPreDb / 20.0).toFloat()
        ceilingLinear = 10.0.pow(settings.limiterCeilingDb.coerceIn(-3f, 0f) / 20.0).toFloat()
    }

    fun resetState() {
        eqFilters.forEach { it.reset() }
        bassLpf.reset()
        sideBassHpf.reset()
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
        val intensity = s.masterIntensity.coerceIn(0.5f, 1.5f)

        val pre = preAmpLinear
        val ceil = ceilingLinear
        val invCeil = 1f / ceil.coerceAtLeast(0.1f)
        val bassAmount = (s.bassPunch * intensity).coerceIn(0f, 1.35f)
        val reveal = (s.revealDetail * intensity).coerceIn(0f, 1.40f)
        val exciter = (s.harmonicExciter * intensity).coerceIn(0f, 1.35f)
        val transient = (s.transientClarity * intensity).coerceIn(0f, 1.35f)
        val sideBoost = (s.sideDetailBoost * intensity).coerceIn(0f, 1.35f)
        val width = (1f + (s.stereoWidth - 1f) * intensity).coerceIn(0.5f, 2.35f)
        val room = (s.roomReflections * intensity).coerceIn(0f, 1.25f)
        val cross = (s.crossfeed * (0.7f + 0.3f * intensity)).coerceIn(0f, 1.0f)

        // Envelope coefficients
        val atkFast = exp(-1f / (sr * 0.0020f))
        val relFast = exp(-1f / (sr * 0.032f))
        val atkSlow = exp(-1f / (sr * 0.024f))
        val relSlow = exp(-1f / (sr * 0.185f))
        val atkDetail = exp(-1f / (sr * 0.007f))
        val relDetail = exp(-1f / (sr * 0.105f))
        val limRel = exp(-1f / (sr * 0.080f))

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

                // 2. Tight Sub-Bass Harmonic Punch (audible deep harmonics on small earbuds)
                if (bassAmount > 0.01f) {
                    val subL = bassLpf.processLeft(l)
                    val subR = bassLpf.processRight(r)
                    val harmL = tanh((subL * 2.75f).toDouble()).toFloat() * 0.58f
                    val harmR = tanh((subR * 2.75f).toDouble()).toFloat() * 0.58f
                    val k = bassAmount * 0.72f
                    l += harmL * k
                    r += harmR * k
                }

                // 3. 10-Band Precision EQ (Mode EQ * Intensity + Earbud Compensation)
                for (b in 0 until 10) {
                    l = eqFilters[b].processLeft(l)
                    r = eqFilters[b].processRight(r)
                }

                // 4. Mono-Bass-Safe Mid / Side Matrix + Hidden Side-Instrument Reveal + Stereo Width
                val mid = (l + r) * 0.5f
                val rawSide = (l - r) * 0.5f
                val hiSide = sideBassHpf.processLeft(rawSide)
                val lowSide = rawSide - hiSide
                val sideScale = width + sideBoost * 0.62f
                // Keep sub-bass anchored while upper instruments expand wide across the stage
                val shapedSide = lowSide * 0.85f + hiSide * sideScale
                l = mid + shapedSide
                r = mid - shapedSide

                // 5. Upward Micro-Detail Parallel Compressor (v1.2 boosted quiet instrument reveal)
                val absLevel = maxOf(abs(l), abs(r))
                envDetail = if (absLevel > envDetail) {
                    envDetail * atkDetail + absLevel * (1f - atkDetail)
                } else {
                    envDetail * relDetail + absLevel * (1f - relDetail)
                }
                if (reveal > 0.01f) {
                    val detL = detailHpf.processLeft(l)
                    val detR = detailHpf.processRight(r)
                    val quietZone = when {
                        envDetail < 0.003f -> 0f // avoid boosting pure silence/noise floor
                        envDetail < 0.22f -> {
                            val norm = (0.22f - envDetail) / 0.217f
                            norm * norm
                        }
                        else -> 0f
                    }
                    val liftGain = reveal * (0.34f + quietZone * 1.95f)
                    l += detL * liftGain
                    r += detR * liftGain
                }

                // 6. Transient Clarity Shaper (v1.2 crisp pluck/percussion attack)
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
                    val delta = (envFast - envSlow).coerceIn(0f, 0.28f)
                    val tGain = 1f + delta * transient * 4.2f
                    l *= tGain
                    r *= tGain
                }

                // 7. High-Frequency Aural Harmonic Exciter (2.8 kHz+ rich studio sparkle)
                if (exciter > 0.01f) {
                    val hiL = exciterHpf.processLeft(l)
                    val hiR = exciterHpf.processRight(r)
                    val drive = 1.9f + exciter * 4.1f
                    val exL = tanh((hiL * drive).toDouble()).toFloat() - hiL * 0.42f
                    val exR = tanh((hiR * drive).toDouble()).toFloat() - hiR * 0.42f
                    val blend = exciter * 0.42f
                    l += exL * blend
                    r += exR * blend
                }

                // Store into ring buffer for crossfeed & studio early reflections
                delayL[dIdx] = l
                delayR[dIdx] = r

                // 8a. Nearfield Studio Crossfeed (eliminates harsh in-head L/R isolation)
                if (cross > 0.01f) {
                    val cIdx = (dIdx - crossTap) and mask
                    val cfL = crossfeedLpf.processLeft(delayR[cIdx])
                    val cfR = crossfeedLpf.processRight(delayL[cIdx])
                    val cfMix = cross * 0.24f
                    l = l * (1f - cfMix * 0.35f) + cfL * cfMix
                    r = r * (1f - cfMix * 0.35f) + cfR * cfMix
                }

                // 8b. Studio Early Reflections (4-tap decorrelated acoustic room space)
                if (room > 0.01f) {
                    val d1L = delayL[(dIdx - tap1) and mask]
                    val d2R = delayR[(dIdx - tap2) and mask]
                    val d3L = delayL[(dIdx - tap3) and mask]
                    val d4R = delayR[(dIdx - tap4) and mask]
                    val refL = reflectionLpf.processLeft(d1L * 0.40f + d2R * 0.34f - d3L * 0.24f + d4R * 0.18f)
                    val refR = reflectionLpf.processRight(d2R * 0.40f + d1L * 0.34f + d4R * 0.24f - d3L * 0.18f)
                    val rMix = room * 0.28f
                    l += refL * rMix
                    r += refR * rMix
                }

                dIdx = (dIdx + 1) and mask

                // 9. Peak-Safe Analog Soft Limiter (louder clean output, zero clipping)
                val outPk = maxOf(abs(l), abs(r))
                val targetGain = if (outPk > ceil) ceil / outPk else 1f
                envLimiter = if (targetGain < envLimiter) {
                    targetGain
                } else {
                    envLimiter * limRel + targetGain * (1f - limRel)
                }
                if (envLimiter < minLimGain) minLimGain = envLimiter

                l = tanh((l * envLimiter * invCeil * 1.12f).toDouble()).toFloat() * ceil
                r = tanh((r * envLimiter * invCeil * 1.12f).toDouble()).toFloat() * ceil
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
