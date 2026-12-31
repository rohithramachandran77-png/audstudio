package com.audstudio.app.model

/**
 * Immutable snapshot of every audio parameter driving both the built-in
 * real-time floating-point DSP engine and the Android System FX engine.
 */
data class DspSettings(
    val masterEnabled: Boolean = true,
    val systemFxEnabled: Boolean = true,
    val legacyGlobalMix: Boolean = true,
    val activeModeId: String = "hidden_detail",
    val activeEarbudProfileId: String = "mid_range",
    val preAmpDb: Float = -2.5f,
    val autoHeadroom: Boolean = true,
    /** 10-band EQ gains in dB: 31, 62, 125, 250, 500, 1k, 2k, 4k, 8k, 16k Hz */
    val eqBandsDb: List<Float> = listOf(1.5f, 1.0f, -1.0f, -2.5f, 0.0f, 1.0f, 2.5f, 3.0f, 4.0f, 4.5f),

    // Hidden Instrument Detail Engine
    val revealDetail: Float = 0.68f,       // 0..1 upward micro-detail parallel lift
    val harmonicExciter: Float = 0.52f,    // 0..1 HF aural exciter (3.5 kHz+ overtones)
    val transientClarity: Float = 0.45f,   // 0..1 pluck / percussion attack emphasis
    val sideDetailBoost: Float = 0.55f,    // 0..1 boosts subtle panned Side (L-R) elements

    // Studio Surround Field Engine
    val stereoWidth: Float = 1.38f,        // 0.5 (narrow) .. 2.0 (ultra wide)
    val roomReflections: Float = 0.34f,    // 0..1 studio early reflections
    val crossfeed: Float = 0.28f,          // 0..1 nearfield monitor crossfeed

    // Dynamics & Protection
    val bassPunch: Float = 0.30f,          // 0..1 tight sub-bass harmonic lift
    val limiterCeilingDb: Float = -0.5f    // -3.0 .. 0.0 dBFS ceiling
)

data class StudioMode(
    val id: String,
    val name: String,
    val shortLabel: String,
    val tagline: String,
    val category: String,
    val eqBandsDb: List<Float>,
    val revealDetail: Float,
    val harmonicExciter: Float,
    val transientClarity: Float,
    val sideDetailBoost: Float,
    val stereoWidth: Float,
    val roomReflections: Float,
    val crossfeed: Float,
    val bassPunch: Float,
    val preAmpDb: Float
)

data class EarbudProfile(
    val id: String,
    val name: String,
    val subtitle: String,
    /** Corrective 10-band offset in dB layered cleanly beneath the user's mode/EQ */
    val correctionDb: List<Float>
)

data class CustomPreset(
    val id: String,
    val name: String,
    val eqBandsDb: List<Float>,
    val revealDetail: Float,
    val harmonicExciter: Float,
    val transientClarity: Float,
    val sideDetailBoost: Float,
    val stereoWidth: Float,
    val roomReflections: Float,
    val crossfeed: Float,
    val bassPunch: Float,
    val preAmpDb: Float
)

data class AudioSessionInfo(
    val packageName: String,
    val sessionId: Int,
    val engineBackend: String,
    val attached: Boolean,
    val timestampMs: Long
)

data class EngineTelemetry(
    val spectrum: FloatArray = FloatArray(32),
    val peakLeft: Float = 0f,
    val peakRight: Float = 0f,
    val rmsDb: Float = -60f,
    val stereoCorrelation: Float = 0.5f,
    val sideEnergy: Float = 0f,
    val gainReductionDb: Float = 0f,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val sampleRateHz: Int = 48000,
    val trackTitle: String = "Studio Reference Track",
    val trackSubtitle: String = "Built-in PCM · Layered Micro-Detail Demo",
    val isDemoTrack: Boolean = true,
    val systemFxStatus: String = "STANDBY",
    val systemFxBackend: String = "NONE",
    val activeSessionCount: Int = 0,
    val lastSessionPackage: String = "No external app attached",
    val errorMessage: String? = null
)
