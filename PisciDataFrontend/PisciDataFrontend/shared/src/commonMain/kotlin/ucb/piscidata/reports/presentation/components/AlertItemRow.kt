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
import ucb.piscidata.reports.data.dto.FarmAlertDto
import ucb.piscidata.reports.domain.model.AquacultureThresholds
import ucb.piscidata.ui.theme.PisciColors

@Composable
internal fun AlertItemRow(alert: FarmAlertDto) {
    val isCritical = alert.severity == AquacultureThresholds.SEVERITY_CRITICAL
    val bgColor = if (isCritical) PisciColors.DangerSoft else PisciColors.WarningSoft
    val borderColor = if (isCritical) PisciColors.DangerBorder else PisciColors.WarningBorder
    val accentColor = if (isCritical) PisciColors.DangerRed else PisciColors.WarningAmber
    val categoryLabel = when (alert.category) {
        AquacultureThresholds.CATEGORY_WATER -> "Agua"
        AquacultureThresholds.CATEGORY_MORTALITY -> "Mortalidad"
        AquacultureThresholds.CATEGORY_INVENTORY -> "Inventario"
        else -> "Granja"
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = alert.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    modifier = Modifier.weight(1f)
                )
                Surface(color = PisciColors.White, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = categoryLabel,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PisciColors.SlateSecondary
                    )
                }
            }
            Text(text = alert.message, fontSize = 11.sp, color = PisciColors.InkPrimary)
            if (alert.recommendation.isNotBlank()) {
                Text(
                    text = "Acción: ${alert.recommendation}",
                    fontSize = 11.sp,
                    color = PisciColors.SlateSecondary
                )
            }
        }
    }
}

