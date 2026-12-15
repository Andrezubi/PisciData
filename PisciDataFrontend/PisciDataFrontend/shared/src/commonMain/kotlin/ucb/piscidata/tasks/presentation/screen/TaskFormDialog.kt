package ucb.piscidata.tasks.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.tasks.domain.model.TaskPriority
import ucb.piscidata.ui.theme.PisciColors

data class TaskFormDraft(
    val title: String = "",
    val detail: String = "",
    val priority: TaskPriority = TaskPriority.MEDIA
)

@Composable
fun TaskFormDialog(
    dialogTitle: String,
    draft: TaskFormDraft,
    onDraftChange: (TaskFormDraft) -> Unit,
    isSaving: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = PisciColors.White,
        shape = RoundedCornerShape(22.dp),
        title = { Text(dialogTitle, fontWeight = FontWeight.ExtraBold, color = PisciColors.InkPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = draft.title,
                    onValueChange = { onDraftChange(draft.copy(title = it)) },
                    label = { Text("Actividad a realizar") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = draft.detail,
                    onValueChange = { onDraftChange(draft.copy(detail = it)) },
                    label = { Text("Detalle opcional (ej. 5 kg F1)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Prioridad", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PisciColors.SlateMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PRIORITY_OPTIONS.forEach { (option, label) ->
                        FilterChip(
                            selected = draft.priority == option,
                            onClick = { onDraftChange(draft.copy(priority = option)) },
                            label = { Text(label, fontSize = 12.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isSaving && draft.title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PisciColors.BrandBlue),
                shape = RoundedCornerShape(12.dp)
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

private val PRIORITY_OPTIONS = listOf(
    TaskPriority.ALTA to "Alta",
    TaskPriority.MEDIA to "Media",
    TaskPriority.BAJA to "Baja"
)
