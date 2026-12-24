## ADDED Requirements

### Requirement: Widgets in the app's language
The complications and the tile SHALL use the app's language, Arabic by default, whatever the watch's
language, and Western digits. Where the system can only tick in the watch's own digits and those are
not Western, the tile SHALL show the prayer's hour in place of the countdown.

#### Scenario: English watch
- **GIVEN** the watch is in English and Anis in Arabic
- **WHEN** the complication shows the time left to dhuhr
- **THEN** it reads "الظهر" and "3:28"
