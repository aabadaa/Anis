package dev.anis.feature.updates.domain

/** A release version such as 0.4.0. A suffix such as "-dev.12" is left out of the comparison. */
data class AppVersion(val name: String) : Comparable<AppVersion> {

    private val parts: List<Int>
        get() = name.substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }

    override fun compareTo(other: AppVersion): Int {
        val mine = parts
        val theirs = other.parts
        for (i in 0 until maxOf(mine.size, theirs.size)) {
            val order = mine.getOrElse(i) { 0 }.compareTo(theirs.getOrElse(i) { 0 })
            if (order != 0) return order
        }
        return 0
    }

    companion object {
        /** The version of a release tag: v0.4.0 is 0.4.0. */
        fun ofTag(tag: String) = AppVersion(tag.removePrefix("v"))
    }
}
