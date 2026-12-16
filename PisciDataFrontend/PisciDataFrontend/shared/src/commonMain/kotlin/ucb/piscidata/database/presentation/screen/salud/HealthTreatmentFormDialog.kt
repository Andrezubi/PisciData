package ucb.piscidata.database.presentation.screen.salud

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.database.data.dto.CreateHealthTreatmentRequestDto
import ucb.piscidata.database.data.dto.HealthTreatmentDto
import ucb.piscidata.database.data.dto.UpdateHealthTreatmentRequestDto
import ucb.piscidata.database.domain.model.CicloRecord
import ucb.piscidata.ui.theme.PisciColors
import ucb.piscidata.util.DateTimeUtil

private val SEVERITY_OPTIONS = listOf("Baja", "Media", "Alta")
private val STATUS_OPTIONS = listOf("En tratamiento", "Resuelto")

@Composable
internal fun HealthTreatmentFormDialog(
    cycles: List<CicloRecord>,
    editing: HealthTreatmentDto?,
    onCreate: (CreateHealthTreatmentRequestDto) -> Unit,
    onUpdate: (Int, UpdateHealthTreatmentRequestDto) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedCycleId by remember(editing, cycles) {
        mutableStateOf(editing?.productionCycleId ?: cycles.firstOrNull()?.numericId ?: 0)
    }
    var problemTitle by remember(editing) { mutableStateOf(editing?.problemTitle.orEmpty()) }
    var symptoms by remember(editing) { mutableStateOf(editing?.symptoms.orEmpty()) }
    var treatmentName by remember(editing) { mutableStateOf(editing?.treatmentName.orEmpty()) }
    var medication by remember(editing) { mutableStateOf(editing?.medication.orEmpty()) }
    var dosage by remember(editing) { mutableStateOf(editing?.dosage.orEmpty()) }
    var severity by remember(editing) { mutableStateOf(editing?.severity ?: "Media") }
    var status by remember(editing) { mutableStateOf(editing?.status ?: "En tratamiento") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PisciColors.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = if (editing == null) "Registrar evento sanitario" else "Editar evento sanitario",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = PisciColors.InkPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                if (editing == null && cycles.isNotEmpty()) {
                    Text("Ciclo afectado", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = PisciColors.SlateMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        cycles.take(4).forEach { c ->
                            val selected = c.numericId == selectedCycleId
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCycleId = c.numericId },
                                label = { Text(c.estanque.substringBefore(" -").ifBlank { c.id }, fontSize = 11.sp) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = problemTitle,
                    onValueChange = { problemTitle = it; errorText = null },
                    label = { Text("Problema sanitario *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = symptoms,
                    onValueChange = { symptoms = it; errorText = null },
                    label = { Text("Síntomas observados *") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = treatmentName,
                    onValueChange = { treatmentName = it },
                    label = { Text("Tratamiento aplicado") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = medication,
                    onValueChange = { medication = it },
                    label = { Text("Medicamento / producto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it },
                    label = { Text("Dosis y duración (ej. 2 g/L por 3 días)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OptionChipRow("Severidad", SEVERITY_OPTIONS, severity) { severity = it }
                OptionChipRow("Estado", STATUS_OPTIONS, status) { status = it }
                errorText?.let { Text(it, fontSize = 12.sp, color = PisciColors.DangerRed) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (problemTitle.isBlank() || symptoms.isBlank()) {
                        errorText = "Completa el problema sanitario y los síntomas."
                        return@Button
                    }
                    val date = editing?.eventDate?.ifBlank { DateTimeUtil.todayIsoDate() } ?: DateTimeUtil.todayIsoDate()
                    if (editing == null) {
                        if (selectedCycleId <= 0) {
                            errorText = "Necesitas al menos un ciclo productivo registrado."
                            return@Button
                        }
                        onCreate(
                            CreateHealthTreatmentRequestDto(
                                productionCycleId = selectedCycleId,
                                eventDate = date,
                                problemTitle = problemTitle.trim(),
                                symptoms = symptoms.trim(),
                                treatmentName = treatmentName.trim().takeIf { it.isNotBlank() },
                                medication = medication.trim().takeIf { it.isNotBlank() },
                                dosage = dosage.trim().takeIf { it.isNotBlank() },
                                severity = severity,
                                status = status
                            )
                        )
                    } else {
                        onUpdate(
                            editing.id,
                            UpdateHealthTreatmentRequestDto(
                                eventDate = date,
                                problemTitle = problemTitle.trim(),
                                symptoms = symptoms.trim(),
                                treatmentName = treatmentName.trim().takeIf { it.isNotBlank() },
                                medication = medication.trim().takeIf { it.isNotBlank() },
                                dosage = dosage.trim().takeIf { it.isNotBlank() },
                                severity = severity,
                                status = status
                            )
                        )
                    }
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PisciColors.BrandBlue)
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = PisciColors.SlateSecondary) }
        }
    )
}

@Composable
private fun OptionChipRow(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = PisciColors.SlateMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { opt ->
                FilterChip(
                    selected = opt == selected,
                    onClick = { onSelect(opt) },
                    label = { Text(opt, fontSize = 11.sp) }
                )
            }
        }
    }
}

