# Proposal

## Why

Anis 0.1 has no dependency injection and no layers: one AndroidViewModel builds its own
repository and store and is passed into every screen, one `ProgressStore` mixes session
counts, the tasbih and settings, and all screens live in a flat `ui` package. This makes
the code hard to test and to grow. Moving to the project's standard architecture now,
while the app is small, keeps later features (restyle, new adhkar sources) cheap.

The app also has no written specification. This change records today's behaviour as
OpenSpec specs, so the refactor is checked against them and future changes start from them.

## What Changes

- Add Koin; start it in a new `AnisApplication`.
- Reorganise code into `core/{domain,data,presentation}` and
  `feature/{home,adhkar,tasbih,settings}/{domain,data,presentation,di}` packages.
- Split `ProgressStore` into `SessionProgressRepository`, `TasbihRepository` and
  `SettingsRepository` (domain interfaces, DataStore implementations sharing one store,
  same keys).
- Replace the single `AdhkarViewModel` with one MVI ViewModel per screen
  (Home, Session, DhikrCounter, Tasbih, TasbihPhrase, TasbihBuzz, Settings), each with
  State / Action / Event and a Root + Screen composable pair.
- Add JVM unit tests for domain logic, the count codec, rotary stepping and ViewModels.
- No user-visible behaviour changes.

Out of scope: visual restyle, new features, multi-module Gradle split, use-case classes.

## Capabilities

### New Capabilities
- `adhkar-sessions`: morning and evening session lists, daily progress and starting over.
- `dhikr-counter`: counting one dhikr at a time through a session, moving on, finishing.
- `counting-input`: tap, double pinch and bezel/crown input, undo, vibration, screen kept on.
- `tasbih`: the free tasbih counter, its adhkar, round buzz and reset.
- `app-settings`: vibration and auto-advance settings and help text.

### Modified Capabilities
- None (no specs existed before this change).

## Impact

- All Kotlin sources under `app/src/main/kotlin/dev/anis` move and are rewritten.
- New dependencies: `io.insert-koin:koin-androidx-compose` (Koin BOM 4.2.2); test
  dependencies JUnit 4, kotlinx-coroutines-test.
- `AndroidManifest.xml` gains `android:name=".AnisApplication"`.
- Stored data format is unchanged.
