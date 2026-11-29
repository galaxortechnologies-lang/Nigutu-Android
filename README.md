# Nigutu

**Nigutu** is a modern, local-first Android music player built with Kotlin and Jetpack Compose.
It scans your device library with MediaStore, plays audio through AndroidX Media3/ExoPlayer,
and keeps favourites, playlists and listening history in a Room database.

Created by **Anup Thakur** · [Instagram](https://www.instagram.com/anup_thakurrrr/)

- **Application ID / namespace:** `com.nigutu.app`
- **Version:** 0.1.0 (versionCode 1)
- **Minimum SDK:** 26 (Android 8.0)
- **Target / compile SDK:** 35 (Android 15)
- **License:** GPL-3.0

## Features

| Area | What works |
| --- | --- |
| Library | MediaStore scan on device, songs/albums/artists, artwork, sorting and filtering |
| Playback | Media3/ExoPlayer playback, play/pause, next/previous, seek, queue, shuffle, repeat, playback speed |
| Background | `MediaSessionService` foreground service, media notification, lock-screen and Bluetooth controls, audio focus handling |
| Sleep timer | Pauses playback after the chosen duration |
| Favourites | Stored in Room, survive restarts |
| Playlists | Create playlists, add/remove tracks, export as M3U |
| History | Recently played tracks recorded in Room |
| Lyrics | LRCLIB lookup with synchronized LRC parsing and a static-lyrics fallback |
| Audio effects | Equalizer and bass boost via Android `AudioEffect` when the device supports them (controls are only shown when available) |
| Sharing | Share a track from the player and list screens |
| Design | Dark-first premium theme with light theme support, original launcher icon and splash screen |

### Screens

Home · Explore · Search · Player · Queue · Library · Playlists · Favourites · Settings · About

### Not implemented yet

Nigutu does not ship fake controls. These are deliberately absent or architecture-only:

- Online/streaming discovery: provider interfaces exist, but no licensed API or credentials are bundled.
- Home-screen widget, Chromecast, Android Auto, podcast providers: not implemented.

## Tech stack

- Kotlin 2.0.21, Coroutines and Flow
- Jetpack Compose (BOM 2024.12.01), Material 3, Navigation Compose
- Hilt 2.52 dependency injection
- Room 2.6.1 (KSP)
- AndroidX Media3 1.5.0 (ExoPlayer, MediaSession)
- DataStore Preferences for settings
- Coil for artwork
- AGP 8.7.3, Gradle 8.9, JDK 17

## Architecture

Single `app` module with clean package layering — a multi-module split is avoided until it earns its keep:

```
com.nigutu.app
├── core/            formatting, filters, utilities
├── data/
│   ├── local/       Room entities, DAOs, database
│   ├── lyrics/      LRCLIB provider + LRC parser
│   ├── scanner/     MediaStore scanner
│   └── repository/  repository implementations
├── domain/          models and repository interfaces
├── playback/        PlayerController, PlaybackService, equalizer
└── ui/              theme, components, navigation, feature screens
```

MVVM: Compose screens observe `StateFlow` from Hilt-injected ViewModels; data flows from Room and MediaStore through repositories.

## Build

Requirements: JDK 17 and the Android SDK with platform 35.

```bash
git clone https://github.com/galaxortechnologies-lang/Nigutu-Android.git
cd Nigutu-Android
./gradlew :app:assembleDebug
```

The APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.
Run `./gradlew :app:copyNigutuDebugApk` to also emit `app/build/outputs/nigutu/Nigutu-debug.apk`.

Release signing is optional: create a `keystore.properties` file in the project root (never commit it) with
`storeFile`, `storePassword`, `keyAlias` and `keyPassword`.

## Tests

```bash
./gradlew :app:testDebugUnitTest
```

Unit tests cover LRC parsing, library filtering/sorting helpers and duration/formatting utilities.
Instrumented UI tests are not part of CI because the workflow runs without an emulator.

## GitHub Actions

`.github/workflows/android-build.yml` runs on pushes to `main`, pull requests and manual dispatch:

1. JDK 17 + Android SDK setup with Gradle caching
2. `:app:testDebugUnitTest`
3. `:app:assembleDebug`
4. APK validation (`aapt2` package id `com.nigutu.app`, archive integrity, `apksigner` certificate check)
5. Debug APK uploaded as the `Nigutu-debug-apk` artifact

On trusted pushes to `main` and manual runs only, the workflow publishes a **prerelease** titled
`Nigutu Debug Build` with the asset `Nigutu-debug.apk` and tag `v0.1.0-debug.<run_number>.<run_attempt>`.
Pull-request runs have read-only permissions and never publish.

## Download

Open the [Releases](https://github.com/galaxortechnologies-lang/Nigutu-Android/releases) page, pick the latest
`Nigutu Debug Build` prerelease and download `Nigutu-debug.apk`, then sideload it (allow installation from
unknown sources). This is a debug-signed build intended for testing.

## License

GPL-3.0 — see [LICENSE](LICENSE).

## Creator

**Anup Thakur** — [instagram.com/anup_thakurrrr](https://www.instagram.com/anup_thakurrrr/)
