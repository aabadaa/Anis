# Tasks

- [x] Domain: `ReminderSettings`, `ReminderRepository`, `ReminderTimes` (next morning/evening time, random times of a day). Verified: unit tests.
- [x] Data: `DataStoreReminderRepository`, `AlarmReminderScheduler`, `ReminderReceiver` (alarms, boot, time change), `ReminderNotifier`. Verified: ./gradlew build.
- [x] Open a session or the tasbih with a phrase from a notification. Verified: on the Galaxy Watch.
- [x] Presentation: Reminders screen, time picker, per-day screen, Settings row, strings (English, Arabic). Verified: unit test of the ViewModel, on the Galaxy Watch.
- [ ] Fire each reminder on the watch (alarm moved a minute ahead). Verified: on the Galaxy Watch.
- [x] Save button and 1 to 10 bezel scale on the how-many screen. Verified: unit test, on the Galaxy Watch.
- [x] Exact alarms with USE_EXACT_ALARM. Verified: dumpsys alarm on the watch shows window=0.
