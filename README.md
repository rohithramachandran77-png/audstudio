# audstudio

**audstudio** (`v1.2.0`) is a minimalist black & white Android audio enhancer and studio DSP engine designed to make mid-range earbuds, AirPods, and consumer Bluetooth earphones reveal **hidden micro-instrument details** and deliver an **out-of-head studio surround experience**.

## What's New in v1.2.0

- **All 8 Modes Upgraded to High-Spec V1.2 Tuning**: Stronger micro-detail lift, sharper transient clarity, richer 2.8 kHz+ harmonic air, wider mono-bass-safe M/S stage (up to **220%**), and deeper 4-tap room reflections.
- **Master Mode Intensity Control (`50%–150%`)**: One slider scales every active mode's EQ, micro-detail, air, bass punch, and surround power.
- **Full Phone Music Library (`SONGS` tab)**: Scans all `MP3`, `FLAC`, `WAV`, `AAC`, and `M4A` songs on your device via `MediaStore` with instant search and 1-tap playback through the v1.2 float DSP engine.
- **Live Streaming App Sync**: Detects active streaming apps (**Spotify, YouTube Music, Apple Music, JioSaavn, Gaana, Wynk, Amazon Music, SoundCloud, TIDAL**, etc.) via `NotificationListenerService` + `MediaSessionManager`, showing live song/artist metadata and remote **Prev / Play-Pause / Next** controls while System FX enhances the output.
- **Automatic v1.0 → v1.2 Migration**: Existing installs automatically upgrade to the boosted v1.2 mode specifications on first launch.

## v1.2 Mode Specifications

| Mode | Tier | Reveal Detail | Harmonic Air | Transient | Side Boost | Width | Room / Sub |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **Hidden Detail** | `V1.2 · ULTRA` | 92% | 78% | 74% | 88% | 165% | Room 48% |
| **Studio Monitor** | `V1.2 · PRO` | 68% | 52% | 58% | 58% | 138% | Room 40% |
| **3D Surround** | `V1.2 · MAX` | 84% | 72% | 64% | 96% | 195% | Room 82% |
| **Air & Shimmer** | `V1.2 · HI-AIR` | 86% | 95% | 76% | 82% | 162% | Room 44% |
| **Tight Sub** | `V1.2 · BASS+` | 72% | 62% | 68% | 62% | 150% | Sub 95% |
| **Vocal Focus** | `V1.2 · HD` | 82% | 66% | 58% | 42% | 130% | Room 34% |
| **Warm Analog** | `V1.2 · TUBE` | 74% | 56% | 44% | 60% | 148% | Sub 64% |
| **Late Night** | `V1.2 · MAX DTL` | 98% | 68% | 52% | 78% | 156% | Sub 50% |

## Dual Audio Architecture

1. **Built-in Studio PCM Player**: High-precision real-time stereo DSP chain (`Auto-Headroom Pre-Amp → Sub-Bass Harmonic Punch → 10-Band RBJ EQ → Mono-Bass-Safe M/S Matrix → Upward Micro-Detail Compressor → Transient Shaper → 2.8 kHz Harmonic Exciter → Crossfeed & 4-Tap Early Reflections → Analog Soft Limiter`).
2. **System-Wide Audio FX Service**: Attaches Android `DynamicsProcessing` (API 28+: 10-band PreEQ + 3-band detail MBC + PostEQ + Limiter) + `Virtualizer` to external streaming apps (with fallback to `Equalizer` / `BassBoost` / `LoudnessEnhancer` and Legacy Session 0 mode).

## Build from Source

```bash
./gradlew assembleRelease
```

APKs are automatically built and published on GitHub Releases for every `v*` tag via GitHub Actions.
