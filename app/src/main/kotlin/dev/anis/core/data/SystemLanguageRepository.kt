package dev.anis.core.data

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.annotation.RequiresApi
import dev.anis.core.domain.AppLanguage
import dev.anis.core.domain.LanguageRepository
import java.util.Locale

/**
 * The per-app language. On Android 13+ the framework [LocaleManager] keeps it and applies it to the
 * whole app. Below that it is kept here and applied by [localized] when a context is created.
 */
class SystemLanguageRepository(private val context: Context) : LanguageRepository {

    override val language: AppLanguage
        get() = AppLanguage.fromTag(storedTag(context))

    override fun setLanguage(language: AppLanguage) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.localeManager().applicationLocales = LocaleList.forLanguageTags(language.tag)
        } else {
            prefs(context).edit().putString(KEY_TAG, language.tag).commit()
        }
    }

    /**
     * Arabic on first launch, whatever the watch's language. Also rewrites an older or foreign tag
     * for the same language (such as "ar-u-nu-arab" or "ar-SA") so the digits are always Western.
     */
    fun applyDefaultIfUnset() {
        val language = language
        if (storedTag(context) != language.tag) setLanguage(language)
    }

    companion object {
        private const val PREFS = "language"
        private const val KEY_TAG = "tag"

        /** Below Android 13: [base] with the chosen language. From 13 the system does this. */
        fun localized(base: Context): Context {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return base
            Locale.setDefault(locale(base))
            return inAppLanguage(base)
        }

        /**
         * [base] in the chosen language on every version, Arabic before the first launch too. For
         * the widgets, which the system can ask to draw before the app was ever opened.
         */
        fun inAppLanguage(base: Context): Context {
            val config = Configuration(base.resources.configuration).apply { setLocale(locale(base)) }
            return base.createConfigurationContext(config)
        }

        private fun locale(context: Context): Locale =
            Locale.forLanguageTag(AppLanguage.fromTag(storedTag(context)).tag)

        private fun storedTag(context: Context): String? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.localeManager().applicationLocales.toLanguageTags()
            } else {
                prefs(context).getString(KEY_TAG, null)
            }

        private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        @RequiresApi(Build.VERSION_CODES.TIRAMISU)
        private fun Context.localeManager(): LocaleManager = getSystemService(LocaleManager::class.java)
    }
}
