package ucb.piscidata.tasks.domain.repository

import ucb.piscidata.tasks.domain.model.TaskModel
import ucb.piscidata.tasks.domain.model.TaskPriority

interface TaskRepository {
    suspend fun getTasks(): Result<List<TaskModel>>
    suspend fun toggleTask(id: Long): Result<List<TaskModel>>
    suspend fun addTask(task: TaskModel): Result<List<TaskModel>>
    suspend fun updateTask(id: Long, title: String, detail: String, priority: TaskPriority, completed: Boolean): Result<List<TaskModel>>
    suspend fun deleteTask(id: Long): Result<List<TaskModel>>
}
