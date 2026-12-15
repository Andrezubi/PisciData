package ucb.piscidata.database.presentation.screen.estanques

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ucb.piscidata.database.data.service.PondService
import ucb.piscidata.database.domain.model.Pond
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun EditPondDialog(
    pond: Pond,
    pondService: PondService,
    onSaved: () -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var code by remember(pond) { mutableStateOf(pond.code) }
    var name by remember(pond) { mutableStateOf(pond.nombre) }
    var area by remember(pond) { mutableStateOf(pond.area.toString()) }
    var depth by remember(pond) { mutableStateOf(pond.profundidad.toString()) }
    var errorMessage by remember(pond) { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = PisciColors.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Editar estanque ${pond.code}",
                fontWeight = FontWeight.ExtraBold,
                color = PisciColors.InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it; errorMessage = null },
                    label = { Text("Código *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMessage = null },
                    label = { Text("Nombre") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = area,
                        onValueChange = { area = it },
                        label = { Text("Área (m²)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = depth,
                        onValueChange = { depth = it },
                        label = { Text("Prof. (m)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                errorMessage?.let { Text(it, color = PisciColors.DangerRed, fontSize = 12.sp) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (code.isBlank()) {
                        errorMessage = "El código es obligatorio"
                        return@Button
                    }
                    isSaving = true
                    scope.launch {
                        val result = pondService.updatePond(
                            id = pond.id,
                            code = code.trim(),
                            name = name.trim().ifBlank { null },
                            shape = pond.forma.name,
                            depth = depth.toDoubleOrNull(),
                            area = area.toDoubleOrNull()
                        )
                        isSaving = false
                        result.fold(
                            onSuccess = { onSaved() },
                            onFailure = { errorMessage = it.message ?: "No se pudo actualizar" }
                        )
                    }
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = PisciColors.BrandBlue),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(if (isSaving) "Guardando…" else "Guardar", color = PisciColors.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = { if (!isSaving) onDismiss() }) {
                Text("Cancelar", color = PisciColors.SlateMuted)
            }
        }
    )
}

