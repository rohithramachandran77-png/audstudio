package com.audstudio.app.dsp

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Lightweight in-place radix-2 Cooley-Tukey FFT for real-time
 * 32-band logarithmic monochrome spectrum analyzer telemetry.
 */
class SimpleFft(val size: Int = 512) {
    private val real = FloatArray(size)
    private val imag = FloatArray(size)
    private val window = FloatArray(size) { i ->
        (0.5 * (1.0 - cos(2.0 * PI * i / (size - 1)))).toFloat()
    }
    private val logBins = IntArray(33)

    init {
        val maxBin = size / 2
        for (i in 0..32) {
            val frac = i / 32.0
            val bin = (1.0 + (maxBin - 1.0) * frac * frac).toInt().coerceIn(1, maxBin - 1)
            logBins[i] = bin
        }
    }

    fun computeBands(monoSamples: FloatArray, outBands: FloatArray) {
        val n = size
        for (i in 0 until n) {
            real[i] = if (i < monoSamples.size) monoSamples[i] * window[i] else 0f
            imag[i] = 0f
        }

        // Bit-reversal permutation
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while ((j and bit) != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tr = real[i]; real[i] = real[j]; real[j] = tr
                val ti = imag[i]; imag[i] = imag[j]; imag[j] = ti
            }
        }

        // Butterfly passes
        var len = 2
        while (len <= n) {
            val angle = -2.0 * PI / len
            val wLenR = cos(angle).toFloat()
            val wLenI = sin(angle).toFloat()
            var i = 0
            while (i < n) {
                var wR = 1f
                var wI = 0f
                for (k in 0 until len / 2) {
                    val uR = real[i + k]
                    val uI = imag[i + k]
                    val vR = real[i + k + len / 2] * wR - imag[i + k + len / 2] * wI
                    val vI = real[i + k + len / 2] * wI + imag[i + k + len / 2] * wR
                    real[i + k] = uR + vR
                    imag[i + k] = uI + vI
                    real[i + k + len / 2] = uR - vR
                    imag[i + k + len / 2] = uI - vI
                    val nextWR = wR * wLenR - wI * wLenI
                    wI = wR * wLenI + wI * wLenR
                    wR = nextWR
                }
                i += len
            }
            len = len shl 1
        }

        // Map to 32 smooth logarithmic bars
        val norm = 2f / n
        for (b in 0 until outBands.size.coerceAtMost(32)) {
            val start = logBins[b]
            val end = maxOf(start + 1, logBins[b + 1])
            var maxMag = 0f
            for (k in start until end) {
                val m = sqrt(real[k] * real[k] + imag[k] * imag[k]) * norm
                if (m > maxMag) maxMag = m
            }
            val db = (20f * log10(maxMag.coerceAtLeast(1e-5f)))
            val target = ((db + 58f) / 52f).coerceIn(0f, 1f)
            // Fast attack, smooth studio ballistics decay
            outBands[b] = if (target > outBands[b]) {
                outBands[b] * 0.35f + target * 0.65f
            } else {
                outBands[b] * 0.80f + target * 0.20f
            }
        }
    }
}
