package ucb.piscidata.reports.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.reports.data.dto.WaterQualityPointDto
import ucb.piscidata.reports.domain.model.AquacultureThresholds
import ucb.piscidata.reports.domain.model.ReportFormatters
import ucb.piscidata.ui.theme.PisciColors

private enum class WaterMetricTab(
    val shortLabel: String,
    val unit: String,
    val optimalLabel: String,
    val optimalRange: ClosedFloatingPointRange<Double>,
    val color: Color
) {
    OXYGEN(
        shortLabel = "O₂",
        unit = " mg/L",
        optimalLabel = "Óptimo ≥ 4.5 mg/L",
        optimalRange = AquacultureThresholds.OXYGEN_OPTIMAL_MIN..AquacultureThresholds.OXYGEN_OPTIMAL_MAX,
        color = PisciColors.BrandBlue
    ),
    PH(
        shortLabel = "pH",
        unit = "",
        optimalLabel = "Óptimo 6.5–8.5",
        optimalRange = AquacultureThresholds.PH_OPTIMAL_MIN..AquacultureThresholds.PH_OPTIMAL_MAX,
        color = PisciColors.SuccessGreen
    ),
    TEMPERATURE(
        shortLabel = "Temp",
        unit = " °C",
        optimalLabel = "Óptimo 22–32 °C",
        optimalRange = AquacultureThresholds.TEMP_OPTIMAL_MIN..AquacultureThresholds.TEMP_OPTIMAL_MAX,
        color = PisciColors.WarningAmber
    )
}

@Composable
fun WaterQualityChartCard(
    history: List<WaterQualityPointDto>,
    latestOxygen: Double?,
    latestPh: Double?,
    latestTemp: Double?,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(WaterMetricTab.OXYGEN) }
    var selectedPond by remember(history) { mutableStateOf<String?>(null) }
    val pondCodes = remember(history) { history.map { it.pondCode }.filter { it.isNotBlank() }.distinct() }

    val filteredHistory = remember(history, selectedPond) {
        if (selectedPond == null) history else history.filter { it.pondCode == selectedPond }
    }

    val points = remember(filteredHistory, selectedTab) {
        filteredHistory.mapNotNull { item ->
            val value = when (selectedTab) {
                WaterMetricTab.OXYGEN -> item.oxygenMgL
                WaterMetricTab.PH -> item.ph
                WaterMetricTab.TEMPERATURE -> item.temperatureC
            }
            value?.let { ChartPoint(label = item.dateLabel, value = it) }
        }
    }

    val currentValue = points.lastOrNull()?.value ?: when (selectedTab) {
        WaterMetricTab.OXYGEN -> latestOxygen
        WaterMetricTab.PH -> latestPh
        WaterMetricTab.TEMPERATURE -> latestTemp
    }

    Surface(
        color = PisciColors.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, PisciColors.BorderHairline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Calidad del agua",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PisciColors.InkPrimary
                    )
                    Text(
                        text = selectedTab.optimalLabel,
                        fontSize = 11.sp,
                        color = PisciColors.SlateMuted
                    )
                }
                Text(
                    text = currentValue?.let { "${ReportFormatters.oneDecimal(it)}${selectedTab.unit}" } ?: "—",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = selectedTab.color
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WaterMetricTab.entries.forEach { tab ->
                    val active = tab == selectedTab
                    Surface(
                        onClick = { selectedTab = tab },
                        color = if (active) tab.color else PisciColors.SurfaceMuted,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.shortLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) PisciColors.White else PisciColors.SlateSecondary
                            )
                        }
                    }
                }
            }

            PondFilterRow(
                pondCodes = pondCodes,
                selectedPond = selectedPond,
                onSelectPond = { selectedPond = it }
            )

            MobileLineChart(
                points = points,
                lineColor = selectedTab.color,
                unitSuffix = selectedTab.unit,
                optimalRange = selectedTab.optimalRange,
                emptyHint = "Registra al menos 2 mediciones de agua para ver la tendencia."
            )
        }
    }
}

