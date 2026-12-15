package ucb.piscidata.database.presentation.screen.inventario

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ucb.piscidata.database.data.service.InventoryIdCodec
import ucb.piscidata.database.data.service.InventoryService
import ucb.piscidata.database.domain.model.InvItem
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun EditInventoryItemDialog(
    item: InvItem,
    inventoryService: InventoryService,
    onSaved: () -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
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
    var isSaving by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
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
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Cantidad") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minQuantity,
                        onValueChange = { minQuantity = it },
                        label = { Text("Mínimo") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (isFeed) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = protein,
                            onValueChange = { protein = it },
                            label = { Text("Proteína %") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = pellet,
                            onValueChange = { pellet = it },
                            label = { Text("Pellet mm") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unidad (kg, L, und)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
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
                    isSaving = true
                    scope.launch {
                        val result = if (isFeed) {
                            inventoryService.updateFeed(
                                feedId = item.id,
                                brand = name.trim(),
                                proteinPercentage = protein.toDoubleOrNull(),
                                pelletSizeMm = pellet.toDoubleOrNull(),
                                stockKg = quantity.toDoubleOrNull(),
                                minimumStockKg = minQuantity.toDoubleOrNull()
                            )
                        } else {
                            inventoryService.updateSupply(
                                supplyBackendId = InventoryIdCodec.toSupplyBackendId(item.id),
                                name = name.trim(),
                                category = item.category.label(),
                                quantity = quantity.toDoubleOrNull() ?: item.qty.toDouble(),
                                unit = unit.ifBlank { item.unit },
                                minimumStock = minQuantity.toDoubleOrNull()
                            )
                        }
                        isSaving = false
                        result.fold(
                            onSuccess = { onSaved() },
                            onFailure = { errorMessage = it.message ?: "No se pudo actualizar" }
                        )
                    }
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = PisciColors.BrandBlue),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(if (isSaving) "Guardando…" else "Guardar", color = PisciColors.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = { if (!isSaving) onDismiss() }) {
                Text("Cancelar", color = PisciColors.SlateMuted)
            }
        }
    )
}

