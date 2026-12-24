# Proposal

## Why

Anis is installed from GitHub with adb, so nobody hears about a new version, and updating needs
a computer.

## What Changes

- A daily WorkManager check asks GitHub for the latest release, only while the watch is connected
  and its battery is not low.
- Each new version is announced once, by a notification that opens the Updates screen.
- New Updates row in Settings with the installed version, or the newer one when it is known.
- New Updates screen: it checks on opening, says whether Anis is up to date, and has Update now.
- The APK is checked against the size and SHA-256 that GitHub gives for it, then installed with
  Android's PackageInstaller, which only accepts an APK signed with the key Anis is signed with.
- Permissions `INTERNET`, `REQUEST_INSTALL_PACKAGES` and `UPDATE_PACKAGES_WITHOUT_USER_ACTION`.
  The person allows Anis to install apps in the watch's settings, the first time.
- DataStore keys `update_latest` and `update_announced`. Existing keys are untouched.
- English and Arabic strings.

Out of scope: downloading or installing without a tap, release notes on the watch, pre-releases,
and versions before 0.4.0, which have no updater.

## Capabilities

- updates (new): checking, announcing and installing new versions.
- app-settings: the Updates row.
