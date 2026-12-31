package com.audstudio.app.model

object StudioPresets {

    val EQ_FREQUENCIES_HZ = listOf(
        31f, 62f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f
    )

    val EQ_LABELS = listOf(
        "31", "62", "125", "250", "500", "1K", "2K", "4K", "8K", "16K"
    )

    /**
     * Engineered correction curves for real-world consumer earphones.
     * Scoops mid-bass bloat (125-250 Hz) that hides small instruments and
     * restores 8-16 kHz air lost over Bluetooth SBC/AAC codecs.
     */
    val EARBUD_PROFILES = listOf(
        EarbudProfile(
            id = "mid_range",
            name = "Mid-Range Earbuds",
            subtitle = "Unmasks mud · opens air & separation",
            correctionDb = listOf(0.5f, 0.0f, -1.5f, -2.5f, -0.5f, 0.5f, 1.5f, 2.0f, 2.5f, 3.0f)
        ),
        EarbudProfile(
            id = "airpods_open",
            name = "AirPods / Open-Fit",
            subtitle = "Restores sub-bass seal & treble shimmer",
            correctionDb = listOf(3.0f, 2.5f, 0.5f, -1.0f, 0.0f, 0.5f, 1.0f, 1.5f, 2.0f, 2.5f)
        ),
        EarbudProfile(
            id = "bass_heavy",
            name = "Bass-Heavy IEMs",
            subtitle = "Cuts boom · exposes hidden mids & plucks",
            correctionDb = listOf(-1.5f, -2.5f, -3.0f, -2.5f, 0.0f, 1.0f, 2.0f, 2.5f, 2.5f, 2.0f)
        ),
        EarbudProfile(
            id = "wireless_bt",
            name = "Bluetooth SBC / AAC",
            subtitle = "Compensates codec roll-off above 10 kHz",
            correctionDb = listOf(0.5f, 0.0f, -0.5f, -1.0f, 0.0f, 0.5f, 1.0f, 2.0f, 3.5f, 4.5f)
        ),
        EarbudProfile(
            id = "flat_ref",
            name = "Flat Reference",
            subtitle = "Zero headphone compensation offset",
            correctionDb = listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)
        )
    )

    val STUDIO_MODES = listOf(
        StudioMode(
            id = "hidden_detail",
            name = "Hidden Detail",
            shortLabel = "DETAIL",
            tagline = "Brings quiet plucks, reverb tails, shakers & backing layers forward",
            category = "SIGNATURE",
            eqBandsDb = listOf(1.5f, 1.0f, -1.0f, -2.5f, 0.0f, 1.0f, 2.5f, 3.0f, 4.0f, 4.5f),
            revealDetail = 0.72f,
            harmonicExciter = 0.56f,
            transientClarity = 0.48f,
            sideDetailBoost = 0.62f,
            stereoWidth = 1.42f,
            roomReflections = 0.34f,
            crossfeed = 0.28f,
            bassPunch = 0.28f,
            preAmpDb = -2.5f
        ),
        StudioMode(
            id = "studio_reference",
            name = "Studio Monitor",
            shortLabel = "STUDIO",
            tagline = "Balanced nearfield monitor staging with honest instrument separation",
            category = "REFERENCE",
            eqBandsDb = listOf(0.5f, 0.5f, -0.5f, -1.0f, 0.0f, 0.5f, 1.0f, 1.5f, 2.0f, 2.0f),
            revealDetail = 0.42f,
            harmonicExciter = 0.28f,
            transientClarity = 0.30f,
            sideDetailBoost = 0.32f,
            stereoWidth = 1.18f,
            roomReflections = 0.26f,
            crossfeed = 0.42f,
            bassPunch = 0.15f,
            preAmpDb = -1.5f
        ),
        StudioMode(
            id = "surround_3d",
            name = "3D Surround",
            shortLabel = "SURROUND",
            tagline = "Out-of-head binaural soundstage with wide stereo & room depth",
            category = "SPATIAL",
            eqBandsDb = listOf(2.0f, 1.5f, -0.5f, -2.0f, -0.5f, 0.5f, 2.0f, 2.5f, 3.5f, 4.0f),
            revealDetail = 0.60f,
            harmonicExciter = 0.48f,
            transientClarity = 0.38f,
            sideDetailBoost = 0.78f,
            stereoWidth = 1.72f,
            roomReflections = 0.62f,
            crossfeed = 0.36f,
            bassPunch = 0.35f,
            preAmpDb = -3.0f
        ),
        StudioMode(
            id = "air_shimmer",
            name = "Air & Shimmer",
            shortLabel = "AIR",
            tagline = "Opens crisp hi-hats, acoustic harmonics & breathless studio sparkle",
            category = "DETAIL",
            eqBandsDb = listOf(0.0f, 0.0f, -1.0f, -2.0f, 0.0f, 1.0f, 2.5f, 4.0f, 5.5f, 6.5f),
            revealDetail = 0.65f,
            harmonicExciter = 0.78f,
            transientClarity = 0.52f,
            sideDetailBoost = 0.58f,
            stereoWidth = 1.38f,
            roomReflections = 0.28f,
            crossfeed = 0.20f,
            bassPunch = 0.10f,
            preAmpDb = -3.5f
        ),
        StudioMode(
            id = "deep_sub",
            name = "Tight Sub",
            shortLabel = "SUB",
            tagline = "Controlled punchy low-end with crisp detail kept above the mix",
            category = "ENERGY",
            eqBandsDb = listOf(5.5f, 4.5f, 2.0f, -1.5f, -0.5f, 0.5f, 1.5f, 2.0f, 2.5f, 2.5f),
            revealDetail = 0.48f,
            harmonicExciter = 0.38f,
            transientClarity = 0.42f,
            sideDetailBoost = 0.36f,
            stereoWidth = 1.28f,
            roomReflections = 0.24f,
            crossfeed = 0.22f,
            bassPunch = 0.76f,
            preAmpDb = -4.0f
        ),
        StudioMode(
            id = "vocal_focus",
            name = "Vocal Focus",
            shortLabel = "VOCAL",
            tagline = "Intimate center vocals, acoustic guitar texture & clean breath detail",
            category = "DETAIL",
            eqBandsDb = listOf(-1.0f, -0.5f, -1.5f, -2.0f, 1.0f, 2.5f, 3.5f, 2.5f, 2.0f, 2.5f),
            revealDetail = 0.58f,
            harmonicExciter = 0.40f,
            transientClarity = 0.32f,
            sideDetailBoost = 0.22f,
            stereoWidth = 1.10f,
            roomReflections = 0.22f,
            crossfeed = 0.34f,
            bassPunch = 0.08f,
            preAmpDb = -2.0f
        ),
        StudioMode(
            id = "warm_analog",
            name = "Warm Analog",
            shortLabel = "ANALOG",
            tagline = "Smooth tape-like warmth with rich midrange body & gentle highs",
            category = "COLOR",
            eqBandsDb = listOf(2.5f, 2.5f, 1.5f, 0.0f, 0.5f, 1.0f, 0.5f, 0.0f, 1.0f, 1.5f),
            revealDetail = 0.50f,
            harmonicExciter = 0.30f,
            transientClarity = 0.20f,
            sideDetailBoost = 0.35f,
            stereoWidth = 1.24f,
            roomReflections = 0.40f,
            crossfeed = 0.46f,
            bassPunch = 0.42f,
            preAmpDb = -2.0f
        ),
        StudioMode(
            id = "late_night",
            name = "Late Night",
            shortLabel = "NIGHT",
            tagline = "Hear every tiny instrument clearly even at low, ear-safe volume",
            category = "DYNAMIC",
            eqBandsDb = listOf(3.0f, 2.5f, 0.5f, -1.5f, 0.5f, 1.5f, 2.0f, 2.5f, 3.5f, 3.5f),
            revealDetail = 0.88f,
            harmonicExciter = 0.45f,
            transientClarity = 0.28f,
            sideDetailBoost = 0.52f,
            stereoWidth = 1.32f,
            roomReflections = 0.30f,
            crossfeed = 0.48f,
            bassPunch = 0.32f,
            preAmpDb = -2.0f
        )
    )

    fun findMode(id: String): StudioMode? = STUDIO_MODES.find { it.id == id }
    fun findProfile(id: String): EarbudProfile =
        EARBUD_PROFILES.find { it.id == id } ?: EARBUD_PROFILES.first()

    /**
     * Combines mode EQ + earbud profile correction with safe clamping to ±12 dB.
     */
    fun combinedEqDb(settings: DspSettings): FloatArray {
        val profile = findProfile(settings.activeEarbudProfileId)
        return FloatArray(10) { i ->
            val user = settings.eqBandsDb.getOrElse(i) { 0f }
            val corr = profile.correctionDb.getOrElse(i) { 0f }
            (user + corr).coerceIn(-12f, 12f)
        }
    }

    /**
     * Calculates safe negative pre-amp gain to guarantee zero clipping before limiting.
     */
    fun effectivePreAmpDb(settings: DspSettings): Float {
        if (!settings.autoHeadroom) return settings.preAmpDb.coerceIn(-12f, 6f)
        val combined = combinedEqDb(settings)
        val maxBoost = combined.maxOrNull() ?: 0f
        val extra = (settings.harmonicExciter * 1.2f) + (settings.bassPunch * 1.4f) +
            (settings.revealDetail * 1.2f)
        val safe = -(maxBoost * 0.65f + extra * 0.4f).coerceIn(0f, 9f)
        return minOf(settings.preAmpDb, safe).coerceIn(-12f, 3f)
    }
}
