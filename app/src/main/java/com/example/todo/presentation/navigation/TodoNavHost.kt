package com.example.todo.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todo.presentation.screen.TaskEditScreen
import com.example.todo.presentation.screen.TaskListScreen

@Composable
fun TodoNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = TodoRoutes.LIST,
    ) {
        composable(TodoRoutes.LIST) {
            TaskListScreen(
                onNavigateToEdit = { taskId -> navController.navigate(TodoRoutes.edit(taskId)) },
            )
        }
        composable(
            route = TodoRoutes.EDIT,
            arguments = listOf(
                navArgument(TodoRoutes.ARG_TASK_ID) { type = NavType.LongType },
            ),
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong(TodoRoutes.ARG_TASK_ID) ?: -1L
            TaskEditScreen(
                taskId = taskId,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
