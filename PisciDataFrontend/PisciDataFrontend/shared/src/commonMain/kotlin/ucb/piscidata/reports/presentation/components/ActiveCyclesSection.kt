package ucb.piscidata.reports.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.reports.data.dto.CyclePerformanceDto
import ucb.piscidata.reports.domain.model.ReportFormatters
import ucb.piscidata.ui.components.PisciDataLogo
import ucb.piscidata.ui.theme.PisciColors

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

