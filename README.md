# Anis · أنيس

**Anis** (أنيس) means a companion who brings comfort: a dhikr companion that stays on your wrist.
It is an open-source tasbih and adhkar counter for **Wear OS**, built first for **Galaxy Watch**.
Count with a tap, a click of the bezel or crown, or a **double pinch** of your fingers,
and let it remind you of the morning and evening adhkar.

<p align="center">
  <img src="docs/mockups/ar-home.png" width="190" alt="الشاشة الرئيسية: مسبحة التسبيح وأذكار الصباح والمساء">
  <img src="docs/mockups/ar-counter.png" width="190" alt="عدّاد الأذكار">
  <img src="docs/mockups/ar-tasbih.png" width="190" alt="التسبيح">
  <img src="docs/mockups/ar-reminder-count.png" width="190" alt="عدد التذكيرات في اليوم">
</p>
<p align="center">
  <img src="docs/mockups/home.png" width="190" alt="Home screen: the tasbih, morning and evening circles">
  <img src="docs/mockups/session.png" width="190" alt="Morning adhkar list">
  <img src="docs/mockups/counter.png" width="190" alt="Counter screen">
  <img src="docs/mockups/reminders.png" width="190" alt="Reminders settings">
</p>

> Screenshots from a Galaxy Watch 7, in Arabic (the default) and English.

## Features

- **A misbaha hub for a home screen:** the tasbih, morning and evening adhkar sit in three circles, with today's
  progress in a ring of beads round the edge and the weekday and Hijri date under the clock. Turn the bezel to
  bring the next circle to the middle, and tap the middle one to open it.
- **Morning and evening adhkar** (أذكار الصباح والمساء) each with its repeat count: 43 for the morning, and the same list in its evening wording.
  Today's progress is saved and starts again on a new day.
