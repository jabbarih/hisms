package com.hisms.app.data

/** A category the user made: name, colour (index into the palette), icon (key). */
data class CustomCategory(val id: String, val name: String, val colorIndex: Int, val iconKey: String)

/** Storage format: fields separated by a unit separator, one item per line. */
object CustomCategories {
    const val MAX = 10
    private const val SEP = '\u001F'

    fun parse(raw: String): List<CustomCategory> =
        raw.lines().filter { it.isNotBlank() }.mapNotNull { line ->
            val p = line.split(SEP)
            if (p.size == 4) CustomCategory(p[0], p[1], p[2].toIntOrNull() ?: 0, p[3]) else null
        }

    fun encode(list: List<CustomCategory>): String =
        list.joinToString("\n") { listOf(it.id, it.name, it.colorIndex.toString(), it.iconKey).joinToString(SEP.toString()) }

    /** contact key -> category id */
    fun parseAssign(raw: String): Map<String, String> =
        raw.lines().filter { it.contains(SEP) }.associate { line ->
            val p = line.split(SEP)
            p[0] to p[1]
        }

    fun encodeAssign(map: Map<String, String>): String =
        map.entries.joinToString("\n") { "${it.key}$SEP${it.value}" }
}
