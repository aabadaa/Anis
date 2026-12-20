# Proposal

## Why

A counting screen keeps the screen on at full brightness for as long as it is open, so the pinch
keeps working. That is where Anis spends battery: a long session lights the whole OLED screen in
bright gold and white the entire time. The code holds no wake locks, no service and only three
alarms; the motion sensors stop as soon as the counter leaves the screen.

The person chose a dimmed outline look from the design canvas
(https://claude.ai/artifact/XNMYT2HYxbk8nqxNDteNEf).

## What Changes

- After 5 seconds without a touch or a bezel turn, a counting screen (adhkar counter, tasbih)
  dims: the window brightness drops to about 15%, filled shapes become outlines, gold turns to
  soft bronze, and the tasbih's phrase chip and round buttons are hidden.
- The screen stays on, and the pinch keeps counting while dimmed without brightening it.
- A tap or a bezel turn brightens it at once and also counts (buttons are hidden while dimmed,
  so a tap cannot reset by mistake).

## Out of scope

- The screen still never turns off by itself on a counting screen.
- The system's own ambient mode is not used: it would stop the one-handed gesture.
