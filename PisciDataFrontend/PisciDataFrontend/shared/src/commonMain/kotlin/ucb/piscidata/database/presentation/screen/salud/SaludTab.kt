package ucb.piscidata.database.presentation.screen.salud

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import ucb.piscidata.database.data.dto.HealthTreatmentDto
import ucb.piscidata.database.presentation.viewmodel.DatabaseState
import ucb.piscidata.database.presentation.viewmodel.HealthTreatmentViewModel
import ucb.piscidata.ui.components.ConfirmDeleteDialog
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun SaludTab(
    dbState: DatabaseState,
    healthViewModel: HealthTreatmentViewModel = koinViewModel()
) {
    val state by healthViewModel.state.collectAsState()
    var showForm by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<HealthTreatmentDto?>(null) }
    var deletingRecord by remember { mutableStateOf<HealthTreatmentDto?>(null) }

    val filtered = state.records.filter { record ->
        val matchesStatus = state.statusFilter == null || record.status.equals(state.statusFilter, ignoreCase = true)
        val matchesSearch = dbState.searchQuery.isBlank() ||
            record.problemTitle.contains(dbState.searchQuery, ignoreCase = true) ||
            record.symptoms.contains(dbState.searchQuery, ignoreCase = true) ||
            (record.medication?.contains(dbState.searchQuery, ignoreCase = true) == true)
        matchesStatus && matchesSearch
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(null to "Todos", "En tratamiento" to "Activos", "Resuelto" to "Resueltos")
                        .forEach { (filterVal, label) ->
                            val active = state.statusFilter == filterVal
                            Surface(
                                onClick = { healthViewModel.setFilter(filterVal) },
                                color = if (active) PisciColors.InfoSoft else PisciColors.White,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, if (active) PisciColors.BrandBlue else PisciColors.BorderHairline)
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) PisciColors.BrandBlue else PisciColors.SlateSecondary
                                )
                            }
                        }
                }
                Button(
                    onClick = { editingRecord = null; showForm = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PisciColors.BrandBlue),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("+ Registrar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        state.error?.let { err ->
            item {
                Surface(
                    color = PisciColors.DangerSoft,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PisciColors.DangerBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(err, modifier = Modifier.padding(12.dp), fontSize = 12.sp, color = PisciColors.DangerRed)
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Sin registros sanitarios", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary)
                        Text("Registra problemas, síntomas y tratamientos con «+ Registrar».", fontSize = 12.sp, color = PisciColors.SlateMuted)
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { record ->
                HealthTreatmentCard(
                    record = record,
                    onEditClick = { editingRecord = record; showForm = true },
                    onDeleteClick = { deletingRecord = record }
                )
            }
        }
    }

    if (showForm) {
        HealthTreatmentFormDialog(
            cycles = dbState.ciclos,
            editing = editingRecord,
            onCreate = { healthViewModel.createRecord(it) },
            onUpdate = { id, req -> healthViewModel.updateRecord(id, req) },
            onDismiss = { showForm = false; editingRecord = null }
        )
    }

    deletingRecord?.let { target ->
        ConfirmDeleteDialog(
            title = "Eliminar registro sanitario",
            message = "¿Seguro que deseas eliminar «${target.problemTitle}»?",
            onConfirm = {
                healthViewModel.deleteRecord(target.id)
                deletingRecord = null
            },
            onDismiss = { deletingRecord = null }
        )
    }
}

