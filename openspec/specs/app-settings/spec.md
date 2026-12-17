# app-settings Specification

## Purpose
Lets the person turn vibration and auto-advance on or off and read how input works.

## Requirements

### Requirement: Vibration setting
Settings SHALL offer a Vibration switch, on by default, that controls all counting vibrations.

#### Scenario: Turn vibration off
- **WHEN** the person turns Vibration off
- **THEN** counting gives no vibration until it is turned on again

### Requirement: Auto-advance setting
Settings SHALL offer a "Move on when a dhikr is done" switch, on by default, that controls auto-advance in the counter.

#### Scenario: Default
- **WHEN** the app is first installed
- **THEN** both switches are on

### Requirement: Help and credits
Settings SHALL show how to count (tap, double pinch, bezel), that double pinch uses the Wear OS 7 hand gestures or, on other watches such as Galaxy Watch, the motion sensors, and the adhkar text credit.

#### Scenario: Credit shown
- **WHEN** the person scrolls settings
- **THEN** the Seen Arabic adhkar credit is visible

### Requirement: Single pinch setting
Settings SHALL offer a "Single pinch" switch, off by default, that switches motion-sensor pinch
counting between one pinch and two.

#### Scenario: Default
- **WHEN** the app is first installed
- **THEN** Single pinch is off and a double pinch counts

#### Scenario: Back to double
- **WHEN** the person turns Single pinch off
- **THEN** only a double pinch counts again

### Requirement: Pinch sensitivity
Settings SHALL open a Pinch sensitivity screen with a level from 1 (needs a firm pinch) to 9
(counts light pinches), default 5, changed one step per bezel or crown click or by − / + buttons.
While the screen is open, a pinch detected at the current level SHALL flash a star and tick.

#### Scenario: Turn the bezel
- **WHEN** the person turns the bezel one click clockwise on the screen
- **THEN** the level goes up by one, to at most 9

#### Scenario: Test a pinch
- **WHEN** the person pinches on the screen and the pinch is detected
- **THEN** the star flashes and the watch ticks

### Requirement: Arabic by default
The interface SHALL be in Arabic, right to left, on first launch, whatever the watch's system language.

#### Scenario: English watch
- **GIVEN** the watch's system language is English
- **WHEN** Anis is opened for the first time
- **THEN** every screen is in Arabic

### Requirement: Language setting
Settings SHALL offer a Language row showing the current language in its own script (العربية or English); tapping it SHALL switch the interface to the other language at once, and the choice SHALL be kept across restarts.

#### Scenario: Switch to English
- **WHEN** the person taps Language while the interface is Arabic
- **THEN** the interface becomes English, left to right, and stays English after the app restarts

### Requirement: Reminders row
Settings SHALL show a Reminders row under Language that opens the Reminders screen and says
which reminders are on, or Off.

#### Scenario: Summary
- **GIVEN** only the morning reminder is on, at 6:30 AM
- **WHEN** the person opens Settings
- **THEN** the Reminders row reads "Morning 6:30 AM"
