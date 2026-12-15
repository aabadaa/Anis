## ADDED Requirements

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
