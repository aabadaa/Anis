# Proposal

## Why

The motion-sensor double pinch works on Galaxy Watch, but counting a long tasbih with two
pinches each time is tiring. The person asked for a single-pinch mode, with a way back to double
pinch if single pinch counts by itself too often.

Recordings on a Galaxy Watch 8 showed that a pinch makes two jolts (fingers meeting, then
parting) and that the wrist turns up to 2.6 rad/s during a pinch but 4 to 11 rad/s during arm
movement.

## What Changes

- Add a "Single pinch" switch in Settings, off by default (DataStore key `single_pinch`).
- When it is on, each pinch counts one: the first jolt counts and the release jolt falls inside
  a 600 ms rest. When it is off, double pinch works as before.
- Generalise `DoublePinchDetector` into `PinchDetector` with a config per mode;
  `PinchSensor.pinches(single)`.
- Add a "Pinch sensitivity" screen (from Settings) with a level from 1 (firm pinch) to 9 (light
  pinch), default 5 (DataStore key `pinch_sensitivity`), changed with the bezel or crown or − / +.
  The detector runs on that screen at the level shown, and a star flashes with a tick for each pinch,
  so the person can tune and test in one place.
- English and Arabic strings.

Out of scope: automatic per-person calibration, and the Wear OS 7 framework gesture, which stays double pinch.

## Capabilities

- counting-input: single-pinch mode.
- app-settings: the switch and the sensitivity screen.
