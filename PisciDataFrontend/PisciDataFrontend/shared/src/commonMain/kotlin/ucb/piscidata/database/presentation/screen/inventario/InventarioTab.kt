package ucb.piscidata.database.presentation.screen.inventario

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
import org.koin.compose.koinInject
import ucb.piscidata.database.data.service.InventoryService
import ucb.piscidata.database.domain.model.InvItem
import ucb.piscidata.database.presentation.viewmodel.DatabaseEvent
import ucb.piscidata.database.presentation.viewmodel.DatabaseState
import ucb.piscidata.database.presentation.viewmodel.DatabaseViewModel
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun InventarioTab(
    state: DatabaseState,
    viewModel: DatabaseViewModel,
    inventoryService: InventoryService = koinInject()
) {
    var editingItem by remember { mutableStateOf<InvItem?>(null) }

    val filteredItems = state.inventory.filter {
        state.searchQuery.isBlank() ||
            it.name.contains(state.searchQuery, ignoreCase = true) ||
            it.category.label().contains(state.searchQuery, ignoreCase = true)
    }

    if (filteredItems.isEmpty()) {
        EmptyInventoryPlaceholder()
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(filteredItems, key = { it.id }) { item ->
            InventoryItemCard(
                item = item,
                onDecrement = {
                    if (item.qty > 0) {
                        viewModel.emitEvent(DatabaseEvent.UpdateInventoryQty(item.id, item.qty - 1))
                    }
                },
                onIncrement = {
                    viewModel.emitEvent(DatabaseEvent.UpdateInventoryQty(item.id, item.qty + 1))
                },
                onEditClick = { editingItem = item }
            )
        }
    }

    editingItem?.let { item ->
        EditInventoryItemDialog(
            item = item,
            inventoryService = inventoryService,
            onSaved = {
                editingItem = null
                viewModel.emitEvent(DatabaseEvent.LoadData)
            },
            onDismiss = { editingItem = null }
        )
    }
}

@Composable
private fun EmptyInventoryPlaceholder() {
    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Inventario vacío",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = PisciColors.InkPrimary
            )
            Text(
                text = "Usa «+ Agregar ítem» para registrar alimento o suministros.",
                fontSize = 12.sp,
                color = PisciColors.SlateMuted
            )
        }
    }
}
