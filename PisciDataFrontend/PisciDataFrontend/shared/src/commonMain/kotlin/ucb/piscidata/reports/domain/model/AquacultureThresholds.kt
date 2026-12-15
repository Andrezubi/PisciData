package ucb.piscidata.reports.domain.model

import ucb.piscidata.reports.data.dto.FarmAlertDto
import ucb.piscidata.reports.data.dto.FarmReportDto

/**
 * Umbrales acuícolas de referencia y respaldo de alertas para compatibilidad
 * con backends antiguos que no envíen la lista detallada de alertas.
 */
object AquacultureThresholds {
    const val OXYGEN_CRITICAL_MIN = 3.5
    const val OXYGEN_OPTIMAL_MIN = 4.5
    const val OXYGEN_OPTIMAL_MAX = 9.0

    const val PH_OPTIMAL_MIN = 6.5
    const val PH_OPTIMAL_MAX = 8.5

    const val TEMP_OPTIMAL_MIN = 22.0
    const val TEMP_OPTIMAL_MAX = 32.0

    const val MORTALITY_WARNING_PERCENT = 5.0
    const val MORTALITY_CRITICAL_PERCENT = 10.0

    const val SEVERITY_CRITICAL = "CRITICAL"
    const val SEVERITY_WARNING = "WARNING"

    const val CATEGORY_WATER = "WATER"
    const val CATEGORY_MORTALITY = "MORTALITY"
    const val CATEGORY_INVENTORY = "INVENTORY"

    fun resolveAlerts(report: FarmReportDto): List<FarmAlertDto> {
        if (report.alerts.isNotEmpty()) return report.alerts
        val fallback = mutableListOf<FarmAlertDto>()

        report.latestOxygenMgL?.let { oxygen ->
            if (oxygen < OXYGEN_OPTIMAL_MIN) {
                fallback += FarmAlertDto(
                    category = CATEGORY_WATER,
                    severity = if (oxygen < OXYGEN_CRITICAL_MIN) SEVERITY_CRITICAL else SEVERITY_WARNING,
                    title = if (oxygen < OXYGEN_CRITICAL_MIN) "Oxígeno disuelto crítico" else "Oxígeno disuelto bajo",
                    message = "Última lectura: ${ReportFormatters.oneDecimal(oxygen)} mg/L (óptimo ≥ $OXYGEN_OPTIMAL_MIN mg/L).",
                    recommendation = "Activa aireación y reduce temporalmente la ración."
                )
            }
        }
        report.latestPh?.let { ph ->
            if (ph < PH_OPTIMAL_MIN || ph > PH_OPTIMAL_MAX) {
                fallback += FarmAlertDto(
                    category = CATEGORY_WATER,
                    severity = SEVERITY_WARNING,
                    title = "pH fuera de rango óptimo",
                    message = "Última lectura: pH ${ReportFormatters.oneDecimal(ph)} (rango $PH_OPTIMAL_MIN–$PH_OPTIMAL_MAX).",
                    recommendation = "Evalúa recambio parcial de agua o corrección controlada."
                )
            }
        }
        report.latestTemperatureC?.let { temp ->
            if (temp < TEMP_OPTIMAL_MIN || temp > TEMP_OPTIMAL_MAX) {
                fallback += FarmAlertDto(
                    category = CATEGORY_WATER,
                    severity = SEVERITY_WARNING,
                    title = "Temperatura fuera de rango",
                    message = "Última lectura: ${ReportFormatters.oneDecimal(temp)} °C (rango $TEMP_OPTIMAL_MIN–$TEMP_OPTIMAL_MAX °C).",
                    recommendation = "Ajusta la alimentación y vigila el oxígeno disuelto."
                )
            }
        }
        if (report.mortalityRatePercent > MORTALITY_WARNING_PERCENT) {
            fallback += FarmAlertDto(
                category = CATEGORY_MORTALITY,
                severity = if (report.mortalityRatePercent >= MORTALITY_CRITICAL_PERCENT) SEVERITY_CRITICAL else SEVERITY_WARNING,
                title = "Mortalidad elevada",
                message = "Tasa acumulada: ${ReportFormatters.oneDecimal(report.mortalityRatePercent)}% (${report.totalMortalityCount} bajas).",
                recommendation = "Revisa calidad de agua y realiza un muestreo biométrico."
            )
        }
        if (report.lowStockAlertsCount > 0) {
            fallback += FarmAlertDto(
                category = CATEGORY_INVENTORY,
                severity = SEVERITY_WARNING,
                title = "${report.lowStockAlertsCount} ítem(s) en stock mínimo",
                message = "Hay alimentos o insumos por debajo del mínimo configurado.",
                recommendation = "Revisa la pestaña Inventario y planifica reposición."
            )
        }
        return fallback
    }
}

