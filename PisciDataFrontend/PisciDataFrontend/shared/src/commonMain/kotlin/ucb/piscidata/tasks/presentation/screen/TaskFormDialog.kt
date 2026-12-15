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

/**
 * Diálogo único reutilizable tanto para crear como para editar una tarea.
 */
@Composable
fun TaskFormDialog(
    dialogTitle: String,
    title: String,
    onTitleChange: (String) -> Unit,
    detail: String,
    onDetailChange: (String) -> Unit,
    priority: TaskPriority,
    onPriorityChange: (TaskPriority) -> Unit,
    isSaving: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = PisciColors.White,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(dialogTitle, fontWeight = FontWeight.ExtraBold, color = PisciColors.InkPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = { Text("Actividad a realizar") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = detail,
                    onValueChange = onDetailChange,
                    label = { Text("Detalle opcional (ej. 5 kg F1)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Prioridad", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PisciColors.SlateMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        TaskPriority.ALTA to "Alta",
                        TaskPriority.MEDIA to "Media",
                        TaskPriority.BAJA to "Baja"
                    ).forEach { (option, label) ->
                        FilterChip(
                            selected = priority == option,
                            onClick = { onPriorityChange(option) },
                            label = { Text(label, fontSize = 12.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isSaving && title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PisciColors.BrandBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isSaving) "Guardando…" else "Guardar",
                    color = PisciColors.White,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = { if (!isSaving) onDismiss() }) {
                Text("Cancelar", color = PisciColors.SlateMuted)
            }
        }
    )
}

