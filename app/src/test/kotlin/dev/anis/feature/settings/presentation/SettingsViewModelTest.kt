package dev.anis.feature.settings.presentation

import assertk.assertThat
import assertk.assertions.isEqualTo
import dev.anis.core.domain.AppLanguage
import dev.anis.testing.FakeLanguageRepository
import dev.anis.testing.FakePrayerSettingsRepository
import dev.anis.testing.FakePrayerWidgets
import dev.anis.testing.FakeReminderRepository
import dev.anis.testing.FakeSettingsRepository
import dev.anis.testing.FakeUpdateRepository
import dev.anis.testing.MainDispatcherExtension
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class SettingsViewModelTest {

    @JvmField
    @RegisterExtension
    val main = MainDispatcherExtension()

    @Test
    fun `starts in Arabic and switches to English`() {
        val languages = FakeLanguageRepository()
        val widgets = FakePrayerWidgets()
        val vm = SettingsViewModel(
            FakeSettingsRepository(),
            languages,
            FakeReminderRepository(),
            FakePrayerSettingsRepository(),
            widgets,
            FakeUpdateRepository(),
        )
        assertThat(vm.language.value).isEqualTo(AppLanguage.ARABIC)

        vm.onAction(SettingsAction.OnLanguageChange(vm.language.value.other))

        assertThat(vm.language.value).isEqualTo(AppLanguage.ENGLISH)
        assertThat(languages.language).isEqualTo(AppLanguage.ENGLISH)
        assertThat(widgets.refreshes).isEqualTo(1)
    }
}
