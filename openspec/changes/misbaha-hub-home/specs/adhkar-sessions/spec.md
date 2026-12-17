# Spec Delta

## MODIFIED Requirements

### Requirement: Home shows sessions with today's progress
The home screen SHALL show the tasbih, the morning session and the evening session as three circles on one screen without scrolling, with a settings button between the two lower circles. One circle SHALL be big in the middle and the other two small at the bottom right and bottom left; the tasbih SHALL start in the middle with morning at the bottom right and evening at the bottom left. Each session circle SHALL show how many of its adhkar are done today out of its total once the adhkar are loaded, or a check badge when all are done. A bezel or crown step SHALL bring the next circle to the middle, tapping a small circle SHALL bring it to the middle, and tapping the middle circle SHALL open it.

#### Scenario: Progress on home
- **GIVEN** 3 of 24 morning adhkar reached their target today
- **WHEN** the person opens the app
- **THEN** the morning circle shows 3/24

#### Scenario: Tasbih summary on home
- **WHEN** the selected tasbih dhikr has a count of 12
- **THEN** the middle circle shows that dhikr's text and 12

#### Scenario: Finished session
- **GIVEN** every evening dhikr reached its target today
- **WHEN** the person opens the app
- **THEN** the evening circle shows a check badge instead of its count

#### Scenario: Bezel rotates the circles
- **GIVEN** the tasbih is in the middle, morning at the bottom right and evening at the bottom left
- **WHEN** the bezel turns one step clockwise
- **THEN** morning moves to the middle and grows, the tasbih moves to the bottom left and evening to the bottom right

#### Scenario: Opening from home
- **GIVEN** morning is in the middle
- **WHEN** the person taps the middle circle
- **THEN** the morning session opens
