package com.example.todo.domain.usecase

import com.example.todo.domain.model.Task
import com.example.todo.domain.model.TaskFilter
import com.example.todo.domain.repository.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

class GetTasksUseCase @Inject constructor(
    private val repository: TaskRepository,
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(filterFlow: Flow<TaskFilter>): Flow<List<Task>> =
        filterFlow.flatMapLatest { repository.observeTasks(it) }
}
