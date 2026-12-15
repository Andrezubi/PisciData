package ucb.piscidata.reports.domain.model

import kotlin.math.abs
import kotlin.math.roundToInt

object ReportFormatters {
    private const val KG_PER_TON = 1000.0

    fun oneDecimal(value: Double): String {
        val scaled = (value * 10.0).roundToInt()
        val whole = scaled / 10
        val frac = abs(scaled % 10)
        return "$whole.$frac"
    }

    fun twoDecimals(value: Double): String {
        val scaled = (value * 100.0).roundToInt()
        val whole = scaled / 100
        val frac = abs(scaled % 100)
        return "$whole.${frac.toString().padStart(2, '0')}"
    }

    fun biomassLabel(biomassKg: Double): String =
        if (biomassKg >= KG_PER_TON) "${oneDecimal(biomassKg / KG_PER_TON)} t"
        else "${oneDecimal(biomassKg)} kg"
}

