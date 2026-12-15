# Tasks

## 1. Setup

- [x] 1.1 Add Koin BOM 4.2.2 + koin-androidx-compose and the test stack (JUnit 5, AssertK, Turbine, coroutines-test) to the version catalog and app; verify `./gradlew :app:dependencies` resolves
- [x] 1.2 Add `AnisApplication` with `startKoin` and register it in the manifest; verify the app builds

## 2. Core layer

- [x] 2.1 Move settings model and `CountResult` to `core/domain`, add `SettingsRepository`; verify compile
- [x] 2.2 Add DataStore provider, `CountsCodec` and `DataStoreSettingsRepository` in `core/data` with `coreDataModule`; verify `CountsCodecTest` passes
- [x] 2.3 Move CounterSurface, RotaryStepper, Haptics, ConfirmButton, KeepScreenOn to `core/presentation` and add `ObserveAsEvents`; verify `RotaryStepperTest` passes

## 3. Adhkar feature

- [x] 3.1 Domain models and repository interfaces in `feature/adhkar/domain`; verify `SessionProgressTest` passes
- [x] 3.2 `DhikrDto`, `AssetAdhkarRepository`, `DataStoreSessionProgressRepository` and `adhkarDataModule`; verify compile
- [x] 3.3 Session screen MVI (State/Action/ViewModel/Root/Screen); verify `SessionViewModelTest` passes
- [x] 3.4 Counter screen MVI with auto-advance and finish logic in the ViewModel; verify `DhikrCounterViewModelTest` passes

## 4. Tasbih feature

- [x] 4.1 Domain, `DataStoreTasbihRepository`, `tasbihDataModule`; verify compile
- [x] 4.2 Tasbih counter, phrase and buzz screens as MVI; verify `TasbihViewModelTest` passes

## 5. Home, settings and navigation

- [x] 5.1 Home and settings screens as MVI with their modules; verify `HomeViewModelTest` passes
- [x] 5.2 Nav host using Root composables, delete `AdhkarViewModel`, old `data`, `input` and `ui` packages; verify `./gradlew :app:assembleDebug :app:assembleRelease :app:testDebugUnitTest` succeeds

## 6. Integration

- [x] 6.1 Install over a 0.1 build on the Wear OS emulator and verify progress is kept and each spec scenario that can be tried by touch behaves as before

## Workflow follow-up

- Archive the change with `openspec archive restructure-clean-architecture` so the specs move to `openspec/specs/`.
