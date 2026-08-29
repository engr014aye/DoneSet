package com.khanzada.doneset.data.repository

import com.khanzada.doneset.data.db.TaskDao
import com.khanzada.doneset.data.db.TaskEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository that serves as the single source of truth for task data.
 *
 * Abstracts the DAO from the ViewModel, making it easy to swap the
 * data source (e.g., add a remote API) without touching the UI layer.
 */
class TaskRepository(private val taskDao: TaskDao) {

    /** Live stream of all tasks — re-emits on any DB change. */
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()

    /** Adds a new task with the given title. */
    suspend fun addTask(title: String) {
        val task = TaskEntity(title = title.trim())
        taskDao.insertTask(task)
    }

    /**
     * Re-inserts a full [TaskEntity] directly — used for undo-delete
     * so the restored task keeps its original id, title, and timestamp.
     */
    suspend fun insertTask(task: TaskEntity) {
        taskDao.insertTask(task)
    }

    /** Permanently removes a task. */
    suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
    }

    /** Flips the completion state of a task. */
    suspend fun toggleTaskCompletion(task: TaskEntity) {
        taskDao.updateCompletion(task.id, !task.isCompleted)
    }
}
