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
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import ucb.piscidata.database.data.service.ProductionCycleService
import ucb.piscidata.database.domain.model.CicloRecord
import ucb.piscidata.database.presentation.viewmodel.DatabaseEvent
import ucb.piscidata.database.presentation.viewmodel.DatabaseState
import ucb.piscidata.database.presentation.viewmodel.DatabaseViewModel
import ucb.piscidata.ui.theme.PisciColors

private const val DEFAULT_FISH_COUNT = "1000"
private const val DEFAULT_WEIGHT_GRAMS = "12.0"
private const val DEFAULT_AGE_DAYS = "15"
private const val DEFAULT_START_DATE = "2026-12-15"

@Composable
fun CicloFormScreen(
    state: DatabaseState,
    viewModel: DatabaseViewModel,
    editingCiclo: CicloRecord? = null,
    productionCycleService: ProductionCycleService = koinInject(),
    onCancel: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val isEditing = editingCiclo != null
    val availablePonds = remember(state.ponds) {
        state.ponds.filter { it.cicloActivo == null }.ifEmpty { state.ponds }
    }

    var selectedPondId by remember(editingCiclo, state.ponds) {
        val defaultId = editingCiclo?.let { c ->
            state.ponds.find { c.estanque.contains(it.code, ignoreCase = true) }?.id
        } ?: availablePonds.firstOrNull()?.id ?: 1
        mutableStateOf(defaultId)
    }
    var selectedSpeciesId by remember(editingCiclo, state.speciesList) {
        val defaultId = editingCiclo?.let { c ->
            state.speciesList.find { it.commonName.equals(c.especie, ignoreCase = true) }?.id
        } ?: state.speciesList.firstOrNull()?.id ?: 1
        mutableStateOf(defaultId)
    }
    var startDate by remember(editingCiclo) { mutableStateOf(editingCiclo?.startDate ?: DEFAULT_START_DATE) }
    var initialFishCount by remember(editingCiclo) {
        mutableStateOf(editingCiclo?.initialFishCount?.filter(Char::isDigit)?.ifBlank { DEFAULT_FISH_COUNT } ?: DEFAULT_FISH_COUNT)
    }
    var initialWeightGrams by remember(editingCiclo) {
        mutableStateOf(editingCiclo?.initialWeightGrams?.replace("g", "")?.trim()?.ifBlank { DEFAULT_WEIGHT_GRAMS } ?: DEFAULT_WEIGHT_GRAMS)
    }
    var initialAgeDays by remember(editingCiclo) {
        mutableStateOf(editingCiclo?.initialAgeDays?.toString() ?: DEFAULT_AGE_DAYS)
    }
    var observations by remember(editingCiclo) { mutableStateOf(editingCiclo?.observations ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val selectedPondName = state.ponds.find { it.id == selectedPondId }?.let { "${it.code} - ${it.nombre}" }
        ?: "Sin estanques disponibles"
    val selectedSpeciesName = state.speciesList.find { it.id == selectedSpeciesId }?.commonName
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
        CycleFormHeader(
            title = if (isEditing) "Editar Ciclo ${editingCiclo!!.id}" else "Nuevo Ciclo Productivo",
            onCancel = onCancel
        )

        errorMessage?.let { msg ->
            Surface(color = PisciColors.DangerSoft, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                Text(msg, color = PisciColors.DangerRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(12.dp))
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = PisciColors.White), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Información del Ciclo", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary)
                PondDropdownField(selectedPondName, state.ponds) { selectedPondId = it }
                SpeciesDropdownField(selectedSpeciesName, state.speciesList) { selectedSpeciesId = it }
                CycleNumericFields(
                    startDate = startDate,
                    onStartDateChange = { startDate = it; errorMessage = null },
                    initialFishCount = initialFishCount,
                    onFishCountChange = { initialFishCount = it },
                    initialWeightGrams = initialWeightGrams,
                    onWeightChange = { initialWeightGrams = it },
                    initialAgeDays = initialAgeDays,
                    onAgeDaysChange = { initialAgeDays = it },
                    observations = observations,
                    onObservationsChange = { observations = it }
                )
            }
        }

        Button(
            onClick = {
                if (state.ponds.isEmpty()) {
                    errorMessage = "Debe crear primero un estanque en esta granja"
                    return@Button
                }
                if (startDate.isBlank() || !startDate.contains("-")) {
                    errorMessage = "Ingrese una fecha válida en formato YYYY-MM-DD"
                    return@Button
                }
                if (isEditing && editingCiclo != null) {
                    isSaving = true
                    scope.launch {
                        val result = productionCycleService.updateProductionCycle(
                            cycleId = editingCiclo.numericId,
                            pondId = selectedPondId,
                            speciesId = selectedSpeciesId,
                            startDate = startDate.trim(),
                            endDate = editingCiclo.endDate,
                            initialFishCount = initialFishCount.toIntOrNull(),
                            initialAverageWeightGrams = initialWeightGrams.toDoubleOrNull(),
                            initialAgeDays = initialAgeDays.toIntOrNull(),
                            observations = observations.ifBlank { null }
                        )
                        isSaving = false
                        result.fold(
                            onSuccess = { viewModel.emitEvent(DatabaseEvent.LoadData); onCancel() },
                            onFailure = { errorMessage = it.message ?: "No se pudo actualizar el ciclo" }
                        )
                    }
                } else {
                    viewModel.emitEvent(
                        DatabaseEvent.CreateProductionCycle(
                            pondId = selectedPondId,
                            speciesId = selectedSpeciesId,
                            startDate = startDate.trim(),
                            initialFishCount = initialFishCount.toIntOrNull(),
                            initialAverageWeightGrams = initialWeightGrams.toDoubleOrNull(),
                            initialAgeDays = initialAgeDays.toIntOrNull(),
                            observations = observations.ifBlank { null }
                        )
                    )
                }
            },
            enabled = !isSaving,
            colors = ButtonDefaults.buttonColors(containerColor = PisciColors.BrandBlue),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(
                text = when {
                    isSaving -> "Guardando cambios…"
                    isEditing -> "Guardar cambios"
                    else -> "Guardar Ciclo Productivo"
                },
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = PisciColors.White
            )
        }
    }
}

@Composable
private fun CycleFormHeader(title: String, onCancel: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = PisciColors.White), shape = RoundedCornerShape(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onCancel) {
                Text("← Volver", color = PisciColors.BrandBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary)
            Spacer(modifier = Modifier.width(32.dp))
        }
    }
}
