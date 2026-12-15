# Spec Delta

## ADDED Requirements

### Requirement: Arabic by default
The interface SHALL be in Arabic, right to left, on first launch, whatever the watch's system language.

#### Scenario: English watch
- **GIVEN** the watch's system language is English
- **WHEN** Anis is opened for the first time
- **THEN** every screen is in Arabic

### Requirement: Language setting
Settings SHALL offer a Language row showing the current language in its own script (العربية or English); tapping it SHALL switch the interface to the other language at once, and the choice SHALL be kept across restarts.

#### Scenario: Switch to English
- **WHEN** the person taps Language while the interface is Arabic
- **THEN** the interface becomes English, left to right, and stays English after the app restarts
