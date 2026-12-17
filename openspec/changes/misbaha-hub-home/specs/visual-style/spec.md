# Spec Delta

## MODIFIED Requirements

### Requirement: Islamic visual style
Every screen SHALL use the Anis theme: a black background, warm white text, bright illumination gold for titles, counts, icons and main buttons, ink-emerald cards with a clear gold frame, Amiri for adhkar and tasbih phrases, and Noto Kufi Arabic for titles and numbers, with labels in SemiBold. Every text colour SHALL have at least 7:1 contrast on its background so the screen reads in daylight. There SHALL be one theme, with no theme switch.

#### Scenario: Home screen
- **WHEN** the home screen opens
- **THEN** the app's name and today's weekday and Hijri date show in gold under the clock, each circle shows its drawn emblem, and the edge of the screen is a misbaha of three arcs, one beside each circle, filled with that circle's progress in its stone (emerald for the tasbih, amber for morning, lapis for evening)

#### Scenario: Both sessions done
- **GIVEN** the morning and evening adhkar are both finished today
- **WHEN** the home screen opens
- **THEN** a short du'a replaces the name and date

#### Scenario: Daylight
- **WHEN** the watch is read outdoors
- **THEN** text, gold titles and card frames are bright on the black ground, with no light background
