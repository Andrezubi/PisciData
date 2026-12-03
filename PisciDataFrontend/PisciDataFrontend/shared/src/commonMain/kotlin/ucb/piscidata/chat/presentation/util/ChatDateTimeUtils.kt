package ucb.piscidata.chat.presentation.util

/**
 * Pure multiplatform helpers to format ISO-8601 timestamps and recording timers for the Chat UI.
 */
object ChatDateTimeUtils {
    private val monthNamesEs = listOf(
        "ene", "feb", "mar", "abr", "may", "jun",
        "jul", "ago", "sep", "oct", "nov", "dic"
    )

    fun extractDateKey(rawTimestamp: String?): String? {
        if (rawTimestamp.isNullOrBlank()) return null
        val trimmed = rawTimestamp.trim()
        if (trimmed.length < 10) return null
        val datePart = trimmed.substring(0, 10)
        val parts = datePart.split("-")
        if (parts.size != 3) return null
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        if (year < 1900 || month !in 1..12 || day !in 1..31) return null
        return datePart
    }

    fun formatDateDivider(dateKey: String?): String? {
        if (dateKey.isNullOrBlank()) return null
        val parts = dateKey.split("-")
        if (parts.size != 3) return null
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        if (month !in 1..12) return null
        return "$day ${monthNamesEs[month - 1]} $year"
    }

    fun formatTimeHHmm(rawTimestamp: String?): String? {
        if (rawTimestamp.isNullOrBlank()) return null
        val trimmed = rawTimestamp.trim()
        val separatorIdx = trimmed.indexOfFirst { it == 'T' || it == ' ' }
        if (separatorIdx < 0 || separatorIdx + 5 >= trimmed.length) return null
        val timePart = trimmed.substring(separatorIdx + 1)
        val colonIdx = timePart.indexOf(':')
        if (colonIdx != 2 || timePart.length < 5) return null
        val hour = timePart.substring(0, 2).toIntOrNull() ?: return null
        val minute = timePart.substring(3, 5).toIntOrNull() ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null
        return "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
    }

    fun formatRecordingDuration(seconds: Int): String {
        val safeSeconds = seconds.coerceAtLeast(0)
        val mins = safeSeconds / 60
        val secs = safeSeconds % 60
        return "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
    }
}
