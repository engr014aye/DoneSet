package com.khanzada.doneset.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the tasks table.
 *
 * All reads are exposed as [Flow] so the UI reacts to DB changes automatically.
 * All writes are suspend functions — safe to call from coroutines on any dispatcher.
 */
@Dao
interface TaskDao {

    /**
     * Returns all tasks ordered by:
     *   1. isCompleted ASC  (incomplete tasks first)
     *   2. createdAt  DESC (newest incomplete tasks at the top)
     *
     * The Flow will re-emit whenever any row in the tasks table changes.
     */
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    /**
     * Inserts a new task. If a row with the same PK exists, it is replaced.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    /**
     * Deletes a task by its full entity (matched on primary key).
     */
    @Delete
    suspend fun deleteTask(task: TaskEntity)

    /**
     * Toggles the completion status of a task.
     * Uses a targeted UPDATE to avoid reading the full row first.
     */
    @Query("UPDATE tasks SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateCompletion(id: Long, isCompleted: Boolean)
}
