package ucb.piscidata.reports.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.reports.data.dto.FarmReportDto
import ucb.piscidata.reports.domain.model.AquacultureThresholds
import ucb.piscidata.reports.domain.model.ReportFormatters
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun ReportKpiGrid(report: FarmReportDto) {
    val mortalityAccent = if (report.mortalityRatePercent > AquacultureThresholds.MORTALITY_WARNING_PERCENT) {
        PisciColors.DangerRed
    } else PisciColors.SuccessGreen
    val stockAccent = if (report.lowStockAlertsCount > 0) PisciColors.WarningAmber else PisciColors.SuccessGreen

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiTile(
                modifier = Modifier.weight(1f),
                label = "Mortalidad",
                value = "${ReportFormatters.oneDecimal(report.mortalityRatePercent)}%",
                subtitle = "${report.totalMortalityCount} bajas registradas",
                accent = mortalityAccent
            )
            KpiTile(
                modifier = Modifier.weight(1f),
                label = "Conversión (FCR)",
                value = report.estimatedFcr?.let { ReportFormatters.twoDecimals(it) } ?: "—",
                subtitle = "${ReportFormatters.oneDecimal(report.totalFeedConsumedKg)} kg alimento",
                accent = PisciColors.BrandBlue
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiTile(
                modifier = Modifier.weight(1f),
                label = "Alertas de stock",
                value = "${report.lowStockAlertsCount}",
                subtitle = if (report.lowStockAlertsCount == 0) "Inventario óptimo" else "Ítems bajo mínimo",
                accent = stockAccent
            )
            KpiTile(
                modifier = Modifier.weight(1f),
                label = "Tareas operativas",
                value = "${report.completedTasksCount}/${report.pendingTasksCount + report.completedTasksCount}",
                subtitle = "${report.pendingTasksCount} pendientes",
                accent = PisciColors.InkPrimary
            )
        }
    }
}

@Composable
private fun KpiTile(modifier: Modifier, label: String, value: String, subtitle: String, accent: Color) {
    Surface(
        modifier = modifier,
        color = PisciColors.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, PisciColors.BorderHairline)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = PisciColors.SlateMuted)
            Text(value, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = accent)
            Text(subtitle, fontSize = 11.sp, color = PisciColors.SlateHint)
        }
    }
}

