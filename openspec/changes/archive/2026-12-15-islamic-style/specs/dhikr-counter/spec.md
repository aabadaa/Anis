# Spec Delta

## MODIFIED Requirements

### Requirement: Counter shows one dhikr
The counter SHALL show the current dhikr's position in the session, its full text in Amiri (scrollable, fading at an edge that has more), its count against its target, and a misbaha ring filled by count divided by target: one bead per count up to 40, or a thread with a moving bead above 40. The ring SHALL leave an opening at the top for the clock, fill clockwise, and glow once when the target is reached.

#### Scenario: Ring follows counting
- **WHEN** a dhikr with target 3 is counted twice
- **THEN** the counter shows "2 / 3" and two of the ring's three beads are filled

#### Scenario: Large target
- **WHEN** a dhikr with target 100 has been counted 33 times
- **THEN** the ring is a thread filled a third of the way round, with its bead at that point

### Requirement: Finish the session
When no unfinished dhikr is left, the counter SHALL show the session's medallion (a shamsa in the morning, a crescent in the evening) over تقبّل الله with a closing line, a Back button, and play the finished vibration.

#### Scenario: Last dhikr done
- **WHEN** the last unfinished dhikr reaches its target
- **THEN** the closing screen shows تقبّل الله and, in English, "May Allah accept it"
