package com.example.todo.presentation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todo.R
import com.example.todo.presentation.components.AddTaskBar
import com.example.todo.presentation.components.CountSummaryRow
import com.example.todo.presentation.components.EmptyStateView
import com.example.todo.presentation.components.FilterChipsRow
import com.example.todo.presentation.components.TaskItem
import com.example.todo.presentation.contract.TaskListEffect
import com.example.todo.presentation.contract.TaskListIntent
import com.example.todo.presentation.viewmodel.TaskListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    onNavigateToEdit: (Long) -> Unit,
    viewModel: TaskListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.onIntent(TaskListIntent.Load)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is TaskListEffect.ShowSnackbar -> {
                    val result = snackbarHostState.showSnackbar(
                        message = effect.message,
                        actionLabel = effect.actionLabel,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.onIntent(TaskListIntent.UndoDelete)
                    }
                }

                is TaskListEffect.NavigateToEdit -> onNavigateToEdit(effect.taskId)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            AddTaskBar(
                value = state.addTaskText,
                enabled = state.isAddEnabled,
                onValueChange = { viewModel.onIntent(TaskListIntent.AddTextChanged(it)) },
                onAdd = { title ->
                    viewModel.onIntent(TaskListIntent.AddTask(title))
                    viewModel.onIntent(TaskListIntent.ClearAddText)
                },
            )
            FilterChipsRow(
                selected = state.filter,
                onSelect = { viewModel.onIntent(TaskListIntent.SetFilter(it)) },
            )
            CountSummaryRow(
                total = state.totalCount,
                active = state.activeCount,
                completed = state.completedCount,
            )
            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.tasks.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        EmptyStateView(filter = state.filter)
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        items(state.tasks, key = { it.id }) { task ->
                            TaskItem(
                                task = task,
                                onToggle = { viewModel.onIntent(TaskListIntent.ToggleTask(it)) },
                                onDelete = { viewModel.onIntent(TaskListIntent.DeleteTask(it)) },
                                onEdit = { viewModel.onIntent(TaskListIntent.EditTask(it)) },
                            )
                        }
                    }
                }
            }
        }
    }
}
