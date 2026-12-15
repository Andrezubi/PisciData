package ucb.piscidata.database.presentation.screen.inventario

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.database.data.service.InventoryIdCodec
import ucb.piscidata.database.domain.model.InvItem
import ucb.piscidata.database.presentation.viewmodel.DatabaseEvent
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun EditInventoryItemDialog(
    item: InvItem,
    onSubmitEvent: (DatabaseEvent) -> Unit,
    onDismiss: () -> Unit
) {
    val isFeed = InventoryIdCodec.isFeed(item.id)
    var name by remember(item) { mutableStateOf(item.name) }
    var quantity by remember(item) { mutableStateOf(item.qty.toString()) }
    var minQuantity by remember(item) { mutableStateOf(item.minQty.toString()) }
    var unit by remember(item) { mutableStateOf(item.unit) }
    var protein by remember(item) {
        mutableStateOf((item.proteinPercentage ?: InventoryIdCodec.DEFAULT_PROTEIN_PERCENTAGE).toString())
    }
    var pellet by remember(item) {
        mutableStateOf((item.pelletSizeMm ?: InventoryIdCodec.DEFAULT_PELLET_SIZE_MM).toString())
    }
    var errorMessage by remember(item) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PisciColors.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = if (isFeed) "Editar alimento" else "Editar suministro",
                fontWeight = FontWeight.ExtraBold,
                color = PisciColors.InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMessage = null },
                    label = { Text(if (isFeed) "Marca / Nombre *" else "Nombre *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(quantity, { quantity = it }, label = { Text("Cantidad") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                    OutlinedTextField(minQuantity, { minQuantity = it }, label = { Text("Mínimo") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                }
                if (isFeed) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(protein, { protein = it }, label = { Text("Proteína %") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                        OutlinedTextField(pellet, { pellet = it }, label = { Text("Pellet mm") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                    }
                } else {
                    OutlinedTextField(unit, { unit = it }, label = { Text("Unidad (kg, L, und)") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                }
                errorMessage?.let { Text(it, color = PisciColors.DangerRed, fontSize = 12.sp) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "El nombre es obligatorio"
                        return@Button
                    }
                    val event = if (isFeed) {
                        DatabaseEvent.UpdateFeed(
                            feedId = item.id,
                            brand = name.trim(),
                            proteinPercentage = protein.toDoubleOrNull(),
                            pelletSizeMm = pellet.toDoubleOrNull(),
                            stockKg = quantity.toDoubleOrNull(),
                            minimumStockKg = minQuantity.toDoubleOrNull()
                        )
                    } else {
                        DatabaseEvent.UpdateSupply(
                            supplyBackendId = InventoryIdCodec.toSupplyBackendId(item.id),
                            name = name.trim(),
                            category = item.category.label(),
                            quantity = quantity.toDoubleOrNull() ?: item.qty.toDouble(),
                            unit = unit.ifBlank { item.unit },
                            minimumStock = minQuantity.toDoubleOrNull()
                        )
                    }
                    onSubmitEvent(event)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PisciColors.BrandBlue),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Guardar", color = PisciColors.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = PisciColors.SlateMuted) }
        }
    )
}
