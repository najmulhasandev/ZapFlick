# Noirframe

**Media, on your terms.**

A personal-use Android video downloader built on [yt-dlp](https://github.com/yt-dlp/yt-dlp), with a built-in browser and a PDF/HTML viewer.

Android 8.0+ · Kotlin · Jetpack Compose · GPL-3.0 · Version 0.3.0 · Sideload only

## Features

- **Home:** device storage, recently saved files and shortcuts to Library and Private Vault
- **Browse:** up to 20 tabs, favorite sites, ad blocking, desktop mode and fullscreen video
- **Downloads:** a background queue with pause, resume, retry and a Wi-Fi only mode
- **Library:** search, sorting, media filters, list or grid view, multi-select and storage usage
- **Private Vault:** PIN or biometric lock. It hides files but does **not** encrypt them
- **Viewer:** opens PDF and HTML files from other apps, with scripts and network access off by default for HTML
- **Always current:** update yt-dlp from Settings without reinstalling the app

## Build

You need JDK 17, Android SDK platform 35 and build-tools 35.0.0. Android Studio is optional.

```bash
git clone https://github.com/najmulhasandev/ZapFlick.git
cd ZapFlick
echo "sdk.dir=$HOME/android-sdk" > local.properties
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On Windows, use `gradlew.bat`. The first launch takes a few seconds while Python and yt-dlp are unpacked.

### Without a local Android SDK

GitHub Actions builds a debug APK on every push to `main`, or on demand from the Actions tab. Download the `zapflick-debug-apk` artifact and install it with `adb install -r app-debug.apk`.

The debug signing key is committed to this repo so that CI builds can update each other. Treat debug APKs as test builds, and use your own key for daily use.

### Signed release build

Create a keystore once (keep it and its passwords safe; you need the same key to update the app later):

```bash
keytool -genkeypair -v -keystore zapflick.jks -keyalg RSA -keysize 4096 -validity 10000 -alias zapflick
```

Create `keystore.properties` in the project root (it is git-ignored):

```properties
storeFile=zapflick.jks
storePassword=your-store-password
keyAlias=zapflick
keyPassword=your-key-password
```

Build and install:

```bash
./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

Without `keystore.properties` the release build is produced unsigned and will not install.
Release builds use R8; the keep rules for youtubedl-android and its Jackson mapping are in
`app/proguard-rules.pro`. If a release build fails on a link that works in debug, suspect a missing
keep rule first.

## Tech stack

Kotlin, Jetpack Compose, Material 3, Hilt, Room, DataStore, Media3 and [youtubedl-android](https://github.com/JunkFood02/youtubedl-android). Min SDK 26, target SDK 35.

## Documentation

- [Architecture](docs/ARCHITECTURE.md): downloads, browser, viewer, storage and security decisions
- [Testing](docs/TESTING.md): unit tests and on-device checklists

## Responsible use

Download only content you have the right to save, and follow each site's terms.

## License

[GPL-3.0](LICENSE). The ad-block list comes from [StevenBlack/hosts](https://github.com/StevenBlack/hosts) (MIT).
