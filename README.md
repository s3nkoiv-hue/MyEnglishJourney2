# My English Journey

A personal English knowledge companion. **My English Journey** is a native Android
app for collecting, organizing and revisiting everything you learn about the
English language: vocabulary, grammar rules, facts, notes, articles, language
history and everyday discoveries.

It is deliberately **offline-first**: all data lives in a local database, no
account or cloud is required, no AI features, and every feature works without a
network connection. Optional online services (e.g. dictionary lookups) may be
added later behind a cache-first interface.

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
- Specialized entry editors, templates, review features, dictionary integration,
  import/export and search UI arrive in later phases.
- Note: the code has not been compiled or run in the environment where it was
  written (no Android SDK available). Please build once and report any issues.
