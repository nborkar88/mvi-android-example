package com.example.todo.domain.usecase

import com.example.todo.domain.model.Task
import com.example.todo.domain.repository.TaskRepository
import javax.inject.Inject

class DeleteTaskUseCase @Inject constructor(
    private val repository: TaskRepository,
) {

    suspend operator fun invoke(task: Task) = repository.deleteTask(task)
}
