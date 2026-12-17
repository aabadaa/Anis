# Proposal

## Why

The person wants Anis to remind them of the morning and evening adhkar at times they choose,
and, if they like, to send a short dhikr now and then at random times during the day.

## What Changes

- New Reminders screen, opened from a "Reminders" row in Settings, with three switches:
  - Morning adhkar, off by default, time 6:30 AM by default.
  - Evening adhkar, off by default, time 5:00 PM by default.
  - Dhikr at random times, off by default, 3 a day by default (1 to 10, set with the bezel or
    − / + and kept with a Save button; the range shows as beads along the top edge of the screen,
    lit up to the number, and each change ticks), only between 9:00 AM and 9:00 PM by default (both hours changeable).
- Times are set with the Wear OS time picker, which follows the watch's 12 or 24 hour setting.
- The reminders are exact AlarmManager alarms that may fire while the watch sleeps
  (`setExactAndAllowWhileIdle`) with `USE_EXACT_ALARM`, granted at install. Inexact alarms came
  with an hour's window on the Galaxy Watch, and Wear OS has no working screen to grant
  `SCHEDULE_EXACT_ALARM` (it only spins). Should exact alarms be refused, it falls back to inexact
  ones. Each alarm sets the next one. A receiver sets them again after a reboot, an app
  update, or a change of time or time zone.
- The random times of a day are drawn from a generator seeded by the date, so they are the same
  each time they are worked out and need no storage.
- A morning or evening reminder is skipped when that session is already complete today. Its
  notification opens the session; the random dhikr notification shows one of the nine tasbih
  adhkar and opens the tasbih with that dhikr chosen.
- Turning a reminder on asks for the notification permission if Anis does not have it.
- DataStore keys `reminder_morning`, `reminder_morning_time`, `reminder_evening`,
  `reminder_evening_time`, `reminder_random`, `reminder_random_per_day`, `reminder_random_from`,
  `reminder_random_to`. Existing keys are untouched.
- English and Arabic strings.

Out of scope: times tied to prayer times (needs location), snoozing, choosing which adhkar the
random reminder uses, and a phone companion.

## Capabilities

- reminders (new): settings, scheduling and notifications.
- app-settings: the Reminders row.
