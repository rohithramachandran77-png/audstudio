package com.audstudio.app.dsp

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Robert Bristow-Johnson (RBJ) Audio EQ Cookbook stereo Biquad filter.
 * Zero allocations during real-time sample processing.
 */
class BiquadFilter {
    @Volatile private var b0 = 1.0
    @Volatile private var b1 = 0.0
    @Volatile private var b2 = 0.0
    @Volatile private var a1 = 0.0
    @Volatile private var a2 = 0.0

    private var x1L = 0.0; private var x2L = 0.0; private var y1L = 0.0; private var y2L = 0.0
    private var x1R = 0.0; private var x2R = 0.0; private var y1R = 0.0; private var y2R = 0.0

    fun reset() {
        x1L = 0.0; x2L = 0.0; y1L = 0.0; y2L = 0.0
        x1R = 0.0; x2R = 0.0; y1R = 0.0; y2R = 0.0
    }

    fun configurePeaking(sampleRate: Float, freqHz: Float, gainDb: Float, q: Float = 1.41f) {
        val safeFreq = freqHz.coerceIn(20f, sampleRate * 0.45f)
        val a = 10.0.pow(gainDb / 40.0)
        val omega = 2.0 * PI * safeFreq / sampleRate
        val sn = sin(omega)
        val cs = cos(omega)
        val alpha = sn / (2.0 * q)

        val nb0 = 1.0 + alpha * a
        val nb1 = -2.0 * cs
        val nb2 = 1.0 - alpha * a
        val na0 = 1.0 + alpha / a
        val na1 = -2.0 * cs
        val na2 = 1.0 - alpha / a

        setNormalized(nb0, nb1, nb2, na0, na1, na2)
    }

    fun configureLowShelf(sampleRate: Float, freqHz: Float, gainDb: Float, slope: Float = 0.9f) {
        val safeFreq = freqHz.coerceIn(20f, sampleRate * 0.45f)
        val a = 10.0.pow(gainDb / 40.0)
        val omega = 2.0 * PI * safeFreq / sampleRate
        val sn = sin(omega)
        val cs = cos(omega)
        val alpha = sn / 2.0 * sqrt((a + 1.0 / a) * (1.0 / slope - 1.0) + 2.0)
        val twoSqrtAAlpha = 2.0 * sqrt(a) * alpha

        val nb0 = a * ((a + 1.0) - (a - 1.0) * cs + twoSqrtAAlpha)
        val nb1 = 2.0 * a * ((a - 1.0) - (a + 1.0) * cs)
        val nb2 = a * ((a + 1.0) - (a - 1.0) * cs - twoSqrtAAlpha)
        val na0 = (a + 1.0) + (a - 1.0) * cs + twoSqrtAAlpha
        val na1 = -2.0 * ((a - 1.0) + (a + 1.0) * cs)
        val na2 = (a + 1.0) + (a - 1.0) * cs - twoSqrtAAlpha

        setNormalized(nb0, nb1, nb2, na0, na1, na2)
    }

    fun configureHighShelf(sampleRate: Float, freqHz: Float, gainDb: Float, slope: Float = 0.9f) {
        val safeFreq = freqHz.coerceIn(20f, sampleRate * 0.45f)
        val a = 10.0.pow(gainDb / 40.0)
        val omega = 2.0 * PI * safeFreq / sampleRate
        val sn = sin(omega)
        val cs = cos(omega)
        val alpha = sn / 2.0 * sqrt((a + 1.0 / a) * (1.0 / slope - 1.0) + 2.0)
        val twoSqrtAAlpha = 2.0 * sqrt(a) * alpha

        val nb0 = a * ((a + 1.0) + (a - 1.0) * cs + twoSqrtAAlpha)
        val nb1 = -2.0 * a * ((a - 1.0) + (a + 1.0) * cs)
        val nb2 = a * ((a + 1.0) + (a - 1.0) * cs - twoSqrtAAlpha)
        val na0 = (a + 1.0) - (a - 1.0) * cs + twoSqrtAAlpha
        val na1 = 2.0 * ((a - 1.0) - (a + 1.0) * cs)
        val na2 = (a + 1.0) - (a - 1.0) * cs - twoSqrtAAlpha

        setNormalized(nb0, nb1, nb2, na0, na1, na2)
    }

    fun configureHighPass(sampleRate: Float, freqHz: Float, q: Float = 0.707f) {
        val safeFreq = freqHz.coerceIn(20f, sampleRate * 0.45f)
        val omega = 2.0 * PI * safeFreq / sampleRate
        val sn = sin(omega)
        val cs = cos(omega)
        val alpha = sn / (2.0 * q)

        val nb0 = (1.0 + cs) / 2.0
        val nb1 = -(1.0 + cs)
        val nb2 = (1.0 + cs) / 2.0
        val na0 = 1.0 + alpha
        val na1 = -2.0 * cs
        val na2 = 1.0 - alpha

        setNormalized(nb0, nb1, nb2, na0, na1, na2)
    }

    fun configureLowPass(sampleRate: Float, freqHz: Float, q: Float = 0.707f) {
        val safeFreq = freqHz.coerceIn(20f, sampleRate * 0.45f)
        val omega = 2.0 * PI * safeFreq / sampleRate
        val sn = sin(omega)
        val cs = cos(omega)
        val alpha = sn / (2.0 * q)

        val nb0 = (1.0 - cs) / 2.0
        val nb1 = 1.0 - cs
        val nb2 = (1.0 - cs) / 2.0
        val na0 = 1.0 + alpha
        val na1 = -2.0 * cs
        val na2 = 1.0 - alpha

        setNormalized(nb0, nb1, nb2, na0, na1, na2)
    }

    private fun setNormalized(nb0: Double, nb1: Double, nb2: Double, na0: Double, na1: Double, na2: Double) {
        val inv = 1.0 / na0
        b0 = nb0 * inv
        b1 = nb1 * inv
        b2 = nb2 * inv
        a1 = na1 * inv
        a2 = na2 * inv
    }

    fun processLeft(x: Float): Float {
        val xd = x.toDouble()
        val y = b0 * xd + b1 * x1L + b2 * x2L - a1 * y1L - a2 * y2L
        x2L = x1L; x1L = xd; y2L = y1L; y1L = y
        return y.toFloat()
    }

    fun processRight(x: Float): Float {
        val xd = x.toDouble()
        val y = b0 * xd + b1 * x1R + b2 * x2R - a1 * y1R - a2 * y2R
        x2R = x1R; x1R = xd; y2R = y1R; y1R = y
        return y.toFloat()
    }
}
