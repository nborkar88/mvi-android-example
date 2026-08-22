package com.example.todo.data.mapper

import com.example.todo.data.local.TaskEntity
import com.example.todo.domain.model.Task

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    isCompleted = isCompleted,
    createdAt = createdAt,
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    isCompleted = isCompleted,
    createdAt = createdAt,
)
