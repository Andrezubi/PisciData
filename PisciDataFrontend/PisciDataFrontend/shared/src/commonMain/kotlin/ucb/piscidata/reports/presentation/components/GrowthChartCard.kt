package ucb.piscidata.reports.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.reports.data.dto.GrowthPointDto
import ucb.piscidata.reports.domain.model.ReportFormatters
import ucb.piscidata.ui.theme.PisciColors

private enum class GrowthMetricTab(
    val label: String,
    val unit: String
) {
    WEIGHT("Peso prom. (g)", " g"),
    BIOMASS("Biomasa (kg)", " kg")
}

@Composable
fun GrowthChartCard(
    history: List<GrowthPointDto>,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(GrowthMetricTab.WEIGHT) }
    var selectedPond by remember(history) { mutableStateOf<String?>(null) }
    val pondCodes = remember(history) { history.map { it.pondCode }.filter { it.isNotBlank() }.distinct() }

    val filteredHistory = remember(history, selectedPond) {
        if (selectedPond == null) history else history.filter { it.pondCode == selectedPond }
    }

    val points = remember(filteredHistory, selectedTab) {
        filteredHistory.map { item ->
            ChartPoint(
                label = item.dateLabel,
                value = if (selectedTab == GrowthMetricTab.WEIGHT) item.averageWeightGrams else item.biomassKg
            )
        }
    }

    val deltaText = remember(points, selectedTab) {
        if (points.size < 2) null
        else {
            val diff = points.last().value - points.first().value
            val sign = if (diff >= 0.0) "+" else ""
            "$sign${ReportFormatters.oneDecimal(diff)}${selectedTab.unit}"
        }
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
                        text = "Curva de crecimiento",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PisciColors.InkPrimary
                    )
                    Text(
                        text = "Evolución basada en muestreos biométricos",
                        fontSize = 11.sp,
                        color = PisciColors.SlateMuted
                    )
                }
                deltaText?.let { delta ->
                    Surface(
                        color = PisciColors.SuccessSoft,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = delta,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PisciColors.SuccessGreen
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GrowthMetricTab.entries.forEach { tab ->
                    val active = tab == selectedTab
                    Surface(
                        onClick = { selectedTab = tab },
                        color = if (active) PisciColors.BrandBlue else PisciColors.SurfaceMuted,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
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
                lineColor = if (selectedTab == GrowthMetricTab.WEIGHT) PisciColors.BrandBlue else PisciColors.SuccessGreen,
                unitSuffix = selectedTab.unit,
                emptyHint = "Registra al menos 2 biometrías para visualizar el crecimiento."
            )
        }
    }
}

