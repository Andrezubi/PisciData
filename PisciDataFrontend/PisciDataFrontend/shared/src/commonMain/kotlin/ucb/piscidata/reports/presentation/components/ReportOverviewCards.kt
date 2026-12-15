package ucb.piscidata.reports.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.reports.data.dto.CyclePerformanceDto
import ucb.piscidata.reports.data.dto.FarmReportDto
import ucb.piscidata.reports.domain.model.AquacultureThresholds
import ucb.piscidata.reports.domain.model.ReportFormatters
import ucb.piscidata.ui.components.PisciDataLogo
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun BiomassHeroCard(report: FarmReportDto) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(colors = listOf(PisciColors.HeroDark, PisciColors.BrandBlue)),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BIOMASA ESTIMADA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PisciColors.HeroAccent,
                    letterSpacing = 0.8.sp
                )
                Surface(color = PisciColors.HeroOverlay, shape = RoundedCornerShape(20.dp)) {
                    Text(
                        text = "${report.activeCyclesCount} ciclos activos",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PisciColors.White
                    )
                }
            }
            Text(
                text = ReportFormatters.biomassLabel(report.estimatedBiomassKg),
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PisciColors.White
            )
            HorizontalDivider(color = PisciColors.HeroDivider)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${report.totalActiveFishCount} peces activos", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = PisciColors.HeroSubtitle)
                Text("${report.totalPondsCount} estanques totales", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = PisciColors.HeroSubtitle)
            }
        }
    }
}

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

@Composable
fun DiagnosticBannerCard(insightMessage: String) {
    Surface(
        color = PisciColors.InfoSoft,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, PisciColors.InfoBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            PisciDataLogo(darkTheme = false, modifier = Modifier.size(32.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Diagnóstico operativo", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary)
                Text(text = insightMessage, fontSize = 12.sp, color = PisciColors.InfoInk, lineHeight = 17.sp)
            }
        }
    }
}

@Composable
fun ActiveCyclesSection(activeCycles: List<CyclePerformanceDto>) {
    if (activeCycles.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Desglose por ciclo activo",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = PisciColors.SlateSecondary,
            modifier = Modifier.padding(top = 4.dp, start = 2.dp)
        )
        activeCycles.forEach { cycle ->
            Surface(
                color = PisciColors.White,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PisciColors.BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("${cycle.pondCode} · ${cycle.speciesName}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary)
                        Text("Peso prom. ${ReportFormatters.oneDecimal(cycle.latestAverageWeightGrams)} g · ${cycle.healthStatus}", fontSize = 12.sp, color = PisciColors.SlateMuted)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${ReportFormatters.oneDecimal(cycle.estimatedBiomassKg)} kg", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = PisciColors.BrandBlue)
                        Text("${cycle.deadFishCount} bajas", fontSize = 11.sp, color = PisciColors.SlateHint)
                    }
                }
            }
        }
    }
}

