package com.example.todo.domain.usecase

import com.example.todo.domain.repository.TaskRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddTaskUseCaseTest {

    private val repository: TaskRepository = mockk()
    private val useCase = AddTaskUseCase(repository)

    @Test
    fun `invoke trims title and delegates to repository`() {
        runTest {
            coEvery { repository.addTask("Buy milk") } returns 42L

            val id = useCase("  Buy milk  ")

            assertEquals(42L, id)
            coVerify { repository.addTask("Buy milk") }
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `invoke throws when title is blank`() {
        runTest {
            useCase("   ")
        }
    }
}
