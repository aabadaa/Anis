## ADDED Requirements

### Requirement: Prayer time calculation
Anis SHALL work out fajr, sunrise, dhuhr, asr, maghrib and isha on the watch, with no network, for
the chosen city's coordinates and in that city's time zone. The next prayer SHALL be the next of the
six, sunrise included, and after isha it SHALL be the next day's fajr.

#### Scenario: Damascus
- **GIVEN** the city is Damascus, the method Muslim World League and asr standard
- **WHEN** it is 24 December 2026
- **THEN** the times are 6:07, 7:36, 12:35, 3:14, 5:32 and 6:56, within a minute

#### Scenario: After isha
- **WHEN** isha has come in
- **THEN** the next prayer is tomorrow's fajr and the times shown are tomorrow's

#### Scenario: Far north
- **GIVEN** a city inside a polar circle on a day the sun does not rise or set
- **WHEN** the times are shown
- **THEN** they are those of latitude 65 on the same meridian

### Requirement: Calculation method
The method SHALL follow the city's country unless the person picks one, and asr SHALL be standard
(Shafi, Maliki, Hanbali) unless they pick Hanafi. With Umm al-Qura, isha SHALL be 90 minutes after
maghrib, and 120 in Ramadan.

#### Scenario: By country
- **GIVEN** no method was picked
- **WHEN** the city is in Egypt
- **THEN** the Egyptian method is used, and the setup says "Automatic · Egyptian Survey Authority"

#### Scenario: Hanafi asr
- **WHEN** the person switches asr to Hanafi
- **THEN** asr is later and the other times do not change

### Requirement: City
Anis SHALL NOT assume a city. The person SHALL set it from the watch's location or from a bundled
list of countries and cities, where countries in the watch's own time zone come first. The location SHALL be asked for only when they tap "Use the watch's
location", once, with approximate access; the nearest listed city SHALL give the name, country and
time zone, and the position itself SHALL be used for the calculation.

#### Scenario: No city yet
- **GIVEN** no city was chosen
- **WHEN** the complications, the tile or the prayer times screen show
- **THEN** they ask to set the city, and a tap leads to the setup

#### Scenario: No location
- **WHEN** the permission is refused, location is off, or no position comes within 45 seconds
- **THEN** a short message says so and points to the list

### Requirement: Prayer times screen
The prayer times screen SHALL show the weekday and city and the six times with their icons in
12-hour time, the past ones dimmed and the next one framed in gold, and SHALL move on by itself when
a prayer comes in.

#### Scenario: Mid-morning
- **WHEN** it opens at 9:07 in Damascus on 24 December 2026
- **THEN** fajr and sunrise are dimmed and dhuhr 12:35 is framed

### Requirement: Watch face complications
Anis SHALL offer complication data sources for every shape of slot: time left (short and long text),
time left with a gauge (ranged value, goal progress), prayer time (short and long text, small image,
icon), sunrise and sunset (long and short text), today's prayers (long text), and today's prayers,
drawn (small and photo image). A tap on any of them SHALL open the prayer times.

#### Scenario: Time left
- **WHEN** it is 9:07:31 and dhuhr is at 12:35
- **THEN** the complication shows "Dhuhr" and "3:28", and a minute later "3:27"

### Requirement: Complication content
The time left SHALL tick without Anis running, and pictures SHALL hold hours only. Long texts SHALL
make sense without their title. A form that leaves something out, such as a gauge without the name,
SHALL be a source of its own. One update SHALL be small enough for the system to deliver.

#### Scenario: Wide slot
- **GIVEN** Anis is in Arabic
- **WHEN** a wide slot shows today's prayers, drawn, between dhuhr and asr
- **THEN** fajr is at the right, fajr and dhuhr are dimmed and asr is gold

#### Scenario: Sunset has passed
- **WHEN** it is after maghrib
- **THEN** sunrise and sunset are tomorrow's

### Requirement: Tile
Anis SHALL offer a tile with the next prayer's name, the time left, a progress bar that fills from
the side the language starts at, the six times in two rows of three, and the city. A tap SHALL open
the prayer times.

#### Scenario: Arabic
- **GIVEN** Anis is in Arabic on a watch set to English
- **WHEN** the tile shows
- **THEN** fajr is at the top right and the bar fills from the right

### Requirement: Widgets stay right without the app
The complications and the tile SHALL stay right for as long as the watch is used, without Anis being
opened. Each request SHALL be worked out from the saved city and the clock, SHALL cover at least the
next 48 hours without a gap, and SHALL end in a notice to open Anis rather than an old time. Anis
SHALL ask for new content at every prayer, periodically, and after a restart, an app update, or a
change of clock, time zone, language, city, method or asr.

#### Scenario: Next prayer
- **WHEN** dhuhr comes in
- **THEN** the widgets show asr, with Anis closed

#### Scenario: Midnight
- **WHEN** the date changes
- **THEN** the widgets keep counting to fajr and show the new day's own times

#### Scenario: Restart
- **WHEN** the watch restarts
- **THEN** the widgets show the right prayer and the next refresh is set, without opening Anis

#### Scenario: Not opened for a week
- **GIVEN** Anis was last opened a week ago
- **WHEN** the person looks at the watch face
- **THEN** the times are today's, not those of the day it was opened
