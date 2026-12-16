package ucb.piscidata.database.presentation.screen.estanques

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.database.domain.model.Pond
import ucb.piscidata.ui.components.DeleteIcon
import ucb.piscidata.ui.components.EditIcon
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun PondCard(
    pond: Pond,
    cycleCount: Int = 0,
    onHistoryClick: () -> Unit = {},
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val hasActiveCycle = pond.cicloActivo != null
    val formattedShape = pond.forma.name.lowercase().replaceFirstChar { it.uppercase() }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PisciColors.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, PisciColors.BorderHairline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = PisciColors.InfoSoft, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = pond.code,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PisciColors.BrandBlue
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = pond.nombre,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = PisciColors.InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$formattedShape · ${pond.area} m² · Prof. ${pond.profundidad} m",
                            fontSize = 12.sp,
                            color = PisciColors.SlateMuted
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (hasActiveCycle) PisciColors.SuccessSoft else PisciColors.TrackMuted,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = if (hasActiveCycle) "Con ciclo" else "Disponible",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasActiveCycle) PisciColors.SuccessGreen else PisciColors.SlateMuted
                        )
                    }
                    Surface(
                        onClick = onEditClick,
                        color = PisciColors.SurfaceMuted,
                        shape = CircleShape,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            EditIcon(PisciColors.SlateSecondary, modifier = Modifier.size(14.dp))
                        }
                    }
                    Surface(
                        onClick = onDeleteClick,
                        color = PisciColors.DangerSoft,
                        shape = CircleShape,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            DeleteIcon(PisciColors.DangerRed, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            PondWaterStrip(pond)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    onClick = onHistoryClick,
                    color = PisciColors.InfoSoft,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PisciColors.InfoBorder)
                ) {
                    Text(
                        text = "Ver historial ($cycleCount)",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PisciColors.BrandBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun PondWaterStrip(pond: Pond) {
    Surface(
        color = PisciColors.CanvasBackground,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, PisciColors.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            WaterMetricCell("OXÍGENO", "${pond.oxigeno} mg/L", Modifier.weight(1f))
            WaterMetricCell("NIVEL pH", "${pond.ph}", Modifier.weight(1f))
            WaterMetricCell("TEMP.", "${pond.temperatura} °C", Modifier.weight(1f))
            pond.transparenciaCm?.let {
                WaterMetricCell("TRANSP.", "$it cm", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun WaterMetricCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PisciColors.SlateHint,
            letterSpacing = 0.4.sp
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = PisciColors.InkPrimary
        )
    }
}

