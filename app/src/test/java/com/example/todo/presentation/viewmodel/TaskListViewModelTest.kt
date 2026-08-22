package com.example.todo.presentation.viewmodel

import app.cash.turbine.test
import com.example.todo.domain.model.Task
import com.example.todo.domain.model.TaskCounts
import com.example.todo.domain.usecase.AddTaskUseCase
import com.example.todo.domain.usecase.DeleteTaskUseCase
import com.example.todo.domain.usecase.GetTaskCountsUseCase
import com.example.todo.domain.usecase.GetTasksUseCase
import com.example.todo.domain.usecase.ToggleTaskUseCase
import com.example.todo.domain.usecase.UndoDeleteUseCase
import com.example.todo.presentation.contract.TaskListEffect
import com.example.todo.presentation.contract.TaskListIntent
import com.example.todo.presentation.contract.TaskUiModel
import com.example.todo.presentation.contract.toDomain
import com.example.todo.util.MainDispatcherRule
import io.mockk.any
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getTasks: GetTasksUseCase = mockk()
    private val getTaskCounts: GetTaskCountsUseCase = mockk()
    private val addTask: AddTaskUseCase = mockk()
    private val toggleTask: ToggleTaskUseCase = mockk()
    private val deleteTask: DeleteTaskUseCase = mockk()
    private val undoDelete: UndoDeleteUseCase = mockk()

    @Before
    fun setUp() {
        every { getTasks(any()) } returns flowOf(emptyList<Task>())
        every { getTaskCounts() } returns flowOf(TaskCounts())
    }

    private fun createViewModel() = TaskListViewModel(
        getTasks = getTasks,
        getTaskCounts = getTaskCounts,
        addTask = addTask,
        toggleTask = toggleTask,
        deleteTask = deleteTask,
        undoDelete = undoDelete,
    )

    @Test
    fun `addTask emits ShowSnackbar and clears input`() {
        runTest(mainDispatcherRule.testDispatcher) {
            coEvery { addTask(any()) } returns 1L
            val viewModel = createViewModel()

            viewModel.effect.test {
                viewModel.onIntent(TaskListIntent.AddTask("Buy milk"))

                assertEquals(TaskListEffect.ShowSnackbar("Task added"), awaitItem())
                assertEquals("", viewModel.state.value.addTaskText)
                assertFalse(viewModel.state.value.isAddEnabled)

                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    @Test
    fun `addTextChanged updates text and isAddEnabled`() {
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onIntent(TaskListIntent.AddTextChanged("   "))
            assertFalse(viewModel.state.value.isAddEnabled)

            viewModel.onIntent(TaskListIntent.AddTextChanged("Buy milk"))
            assertTrue(viewModel.state.value.isAddEnabled)
            assertEquals("Buy milk", viewModel.state.value.addTaskText)
        }
    }

    @Test
    fun `deleteTask sets pendingDeletedTask and emits snackbar`() {
        runTest(mainDispatcherRule.testDispatcher) {
            coJustRun { deleteTask(any()) }
            val viewModel = createViewModel()
            val task = TaskUiModel(id = 1L, title = "Buy milk", isCompleted = false, createdAt = 0L)

            viewModel.effect.test {
                viewModel.onIntent(TaskListIntent.DeleteTask(task))

                assertEquals(
                    TaskListEffect.ShowSnackbar("Task deleted", actionLabel = "Undo"),
                    awaitItem(),
                )
                assertEquals(task, viewModel.state.value.pendingDeletedTask)

                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    @Test
    fun `undoDelete restores pending task and clears it`() {
        runTest(mainDispatcherRule.testDispatcher) {
            coJustRun { deleteTask(any()) }
            coJustRun { undoDelete(any()) }
            val viewModel = createViewModel()
            val task = TaskUiModel(id = 1L, title = "Buy milk", isCompleted = false, createdAt = 0L)

            viewModel.onIntent(TaskListIntent.DeleteTask(task))
            advanceUntilIdle()
            assertEquals(task, viewModel.state.value.pendingDeletedTask)

            viewModel.onIntent(TaskListIntent.UndoDelete)
            advanceUntilIdle()

            coVerify { undoDelete(task.toDomain()) }
            assertNull(viewModel.state.value.pendingDeletedTask)
        }
    }
}
