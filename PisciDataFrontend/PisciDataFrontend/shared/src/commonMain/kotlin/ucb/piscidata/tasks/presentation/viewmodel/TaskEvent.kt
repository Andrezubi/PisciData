package ucb.piscidata.tasks.presentation.viewmodel

import ucb.piscidata.tasks.domain.model.TaskCategory
import ucb.piscidata.tasks.domain.model.TaskPriority

sealed interface TaskEvent {
    object LoadTasks : TaskEvent
    data class ToggleTask(val id: Long) : TaskEvent
    data class DeleteTask(val id: Long) : TaskEvent
    data class ChangeFilter(val filter: TaskFilter) : TaskEvent
    data class ShowAddDialog(val show: Boolean) : TaskEvent
    data class UpdateNewTitle(val title: String) : TaskEvent
    data class UpdateNewDetail(val detail: String) : TaskEvent
    data class UpdateNewCategory(val category: TaskCategory) : TaskEvent
    data class UpdateNewEstanque(val estanque: String) : TaskEvent
    data class UpdateNewPriority(val priority: TaskPriority) : TaskEvent
    object AddTask : TaskEvent
    data class UpdateTask(
        val id: Long,
        val title: String,
        val detail: String,
        val priority: TaskPriority,
        val completed: Boolean
    ) : TaskEvent
}
