package ucb.piscidata.database.presentation.screen.inventario

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.database.data.service.InventoryIdCodec
import ucb.piscidata.database.domain.model.InvCategory
import ucb.piscidata.database.domain.model.InvItem
import ucb.piscidata.ui.components.DeleteIcon
import ucb.piscidata.ui.components.EditIcon
import ucb.piscidata.ui.theme.PisciColors

private const val MIN_PROGRESS_RATIO = 0.05f
private const val HEALTHY_STOCK_MULTIPLIER = 2f

@Composable
fun InventoryItemCard(
    item: InvItem,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isLowStock = item.minQty > 0 && item.qty <= item.minQty
    val stockAccent = if (isLowStock) PisciColors.DangerRed else PisciColors.SuccessGreen
    val stockBg = if (isLowStock) PisciColors.DangerSoft else PisciColors.SuccessSoft
    val stockRatio = if (item.minQty > 0) {
        (item.qty.toFloat() / (item.minQty * HEALTHY_STOCK_MULTIPLIER)).coerceIn(MIN_PROGRESS_RATIO, 1f)
    } else 1f

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PisciColors.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isLowStock) PisciColors.DangerBorder else PisciColors.BorderHairline)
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = item.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PisciColors.InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    InventoryBadgesRow(item)
                }
                Surface(color = stockBg, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "${item.qty} ${item.unit}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = stockAccent
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LinearProgressIndicator(
                    progress = { stockRatio },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                    color = stockAccent,
                    trackColor = PisciColors.TrackMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isLowStock) "Stock bajo · Mínimo ${item.minQty} ${item.unit}"
                        else "Mínimo requerido: ${item.minQty} ${item.unit}",
                        fontSize = 11.sp,
                        fontWeight = if (isLowStock) FontWeight.Bold else FontWeight.Normal,
                        color = if (isLowStock) PisciColors.DangerRed else PisciColors.SlateMuted
                    )
                    InventoryActionControls(
                        onDecrement = onDecrement,
                        onIncrement = onIncrement,
                        onEditClick = onEditClick,
                        onDeleteClick = onDeleteClick
                    )
                }
            }
        }
    }
}

@Composable
private fun InventoryBadgesRow(item: InvItem) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(color = PisciColors.TrackMuted, shape = RoundedCornerShape(6.dp)) {
            Text(
                text = item.category.label(),
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = PisciColors.SlateSecondary
            )
        }
        if (item.category == InvCategory.ALIMENTO) {
            val protein = item.proteinPercentage ?: InventoryIdCodec.DEFAULT_PROTEIN_PERCENTAGE
            val pellet = item.pelletSizeMm ?: InventoryIdCodec.DEFAULT_PELLET_SIZE_MM
            Surface(color = PisciColors.InfoSoft, shape = RoundedCornerShape(6.dp)) {
                Text(
                    text = "$protein% prot · $pellet mm",
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PisciColors.BrandBlue
                )
            }
        }
    }
}

@Composable
private fun InventoryActionControls(
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
            color = PisciColors.CanvasBackground,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, PisciColors.BorderInput)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(34.dp).clickable(onClick = onDecrement),
                    contentAlignment = Alignment.Center
                ) {
                    Text("−", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PisciColors.SlateSecondary)
                }
                VerticalDivider(modifier = Modifier.height(18.dp), color = PisciColors.BorderInput)
                Box(
                    modifier = Modifier.size(34.dp).clickable(onClick = onIncrement),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PisciColors.BrandBlue)
                }
            }
        }
        Surface(
            onClick = onEditClick,
            color = PisciColors.SurfaceMuted,
            shape = CircleShape,
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                EditIcon(PisciColors.SlateSecondary, modifier = Modifier.size(15.dp))
            }
        }
        Surface(
            onClick = onDeleteClick,
            color = PisciColors.DangerSoft,
            shape = CircleShape,
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                DeleteIcon(PisciColors.DangerRed, modifier = Modifier.size(15.dp))
            }
        }
    }
}

