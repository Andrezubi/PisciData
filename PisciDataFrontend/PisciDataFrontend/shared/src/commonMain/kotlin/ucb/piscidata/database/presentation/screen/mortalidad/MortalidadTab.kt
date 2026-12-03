package ucb.piscidata.database.presentation.screen.mortalidad

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import ucb.piscidata.database.data.service.MortalityService
import ucb.piscidata.database.data.service.ProductionCycleService
import ucb.piscidata.database.domain.model.CicloRecord
import ucb.piscidata.database.domain.model.MortalityRecord
import ucb.piscidata.database.presentation.viewmodel.DatabaseState
import ucb.piscidata.database.presentation.viewmodel.DatabaseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MortalidadTab(
    state: DatabaseState,
    viewModel: DatabaseViewModel,
    mortalityService: MortalityService = koinInject(),
    productionCycleService: ProductionCycleService = koinInject()
) {
    val coroutineScope = rememberCoroutineScope()
    var mortalityRecords by remember { mutableStateOf<List<MortalityRecord>>(emptyList()) }
    var cycles by remember { mutableStateOf<List<CicloRecord>>(emptyList()) }
    var selectedFilterCycle by remember { mutableStateOf<CicloRecord?>(null) }
    var expandedCycleFilter by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var isCreating by remember { mutableStateOf(false) }

    fun loadData() {
        isLoading = true
        coroutineScope.launch {
            productionCycleService.getCiclos(state.selectedFarmId).fold(
                onSuccess = { list -> cycles = list },
                onFailure = { cycles = emptyList() }
            )
            mortalityService.getMortalityByFarm(state.selectedFarmId).fold(
                onSuccess = { list ->
                    mortalityRecords = list
                    isLoading = false
                },
                onFailure = {
                    mortalityRecords = emptyList()
                    isLoading = false
                }
            )
        }
    }

    LaunchedEffect(state.selectedFarmId) {
        selectedFilterCycle = null
        loadData()
    }

    if (isCreating) {
        MortalidadFormScreen(
            farmId = state.selectedFarmId,
            initialCycle = selectedFilterCycle,
            mortalityService = mortalityService,
            productionCycleService = productionCycleService,
            onSaved = {
                isCreating = false
                loadData()
            },
            onCancel = {
                isCreating = false
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F8FA))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Action Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Registros de Mortalidad",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B2B3B)
                )
                Text(
                    text = "Control y seguimiento de bajas en tus ciclos productivos",
                    fontSize = 11.sp,
                    color = Color(0xFF6B818B)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = { isCreating = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1577C8)),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    text = "+ Registrar Mortalidad",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Production Cycle Selector Filter Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Filtrar por ciclo productivo",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0B2B3B)
                )
                ExposedDropdownMenuBox(
                    expanded = expandedCycleFilter,
                    onExpandedChange = { expandedCycleFilter = !expandedCycleFilter }
                ) {
                    OutlinedTextField(
                        value = selectedFilterCycle?.let { "${it.id} • ${it.estanque} (${it.especie})" } ?: "Todos los ciclos productivos",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                        shape = RoundedCornerShape(10.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCycleFilter,
                        onDismissRequest = { expandedCycleFilter = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Todos los ciclos productivos", fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                            onClick = {
                                selectedFilterCycle = null
                                expandedCycleFilter = false
                            }
                        )
                        cycles.forEach { cycle ->
                            DropdownMenuItem(
                                text = { Text("${cycle.id} • ${cycle.estanque} (${cycle.especie})", fontSize = 13.sp) },
                                onClick = {
                                    selectedFilterCycle = cycle
                                    expandedCycleFilter = false
                                }
                            )
                        }
                    }
                }
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF1577C8))
            }
        } else {
            val cycleFiltered = if (selectedFilterCycle != null) {
                mortalityRecords.filter { it.productionCycleId == selectedFilterCycle!!.numericId }
            } else {
                mortalityRecords
            }

            val finalFiltered = cycleFiltered.filter {
                state.searchQuery.isBlank() ||
                        it.mortalityDate.contains(state.searchQuery, true) ||
                        (it.cause?.contains(state.searchQuery, true) == true) ||
                        (it.observedSigns?.contains(state.searchQuery, true) == true) ||
                        (it.observations?.contains(state.searchQuery, true) == true)
            }

            if (finalFiltered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "No hay registros de mortalidad",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0B2B3B)
                            )
                            Text(
                                text = "Presiona el botón '+ Registrar Mortalidad' superior para registrar una baja en este ciclo.",
                                fontSize = 13.sp,
                                color = Color(0xFF6B818B),
                                lineHeight = 18.sp,
                                modifier = Modifier.widthIn(max = 300.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = { isCreating = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1577C8)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text("+ Registrar Mortalidad", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(finalFiltered) { record ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Header: Date & Dead count highlight
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Bajas: ${record.deadFishCount} peces",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE05A5A)
                                    )
                                    Text(
                                        text = record.mortalityDate,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF6B818B)
                                    )
                                }

                                // Metrics Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MortalityMetricChip("Causa", record.cause?.ifBlank { null } ?: "No especificada", modifier = Modifier.weight(1f))
                                    MortalityMetricChip("Signos", record.observedSigns?.ifBlank { null } ?: "Ninguno", modifier = Modifier.weight(1f))
                                }

                                // Observations if present
                                if (!record.observations.isNullOrBlank()) {
                                    Surface(
                                        color = Color(0xFFF5F8FA),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("Observaciones:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B818B))
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(record.observations, fontSize = 12.sp, color = Color(0xFF0B2B3B), lineHeight = 16.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MortalityMetricChip(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = Color(0xFFF0F4F7),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF6B818B))
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0B2B3B))
        }
    }
}
