package com.audstudio.app.dsp

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural 16-second stereo studio reference track generated in real time.
 * Contains deliberate subtle, wide-panned micro-instruments (soft shaker,
 * plucked acoustic harmonics, glass bell tails, warm Rhodes chords, deep sub)
 * so users can immediately hear audstudio's A/B difference before loading files.
 */
class DemoTrackGenerator(
    val sampleRate: Int = 48000,
    val loopDurationSec: Int = 16
) {
    val totalFrames = sampleRate * loopDurationSec
    private val rng = Random(42)

    // 4-bar chord progression at 90 BPM (16 beats = 10.67s, 24 beats = 16.0s)
    // Frequencies in Hz: Am9 -> Fmaj9 -> Cmaj9 -> G6
    private val chords = arrayOf(
        floatArrayOf(220.0f, 261.63f, 329.63f, 392.0f, 493.88f),   // Am9
        floatArrayOf(174.61f, 220.0f, 261.63f, 329.63f, 392.0f),   // Fmaj9
        floatArrayOf(130.81f, 196.0f, 246.94f, 293.66f, 329.63f),  // Cmaj9
        floatArrayOf(196.0f, 246.94f, 293.66f, 329.63f, 440.0f)    // G6
    )
    private val bassRoots = floatArrayOf(55.0f, 43.65f, 65.41f, 49.0f)
    private val arpNotes = arrayOf(
        floatArrayOf(440.0f, 523.25f, 659.25f, 783.99f, 987.77f, 659.25f, 523.25f, 493.88f),
        floatArrayOf(349.23f, 440.0f, 523.25f, 659.25f, 783.99f, 659.25f, 523.25f, 440.0f),
        floatArrayOf(392.0f, 493.88f, 587.33f, 659.25f, 783.99f, 659.25f, 587.33f, 493.88f),
        floatArrayOf(392.0f, 493.88f, 587.33f, 659.25f, 880.0f, 659.25f, 587.33f, 440.0f)
    )

    private var currentFrame = 0L
    private var prevNoise = 0f

    fun seekToMs(ms: Long) {
        val target = (ms * sampleRate / 1000L).coerceIn(0L, totalFrames.toLong() - 1)
        currentFrame = target
    }

    fun positionMs(): Long = (currentFrame * 1000L) / sampleRate
    fun durationMs(): Long = loopDurationSec * 1000L

    fun render(outInterleaved: ShortArray, sampleCount: Int) {
        val frames = sampleCount / 2
        val sr = sampleRate.toFloat()
        val twoPi = (2.0 * PI).toFloat()
        val chordLen = 4.0f // seconds per chord
        val beatLen = 0.5f  // 120 BPM crisp studio groove
        val eighthLen = 0.25f

        for (i in 0 until frames) {
            val t = (currentFrame % totalFrames) / sr
            val chordIdx = ((t / chordLen).toInt()).coerceIn(0, 3)
            val tChord = t % chordLen
            val tBeat = t % beatLen
            val beatNum = ((t / beatLen).toInt()) % 8
            val tEighth = t % eighthLen
            val eighthIdx = ((t / eighthLen).toInt()) % 8

            var l = 0f
            var r = 0f

            // 1. Warm Deep Sub Bass (centered)
            val bassFreq = bassRoots[chordIdx]
            val bassEnv = (1f - exp(-tChord * 18f)) * (0.68f + 0.32f * exp(-tBeat * 4.5f))
            val bass = (sin(twoPi * bassFreq * t) + 0.16f * sin(twoPi * bassFreq * 2f * t)) * 0.26f * bassEnv
            l += bass
            r += bass

            // 2. Soft Studio Kick (on beats 0, 2, 4, 6)
            if (beatNum % 2 == 0) {
                val kickPitch = 46f + 115f * exp(-tBeat * 28f)
                val kickEnv = exp(-tBeat * 11f)
                val kick = sin(twoPi * kickPitch * tBeat) * 0.30f * kickEnv
                l += kick
                r += kick
            }

            // 3. Lush Warm Rhodes Pad (subtle stereo spread)
            val chord = chords[chordIdx]
            val padEnv = (1f - exp(-tChord * 5.0f)) * exp(-tChord * 0.38f)
            var padL = 0f
            var padR = 0f
            for (n in chord.indices) {
                val f = chord[n]
                val detune = if (n % 2 == 0) 1.0018f else 0.9982f
                val voice = sin(twoPi * f * t) + 0.12f * sin(twoPi * f * 2f * t)
                val pan = 0.25f + (n / 4f) * 0.5f
                padL += voice * (1f - pan) * 0.046f
                padR += sin(twoPi * f * detune * t) * pan * 0.046f
            }
            l += padL * padEnv
            r += padR * padEnv

            // 4. HIDDEN INSTRUMENT #1: Quiet wide-panned acoustic pluck arpeggio
            val arpFreq = arpNotes[chordIdx][eighthIdx]
            val pluckEnv = (1f - exp(-tEighth * 180f)) * exp(-tEighth * 9.5f)
            val pluckTone = sin(twoPi * arpFreq * tEighth) +
                0.35f * sin(twoPi * arpFreq * 2f * tEighth) * exp(-tEighth * 14f) +
                0.18f * sin(twoPi * arpFreq * 3f * tEighth) * exp(-tEighth * 20f)
            val pluckPan = if (eighthIdx % 2 == 0) 0.18f else 0.82f
            val pluck = pluckTone * pluckEnv * 0.095f
            l += pluck * (1f - pluckPan)
            r += pluck * pluckPan

            // 5. HIDDEN INSTRUMENT #2: Crisp airy shaker / hi-hat texture (high-passed noise)
            val white = rng.nextFloat() * 2f - 1f
            val hpNoise = white - prevNoise * 0.92f
            prevNoise = white
            val hatAccent = if (eighthIdx % 2 == 1) 1.0f else 0.42f
            val hatEnv = exp(-tEighth * 34f) * hatAccent
            val hat = hpNoise * hatEnv * 0.042f
            val hatPan = if (eighthIdx % 2 == 0) 0.72f else 0.28f
            l += hat * (1f - hatPan)
            r += hat * hatPan

            // 6. HIDDEN INSTRUMENT #3: Delicate glass bell overtone chime (stereo edges)
            if (tChord < 1.8f) {
                val bellFreq = chord.last() * 2f
                val bellEnv = (1f - exp(-tChord * 120f)) * exp(-tChord * 3.1f)
                val bell = (sin(twoPi * bellFreq * tChord) + 0.28f * sin(twoPi * bellFreq * 2.76f * tChord) * exp(-tChord * 5f)) * bellEnv * 0.048f
                if (chordIdx % 2 == 0) {
                    l += bell * 0.85f
                    r += bell * 0.20f
                } else {
                    l += bell * 0.20f
                    r += bell * 0.85f
                }
            }

            // 7. Subtle ghost snare tap on backbeat (beats 1, 3, 5, 7)
            if (beatNum == 1 || beatNum == 5) {
                val snEnv = exp(-tBeat * 24f)
                val sn = (hpNoise * 0.65f + sin(twoPi * 190f * tBeat) * 0.35f) * snEnv * 0.085f
                l += sn
                r += sn
            }

            outInterleaved[i * 2] = (l.coerceIn(-0.98f, 0.98f) * 32767f).toInt().toShort()
            outInterleaved[i * 2 + 1] = (r.coerceIn(-0.98f, 0.98f) * 32767f).toInt().toShort()
            currentFrame = (currentFrame + 1L) % totalFrames
        }
    }
}
