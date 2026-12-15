package ucb.piscidata.database.presentation.screen.cosecha

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import ucb.piscidata.database.data.dto.CreateHarvestRequestDto
import ucb.piscidata.database.data.service.HarvestService
import ucb.piscidata.database.data.service.ProductionCycleService
import ucb.piscidata.database.domain.model.BadgeVariant
import ucb.piscidata.database.domain.model.CicloRecord

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CosechaFormScreen(
    farmId: Int,
    initialCycle: CicloRecord? = null,
    harvestService: HarvestService = koinInject(),
    productionCycleService: ProductionCycleService = koinInject(),
    onSaved: () -> Unit,
    onCancel: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var cycles by remember { mutableStateOf<List<CicloRecord>>(emptyList()) }
    var selectedCycle by remember {
        mutableStateOf<CicloRecord?>(initialCycle?.takeIf { it.status == BadgeVariant.ACTIVO })
    }
    var expandedCycleDropdown by remember { mutableStateOf(false) }

    var harvestDate by remember { mutableStateOf(ucb.piscidata.util.DateTimeUtil.todayIsoDate()) }
    var fishCountStr by remember { mutableStateOf("") }
    var totalWeightKgStr by remember { mutableStateOf("") }
    var averageWeightGramsStr by remember { mutableStateOf("") }
    var harvestType by remember { mutableStateOf("Total") }
    var observations by remember { mutableStateOf("") }

    var isLoadingCycles by remember { mutableStateOf(true) }
    var isLoadingSave by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(farmId) {
        isLoadingCycles = true
        productionCycleService.getCiclos(farmId).fold(
            onSuccess = { list ->
                val activeCycles = list.filter { it.status == BadgeVariant.ACTIVO }
                cycles = activeCycles
                if (selectedCycle == null || activeCycles.none { it.numericId == selectedCycle?.numericId }) {
                    selectedCycle = activeCycles.firstOrNull()
                }
                isLoadingCycles = false
            },
            onFailure = {
                cycles = emptyList()
                isLoadingCycles = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F8FA))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Registrar Cosecha",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B2B3B)
                )
                Text(
                    text = "Ingrese los datos detallados de la cosecha",
                    fontSize = 12.sp,
                    color = Color(0xFF6B818B)
                )
            }
            TextButton(onClick = onCancel) {
                Text("Cancelar", color = Color(0xFF1577C8), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }

        if (errorMessage != null) {
            Surface(
                color = Color(0xFFFDE8E8),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage!!,
                    color = Color(0xFFD32F2F),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        if (isLoadingCycles) {
            Box(
                modifier = Modifier.fillMaxWidth().height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF1577C8))
            }
        } else if (cycles.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No hay ciclos productivos disponibles",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0B2B3B),
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Para registrar una cosecha, primero debe crear un ciclo productivo en la sección 'Ciclos productivos'.",
                        color = Color(0xFF6B818B),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        } else {
            // Form Container Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Cycle Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Ciclo productivo / Estanque *", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B2B3B))
                        ExposedDropdownMenuBox(
                            expanded = expandedCycleDropdown,
                            onExpandedChange = { expandedCycleDropdown = !expandedCycleDropdown }
                        ) {
                            OutlinedTextField(
                                value = selectedCycle?.let { "${it.id} • ${it.estanque} (${it.especie})" } ?: "Seleccionar ciclo",
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                                shape = RoundedCornerShape(10.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = expandedCycleDropdown,
                                onDismissRequest = { expandedCycleDropdown = false }
                            ) {
                                cycles.forEach { cycle ->
                                    DropdownMenuItem(
                                        text = { Text("${cycle.id} • ${cycle.estanque} (${cycle.especie})", fontSize = 13.sp) },
                                        onClick = {
                                            selectedCycle = cycle
                                            expandedCycleDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Harvest Date & Harvest Type
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Fecha (YYYY-MM-DD) *", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B2B3B))
                            OutlinedTextField(
                                value = harvestDate,
                                onValueChange = { harvestDate = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Tipo de cosecha", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B2B3B))
                            OutlinedTextField(
                                value = harvestType,
                                onValueChange = { harvestType = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true,
                                placeholder = { Text("Ej. Total / Parcial") }
                            )
                        }
                    }

                    // Fish Count & Total Weight
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Cantidad de peces *", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B2B3B))
                            OutlinedTextField(
                                value = fishCountStr,
                                onValueChange = { fishCountStr = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                placeholder = { Text("Ej. 1200") }
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Peso total (kg)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B2B3B))
                            OutlinedTextField(
                                value = totalWeightKgStr,
                                onValueChange = { totalWeightKgStr = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                placeholder = { Text("Ej. 450.5") }
                            )
                        }
                    }

                    // Average Weight (grams)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Peso promedio por pez (g)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B2B3B))
                        OutlinedTextField(
                            value = averageWeightGramsStr,
                            onValueChange = { averageWeightGramsStr = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            placeholder = { Text("Ej. 375 (Opcional)") }
                        )
                    }

                    // Observations
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Observaciones", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B2B3B))
                        OutlinedTextField(
                            value = observations,
                            onValueChange = { observations = it },
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            shape = RoundedCornerShape(10.dp),
                            placeholder = { Text("Comentarios sobre la cosecha, destino, calidad...") }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Save Button
            Button(
                onClick = {
                    val cycle = selectedCycle
                    if (cycle == null) {
                        errorMessage = "Debe seleccionar un ciclo productivo."
                        return@Button
                    }
                    val fishCount = fishCountStr.trim().toIntOrNull()
                    if (fishCount == null || fishCount <= 0) {
                        errorMessage = "La cantidad de peces debe ser un número válido mayor a 0."
                        return@Button
                    }
                    isLoadingSave = true
                    errorMessage = null
                    coroutineScope.launch {
                        val totalW = totalWeightKgStr.trim().replace(',', '.').toDoubleOrNull()
                        val avgW = averageWeightGramsStr.trim().replace(',', '.').toDoubleOrNull()
                        
                        val req = CreateHarvestRequestDto(
                            productionCycleId = cycle.numericId,
                            harvestDate = harvestDate.trim(),
                            fishCount = fishCount,
                            totalWeightKg = totalW,
                            averageWeightGrams = avgW,
                            harvestType = harvestType.ifBlank { null },
                            observations = observations.ifBlank { null }
                        )
                        harvestService.createHarvest(req).fold(
                            onSuccess = {
                                isLoadingSave = false
                                onSaved()
                            },
                            onFailure = { e ->
                                isLoadingSave = false
                                errorMessage = e.message ?: "Error al registrar la cosecha en el servidor"
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1577C8)),
                shape = RoundedCornerShape(10.dp),
                enabled = !isLoadingSave
            ) {
                if (isLoadingSave) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Guardar Cosecha", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
