# Changelog

All notable changes to **NovaPlay** are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-25

### Added
- **OLED-Dark Folders Home (`Local` tab):** Reference-inspired layout with top action bar (Cast, Search, List/Grid toggle, Hub/Settings), 6-icon Quick Tools row (*All, Privacy, My Playlist, Music Player, File Transfer, Cleaner*), *New Show / Local History* segmented carousel, badged folder rows, folder drill-down view, and circular resume Play FAB.
- **5-Tab Navigation:** *Local*, *Video* (curated OTT catalog), *Fatafat* (vertical short-drama feed), *Search* (unified search with filter scopes), and *Downloads* (direct HTTP/HTTPS offline downloader).
- **Media3 ExoPlayer Engine:** Lazy player initialization, HLS (`.m3u8`) / DASH (`.mpd`) / MP4 / RTSP playback, `HW+`/`HW`/`SW` decoder fallback, HTTP 403/404 friendly error messaging, touch gestures (brightness, volume, seek, double-tap, pinch zoom), PiP, and draggable floating mini-player.
- **Audio & Subtitle Studio:** HD Music Player overlay, 5-band Equalizer with custom Room-saved presets, Bass Boost, Virtualizer, Loudness Enhancer, lossless MP4/M4A trimmer (`MediaExtractor` + `MediaMuxer`), and multi-format subtitle parser (`.srt`, `.ass`, `.ssa`, `.vtt`, `.sub`, `.smi`, `.mpl`, `.txt`).
- **Hub, Vault & 8-Category Settings:** SHA-256 PIN-protected Private Folder, Playlists, Recycle Bin & cache Cleaner, Network Server bookmarks, Status Saver (SAF), 5 themes (*OLED Blue, Obsidian Coral, Midnight Indigo, Warm Amber, Clean Light*), Custom Pop-up Play, Cast sheet (`MediaRouter`), and full Settings (*List, Player, Decoder, Audio, Subtitle, General, Development, App Language*).
- **Automated Verification:** Robolectric test suite covering API 24/30/36 startup, all 5 tabs, folder drill-down, Cast sheet, Hub/Settings categories, Music overlay, and SRT parsing.
