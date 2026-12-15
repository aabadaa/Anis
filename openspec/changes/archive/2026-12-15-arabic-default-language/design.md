# Design

## Per-app locale

- `core/domain/AppLanguage` (ARABIC, ENGLISH) and `LanguageRepository` (read and set, synchronous,
  because the locale is needed before the first frame).
- `core/data/SystemLanguageRepository`:
  - Android 13+ (Wear OS 4+): the framework `LocaleManager`. The system keeps the choice, applies it
    to the whole process (notifications included) and recreates the activity. No AppCompat needed.
  - Android 11-12 (Wear OS 3): the tag is kept in SharedPreferences and applied with
    `applyOverrideConfiguration` in `MainActivity` and `attachBaseContext` in `AnisApplication`;
    the Settings screen recreates the activity after a change.
- No stored choice means Arabic: `AnisApplication` sets Arabic on first launch.
- Arabic is the tag `ar-u-nu-arab`, so string formatting and `localizedNumber` give Arabic-Indic
  digits whatever the region. English is `en`.

## Settings

One `Button` row: label "Language" / "اللغة", secondary label the current language in its own
script; a tap switches to the other language. Two languages do not need a picker screen. The row
is a separate `language` state in `SettingsViewModel`, leaving the `Settings` data class alone.
