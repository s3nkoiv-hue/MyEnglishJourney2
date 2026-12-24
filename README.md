# My English Journey

A personal English knowledge companion. **My English Journey** is a native Android
app for collecting, organizing and revisiting everything you learn about the
English language: vocabulary, grammar rules, facts, notes, articles, language
history and everyday discoveries.

It is deliberately **offline-first**: all data lives in a local database, no
account or cloud is required, no AI features, and every feature works without
a network connection. Optional online services (e.g. dictionary lookups) may
be added later behind a cache-first interface.

## Tech stack

- Kotlin 2.0, Jetpack Compose (Material 3), single `:app` module
- Room (15 entities) + DataStore Preferences
- Navigation Compose with state-preserving bottom navigation (5 destinations:
  Home, Library, Add, Journal, Insights)
- Manual dependency injection (no DI framework, minimal dependency overhead)
- minSdk 26 / targetSdk 34, JDK 17

## Getting started

1. Install **Android Studio** (Koala or newer) with JDK 17.
2. Clone this repository and open it in Android Studio.
3. **Generate the Gradle wrapper** (the binary `gradle-wrapper.jar` is not
   committed):
   - either run `gradle wrapper --gradle-version 8.9` once with any local Gradle
     installation, or
   - let Android Studio create the wrapper when prompted, then commit the
     generated `gradle/wrapper/gradle-wrapper.jar`.
4. Build and run the `app` configuration on a device or emulator (API 26+).

Command line: `./gradlew :app:assembleDebug` (after the wrapper jar exists).

## Download the APK (GitHub Releases)

Every push to `main` that changes app code triggers the
[Android Build & Release](.github/workflows/android-release.yml) workflow:

1. Unit tests and a debug build must pass first — **a failing build never
   produces a release**.
2. The workflow computes the next version from existing release tags
   (`0.1.x`, versionCode `x`) and injects it into the build.
3. It attaches the APK to a new GitHub Release with brief release notes and
   marks it as **Latest**.

Grab the newest build on the
[Releases page](https://github.com/s3nkoiv-hue/MyEnglishJourney2/releases/latest)
— download the `.apk` from the Assets section and install it on any Android 8+
device.

### Release signing (recommended setup)

So that new releases install **over** previous versions without uninstalling,
configure a stable release keystore once:

1. Generate a keystore (keep it safe, never commit it):

   ```bash
   keytool -genkeypair -v -keystore mej-release.keystore -alias mej \
     -keyalg RSA -keysize 2048 -validity 10000
   ```

2. Add four repository secrets under *Settings → Secrets and variables →
   Actions*:

   | Secret | Value |
   | --- | --- |
   | `ANDROID_KEYSTORE_BASE64` | `base64 mej-release.keystore` output |
   | `ANDROID_KEYSTORE_PASSWORD` | the keystore password |
   | `ANDROID_KEY_ALIAS` | `mej` (or your alias) |
   | `ANDROID_KEY_PASSWORD` | the key password |

Until these secrets exist, the workflow still publishes each build, but the
APK is debug-signed and clearly marked as such in the release notes — it can
be installed for testing after removing older versions.

### Debug test data

Debug builds seed a small one-time dataset (3 categories, 3 tags, 3 entries, a
bookmark, a review status and one learning session) so you can immediately
verify navigation, persistence and offline behaviour. Release builds start with
a clean database. Clear the app data to re-seed.

## Project structure

```
app/src/main/java/com/myenglishjourney/app/
├── MEJApplication.kt / MainActivity.kt / MEJApp.kt   # app shell
├── MEJAppContainer.kt                                 # manual DI container
├── core/          # design system (theme, components), utilities
├── domain/        # models, repository interfaces
├── data/          # Room database, DAOs, mappers, repositories, DataStore
└── feature/       # home, library, add, journal, insights screens
```

See `docs/ARCHITECTURE.md` for design decisions.

## Status

- **Phase 1 (foundation)** complete: architecture, database schema, navigation,
  design system and functional placeholder screens.
- **Phase 2 (in progress)**: Home dashboard as a customizable widget stack
  (streak, learning overview, rotating facts from your own library, recently
  added, quick access, continue exploring, activity calendar), full navigation
  wiring for entry detail, filtered lists, search and editors, plus automated
  APK delivery through GitHub Releases.
- Specialized review features, dictionary integration, import/export and more
  library work arrive in later phases.
- Note: the code has not been compiled or run in the environment where it was
  written (no Android SDK available). Please build once and report any issues.
