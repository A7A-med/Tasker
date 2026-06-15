package com.example.tasker

import android.app.Application
import androidx.room.Room
import com.example.tasker.data.local.TaskDatabase
import com.example.tasker.data.repository.TaskRepositoryImpl
import com.example.tasker.domain.TaskRepository

class TaskerApp : Application() {

    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            TaskDatabase::class.java,
            "task_database"
        ).build()
    }

    val taskRepository: TaskRepository by lazy {
        TaskRepositoryImpl(database.taskDao())
    }
}