package com.audstudio.app.model

/**
 * Immutable snapshot of every audio parameter driving both the built-in
 * real-time floating-point DSP engine and the Android System FX engine.
 * Upgraded for v1.2 high-specification studio output.
 */
data class DspSettings(
    val masterEnabled: Boolean = true,
    val systemFxEnabled: Boolean = true,
    val legacyGlobalMix: Boolean = true,
    val activeModeId: String = "hidden_detail",
    val activeEarbudProfileId: String = "mid_range",
    val preAmpDb: Float = -3.0f,
    val autoHeadroom: Boolean = true,
    val masterIntensity: Float = 1.15f,    // 0.5x .. 1.5x global mode spec multiplier (v1.2)
    /** 10-band EQ gains in dB: 31, 62, 125, 250, 500, 1k, 2k, 4k, 8k, 16k Hz */
    val eqBandsDb: List<Float> = listOf(2.5f, 1.8f, -1.5f, -3.5f, 0.5f, 1.8f, 3.5f, 4.5f, 5.5f, 6.5f),

    // Hidden Instrument Detail Engine (v1.2 boosted specs)
    val revealDetail: Float = 0.92f,       // 0..1 upward micro-detail parallel lift
    val harmonicExciter: Float = 0.78f,    // 0..1 HF aural exciter (2.8 kHz+ overtones)
    val transientClarity: Float = 0.74f,   // 0..1 pluck / percussion attack emphasis
    val sideDetailBoost: Float = 0.88f,    // 0..1 boosts subtle panned Side (L-R) elements

    // Studio Surround Field Engine (v1.2 boosted specs)
    val stereoWidth: Float = 1.65f,        // 0.5 (narrow) .. 2.2 (ultra wide studio stage)
    val roomReflections: Float = 0.48f,    // 0..1 studio early reflections
    val crossfeed: Float = 0.34f,          // 0..1 nearfield monitor crossfeed

    // Dynamics & Protection
    val bassPunch: Float = 0.42f,          // 0..1 tight sub-bass harmonic lift
    val limiterCeilingDb: Float = -0.3f    // -3.0 .. 0.0 dBFS ceiling
)

data class StudioMode(
    val id: String,
    val name: String,
    val shortLabel: String,
    val tagline: String,
    val category: String,
    val specTier: String,                  // e.g. "V1.2 · PRO"
    val stageSpec: String,                 // e.g. "165% WIDE · 4-TAP ROOM"
    val detailGainLabel: String,           // e.g. "+9.2 dB MICRO"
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
    val preAmpDb: Float,
    val masterIntensity: Float = 1.15f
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

data class LocalSong(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val contentUri: String
)

data class StreamingTrackInfo(
    val packageName: String = "",
    val appLabel: String = "",
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val isPlaying: Boolean = false,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val hasListenerAccess: Boolean = false
)

