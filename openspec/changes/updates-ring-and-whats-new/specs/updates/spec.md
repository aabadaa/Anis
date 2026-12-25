## ADDED Requirements

### Requirement: Download ring
While it downloads an update, the Updates screen SHALL show the progress as a ring of beads round
the edge of the screen, open at the top for the clock, with the percent and the version in the middle.

#### Scenario: Half way
- **GIVEN** the person tapped Update now
- **WHEN** half of the APK is downloaded
- **THEN** about half of the beads are filled and the middle reads 50%

### Requirement: What's new
When there is a new version, the Updates screen SHALL list under Update now what is new in every
version after the installed one, newest first, in the app's language. When this cannot be read,
the list SHALL be left out and the update SHALL work as before.

#### Scenario: Two versions behind
- **GIVEN** 0.3.0 is installed and 0.5.0 is the latest release
- **WHEN** the person opens the Updates screen
- **THEN** the list shows 0.5.0 and then 0.4.0, and not 0.3.0

#### Scenario: No notes
- **GIVEN** the notes of the new release can't be read
- **WHEN** the person opens the Updates screen
- **THEN** Update now is offered without a list
