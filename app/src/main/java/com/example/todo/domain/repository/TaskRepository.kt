package com.example.todo.domain.repository

import com.example.todo.domain.model.Task
import com.example.todo.domain.model.TaskCounts
import com.example.todo.domain.model.TaskFilter
import kotlinx.coroutines.flow.Flow

interface TaskRepository {

    fun observeTasks(filter: TaskFilter): Flow<List<Task>>

    fun observeCounts(): Flow<TaskCounts>

    suspend fun getTask(id: Long): Task?

    suspend fun addTask(title: String): Long

    suspend fun toggleTask(id: Long)

    suspend fun deleteTask(task: Task)

    suspend fun restoreTask(task: Task)

    suspend fun updateTask(id: Long, title: String)
}
