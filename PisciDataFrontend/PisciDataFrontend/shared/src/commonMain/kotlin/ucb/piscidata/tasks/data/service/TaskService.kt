package ucb.piscidata.tasks.data.service

import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import org.koin.mp.KoinPlatform
import ucb.piscidata.data.remote.ApiClient
import ucb.piscidata.data.remote.RemoteBackendConfig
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

class TaskService {
    private val client = ApiClient.client
    private val sessionManager: SessionManager by lazy { KoinPlatform.getKoin().get() }

    suspend fun getTasks(): Result<List<TaskModel>> {
        val currentFarmId = sessionManager.selectedFarmId.value
        val path = if (currentFarmId > 0) "$TASKS_BASE_PATH/farm/$currentFarmId" else TASKS_BASE_PATH
        var lastError: Throwable? = null
        val token = sessionManager.token.value
        for (url in RemoteBackendConfig.urlsFor(path)) {
            try {
                val response = client.get(url) {
                    if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                }
                if (response.status.value in 200..299) {
                    val dtos: List<TaskResponseDto> = response.body()
                    return Result.success(dtos.map { it.toModel() })
                }
                lastError = Exception("Error HTTP ${response.status.value} al cargar tareas")
            } catch (e: Exception) {
                lastError = e
            }
        }
        return Result.failure(lastError ?: Exception("No se pudo conectar al servidor de tareas"))
    }

    suspend fun toggleTask(id: Long): Result<List<TaskModel>> =
        executeAndReload("$TASKS_BASE_PATH/$id/toggle", "actualizar tarea") { url, token ->
            client.patch(url) { if (!token.isNullOrBlank()) header("Authorization", "Bearer $token") }
        }

    suspend fun addTask(task: TaskModel): Result<List<TaskModel>> {
        val currentFarmId = sessionManager.selectedFarmId.value
        if (currentFarmId <= 0) return Result.failure(Exception("Selecciona una granja primero para crear tareas."))
        val body = CreateTaskRequestDto(
            farmId = currentFarmId,
            title = task.title,
            description = task.detail.ifBlank { null },
            priority = task.priority.toApiValue()
        )
        return executeAndReload(TASKS_BASE_PATH, "crear tarea") { url, token ->
            client.post(url) {
                contentType(ContentType.Application.Json)
                if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                setBody(body)
            }
        }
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
        return executeAndReload("$TASKS_BASE_PATH/$id", "editar tarea") { url, token ->
            client.put(url) {
                contentType(ContentType.Application.Json)
                if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                setBody(body)
            }
        }
    }

    suspend fun deleteTask(id: Long): Result<List<TaskModel>> =
        executeAndReload("$TASKS_BASE_PATH/$id", "eliminar tarea") { url, token ->
            client.delete(url) { if (!token.isNullOrBlank()) header("Authorization", "Bearer $token") }
        }

    private suspend fun executeAndReload(
        path: String,
        actionLabel: String,
        request: suspend (url: String, token: String?) -> HttpResponse
    ): Result<List<TaskModel>> {
        val token = sessionManager.token.value
        var lastError: Throwable? = null
        for (url in RemoteBackendConfig.urlsFor(path)) {
            try {
                val response = request(url, token)
                if (response.status.value in 200..299) return getTasks()
                lastError = Exception("Error HTTP ${response.status.value} al $actionLabel")
            } catch (e: Exception) {
                lastError = e
            }
        }
        return Result.failure(lastError ?: Exception("No se pudo $actionLabel"))
    }

    private fun TaskPriority.toApiValue(): String = when (this) {
        TaskPriority.ALTA -> PRIORITY_HIGH
        TaskPriority.MEDIA -> PRIORITY_NORMAL
        TaskPriority.BAJA -> PRIORITY_LOW
    }

    private fun TaskResponseDto.toModel(): TaskModel {
        val text = "$title ${description.orEmpty()}".lowercase()
        val category = when {
            listOf("aliment", "ración", "racion", "kg").any(text::contains) -> TaskCategory.ALIMENTACION
            listOf("biometr", "pesar", "muestra").any(text::contains) -> TaskCategory.BIOMETRIA
            listOf("ph", "oxígeno", "oxigeno", "agua", "parámetro").any(text::contains) -> TaskCategory.PARAMETROS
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
            estanque = pondName?.ifBlank { "General" } ?: "General",
            priority = mappedPriority
        )
    }
}
