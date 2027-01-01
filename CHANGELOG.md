# Changelog

What changed in each release of Anis. The newest release comes first.
Download the APK for any version from [Releases](https://github.com/aabadaa/Anis/releases).

## [0.6.0] - 2027-01-01

### Changed

- **New morning and evening adhkar.** The morning session now has 43 adhkar in a new order with new repeat
  counts, and the evening session is the same list in its evening wording. Morning and evening
  counts from before the update start again at 0.

## [0.5.0] - 2026-12-25

### Added

- **A ring for the download.** While an update downloads, misbaha beads fill round the edge of the
  screen, with the percent in the middle.
- **What's new on the watch.** Settings → Updates lists what is new in every version since the one you
  have, in the app's language.

## [0.4.0] - 2026-12-24

### Added

- **Prayer times.** See the next prayer and the time left on your watch face, in a tile and in the app.
  Six watch face widgets fit circles, edge gauges, curved lines and wide slots; your watch face decides
  which ones each slot offers. The times are worked out on the watch and stay right without opening Anis.
  Set your city in Settings → Prayer times setup, from the watch's location or a list. The calculation
  method follows your country, and you can change it.
- **Updates from the watch.** Anis looks for a new release on GitHub once a day and sends a notification
  when there is one. Settings → Updates checks right away, then downloads and installs it. The first time,
  the watch asks you to allow Anis to install apps. Your counts and settings stay.

## [0.3.0] - 2026-12-20

### Added

- **Dims while you count.** After 5 seconds without a touch or a bezel turn, a counting screen drops to
  low brightness (about 15%, never above your own) and an outline look to save battery. The pinch still
  counts while it is dim; a tap or a bezel click brightens it again and counts.
- **Palm cover.** With Always On Display turned on, covering the screen with your palm shows the dimmed
  counter in ambient mode instead of turning the screen black.
- Quick pinches in a row now count each time, for single pinch and for two double pinches in a row.

### Fixed

- A tap no longer counts twice: the pinch sensor is ignored while you touch the screen and just after a
  tap or a bezel click.
- Turning your wrist no longer counts as a pinch: jolts in the 300 ms after a fast arm turn are ignored.

### Changed

- Anis is now released under the [MIT License](LICENSE).
- The README shows the dimmed counting screens.

## [0.2.0] - 2026-12-18

### Added

- **A misbaha hub for a home screen.** The tasbih, morning and evening adhkar sit in three circles, with
  today's progress in a ring of beads round the edge and the weekday and Hijri date under the clock. Turn
  the bezel to bring the next circle to the middle, and tap it to open it.
- **Reminders** (Settings → Reminders): a notification at a time you set for the morning and the evening
  adhkar (skipped when they're already done), and a dhikr at random times, 1 to 10 a day within the hours
  you choose. Tap the notification to start the adhkar or count that dhikr. They are all off until you turn
  them on, use exact alarms, and come back after the watch restarts.

### Changed

- Each count now gives a short buzz from the vibrator, so you can feel it on a Galaxy Watch.
- New README screenshots taken on a Galaxy Watch, in Arabic and English.

## [0.1.0] - 2026-12-15

The first release.

### Added

- **Morning and evening adhkar** from *Hisn al-Muslim*, each with its repeat count. Today's progress is
  saved and starts again on a new day.
- **One dhikr at a time:** a misbaha of beads fills up to the target, the watch vibrates when it is
  reached, then moves on to the next unfinished dhikr. A session ends with *تقبّل الله*.
- **Free tasbih** with a choice of dhikr and of how often it buzzes (every 7, 10, 33, 99, 100 or 1000
  counts, or never). Each dhikr keeps its own count, and a reset needs two taps.
- **Count with a tap, the bezel or crown, or a pinch.** Clockwise counts one, anticlockwise takes one back.
  The double pinch uses Wear OS hand gestures where the watch has them, and the motion sensors elsewhere
  (such as Galaxy Watch on Wear OS 6).
- **Single pinch** switch and a **pinch sensitivity** from 1 (firm) to 9 (light), set with the bezel, with
  a star that flashes for each pinch it feels so you can test the level.
- **Stays with you while counting:** the screen stays on, and if it turns off when you lower your wrist the
  watch comes back to the counter rather than the watch face (an Ongoing Activity). Anis explains why it
  wants the notification permission before asking, and counting works without it.
- **An Islamic look** for a small round screen: black, warm white and gold, a misbaha in amber for the
  morning, lapis for the evening and emerald for the tasbih, the adhkar in Amiri and titles in Noto Kufi
  Arabic. Bright enough to read in daylight.
- **Arabic and English.** Anis opens in Arabic with Western digits (12) whatever the watch's language;
  switch under Settings → Language.
- Settings for language, vibration, moving on automatically when a dhikr is done, and the pinch.
- Signed APK and AAB built on GitHub for each release.

[0.6.0]: https://github.com/aabadaa/Anis/compare/v0.5.0...v0.6.0
[0.5.0]: https://github.com/aabadaa/Anis/compare/v0.4.0...v0.5.0
[0.4.0]: https://github.com/aabadaa/Anis/compare/v0.3.0...v0.4.0
[0.3.0]: https://github.com/aabadaa/Anis/compare/v0.2.0...v0.3.0
[0.2.0]: https://github.com/aabadaa/Anis/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/aabadaa/Anis/releases/tag/v0.1.0
