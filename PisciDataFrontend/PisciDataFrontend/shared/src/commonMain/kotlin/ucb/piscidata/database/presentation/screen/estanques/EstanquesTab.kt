package ucb.piscidata.database.presentation.screen.estanques

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.database.domain.model.Pond
import ucb.piscidata.database.presentation.viewmodel.DatabaseEvent
import ucb.piscidata.database.presentation.viewmodel.DatabaseState
import ucb.piscidata.database.presentation.viewmodel.DatabaseViewModel
import ucb.piscidata.ui.components.ConfirmDeleteDialog
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun EstanquesTab(
    state: DatabaseState,
    viewModel: DatabaseViewModel? = null
) {
    var editingPond by remember { mutableStateOf<Pond?>(null) }
    var pondToDelete by remember { mutableStateOf<Pond?>(null) }
    var historyPond by remember { mutableStateOf<Pond?>(null) }

    val filteredPonds = state.ponds.filter {
        state.searchQuery.isBlank() ||
            it.code.contains(state.searchQuery, ignoreCase = true) ||
            it.nombre.contains(state.searchQuery, ignoreCase = true)
    }

    if (filteredPonds.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Sin estanques encontrados", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary)
                Text("Usa «+ Estanque» para registrar infraestructura.", fontSize = 12.sp, color = PisciColors.SlateMuted)
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(filteredPonds, key = { it.id }) { pond ->
            val pondCycles = state.ciclos.filter {
                it.pondId == pond.id || it.estanque.contains(pond.code, ignoreCase = true)
            }
            PondCard(
                pond = pond,
                cycleCount = pondCycles.size,
                onHistoryClick = { historyPond = pond },
                onEditClick = { editingPond = pond },
                onDeleteClick = { pondToDelete = pond }
            )
        }
    }

    historyPond?.let { pond ->
        val pondCycles = state.ciclos.filter {
            it.pondId == pond.id || it.estanque.contains(pond.code, ignoreCase = true)
        }
        PondHistoryDialog(
            pond = pond,
            cycles = pondCycles,
            onDismiss = { historyPond = null }
        )
    }

    editingPond?.let { pond ->
        EditPondDialog(
            pond = pond,
            onSubmitEvent = { viewModel?.emitEvent(it) },
            onDismiss = { editingPond = null }
        )
    }

    pondToDelete?.let { target ->
        ConfirmDeleteDialog(
            title = "Eliminar estanque",
            message = "¿Seguro que deseas eliminar el estanque ${target.code} (${target.nombre})? Esta acción es irreversible.",
            onConfirm = {
                viewModel?.emitEvent(DatabaseEvent.DeletePond(target.id))
                pondToDelete = null
            },
            onDismiss = { pondToDelete = null }
        )
    }
}
