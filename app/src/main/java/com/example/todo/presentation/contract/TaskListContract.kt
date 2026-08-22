package com.example.todo.presentation.contract

import com.example.todo.domain.model.Task
import com.example.todo.domain.model.TaskFilter

data class TaskUiModel(
    val id: Long,
    val title: String,
    val isCompleted: Boolean,
    val createdAt: Long,
)

fun Task.toUiModel(): TaskUiModel = TaskUiModel(
    id = id,
    title = title,
    isCompleted = isCompleted,
    createdAt = createdAt,
)

fun TaskUiModel.toDomain(): Task = Task(
    id = id,
    title = title,
    isCompleted = isCompleted,
    createdAt = createdAt,
)

data class TaskListState(
    val tasks: List<TaskUiModel> = emptyList(),
    val filter: TaskFilter = TaskFilter.ALL,
    val isLoading: Boolean = true,
    val totalCount: Int = 0,
    val activeCount: Int = 0,
    val completedCount: Int = 0,
    val addTaskText: String = "",
    val isAddEnabled: Boolean = false,
    val pendingDeletedTask: TaskUiModel? = null,
)

sealed interface TaskListIntent {
    data object Load : TaskListIntent
    data class AddTask(val title: String) : TaskListIntent
    data class ToggleTask(val id: Long) : TaskListIntent
    data class DeleteTask(val task: TaskUiModel) : TaskListIntent
    data object UndoDelete : TaskListIntent
    data class SetFilter(val filter: TaskFilter) : TaskListIntent
    data class AddTextChanged(val text: String) : TaskListIntent
    data object ClearAddText : TaskListIntent
    data class EditTask(val id: Long) : TaskListIntent
}

sealed interface TaskListEffect {
    data class ShowSnackbar(val message: String, val actionLabel: String? = null) : TaskListEffect
    data class NavigateToEdit(val taskId: Long) : TaskListEffect
}
