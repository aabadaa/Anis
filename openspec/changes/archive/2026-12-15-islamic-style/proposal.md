# Proposal

## Why

Anis looked like any default Wear OS app: lavender Material buttons, a plain progress ring and the
system font for the adhkar. The person asked for a premium Islamic style, learnt from well-regarded
Islamic apps, and agreed on a clickable prototype of every screen before it was built
(https://claude.ai/artifact/66ZAJ78Qv66SmQPbyf6QRp). The design plan is at
https://claude.ai/artifact/CtCBfRoQwxfLPVKrxBU3oL.

## What Changes

- A night-illumination theme: black background, ivory text, illumination gold for titles, counts
  and main buttons, ink-emerald cards with a gold hairline, coral for resets.
- Fonts under the SIL Open Font License: Amiri for the adhkar and tasbih phrases, Noto Kufi Arabic
  for titles, labels and numbers (a compact Kufi; Reem Kufi was tried and found too big on a watch).
- Ornaments drawn from geometry: the 8-point star (khatam), a shamsa medallion for the morning, a
  crescent for the evening, a misbaha emblem for the tasbih, star number badges and a star divider.
- The counters' progress ring becomes a misbaha: one bead per count up to 40, a thread with a
  moving bead above that, in amber (morning), lapis (evening) or emerald (tasbih), with a glow
  when the target is reached. The dhikr text fades at an edge that has more to scroll.
- The session's end shows its medallion over تقبّل الله.
- The free tasbih's buzz and reset become small round buttons inside the beads, fixing the buttons
  that were cut off by the round edge on small watches; the reset's second-tap hint shows in the
  rounds line.
- A new launcher icon (أنيس in Kufic inside an 8-point star, chosen by the person) and notification
  icon; the notification explanation screen gets the same style.
- Numbers follow the interface locale, the same on every screen.

Out of scope: new features, prayer times, tiles and complications, changes to counting, storage,
navigation or the ongoing notification's behaviour.

## Capabilities

### New Capabilities
- `visual-style`: the theme, fonts, ornaments, emblems, number formatting and app icon.

### Modified Capabilities
- `dhikr-counter`: the ring becomes a misbaha; the end of a session shows its medallion.
- `tasbih`: the ring becomes an emerald misbaha; buzz and reset become round buttons that fit.

## Impact

- New resources: `res/font` (Amiri regular and bold, Noto Kufi Arabic variable, about 1.3 MB),
  their licences in `assets/`, new launcher and notification icons, strings (en, ar).
- New `core/presentation/theme` and `core/presentation/ornament` packages, `AnisCard`,
  `FadingEdges`; every screen's composable restyled. ViewModels, data and specs of behaviour are unchanged.
- `scripts/draw_icons.py` redraws the icons (needs fontTools and HarfBuzz's hb-shape).
