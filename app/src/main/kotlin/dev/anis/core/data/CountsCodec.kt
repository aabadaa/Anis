package dev.anis.core.data

/** Stores a map of dhikr id to number as "id:count,id:count", the format Anis 0.1 saved. */
object CountsCodec {

    fun decode(text: String?): Map<Int, Int> =
        text.orEmpty().split(',').mapNotNull { entry ->
            val parts = entry.split(':')
            val id = parts.getOrNull(0)?.toIntOrNull()
            val count = parts.getOrNull(1)?.toIntOrNull()
            if (id != null && count != null) id to count else null
        }.toMap()

    /** Drops zero entries unless [keepZero], since a missing id already reads as 0. */
    fun encode(counts: Map<Int, Int>, keepZero: Boolean = false): String =
        counts.entries.filter { keepZero || it.value > 0 }.joinToString(",") { "${it.key}:${it.value}" }
}
