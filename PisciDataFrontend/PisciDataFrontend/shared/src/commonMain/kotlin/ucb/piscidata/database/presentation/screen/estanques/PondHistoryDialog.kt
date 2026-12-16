package ucb.piscidata.database.presentation.screen.estanques

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.database.domain.model.BadgeVariant
import ucb.piscidata.database.domain.model.CicloRecord
import ucb.piscidata.database.domain.model.Pond
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun PondHistoryDialog(
    pond: Pond,
    cycles: List<CicloRecord>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PisciColors.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Historial · ${pond.nombre}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = PisciColors.InkPrimary
                )
                Text(
                    text = "${pond.code} · ${cycles.size} ciclo(s) registrado(s)",
                    fontSize = 12.sp,
                    color = PisciColors.SlateMuted
                )
            }
        },
        text = {
            if (cycles.isEmpty()) {
                Text(
                    text = "Este estanque aún no registra ciclos productivos.",
                    fontSize = 13.sp,
                    color = PisciColors.SlateMuted
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cycles.forEach { cycle -> PondHistoryCycleItem(cycle) }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", fontWeight = FontWeight.Bold, color = PisciColors.BrandBlue)
            }
        }
    )
}

@Composable
private fun PondHistoryCycleItem(cycle: CicloRecord) {
    val isActive = cycle.status != BadgeVariant.FINALIZADO
    val badgeBg = if (isActive) PisciColors.SuccessSoft else PisciColors.TrackMuted
    val badgeFg = if (isActive) PisciColors.SuccessGreen else PisciColors.SlateMuted

    Surface(
        color = PisciColors.CanvasBackground,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, PisciColors.BorderSubtle),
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
                    text = "${cycle.especie} · ${cycle.id}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PisciColors.InkPrimary
                )
                Surface(color = badgeBg, shape = RoundedCornerShape(20.dp)) {
                    Text(
                        text = cycle.status.displayName(),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg
                    )
                }
            }
            val period = if (cycle.endDate.isNullOrBlank()) {
                "Inicio: ${cycle.startDate} · En curso (${cycle.edadDias} d)"
            } else {
                "${cycle.startDate} → ${cycle.endDate}"
            }
            Text(text = period, fontSize = 11.sp, color = PisciColors.SlateSecondary)
            Text(
                text = "${cycle.peces} peces · Peso prom. ${cycle.pesoActual}",
                fontSize = 11.sp,
                color = PisciColors.SlateMuted
            )
        }
    }
}

