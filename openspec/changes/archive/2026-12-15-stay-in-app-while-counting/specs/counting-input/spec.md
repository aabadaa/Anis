# Spec Delta

## ADDED Requirements

### Requirement: Stay in front while counting
While a counting screen is open, Anis SHALL show an ongoing notification marked as an ongoing activity, naming what is being counted, so that after the screen turns off the watch returns to Anis rather than the watch face. Leaving the counting screen SHALL remove it.

#### Scenario: Wrist lowered mid-session
- **GIVEN** the morning counter is open
- **WHEN** the person lowers their wrist and the system's return-to-watch-face timeout passes
- **THEN** raising the wrist shows the counter at the same dhikr

#### Scenario: Leaving the counter
- **WHEN** the person goes back from the counter to the session list
- **THEN** the ongoing notification is removed

#### Scenario: Reopen from the ongoing indicator
- **GIVEN** a counting screen is open and the person switched to another app
- **WHEN** they tap the ongoing indicator or notification
- **THEN** Anis opens on that counting screen

### Requirement: Ask once for the notification permission
On Wear OS 4 and newer, the first time a counting screen opens without notification permission, Anis SHALL ask for it once. If it is refused, counting SHALL work as before without the ongoing notification.

#### Scenario: Permission refused
- **GIVEN** the person refused the notification permission
- **WHEN** they open the tasbih
- **THEN** counting works, no notification shows, and Anis does not ask again
