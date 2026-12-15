# Tasks

## 1. Language

- [x] 1.1 `AppLanguage`, `LanguageRepository` and `SystemLanguageRepository` (LocaleManager on 33+, override below); Arabic on first launch; `locales_config`; verify `./gradlew :app:assembleDebug`
- [x] 1.2 Language row in Settings, ViewModel test; verify `./gradlew :app:testDebugUnitTest`

## 2. Check

- [x] 2.1 Every string translated, RTL layout and Arabic-Indic digits on every screen; verified on the Galaxy Watch 8 (system en-GB): opens in Arabic, switches to English and back, kept after restart; the "·" separator next to Arabic-Indic digits read as ٠, so Arabic uses "،"
