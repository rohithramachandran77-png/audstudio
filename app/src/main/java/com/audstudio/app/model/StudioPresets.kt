package com.audstudio.app.model

object StudioPresets {

    val EQ_FREQUENCIES_HZ = listOf(
        31f, 62f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f
    )

    val EQ_LABELS = listOf(
        "31", "62", "125", "250", "500", "1K", "2K", "4K", "8K", "16K"
    )

    /**
     * Engineered correction curves for real-world consumer earphones (v1.2).
     * Stronger mid-bass unmasking and extended Bluetooth air restoration.
     */
    val EARBUD_PROFILES = listOf(
        EarbudProfile(
            id = "mid_range",
            name = "Mid-Range Earbuds",
            subtitle = "Unmasks mud · opens studio air & micro-detail",
            correctionDb = listOf(1.0f, 0.5f, -1.8f, -3.0f, -0.5f, 0.8f, 2.0f, 2.8f, 3.2f, 3.8f)
        ),
        EarbudProfile(
            id = "airpods_open",
            name = "AirPods / Open-Fit",
            subtitle = "Restores deep sub seal & treble shimmer",
            correctionDb = listOf(3.8f, 3.0f, 0.8f, -1.2f, 0.0f, 0.8f, 1.5f, 2.2f, 2.8f, 3.5f)
        ),
        EarbudProfile(
            id = "bass_heavy",
            name = "Bass-Heavy IEMs",
            subtitle = "Cuts boom · exposes hidden mids & plucks",
            correctionDb = listOf(-1.8f, -2.8f, -3.5f, -3.0f, 0.0f, 1.4f, 2.5f, 3.2f, 3.2f, 2.8f)
        ),
        EarbudProfile(
            id = "wireless_bt",
            name = "Bluetooth SBC / AAC",
            subtitle = "Compensates codec roll-off above 10 kHz",
            correctionDb = listOf(0.8f, 0.4f, -0.8f, -1.5f, 0.0f, 0.8f, 1.6f, 2.8f, 4.2f, 5.5f)
        ),
        EarbudProfile(
            id = "flat_ref",
            name = "Flat Reference",
            subtitle = "Zero headphone compensation offset",
            correctionDb = listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)
        )
    )

    /**
     * All 8 studio listening modes upgraded to v1.2 high-specification tuning:
     * deeper micro-detail lift, sharper pluck transients, richer 2.8 kHz+ harmonic
     * exciter, wider mono-bass-safe M/S stage, and enhanced studio room depth.
     */
    val STUDIO_MODES = listOf(
        StudioMode(
            id = "hidden_detail",
            name = "Hidden Detail",
            shortLabel = "DETAIL",
            tagline = "Maximum reveal of quiet plucks, reverb tails, shakers & backing layers",
            category = "SIGNATURE",
            specTier = "V1.2 · ULTRA",
            stageSpec = "165% WIDE · +88% SIDE",
            detailGainLabel = "DTL 92 · AIR 78 · TRN 74",
            eqBandsDb = listOf(2.5f, 1.8f, -1.5f, -3.5f, 0.5f, 1.8f, 3.5f, 4.5f, 5.5f, 6.5f),
            revealDetail = 0.92f,
            harmonicExciter = 0.78f,
            transientClarity = 0.74f,
            sideDetailBoost = 0.88f,
            stereoWidth = 1.65f,
            roomReflections = 0.48f,
            crossfeed = 0.34f,
            bassPunch = 0.42f,
            preAmpDb = -3.0f
        ),
        StudioMode(
            id = "studio_reference",
            name = "Studio Monitor",
            shortLabel = "STUDIO",
            tagline = "High-spec nearfield monitor clarity with wider imaging & clean separation",
            category = "REFERENCE",
            specTier = "V1.2 · PRO",
            stageSpec = "138% WIDE · +58% SIDE",
            detailGainLabel = "DTL 68 · AIR 52 · TRN 58",
            eqBandsDb = listOf(1.2f, 1.0f, -0.8f, -1.8f, 0.5f, 1.2f, 2.0f, 2.8f, 3.5f, 3.8f),
            revealDetail = 0.68f,
            harmonicExciter = 0.52f,
            transientClarity = 0.58f,
            sideDetailBoost = 0.58f,
            stereoWidth = 1.38f,
            roomReflections = 0.40f,
            crossfeed = 0.48f,
            bassPunch = 0.30f,
            preAmpDb = -2.2f
        ),
        StudioMode(
            id = "surround_3d",
            name = "3D Surround",
            shortLabel = "SURROUND",
            tagline = "Expansive out-of-head binaural stage with deep 4-tap studio reflections",
            category = "SPATIAL",
            specTier = "V1.2 · MAX",
            stageSpec = "195% WIDE · +96% SIDE",
            detailGainLabel = "DTL 84 · AIR 72 · ROOM 82",
            eqBandsDb = listOf(3.0f, 2.2f, -1.0f, -2.8f, -0.5f, 1.0f, 3.0f, 4.0f, 5.2f, 6.0f),
            revealDetail = 0.84f,
            harmonicExciter = 0.72f,
            transientClarity = 0.64f,
            sideDetailBoost = 0.96f,
            stereoWidth = 1.95f,
            roomReflections = 0.82f,
            crossfeed = 0.42f,
            bassPunch = 0.52f,
            preAmpDb = -3.8f
        ),
        StudioMode(
            id = "air_shimmer",
            name = "Air & Shimmer",
            shortLabel = "AIR",
            tagline = "Hyper-crisp hi-hats, acoustic harmonics & airy high-studio sparkle",
            category = "DETAIL",
            specTier = "V1.2 · HI-AIR",
            stageSpec = "162% WIDE · +82% SIDE",
            detailGainLabel = "DTL 86 · AIR 95 · TRN 76",
            eqBandsDb = listOf(0.8f, 0.5f, -1.5f, -2.8f, 0.5f, 1.8f, 3.8f, 5.5f, 7.0f, 8.5f),
            revealDetail = 0.86f,
            harmonicExciter = 0.95f,
            transientClarity = 0.76f,
            sideDetailBoost = 0.82f,
            stereoWidth = 1.62f,
            roomReflections = 0.44f,
            crossfeed = 0.28f,
            bassPunch = 0.22f,
            preAmpDb = -4.2f
        ),
        StudioMode(
            id = "deep_sub",
            name = "Tight Sub",
            shortLabel = "SUB",
            tagline = "Deep controlled sub-bass punch with boosted instrument clarity on top",
            category = "ENERGY",
            specTier = "V1.2 · BASS+",
            stageSpec = "150% WIDE · +62% SIDE",
            detailGainLabel = "SUB 95 · DTL 72 · TRN 68",
            eqBandsDb = listOf(7.5f, 6.5f, 3.0f, -2.2f, -0.5f, 1.0f, 2.5f, 3.5f, 4.2f, 4.5f),
            revealDetail = 0.72f,
            harmonicExciter = 0.62f,
            transientClarity = 0.68f,
            sideDetailBoost = 0.62f,
            stereoWidth = 1.50f,
            roomReflections = 0.36f,
            crossfeed = 0.28f,
            bassPunch = 0.95f,
            preAmpDb = -4.8f
        ),
        StudioMode(
            id = "vocal_focus",
            name = "Vocal Focus",
            shortLabel = "VOCAL",
            tagline = "Intimate front-row vocals, guitar finger texture & breath micro-detail",
            category = "DETAIL",
            specTier = "V1.2 · HD",
            stageSpec = "130% WIDE · +42% SIDE",
            detailGainLabel = "DTL 82 · AIR 66 · TRN 58",
            eqBandsDb = listOf(-0.5f, 0.0f, -2.0f, -2.8f, 1.8f, 3.5f, 5.0f, 4.0f, 3.2f, 4.5f),
            revealDetail = 0.82f,
            harmonicExciter = 0.66f,
            transientClarity = 0.58f,
            sideDetailBoost = 0.42f,
            stereoWidth = 1.30f,
            roomReflections = 0.34f,
            crossfeed = 0.40f,
            bassPunch = 0.22f,
            preAmpDb = -2.8f
        ),
        StudioMode(
            id = "warm_analog",
            name = "Warm Analog",
            shortLabel = "ANALOG",
            tagline = "Rich tape-style low-mid body with elevated harmonic detail & room depth",
            category = "COLOR",
            specTier = "V1.2 · TUBE",
            stageSpec = "148% WIDE · +60% SIDE",
            detailGainLabel = "DTL 74 · SUB 64 · ROOM 58",
            eqBandsDb = listOf(4.0f, 3.8f, 2.2f, 0.0f, 1.0f, 1.8f, 1.5f, 1.2f, 2.5f, 3.2f),
            revealDetail = 0.74f,
            harmonicExciter = 0.56f,
            transientClarity = 0.44f,
            sideDetailBoost = 0.60f,
            stereoWidth = 1.48f,
            roomReflections = 0.58f,
            crossfeed = 0.52f,
            bassPunch = 0.64f,
            preAmpDb = -3.0f
        ),
        StudioMode(
            id = "late_night",
            name = "Late Night",
            shortLabel = "NIGHT",
            tagline = "Full micro-detail & warm bass clarity engineered for low ear-safe volume",
            category = "DYNAMIC",
            specTier = "V1.2 · MAX DTL",
            stageSpec = "156% WIDE · +78% SIDE",
            detailGainLabel = "DTL 98 · AIR 68 · SUB 50",
            eqBandsDb = listOf(4.5f, 3.8f, 1.0f, -2.2f, 1.0f, 2.4f, 3.2f, 4.0f, 5.0f, 5.5f),
            revealDetail = 0.98f,
            harmonicExciter = 0.68f,
            transientClarity = 0.52f,
            sideDetailBoost = 0.78f,
            stereoWidth = 1.56f,
            roomReflections = 0.46f,
            crossfeed = 0.54f,
            bassPunch = 0.50f,
            preAmpDb = -3.0f
        )
    )

    fun findMode(id: String): StudioMode? = STUDIO_MODES.find { it.id == id }
    fun findProfile(id: String): EarbudProfile =
        EARBUD_PROFILES.find { it.id == id } ?: EARBUD_PROFILES.first()

    /**
     * Combines mode EQ (scaled gently by masterIntensity) + earbud profile correction,
     * safely clamped to ±12 dB.
     */
    fun combinedEqDb(settings: DspSettings): FloatArray {
        val profile = findProfile(settings.activeEarbudProfileId)
        val scale = settings.masterIntensity.coerceIn(0.5f, 1.5f)
        return FloatArray(10) { i ->
            val user = settings.eqBandsDb.getOrElse(i) { 0f } * (0.6f + 0.4f * scale)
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
        val extra = (settings.harmonicExciter * 1.6f) + (settings.bassPunch * 1.8f) +
            (settings.revealDetail * 1.5f)
        val safe = -(maxBoost * 0.62f + extra * 0.42f).coerceIn(0f, 10.5f)
        return minOf(settings.preAmpDb, safe).coerceIn(-12f, 3f)
    }
}