- **Reminders** (Settings → Reminders): a notification at a time you set for the morning and the evening adhkar
  (skipped when they're already done), and a dhikr at random times, 1 to 10 a day within the hours you choose.
  Tap the notification to start the adhkar or count that dhikr. They're all off until you turn them on, use exact
  alarms, and come back after the watch restarts.
- **Prayer times** (مواقيت الصلاة) on the watch face, in a tile and in the app: the next prayer with the time left,
  and all six times of the day. They're worked out on the watch with no internet, and stay right by themselves for as
  long as you like without opening Anis. Set your city under Settings → Prayer times setup, from the watch's location
  or from a list; the calculation method follows the country and can be changed ([more](#prayer-times)).
- **Updates from the watch** (Settings → Updates): Anis looks for a new release on GitHub once a day, tells you, and
  installs it when you tap.
- **One dhikr at a time:** a misbaha of beads fills up to the target and the watch vibrates when it's reached,
  then moves on to the next unfinished dhikr. The session ends with *تقبّل الله*.
- **An Islamic look made for a small round screen:** an illuminated design at night, with a black screen,
  gold, and a misbaha in amber for the morning, lapis for the evening and emerald for the tasbih.
  The adhkar are set in Amiri and titles in Noto Kufi Arabic, and the stars, medallions and beads are drawn in code.
- **Free tasbih:** pick the dhikr (سبحان الله، الحمد لله، الله أكبر، لا إله إلا الله، اللهم صلِّ على محمد and more), and choose how often it buzzes: every 7, 10, 33, 99, 100 or 1000 counts, or never. Each dhikr keeps its own count and its own choice, and a reset needs two taps.
- **Hands-free counting:** tap, bezel, crown or double pinch (see below).
- **Stays with you while counting:** the screen stays on, and if it turns off when you lower your wrist,
  the watch comes back to the counter, not the watch face (an Ongoing Activity; needs the notification permission).
- **Dims while you count:** after 5 seconds without a touch, a counting screen drops to low brightness and an
  outline look to save battery, and the pinch still counts. A tap or a bezel click brightens it again (and counts).
  With the watch's Always On Display on, covering the screen with your palm shows the dimmed counter instead of
  turning the screen off ([see below](#dimmed-while-counting)).
- **Arabic and English** interface. Anis opens in Arabic, with Western digits (12), whatever the watch's language; switch under Settings → Language. The adhkar are always shown in Arabic.
- **Settings:** language, reminders, prayer times, vibration on or off, moving on automatically when a dhikr is done, and the pinch.
- Works on its own, with no phone app needed.

## How counting works

| Input | What it does |
| --- | --- |
| Tap anywhere on the counter | Counts one |
| Bezel or crown, one click clockwise | Counts one |
| Bezel or crown, one click anticlockwise | Takes one back |
| Double pinch (thumb and index finger, twice) | Counts one |
| Bezel or crown on the home screen | Brings the next circle to the middle |

All inputs go through one composable, [`CounterSurface`](app/src/main/kotlin/dev/anis/core/presentation/CounterSurface.kt),
so new input methods plug in at one place.

### Dimmed while counting

<p align="center">
  <img src="docs/mockups/ar-tasbih-bright.png" width="190" alt="التسبيح بإضاءة كاملة">
  <img src="docs/mockups/ar-tasbih-dim.png" width="190" alt="التسبيح خافتًا بعد ٥ ثوانٍ دون لمس">
  <img src="docs/mockups/ar-counter-dim.png" width="190" alt="عدّاد الأذكار خافتًا">
</p>

A counting screen keeps the screen on so the pinch keeps working, which is where the battery goes. So after
**5 seconds without a touch** or a bezel turn it dims: the brightness drops to about 15% (never above your own),
the beads, the count and the words turn into thin outlines in soft colours, and the tasbih hides its buttons so a
tap in the dark only counts. A pinch counts without waking it; a tap or a bezel click brightens it and counts.

With **Always On Display** turned on in the watch's settings, covering the screen with your palm puts Anis in the
watch's ambient mode, and the counting screen stays visible in this dimmed look instead of going black.

### About the pinch

The double pinch uses the one-handed gesture API from **Compose for Wear OS 1.7** (`Modifier.oneHandedGesture`).
The system sends the watch's *primary action* gesture to the app, and on Pixel Watch that gesture is a double pinch.

- It needs **Wear OS 7** (API 37) and a watch whose maker has turned on the Wear OS gesture framework.
  Today that's **Pixel Watch 3 and newer**.
- **Galaxy Watch and other watches without it:** Anis detects the double pinch itself from the motion sensors
  (`PinchDetector`). Each pinch sends a short jolt through the wrist; two jolts 100 to 500 ms apart, while the
  wrist isn't turning, count one. The accelerometer and gyroscope run only while a counting screen is open, and stop
  as soon as the system reports its own gesture, so a pinch never counts twice. Nothing to turn on.
  Settings can switch to **single pinch** (one firm pinch counts) and set **pinch sensitivity** from 1 to 9 with the
  bezel; that screen lights a star for each pinch it feels, so you can test while you tune.
  Samsung's own pinch service is closed to other apps, which is why Anis doesn't use it.
- The counting screens keep the screen on, because the system doesn't send the gesture while the screen is off or dimmed.

## Prayer times

Set your city first: *Settings → Prayer times setup*. Anis asks for the location only if you tap
*Use the watch's location*, once and approximately. The times are worked out on the watch, and your city stays there.

- **On the watch face:** touch and hold the watch face, tap *Customize* and then a slot, and pick Anis. Which of
  these a slot offers depends on the watch face:

  | Widget | Shows | Slots |
  |---|---|---|
  | Time left to prayer | Dhuhr 3:28 | circles, lines, wide |
  | Time left, with a gauge | a ring or bar that fills up to the prayer, its icon, 3:28 | circles and edges with a gauge |
  | Prayer time | Dhuhr 12:35 | circles, lines, wide, and slots for a picture or an icon |
  | Sunrise and sunset | Sunrise 7:36 · Maghrib 5:32 | lines, edges, wide; in a circle the next of the two |
  | Today's prayers | Dhuhr 12:35 · Asr 3:14 | lines, edges, wide |
  | Today's prayers, drawn | the five prayers side by side, the next in gold | wide slots for a picture |

- **In a tile:** swipe left from the watch face to the end, tap *Add tiles*, and pick Prayer times.

Every time the watch asks, the times are worked out from your saved city for the next two days. The watch asks every
few hours, at each prayer, and after a restart, an update, or a change of clock or time zone.

Methods: Muslim World League, Umm al-Qura, Egyptian, Karachi, Dubai, Qatar, Kuwait, Singapore, Turkey, North America
and Moonsighting Committee. The Tehran method isn't in the library, so Iran gets the Muslim World League. Compare with
your local mosque, which may add a few minutes of its own.

## Install it on your watch

You don't need Android Studio for this, only the APK and `adb`.

1. Download `anis-<version>.apk` from the latest [release](https://github.com/aabadaa/anis/releases/latest).
2. Install **adb**: the [Android SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools)
   on a computer (or `brew install android-platform-tools` on a Mac).
3. On the watch, turn on developer options: *Settings → About watch → Software information*, then tap
   **Software version** five times.
4. In *Settings → Developer options*, turn on **ADB debugging** and **Wireless debugging**. Keep the watch and the
   computer on the same Wi-Fi.
5. Under *Wireless debugging*, tap **Pair new device** and pair, then connect and install:

```sh
adb pair <watch-ip>:<pairing-port>     # enter the pairing code shown on the watch
adb connect <watch-ip>:<debug-port>    # the port shown on the Wireless debugging screen
adb install anis-<version>.apk
```

Anis then shows up in the watch's app list. From 0.4.0 on, Anis updates itself: it looks for a new release once a day
and tells you, or open *Settings → Updates* on the watch. The first time, allow Anis to install apps when it asks.
Installing a newer APK with `adb` works too. Your progress stays either way.
If you once installed Anis from Android Studio, uninstall it first (`adb uninstall dev.anis`), because a debug build
is signed with a different key. You can turn ADB and Wireless debugging off again when you're done.

## Build it yourself

### What you need

- **Android Studio** (a recent version that supports Android Gradle plugin 9.5)
- **Android SDK Platform 37** (Wear OS 7). Install it in Android Studio under *Settings → Languages & Frameworks → Android SDK*.
- **JDK 17** or newer (Android Studio's bundled JDK is fine)
- A **Wear OS watch** (Wear OS 3 or newer, so Galaxy Watch 4 and newer) or the **Wear OS emulator**

### 1. Get the code

```sh
git clone https://github.com/aabadaa/anis.git
cd anis
```

Open the folder in Android Studio and let Gradle sync.

### 2a. Run it on the emulator

1. In *Device Manager*, create a **Wear OS Large Round** device with an **API 37** (Wear OS 7) system image.
2. Pick it and press **Run**, or:

```sh
./gradlew :app:installDebug
```

### 2b. Run it on a Galaxy Watch

1. On the watch: *Settings → About watch → Software information*, then tap **Software version** five times to turn on developer options.
2. In *Settings → Developer options*, turn on **ADB debugging** and **Wireless debugging**.
3. Under *Wireless debugging*, tap **Pair new device** and note the IP address, port and pairing code. Then on your computer:

```sh
adb pair <watch-ip>:<pairing-port>     # enter the pairing code
adb connect <watch-ip>:<debug-port>    # the port shown on the Wireless debugging screen
./gradlew :app:installDebug
```

The watch and the computer need to be on the same Wi-Fi network.

### 3. Check the pinch on Pixel Watch

With the app open on a counter screen:

```sh
# What does this watch map the primary action to? "PrimaryAction": "DoublePinch" means the pinch will reach the app.
adb shell cmd IWearGestureService get-supported-actions -readable

# Is the app subscribed right now? An empty list means it isn't focused, or the watch thinks it's off your wrist.
adb shell cmd IWearGestureService get-active-gestures -readable

# Testing with the watch off your wrist or on the charger:
adb shell cmd IWearGestureService override-constraints offbody-state

# Simulate a double pinch (works on the emulator too):
adb shell cmd IWearGestureService gesture DoublePinch

# Put things back when you're done:
adb shell cmd IWearGestureService override-constraints reset
```

If `get-supported-actions` returns nothing on a Galaxy Watch, that watch doesn't send the gesture to apps yet.

## Project layout

```
app/src/main/
├── assets/adhkar.json               adhkar text and counts, in the order they are shown
├── assets/cities.tsv                cities for the prayer times (built by scripts/build_cities_asset.py)
└── kotlin/dev/anis/
    ├── AnisApplication.kt           starts Koin with every module
    ├── navigation/                  the Wear nav host and routes
    ├── core/
    │   ├── domain/                  settings, count results
    │   ├── data/                    the DataStore file, count encoding, settings repository, motion pinch detector
    │   ├── presentation/            CounterSurface (tap, bezel/crown, pinch), haptics, shared composables
    │   │   ├── theme/               colours, fonts and type scale (AnisTheme)
    │   │   └── ornament/            drawn stars, medallions, emblems and the misbaha ring
    │   └── di/
    └── feature/
        ├── adhkar/                  morning and evening sessions and the dhikr counter
        ├── tasbih/                  free tasbih counter and its pickers
        ├── home/                    the misbaha hub
        ├── reminders/               morning, evening and random dhikr notifications (exact alarms)
        ├── prayertimes/             prayer times, and widget/: the watch face complications and the tile
        └── settings/
            (each feature: domain/ → data/ → presentation/, plus di/)
app/src/test/                        unit tests (JUnit 5, AssertK, Turbine, fakes)
openspec/                            behaviour specs and change proposals (OpenSpec)
scripts/
├── build_cities_asset.py            rebuilds cities.tsv from Miqat's GeoNames cities
└── draw_icons.py                    redraws the launcher and notification icons
```

### Architecture

Clean architecture in feature packages inside one `:app` module. `domain` is plain Kotlin (models and
repository interfaces), `data` implements it, and `presentation` is MVI: each screen has a `State`,
`Action`, optional `Event`, a ViewModel, a `Root` composable that gets the ViewModel from Koin
(`koinViewModel()`), and a stateless `Screen`. Koin modules are named `<feature><Layer>Module` and
assembled in `AnisApplication`.

### Specs

Behaviour is written down with [OpenSpec](https://github.com/Fission-AI/OpenSpec) in `openspec/specs/`.
Propose a change before coding it:

```sh
npm install -g @fission-ai/openspec@latest
openspec new change <name>        # write proposal, specs, design, tasks
openspec validate <name> --strict
openspec archive <name>           # after it ships, merges its specs into openspec/specs/
```

### Releases

[`.github/workflows/release.yml`](.github/workflows/release.yml) builds a signed APK and AAB on GitHub. Pushing a tag
such as `v0.1.0` publishes them as a GitHub Release; running the workflow by hand from the *Actions* tab gives the
files as a workflow artifact without a release. The version name comes from the tag and the version code from the
run number, so each release installs as an update.

The signing key never goes in the repo. The workflow reads it from these repository secrets
(*Settings → Secrets and variables → Actions*):

| Secret | Value |
| --- | --- |
| `ANIS_KEYSTORE_BASE64` | The release keystore, base64-encoded (`base64 -i anis-release.jks \| pbcopy` on a Mac) |
| `ANIS_KEYSTORE_PASSWORD` | The keystore password |
| `ANIS_KEY_ALIAS` | The key alias |
| `ANIS_KEY_PASSWORD` | The key password |

To sign release builds locally, point Gradle at the keystore in `~/.gradle/gradle.properties` (outside the repo):

```properties
anis.keystorePath=/path/to/anis-release.jks
```

On a Mac, Gradle then reads the password from the Keychain item *Anis release keystore*
(`security add-generic-password -a anis -s "Anis release keystore" -w`). Elsewhere, add `anis.keystorePassword` to
the same file. The alias defaults to `anis`, and the key password to the keystore password. The `ANIS_*` environment
variables above override these. Without a keystore, the release build comes out unsigned.

### Tech

| | |
| --- | --- |
| Language | Kotlin 2.5 |
| UI | Compose for Wear OS 1.7 (Material 3), Wear Compose Navigation |
| Widgets | Wear complications 1.3, Tiles 1.6 with ProtoLayout 1.4 |
| Prayer times | adhan-kotlin 0.0.7 |
| Storage | Jetpack DataStore (Preferences) |
| DI | Koin 4.2 |
| Tests | JUnit 5, AssertK, Turbine, kotlinx-coroutines-test |
| Build | Gradle 9.6, Android Gradle plugin 9.5 |
| SDK | `compileSdk` 37, `minSdk` 30, `targetSdk` 36 |

## Roadmap

- [x] Run on Galaxy Watch
- [ ] Run on Pixel Watch
- [x] Our own sensor-based pinch detector for watches without the Wear OS 7 gesture framework
- [x] Reminders for the morning and evening adhkar, and dhikr at random times
- [x] Prayer times (مواقيت الصلاة) with a tile and watch face complications
- [ ] The prayer tile as a Wear OS 7 widget, once its library is stable
- [ ] Phone companion app through the Wearable Data Layer

## Contributing

Issues and pull requests are welcome. To fix the text of a dhikr, edit
[`app/src/main/assets/adhkar.json`](app/src/main/assets/adhkar.json). A dhikr whose wording changes in the evening has a
`MORNING` and an `EVENING` entry; the rest are `BOTH`. Counts are saved by `id`, so give a new dhikr an unused one.

## Credits

- Adhkar: a personal list of morning adhkar and its evening form. The vowelled text of some of them follows the
  [Morning and Evening Adhkar DB](https://github.com/Seen-Arabic/Morning-And-Evening-Adhkar-DB) by Seen Arabic, MIT license
  (copy in [`app/src/main/assets/adhkar-LICENSE.txt`](app/src/main/assets/adhkar-LICENSE.txt)).
- Quran text: [Tanzil Project](https://tanzil.net) (simple text), [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/).
- Prayer times: [adhan-kotlin](https://github.com/batoulapps/adhan-kotlin) by Batoul Apps, MIT license.
- Cities: [GeoNames](https://www.geonames.org), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), taken from
  [Miqat](https://github.com/HamzaSamirAmmar/miqat) by Hamza Ammar (MIT) and trimmed for the watch
  (details in [`app/src/main/assets/cities-LICENSE.txt`](app/src/main/assets/cities-LICENSE.txt)).
- Fonts, all under the [SIL Open Font License 1.1](https://openfontlicense.org):
  [Amiri](https://github.com/aliftype/amiri) and [Noto Kufi Arabic](https://github.com/notofonts/arabic)
  in the app (licences in [`app/src/main/assets`](app/src/main/assets)), and
  [Reem Kufi](https://github.com/aliftype/reem-kufi) for the name in the app icon, drawn as outlines.

## License

Anis is released under the [MIT License](LICENSE). The adhkar data, the cities and the fonts keep their own
licences, listed under Credits.
