package ucb.piscidata.tasks.presentation.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.tasks.domain.model.TaskModel
import ucb.piscidata.tasks.domain.model.TaskPriority
import ucb.piscidata.ui.components.DeleteIcon
import ucb.piscidata.ui.components.EditIcon
import ucb.piscidata.ui.theme.PisciColors

private const val CARD_BG_ANIM_MS = 220

@Composable
fun TaskCard(
    task: TaskModel,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val priorityColor = when (task.priority) {
        TaskPriority.ALTA -> PisciColors.DangerRed
        TaskPriority.MEDIA -> PisciColors.WarningAmber
        TaskPriority.BAJA -> PisciColors.SuccessGreen
    }
    val priorityLabel = when (task.priority) {
        TaskPriority.ALTA -> "Alta"
        TaskPriority.MEDIA -> "Media"
        TaskPriority.BAJA -> "Baja"
    }
    val cardBg by animateColorAsState(
        targetValue = if (task.done) PisciColors.CanvasBackground else PisciColors.White,
        animationSpec = tween(CARD_BG_ANIM_MS),
        label = "TaskCardBg"
    )

    Surface(
        onClick = onToggle,
        color = cardBg,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (task.done) PisciColors.BorderSubtle else PisciColors.BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            TaskCheckCircle(checked = task.done)

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = task.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (task.done) PisciColors.SlateHint else PisciColors.InkPrimary,
                    textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
                )
                if (task.detail.isNotBlank()) {
                    Text(
                        text = task.detail,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = if (task.done) PisciColors.SlateBorder else PisciColors.SlateMuted
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = PisciColors.TrackMuted, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = task.estanque,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PisciColors.SlateSecondary
                        )
                    }
                    Surface(color = priorityColor.copy(alpha = 0.10f), shape = RoundedCornerShape(6.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(priorityColor))
                            Text(priorityLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = priorityColor)
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Surface(onClick = onEdit, color = Color.Transparent, shape = CircleShape, modifier = Modifier.size(30.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        EditIcon(color = PisciColors.SlateMuted, modifier = Modifier.size(14.dp))
                    }
                }
                Surface(onClick = onDelete, color = Color.Transparent, shape = CircleShape, modifier = Modifier.size(30.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        DeleteIcon(color = PisciColors.SlateHint, modifier = Modifier.size(15.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskCheckCircle(checked: Boolean) {
    Box(
        modifier = Modifier
            .padding(top = 1.dp)
            .size(22.dp)
            .clip(CircleShape)
            .then(
                if (checked) Modifier.background(PisciColors.SuccessEmerald)
                else Modifier.border(width = 1.8.dp, color = PisciColors.SlateBorder, shape = CircleShape)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Text("✓", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = PisciColors.White)
        }
    }
}

