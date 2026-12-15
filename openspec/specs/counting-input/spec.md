# counting-input Specification

## Purpose
Defines how the person counts and undoes on counting screens without looking: tap, double pinch, bezel or crown, with vibration feedback.

## Requirements

### Requirement: Count by tap
A tap anywhere on a counting screen's counting area SHALL count one.

#### Scenario: Tap
- **WHEN** the person taps the counting area
- **THEN** one count is added

### Requirement: Count by double pinch
On Wear OS 7 watches that offer the primary one-handed gesture, the gesture SHALL count one, and a hand hint SHALL show briefly when the gesture becomes available. Elsewhere the gesture SHALL do nothing.

#### Scenario: Pinch available
- **WHEN** the watch supports the gesture and the person double pinches
- **THEN** one count is added

### Requirement: Count and undo by rotary input
Turning the bezel or crown clockwise by one step SHALL count one; anticlockwise by one step SHALL undo one. A change of direction SHALL start a new step.

#### Scenario: Bezel click clockwise
- **WHEN** rotary input of at least one step arrives clockwise
- **THEN** one count is added

#### Scenario: Direction change
- **WHEN** a part step clockwise is followed by anticlockwise input
- **THEN** the clockwise part is dropped and only the anticlockwise input counts toward a step

### Requirement: Vibration feedback
When vibration is on, each count SHALL give a light tick, reaching a target SHALL give a strong pulse, a count that changes nothing SHALL give a reject tick, and finishing a session SHALL give a long pulse. When vibration is off, none SHALL play.

#### Scenario: Vibration off
- **GIVEN** vibration is off in settings
- **WHEN** the person reaches a target
- **THEN** no vibration plays

### Requirement: Screen stays on while counting
Counting screens SHALL keep the screen on while they are open.

#### Scenario: Long session
- **WHEN** the counter is open and idle past the screen timeout
- **THEN** the screen stays on
