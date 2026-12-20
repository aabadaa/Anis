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
