package com.example.todo.domain.usecase

import com.example.todo.domain.repository.TaskRepository
import javax.inject.Inject

class AddTaskUseCase @Inject constructor(
    private val repository: TaskRepository,
) {

    suspend operator fun invoke(title: String): Long {
        val trimmed = title.trim()
        require(trimmed.isNotEmpty()) { "Task title cannot be empty" }
        return repository.addTask(trimmed)
    }
}
