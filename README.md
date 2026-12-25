# NovaPlay

**Modern Material 3 OLED-dark video player, short-drama stream, HD music player with 5-band equalizer, subtitle studio, and lossless MP4/M4A trimmer for Android.**

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Media3](https://img.shields.io/badge/Media3%20ExoPlayer-1.5.1-009688)](https://developer.android.com/media/media3)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-informational)](https://apilevels.com)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

> **Suggested GitHub Repository Description**  
> *Modern Material 3 OLED-dark Android video & music player built with Kotlin, Jetpack Compose, and Media3 ExoPlayer — featuring a folder-first library, Fatafat vertical shorts, offline downloads, wireless TV casting, 5-band equalizer, subtitle studio, PIN privacy vault, and lossless video trimming with zero storage permissions.*
>
> **Suggested Topics**  
> `android` `kotlin` `jetpack-compose` `material3` `exoplayer` `media3` `video-player` `music-player` `equalizer` `subtitles` `room-database` `datastore` `hls-streaming` `picture-in-picture`

---

## Live Preview Links

- **Development Preview:** https://ais-dev-isgf7etw2fwncfplyj5crn-491734240910.asia-east1.run.app
- **Shared App Link:** https://ais-pre-isgf7etw2fwncfplyj5crn-491734240910.asia-east1.run.app

---

## Features

### Folder-First OLED Home (`Local`)
- Deep OLED-black canvas with electric-blue accents and unread/new badges.
- **Quick Tools Row:** Instant access to **All Videos**, **Privacy** (PIN-locked vault), **My Playlist**, **Music Player**, **File Transfer** (system Share sheet), and **Cleaner** (cache breakdown + Recycle Bin).
- **Segmented Carousel:** Switch between **New Show** (featured curated streams) and **Local History** (recently played cards with progress bars and duration badges).
- **List / Grid View Toggle** with sorting by Date, Name, Size, or Duration.
- **Folder Drill-Down:** Play, favorite, rename, lock to Privacy, add to playlist, trim/extract audio, share, or move items to the Recycle Bin.
- **Resume FAB:** One-tap floating electric-blue Play button to continue your last watched video immediately.

### Advanced Playback & Streaming
- Powered by **AndroidX Media3 ExoPlayer 1.5.1** with HLS (`.m3u8`), DASH (`.mpd`), MP4, MKV, WebM, MOV, and RTSP/HTTP(S) streaming support.
- **Decoder Fallback:** Automatic `HW+` / `HW` / `SW` modes with graceful HTTP error handling (403/404/network).
- **Touch Gestures:**
  - Left vertical swipe: Brightness
  - Right vertical swipe: Volume
  - Horizontal swipe: Precision seek
  - Double-tap left/right: Jump `-10s` / `+10s` (configurable)
  - Two-finger pinch: Zoom & pan up to `3.2x`
- **Aspect Ratios & Controls:** Fit, Crop, Stretch, 16:9, 4:3, speed control (`0.25x`–`3.0x`), control lock, mute, Night Mode warmth overlay.
- **Picture-in-Picture & Floating Mini-Player:** Draggable persistent mini-player bar with customizable width/opacity and native Android PiP (`API 26+`).
- **Wireless Cast:** Safe `MediaRouter` discovery sheet and direct launch into Android Wireless Display / Cast settings.

### Subtitles & Audio Studio
- **Subtitle Parser:** Supports `.srt`, `.ass`, `.ssa`, `.vtt`, `.sub`, `.smi`, `.mpl`, and timecoded `.txt` files loaded via SAF.
- Live customization for caption size, vertical offset, backdrop opacity, and previous/next cue seeking.
- **HD Music Player:** Queue management, shuffle, repeat-one, animated equalizer visualizer, and DSP audio effects.
- **5-Band Equalizer & Effects:** Built-in & custom Room-persisted presets, Bass Boost, Virtualizer, Loudness Enhancer, and A/V sync offset.
- **Lossless Video Cutter & Audio Extractor:** On-device clipping (`.mp4`) and audio extraction (`.m4a`) via `MediaExtractor` + `MediaMuxer` off the main thread.

### Discovery, Shorts, Search & Downloads
- **Video Tab:** Curated movies, web series, and originals catalog with category filters, detail sheets, episode lists, and persistent watchlist.
- **Fatafat Tab:** Vertical swipeable short-drama feed (`VerticalPager`) with likes and instant playback.
- **Search Tab:** Unified search across local videos, local audio, movies/series, shorts, and soundtracks with scope filter chips.
- **Downloads Tab:** Direct HTTP/HTTPS media downloader into app-private storage with real-time progress tracking, offline playback, and delete management.

### Privacy, Themes & Settings
- **Zero Broad Storage Permissions:** Only `INTERNET` and `ACCESS_NETWORK_STATE` are requested. All local media, folders, and subtitles use Android's **Photo Picker** (`PickVisualMedia`) and **Storage Access Framework** (`OpenDocument` / `OpenDocumentTree`).
- **Private Folder Vault:** Hide selected items behind a SHA-256 hashed 4-digit PIN.
- **Recycle Bin & Cleaner:** Soft delete with restore or permanent removal, plus storage usage breakdown and temp cache clearing.
- **Network Server Bookmarks:** Save HTTP, RTSP, SMB, and WebDAV server endpoints.
- **Themes:** OLED Blue (default), Obsidian Coral, Midnight Indigo, Warm Amber, and Clean Light.
- **8-Category Settings:** List, Player, Decoder, Audio, Subtitle, General, Development, and App Language.

---

## Tech Stack

| Category | Library / Tool | Version |
| :--- | :--- | :--- |
| Language | Kotlin | `2.4.21` |
| UI Framework | Jetpack Compose + Material 3 | BOM `2026.06.01` |
| Build System | Android Gradle Plugin / Gradle | `9.1.1` / `9.3.1` |
| Annotation Processing | KSP | `2.3.14` |
| Media Engine | AndroidX Media3 (ExoPlayer, HLS, Session, UI) | `1.5.1` |
| Local Database | Room (Runtime, KTX, Compiler) | `2.7.0` |
| Preferences | Jetpack DataStore Preferences | `1.1.7` |
| Image Loading | Coil Compose | `2.7.0` |
| Folder Access | AndroidX DocumentFile (SAF) | `1.0.1` |
| Testing | JUnit 4, Compose UI Test, Robolectric | `4.13.2` / `4.16.1` |

---

## Permissions

NovaPlay is built with strict least-privilege Android permissions:

| Permission | Purpose |
| :--- | :--- |
| `android.permission.INTERNET` | Streaming HLS/MP4/MP3 links and downloading direct media URLs |
| `android.permission.ACCESS_NETWORK_STATE` | Detecting connectivity during playback and downloads |

No `READ_EXTERNAL_STORAGE`, `READ_MEDIA_VIDEO`, `READ_MEDIA_IMAGES`, or overlay permissions are requested.

---

## Project Structure

```text
app/src/
├── main/java/com/example/
│   ├── MainActivity.kt                  # Edge-to-edge host, 5-tab shell, pickers, PiP, overlays
│   ├── NovaPlayApp.kt                   # Application class & manual AppContainer DI
│   ├── data/
│   │   ├── MediaRepository.kt           # Unified Room + SAF + metadata + cache repository
│   │   ├── local/
│   │   │   ├── Entities.kt              # Room v2 entities (media, playlists, downloads, servers)
│   │   │   ├── NovaDao.kt               # Reactive Flow DAOs & mutations
│   │   │   ├── NovaDatabase.kt          # Room database singleton (v2)
│   │   │   └── PreferencesRepository.kt # DataStore prefs & SHA-256 PIN hashing
│   │   └── model/
│   │       └── CatalogModels.kt         # Curated streams, shorts, audio tracks & EQ presets
│   ├── media/
│   │   ├── AudioFxManager.kt            # Equalizer, BassBoost, Virtualizer, LoudnessEnhancer
│   │   ├── CastController.kt            # Safe MediaRouter wireless discovery wrapper
│   │   ├── MediaDownloader.kt           # Direct HTTP/HTTPS offline downloader
│   │   ├── MediaPlaybackController.kt   # Lazy ExoPlayer controller & HTTP error mapping
│   │   ├── SubtitleParser.kt            # Multi-format cue parser (.srt/.vtt/.ass/.sub/etc.)
│   │   └── VideoTrimmer.kt              # Lossless MediaExtractor/MediaMuxer clipper
│   └── ui/
│       ├── components/                  # CastSheet, FloatingMiniPlayerBar, StreamUrlDialog
│       ├── player/                      # FullscreenVideoPlayer with gestures & subtitle HUD
│       ├── screens/                     # Folders, Discover, Shorts, Search, Downloads,
│       │                                # Music, Studio, Hub, HubVaultModals, Settings, Library
│       ├── theme/                       # OLED Blue & alternate Material 3 themes + typography
│       ├── util/                        # Duration, file size, and compact count formatters
│       └── viewmodel/                   # MainViewModel & immutable UI state flows
└── test/java/com/example/
    ├── ApiCompatStartupTest.kt          # Robolectric API 24 & 30 launch verification
    ├── ExampleRobolectricTest.kt        # Context resource smoke test
    ├── ExampleUnitTest.kt               # Basic JVM unit test
    └── FullAppVerificationTest.kt       # 5-tab, Folders, Cast, Hub, Settings & SRT test suite
```

---

## Getting Started

### Prerequisites
- **Android Studio** (supporting AGP `9.1.1` & Gradle `9.3.1`)
- **JDK 17+** (bytecode target is Java 11)
- **Android SDK** with `compileSdk = 37` (`minSdk = 24`)

### Clone & Build

```bash
git clone https://github.com/<your-username>/<your-repo>.git
cd <your-repo>

# Build debug APK
./gradlew :app:assembleDebug

# Run local JVM & Robolectric tests
./gradlew :app:testDebugUnitTest
```

The built debug APK is written to:
```text
app/build/outputs/apk/debug/app-debug.apk
```

### Environment Configuration
This project uses the Secrets Gradle Plugin configured with `.env.example`. Copy it to `.env` if you configure optional build-time keys locally. **Never commit `.env`, `*.jks`, or keystore credentials.**

---

## Architecture Overview

- **MVVM + Unidirectional Data Flow:** `MainViewModel` exposes immutable `StateFlow` streams collected lifecycle-safely via `collectAsStateWithLifecycle()`.
- **Manual Dependency Injection:** Lightweight `AppContainer` instantiated in `NovaPlayApp` lazily wires Room, DataStore, `MediaRepository`, `CastController`, and `MediaPlaybackController`.
- **Lazy Playback Engine:** `ExoPlayer` is instantiated on first playback (`ensurePlayer()`) and audio DSP effects attach only when an active playback session exists (`audioSessionId > 0`).
- **Adaptive Layouts:** Switches automatically between `NavigationBar` (compact handhelds) and `NavigationRail` (tablets/foldables `>= 600dp`).

---

## Testing

All UI and startup tests run locally on the JVM with **Robolectric 4.16.1** (no emulator required):

```bash
./gradlew :app:testDebugUnitTest
```

Test coverage includes:
- Clean app startup across **API 24**, **API 30**, and **API 36**
- All 5 primary tabs (**Local, Video, Fatafat, Search, Downloads**) and live search filtering
- Folders quick-tools row, segmented carousel, List/Grid toggle, and folder drill-down navigation
- Wireless Cast bottom sheet and Hub → all 8 Settings categories navigation
- Music Player overlay open/close flow
- Multi-cue SRT subtitle parsing and seeking logic

---

## Contributing

Contributions are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) and our [Code of Conduct](CODE_OF_CONDUCT.md) before opening a pull request.

## Security

Please report security vulnerabilities responsibly by following [SECURITY.md](SECURITY.md).

## License

This project is licensed under the **MIT License** — see [LICENSE](LICENSE) for details.
