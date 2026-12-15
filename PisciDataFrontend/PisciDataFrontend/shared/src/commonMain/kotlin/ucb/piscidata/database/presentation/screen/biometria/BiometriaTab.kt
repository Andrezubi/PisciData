package ucb.piscidata.database.presentation.screen.biometria

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import ucb.piscidata.database.data.service.BiometricService
import ucb.piscidata.database.domain.model.BadgeVariant
import ucb.piscidata.database.domain.model.BiometricRecord
import ucb.piscidata.database.domain.model.CicloRecord
import ucb.piscidata.database.presentation.screen.components.InfoRow
import ucb.piscidata.database.presentation.viewmodel.DatabaseState
import ucb.piscidata.database.presentation.viewmodel.DatabaseViewModel
import ucb.piscidata.ui.components.ConfirmDeleteDialog
import ucb.piscidata.ui.components.DeleteIcon

@Composable
fun BiometriaTab(
    state: DatabaseState,
    viewModel: DatabaseViewModel,
    biometricService: BiometricService = koinInject()
) {
    val coroutineScope = rememberCoroutineScope()

    var selectedCiclo by remember { mutableStateOf<CicloRecord?>(null) }
    var isCreating by remember { mutableStateOf(false) }

    var biometrics by remember { mutableStateOf<List<BiometricRecord>>(emptyList()) }
    var isLoadingBiometrics by remember { mutableStateOf(false) }
    var biometricToDelete by remember { mutableStateOf<BiometricRecord?>(null) }
    var isDeletingBiometric by remember { mutableStateOf(false) }
    var expandedBiometricIds by remember { mutableStateOf<Set<Int>>(emptySet()) }

    fun loadBiometrics(ciclo: CicloRecord) {
        isLoadingBiometrics = true
        coroutineScope.launch {
            biometricService.getBiometricsByCycle(ciclo.numericId).fold(
                onSuccess = { list ->
                    biometrics = list
                    isLoadingBiometrics = false
                },
                onFailure = {
                    biometrics = emptyList()
                    isLoadingBiometrics = false
                }
            )
        }
    }

    // 1. Creation form view
    if (isCreating && selectedCiclo != null) {
        BiometriaFormScreen(
            ciclo = selectedCiclo!!,
            biometricService = biometricService,
            onSaved = {
                isCreating = false
                loadBiometrics(selectedCiclo!!)
                viewModel.emitEvent(ucb.piscidata.database.presentation.viewmodel.DatabaseEvent.LoadData)
            },
            onCancel = {
                isCreating = false
            }
        )
        return
    }

    // 2. Biometrics history of selected cycle
    if (selectedCiclo != null) {
        val ciclo = selectedCiclo!!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F8FA))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        selectedCiclo = null
                        expandedBiometricIds = emptySet()
                    },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("← Volver a ciclos", color = Color(0xFF1577C8), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }

                if (ciclo.status == BadgeVariant.ACTIVO) {
                    Button(
                        onClick = { isCreating = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1577C8)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("+ Nueva Biometría", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            // Cycle summary banner
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${ciclo.id} • ${ciclo.estanque}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1577C8)
                        )
                        val isActivo = ciclo.status == BadgeVariant.ACTIVO
                        Surface(
                            color = if (isActivo) Color(0xFFE8F8F1) else Color(0xFFF0F4F7),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = ciclo.status.displayName(),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isActivo) Color(0xFF19A974) else Color(0xFF6B818B)
                            )
                        }
                    }
                    Text(
                        text = "Especie: ${ciclo.especie}  |  Peces: ${ciclo.peces}",
                        fontSize = 12.sp,
                        color = Color(0xFF5A7584)
                    )
                }
            }

            if (isLoadingBiometrics) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF1577C8))
                }
            } else if (biometrics.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No hay biometrías registradas para este ciclo.",
                        fontSize = 14.sp,
                        color = Color(0xFF6B818B)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(biometrics, key = { it.id }) { bio ->
                        val isExpanded = bio.id in expandedBiometricIds
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Fecha: ${bio.measurementDate}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0B2B3B)
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (!bio.healthStatus.isNullOrBlank()) {
                                            Surface(
                                                color = Color(0xFFEAF3FC),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Text(
                                                    text = bio.healthStatus,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF1577C8)
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = { biometricToDelete = bio },
                                            color = Color(0xFFFEF2F2),
                                            shape = CircleShape,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                DeleteIcon(Color(0xFFEF4444), modifier = Modifier.size(13.dp))
                                            }
                                        }
                                    }
                                }

                                InfoRow("Peso promedio", "${formatNum(bio.averageWeightGrams, 2)} g")
                                InfoRow("Biomasa estimada", "${formatNum(bio.biomassKg, 3)} kg")
                                InfoRow("Alimento diario calculado", "${formatNum(bio.calculatedFeedKg, 3)} kg/día")

                                if (!bio.observations.isNullOrBlank()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("Observaciones:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF6B818B))
                                        Text(bio.observations, fontSize = 11.sp, color = Color(0xFF0B2B3B))
                                    }
                                }

                                // Samples sub-menu toggle
                                HorizontalDivider(color = Color(0xFFF0F4F7))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedBiometricIds = if (isExpanded) {
                                                expandedBiometricIds - bio.id
                                            } else {
                                                expandedBiometricIds + bio.id
                                            }
                                        }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Muestras utilizadas (${bio.samples.size})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1577C8)
                                    )
                                    Text(
                                        text = if (isExpanded) "Ocultar ▲" else "Ver muestras ▼",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1577C8)
                                    )
                                }

                                if (isExpanded) {
                                    if (bio.samples.isEmpty()) {
                                        Text(
                                            text = "No se registraron muestras detalladas para esta biometría.",
                                            fontSize = 11.sp,
                                            color = Color(0xFF6B818B)
                                        )
                                    } else {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            bio.samples.forEach { sample ->
                                                Surface(
                                                    color = Color(0xFFF5F8FA),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(10.dp),
                                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                                    ) {
                                                        Text(
                                                            text = "Muestra #${sample.sampleNumber}",
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF0B2B3B)
                                                        )
                                                        InfoRow("Balde con peces", "${formatNum(sample.bucketWithFishWeightKg, 3)} kg")
                                                        InfoRow("Balde con agua", "${formatNum(sample.bucketWaterWeightKg, 3)} kg")
                                                        InfoRow("Peces contados", "${sample.fishCount}")
                                                        InfoRow("Peso neto peces", "${formatNum(sample.totalFishWeightKg, 3)} kg")
                                                        InfoRow("Peso prom. muestra", "${formatNum(sample.averageWeightGrams, 2)} g")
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
        }
        if (biometricToDelete != null) {
            val target = biometricToDelete!!
            ConfirmDeleteDialog(
                title = "Eliminar biometría",
                message = "¿Deseas eliminar la biometría del ${target.measurementDate}?",
                isDeleting = isDeletingBiometric,
                onConfirm = {
                    isDeletingBiometric = true
                    coroutineScope.launch {
                        biometricService.deleteBiometric(target.id)
                        isDeletingBiometric = false
                        biometricToDelete = null
                        loadBiometrics(ciclo)
                    }
                },
                onDismiss = { biometricToDelete = null }
            )
        }
        return
    }

    // 3. All cycles list view (active cycles first)
    val orderedCycles = state.ciclos.sortedByDescending { it.status == BadgeVariant.ACTIVO }
    val filteredCycles = orderedCycles.filter {
        state.searchQuery.isBlank() ||
                it.estanque.contains(state.searchQuery, true) ||
                it.especie.contains(state.searchQuery, true) ||
                it.id.contains(state.searchQuery, true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Selecciona un ciclo productivo para ver y gestionar sus biometrías:",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF6B818B)
        )

        if (filteredCycles.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No se encontraron ciclos productivos.",
                    fontSize = 14.sp,
                    color = Color(0xFF6B818B)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredCycles) { ciclo ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedCiclo = ciclo
                                expandedBiometricIds = emptySet()
                                loadBiometrics(ciclo)
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ciclo.id,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1577C8)
                                    )
                                    Text("•", color = Color(0xFF91A5AD), fontSize = 12.sp)
                                    Text(
                                        text = ciclo.estanque,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF0B2B3B)
                                    )
                                }

                                val isActivo = ciclo.status == BadgeVariant.ACTIVO
                                Surface(
                                    color = if (isActivo) Color(0xFFE8F8F1) else Color(0xFFF0F4F7),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = ciclo.status.displayName(),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isActivo) Color(0xFF19A974) else Color(0xFF6B818B)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                InfoRow("Especie", ciclo.especie)
                                InfoRow("Peces", ciclo.peces)
                                InfoRow("Peso prom.", ciclo.pesoActual)
                                InfoRow("Edad", "${ciclo.edadDias} d")
                            }

                            HorizontalDivider(color = Color(0xFFF0F4F7))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Ver biometrías →",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1577C8)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
