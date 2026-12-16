package ucb.piscidata.reports.presentation.components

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.reports.data.dto.FarmReportDto
import ucb.piscidata.reports.domain.model.ReportFormatters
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

