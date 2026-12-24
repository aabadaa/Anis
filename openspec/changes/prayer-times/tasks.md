# Tasks

- [x] 1.1 Domain: `City`, `PrayerMethod`, `PrayerSettings`, `PrayerSchedule` (next and previous prayer, progress, widget slots). Verified: unit tests.
- [x] 1.2 Data: `AdhanPrayerCalculator`, `DataStorePrayerSettingsRepository`, `AssetCityRepository` with assets/cities.tsv from scripts/build_cities_asset.py. Verified: unit tests, with Damascus on 2026-12-24 as the reference.
- [x] 1.3 `WatchLocationSource`: one coarse position, with location off and no fix handled. Verified: unit test of the ViewModel.
- [ ] 1.4 Location on the watch: allowed, denied, turned off. Verified: on the Galaxy Watch.
- [x] 2.1 Prayer times, setup, method, country and city screens, Settings rows, `AppLink`, strings (English, Arabic). Verified: unit tests of the ViewModels, ./gradlew build.
- [ ] 2.2 Look of the screens in Arabic and English. Verified: on the Galaxy Watch.
- [x] 3.1 Complications with a timeline and a ticking countdown. Verified: ./gradlew build.
- [ ] 3.2 Complications on a watch face. Verified: on the Galaxy Watch.
- [x] 4.1 Tile with a timeline, a ticking countdown and progress. Verified: ./gradlew build.
- [ ] 4.2 The tile in Arabic and English. Verified: on the Galaxy Watch 7 (Wear OS 6) and Watch 8 (Wear OS 7).
- [x] 5.1 Refresh by alarm at each prayer, periodic update, and the restart, update, clock, time zone and language receiver. Verified: unit tests of the slots.
- [ ] 5.2 The next alarm is set with Anis closed. Verified: dumpsys alarm on the Galaxy Watch.
- [ ] 6.1 The Wear OS 7 widget beside the tile, once androidx.glance.wear is stable. Verified: on the Galaxy Watch 8.
- [x] 7.1 On a Wear OS 7 emulator, release build: the three complications live on watch faces, the tile and the screens in Arabic and English, no city, location allowed, dhuhr, asr and midnight crossed with Anis closed, nine days ahead, a restart. Verified: screenshots in docs/mockups/prayer-times, dumpsys alarm.
- [x] 8.1 Complications for every slot shape: gauge, sunrise and sunset, today's prayers in words and drawn, pictures and icons. Verified: unit tests, and on the emulator with test faces laid out like the owner's, in Arabic and English, over asr and midnight.
- [ ] 8.2 Which of them the slots of Samsung's own watch faces accept. Verified: on the Galaxy Watch.
