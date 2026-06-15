package com.example.tasker.data.mapper

import com.example.tasker.data.local.entity.TaskEntity
import com.example.tasker.domain.Task

fun TaskEntity.toDomain(): Task {
    return Task(
        id = id,
        title = title,
        description = description,
        priority = priority,
        dueDate = dueDate,
        isCompleted = isCompleted,
        createdAt = createdAt
    )
}

fun Task.toEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        title = title,
        description = description,
        priority = priority,
        dueDate = dueDate,
        isCompleted = isCompleted,
        createdAt = createdAt
    )
}