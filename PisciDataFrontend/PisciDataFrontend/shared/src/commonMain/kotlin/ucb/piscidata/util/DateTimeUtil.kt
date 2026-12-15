package ucb.piscidata.util

import io.ktor.util.date.GMTDate
import io.ktor.util.date.getTimeMillis

/**
 * Utilidades multiplataforma de fecha y hora local (Bolivia UTC-4) sin dependencias externas.
 */
object DateTimeUtil {
    private const val BOLIVIA_OFFSET_MS = 4L * 3600L * 1000L

    fun todayIsoDate(): String {
        val local = GMTDate(getTimeMillis() - BOLIVIA_OFFSET_MS)
        val year = local.year.toString().padStart(4, '0')
        val month = (local.month.ordinal + 1).toString().padStart(2, '0')
        val day = local.dayOfMonth.toString().padStart(2, '0')
        return "$year-$month-$day"
    }

    fun currentTimeHm(): String {
        val local = GMTDate(getTimeMillis() - BOLIVIA_OFFSET_MS)
        val hours = local.hours.toString().padStart(2, '0')
        val minutes = local.minutes.toString().padStart(2, '0')
        return "$hours:$minutes"
    }

    fun isValidIsoDate(value: String): Boolean {
        val parts = value.trim().split("-")
        if (parts.size != 3) return false
        val y = parts[0].toIntOrNull() ?: return false
        val m = parts[1].toIntOrNull() ?: return false
        val d = parts[2].toIntOrNull() ?: return false
        return y in 2020..2100 && m in 1..12 && d in 1..31
    }
}

