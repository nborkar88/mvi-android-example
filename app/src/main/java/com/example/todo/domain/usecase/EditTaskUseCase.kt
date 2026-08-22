package com.example.todo.domain.usecase

import com.example.todo.domain.repository.TaskRepository
import javax.inject.Inject

class EditTaskUseCase @Inject constructor(
    private val repository: TaskRepository,
) {

    suspend operator fun invoke(id: Long, title: String) {
        val trimmed = title.trim()
        require(trimmed.isNotEmpty()) { "Task title cannot be empty" }
        repository.updateTask(id, trimmed)
    }
}
