package com.example.todo.domain.usecase

import com.example.todo.domain.model.Task
import com.example.todo.domain.repository.TaskRepository
import javax.inject.Inject

class UndoDeleteUseCase @Inject constructor(
    private val repository: TaskRepository,
) {

    suspend operator fun invoke(task: Task) = repository.restoreTask(task)
}
