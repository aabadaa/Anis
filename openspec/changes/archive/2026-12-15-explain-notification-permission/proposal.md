# Proposal

## Why

The system notification prompt alone does not say why a counting app wants notifications,
so people may refuse it and lose the return-to-counter behaviour.

## What Changes

- Before the system prompt, the first counting screen shows a short explanation (Arabic and
  English): the screen turns off when the wrist is lowered, a small silent notification while
  counting brings the watch back to the counter, and counting works either way.
- "Allow" opens the system prompt; "Not now" skips it. Either answer is remembered and the
  explanation is not shown again.

Out of scope: styling beyond the existing theme (the restyle covers it).

## Capabilities

### New Capabilities
- None.

### Modified Capabilities
- `counting-input`: the permission request is preceded by an explanation.

## Impact

`core/presentation/CountingSession` now wraps the counting screens' content; new strings.
