> **Archived:** Active Rudra Radio & Music development has moved to **[rohitdev963/rudra-radio-expo](https://github.com/rohitdev963/rudra-radio-expo)** (React Native / Expo SDK 58, Liquid Glass UI, vinyl sleeve & cassette stages, live ICY metadata, Liquid Glass vinyl-radio icon). Existing code, releases & APKs remain preserved below as read-only history.

<p align="center">
  <img src="app/src/main/res/drawable-nodpi/detox_tv_banner.png" alt="Rudra Radio & Music Banner" width="600" />
</p>

<h1 align="center">Rudra Radio &amp; Music Mobile (v2.1.0)</h1>

<p align="center">
  Touch-friendly <strong>Android Mobile (Portrait) &amp; Android TV (Landscape)</strong> edition — modern <strong>Kotlin + Jetpack Compose + Media3</strong> Hi-Fi live world radio &amp; local music player in just <strong>3.52 MB</strong> (R8 minified).
</p>

<p align="center">
  <img alt="Version" src="https://img.shields.io/badge/Release-v2.1.0-48F0C8?style=flat-square&labelColor=06121A" />
  <img alt="Stack" src="https://img.shields.io/badge/Kotlin-2.0.21-8B5CF6?style=flat-square&labelColor=06121A" />
  <img alt="Media3" src="https://img.shields.io/badge/Media3-1.4.1-38BDF8?style=flat-square&labelColor=06121A" />
  <img alt="APK Size" src="https://img.shields.io/badge/APK%20Size-3.52%20MB-F59E0B?style=flat-square&labelColor=06121A" />
  <img alt="Min SDK" src="https://img.shields.io/badge/Android-5.0%2B%20(API%2021)-22C55E?style=flat-square&labelColor=06121A" />
</p>

> Looking for the pure-Java ultra-lightweight TV edition (~934 KB) or the TV-first `v2.0.0` release? See [`rohitdev963/rudra-radio`](https://github.com/rohitdev963/rudra-radio). All editions share package `com.rudra.radio`, so `v2.1.0` (`versionCode=3`) upgrades seamlessly over `v2.0.0`.

## What's New in v2.1.0 (Mobile + TV Universal)
- **Full Mobile Touch Fix:** Replaced all `androidx.tv.material3.Surface(onClick=...)` interactive controls with a universal `InteractiveGlassBox` (`Modifier.clickable(Role.Button)` + `onFocusChanged`), fixing unresponsive taps on phones while preserving D-pad focus scaling/highlights on Android TV.
- **Unlocked Orientation:** Removed the landscape lock from `AndroidManifest.xml` so phones launch naturally in portrait and TVs/tablets stay landscape.
- **Responsive Portrait Layout:** Adaptive `BoxWithConstraints` layout (`isPortrait`), system-bar safe insets (`statusBarsPadding()` / `navigationBarsPadding()`), vertical scrolling, Apple Music-style portrait hero stage, compact `48dp` list rows, and responsive overlays (`QueueDrawer`, `SearchOverlay`, `AudioSettingsOverlay`, `LazyRow` sleep timer pills).

## Core Features
- **Obsidian Hi-Fi UI:** Crossfading blurred artwork backdrop (API 31+ high-RAM only; zero-cost gradient on low-RAM devices), frosted glass hero stage, OFL typography (`Outfit`, `Plus Jakarta Sans`, `JetBrains Mono` with `tnum`), and composite-only animated 5-bar micro-EQ.
- **Media3 Background Audio (`PlaybackService`):** `ExoPlayer` + HLS + live ICY `StreamTitle` metadata + `MediaSessionService` lock-screen/remote controls + thread-safe 5-band `Equalizer` presets.
- **Live World Radio + Local Music:** Radio-Browser DNS mirror discovery (`.radio-browser.info`, strict HTTPS redirect validation, SSRF private-IP guards, `Mutex`-protected atomic JSON favorites/recents), `MediaStore` auto-scan (14 formats), and SAF `OpenDocumentTree` folder picker.
- **Utility Controls:** Slide-in Queue Drawer, live search overlay, tap-to-seek local progress bar, Sleep Timer (`Off / 15m / 30m / 45m / 60m`), pure-black `Screen Off Audio` mode (Volume/Mute keys pass straight through), and `BackHandler` overlay navigation.

## Install Release APK
1. Download `Rudra-Radio-Music-2.1.0-release.apk` and `Rudra-Radio-Music-2.1.0-release.apk.sha256` from the [Releases](https://github.com/rohitdev963/rudra-radio-mobile/releases) page.
2. Verify checksum (optional) and install:
   ```bash
   sha256sum -c Rudra-Radio-Music-2.1.0-release.apk.sha256
   adb install -r Rudra-Radio-Music-2.1.0-release.apk
   ```

## Build From Source
Requires **JDK 17**, **Android SDK Platform 34** (`build-tools 34.0.0`), and **Gradle 8.9** (or Android Studio Ladybug+).
1. Set `sdk.dir=/path/to/android-sdk` in a local (gitignored) `local.properties`.
2. Run `gradle assembleRelease`.
3. Zipalign and sign `app/build/outputs/apk/release/app-release-unsigned.apk` with your own keystore via `apksigner`.

## Licenses
- App code: [MIT License](LICENSE).
- OFL fonts & CC0 3D artwork: `app/src/main/assets/licenses/`.
