# Proposal

## Why

The person wears a watch face with a prayer time widget ("Dhuhr 03:24") and wants the same in Anis.
The widget they use now only updates its times when they open its app; that is the main thing to
fix. They chose "watch face and tile" from the prototype.

## What Changes

- Prayer times (fajr, sunrise, dhuhr, asr, maghrib, isha) worked out on the watch with adhan2
  (adhan-kotlin), with no network. The method follows the city's country and can be changed; asr is
  standard or Hanafi.
- The city comes from the watch's location, asked for once and only on a tap, or from a bundled
  list (country, then city). No city is assumed.
- Two screens, Prayer times and its setup, opened from Settings and from the widgets.
- Six watch face complications, so that every shape of slot can hold one: time left, the same with a
  gauge, the hour of the next prayer, sunrise and sunset, and today's prayers in words and drawn.
- A tile with the next prayer, the time left and all six times.
- The widgets stay right by themselves. Every request is worked out from the saved city, holds the
  next 48 hours, and is asked for again by the system's periodic update, by an alarm at each
  prayer, and after a restart, an update, or a change of clock, time zone or language.
- DataStore keys `prayer_city`, `prayer_method`, `prayer_hanafi_asr`. Existing keys are untouched.
- New permission ACCESS_COARSE_LOCATION, never in the background.

Out of scope: adhan sound, prayer notifications, iqama times, qibla, a phone app, the Tehran method
(adhan2 does not have it; Iran gets the Muslim World League), and the Wear OS 7 widget (its library,
androidx.glance.wear, is still in alpha).

## Capabilities

- prayer-times (new): calculation, city, screens, complications, tile, staying up to date.
- app-settings: the prayer times rows and the credits.
- visual-style: Western digits in the widgets.
