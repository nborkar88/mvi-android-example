package com.example.todo.presentation.contract

data class TaskEditState(
    val taskId: Long = -1L,
    val title: String = "",
    val isLoading: Boolean = true,
    val isSaveEnabled: Boolean = false,
)

sealed interface TaskEditIntent {
    data class Load(val taskId: Long) : TaskEditIntent
    data class TitleChanged(val title: String) : TaskEditIntent
    data object Save : TaskEditIntent
    data object Back : TaskEditIntent
}

sealed interface TaskEditEffect {
    data object Saved : TaskEditEffect
    data object Back : TaskEditEffect
    data class ShowError(val message: String) : TaskEditEffect
}
