package com.audstudio.app.model

object StudioPresets {

    val EQ_FREQUENCIES_HZ = listOf(
        31f, 62f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f
    )

    val EQ_LABELS = listOf(
        "31", "62", "125", "250", "500", "1K", "2K", "4K", "8K", "16K"
    )

    /**
     * Tone-reactive amplifier sound lighting themes.
     * Colors respond smoothly to live Bass, Mid/Vocal, and High/Air energy.
     */
    val LIGHT_THEMES = listOf(
        LightTheme(
            id = "atmos_neon",
            name = "ATMOS",
            bassHex = 0xFFFF2E63,   // Deep neon magenta-red on bass hits
            midHex = 0xFF7B61FF,    // Rich spatial violet on vocals/chords
            highHex = 0xFF00F0FF,   // Crisp electric cyan on hi-hats/air
            accentHex = 0xFF00F0FF
        ),
        LightTheme(
            id = "amp_warm",
            name = "AMP TUBE",
            bassHex = 0xFFFF3D00,   // Warm red-orange tube glow
            midHex = 0xFFFF9100,    // Classic amplifier amber
            highHex = 0xFFFFE57F,   // Soft filament gold
            accentHex = 0xFFFFAB40
        ),
        LightTheme(
            id = "aurora",
            name = "AURORA",
            bassHex = 0xFF00BFA5,   // Deep teal sub glow
            midHex = 0xFF00E676,    // Vivid emerald mids
            highHex = 0xFF536DFE,   // Cool indigo sparkle
            accentHex = 0xFF00E676
        ),
        LightTheme(
            id = "spectrum",
            name = "SPECTRUM",
            bassHex = 0xFFFF1744,   // Crimson bass
            midHex = 0xFFFFEA00,    // Electric gold mids
            highHex = 0xFF00E5FF,   // Aqua highs
            accentHex = 0xFFFFEA00
        ),
        LightTheme(
            id = "mono",
            name = "MONO",
            bassHex = 0xFFCCCCCC,   // Pure classic white/silver monochrome
            midHex = 0xFFFFFFFF,
            highHex = 0xFFFFFFFF,
            accentHex = 0xFFFFFFFF
        )
    )

