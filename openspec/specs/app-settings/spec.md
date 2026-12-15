# app-settings Specification

## Purpose
Lets the person turn vibration and auto-advance on or off and read how input works.

## Requirements

### Requirement: Vibration setting
Settings SHALL offer a Vibration switch, on by default, that controls all counting vibrations.

#### Scenario: Turn vibration off
- **WHEN** the person turns Vibration off
- **THEN** counting gives no vibration until it is turned on again

### Requirement: Auto-advance setting
Settings SHALL offer a "Move on when a dhikr is done" switch, on by default, that controls auto-advance in the counter.

#### Scenario: Default
- **WHEN** the app is first installed
- **THEN** both switches are on

### Requirement: Help and credits
Settings SHALL show how to count (tap, double pinch, bezel), that double pinch uses the Wear OS 7 hand gestures or, on other watches such as Galaxy Watch, the motion sensors, and the adhkar text credit.

#### Scenario: Credit shown
- **WHEN** the person scrolls settings
- **THEN** the Seen Arabic adhkar credit is visible
