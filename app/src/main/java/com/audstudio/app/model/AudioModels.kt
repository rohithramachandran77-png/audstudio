package com.audstudio.app.model

/**
 * Immutable snapshot of every audio & lighting parameter driving both the
 * built-in studio floating-point DSP engine and Android System FX engine.
 * Rebuilt cleanly for v2.0.0: zero distortion, full punchy loudness,
 * realistic Atmos-style 3D FDN spatial audio, and tone-reactive amp lighting.
 */
data class DspSettings(
    val masterEnabled: Boolean = true,
    val systemFxEnabled: Boolean = true,
    val legacyGlobalMix: Boolean = true,
    val atmosSpatialEnabled: Boolean = true,
    val activeModeId: String = "atmos_cinema",
    val activeEarbudProfileId: String = "mid_range",
    val activeLightThemeId: String = "atmos_neon",
    val lightingEnabled: Boolean = true,
    val preAmpDb: Float = 0.0f,
    val autoHeadroom: Boolean = true,
    val masterIntensity: Float = 1.0f,     // 0.5x .. 1.35x gentle musical multiplier
    /** 10-band musical EQ gains in dB: 31, 62, 125, 250, 500, 1k, 2k, 4k, 8k, 16k Hz */
    val eqBandsDb: List<Float> = listOf(3.0f, 2.2f, -0.5f, -1.5f, 0.5f, 1.5f, 2.2f, 2.5f, 3.0f, 3.2f),

    // Hidden Instrument Detail Engine (clean, zero-hiss studio tuning)
    val revealDetail: Float = 0.55f,       // 0..1 gentle upward micro-detail lift
    val harmonicExciter: Float = 0.42f,    // 0..1 silky 4.5 kHz+ console air sparkle
    val transientClarity: Float = 0.40f,   // 0..1 crisp musical pluck/drum punch
    val sideDetailBoost: Float = 0.55f,    // 0..1 lifts subtle stereo-panned instruments

    // Realistic 3D Atmos Spatial Engine
    val atmosImmersion: Float = 0.68f,     // 0..1 360° FDN spatial height + room depth
    val stereoWidth: Float = 1.48f,        // 0.6 (intimate) .. 1.95 (wide concert hall)
    val roomReflections: Float = 0.44f,    // 0..1 silky damped hall tail
    val crossfeed: Float = 0.36f,          // 0..1 binaural head-shadow ITD crossfeed

    // Dynamics & Protection
    val bassPunch: Float = 0.48f,          // 0..1 warm cinema sub-bass fullness
    val limiterCeilingDb: Float = -0.3f    // -3.0 .. 0.0 dBFS ceiling
)

data class StudioMode(
    val id: String,
    val name: String,
    val shortLabel: String,
    val tagline: String,
    val category: String,
    val specTier: String,
    val stageSpec: String,
    val detailGainLabel: String,
    val eqBandsDb: List<Float>,
    val atmosImmersion: Float,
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

data class LightTheme(
    val id: String,
    val name: String,
    val bassHex: Long,
    val midHex: Long,
    val highHex: Long,
    val accentHex: Long
)

data class EarbudProfile(
    val id: String,
    val name: String,
    val subtitle: String,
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
    val masterIntensity: Float = 1.0f,
    val atmosImmersion: Float = 0.68f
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
    val bassEnergy: Float = 0f,            // 0..1 live sub/bass tone energy for amp lights
    val midEnergy: Float = 0f,             // 0..1 live vocal/instrument energy for amp lights
    val highEnergy: Float = 0f,            // 0..1 live air/hi-hat energy for amp lights
    val atmosPhase: Float = 0f,            // 0..1 smooth orbital sound-lighting phase
    val stereoCorrelation: Float = 0.5f,
    val sideEnergy: Float = 0f,
    val gainReductionDb: Float = 0f,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val sampleRateHz: Int = 48000,
    val trackTitle: String = "Studio Reference Track",
    val trackSubtitle: String = "Built-in PCM · Atmos Spatial Demo",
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
