# adhkar-sessions Specification

## Purpose
Lets the person open the morning or evening adhkar, see today's progress on each dhikr, and start a session over.

## Requirements

### Requirement: Home shows sessions with today's progress
The home screen SHALL list the morning session, the evening session, the tasbih and settings. Each session entry SHALL show how many of its adhkar are done today out of its total once the adhkar are loaded.

#### Scenario: Progress on home
- **GIVEN** 3 of 24 morning adhkar reached their target today
- **WHEN** the person opens the app
- **THEN** the morning entry shows "3 of 24 done"

#### Scenario: Tasbih summary on home
- **WHEN** the selected tasbih dhikr has a count of 12
- **THEN** the tasbih entry shows that dhikr's text and 12

### Requirement: A session holds its own adhkar
A session SHALL contain every bundled dhikr marked for its period plus every dhikr marked for both periods, ordered by dhikr id.

#### Scenario: Shared dhikr appears in both sessions
- **WHEN** a dhikr is marked for both morning and evening
- **THEN** it appears in the morning list and the evening list

### Requirement: Session list shows each dhikr's count
The session screen SHALL list each dhikr with today's count and its target, and SHALL mark adhkar that reached their target as done.

#### Scenario: Partly counted dhikr
- **WHEN** a dhikr with target 3 was counted once today
- **THEN** its entry shows "1 / 3" and is not marked done

### Requirement: Start or continue a session
The session screen SHALL offer Start when nothing was counted today and Continue otherwise; both SHALL open the counter at the first unfinished dhikr, or the first dhikr when all are done. Tapping a dhikr SHALL open the counter at that dhikr.

#### Scenario: Continue after a break
- **GIVEN** the first two adhkar are done
- **WHEN** the person taps Continue
- **THEN** the counter opens at the third dhikr

### Requirement: Counts reset each day
A session's counts SHALL apply to the current calendar day only and SHALL read as zero on a new day.

#### Scenario: Next day
- **GIVEN** the morning session was completed yesterday
- **WHEN** the person opens it today
- **THEN** every dhikr shows a count of 0

### Requirement: Start over
When anything was counted today, the session screen SHALL offer Start over, which SHALL need a second tap within three seconds and then set every count of that session to zero.

#### Scenario: Confirmed start over
- **WHEN** the person taps Start over and taps again within three seconds
- **THEN** all counts of that session become 0

#### Scenario: Unconfirmed start over
- **WHEN** the person taps Start over once and waits three seconds
- **THEN** no count changes and the button returns to Start over

### Requirement: Saved data survives updates
Counts, tasbih state and settings saved by an earlier version SHALL still be read after the app is updated.

#### Scenario: Update keeps progress
- **GIVEN** 5 morning adhkar were done today on version 0.1
- **WHEN** the app is updated and opened the same day
- **THEN** the morning entry shows 5 done
