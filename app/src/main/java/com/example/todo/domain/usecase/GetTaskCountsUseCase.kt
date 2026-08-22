package com.example.todo.domain.usecase

import com.example.todo.domain.model.TaskCounts
import com.example.todo.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTaskCountsUseCase @Inject constructor(
    private val repository: TaskRepository,
) {

    operator fun invoke(): Flow<TaskCounts> = repository.observeCounts()
}
