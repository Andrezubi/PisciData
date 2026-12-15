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

data class CycleFormDraft(
    val pondId: Int,
    val speciesId: Int,
    val startDate: String,
    val initialFishCount: String,
    val initialWeightGrams: String,
    val initialAgeDays: String,
    val observations: String
)

@Composable
fun PondDropdownField(selectedPondName: String, ponds: List<Pond>, onSelectPond: (Int) -> Unit) {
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
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.fillMaxWidth(0.9f)) {
            ponds.forEach { pond ->
                val isFree = pond.cicloActivo == null
                DropdownMenuItem(
                    text = {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${pond.code} - ${pond.nombre}", fontWeight = FontWeight.SemiBold)
                            Text(if (isFree) "(Disponible)" else "(En uso)", color = if (isFree) PisciColors.SuccessGreen else PisciColors.SlateMuted, fontSize = 11.sp)
                        }
                    },
                    onClick = { onSelectPond(pond.id); expanded = false }
                )
            }
        }
    }
}

@Composable
fun SpeciesDropdownField(selectedSpeciesName: String, speciesList: List<SpeciesModel>, onSelectSpecies: (Int) -> Unit) {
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
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.fillMaxWidth(0.9f)) {
            speciesList.forEach { species ->
                DropdownMenuItem(
                    text = { Text(species.commonName, fontWeight = FontWeight.Medium) },
                    onClick = { onSelectSpecies(species.id); expanded = false }
                )
            }
        }
    }
}

@Composable
fun CycleNumericFields(draft: CycleFormDraft, onDraftChange: (CycleFormDraft) -> Unit) {
    OutlinedTextField(
        value = draft.startDate,
        onValueChange = { onDraftChange(draft.copy(startDate = it)) },
        label = { Text("Fecha de inicio (YYYY-MM-DD) *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = draft.initialFishCount,
            onValueChange = { onDraftChange(draft.copy(initialFishCount = it)) },
            label = { Text("Cantidad peces") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp)
        )
        OutlinedTextField(
            value = draft.initialWeightGrams,
            onValueChange = { onDraftChange(draft.copy(initialWeightGrams = it)) },
            label = { Text("Peso inic. (g)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp)
        )
    }
    OutlinedTextField(
        value = draft.initialAgeDays,
        onValueChange = { onDraftChange(draft.copy(initialAgeDays = it)) },
        label = { Text("Edad inicial (días)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    )
    OutlinedTextField(
        value = draft.observations,
        onValueChange = { onDraftChange(draft.copy(observations = it)) },
        label = { Text("Observaciones") },
        minLines = 3,
        maxLines = 5,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    )
}
