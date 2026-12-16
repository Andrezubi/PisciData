package ucb.piscidata.profile.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.profile.data.dto.CreateSpeciesRequestDto
import ucb.piscidata.profile.data.dto.SpeciesDetailDto
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun SpeciesCatalogCard(
    species: List<SpeciesDetailDto>,
    onCreateSpecies: (CreateSpeciesRequestDto) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Surface(
        color = PisciColors.White,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, PisciColors.BorderHairline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Catálogo de especies", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary)
                    Text("${species.size} especie(s) disponibles", fontSize = 11.sp, color = PisciColors.SlateMuted)
                }
                TextButton(onClick = { showAddDialog = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                    Text("+ Especie", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PisciColors.BrandBlue)
                }
            }

            species.forEach { item ->
                Surface(
                    color = PisciColors.CanvasBackground,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PisciColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(item.commonName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary)
                        item.scientificName?.takeIf { it.isNotBlank() }?.let {
                            Text(it, fontSize = 11.sp, fontStyle = FontStyle.Italic, color = PisciColors.SlateMuted)
                        }
                        item.description?.takeIf { it.isNotBlank() }?.let {
                            Text(it, fontSize = 11.sp, color = PisciColors.SlateSecondary)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddSpeciesDialog(
            onSubmit = { onCreateSpecies(it); showAddDialog = false },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
private fun AddSpeciesDialog(onSubmit: (CreateSpeciesRequestDto) -> Unit, onDismiss: () -> Unit) {
    var commonName by remember { mutableStateOf("") }
    var scientificName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PisciColors.White,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Registrar especie", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(
                    value = commonName,
                    onValueChange = { commonName = it; errorText = null },
                    label = { Text("Nombre común * (ej. Pacú)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = scientificName,
                    onValueChange = { scientificName = it },
                    label = { Text("Nombre científico (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Características / rangos óptimos") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                errorText?.let { Text(it, fontSize = 12.sp, color = PisciColors.DangerRed) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (commonName.isBlank()) {
                        errorText = "El nombre común es obligatorio."
                        return@Button
                    }
                    onSubmit(
                        CreateSpeciesRequestDto(
                            commonName = commonName.trim(),
                            scientificName = scientificName.trim().takeIf { it.isNotBlank() },
                            description = description.trim().takeIf { it.isNotBlank() }
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = PisciColors.BrandBlue)
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = PisciColors.SlateSecondary) } }
    )
}

