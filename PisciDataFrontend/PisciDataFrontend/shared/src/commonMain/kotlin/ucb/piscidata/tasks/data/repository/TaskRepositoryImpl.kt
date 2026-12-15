package ucb.piscidata.tasks.data.repository

import ucb.piscidata.tasks.data.service.TaskService
import ucb.piscidata.tasks.domain.model.TaskModel
import ucb.piscidata.tasks.domain.model.TaskPriority
import ucb.piscidata.tasks.domain.repository.TaskRepository

class TaskRepositoryImpl(
    private val service: TaskService
) : TaskRepository {
    override suspend fun getTasks(): Result<List<TaskModel>> = service.getTasks()
    override suspend fun toggleTask(id: Long): Result<List<TaskModel>> = service.toggleTask(id)
    override suspend fun addTask(task: TaskModel): Result<List<TaskModel>> = service.addTask(task)
    override suspend fun updateTask(id: Long, title: String, detail: String, priority: TaskPriority, completed: Boolean): Result<List<TaskModel>> =
        service.updateTask(id, title, detail, priority, completed)
    override suspend fun deleteTask(id: Long): Result<List<TaskModel>> = service.deleteTask(id)
}
