# Tasks

- [x] Record firm pinches, light pinches and arm movement on a Galaxy Watch 8. Verified: logged jolt, noise and gyro values.
- [x] Turn `DoublePinchDetector` into `PinchDetector` with SINGLE and DOUBLE configs. Verified: unit tests.
- [x] Add the `singlePinch` setting, switch and strings (English, Arabic). Verified: ./gradlew build.
- [x] Pick the mode in `CounterSurface`. Verified: ./gradlew build.
- [x] Add `pinchSensitivity` (1 to 9) and `PinchDetector.config(single, sensitivity)`. Verified: unit tests.
- [x] Add the Pinch sensitivity screen with bezel, − / + and a live pinch test. Verified: on the Galaxy Watch 8 (layout, navigation); the person tries the bezel by hand.
- [x] Try single pinch on the watch. Verified: on the watch, the person asked for less sensitivity, which led to the sensitivity screen.
