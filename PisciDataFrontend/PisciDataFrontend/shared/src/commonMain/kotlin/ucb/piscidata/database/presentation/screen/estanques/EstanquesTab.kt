package ucb.piscidata.database.presentation.screen.estanques

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import ucb.piscidata.database.data.service.PondService
import ucb.piscidata.database.domain.model.Pond
import ucb.piscidata.database.presentation.viewmodel.DatabaseEvent
import ucb.piscidata.database.presentation.viewmodel.DatabaseState
import ucb.piscidata.database.presentation.viewmodel.DatabaseViewModel
import ucb.piscidata.ui.components.EditIcon

@Composable
fun EstanquesTab(
    state: DatabaseState,
    viewModel: DatabaseViewModel? = null,
    pondService: PondService = koinInject()
) {
    val scope = rememberCoroutineScope()
    var editingPond by remember { mutableStateOf<Pond?>(null) }
    var editCode by remember { mutableStateOf("") }
    var editName by remember { mutableStateOf("") }
    var editArea by remember { mutableStateOf("") }
    var editDepth by remember { mutableStateOf("") }
    var editError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    val filtered = state.ponds.filter {
        state.searchQuery.isBlank() ||
            it.code.contains(state.searchQuery, true) ||
            it.nombre.contains(state.searchQuery, true)
    }

    if (filtered.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Sin estanques encontrados",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B2B3B)
                )
                Text(
                    text = "Usa «+ Estanque» para registrar infraestructura.",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(filtered, key = { it.id }) { pond ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFE5ECF2))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color(0xFFEFF6FF),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = pond.code,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1577C8)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = pond.nombre,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0B2B3B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val shapeLabel = pond.forma.name.lowercase().replaceFirstChar { it.uppercase() }
                                Text(
                                    text = "$shapeLabel · ${pond.area} m² · Prof. ${pond.profundidad} m",
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }

                        val active = pond.cicloActivo != null
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (active) Color(0xFFECFDF5) else Color(0xFFF1F5F9),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = if (active) "Con ciclo" else "Disponible",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color(0xFF059669) else Color(0xFF64748B)
                                )
                            }
                            Surface(
                                onClick = {
                                    editingPond = pond
                                    editCode = pond.code
                                    editName = pond.nombre
                                    editArea = pond.area.toString()
                                    editDepth = pond.profundidad.toString()
                                    editError = null
                                },
                                color = Color(0xFFF4F7FA),
                                shape = CircleShape,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    EditIcon(Color(0xFF475569), modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }

                    // Franja limpia de parámetros de agua
                    Surface(
                        color = Color(0xFFF8FAFC),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFEDF2F7)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            WaterMetricCell("OXÍGENO", "${pond.oxigeno} mg/L", Modifier.weight(1f))
                            WaterMetricCell("NIVEL pH", "${pond.ph}", Modifier.weight(1f))
                            WaterMetricCell("TEMP.", "${pond.temperatura} °C", Modifier.weight(1f))
                            if (pond.transparenciaCm != null) {
                                WaterMetricCell("TRANSP.", "${pond.transparenciaCm} cm", Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingPond != null) {
        val target = editingPond!!
        AlertDialog(
            onDismissRequest = { if (!isSaving) editingPond = null },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Editar estanque ${target.code}", fontWeight = FontWeight.ExtraBold, color = Color(0xFF0B2B3B)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editCode,
                        onValueChange = { editCode = it; editError = null },
                        label = { Text("Código *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it; editError = null },
                        label = { Text("Nombre") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editArea,
                            onValueChange = { editArea = it },
                            label = { Text("Área (m²)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editDepth,
                            onValueChange = { editDepth = it },
                            label = { Text("Prof. (m)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (editError != null) {
                        Text(editError!!, color = Color(0xFFDC2626), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editCode.isBlank()) {
                            editError = "El código es obligatorio"
                            return@Button
                        }
                        isSaving = true
                        scope.launch {
                            val res = pondService.updatePond(
                                id = target.id,
                                code = editCode.trim(),
                                name = editName.trim().ifBlank { null },
                                shape = target.forma.name,
                                depth = editDepth.toDoubleOrNull(),
                                area = editArea.toDoubleOrNull()
                            )
                            isSaving = false
                            res.fold(
                                onSuccess = {
                                    editingPond = null
                                    viewModel?.emitEvent(DatabaseEvent.LoadData)
                                },
                                onFailure = { err -> editError = err.message ?: "No se pudo actualizar" }
                            )
                        }
                    },
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1577C8)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (isSaving) "Guardando…" else "Guardar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { if (!isSaving) editingPond = null }) {
                    Text("Cancelar", color = Color(0xFF64748B))
                }
            }
        )
    }
}

@Composable
private fun WaterMetricCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF94A3B8),
            letterSpacing = 0.4.sp
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0B2B3B)
        )
    }
}
