package ucb.piscidata.database.presentation.screen.salud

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.database.data.dto.HealthTreatmentDto
import ucb.piscidata.ui.components.DeleteIcon
import ucb.piscidata.ui.components.EditIcon
import ucb.piscidata.ui.theme.PisciColors

@Composable
internal fun HealthTreatmentCard(
    record: HealthTreatmentDto,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isResolved = record.status.equals("Resuelto", ignoreCase = true)
    val severityColors = when (record.severity.lowercase()) {
        "alta" -> PisciColors.DangerSoft to PisciColors.DangerRed
        "baja" -> PisciColors.SuccessSoft to PisciColors.SuccessGreen
        else -> PisciColors.WarningSoft to PisciColors.WarningAmber
    }

    Surface(
        color = PisciColors.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, PisciColors.BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = record.problemTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PisciColors.InkPrimary
                    )
                    Text(
                        text = "${record.pondCode} · ${record.speciesName} · ${record.eventDate}",
                        fontSize = 11.sp,
                        color = PisciColors.SlateMuted
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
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

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(color = severityColors.first, shape = RoundedCornerShape(20.dp)) {
                    Text(
                        text = "Severidad ${record.severity}",
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = severityColors.second
                    )
                }
                Surface(
                    color = if (isResolved) PisciColors.SuccessSoft else PisciColors.InfoSoft,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = record.status,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isResolved) PisciColors.SuccessGreen else PisciColors.BrandBlue
                    )
                }
            }

            Text(
                text = "Síntomas: ${record.symptoms}",
                fontSize = 12.sp,
                color = PisciColors.SlateSecondary
            )

            val treatmentDetails = listOfNotNull(
                record.treatmentName?.takeIf { it.isNotBlank() }?.let { "Tratamiento: $it" },
                record.medication?.takeIf { it.isNotBlank() }?.let { "Medicamento: $it" },
                record.dosage?.takeIf { it.isNotBlank() }?.let { "Dosis: $it" }
            )
            if (treatmentDetails.isNotEmpty()) {
                Surface(
                    color = PisciColors.CanvasBackground,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PisciColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        treatmentDetails.forEach { line ->
                            Text(text = line, fontSize = 11.sp, color = PisciColors.InkPrimary)
                        }
                    }
                }
            }
        }
    }
}

