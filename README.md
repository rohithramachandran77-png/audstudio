# audstudio

**audstudio** (`v2.0.0`) is a studio-grade Android Atmos-style 3D spatial audio enhancer, equalizer, and tone-reactive amplifier lighting console for earbuds, AirPods, and Bluetooth earphones.

## What's New in v2.0.0 (Major Audio Quality & Lighting Rebuild)

- **Massive Sound Quality Fix**: Eliminated v1.2's `-8 dB` volume drop, double-stacked PreEQ+PostEQ harshness, and aggressive `tanh` exciter fuzz. Songs now play **fuller, warmer, louder, and crystal clear**.
- **Realistic 4-Channel Hadamard FDN Atmos Spatial Reverb**: Prime-length feedback delay network (`19–47 ms`) band-limited to `230 Hz – 4.2 kHz` with air damping for true lush cinema/concert-hall depth around your head without muddy bass or comb-filter phasing.
- **Binaural Head-Shadow ITD Crossfeed**: Keeps vocals anchored naturally in front while wide instruments soar around you (`mono-bass-safe` anchor below `125 Hz`).
- **Transparent Optical Mastering Limiter & Glue MBC**: Fixed `SystemFxController` (Spotify / YouTube Music / Apple Music) to use gentle mastering compression + `PresetReverb` + `Virtualizer` with zero pumping.
- **Colorful Tone-Reactive Amplifier Sound Lighting**:
  - Live **360° Atmos Sound Halo** reacting in real time to **Bass (SUB)**, **Vocals/Chords (MID)**, and **Hi-Hats/Air (AIR)**!
  - **5 Amplifier Lighting Themes**: `ATMOS` (Neon Cyan/Violet/Magenta), `AMP TUBE` (Warm Amber/Gold/Red), `AURORA` (Emerald/Teal/Indigo), `SPECTRUM` (Crimson/Gold/Aqua), and `MONO` (Pure Black & White).
  - Glowing amplifier edge strip, gradient LED spectrum bars, and live L/R VU meters.
- **8 Cleanly Retuned Modes**: *Atmos Cinema*, *Hidden Detail*, *Concert Hall*, *Studio Monitor*, *Cinema Bass*, *Silk & Air*, *Vocal Focus*, *Tube Warmth*.

## Build from Source

```bash
./gradlew assembleRelease
```

APKs are automatically built and published on GitHub Releases for every `v*` tag via GitHub Actions.
