## ADDED Requirements

### Requirement: Count by motion-sensor double pinch
On watches where the Wear OS one-handed gesture is not available, a double pinch detected from
the motion sensors SHALL count one while a counting screen is in front, with nothing to turn on.
The sensors SHALL be off when no counting screen is in front or once the framework gesture is
available.

#### Scenario: Double pinch with the arm still
- **GIVEN** a Galaxy Watch with the counter open
- **WHEN** the person taps index finger and thumb together twice
- **THEN** one count is added

#### Scenario: Single pinch
- **GIVEN** the counter is open
- **WHEN** the person pinches once
- **THEN** nothing is counted

#### Scenario: Framework gesture available
- **GIVEN** a watch whose gesture framework reports the gesture available
- **WHEN** the person double pinches
- **THEN** exactly one count is added

## MODIFIED Requirements

### Requirement: Count by double pinch
On Wear OS 7 watches that offer the primary one-handed gesture, the gesture SHALL count one, and a hand hint SHALL show briefly when the gesture becomes available. On other watches the double pinch SHALL come from the motion sensors (see "Count by motion-sensor double pinch").

#### Scenario: Pinch available
- **WHEN** the watch supports the gesture and the person double pinches
- **THEN** one count is added
