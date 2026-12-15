# Spec Delta

## MODIFIED Requirements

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
