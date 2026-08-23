package com.example.todo.data.repository

import com.example.todo.data.local.TaskDao
import com.example.todo.data.mapper.toDomain
import com.example.todo.data.mapper.toEntity
import com.example.todo.domain.model.Task
import com.example.todo.domain.model.TaskCounts
import com.example.todo.domain.model.TaskFilter
import com.example.todo.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val dao: TaskDao,
) : TaskRepository {

    override fun observeTasks(filter: TaskFilter): Flow<List<Task>> =
        when (filter) {
            TaskFilter.ALL -> dao.observeAll()
            TaskFilter.ACTIVE -> dao.observeActive()
            TaskFilter.COMPLETED -> dao.observeCompleted()
        }.map { entities -> entities.map { it.toDomain() } }

    override fun observeCounts(): Flow<TaskCounts> =
        dao.observeAll().map { list ->
            TaskCounts(
                total = list.size,
                active = list.count { !it.isCompleted },
                completed = list.count { it.isCompleted },
            )
        }

    override suspend fun getTask(id: Long): Task? = dao.getById(id)?.toDomain()

    override suspend fun addTask(title: String): Long =
        dao.insert(Task(title = title).toEntity())

    override suspend fun toggleTask(id: Long) {
        val entity = dao.getById(id) ?: return
        dao.setCompleted(id, !entity.isCompleted)
    }

    override suspend fun deleteTask(task: Task) = dao.delete(task.toEntity())

    override suspend fun restoreTask(task: Task) {
        dao.insert(task.toEntity())
    }

    override suspend fun updateTask(id: Long, title: String) {
        val entity = dao.getById(id) ?: return
        dao.update(entity.copy(title = title))
    }
}
