# dhikr-counter Specification

## Purpose
Counts a session's adhkar one at a time, moving through the session until every dhikr reaches its target.

## Requirements

### Requirement: Counter shows one dhikr
The counter SHALL show the current dhikr's position in the session, its full text in Amiri (scrollable, fading at an edge that has more), its count against its target, and a misbaha ring filled by count divided by target: one bead per count up to 40, or a thread with a moving bead above 40. The ring SHALL leave an opening at the top for the clock, fill clockwise, and glow once when the target is reached.

#### Scenario: Ring follows counting
- **WHEN** a dhikr with target 3 is counted twice
- **THEN** the counter shows "2 / 3" and two of the ring's three beads are filled

#### Scenario: Large target
- **WHEN** a dhikr with target 100 has been counted 33 times
- **THEN** the ring is a thread filled a third of the way round, with its bead at that point

### Requirement: Count up to the target
Each count SHALL add one to the current dhikr's count for today and SHALL never go above its target. Counts made faster than storage writes SHALL all be kept.

#### Scenario: Fast counting
- **WHEN** the person counts 3 times in quick succession on a dhikr with target 33 and count 0
- **THEN** its count becomes 3

### Requirement: Undo one count
Undo SHALL take one away from the current dhikr's count and SHALL never go below zero.

#### Scenario: Undo at zero
- **WHEN** the count is 0 and the person undoes
- **THEN** the count stays 0

### Requirement: Move on when a dhikr is done
With auto-advance on, reaching a dhikr's target SHALL move to the next unfinished dhikr (wrapping round) after a short pause, ignoring counts during that pause. With auto-advance off, the next count on a finished dhikr SHALL move on instead.

#### Scenario: Auto-advance
- **GIVEN** auto-advance is on
- **WHEN** the current dhikr reaches its target
- **THEN** about 0.7 s later the next unfinished dhikr is shown

#### Scenario: Manual advance
- **GIVEN** auto-advance is off and the current dhikr is done
- **WHEN** the person counts
- **THEN** the next unfinished dhikr is shown and no count is added

### Requirement: Finish the session
When no unfinished dhikr is left, the counter SHALL show the session's medallion (a shamsa in the morning, a crescent in the evening) over تقبّل الله with a closing line, a Back button, and play the finished vibration.

#### Scenario: Last dhikr done
- **WHEN** the last unfinished dhikr reaches its target
- **THEN** the closing screen shows تقبّل الله and, in English, "May Allah accept it"
