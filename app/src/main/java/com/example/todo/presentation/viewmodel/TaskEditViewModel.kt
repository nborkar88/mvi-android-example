package com.example.todo.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.domain.usecase.EditTaskUseCase
import com.example.todo.domain.usecase.GetTaskUseCase
import com.example.todo.presentation.contract.TaskEditEffect
import com.example.todo.presentation.contract.TaskEditIntent
import com.example.todo.presentation.contract.TaskEditState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskEditViewModel @Inject constructor(
    private val getTask: GetTaskUseCase,
    private val editTask: EditTaskUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(TaskEditState())
    val state: StateFlow<TaskEditState> = _state.asStateFlow()

    private val _effect = Channel<TaskEditEffect>(Channel.BUFFERED)
    val effect: Flow<TaskEditEffect> = _effect.receiveAsFlow()

    fun onIntent(intent: TaskEditIntent) {
        when (intent) {
            is TaskEditIntent.Load -> load(intent.taskId)
            is TaskEditIntent.TitleChanged -> onTitleChanged(intent.title)
            TaskEditIntent.Save -> save()
            TaskEditIntent.Back -> onBack()
        }
    }

    private fun load(taskId: Long) {
        _state.update { it.copy(taskId = taskId, isLoading = true) }
        viewModelScope.launch {
            try {
                val task = getTask(taskId)
                if (task != null) {
                    _state.update { it.copy(title = task.title, isLoading = false) }
                } else {
                    _state.update { it.copy(isLoading = false) }
                    _effect.send(TaskEditEffect.ShowError("Task not found"))
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false) }
                _effect.send(TaskEditEffect.ShowError("Something went wrong"))
            }
        }
    }

    private fun onTitleChanged(title: String) {
        _state.update { it.copy(title = title, isSaveEnabled = title.isNotBlank()) }
    }

    private fun save() {
        val current = _state.value
        viewModelScope.launch {
            try {
                editTask(current.taskId, current.title)
                _effect.send(TaskEditEffect.Saved)
            } catch (e: IllegalArgumentException) {
                _effect.send(TaskEditEffect.ShowError("Task title cannot be empty"))
            } catch (e: Exception) {
                _effect.send(TaskEditEffect.ShowError("Something went wrong"))
            }
        }
    }

    private fun onBack() {
        viewModelScope.launch {
            _effect.send(TaskEditEffect.Back)
        }
    }
}
