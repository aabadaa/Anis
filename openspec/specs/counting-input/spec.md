# counting-input Specification

## Purpose
Defines how the person counts and undoes on counting screens without looking: tap, double pinch, bezel or crown, with vibration feedback.

## Requirements

### Requirement: Count by tap
A tap anywhere on a counting screen's counting area SHALL count one.

#### Scenario: Tap
- **WHEN** the person taps the counting area
- **THEN** one count is added

### Requirement: Count by double pinch
On Wear OS 7 watches that offer the primary one-handed gesture, the gesture SHALL count one, and a hand hint SHALL show briefly when the gesture becomes available. On other watches the double pinch SHALL come from the motion sensors (see "Count by motion-sensor double pinch").

#### Scenario: Pinch available
- **WHEN** the watch supports the gesture and the person double pinches
- **THEN** one count is added

### Requirement: Count and undo by rotary input
Turning the bezel or crown clockwise by one step SHALL count one; anticlockwise by one step SHALL undo one. A change of direction SHALL start a new step.

#### Scenario: Bezel click clockwise
- **WHEN** rotary input of at least one step arrives clockwise
- **THEN** one count is added

#### Scenario: Direction change
- **WHEN** a part step clockwise is followed by anticlockwise input
- **THEN** the clockwise part is dropped and only the anticlockwise input counts toward a step

### Requirement: Vibration feedback
When vibration is on, each count SHALL give a light tick, reaching a target SHALL give a strong pulse, a count that changes nothing SHALL give a reject tick, and finishing a session SHALL give a long pulse. When vibration is off, none SHALL play.

#### Scenario: Vibration off
- **GIVEN** vibration is off in settings
- **WHEN** the person reaches a target
- **THEN** no vibration plays

### Requirement: Screen stays on while counting
Counting screens SHALL keep the screen on while they are open.

#### Scenario: Long session
- **WHEN** the counter is open and idle past the screen timeout
- **THEN** the screen stays on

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
On Wear OS 4 and newer, the first time a counting screen opens without notification permission, Anis SHALL first explain why it wants notifications (to return to the counter after the screen sleeps, with a silent notification only while counting, and that counting works without it), then on Allow ask for the permission once. After Not now or any answer to the prompt, Anis SHALL not ask again; without permission counting SHALL work as before.

#### Scenario: Permission refused
- **GIVEN** the person refused the notification permission
- **WHEN** they open the tasbih
- **THEN** counting works, no notification shows, and Anis does not ask again

#### Scenario: Explanation first
- **WHEN** the person opens a counter for the first time on Wear OS 4 or newer
- **THEN** Anis shows the explanation with Allow and Not now before any system prompt

#### Scenario: Not now
- **WHEN** the person taps Not now
- **THEN** the counter shows, no system prompt appears, and the explanation does not return

### Requirement: Count by motion-sensor double pinch
On watches where the Wear OS one-handed gesture is not available, a double pinch detected from
the motion sensors SHALL count one while a counting screen is in front, with nothing to turn on.
The sensors SHALL be off when no counting screen is in front or once the framework gesture is
available.

#### Scenario: Double pinch with the arm still
- **GIVEN** a Galaxy Watch with the counter open
- **WHEN** the person taps index finger and thumb together twice
- **THEN** one count is added

#### Scenario: Single pinch
- **GIVEN** the counter is open
- **WHEN** the person pinches once
- **THEN** nothing is counted

#### Scenario: Framework gesture available
- **GIVEN** a watch whose gesture framework reports the gesture available
- **WHEN** the person double pinches
- **THEN** exactly one count is added

### Requirement: Single pinch mode
When "Single pinch" is on and Anis detects the pinch with the motion sensors, one pinch SHALL
count one, and the jolt of the fingers parting right after SHALL NOT count again. Taps while the
wrist turns fast (arm movement) SHALL NOT count.

#### Scenario: One pinch
- **GIVEN** Single pinch is on and the counter is open
- **WHEN** the person pinches once
- **THEN** one count is added

#### Scenario: Arm movement
- **GIVEN** Single pinch is on
- **WHEN** a jolt arrives while the wrist turns faster than 3 rad/s
- **THEN** nothing is counted

### Requirement: Pinch sensitivity applies to counting
Motion-sensor pinch detection SHALL use the Pinch sensitivity level for both single and double
pinch: higher levels accept lighter jolts.

#### Scenario: Light pinch at high sensitivity
- **GIVEN** Single pinch is on and the level is 9
- **WHEN** the person pinches lightly
- **THEN** one count is added
