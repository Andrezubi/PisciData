package ucb.piscidata.tasks.data.service

import kotlinx.serialization.Serializable
import ucb.piscidata.data.remote.RemoteHttpExecutor
import ucb.piscidata.session.SessionManager
import ucb.piscidata.tasks.domain.model.TaskCategory
import ucb.piscidata.tasks.domain.model.TaskModel
import ucb.piscidata.tasks.domain.model.TaskPriority

private const val TASKS_BASE_PATH = "/api/tasks"
private const val PRIORITY_HIGH = "Alta"
private const val PRIORITY_NORMAL = "Normal"
private const val PRIORITY_LOW = "Baja"

@Serializable
data class TaskResponseDto(
    val id: Int,
    val farmId: Int,
    val pondId: Int? = null,
    val pondName: String? = null,
    val title: String,
    val description: String? = null,
    val scheduledDate: String? = null,
    val completedDate: String? = null,
    val priority: String = PRIORITY_NORMAL,
    val completed: Boolean = false
)

@Serializable
data class CreateTaskRequestDto(
    val farmId: Int,
    val pondId: Int? = null,
    val title: String,
    val description: String? = null,
    val priority: String = PRIORITY_NORMAL
)

@Serializable
data class UpdateTaskRequestDto(
    val pondId: Int? = null,
    val title: String,
    val description: String? = null,
    val priority: String = PRIORITY_NORMAL,
    val completed: Boolean = false
)

class TaskService(
    private val http: RemoteHttpExecutor,
    private val sessionManager: SessionManager
) {
    suspend fun getTasks(): Result<List<TaskModel>> {
        val farmId = sessionManager.selectedFarmId.value
        val path = if (farmId > 0) "$TASKS_BASE_PATH/farm/$farmId" else TASKS_BASE_PATH
        return http.get<List<TaskResponseDto>>(path, "cargar tareas").map { dtos ->
            dtos.map { it.toModel() }
        }
    }

    suspend fun toggleTask(id: Long): Result<List<TaskModel>> =
        http.patchEmpty("$TASKS_BASE_PATH/$id/toggle", "actualizar tarea").flatMap { getTasks() }

    suspend fun addTask(task: TaskModel): Result<List<TaskModel>> {
        val farmId = sessionManager.selectedFarmId.value
        if (farmId <= 0) return Result.failure(Exception("Selecciona una granja primero para crear tareas."))
        val body = CreateTaskRequestDto(
            farmId = farmId,
            title = task.title,
            description = task.detail.ifBlank { null },
            priority = task.priority.toApiValue()
        )
        return http.postUnit(TASKS_BASE_PATH, body, "crear tarea").flatMap { getTasks() }
    }

    suspend fun updateTask(
        id: Long,
        title: String,
        detail: String,
        priority: TaskPriority,
        completed: Boolean
    ): Result<List<TaskModel>> {
        val body = UpdateTaskRequestDto(
            title = title,
            description = detail.ifBlank { null },
            priority = priority.toApiValue(),
            completed = completed
        )
        return http.putUnit("$TASKS_BASE_PATH/$id", body, "editar tarea").flatMap { getTasks() }
    }

    suspend fun deleteTask(id: Long): Result<List<TaskModel>> =
        http.deleteUnit("$TASKS_BASE_PATH/$id", "eliminar tarea").flatMap { getTasks() }

    private suspend fun <T> Result<Unit>.flatMap(next: suspend () -> Result<T>): Result<T> =
        fold(onSuccess = { next() }, onFailure = { Result.failure(it) })

    private fun TaskPriority.toApiValue(): String = when (this) {
        TaskPriority.ALTA -> PRIORITY_HIGH
        TaskPriority.MEDIA -> PRIORITY_NORMAL
        TaskPriority.BAJA -> PRIORITY_LOW
    }

    private fun TaskResponseDto.toModel(): TaskModel {
        val text = "$title ${description.orEmpty()}".lowercase()
        val category = when {
            FEEDING_KEYWORDS.any(text::contains) -> TaskCategory.ALIMENTACION
            BIOMETRY_KEYWORDS.any(text::contains) -> TaskCategory.BIOMETRIA
            WATER_KEYWORDS.any(text::contains) -> TaskCategory.PARAMETROS
            else -> TaskCategory.OTRO
        }
        val mappedPriority = when (priority.trim().lowercase()) {
            "alta", "high" -> TaskPriority.ALTA
            "baja", "low" -> TaskPriority.BAJA
            else -> TaskPriority.MEDIA
        }
        return TaskModel(
            id = id.toLong(),
            done = completed,
            category = category,
            title = title,
            detail = description.orEmpty(),
            estanque = pondName?.ifBlank { DEFAULT_POND_LABEL } ?: DEFAULT_POND_LABEL,
            priority = mappedPriority
        )
    }

    private companion object {
        const val DEFAULT_POND_LABEL = "General"
        val FEEDING_KEYWORDS = listOf("aliment", "ración", "racion", "kg")
        val BIOMETRY_KEYWORDS = listOf("biometr", "pesar", "muestra")
        val WATER_KEYWORDS = listOf("ph", "oxígeno", "oxigeno", "agua", "parámetro")
    }
}
