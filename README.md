<div align="center">
<img src="assets/banner.png" alt="Ultrasonic — modern Android music player" width="100%">

# Ultrasonic

**A modern, open-source Android music player — YouTube Music streaming, local library, synced lyrics, Liquid Glass UI, widgets, and AI-powered tools.**

[![Latest release](https://img.shields.io/github/v/release/Rayet63/Ultrasonic-?label=release&color=2563eb)](https://github.com/Rayet63/Ultrasonic-/releases)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-16a34a)](LICENSE)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3ddc84?logo=android&logoColor=white)](#requirements)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7f52ff?logo=kotlin&logoColor=white)](#tech-stack)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285f4?logo=jetpackcompose&logoColor=white)](#tech-stack)

[Download](#download) · [Features](#features) · [Build from source](#building-from-source) · [Project layout](#project-structure) · [Credits](#credits--license) · [Issues](https://github.com/Rayet63/Ultrasonic-/issues)

</div>

---

## Download

Get the latest APK from the **[Releases page](https://github.com/Rayet63/Ultrasonic-/releases)**.

| Version | APK | Size | Requires |
|---|---|---|---|
| **v2.0.0** (latest) | [`Ultrasonic.v2.0.0.apk`](https://github.com/Rayet63/Ultrasonic-/releases/download/v2.0.0/Ultrasonic.v2.0.0.apk) | ~40 MB | Android 8.0+ (API 26) |

- Package: `com.ultrasonic.music`
- Version: `2.0.0`
- `minSdk 26`, `targetSdk 36`, `compileSdk 37`

## What is Ultrasonic?

Ultrasonic is a full-featured music player for Android written in **Kotlin** with **Jetpack Compose**. It combines a local music library with YouTube Music streaming, brings its own synced-lyrics engine and audio processing pipeline, and wraps everything in a **Liquid Glass** interface. Optional integrations (Last.fm, ListenBrainz, Supabase account sync, Spotify playlist import, AI tools) can be configured from the app's settings.

## Features

### Playback
- **YouTube Music / YouTube streaming** via the bundled `innertube` client — search, browse, playlists, albums, artists and charts.
- **Local library playback** — scan local audio files and folders, edit tags, read audio properties, and play through Media3 / ExoPlayer.
- **Downloads & offline cache** — download streamed tracks for offline playback and manage cache playlists.
- **Queue & playback controls** — shuffle, repeat, sleep timer, playback speed, tempo/pitch, silence skipping, and normalization.
- **Equalizer** — parametric EQ, presets and AutoEQ-style profiles.
- **Automix & DJ tools** — crossfade/Automix, BPM and musical-key detection, dual-deck style DJ controls.

### Library & discovery
- Library tabs for **songs, albums, artists, playlists and local folders**.
- **Liked songs**, auto-generated playlists (Daily Discover, etc.), cache playlists and local/online playlists.
- **Home feed** with configurable section order and backgrounds; **Explore**, **Charts**, **New releases**, **Moods & genres**, **Top playlists** and **Browse**.
- **Online + local search**, listening **history** and listening **stats**.
- **Ultrasonic Wrapped** — yearly listening recap.
- **Song recognition** — identify music playing around you (Shazam-style audio signature) with recognition history.
- **Playlist import** — bring in Spotify liked songs and playlists, plus a universal playlist importer.
- **JioSaavn** and **Tidal** sources are wired in as additional integrations.

### Lyrics & translation
- **Time-synced lyrics** with multiple providers: LRCLIB, BetterLyrics, Musixmatch, Paxsenix, YouLyPlus and SimpMusic.
- **Romanization** and **translation** (including DeepL, with your own API key).
- Lyrics in the **Now Playing** screen, full-screen lyrics, **lyrics widgets**, lyrics for **Android Auto** and lock/AOD display.

### Personalization
- **Liquid Glass UI** powered by a vendored copy of [Kyant0/backdrop](https://github.com/Kyant0/backdrop).
- Theme packs, **player themes**, **home backgrounds**, **fonts**, **app icon** picker, glass-effect tuning and ambient glow/AOD mode.
- **Home screen widgets** — Now Playing, Turntable, Lyrics, and compact square/wide layouts (all configurable).

### Integrations & accounts
- **Last.fm scrobbling** and **ListenBrainz** support.
- **Listen Together** — synchronized listening rooms, with a bundled Cloudflare Worker server in `listen-together-server/`.
- **Canvas artwork & artist videos** — animated album canvases (Apple Music, Tidal, ViVi-style) and artist video support.
- **Cast** (in the `gms` build flavor; requires Google Play Services) and **Android Auto** media browsing.
- **Optional Supabase account** — login, cloud backup & restore, admin panel, in-app suggestions/bug reports and update news.
- **AI tools** — AI playlist modification and lyrics translation using your own **OpenRouter**, **Mistral** or **DeepL** API key set in Settings → AI (keys are never shipped in the app).

## Tech stack

| Area | Library / tool |
|---|---|
| Language & build | Kotlin 2.3.10, Android Gradle Plugin 9.2.1, Gradle wrapper, KSP |
| UI | Jetpack Compose 1.10.2, Material 3, custom Liquid Glass components |
| Playback | AndroidX Media3 / ExoPlayer 1.7.1, MediaSession |
| DI & async | Hilt 2.59.1, Kotlin Coroutines 1.10.2 |
| Data | Room 2.8.4, DataStore 1.2.0, kotlinx.serialization/JSON, Protobuf |
| Networking | Ktor 3.4.0, Coil 3.3.0 |
| Media extraction | NewPipeExtractor v0.25.2, bundled InnerTube client |
| Native | C++ / NDK 27 (`vibrafp`, FFTW), QuickJS-based JS solver bundles |

## Project structure

```
Ultrasonic-/
├── app/                     Main Android app (UI, playback service, widgets, ViewModels, DB)
│   ├── src/main/kotlin/com/ultrasonic/music/
│   │   ├── ui/              Compose screens, components, theme, menus
│   │   ├── playback/        MusicService, queues, DJ/Automix, downloads, stream cache
│   │   ├── viewmodels/      Per-screen ViewModels
│   │   ├── eq/              Equalizer service & audio processing
│   │   ├── lyrics/          Lyrics coordination & providers glue
│   │   ├── recognition/     Song recognition (audio signature / Shazam)
│   │   ├── listentogether/  Listen Together client & protocol
│   │   ├── widget/          Home screen widgets & receivers
│   │   ├── api/ ai/         Supabase, OpenRouter, Mistral, DeepL, AI playlist tools
│   │   └── utils/           DataStore, scrobbling, importers, Tidal/stream helpers
│   ├── src/foss, src/gms    Flavor-specific code (Cast in gms only)
│   └── src/main/cpp/        Native audio/DSP code
├── innertube/               YouTube / YouTube Music InnerTube API client
├── spotify/                 Spotify auth & playlist import client
├── jiosaavn/                JioSaavn service integration
├── kugou/                   Kugou lyrics provider
├── lrclib/ betterlyrics/    Lyrics providers
├── musixmatchlyrics/ paxsenixlyrics/ youlyplus/ simpmusic/
├── lastfm/                  Last.fm API client
├── canvas/ applecanvas/ vivimusiccanvas/   Animated artwork providers
├── artistvideo/             Artist music videos
├── shazamkit/               Audio fingerprinting / song recognition
├── spine/                   Lightweight module helper library
├── listen-together-server/  Cloudflare Worker server for Listen Together
├── assets/ app_icons/       Branding assets
├── version.properties       Single source of truth for versionName/versionCode
└── .github/                 Workflows, issue templates, contributing guide
```

## Building from source

### Requirements
- **JDK 21**
- **Android Studio** (latest stable) or the Android command-line SDK
- Android SDK platform **37** (compileSdk 37) and NDK **27.0.12077973** (Gradle will prompt/install via SDK Manager)
- No submodules or manual codegen — Gradle handles everything, including protobuf codegen.

### Quick start

```bash
git clone https://github.com/Rayet63/Ultrasonic-.git
cd Ultrasonic-
./gradlew assembleUniversalFossDebug
```

The debug APK is written to `app/build/outputs/apk/universalFoss/debug/`.

### Build flavors

The app has two flavor dimensions:

| Dimension | Values |
|---|---|
| ABI | `universal`, `arm64`, `armeabi`, `x86`, `x86_64` |
| Variant | `foss` (no Google Play Services), `gms` (Cast support) |

Examples:

```bash
./gradlew assembleArm64FossRelease      # arm64 release, FOSS
./gradlew assembleUniversalGmsRelease   # universal release, with Cast
./gradlew assembleUniversalFossDebug    # quick debug build
```

### Signing a release build

Release signing material is **never** committed. Create `app/keystore/release.keystore` and provide credentials via environment variables or your gitignored `local.properties`:

| Variable | Purpose |
|---|---|
| `STORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Signing key alias |
| `KEY_PASSWORD` | Signing key password |

Debug builds use `~/.android/debug.keystore` (or `app/persistent-debug.keystore` if you create one).

### Configuration (optional)

Copy `.env.example` to `.env` (or put the values in `local.properties` / environment variables) to enable optional services:

| Variable | Used for |
|---|---|
| `LASTFM_API_KEY`, `LASTFM_SECRET` | Last.fm scrobbling |
| `ADMIN_PASSWORD` | Admin panel in the app |
| `SUPABASE_URL`, `SUPABASE_PUBLISHABLE_KEY`, `SUPABASE_SECRET_KEY`, `SUPABASE_JWKS_URL` | Optional Supabase account / backup / admin features |

The project builds without these values; the related screens simply show as not configured. Never commit `.env`, `local.properties`, keystores or real secret keys.

### Versioning

Versions live in `version.properties` (`VERSION_MAJOR`, `VERSION_MINOR`, `VERSION_PATCH`). `app/build.gradle.kts` derives `versionName` and `versionCode` (`MAJOR * 10000 + MINOR * 100 + PATCH`) automatically — do not hand-edit `versionCode`. A `bumpVersion` Gradle task is available for bumping.

### Tests

Unit tests live in `app/src/test` and module `src/test` directories. Run them with:

```bash
./gradlew testUniversalFossDebugUnitTest
```

## Permissions & privacy

- Storage / media permissions are used to scan and play local music; network permissions power streaming, lyrics, artwork and optional accounts.
- Foreground-service and notification permissions keep playback and downloads alive in the background.
- Optional features such as song recognition may request microphone access only when you start listening for a song.
- The full list of declared permissions is in [`app/src/main/AndroidManifest.xml`](app/src/main/AndroidManifest.xml).

Ultrasonic does not bundle API keys for AI, Last.fm, Supabase or other third-party services beyond client configuration required for optional features. Use your own keys via the configuration above or in-app settings.

## Credits & license

Ultrasonic is free software licensed under the **[GNU General Public License v3.0](LICENSE)**. If you redistribute or modify the app, keep the license and the copyright notices in the source files.

Ultrasonic is an app that brings the best features of both BeatWave and LastWave together in one single app — a hybrid with equal contribution from both parent projects, not a rebrand:

- **BeatWave** — parent project; contributed its Liquid Glass UI, YouTube Music streaming client, playback features and synced-lyrics experience
- **LastWave** — parent project; contributed the core music player architecture, library foundation, Last.fm integration and UI/UX patterns
- [InnerTune](https://github.com/z-huang/InnerTune), [vivi-music](https://github.com/vivizzz007/vivi-music) and [CONVX](https://github.com/cosmictaserdev-creator/Convx) — YouTube Music client, UI and player lineage
- [NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor) — streaming extraction
- [Kyant0/backdrop](https://github.com/Kyant0/backdrop) — Liquid Glass backdrop rendering (vendored under `ui/component/backdrop/`)
- [Better Lyrics](https://github.com/better-lyrics/better-lyrics), [SimpMusic](https://github.com/maxrave-dev/SimpMusic) and [YouLyPlus](https://github.com/ibratabian17/YouLyPlus) — synced lyrics providers and styling
- [Monochrome](https://github.com/monochrome-music/monochrome) — animated visualizer canvas inspiration
- The upstream [Ultrasonic](https://github.com/vortexapps67/Ultrasonic) project and all contributors
- All third-party libraries listed in `gradle/libs.versions.toml`

Ultrasonic is not affiliated with, endorsed by, or sponsored by YouTube, Google, Spotify, JioSaavn, Tidal, Last.fm or any other service it integrates with. Those names are trademarks of their respective owners.

## Links

- **Releases:** https://github.com/Rayet63/Ultrasonic-/releases
- **Issues:** https://github.com/Rayet63/Ultrasonic-/issues
- **Discussions:** https://github.com/Rayet63/Ultrasonic-/discussions
- **Contributing guide:** [.github/CONTRIBUTING.md](.github/CONTRIBUTING.md)
