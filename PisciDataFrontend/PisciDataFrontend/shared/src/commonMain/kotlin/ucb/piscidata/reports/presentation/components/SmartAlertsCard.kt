package ucb.piscidata.reports.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.reports.data.dto.FarmAlertDto
import ucb.piscidata.reports.domain.model.AquacultureThresholds
import ucb.piscidata.ui.theme.PisciColors

private const val MAX_COLLAPSED_ALERTS = 2

@Composable
fun SmartAlertsCard(
    alerts: List<FarmAlertDto>,
    modifier: Modifier = Modifier
) {
    var expanded by remember(alerts) { mutableStateOf(false) }

    if (alerts.isEmpty()) {
        Surface(
            color = PisciColors.SuccessSoft,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, PisciColors.SuccessBorder),
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Estado operativo óptimo",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PisciColors.SuccessGreen
                    )
                    Text(
                        text = "Agua, mortalidad e inventario dentro de rangos seguros.",
                        fontSize = 11.sp,
                        color = PisciColors.SlateSecondary
                    )
                }
                Surface(color = PisciColors.White, shape = RoundedCornerShape(20.dp)) {
                    Text(
                        text = "0 alertas",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PisciColors.SuccessGreen
                    )
                }
            }
        }
        return
    }

    val visibleAlerts = if (expanded) alerts else alerts.take(MAX_COLLAPSED_ALERTS)
    val criticalCount = alerts.count { it.severity == AquacultureThresholds.SEVERITY_CRITICAL }

    Surface(
        color = PisciColors.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (criticalCount > 0) PisciColors.DangerBorder else PisciColors.WarningBorder),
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
                Text(
                    text = "Alertas inteligentes",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PisciColors.InkPrimary
                )
                Surface(
                    color = if (criticalCount > 0) PisciColors.DangerSoft else PisciColors.WarningSoft,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "${alerts.size} activa(s)",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (criticalCount > 0) PisciColors.DangerRed else PisciColors.WarningAmber
                    )
                }
            }

            visibleAlerts.forEach { alert -> AlertItemRow(alert) }

            if (alerts.size > MAX_COLLAPSED_ALERTS) {
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.align(Alignment.End),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (expanded) "Mostrar menos" else "Ver todas (${alerts.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PisciColors.BrandBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun AlertItemRow(alert: FarmAlertDto) {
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

