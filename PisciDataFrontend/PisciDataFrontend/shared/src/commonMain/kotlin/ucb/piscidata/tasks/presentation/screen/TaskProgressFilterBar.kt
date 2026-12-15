package ucb.piscidata.tasks.presentation.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.tasks.presentation.viewmodel.TaskFilter
import ucb.piscidata.ui.theme.PisciColors

private const val FILTER_ANIM_DURATION_MS = 180

@Composable
fun TaskProgressFilterBar(
    animatedProgress: Float,
    percentInt: Int,
    totalCount: Int,
    doneCount: Int,
    activeFilter: TaskFilter,
    onSelectFilter: (TaskFilter) -> Unit
) {
    Surface(color = PisciColors.White) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Progreso del día",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PisciColors.SlateSecondary
                    )
                    Text(
                        text = "$percentInt% completado",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PisciColors.SuccessGreen
                    )
                }
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                    color = PisciColors.SuccessEmerald,
                    trackColor = PisciColors.TrackMuted
                )
            }

            Surface(
                color = PisciColors.TrackMuted,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val filters = listOf(
                        TaskFilter.TODAS to "Todas ($totalCount)",
                        TaskFilter.PENDIENTES to "Pendientes (${totalCount - doneCount})",
                        TaskFilter.COMPLETADAS to "Hechas ($doneCount)"
                    )
                    filters.forEach { (filter, label) ->
                        val selected = activeFilter == filter
                        val pillBg by animateColorAsState(
                            targetValue = if (selected) PisciColors.White else Color.Transparent,
                            animationSpec = tween(FILTER_ANIM_DURATION_MS),
                            label = "TaskFilterBg"
                        )
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { onSelectFilter(filter) },
                            color = pillBg,
                            shape = RoundedCornerShape(9.dp),
                            shadowElevation = if (selected) 1.dp else 0.dp
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) PisciColors.InkPrimary else PisciColors.SlateMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

