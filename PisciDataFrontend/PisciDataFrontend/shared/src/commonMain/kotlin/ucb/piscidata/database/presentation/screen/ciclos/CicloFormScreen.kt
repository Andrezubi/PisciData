package ucb.piscidata.database.presentation.screen.ciclos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.database.domain.model.CicloRecord
import ucb.piscidata.database.presentation.viewmodel.DatabaseEvent
import ucb.piscidata.database.presentation.viewmodel.DatabaseState
import ucb.piscidata.database.presentation.viewmodel.DatabaseViewModel
import ucb.piscidata.ui.theme.PisciColors
import ucb.piscidata.util.DateTimeUtil

private const val DEFAULT_FISH_COUNT = "1000"
private const val DEFAULT_WEIGHT_GRAMS = "12.0"
private const val DEFAULT_AGE_DAYS = "15"

@Composable
fun CicloFormScreen(
    state: DatabaseState,
    viewModel: DatabaseViewModel,
    editingCiclo: CicloRecord? = null,
    onCancel: () -> Unit
) {
    val availablePonds = remember(state.ponds) {
        state.ponds.filter { it.cicloActivo == null }.ifEmpty { state.ponds }
    }
    var draft by remember(editingCiclo, state.ponds, state.speciesList) {
        mutableStateOf(buildInitialDraft(editingCiclo, state, availablePonds.firstOrNull()?.id ?: 1))
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val selectedPondName = state.ponds.find { it.id == draft.pondId }?.let { "${it.code} - ${it.nombre}" }
        ?: "Sin estanques disponibles"
    val selectedSpeciesName = state.speciesList.find { it.id == draft.speciesId }?.commonName
        ?: state.speciesList.firstOrNull()?.commonName ?: "Especie"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PisciColors.CanvasBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        val headerTitle = editingCiclo?.let { "Editar Ciclo ${it.id}" } ?: "Nuevo Ciclo Productivo"
        CycleFormHeader(title = headerTitle, onCancel = onCancel)

        errorMessage?.let { msg ->
            Surface(color = PisciColors.DangerSoft, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                Text(msg, color = PisciColors.DangerRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(12.dp))
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = PisciColors.White), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Información del Ciclo", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary)
                PondDropdownField(selectedPondName, state.ponds) { draft = draft.copy(pondId = it) }
                SpeciesDropdownField(selectedSpeciesName, state.speciesList) { draft = draft.copy(speciesId = it) }
                CycleNumericFields(draft) { draft = it; errorMessage = null }
            }
        }

        Button(
            onClick = {
                val validationError = validateCycleDraft(state, draft)
                if (validationError != null) {
                    errorMessage = validationError
                    return@Button
                }
                val event = editingCiclo?.let { target ->
                    DatabaseEvent.UpdateProductionCycle(
                        cycleId = target.numericId,
                        pondId = draft.pondId,
                        speciesId = draft.speciesId,
                        startDate = draft.startDate.trim(),
                        endDate = target.endDate,
                        initialFishCount = draft.initialFishCount.toIntOrNull(),
                        initialAverageWeightGrams = draft.initialWeightGrams.toDoubleOrNull(),
                        initialAgeDays = draft.initialAgeDays.toIntOrNull(),
                        observations = draft.observations.ifBlank { null }
                    )
                } ?: DatabaseEvent.CreateProductionCycle(
                    pondId = draft.pondId,
                    speciesId = draft.speciesId,
                    startDate = draft.startDate.trim(),
                    initialFishCount = draft.initialFishCount.toIntOrNull(),
                    initialAverageWeightGrams = draft.initialWeightGrams.toDoubleOrNull(),
                    initialAgeDays = draft.initialAgeDays.toIntOrNull(),
                    observations = draft.observations.ifBlank { null }
                )
                viewModel.emitEvent(event)
            },
            enabled = !state.isLoading,
            colors = ButtonDefaults.buttonColors(containerColor = PisciColors.BrandBlue),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(
                text = if (editingCiclo != null) "Guardar cambios" else "Guardar Ciclo Productivo",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = PisciColors.White
            )
        }
    }
}

private fun validateCycleDraft(state: DatabaseState, draft: CycleFormDraft): String? {
    if (state.ponds.isEmpty()) return "Debe crear primero un estanque en esta granja"
    if (!DateTimeUtil.isValidIsoDate(draft.startDate)) return "Ingrese una fecha válida en formato YYYY-MM-DD"
    if ((draft.initialFishCount.toIntOrNull() ?: 0) <= 0) return "La cantidad de peces debe ser mayor a 0"
    if ((draft.initialWeightGrams.toDoubleOrNull() ?: 0.0) <= 0.0) return "El peso inicial en gramos debe ser mayor a 0"
    return null
}

private fun buildInitialDraft(editingCiclo: CicloRecord?, state: DatabaseState, fallbackPondId: Int): CycleFormDraft {
    val pondId = editingCiclo?.let { c ->
        state.ponds.find { c.estanque.contains(it.code, ignoreCase = true) }?.id
    } ?: fallbackPondId
    val speciesId = editingCiclo?.let { c ->
        state.speciesList.find { it.commonName.equals(c.especie, ignoreCase = true) }?.id
    } ?: state.speciesList.firstOrNull()?.id ?: 1
    return CycleFormDraft(
        pondId = pondId,
        speciesId = speciesId,
        startDate = editingCiclo?.startDate ?: DateTimeUtil.todayIsoDate(),
        initialFishCount = editingCiclo?.initialFishCount?.filter(Char::isDigit)?.ifBlank { DEFAULT_FISH_COUNT } ?: DEFAULT_FISH_COUNT,
        initialWeightGrams = editingCiclo?.initialWeightGrams?.replace("g", "")?.trim()?.ifBlank { DEFAULT_WEIGHT_GRAMS } ?: DEFAULT_WEIGHT_GRAMS,
        initialAgeDays = editingCiclo?.initialAgeDays?.toString() ?: DEFAULT_AGE_DAYS,
        observations = editingCiclo?.observations ?: ""
    )
}

@Composable
private fun CycleFormHeader(title: String, onCancel: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = PisciColors.White), shape = RoundedCornerShape(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onCancel) { Text("← Volver", color = PisciColors.BrandBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary)
            Spacer(modifier = Modifier.width(32.dp))
        }
    }
}