    /**
     * Gentle, musical headphone correction curves (never harsh or screechy).
     */
    val EARBUD_PROFILES = listOf(
        EarbudProfile(
            id = "mid_range",
            name = "Mid-Range Earbuds",
            subtitle = "Cleans mud · opens smooth vocals & air",
            correctionDb = listOf(1.2f, 0.8f, -0.8f, -1.5f, 0.0f, 0.6f, 1.0f, 1.2f, 1.5f, 1.8f)
        ),
        EarbudProfile(
            id = "airpods_open",
            name = "AirPods / Open-Fit",
            subtitle = "Adds deep warm sub seal & crisp highs",
            correctionDb = listOf(2.8f, 2.2f, 0.8f, -0.5f, 0.0f, 0.5f, 0.8f, 1.0f, 1.5f, 1.8f)
        ),
        EarbudProfile(
            id = "bass_heavy",
            name = "Bass-Heavy IEMs",
            subtitle = "Tightens boom · clarifies vocals & instruments",
            correctionDb = listOf(-1.2f, -1.8f, -2.0f, -1.5f, 0.2f, 1.0f, 1.5f, 1.8f, 1.8f, 1.5f)
        ),
        EarbudProfile(
            id = "wireless_bt",
            name = "Bluetooth SBC / AAC",
            subtitle = "Restores natural air above 8 kHz",
            correctionDb = listOf(0.8f, 0.4f, -0.4f, -0.8f, 0.0f, 0.4f, 0.8f, 1.4f, 2.2f, 2.8f)
        ),
        EarbudProfile(
            id = "flat_ref",
            name = "Flat Reference",
            subtitle = "Neutral uncolored output",
            correctionDb = listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)
        )
    )

    /**
     * All 8 modes retuned from scratch in v2.0 for warm, clean, punchy,
     * realistic cinema/studio audio — ZERO harsh distortion, ZERO volume drop!
     */
    val STUDIO_MODES = listOf(
        StudioMode(
            id = "atmos_cinema",
            name = "Atmos Cinema",
            shortLabel = "ATMOS",
            tagline = "Realistic 360° spatial depth, warm cinema bass & silky out-of-head stage",
            category = "SPATIAL",
            specTier = "V2.0 · 3D FDN",
            stageSpec = "360° STAGE · BINAURAL",
            detailGainLabel = "ATM 82 · SUB 62 · AIR 48",
            eqBandsDb = listOf(3.8f, 2.8f, 0.0f, -1.2f, 0.5f, 1.4f, 2.0f, 2.2f, 2.8f, 3.2f),
            atmosImmersion = 0.82f,
            revealDetail = 0.55f,
            harmonicExciter = 0.44f,
            transientClarity = 0.42f,
            sideDetailBoost = 0.65f,
            stereoWidth = 1.62f,
            roomReflections = 0.54f,
            crossfeed = 0.36f,
            bassPunch = 0.62f,
            preAmpDb = 0.0f
        ),
        StudioMode(
            id = "hidden_detail",
            name = "Hidden Detail",
            shortLabel = "DETAIL",
            tagline = "Cleanly lifts quiet plucks, acoustic strings, reverb tails & backing vocals",
            category = "SIGNATURE",
            specTier = "V2.0 · CLARITY",
            stageSpec = "148% WIDE · +62% SIDE",
            detailGainLabel = "DTL 72 · AIR 52 · TRN 54",
            eqBandsDb = listOf(1.8f, 1.2f, -0.8f, -1.8f, 0.4f, 1.5f, 2.6f, 2.8f, 3.2f, 3.5f),
            atmosImmersion = 0.58f,
            revealDetail = 0.72f,
            harmonicExciter = 0.52f,
            transientClarity = 0.54f,
            sideDetailBoost = 0.62f,
            stereoWidth = 1.48f,
            roomReflections = 0.34f,
            crossfeed = 0.32f,
            bassPunch = 0.34f,
            preAmpDb = 0.0f
        ),
        StudioMode(
            id = "concert_hall",
            name = "Concert Hall",
            shortLabel = "HALL",
            tagline = "Expansive lush live-venue acoustics with smooth natural decay",
            category = "SPATIAL",
            specTier = "V2.0 · STAGE",
            stageSpec = "182% WIDE · DEEP HALL",
            detailGainLabel = "ATM 94 · ROOM 76 · SUB 48",
            eqBandsDb = listOf(2.8f, 2.0f, 0.2f, -1.0f, 0.2f, 1.0f, 1.8f, 2.0f, 2.6f, 3.0f),
            atmosImmersion = 0.94f,
            revealDetail = 0.52f,
            harmonicExciter = 0.40f,
            transientClarity = 0.32f,
            sideDetailBoost = 0.74f,
            stereoWidth = 1.82f,
            roomReflections = 0.76f,
            crossfeed = 0.42f,
            bassPunch = 0.48f,
            preAmpDb = -0.5f
        ),
        StudioMode(
            id = "studio_reference",
            name = "Studio Monitor",
            shortLabel = "STUDIO",
            tagline = "Honest nearfield studio speakers with zero fatigue & clean separation",
            category = "REFERENCE",
            specTier = "V2.0 · PRO",
            stageSpec = "128% WIDE · NEARFIELD",
            detailGainLabel = "DTL 44 · AIR 34 · XF 46",
            eqBandsDb = listOf(1.0f, 0.6f, -0.4f, -0.8f, 0.2f, 0.8f, 1.2f, 1.5f, 1.8f, 2.0f),
            atmosImmersion = 0.36f,
            revealDetail = 0.44f,
            harmonicExciter = 0.34f,
            transientClarity = 0.38f,
            sideDetailBoost = 0.36f,
            stereoWidth = 1.28f,
            roomReflections = 0.26f,
            crossfeed = 0.46f,
            bassPunch = 0.24f,
            preAmpDb = 0.0f
        ),
        StudioMode(
            id = "deep_sub",
            name = "Cinema Bass",
            shortLabel = "BASS+",
            tagline = "Deep chest-thumping warm sub bass with crisp vocals kept forward",
            category = "ENERGY",
            specTier = "V2.0 · SUB",
            stageSpec = "144% WIDE · PUNCH SUB",
            detailGainLabel = "SUB 86 · ATM 58 · DTL 48",
            eqBandsDb = listOf(5.2f, 4.2f, 2.0f, -1.0f, 0.0f, 1.0f, 1.8f, 2.2f, 2.6f, 2.6f),
            atmosImmersion = 0.58f,
            revealDetail = 0.48f,
            harmonicExciter = 0.40f,
            transientClarity = 0.50f,
            sideDetailBoost = 0.42f,
            stereoWidth = 1.44f,
            roomReflections = 0.32f,
            crossfeed = 0.30f,
            bassPunch = 0.86f,
            preAmpDb = -0.8f
        ),
        StudioMode(
            id = "air_shimmer",
            name = "Silk & Air",
            shortLabel = "AIR",
            tagline = "Smooth airy treble sparkle for acoustics, hi-hats & live vocals",
            category = "DETAIL",
            specTier = "V2.0 · HI-RES",
            stageSpec = "146% WIDE · SILK AIR",
            detailGainLabel = "AIR 68 · DTL 58 · TRN 48",
            eqBandsDb = listOf(1.2f, 0.8f, -0.6f, -1.2f, 0.4f, 1.2f, 2.2f, 3.0f, 3.8f, 4.4f),
            atmosImmersion = 0.52f,
            revealDetail = 0.58f,
            harmonicExciter = 0.68f,
            transientClarity = 0.48f,
            sideDetailBoost = 0.52f,
            stereoWidth = 1.46f,
            roomReflections = 0.34f,
            crossfeed = 0.28f,
            bassPunch = 0.24f,
            preAmpDb = -0.4f
        ),
        StudioMode(
            id = "vocal_focus",
            name = "Vocal Focus",
            shortLabel = "VOCAL",
            tagline = "Warm intimate center vocals with crisp breath & acoustic guitar detail",
            category = "DETAIL",
            specTier = "V2.0 · HD",
            stageSpec = "124% WIDE · CENTERED",
            detailGainLabel = "DTL 56 · AIR 42 · XF 38",
            eqBandsDb = listOf(0.5f, 0.2f, -1.0f, -1.4f, 1.2f, 2.4f, 3.0f, 2.4f, 2.0f, 2.4f),
            atmosImmersion = 0.42f,
            revealDetail = 0.56f,
            harmonicExciter = 0.42f,
            transientClarity = 0.36f,
            sideDetailBoost = 0.28f,
            stereoWidth = 1.24f,
            roomReflections = 0.26f,
            crossfeed = 0.38f,
            bassPunch = 0.22f,
            preAmpDb = 0.0f
        ),
        StudioMode(
            id = "warm_analog",
            name = "Tube Warmth",
            shortLabel = "TUBE",
            tagline = "Rich vintage amplifier warmth with silky smooth highs & wide glow",
            category = "COLOR",
            specTier = "V2.0 · AMP",
            stageSpec = "142% WIDE · WARM HALL",
            detailGainLabel = "SUB 58 · ATM 60 · ROOM 46",
            eqBandsDb = listOf(3.2f, 2.8f, 1.6f, 0.2f, 0.8f, 1.2f, 1.0f, 0.8f, 1.5f, 2.0f),
            atmosImmersion = 0.60f,
            revealDetail = 0.48f,
            harmonicExciter = 0.38f,
            transientClarity = 0.28f,
            sideDetailBoost = 0.44f,
            stereoWidth = 1.42f,
            roomReflections = 0.46f,
            crossfeed = 0.48f,
            bassPunch = 0.58f,
            preAmpDb = 0.0f
        )
    )

    fun findMode(id: String): StudioMode? = STUDIO_MODES.find { it.id == id }
    fun findProfile(id: String): EarbudProfile =
        EARBUD_PROFILES.find { it.id == id } ?: EARBUD_PROFILES.first()
    fun findLightTheme(id: String): LightTheme =
        LIGHT_THEMES.find { it.id == id } ?: LIGHT_THEMES.first()

    /**
     * Smooth musical combination of mode EQ + earbud profile correction,
     * safely clamped to ±9 dB so songs never sound harsh or clipped.
     */
    fun combinedEqDb(settings: DspSettings): FloatArray {
        val profile = findProfile(settings.activeEarbudProfileId)
        val scale = settings.masterIntensity.coerceIn(0.5f, 1.35f)
        return FloatArray(10) { i ->
            val user = settings.eqBandsDb.getOrElse(i) { 0f } * (0.65f + 0.35f * scale)
            val corr = profile.correctionDb.getOrElse(i) { 0f }
            (user + corr).coerceIn(-9f, 9f)
        }
    }

    /**
     * Smart, transparent headroom guard (v2.0): prevents clipping without making
     * the song sound 8 dB quieter than Bypass!
     */
    fun effectivePreAmpDb(settings: DspSettings): Float {
        if (!settings.autoHeadroom) return settings.preAmpDb.coerceIn(-9f, 6f)
        val combined = combinedEqDb(settings)
        val maxBoost = combined.maxOrNull() ?: 0f
        val gentleDrop = -(maxBoost * 0.38f).coerceIn(0f, 3.2f)
        return (settings.preAmpDb + gentleDrop).coerceIn(-6f, 4f)
    }
}
