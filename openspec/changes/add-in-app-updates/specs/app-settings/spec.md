## ADDED Requirements

### Requirement: Updates row
Settings SHALL show an Updates row that opens the Updates screen and says which version is
installed. When a newer version is known, the row SHALL stand out and name that version instead.

#### Scenario: New version known
- **GIVEN** the last check found version 0.5.0 and 0.4.0 is installed
- **WHEN** the person opens Settings
- **THEN** the Updates row stands out and reads "New version 0.5.0"
