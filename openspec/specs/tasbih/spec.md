# tasbih Specification

## Purpose
A free tasbih counter for a chosen dhikr, with a per-dhikr count, a round buzz interval and a running total.

## Requirements

### Requirement: Choose the tasbih dhikr
The tasbih SHALL offer a fixed list of nine adhkar, each with its own saved count; picking one SHALL select it and return to the counter.

#### Scenario: Switch dhikr
- **GIVEN** "سبحان الله" has 10 and "الحمد لله" has 4
- **WHEN** the person picks "الحمد لله"
- **THEN** the counter shows 4

### Requirement: Count and undo
Each count SHALL add one to the selected dhikr's count and to the running total; undo SHALL take one from both and never below zero.

#### Scenario: Undo
- **WHEN** the selected count is 5 and the person undoes
- **THEN** the count is 4

### Requirement: Round buzz
Each dhikr SHALL have a round interval (default 33 or 100 by dhikr; choices 7, 10, 33, 99, 100, 1000 or off). Reaching a multiple of the interval SHALL give the strong pulse; an emerald misbaha ring SHALL fill once per round and the screen SHALL show rounds done. With the interval off, the ring SHALL be hidden and the running total shown.

#### Scenario: End of round
- **GIVEN** the interval is 33 and the count is 32
- **WHEN** the person counts
- **THEN** the strong pulse plays, the ring is full and "1 round of 33 done" shows

#### Scenario: Buzz off
- **WHEN** the interval is set to off
- **THEN** no ring shows and "Total N" shows

### Requirement: Reset the selected dhikr
Reset SHALL be a small round button that needs a second tap within three seconds, turning coral and saying so in the rounds line after the first tap, and then set the selected dhikr's count to zero, keeping the running total.

#### Scenario: Confirmed reset
- **WHEN** the person taps Reset twice within three seconds
- **THEN** the selected count is 0 and the total is unchanged

### Requirement: Controls fit the round screen
The tasbih's phrase chip, count, rounds line and buttons SHALL stay inside the misbaha on the smallest round screen (192 dp), with the phrase chip in the ring's opening under the clock.

#### Scenario: Small round watch
- **WHEN** the tasbih opens on a 192 dp round screen
- **THEN** no control is cut off by the screen's edge or covers the beads
