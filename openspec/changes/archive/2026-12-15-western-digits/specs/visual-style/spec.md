# Spec Delta

## MODIFIED Requirements

### Requirement: Numbers follow the interface language
Counts, positions and targets SHALL use Western digits (33) in both Arabic and English, whatever the region, the same on every screen.

#### Scenario: Arabic (Saudi Arabia)
- **GIVEN** the interface language is Arabic, the watch's region is Saudi Arabia and the tasbih count is 21
- **WHEN** the tasbih opens
- **THEN** the count shows 21, as do the home card and the dhikr picker

#### Scenario: Arabic counter
- **WHEN** a dhikr is counted to 3 of 33 in Arabic
- **THEN** the counter shows 3 / 33
