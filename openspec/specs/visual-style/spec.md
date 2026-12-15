# visual-style Specification

## Purpose
Gives Anis its Islamic look on a small round watch: the night-illumination theme, the bundled Arabic fonts, the drawn ornaments and misbaha stones, numbers in the interface's digits, and the app icon.

## Requirements

### Requirement: Islamic visual style
Every screen SHALL use the Anis theme: a black background, warm white text, bright illumination gold for titles, counts, icons and main buttons, ink-emerald cards with a clear gold frame, Amiri for adhkar and tasbih phrases, and Noto Kufi Arabic for titles and numbers, with labels in SemiBold. Every text colour SHALL have at least 7:1 contrast on its background so the screen reads in daylight. There SHALL be one theme, with no theme switch.

#### Scenario: Home screen
- **WHEN** the home screen opens
- **THEN** the app's name shows in gold between two 8-point stars, and each card shows its drawn emblem inside a ring of today's progress

#### Scenario: Daylight
- **WHEN** the watch is read outdoors
- **THEN** text, gold titles and card frames are bright on the black ground, with no light background

### Requirement: A stone for each misbaha
Each counter SHALL draw its misbaha in its own stone: amber for morning adhkar, lapis for evening adhkar and emerald for the free tasbih.

#### Scenario: Evening counter
- **WHEN** an evening dhikr is open on the counter
- **THEN** its beads are lapis

### Requirement: Numbers follow the interface language
Counts, positions and targets SHALL use the digits of the interface language, the same on every screen: Arabic-Indic digits (٣٣) in Arabic whatever the region, Western digits (33) in English.

#### Scenario: Arabic (Saudi Arabia)
- **GIVEN** the interface language is Arabic and the tasbih count is 21
- **WHEN** the tasbih opens
- **THEN** the count shows ٢١, as do the home card and the dhikr picker

#### Scenario: Arabic counter
- **WHEN** a dhikr is counted to 3 of 33 in Arabic
- **THEN** the counter shows ٣ / ٣٣

### Requirement: Freely licensed fonts and drawn ornaments
Bundled fonts SHALL be under the SIL Open Font License with their licence texts in the app's assets, and ornaments (stars, medallions, beads, icons) SHALL be drawn from geometry rather than image files.

#### Scenario: Credits
- **WHEN** the person opens settings
- **THEN** the credits name Amiri and Noto Kufi Arabic and their licence

### Requirement: App icon
The launcher icon SHALL show أنيس in gold Kufic inside an 8-point star with a rim of gold dots on deep emerald, drawn as vectors.

#### Scenario: App list
- **WHEN** the person opens the watch's app list
- **THEN** Anis shows that icon
