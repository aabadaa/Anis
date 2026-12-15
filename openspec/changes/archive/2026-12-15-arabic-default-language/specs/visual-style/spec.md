# Spec Delta

## MODIFIED Requirements

### Requirement: Numbers follow the interface language
Counts, positions and targets SHALL use the digits of the interface language, the same on every screen: Arabic-Indic digits (٣٣) in Arabic whatever the region, Western digits (33) in English.

#### Scenario: Arabic (Saudi Arabia)
- **GIVEN** the interface language is Arabic and the tasbih count is 21
- **WHEN** the tasbih opens
- **THEN** the count shows ٢١, as do the home card and the dhikr picker

#### Scenario: Arabic counter
- **WHEN** a dhikr is counted to 3 of 33 in Arabic
- **THEN** the counter shows ٣ / ٣٣
