package dev.anis.testing

import dev.anis.core.domain.AppLanguage
import dev.anis.core.domain.LanguageRepository
import dev.anis.core.domain.Settings
import dev.anis.core.domain.SettingsRepository
import dev.anis.feature.adhkar.domain.AdhkarRepository
import dev.anis.feature.adhkar.domain.Dhikr
import dev.anis.feature.adhkar.domain.Period
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.adhkar.domain.SessionProgressRepository
import dev.anis.feature.prayertimes.domain.City
import dev.anis.feature.prayertimes.domain.CityRepository
import dev.anis.feature.prayertimes.domain.PrayerMethod
import dev.anis.feature.prayertimes.domain.PrayerSettings
import dev.anis.feature.prayertimes.domain.PrayerSettingsRepository
import dev.anis.feature.prayertimes.domain.PrayerWidgets
import dev.anis.feature.reminders.domain.ReminderRepository
import dev.anis.feature.reminders.domain.ReminderScheduler
import dev.anis.feature.reminders.domain.ReminderSettings
import dev.anis.feature.tasbih.domain.TasbihRepository
import dev.anis.feature.tasbih.domain.TasbihState
import dev.anis.feature.updates.domain.AppRelease
import dev.anis.feature.updates.domain.AppVersion
import dev.anis.feature.updates.domain.UpdateRepository
import dev.anis.feature.updates.domain.VersionNotes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.io.IOException

fun dhikr(id: Int, count: Int, period: Period = Period.BOTH) = Dhikr(id, "dhikr $id", count, period)

class FakeAdhkarRepository(private val adhkar: List<Dhikr>) : AdhkarRepository {
    override suspend fun forSession(session: Session): List<Dhikr> = adhkar.filter(session::includes)
}

/**
 * Stores counts in memory. With [holdEmissions] on, writes are kept but not emitted until
 * [publish], like a store that is slower than the person counting.
 */
class FakeSessionProgressRepository : SessionProgressRepository {
    private val stored = mutableMapOf<Session, Map<Int, Int>>()
    private val emitted = MutableStateFlow<Map<Session, Map<Int, Int>>>(emptyMap())
    var holdEmissions = false

    override fun counts(session: Session): Flow<Map<Int, Int>> = emitted.map { it[session].orEmpty() }

    override suspend fun updateCount(session: Session, id: Int, target: Int, change: Int): Int {
        val counts = stored[session].orEmpty()
        val result = ((counts[id] ?: 0) + change).coerceIn(0, target)
        stored[session] = counts + (id to result)
        if (!holdEmissions) publish()
        return result
    }

    override suspend fun reset(session: Session) {
        stored.remove(session)
        publish()
    }

    fun publish() {
        emitted.value = stored.toMap()
    }

    fun stored(session: Session): Map<Int, Int> = stored[session].orEmpty()

    fun set(session: Session, counts: Map<Int, Int>) {
        stored[session] = counts
        publish()
    }
}

class FakeSettingsRepository(initial: Settings = Settings()) : SettingsRepository {
    private val flow = MutableStateFlow(initial)
    override val settings: Flow<Settings> = flow
    override suspend fun setHaptics(enabled: Boolean) = flow.update { it.copy(haptics = enabled) }
    override suspend fun setAutoAdvance(enabled: Boolean) = flow.update { it.copy(autoAdvance = enabled) }
    override suspend fun setSinglePinch(enabled: Boolean) = flow.update { it.copy(singlePinch = enabled) }
    override suspend fun setPinchSensitivity(level: Int) = flow.update { it.copy(pinchSensitivity = level) }
}

class FakeTasbihRepository(initial: TasbihState = TasbihState()) : TasbihRepository {
    val flow = MutableStateFlow(initial)
    override val state: Flow<TasbihState> = flow

    override suspend fun change(change: Int) = flow.update { current ->
        if (change < 0 && current.count == 0) return@update current
        current.copy(
            counts = current.counts + (current.phraseId to (current.count + change).coerceAtLeast(0)),
            total = (current.total + change).coerceAtLeast(0),
        )
    }

    override suspend fun reset() = flow.update { it.copy(counts = it.counts - it.phraseId) }
    override suspend fun selectPhrase(id: Int) = flow.update { it.copy(phraseId = id) }
    override suspend fun setTarget(target: Int) = flow.update { it.copy(targets = it.targets + (it.phraseId to target)) }
}

class FakeLanguageRepository(private var chosen: AppLanguage = AppLanguage.DEFAULT) : LanguageRepository {
    override val language: AppLanguage get() = chosen
    override fun setLanguage(language: AppLanguage) {
        chosen = language
    }
}

class FakeReminderRepository(initial: ReminderSettings = ReminderSettings()) : ReminderRepository {
    val flow = MutableStateFlow(initial)
    override val settings: Flow<ReminderSettings> = flow
    override suspend fun update(change: (ReminderSettings) -> ReminderSettings): ReminderSettings {
        flow.update(change)
        return flow.value
    }
}

/** Remembers each schedule call instead of setting alarms. */
class FakeReminderScheduler : ReminderScheduler {
    val scheduled = mutableListOf<ReminderSettings>()
    override fun schedule(settings: ReminderSettings) {
        scheduled += settings
    }
}

class FakePrayerSettingsRepository(initial: PrayerSettings = PrayerSettings()) : PrayerSettingsRepository {
    val flow = MutableStateFlow(initial)
    override val settings: Flow<PrayerSettings> = flow
    override suspend fun setCity(city: City) = flow.update { it.copy(city = city) }
    override suspend fun setMethod(method: PrayerMethod?) = flow.update { it.copy(chosenMethod = method) }
    override suspend fun setHanafiAsr(hanafi: Boolean) = flow.update { it.copy(hanafiAsr = hanafi) }
}

class FakeCityRepository(private val cities: List<City>) : CityRepository {
    override suspend fun all(): List<City> = cities
}

/** Counts the refreshes instead of reaching the watch face and the tile. */
class FakePrayerWidgets : PrayerWidgets {
    var refreshes = 0
        private set

    override suspend fun refresh() {
        refreshes++
    }
}

class FakeUpdateRepository(var release: AppRelease? = null) : UpdateRepository {
    var offline = false
    var notes = emptyList<VersionNotes>()
    private var announced: AppVersion? = null
    override val installed = AppVersion("0.3.0")
    override val newer = MutableStateFlow<AppVersion?>(null)
    override suspend fun check(): AppRelease? {
        if (offline) throw IOException()
        newer.value = release?.version
        return release
    }
    override suspend fun whatsNew(release: AppRelease): List<VersionNotes> = notes
    override suspend fun markAnnounced(version: AppVersion): Boolean =
        (announced != version).also { announced = version }
}
