package com.khanzada.doneset.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.khanzada.doneset.data.db.AppDatabase
import com.khanzada.doneset.data.db.TaskEntity
import com.khanzada.doneset.data.repository.TaskRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for the main task list screen.
 *
 * New in this version:
 *  - [sortOrder] — persisted in SharedPreferences, drives task list ordering.
 *  - [undoDelete] — re-inserts the last deleted task (called from Snackbar undo action).
 *  - Tasks are combined from the DB flow + sort order flow for reactive re-ordering.
 */
class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("doneset_prefs", Context.MODE_PRIVATE)
    private val repository = TaskRepository(AppDatabase.getInstance(application).taskDao())

    // ── Sort order (persisted across app restarts) ────────────────────────────
    private val _sortOrder = MutableStateFlow(
        SortOrder.valueOf(
            prefs.getString("sort_order", SortOrder.DATE_NEWEST.name)
                ?: SortOrder.DATE_NEWEST.name
        )
    )
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    // ── Task list: re-emits whenever DB changes OR sort order changes ─────────
    val tasks: StateFlow<List<TaskEntity>> = combine(
        repository.allTasks,
        _sortOrder
    ) { taskList, sort ->
        val pending   = taskList.filter { !it.isCompleted }
        val completed = taskList.filter { it.isCompleted }

        fun List<TaskEntity>.applySort(): List<TaskEntity> = when (sort) {
            SortOrder.DATE_NEWEST -> sortedByDescending { it.createdAt }
            SortOrder.DATE_OLDEST -> sortedBy { it.createdAt }
            SortOrder.TITLE_AZ    -> sortedBy { it.title.lowercase() }
        }

        pending.applySort() + completed.applySort()
    }.stateIn(
        scope   = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    // ── Undo delete support ───────────────────────────────────────────────────
    private var lastDeletedTask: TaskEntity? = null

    fun addTask(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch { repository.addTask(title) }
    }

    fun deleteTask(task: TaskEntity) {
        lastDeletedTask = task
        viewModelScope.launch { repository.deleteTask(task) }
    }

    /** Re-inserts the last deleted task. Called from the Snackbar "Undo" action. */
    fun undoDelete() {
        val task = lastDeletedTask ?: return
        lastDeletedTask = null
        viewModelScope.launch { repository.insertTask(task) }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch { repository.toggleTaskCompletion(task) }
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
        prefs.edit().putString("sort_order", order.name).apply()
    }
}
