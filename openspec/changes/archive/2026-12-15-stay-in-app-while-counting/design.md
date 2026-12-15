# Design

## Context

See proposal.md. `KeepScreenOn` sets FLAG_KEEP_SCREEN_ON while a counting screen is composed;
on the emulator and a Galaxy Watch (Wear OS 6, 15 s timeout) the screen stayed on for 30 s.
The app targets SDK 36, so on Wear OS 6 it stays visible, dimmed, when the screen goes ambient.
The remaining gap is the system's second timeout, which returns to the watch face.

## Goals / Non-Goals

**Goals:** come back to Anis after wrist-down; one place that marks "counting is in progress".

**Non-Goals:** a foreground service (no background work is needed: counting only happens while
the screen is shown), custom ambient drawing, Live Updates.

## Decisions

- **Ongoing notification without a service.** `OngoingActivity` decorates any ongoing
  notification; nothing runs in the background, so a foreground service would add a service
  type and lifecycle for no gain. Alternative (FGS as in the docs sample) rejected for KISS.
- **One composable, `CountingSession(label)`,** in `core/presentation`, replaces the call to
  `KeepScreenOn()` on both counting screens. It keeps the screen on, asks for the permission
  once (remembered with `rememberSaveable` plus the system's own "don't ask again"), and posts
  the notification in a `DisposableEffect`, cancelling it on dispose. Disposal happens when the
  screen leaves composition, not when the screen turns off, which is the behaviour we want.
- **`OngoingSessionNotifier`** (plain class, Koin `single`) owns the channel, notification and
  `OngoingActivity`. The touch intent opens `MainActivity` with `FLAG_ACTIVITY_SINGLE_TOP`, so the
  existing back stack and counter position are kept.
- **Quiet notification.** `CATEGORY_PROGRESS`, low-importance channel, `setSilent(true)`, so it
  never buzzes over the counting haptics.
- **Koin:** a new `corePresentationModule` provides the notifier as a `single`.

## Risks / Trade-offs

- [Permission refused] → behaviour falls back to 0.1 (screen on, but may return to watch face).
- [Process killed while a counting screen is open leaves the notification] → tapping it opens
  Anis, and it is replaced and cancelled the next time a counting screen opens and closes.
