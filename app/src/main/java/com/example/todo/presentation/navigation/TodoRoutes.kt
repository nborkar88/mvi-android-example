package com.example.todo.presentation.navigation

object TodoRoutes {
    const val LIST = "tasks"
    const val EDIT = "tasks/{taskId}"
    const val ARG_TASK_ID = "taskId"

    fun edit(taskId: Long): String = "tasks/$taskId"
}
