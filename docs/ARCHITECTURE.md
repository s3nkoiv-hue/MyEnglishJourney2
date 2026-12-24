# Architecture — My English Journey (Phase 1)

## Overview

Single-module native Android app (Kotlin + Compose + Room + DataStore) with a
pragmatic layered structure inside the module:

```
UI (feature/)  →  ViewModels  →  domain/ (models + repository interfaces)
                              ↘  data/ (Room, DAOs, mappers, repositories, DataStore)
```

Dependencies point inward: UI and data both depend on the dependency-free domain
layer. The design system (`core/designsystem`) may reference domain enums
(ThemeMode); domain itself has no dependencies.

## Key decisions

### Single module
Phase 1 is small; multi-module setup would add build complexity without benefit.
Re-splitting later is cheap because the package layout already mirrors layers.

### Manual DI instead of Hilt
The object graph has one database, one preferences store and four repositories.
A hand-written `MEJAppContainer` (provided via a CompositionLocal) is enough,
keeps zero dependency overhead and keeps the APK small. If the graph grows
significantly, migrating to Hilt is still possible later.

### Room as the single source of truth
All content lives in `my_english_journey.db` (15 entities):

- `entries` — shared base table for every entry type
- `entry_vocabulary` — specialized 1:1 content for vocabulary entries
- `categories`, `tags` + `entry_tags`, `collections` + `collection_entries`
- `field_definitions` / `field_values` — custom fields per entry type
- `entry_relations` — cross-entry connections
- `learning_sessions` + `session_entries` — recorded study activity
- `bookmarks`, `review_status` — 1:1 entry meta
- `dictionary_cache` — offline cache for future dictionary lookups

Foreign-key policy: deleting a **category** only unlinks its entries
(`SET_NULL`); deleting an **entry** cascades to all dependent rows. Unique
indices protect tag/category/collection names and relation/custom-value
duplicates. All multi-table writes run inside `@Transaction` DAO methods.

There is **no destructive migration fallback** — schema JSON is exported to
`app/schemas` so future versions can migrate properly without losing data.

Enums (EntryType, RelationKind, ReviewStatus, SessionKind, FieldKind) are stored
by name via Room's built-in enum conversion; adding values later is safe.

### DataStore for preferences
User preferences (theme mode, accent color, dynamic color, animations, library
layout, dashboard widget layout) are stored in DataStore, not in Room:
configuration and content have different lifecycles, and preferences must never
interfere with content migrations. A corrupt DataStore file falls back to
defaults rather than crashing.

### Cache-first dictionary strategy
`DictionaryRepository` resolves from `dictionary_cache` first. The future online
provider plugs in behind the same interface: cache hit → return; miss → fetch,
persist, return. Everything already cached works fully offline.

### Navigation
Five top-level destinations on a bottom `NavigationBar`. Tab switches use
`popUpTo(startDestination) { saveState = true }`, `launchSingleTop` and
`restoreState`, so each tab keeps its own state. Destination transitions are
lightweight fades that can be disabled via the animations preference
(`EnterTransition.None`). Nested routes (`entry/{id}`, `list/{kind}/{id}`,
`search`, `editor/{type}`) push on top of the same graph; dashboard shortcuts
reuse the exact tab-switch options so they behave like tapping the bar.

### Home dashboard as a widget stack
The Home tab renders the user's persisted `DashboardConfig`: an ordered list of
`HomeWidget`s (streak, learning overview, did-you-know, recently added, quick
access, continue exploring, activity calendar) plus per-widget display options
(recent list length, calendar range). Add/remove/reorder happens in an in-place
edit mode and writes straight to DataStore; the preferences flow feeds the new
layout back into the UI, making DataStore the single source of truth. Widget
serialization (`encodeWidgets`/`decodeWidgets`) lives in the domain layer and is
unit-tested: unknown names are skipped, duplicates removed, empty values fall
back to the default order.

Every widget is data-driven from Room: the "did you know" card draws random
facts **from the user's own saved Fact entries** (never from hardcoded demo
content), "continue exploring" is backed by `entries.lastViewedAt` (stamped when
a detail screen opens) and bookmarks, and the activity calendar is derived from
entry-creation and session timestamps. Widgets without data render honest
empty states with a call to action instead of placeholder content.

### APK delivery through GitHub Releases
CI (`.github/workflows/android-release.yml`) regenerates the Gradle wrapper,
runs unit tests and builds both APK flavors on every push to `main`. The
version is computed from existing release tags (`v0.1.x` → versionCode `x`),
so every published release increments monotonically. Release signing reads a
keystore from GitHub Secrets (`ANDROID_KEYSTORE_BASE64` plus password/alias
secrets) exported as environment variables — private keys are never committed.
Without secrets the workflow publishes the debug APK, clearly labeled as
debug-signed in the release notes, so a testable artifact always exists; an
explicit verification step refuses to publish if no APK file was produced.

### Design system
Material 3 with a custom scheme: deep cool dark theme, 8 named accent colors
(container colors derived via color lerp), optional Material You dynamic color,
4dp spacing grid, unified shapes and reusable components (MEJButton, MEJCard,
MEJChip, MEJTextField, MEJAlertDialog, empty states). Borders instead of heavy
shadows keep the futuristic look quiet and cheap to render.

## Performance notes

- Flow-based observation: UI updates only on actual data changes; count queries
  use `SELECT COUNT(*)` instead of loading lists.
- Lists use lightweight projections (`EntryOverview`) instead of full relation
  graphs; `EntryWithDetails` is reserved for details views.
- Fades are the only animations; they can be turned off globally.
- No image loading, no third-party UI libs, minify + resource shrinking enabled
  for release builds.

## Verification status (honest)

The environment used to write Phase 1 has no Android SDK, so **the project has
not been compiled, and the unit tests have not been executed**. Verify on your
machine: build, run, navigate the five tabs, check the seeded debug data,
restart the app to confirm persistence, and toggle airplane mode to confirm
full offline behaviour.
