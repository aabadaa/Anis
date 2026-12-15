package dev.anis.core.domain

/** The interface languages of Anis. Arabic is the default, whatever the watch's language. */
enum class AppLanguage(val tag: String) {
    /** Arabic with Arabic-Indic digits (٣٣) whatever the region. */
    ARABIC("ar-u-nu-arab"),
    ENGLISH("en"),
    ;

    val other: AppLanguage get() = if (this == ARABIC) ENGLISH else ARABIC

    companion object {
        val DEFAULT = ARABIC

        /** The language of a locale tag such as "ar-SA" or "en-US"; [DEFAULT] for anything else. */
        fun fromTag(tag: String?): AppLanguage = when {
            tag.isNullOrEmpty() -> DEFAULT
            tag.startsWith("en") -> ENGLISH
            else -> DEFAULT
        }
    }
}
