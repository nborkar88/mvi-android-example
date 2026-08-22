package com.example.todo.data.mapper

import com.example.todo.data.local.TaskEntity
import com.example.todo.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskMapperTest {

    @Test
    fun `entity to domain maps all fields`() {
        val entity = TaskEntity(
            id = 1L,
            title = "Buy milk",
            isCompleted = true,
            createdAt = 123L,
        )

        assertEquals(
            Task(id = 1L, title = "Buy milk", isCompleted = true, createdAt = 123L),
            entity.toDomain(),
        )
    }

    @Test
    fun `domain to entity maps all fields`() {
        val domain = Task(
            id = 2L,
            title = "Walk dog",
            isCompleted = false,
            createdAt = 456L,
        )

        assertEquals(
            TaskEntity(id = 2L, title = "Walk dog", isCompleted = false, createdAt = 456L),
            domain.toEntity(),
        )
    }

    @Test
    fun `round trip preserves values`() {
        val domain = Task(id = 3L, title = "Read", isCompleted = true, createdAt = 789L)

        assertEquals(domain, domain.toEntity().toDomain())
    }
}
