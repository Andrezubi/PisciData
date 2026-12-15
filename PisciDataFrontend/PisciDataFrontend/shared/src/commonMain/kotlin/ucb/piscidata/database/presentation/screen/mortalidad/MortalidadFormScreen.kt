package ucb.piscidata.database.presentation.screen.mortalidad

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
import ucb.piscidata.database.data.dto.CreateMortalityRequestDto
import ucb.piscidata.database.data.service.MortalityService
import ucb.piscidata.database.data.service.ProductionCycleService
import ucb.piscidata.database.domain.model.BadgeVariant
import ucb.piscidata.database.domain.model.CicloRecord

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MortalidadFormScreen(
    farmId: Int,
    initialCycle: CicloRecord? = null,
    mortalityService: MortalityService = koinInject(),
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

    var mortalityDate by remember { mutableStateOf(ucb.piscidata.util.DateTimeUtil.todayIsoDate()) }
    var deadFishCountStr by remember { mutableStateOf("") }
    var cause by remember { mutableStateOf("") }
    var observedSigns by remember { mutableStateOf("") }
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
                    text = "Registrar Mortalidad",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B2B3B)
                )
                Text(
                    text = "Ingrese los detalles de la pérdida registrada",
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
                        text = "Para registrar mortalidad, primero debe crear un ciclo productivo en la sección 'Ciclos productivos'.",
                        color = Color(0xFF6B818B),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        } else {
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

                    // Date & Dead Fish Count
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Fecha (YYYY-MM-DD) *", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B2B3B))
                            OutlinedTextField(
                                value = mortalityDate,
                                onValueChange = { mortalityDate = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Peces muertos *", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B2B3B))
                            OutlinedTextField(
                                value = deadFishCountStr,
                                onValueChange = { deadFishCountStr = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                placeholder = { Text("Ej. 5") }
                            )
                        }
                    }

                    // Cause & Observed Signs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Causa probable", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B2B3B))
                            OutlinedTextField(
                                value = cause,
                                onValueChange = { cause = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true,
                                placeholder = { Text("Ej. Calidad de agua, estrés...") }
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Signos observados", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B2B3B))
                            OutlinedTextField(
                                value = observedSigns,
                                onValueChange = { observedSigns = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true,
                                placeholder = { Text("Ej. Letargo, manchas...") }
                            )
                        }
                    }

                    // Observations
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Observaciones", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B2B3B))
                        OutlinedTextField(
                            value = observations,
                            onValueChange = { observations = it },
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            shape = RoundedCornerShape(10.dp),
                            placeholder = { Text("Detalles adicionales sobre el evento de mortalidad...") }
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
                    val deadCount = deadFishCountStr.trim().toIntOrNull()
                    if (deadCount == null || deadCount <= 0) {
                        errorMessage = "La cantidad de peces muertos debe ser un número válido mayor a 0."
                        return@Button
                    }
                    isLoadingSave = true
                    errorMessage = null
                    coroutineScope.launch {
                        val req = CreateMortalityRequestDto(
                            productionCycleId = cycle.numericId,
                            mortalityDate = mortalityDate.trim(),
                            deadFishCount = deadCount,
                            cause = cause.ifBlank { null },
                            observedSigns = observedSigns.ifBlank { null },
                            observations = observations.ifBlank { null }
                        )
                        mortalityService.createMortality(req).fold(
                            onSuccess = {
                                isLoadingSave = false
                                onSaved()
                            },
                            onFailure = { e ->
                                isLoadingSave = false
                                errorMessage = e.message ?: "Error al registrar la mortalidad en el servidor"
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
                    Text("Guardar Mortalidad", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
