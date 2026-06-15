package com.example.tasker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.tasker.data.local.dao.TaskDao
import com.example.tasker.data.local.entity.TaskEntity
@Database(entities = [TaskEntity::class], version = 1, exportSchema = false)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}