package ucb.piscidata.tasks.presentation.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import ucb.piscidata.session.SessionManager
import ucb.piscidata.tasks.domain.model.TaskModel
import ucb.piscidata.tasks.presentation.viewmodel.TaskEvent
import ucb.piscidata.tasks.presentation.viewmodel.TaskFilter
import ucb.piscidata.tasks.presentation.viewmodel.TaskViewModel
import ucb.piscidata.ui.components.ConfirmDeleteDialog
import ucb.piscidata.ui.components.FarmSelectorHeader
import ucb.piscidata.ui.components.PlusIcon
import ucb.piscidata.ui.components.RefreshIcon
import ucb.piscidata.ui.theme.PisciColors

private const val PROGRESS_ANIM_MS = 420

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    viewModel: TaskViewModel = koinViewModel(),
    sessionManager: SessionManager = koinInject()
) {
    val state by viewModel.state.collectAsState()
    val farms by sessionManager.farms.collectAsState()
    val selectedFarmId by sessionManager.selectedFarmId.collectAsState()
    var editingTask by remember { mutableStateOf<TaskModel?>(null) }
    var editDraft by remember { mutableStateOf(TaskFormDraft()) }
    var taskToDelete by remember { mutableStateOf<TaskModel?>(null) }

    LaunchedEffect(Unit) { viewModel.emitEvent(TaskEvent.LoadTasks) }

    val filteredTasks = state.tasks.filter {
        when (state.filter) {
            TaskFilter.TODAS -> true
            TaskFilter.PENDIENTES -> !it.done
            TaskFilter.COMPLETADAS -> it.done
        }
    }
    val doneCount = state.tasks.count { it.done }
    val totalCount = state.tasks.size
    val progress by animateFloatAsState(if (totalCount > 0) doneCount.toFloat() / totalCount else 0f, tween(PROGRESS_ANIM_MS), label = "TaskProgress")

    Box(modifier = Modifier.fillMaxSize().background(PisciColors.CanvasBackground)) {
        Column(modifier = Modifier.fillMaxSize()) {
            FarmSelectorHeader(
                farms = farms,
                selectedFarmId = selectedFarmId,
                onSelectFarm = { sessionManager.selectFarm(it) },
                subtitle = if (totalCount > 0) "$doneCount de $totalCount tareas listas" else "Sin tareas hoy",
                trailingActions = {
                    Surface(
                        onClick = { viewModel.emitEvent(TaskEvent.LoadTasks) },
                        color = PisciColors.SurfaceMuted,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, PisciColors.BorderHairline),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) { RefreshIcon(PisciColors.SlateSecondary, Modifier.size(17.dp)) }
                    }
                }
            )
            TaskProgressFilterBar(progress, (progress * 100).toInt(), totalCount, doneCount, state.filter) {
                viewModel.emitEvent(TaskEvent.ChangeFilter(it))
            }
            HorizontalDivider(thickness = 1.dp, color = PisciColors.BorderSubtle)

            state.error?.let { msg ->
                Surface(color = PisciColors.DangerSoft, border = BorderStroke(1.dp, PisciColors.DangerBorder), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text(msg, modifier = Modifier.padding(12.dp), fontSize = 12.sp, color = PisciColors.DangerRed)
                }
            }

            PullToRefreshBox(isRefreshing = state.isLoading, onRefresh = { viewModel.emitEvent(TaskEvent.LoadTasks) }, modifier = Modifier.fillMaxSize().weight(1f)) {
                when {
                    state.isLoading && state.tasks.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PisciColors.BrandBlue) }
                    filteredTasks.isEmpty() -> Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Todo despejado por aquí", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary)
                            Text("Toca «+ Nueva tarea» para programar una actividad.", fontSize = 12.sp, color = PisciColors.SlateMuted)
                        }
                    }
                    else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(filteredTasks, key = { it.id }) { task ->
                            TaskCard(
                                task = task,
                                onToggle = { viewModel.emitEvent(TaskEvent.ToggleTask(task.id)) },
                                onEdit = { editingTask = task; editDraft = TaskFormDraft(task.title, task.detail, task.priority) },
                                onDelete = { taskToDelete = task }
                            )
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { viewModel.emitEvent(TaskEvent.ShowAddDialog(true)) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 18.dp),
            containerColor = PisciColors.BrandBlue,
            contentColor = PisciColors.White,
            shape = RoundedCornerShape(20.dp),
            icon = { PlusIcon(PisciColors.White, Modifier.size(16.dp)) },
            text = { Text("Nueva tarea", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
        )

        editingTask?.let { target ->
            TaskFormDialog(
                dialogTitle = "Editar tarea",
                draft = editDraft,
                onDraftChange = { editDraft = it },
                isSaving = state.isSaving,
                onConfirm = {
                    viewModel.emitEvent(TaskEvent.UpdateTask(target.id, editDraft.title.trim(), editDraft.detail.trim(), editDraft.priority, target.done))
                    editingTask = null
                },
                onDismiss = { editingTask = null }
            )
        }

        taskToDelete?.let { target ->
            ConfirmDeleteDialog(
                title = "Eliminar tarea",
                message = "¿Deseas eliminar la tarea «${target.title}»?",
                onConfirm = {
                    viewModel.emitEvent(TaskEvent.DeleteTask(target.id))
                    taskToDelete = null
                },
                onDismiss = { taskToDelete = null }
            )
        }

        if (state.showAddDialog) {
            TaskFormDialog(
                dialogTitle = "Nueva tarea",
                draft = TaskFormDraft(state.newTitle, state.newDetail, state.newPriority),
                onDraftChange = {
                    viewModel.emitEvent(TaskEvent.UpdateNewTitle(it.title))
                    viewModel.emitEvent(TaskEvent.UpdateNewDetail(it.detail))
                    viewModel.emitEvent(TaskEvent.UpdateNewPriority(it.priority))
                },
                isSaving = state.isSaving,
                onConfirm = { viewModel.emitEvent(TaskEvent.AddTask) },
                onDismiss = { viewModel.emitEvent(TaskEvent.ShowAddDialog(false)) }
            )
        }
    }
}
