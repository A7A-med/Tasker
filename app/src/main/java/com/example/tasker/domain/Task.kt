package com.example.tasker.domain

import kotlinx.coroutines.flow.Flow
data class Task(
    val id: String,
    val title: String,
    val description: String,
    val priority: String,
    val dueDate: String?,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
interface TaskRepository {
    fun getTasks(): Flow<List<Task>>

    suspend fun getTaskById(id: String): Task?
    suspend fun createTask(task: Task)
    suspend fun updateTask(id: String, task: Task)
    suspend fun deleteTask(id: String)
}