# Proposal

## Why

The Updates screen names a new version without saying what is in it, and shows the download as a
straight bar, unlike the misbaha ring of the counting screens.

## What Changes

- The download fills the screen: a ring of 33 amber beads round the edge, with the exact percent
  and the version in the middle.
- Under Update now, a What's new list has a few short lines for every version after the installed
  one, newest first, in the app's language.
- The lines live in `whats-new.json` in the repository, keyed by version, in Arabic and English.
  Anis reads the file at the tag of the new release. The update works without it.
- The release workflow fails when the tagged version has no lines in both languages.
- English and Arabic strings.

Out of scope: the full release notes on the watch, and what is new in the installed version.

## Capabilities

- updates: the bead ring and the What's new list.
