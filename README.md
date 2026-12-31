# audstudio

**audstudio** is a minimalist black & white Android audio enhancer and studio DSP engine designed to make mid-range earbuds, AirPods, and consumer Bluetooth earphones reveal **hidden micro-instrument details** and deliver an **out-of-head studio surround experience**.

## Why Mid-Range Earbuds Hide Small Instruments

Based on acoustic research into consumer IEMs/earbuds and Bluetooth codecs:
1. **Mid-bass masking (125–250 Hz)** covers subtle guitar plucks, reverb tails, backing vocals, and soft percussion.
2. **Loudness-war compression** flattens quiet ambient instruments below dominant vocals/kicks.
3. **In-head stereo isolation** lacks natural room early reflections and acoustic crossfeed, while subtle panned layers hide in the **Side (`L − R`)** channel.
4. **Treble roll-off (8–16 kHz)** over Bluetooth SBC/AAC removes air, shimmer, and string overtones.

## Key Features

- **Hidden Instrument Detail Engine**
  - **Upward Micro-Detail Lift**: Parallel low-level dynamics bring quiet plucks, pads, and reverb tails forward without clipping loud peaks.
  - **Aural Harmonic Exciter**: High-passed soft saturation above 3.2 kHz restores crisp air and hi-hat sparkle lost on budget drivers and Bluetooth codecs.
  - **Transient Clarity Shaper**: Fast-vs-slow envelope detector highlights acoustic pluck edges and subtle drum ghost hits.
  - **Side-Channel Separation (`M/S`)**: Independently reveals stereo-panned backing instruments hidden in the `L − R` field.
- **Studio Surround Field**: Mid/Side stereo widening, nearfield monitor crossfeed (~0.32 ms ITD LPF), and 4-tap decorrelated studio early reflections.
- **10-Band Customizable Equalizer**: Precision RBJ biquad faders (`31 Hz – 16 kHz`), live bezier response curve, auto-headroom pre-amp guard, **5 earbud correction curves** (*Mid-Range Earbuds*, *AirPods / Open-Fit*, *Bass-Heavy IEMs*, *Bluetooth SBC/AAC*, *Flat Reference*), and saveable custom presets.
- **8 Studio Modes**: *Hidden Detail*, *Studio Monitor*, *3D Surround*, *Air & Shimmer*, *Tight Sub*, *Vocal Focus*, *Warm Analog*, *Late Night* (plus full custom tuning).
- **Dual Audio Engine**:
  - **Built-in Studio PCM Player**: Opens any local song (`MP3`, `FLAC`, `WAV`, `AAC`, `M4A`, `OGG`) and includes a built-in procedural **Studio Reference Demo Track** for instant A/B testing of hidden instruments.
  - **System-Wide Audio FX Service**: Attaches Android `DynamicsProcessing` (API 28+: 10-band PreEQ + 3-band MBC + PostEQ + Limiter) + `Virtualizer` (with automatic fallback to `Equalizer` / `BassBoost` / `LoudnessEnhancer`) to Spotify, YouTube Music, Apple Music, and optional Legacy Global Mix (Session 0).
- **Pure Black & White Monochrome Theme**: OLED `#050505` matte hardware UI with `#FFFFFF` inverted active states, live 32-band FFT spectrum analyzer, L/R meters, and stereo field radar.

## Build from Source

```bash
./gradlew assembleRelease
```

The signed APK is generated at `app/build/outputs/apk/release/app-release.apk`.

## GitHub Actions APK Builds

Every push to `main` builds both `audstudio-release.apk` and `audstudio-debug.apk` as downloadable workflow artifacts. Pushing a `v*` tag automatically publishes a GitHub Release with attached APKs.
