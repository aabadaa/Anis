# reminders Specification

## Purpose
TBD - created by archiving change add-reminders. Update Purpose after archive.

## Requirements

### Requirement: Reminder settings
Anis SHALL offer a Reminders screen with a switch each for the morning adhkar, the evening
adhkar and dhikr at random times, all off by default. When a switch is on, its settings SHALL show
under it: a time for the morning (default 6:30 AM) and evening (default 5:00 PM) reminders, and
for random dhikr how many a day (1 to 10, default 3) and the hours they may come in (default 9:00
AM to 9:00 PM). Settings SHALL be kept across restarts and updates.

#### Scenario: Default
- **WHEN** the app is first installed
- **THEN** no reminder is on and no notification is scheduled

#### Scenario: Change the morning time
- **GIVEN** the morning reminder is on
- **WHEN** the person picks 5:45 AM in the time picker
- **THEN** the next morning reminder comes at 5:45 AM

#### Scenario: Notification permission
- **GIVEN** Anis may not post notifications
- **WHEN** the person turns a reminder on
- **THEN** Anis asks for the notification permission

### Requirement: Morning and evening reminders
When on, Anis SHALL post a notification once a day at the set time, titled with the session's
name, that opens that session when tapped or with its Start button. The reminder SHALL be skipped
when that session is already complete today.

#### Scenario: Reminder fires
- **GIVEN** the evening reminder is on at 5:00 PM and the evening adhkar are not done
- **WHEN** it is 5:00 PM
- **THEN** a notification "Evening adhkar" comes, and Start opens the evening adhkar

#### Scenario: Already done
- **GIVEN** the morning adhkar are complete today
- **WHEN** the morning reminder time comes
- **THEN** no notification is posted, and the next one is set for tomorrow

### Requirement: Random dhikr reminders
When on, Anis SHALL post the chosen number of notifications a day at random times within the set
hours, each showing one of the tasbih adhkar picked at random. The notification SHALL open the
tasbih with that dhikr chosen. The random times SHALL be at least 10 minutes apart when the hours
allow it.

#### Scenario: Three a day
- **GIVEN** random dhikr is on, 3 a day, from 9:00 AM to 9:00 PM
- **WHEN** a day passes
- **THEN** three notifications came, all between 9:00 AM and 9:00 PM

#### Scenario: Count it
- **WHEN** the person taps Count it on a notification showing "سبحان الله وبحمده"
- **THEN** the tasbih opens with "سبحان الله وبحمده" chosen

### Requirement: Reminders survive restarts
Scheduled reminders SHALL be set again after the watch restarts, the app is updated, or the
time or time zone changes.

#### Scenario: Reboot
- **GIVEN** the morning reminder is on
- **WHEN** the watch restarts
- **THEN** the morning reminder still comes at its time
