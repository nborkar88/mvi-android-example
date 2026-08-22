package com.example.todo.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.domain.model.TaskFilter
import com.example.todo.domain.usecase.AddTaskUseCase
import com.example.todo.domain.usecase.DeleteTaskUseCase
import com.example.todo.domain.usecase.GetTaskCountsUseCase
import com.example.todo.domain.usecase.GetTasksUseCase
import com.example.todo.domain.usecase.ToggleTaskUseCase
import com.example.todo.domain.usecase.UndoDeleteUseCase
import com.example.todo.presentation.contract.TaskListEffect
import com.example.todo.presentation.contract.TaskListIntent
import com.example.todo.presentation.contract.TaskListState
import com.example.todo.presentation.contract.TaskUiModel
import com.example.todo.presentation.contract.toDomain
import com.example.todo.presentation.contract.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskListViewModel @Inject constructor(
    getTasks: GetTasksUseCase,
    getTaskCounts: GetTaskCountsUseCase,
    private val addTask: AddTaskUseCase,
    private val toggleTask: ToggleTaskUseCase,
    private val deleteTask: DeleteTaskUseCase,
    private val undoDelete: UndoDeleteUseCase,
) : ViewModel() {

    // MVI cycle: the UI sends intents via onIntent. Intents either mutate locally-owned
    // UI state (filter, input text, pending undo) or trigger use cases whose results flow
    // back reactively via the combine below. Side effects (snackbars, navigation) are sent
    // one-shot through a Channel.
    private val _state = MutableStateFlow(TaskListState())
    val state: StateFlow<TaskListState> = _state.asStateFlow()

    private val _effect = Channel<TaskListEffect>(Channel.BUFFERED)
    val effect: Flow<TaskListEffect> = _effect.receiveAsFlow()

    private val filterFlow = _state.map { it.filter }.distinctUntilChanged()

    init {
        viewModelScope.launch {
            combine(
                getTasks(filterFlow),
                getTaskCounts(),
            ) { tasks, counts -> tasks to counts }
                .collect { (tasks, counts) ->
                    _state.update { current ->
                        current.copy(
                            tasks = tasks.map { it.toUiModel() },
                            totalCount = counts.total,
                            activeCount = counts.active,
                            completedCount = counts.completed,
                            isLoading = false,
                        )
                    }
                }
        }
    }

    fun onIntent(intent: TaskListIntent) {
        when (intent) {
            is TaskListIntent.Load -> Unit
            is TaskListIntent.AddTextChanged -> onAddTextChanged(intent.text)
            is TaskListIntent.AddTask -> onAddTask(intent.title)
            is TaskListIntent.ToggleTask -> onToggleTask(intent.id)
            is TaskListIntent.DeleteTask -> onDeleteTask(intent.task)
            TaskListIntent.UndoDelete -> onUndoDelete()
            is TaskListIntent.SetFilter -> onSetFilter(intent.filter)
            TaskListIntent.ClearAddText -> onClearAddText()
            is TaskListIntent.EditTask -> onEditTask(intent.id)
        }
    }

    private fun onAddTextChanged(text: String) {
        _state.update { it.copy(addTaskText = text, isAddEnabled = text.isNotBlank()) }
    }

    private fun onAddTask(title: String) {
        viewModelScope.launch {
            try {
                addTask(title)
                _effect.send(TaskListEffect.ShowSnackbar("Task added"))
                _state.update { it.copy(addTaskText = "", isAddEnabled = false) }
            } catch (e: IllegalArgumentException) {
                _effect.send(TaskListEffect.ShowSnackbar("Task title cannot be empty"))
            } catch (e: Exception) {
                _effect.send(TaskListEffect.ShowSnackbar("Something went wrong"))
            }
        }
    }

    private fun onToggleTask(id: Long) {
        viewModelScope.launch {
            try {
                toggleTask(id)
            } catch (e: Exception) {
                _effect.send(TaskListEffect.ShowSnackbar("Something went wrong"))
            }
        }
    }

    private fun onDeleteTask(task: TaskUiModel) {
        viewModelScope.launch {
            try {
                deleteTask(task.toDomain())
                _state.update { it.copy(pendingDeletedTask = task) }
                _effect.send(TaskListEffect.ShowSnackbar("Task deleted", actionLabel = "Undo"))
            } catch (e: Exception) {
                _effect.send(TaskListEffect.ShowSnackbar("Something went wrong"))
            }
        }
    }

    private fun onUndoDelete() {
        viewModelScope.launch {
            val pending = _state.value.pendingDeletedTask ?: return@launch
            try {
                undoDelete(pending.toDomain())
            } catch (e: Exception) {
                _effect.send(TaskListEffect.ShowSnackbar("Something went wrong"))
            } finally {
                _state.update { it.copy(pendingDeletedTask = null) }
            }
        }
    }

    private fun onSetFilter(filter: TaskFilter) {
        _state.update { it.copy(filter = filter) }
    }

    private fun onClearAddText() {
        _state.update { it.copy(addTaskText = "", isAddEnabled = false) }
    }

    private fun onEditTask(id: Long) {
        viewModelScope.launch {
            _effect.send(TaskListEffect.NavigateToEdit(id))
        }
    }
}
