# Tasks

## 1. Ongoing session

- [x] 1.1 Add `androidx.wear:wear-ongoing` and `POST_NOTIFICATIONS`; verify `./gradlew :app:assembleDebug`
- [x] 1.2 Add `OngoingSessionNotifier` (channel, notification, OngoingActivity) with a monochrome icon and en/ar strings, provided by a new `corePresentationModule`; verify compile
- [x] 1.3 Add `CountingSession(label)` (keep screen on, ask permission once, post/cancel) and use it on the dhikr counter and tasbih; verify `./gradlew :app:testDebugUnitTest` still passes

## 2. Integration

- [x] 2.1 On the emulator: open a counter, verify the permission prompt, the ongoing notification (`dumpsys notification`), its removal on back, and that the screen still stays on past the timeout
