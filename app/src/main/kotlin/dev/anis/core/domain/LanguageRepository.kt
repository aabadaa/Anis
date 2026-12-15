package dev.anis.core.domain

/** The interface language. Synchronous: it is needed before the first frame. */
interface LanguageRepository {
    val language: AppLanguage

    fun setLanguage(language: AppLanguage)
}
