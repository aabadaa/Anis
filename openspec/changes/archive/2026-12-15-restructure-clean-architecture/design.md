# Design

## Context

See proposal.md for motivation. Today `AdhkarViewModel` owns all state and is passed
down to every composable; screens call it directly and also hold counter navigation
logic (current index, finished flag, advance delay). `ProgressStore` reads and writes
one DataStore file, `adhkar_progress`, whose keys must not change.

## Goals / Non-Goals

**Goals:**
- Feature-based packages with clean layer boundaries inside one Gradle module.
- Koin for every dependency; no `AndroidViewModel`, no manual construction in UI.
- One MVI ViewModel per screen; composables split into Root (ViewModel) and Screen (state only).
- Behaviour identical to 0.1 (see specs) and unit tests around the logic.

**Non-Goals:**
- Visual changes (a separate restyle builds on this structure).
- Splitting into Gradle modules, use-case classes, or a Result/error type (no failing I/O worth modelling yet).

## Decisions

**Package layout.**
```
dev.anis
  AnisApplication, MainActivity
  navigation/        AnisNavHost, Routes
  core/domain/       Settings, SettingsRepository, CountResult
  core/data/         DataStore provider, CountsCodec, DataStoreSettingsRepository
  core/presentation/ CounterSurface, RotaryStepper, Haptics, ConfirmButton,
                     KeepScreenOn, ObserveAsEvents, SessionTitle
  core/di/           coreDataModule
  feature/adhkar/    domain (Dhikr, Period, Session, SessionProgress,
                     AdhkarRepository, SessionProgressRepository),
                     data (DhikrDto, AssetAdhkarRepository, DataStoreSessionProgressRepository),
                     presentation/session, presentation/counter, di
  feature/tasbih/    domain (TasbihPhrase, TasbihPhrases, TasbihState, TasbihRepository),
                     data (DataStoreTasbihRepository), presentation/{counter,phrase,buzz}, di
  feature/home/      presentation, di
  feature/settings/  presentation, di
```
Settings and `CountResult` sit in core because both adhkar and tasbih read them.
Alternative considered: Gradle modules per feature/layer. Rejected for now (KISS): the
app is ~1,100 lines and one module builds faster; packages keep the same boundaries and
can be promoted to modules later.

**Domain stays plain Kotlin.** The JSON shape moves to `DhikrDto` (`@Serializable`) in
data with a `toDhikr()` mapper, so domain has no serialization or Android imports.

**One DataStore, three repositories.** `coreDataModule` provides the single
`DataStore<Preferences>` (`adhkar_progress`). Each repository uses only its own keys,
unchanged from 0.1, so saved data carries over. The `id:count,...` encoding moves into
`CountsCodec`, shared and unit tested.

**MVI per screen.** Each ViewModel exposes `state: StateFlow<XState>`, `onAction(XAction)`
and, where needed, `events: Flow<XEvent>` from a `Channel`. Navigation callbacks stay in
Root composables; ViewModels send events (`NavigateBack`, `Vibrate`, `Finished`) only for
outcomes the ViewModel decides.

**Counter logic moves into `DhikrCounterViewModel`.** Current index, finished flag and the
700 ms auto-advance window become ViewModel state; index and finished are kept in
`SavedStateHandle`, which also carries the nav arguments (`session`, `index`). The
"pending count" guard for counts faster than DataStore emits moves into the counter and
tasbih ViewModels unchanged.

**Haptics stay in presentation.** Vibration needs a `View`; ViewModels emit a
`Vibrate(CountResult)` event and the Root plays it if the setting is on. Alternative: an
injected vibrator service in the ViewModel. Rejected because `performHapticFeedback`
needs the view.

**Koin modules.** `coreDataModule`, `adhkarDataModule`, `adhkarPresentationModule`,
`tasbihDataModule`, `tasbihPresentationModule`, `homePresentationModule`,
`settingsPresentationModule`, using `singleOf(::Impl) { bind<Interface>() }` and
`viewModelOf(::X)`; assembled in `AnisApplication`. Dependency: Koin BOM 4.2.2
(`koin-androidx-compose`), the current stable line for Kotlin 2.

**Tests.** JVM unit tests with JUnit 5 (Jupiter, via `useJUnitPlatform()`), AssertK,
Turbine and kotlinx-coroutines-test with fake repositories, following the project's
testing conventions.

## Risks / Trade-offs

- [Saved data lost by a key typo] → keys are copied verbatim and the codec has tests;
  the emulator check reuses data from the 0.1 install.
- [Event latency for vibration] → events are collected on `Dispatchers.Main.immediate`,
  so the tick plays in the same frame as before.
- [Restyle thread edits the old `ui` files] → the restyle was paused; it rebases on this.
