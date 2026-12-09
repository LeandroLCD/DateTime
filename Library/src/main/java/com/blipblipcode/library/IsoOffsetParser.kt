package com.blipblipcode.library

internal object IsoOffsetParser {

    private val REGEX = Regex(
        "^(\\d{4})-(\\d{2})-(\\d{2})[Tt ](\\d{2}):(\\d{2})(?::(\\d{2}))?(?:\\.\\d+)?(Z|z|[+-]\\d{2}:?\\d{2})$"
    )

    data class Parsed(
        val year: Int,
        val month: Int,
        val day: Int,
        val hour: Int,
        val minute: Int,
        val second: Int,
        val timeZone: String
    )

    fun parse(dateString: String): Parsed? {
        val match = REGEX.matchEntire(dateString.trim()) ?: return null
        val groups = match.groupValues
        val offset = groups[7]
        val timeZone = normalizeTimeZone(offset)
        return Parsed(
            year = groups[1].toInt(),
            month = groups[2].toInt(),
            day = groups[3].toInt(),
            hour = groups[4].toInt(),
            minute = groups[5].toInt(),
            second = if (groups[6].isEmpty()) 0 else groups[6].toInt(),
            timeZone = timeZone
        )
    }

    private fun normalizeTimeZone(offset: String): String {
        if (offset.equals("Z", ignoreCase = true)) return "UTC"
        val sign = offset.first()
        val digits = offset.substring(1).replace(":", "")
        val hours = digits.substring(0, 2)
        val minutes = digits.substring(2, 4)
        return "GMT$sign$hours:$minutes"
    }
}
