# Proposal

## Why

The person counts adhkar with the watch on their wrist, often lowering it between counts.
Counting screens already keep the screen on past the timeout, but lowering the wrist or
covering the watch still turns the screen off, and after the system's "return to watch face"
timeout the watch shows the watch face instead of Anis. The person then has to reopen the app
and find their place again.

## What Changes

- While a counting screen (dhikr counter or tasbih) is open, Anis shows an ongoing
  notification marked as a Wear OS Ongoing Activity, so the watch returns to Anis instead of
  the watch face and the activity can be reopened from the watch face's ongoing indicator.
- The notification is removed when the person leaves the counting screen.
- On first open of a counting screen on Wear OS 4 and newer, Anis asks once for the
  notification permission. Without it, counting works as before, minus the ongoing indicator.
- Keeping the screen on is unchanged (verified on the emulator and a Galaxy Watch).

Out of scope: a foreground service, ambient-specific drawing, Live Updates (Wear OS 7).

## Capabilities

### New Capabilities
- None.

### Modified Capabilities
- `counting-input`: adds staying in front of the watch face while counting.

## Impact

- New dependency `androidx.wear:wear-ongoing:1.1.1`.
- Manifest: `POST_NOTIFICATIONS` permission.
- New `core/presentation` ongoing-session code, a monochrome notification icon, strings (en, ar).
