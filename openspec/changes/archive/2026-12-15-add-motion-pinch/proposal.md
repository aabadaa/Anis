# Proposal

## Why

Double pinch counting uses the Wear OS 7 one-handed gesture API. Galaxy Watch 8 runs
Wear OS 6 and has no gesture framework, so the pinch does nothing there. Samsung's own
pinch detector is a system service that third-party apps are not allowed to reach
(checked on the watch: hidden API block and SELinux denial). Samsung's Universal gestures
accessibility mode would work, but it changes watch-wide settings, which the person does not want.

Anis can instead notice a double pinch itself from the watch's motion sensors: each pinch
sends a short, sharp jolt through the wrist, and two jolts close together while the arm is
still are a double pinch.

## What Changes

- On watches where the Wear OS gesture framework has not reported the gesture as available,
  listen to the accelerometer and gyroscope while a counting screen is in front, and count one
  when a double pinch is detected. Nothing to turn on: the person asked for no switch.
  Sensors stop as soon as the screen leaves the foreground, or when the framework gesture
  becomes available, so a pinch never counts twice.
- Detection logic is a plain Kotlin class, unit tested with recorded sample shapes.

- Update the settings help text (English and Arabic).

Out of scope: a settings switch, running the detector in the background or with the screen off, single pinch,
other hand gestures, Samsung's system pinch service, Universal gestures setup, and changing
any watch setting.

## Capabilities

- counting-input: adds motion-sensor double pinch.
- app-settings: help text names the motion sensors.

## Impact

`core/domain` (new PinchSensor interface), `core/data` (sensor implementation and
detector), `core/di`, `core/presentation/CounterSurface`, help strings. Extra battery use only while a
counter is open on a watch without the gesture framework.
