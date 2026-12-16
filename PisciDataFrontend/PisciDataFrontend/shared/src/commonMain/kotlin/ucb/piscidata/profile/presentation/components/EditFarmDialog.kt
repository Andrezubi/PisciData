package ucb.piscidata.profile.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.farm.domain.model.Farm
import ucb.piscidata.profile.presentation.viewmodel.ProfileEvent
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun EditFarmDialog(
    farm: Farm,
    onSubmit: (ProfileEvent.UpdateFarm) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(farm.id) { mutableStateOf(farm.name) }
    var description by remember(farm.id) { mutableStateOf(farm.description.orEmpty()) }
    var address by remember(farm.id) { mutableStateOf(farm.address.orEmpty()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PisciColors.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Editar piscigranja",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = PisciColors.InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorText = null },
                    label = { Text("Nombre *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Dirección o referencia") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                errorText?.let { msg ->
                    Text(msg, fontSize = 12.sp, color = PisciColors.DangerRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isBlank()) {
                        errorText = "El nombre es obligatorio"
                        return@Button
                    }
                    onSubmit(
                        ProfileEvent.UpdateFarm(
                            farmId = farm.id,
                            name = trimmed,
                            description = description.trim().takeIf { it.isNotBlank() },
                            address = address.trim().takeIf { it.isNotBlank() },
                            latitude = farm.latitude,
                            longitude = farm.longitude
                        )
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PisciColors.BrandBlue)
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = PisciColors.SlateSecondary)
            }
        }
    )
}

