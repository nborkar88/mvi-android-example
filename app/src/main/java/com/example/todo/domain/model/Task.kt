package com.example.todo.domain.model

data class Task(
    val id: Long = 0L,
    val title: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)
