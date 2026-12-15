# Design

## Context

The look was settled in a prototype (Design canvas, 20 artboards, Arabic and English) that the
person agreed to, with two changes from their comments: icon option C, and a smaller Kufi than
Reem Kufi for the interface. This change carries that design into the MVI screens from the
clean-architecture restructure, without touching ViewModels or data.

## Goals / Non-Goals

**Goals:**
- Match the agreed prototype on a 192 dp round screen, in both languages.
- Keep text legible: at least 10:1 contrast for every text colour on black, adhkar at 18 sp with
  1.7× line height for tashkeel, no letter spacing on Arabic.
- Keep the screen mostly black (counting screens stay on), and animations short.

**Non-Goals:**
- Dynamic colour, light themes, a theme picker (the emerald and lapis grounds in the prototype
  were shown for comparison only).

## Decisions

**Theme.** `AnisTheme` wraps Wear Material 3 with `AnisColorScheme` and a type scale built from
Wear's own: titles, display and numerals in Noto Kufi Arabic; labels in Noto Kufi in Arabic and
the system font in English; body text in the system font. Sizes sit a step under Wear's defaults
(title 14 sp, label 14 sp) because the person found the first Kufi too big.

**Fonts.** Amiri (regular, bold) and Noto Kufi Arabic (one variable file, weights 400 to 700
through `FontVariation`) are bundled in `res/font`; their OFL texts sit in `assets/`.
Arabic religious text always uses `AnisType` styles with right-to-left direction and the Arabic
locale, whatever the interface language.

**Ornaments.** Drawn with Compose `Canvas` from `Geometry.kt` (`starPath`, `khatamPath`,
`crescentPath`), so they are sharp at every density and need no image assets. The khatam's inner
radius is cos 45° / cos 22.5° of its outer radius, so its sixteen sides are equal.

**Misbaha ring.** `RingFill.of(count, target)` decides what a ring shows: full and complete at the
end of each round, empty again on the next count. Beads are drawn up to 40 counts; above that a
thread with one moving bead and a mark every tenth, so 100 or 1000 stay readable. The ring leaves
56° open at the top for the clock (84° on the tasbih, where the phrase chip sits in the opening).
Counts animate one bead; jumps (reset, new round, next dhikr) snap. A glow runs round the ring
once when it completes. It reports progress to accessibility services.

**Tasbih layout.** Places are given for the 192 dp screen and scaled by the screen's height, so
the chip, count, rounds line and round buttons stay inside the beads on every size.

**Icon.** The launcher icon is a vector drawable: the name is shaped with HarfBuzz in Reem Kufi
(weight 600) and outlined with fontTools by `scripts/draw_icons.py`, so no font ships for it.

## Risks / Trade-offs

- Font size: about 1.3 MB more in the APK. Accepted for legible Arabic with tashkeel.
- Digits follow the locale: Arabic (Saudi Arabia) shows ١٢٣, plain Arabic on recent Android shows 123.
