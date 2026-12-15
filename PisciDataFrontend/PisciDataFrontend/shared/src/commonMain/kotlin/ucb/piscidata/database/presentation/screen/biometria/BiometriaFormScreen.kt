package ucb.piscidata.database.presentation.screen.biometria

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
import ucb.piscidata.database.data.dto.CreateBiometricRequestDto
import ucb.piscidata.database.data.dto.CreateBiometricSampleInputDto
import ucb.piscidata.database.data.service.BiometricService
import ucb.piscidata.database.domain.model.BiometricCycleContext
import ucb.piscidata.database.domain.model.CicloRecord
import ucb.piscidata.database.domain.model.FeedingByWeightRule
import ucb.piscidata.database.presentation.screen.components.InfoRow
import kotlin.math.pow
import kotlin.math.roundToLong

private data class DraftBiometricSample(
    val bucketWaterWeightKg: Double,
    val bucketWithFishWeightKg: Double,
    val fishCount: Int
) {
    val totalFishWeightKg: Double get() = (bucketWithFishWeightKg - bucketWaterWeightKg).coerceAtLeast(0.0)
    val averageWeightGrams: Double get() = if (fishCount > 0) (totalFishWeightKg * 1000.0) / fishCount else 0.0
}

@Composable
fun BiometriaFormScreen(
    ciclo: CicloRecord,
    biometricService: BiometricService = koinInject(),
    onSaved: () -> Unit,
    onCancel: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var context by remember { mutableStateOf<BiometricCycleContext?>(null) }
    var isLoadingContext by remember { mutableStateOf(true) }
    var contextError by remember { mutableStateOf<String?>(null) }

    // Sample draft inputs
    var bucketWaterText by remember { mutableStateOf("") }
    var bucketWithFishText by remember { mutableStateOf("") }
    var fishCountText by remember { mutableStateOf("") }
    var editingSampleIndex by remember { mutableStateOf<Int?>(null) }
    var sampleInputError by remember { mutableStateOf<String?>(null) }

    // List of samples to submit with the biometry
    var draftSamples by remember { mutableStateOf<List<DraftBiometricSample>>(emptyList()) }

    // Biometric record fields
    var measurementDate by remember { mutableStateOf(ucb.piscidata.util.DateTimeUtil.todayIsoDate()) }
    var healthStatus by remember { mutableStateOf("Saludable") }
    var observations by remember { mutableStateOf("") }

    var isSaving by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(ciclo.numericId) {
        isLoadingContext = true
        contextError = null
        biometricService.getCycleContext(ciclo.numericId).fold(
            onSuccess = {
                context = it
                isLoadingContext = false
            },
            onFailure = { err ->
                contextError = err.message ?: "No se pudo cargar el contexto del ciclo."
                isLoadingContext = false
            }
        )
    }

    // Live calculations from draftSamples
    val totalSampleFishWeightKg = draftSamples.sumOf { it.totalFishWeightKg }
    val totalSampleFishCount = draftSamples.sumOf { it.fishCount }
    val calculatedAvgWeightGrams = if (totalSampleFishCount > 0) {
        (totalSampleFishWeightKg * 1000.0) / totalSampleFishCount
    } else 0.0

    val currentFishCount = context?.currentFishCount ?: 0
    val calculatedBiomassKg = if (calculatedAvgWeightGrams > 0.0) {
        (currentFishCount * calculatedAvgWeightGrams) / 1000.0
    } else 0.0

    val matchedRule: FeedingByWeightRule? = remember(calculatedAvgWeightGrams, context) {
        val rules = context?.feedingRules.orEmpty()
        if (rules.isEmpty() || calculatedAvgWeightGrams <= 0.0) return@remember null
        val exact = rules
            .filter { it.minimumWeightGrams <= calculatedAvgWeightGrams && it.maximumWeightGrams >= calculatedAvgWeightGrams }
            .minByOrNull { it.maximumWeightGrams - it.minimumWeightGrams }
        if (exact != null) return@remember exact
        val maxWeight = rules.maxOf { it.maximumWeightGrams }
        if (calculatedAvgWeightGrams >= maxWeight) {
            rules.maxByOrNull { it.maximumWeightGrams }
        } else {
            rules.minByOrNull { it.minimumWeightGrams }
        }
    }

    val calculatedFeedKg = if (matchedRule != null && calculatedBiomassKg > 0.0) {
        calculatedBiomassKg * (matchedRule.feedingRatePercentage / 100.0)
    } else 0.0

    fun addOrUpdateSample() {
        val water = bucketWaterText.replace(",", ".").toDoubleOrNull()
        val withFish = bucketWithFishText.replace(",", ".").toDoubleOrNull()
        val count = fishCountText.toIntOrNull()

        if (water == null || water < 0.0) {
            sampleInputError = "Ingresa un peso válido para el balde con agua (>= 0)."
            return
        }
        if (withFish == null || withFish <= water) {
            sampleInputError = "El peso del balde con peces debe ser mayor al peso solo con agua."
            return
        }
        if (count == null || count <= 0) {
            sampleInputError = "Ingresa una cantidad válida de peces (> 0)."
            return
        }

        val sample = DraftBiometricSample(
            bucketWaterWeightKg = water,
            bucketWithFishWeightKg = withFish,
            fishCount = count
        )

        val editIdx = editingSampleIndex
        draftSamples = if (editIdx != null && editIdx in draftSamples.indices) {
            draftSamples.toMutableList().apply { this[editIdx] = sample }
        } else {
            draftSamples + sample
        }

        editingSampleIndex = null
        bucketWaterText = ""
        bucketWithFishText = ""
        fishCountText = ""
        sampleInputError = null
        submitError = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F8FA))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onCancel, contentPadding = PaddingValues(0.dp)) {
                Text("← Cancelar", color = Color(0xFF1577C8), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
            Text(
                text = "Nueva Biometría",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0B2B3B)
            )
            Spacer(modifier = Modifier.width(64.dp))
        }

        // Cycle context summary card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${ciclo.id} • ${ciclo.estanque}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1577C8)
                )
                Text(
                    text = "Especie: ${ciclo.especie}",
                    fontSize = 12.sp,
                    color = Color(0xFF5A7584)
                )
                if (isLoadingContext) {
                    Text("Cargando datos de población y tabla de alimentación...", fontSize = 11.sp, color = Color(0xFF6B818B))
                } else if (contextError != null) {
                    Text(contextError!!, fontSize = 11.sp, color = Color(0xFFD93025))
                } else if (context != null) {
                    val ctx = context!!
                    InfoRow("Peces actuales en estanque", "${ctx.currentFishCount} peces")
                    Text(
                        text = "Inicial: ${ctx.initialFishCount}  |  Mortalidad: -${ctx.deadFishCount}  |  Cosecha: -${ctx.harvestedFishCount}",
                        fontSize = 11.sp,
                        color = Color(0xFF6B818B)
                    )
                }
            }
        }

        // Step 1: Biometric Samples Input
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (editingSampleIndex != null) {
                        "1. Editando Muestra #${editingSampleIndex!! + 1}"
                    } else {
                        "1. Registrar Muestras Biométricas"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B2B3B)
                )
                Text(
                    text = "Pesa el balde con agua y peces, luego retira los peces y pesa el balde solo con agua, e ingresa la cantidad de peces contados.",
                    fontSize = 11.sp,
                    color = Color(0xFF6B818B)
                )

                OutlinedTextField(
                    value = bucketWithFishText,
                    onValueChange = { bucketWithFishText = it; sampleInputError = null },
                    label = { Text("Peso balde con peces (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = bucketWaterText,
                    onValueChange = { bucketWaterText = it; sampleInputError = null },
                    label = { Text("Peso balde solo con agua (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = fishCountText,
                    onValueChange = { fishCountText = it.filter { ch -> ch.isDigit() }; sampleInputError = null },
                    label = { Text("Cantidad de peces en la muestra") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Live preview of current sample input
                val previewWater = bucketWaterText.replace(",", ".").toDoubleOrNull()
                val previewWithFish = bucketWithFishText.replace(",", ".").toDoubleOrNull()
                val previewCount = fishCountText.toIntOrNull()
                if (previewWater != null && previewWithFish != null && previewWithFish > previewWater && previewCount != null && previewCount > 0) {
                    val netKg = previewWithFish - previewWater
                    val avgG = (netKg * 1000.0) / previewCount
                    Surface(color = Color(0xFFEAF3FC), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Vista previa: Peso neto ${formatNum(netKg, 3)} kg • Promedio ${formatNum(avgG, 2)} g/pez",
                            modifier = Modifier.padding(10.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1577C8)
                        )
                    }
                }

                if (sampleInputError != null) {
                    Text(sampleInputError!!, fontSize = 12.sp, color = Color(0xFFD93025))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (editingSampleIndex != null) {
                        OutlinedButton(
                            onClick = {
                                editingSampleIndex = null
                                bucketWaterText = ""
                                bucketWithFishText = ""
                                fishCountText = ""
                                sampleInputError = null
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancelar edición")
                        }
                    }
                    Button(
                        onClick = { addOrUpdateSample() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1577C8)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (editingSampleIndex != null) "Guardar cambios" else "+ Agregar muestra",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Added samples list (editable/removable before submitting)
                if (draftSamples.isNotEmpty()) {
                    HorizontalDivider(color = Color(0xFFE6EEF2))
                    Text(
                        text = "Muestras agregadas (${draftSamples.size})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0B2B3B)
                    )
                    draftSamples.forEachIndexed { index, sample ->
                        Surface(
                            color = Color(0xFFF5F8FA),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Muestra #${index + 1}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0B2B3B)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(
                                            onClick = {
                                                editingSampleIndex = index
                                                bucketWaterText = sample.bucketWaterWeightKg.toString()
                                                bucketWithFishText = sample.bucketWithFishWeightKg.toString()
                                                fishCountText = sample.fishCount.toString()
                                                sampleInputError = null
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("Editar", fontSize = 12.sp, color = Color(0xFF1577C8))
                                        }
                                        TextButton(
                                            onClick = {
                                                draftSamples = draftSamples.toMutableList().apply { removeAt(index) }
                                                if (editingSampleIndex == index) {
                                                    editingSampleIndex = null
                                                    bucketWaterText = ""
                                                    bucketWithFishText = ""
                                                    fishCountText = ""
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("Eliminar", fontSize = 12.sp, color = Color(0xFFD93025))
                                        }
                                    }
                                }
                                InfoRow("Balde con peces / agua", "${formatNum(sample.bucketWithFishWeightKg, 3)} kg / ${formatNum(sample.bucketWaterWeightKg, 3)} kg")
                                InfoRow("Peces contados", "${sample.fishCount}")
                                InfoRow("Peso neto / Promedio", "${formatNum(sample.totalFishWeightKg, 3)} kg  •  ${formatNum(sample.averageWeightGrams, 2)} g")
                            }
                        }
                    }
                }
            }
        }

        // Step 2: Calculated Results Summary
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "2. Resumen Calculado de la Biometría",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B2B3B)
                )
                InfoRow("Peso promedio calculado", "${formatNum(calculatedAvgWeightGrams, 2)} g")
                InfoRow("Biomasa estimada", "${formatNum(calculatedBiomassKg, 3)} kg")
                InfoRow("Alimento diario calculado", "${formatNum(calculatedFeedKg, 3)} kg/día")
                if (matchedRule != null) {
                    Text(
                        text = "Tabla por peso: ${formatNum(matchedRule.feedingRatePercentage, 2)}% de biomasa (${matchedRule.feedPhase ?: "Fase estándar"})",
                        fontSize = 11.sp,
                        color = Color(0xFF19A974)
                    )
                } else if (draftSamples.isNotEmpty() && !isLoadingContext) {
                    Text(
                        text = "Sin regla de alimentación por peso para esta especie/peso (alimento calculado = 0 kg).",
                        fontSize = 11.sp,
                        color = Color(0xFF6B818B)
                    )
                }
            }
        }

        // Step 3: Biometric Record Details
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "3. Datos del Registro Biométrico",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B2B3B)
                )

                OutlinedTextField(
                    value = measurementDate,
                    onValueChange = { measurementDate = it },
                    label = { Text("Fecha de medición (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Estado de salud", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF5A7584))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Saludable", "En observación", "Alerta").forEach { option ->
                        FilterChip(
                            selected = healthStatus == option,
                            onClick = { healthStatus = option },
                            label = { Text(option, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = healthStatus,
                    onValueChange = { healthStatus = it },
                    label = { Text("Estado de salud (personalizable)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = observations,
                    onValueChange = { observations = it },
                    label = { Text("Observaciones (opcional)") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (submitError != null) {
            Text(submitError!!, fontSize = 12.sp, color = Color(0xFFD93025))
        }

        Button(
            onClick = {
                if (draftSamples.isEmpty()) {
                    submitError = "Debes agregar al menos una muestra biométrica antes de guardar."
                    return@Button
                }
                if (measurementDate.isBlank()) {
                    submitError = "La fecha de medición es obligatoria (YYYY-MM-DD)."
                    return@Button
                }
                isSaving = true
                submitError = null
                coroutineScope.launch {
                    val request = CreateBiometricRequestDto(
                        productionCycleId = ciclo.numericId,
                        measurementDate = measurementDate.trim(),
                        averageWeightGrams = calculatedAvgWeightGrams,
                        biomassKg = calculatedBiomassKg,
                        calculatedFeedKg = calculatedFeedKg,
                        healthStatus = healthStatus.trim().ifBlank { null },
                        observations = observations.trim().ifBlank { null },
                        samples = draftSamples.map {
                            CreateBiometricSampleInputDto(
                                bucketWaterWeightKg = it.bucketWaterWeightKg,
                                bucketWithFishWeightKg = it.bucketWithFishWeightKg,
                                fishCount = it.fishCount
                            )
                        }
                    )
                    biometricService.createBiometric(request).fold(
                        onSuccess = {
                            isSaving = false
                            onSaved()
                        },
                        onFailure = { err ->
                            isSaving = false
                            submitError = err.message ?: "Error al guardar la biometría."
                        }
                    )
                }
            },
            enabled = !isSaving && !isLoadingContext,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF19A974)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (isSaving) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text("Guardar Biometría", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

internal fun formatNum(value: Double, decimals: Int): String {
    val factor = 10.0.pow(decimals)
    val rounded = (value * factor).roundToLong() / factor
    val text = rounded.toString()
    val dotIndex = text.indexOf('.')
    if (decimals <= 0) return if (dotIndex >= 0) text.substring(0, dotIndex) else text
    if (dotIndex < 0) return "$text.${"0".repeat(decimals)}"
    val currentDecimals = text.length - dotIndex - 1
    return if (currentDecimals < decimals) {
        text + "0".repeat(decimals - currentDecimals)
    } else {
        text.substring(0, dotIndex + 1 + decimals)
    }
}
