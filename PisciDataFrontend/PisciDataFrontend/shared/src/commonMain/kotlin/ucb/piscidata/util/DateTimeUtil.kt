package ucb.piscidata.util

import io.ktor.util.date.GMTDate
import io.ktor.util.date.getTimeMillis

object DateTimeUtil {
    private const val BOLIVIA_OFFSET_MS = 4L * 3600L * 1000L

    fun todayIsoDate(): String {
        val local = GMTDate(getTimeMillis() - BOLIVIA_OFFSET_MS)
        val year = local.year.toString().padStart(4, '0')
        val month = (local.month.ordinal + 1).toString().padStart(2, '0')
        val day = local.dayOfMonth.toString().padStart(2, '0')
        return "$year-$month-$day"
    }
}

