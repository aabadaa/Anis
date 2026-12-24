## ADDED Requirements

### Requirement: Daily check
Anis SHALL look for a newer release on GitHub once a day, while the watch is connected and its
battery is not low. It SHALL announce each new version once, by a notification that opens the
Updates screen. It SHALL NOT download or install anything by itself.

#### Scenario: New version
- **GIVEN** a version newer than the installed one is released
- **WHEN** the daily check runs, today and again tomorrow
- **THEN** one notification names the new version, and no second one comes for it

#### Scenario: Offline
- **GIVEN** GitHub can't be reached
- **WHEN** the daily check runs
- **THEN** nothing is shown, and Anis tries again later

### Requirement: Updates screen
The Updates screen SHALL show the installed version and check for a newer one when it opens. When
there is one, it SHALL offer Update now, which downloads the APK, shows the progress and hands the
APK to the system to install. Counts and settings SHALL be kept.

#### Scenario: Up to date
- **GIVEN** the latest release is installed
- **WHEN** the person opens the Updates screen
- **THEN** it says Anis is up to date and offers Check again

#### Scenario: Not allowed to install apps
- **GIVEN** the person has not allowed Anis to install apps
- **WHEN** they tap Update now
- **THEN** the screen explains why Anis needs this and opens the setting

### Requirement: Checked download
Anis SHALL install an APK only when its size, and its SHA-256 when GitHub gives one, match the
release. The system SHALL accept it only when it is signed with the key of the installed Anis.

#### Scenario: Damaged download
- **GIVEN** the downloaded APK does not match the release
- **WHEN** the download ends
- **THEN** it is not installed, and the screen says so and offers to try again
