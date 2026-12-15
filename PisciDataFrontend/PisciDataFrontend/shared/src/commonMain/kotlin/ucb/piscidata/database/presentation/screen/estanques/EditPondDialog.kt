package ucb.piscidata.database.presentation.screen.estanques

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.database.domain.model.Pond
import ucb.piscidata.database.presentation.viewmodel.DatabaseEvent
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun EditPondDialog(
    pond: Pond,
    onSubmitEvent: (DatabaseEvent.UpdatePond) -> Unit,
    onDismiss: () -> Unit
) {
    var code by remember(pond) { mutableStateOf(pond.code) }
    var name by remember(pond) { mutableStateOf(pond.nombre) }
    var area by remember(pond) { mutableStateOf(pond.area.toString()) }
    var depth by remember(pond) { mutableStateOf(pond.profundidad.toString()) }
    var errorMessage by remember(pond) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PisciColors.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text("Editar estanque ${pond.code}", fontWeight = FontWeight.ExtraBold, color = PisciColors.InkPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(code, { code = it; errorMessage = null }, label = { Text("Código *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(name, { name = it; errorMessage = null }, label = { Text("Nombre") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(area, { area = it }, label = { Text("Área (m²)") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                    OutlinedTextField(depth, { depth = it }, label = { Text("Prof. (m)") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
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
                    onSubmitEvent(
                        DatabaseEvent.UpdatePond(
                            id = pond.id,
                            code = code.trim(),
                            name = name.trim().ifBlank { null },
                            shape = pond.forma.name,
                            depth = depth.toDoubleOrNull(),
                            area = area.toDoubleOrNull()
                        )
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PisciColors.BrandBlue),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Guardar", color = PisciColors.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = PisciColors.SlateMuted) }
        }
    )
}
