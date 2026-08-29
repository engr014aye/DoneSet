package com.khanzada.doneset.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity representing a single task.
 *
 * @param id          Auto-generated primary key.
 * @param title       The text content of the task.
 * @param isCompleted Whether the task has been checked off.
 * @param createdAt   Unix epoch milliseconds — used for ordering.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
