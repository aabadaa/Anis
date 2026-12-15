# Proposal

## Why

Anis is an Arabic app at heart: the adhkar and tasbih are in Arabic and the style is built around
Arabic calligraphy. Yet the interface followed the watch's system language, so on a watch set to
English most people saw an English interface, and the digits changed with the region (plain "ar"
showed 33, "ar-SA" showed ٣٣). The person asked for Arabic to be the default whatever the watch's
language, and for a way to switch between Arabic and English inside the app.

## What Changes

- Arabic is the interface language on first launch, whatever the system language.
- Settings gets a Language row that switches between العربية and English; the choice is kept.
- In Arabic, every number uses Arabic-Indic digits (٣٣), whatever the region.
- The app declares its languages (`locales_config`) so Wear OS lists them for per-app language.

Out of scope: languages other than Arabic and English, translating the adhkar text.
