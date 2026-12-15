package ucb.piscidata.database.presentation.screen.ciclos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.database.domain.model.Pond
import ucb.piscidata.database.domain.model.SpeciesModel
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun PondDropdownField(
    selectedPondName: String,
    ponds: List<Pond>,
    onSelectPond: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedPondName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Estanque asignado *") },
            trailingIcon = { Text("▼", color = PisciColors.BrandBlue, fontSize = 12.sp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )
        Box(modifier = Modifier.matchParentSize().clickable { expanded = true })
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            ponds.forEach { pond ->
                val isAvailable = pond.cicloActivo == null
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${pond.code} - ${pond.nombre}", fontWeight = FontWeight.SemiBold)
                            Text(
                                text = if (isAvailable) "(Disponible)" else "(En uso)",
                                color = if (isAvailable) PisciColors.SuccessGreen else PisciColors.SlateMuted,
                                fontSize = 11.sp
                            )
                        }
                    },
                    onClick = {
                        onSelectPond(pond.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun SpeciesDropdownField(
    selectedSpeciesName: String,
    speciesList: List<SpeciesModel>,
    onSelectSpecies: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedSpeciesName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Especie cultivada *") },
            trailingIcon = { Text("▼", color = PisciColors.BrandBlue, fontSize = 12.sp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )
        Box(modifier = Modifier.matchParentSize().clickable { expanded = true })
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            speciesList.forEach { species ->
                DropdownMenuItem(
                    text = { Text(species.commonName, fontWeight = FontWeight.Medium) },
                    onClick = {
                        onSelectSpecies(species.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun CycleNumericFields(
    startDate: String,
    onStartDateChange: (String) -> Unit,
    initialFishCount: String,
    onFishCountChange: (String) -> Unit,
    initialWeightGrams: String,
    onWeightChange: (String) -> Unit,
    initialAgeDays: String,
    onAgeDaysChange: (String) -> Unit,
    observations: String,
    onObservationsChange: (String) -> Unit
) {
    OutlinedTextField(
        value = startDate,
        onValueChange = onStartDateChange,
        label = { Text("Fecha de inicio (YYYY-MM-DD) *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = initialFishCount,
            onValueChange = onFishCountChange,
            label = { Text("Cantidad peces") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp)
        )
        OutlinedTextField(
            value = initialWeightGrams,
            onValueChange = onWeightChange,
            label = { Text("Peso inic. (g)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp)
        )
    }
    OutlinedTextField(
        value = initialAgeDays,
        onValueChange = onAgeDaysChange,
        label = { Text("Edad inicial (días)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    )
    OutlinedTextField(
        value = observations,
        onValueChange = onObservationsChange,
        label = { Text("Observaciones") },
        minLines = 3,
        maxLines = 5,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    )
}

