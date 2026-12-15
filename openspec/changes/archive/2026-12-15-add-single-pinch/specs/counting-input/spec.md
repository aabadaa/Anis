## ADDED Requirements

### Requirement: Single pinch mode
When "Single pinch" is on and Anis detects the pinch with the motion sensors, one pinch SHALL
count one, and the jolt of the fingers parting right after SHALL NOT count again. Taps while the
wrist turns fast (arm movement) SHALL NOT count.

#### Scenario: One pinch
- **GIVEN** Single pinch is on and the counter is open
- **WHEN** the person pinches once
- **THEN** one count is added

#### Scenario: Arm movement
- **GIVEN** Single pinch is on
- **WHEN** a jolt arrives while the wrist turns faster than 3 rad/s
- **THEN** nothing is counted

### Requirement: Pinch sensitivity applies to counting
Motion-sensor pinch detection SHALL use the Pinch sensitivity level for both single and double
pinch: higher levels accept lighter jolts.

#### Scenario: Light pinch at high sensitivity
- **GIVEN** Single pinch is on and the level is 9
- **WHEN** the person pinches lightly
- **THEN** one count is added
