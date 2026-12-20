# Spec Delta

## ADDED Requirements

### Requirement: Dim while idle
A counting screen SHALL dim after 5 seconds without a touch or a bezel or crown turn: the screen brightness SHALL drop to a low level and the screen SHALL show only outlines in soft colours, with no buttons. The screen SHALL stay on and every way of counting SHALL keep working while dimmed.

#### Scenario: Idle
- **GIVEN** a counting screen is open
- **WHEN** nothing touches the screen or turns the bezel for 5 seconds
- **THEN** the screen dims to the outline look

#### Scenario: Pinch while dimmed
- **GIVEN** the counting screen is dimmed
- **WHEN** the person pinches
- **THEN** it counts one and the screen stays dimmed

#### Scenario: Tap or bezel while dimmed
- **GIVEN** the counting screen is dimmed
- **WHEN** the person taps the screen or turns the bezel clockwise
- **THEN** it counts one and the screen returns to full brightness

### Requirement: Ambient while covered
With the watch's Always On Display on, Anis SHALL support the watch's ambient mode. In ambient, such as when a palm covers the screen, a counting screen SHALL show its dimmed outline look instead of the screen turning off, and any other Anis screen SHALL show black. Leaving ambient SHALL bring the counting screen back at full brightness.

#### Scenario: Palm over the counter
- **GIVEN** Always On Display is on and a counting screen is open
- **WHEN** the person covers the screen with a palm
- **THEN** the counter stays visible in the dimmed outline look

#### Scenario: Always On Display off
- **GIVEN** Always On Display is off
- **WHEN** the person covers the screen with a palm
- **THEN** the screen turns off as before
