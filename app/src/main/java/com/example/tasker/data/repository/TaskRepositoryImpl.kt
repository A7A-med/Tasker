package com.example.tasker.data.repository

import com.example.tasker.data.local.dao.TaskDao
import com.example.tasker.data.mapper.toDomain
import com.example.tasker.data.mapper.toEntity
import com.example.tasker.domain.Task
import com.example.tasker.domain.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepositoryImpl(
    private val taskDao: TaskDao
) : TaskRepository {
    override fun getTasks(): Flow<List<Task>> {
        return taskDao.getAllTasks().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getTaskById(id: String): Task? {
        return taskDao.getTaskById(id)?.toDomain()
    }

    override suspend fun createTask(task: Task) {
        taskDao.insertTask(task.toEntity())
    }

    override suspend fun updateTask(id: String, task: Task) {
        taskDao.insertTask(task.toEntity())
    }

    override suspend fun deleteTask(id: String) {
        taskDao.getTaskById(id)?.let { entity ->
            taskDao.deleteTask(entity)
        }
    }
}