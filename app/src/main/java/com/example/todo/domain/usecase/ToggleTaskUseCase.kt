package com.example.todo.domain.usecase

import com.example.todo.domain.repository.TaskRepository
import javax.inject.Inject

class ToggleTaskUseCase @Inject constructor(
    private val repository: TaskRepository,
) {

    suspend operator fun invoke(id: Long) = repository.toggleTask(id)
}
