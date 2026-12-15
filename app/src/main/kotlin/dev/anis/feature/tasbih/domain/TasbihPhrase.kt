package dev.anis.feature.tasbih.domain

/** A dhikr for the free tasbih. [id] is what the store saves, so never reuse or renumber one. */
data class TasbihPhrase(val id: Int, val text: String, val defaultTarget: Int)

object TasbihPhrases {

    val all = listOf(
        TasbihPhrase(0, "سبحان الله", 33),
        TasbihPhrase(1, "الحمد لله", 33),
        TasbihPhrase(2, "الله أكبر", 33),
        TasbihPhrase(3, "لا إله إلا الله", 100),
        TasbihPhrase(4, "اللهم صلِّ على محمد", 100),
        TasbihPhrase(5, "أستغفر الله", 100),
        TasbihPhrase(6, "سبحان الله وبحمده", 100),
        TasbihPhrase(7, "لا حول ولا قوة إلا بالله", 100),
        TasbihPhrase(8, "سبحان الله العظيم", 33),
    )

    /** How often the tasbih can buzz. 0 means no round buzz. */
    val buzzChoices = listOf(7, 10, 33, 99, 100, 1000, 0)

    fun byId(id: Int): TasbihPhrase = all.firstOrNull { it.id == id } ?: all.first()
}
