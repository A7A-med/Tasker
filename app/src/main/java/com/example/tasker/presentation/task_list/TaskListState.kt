package com.example.tasker.presentation.task_list

import com.example.tasker.domain.Task

enum class TaskFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    COMPLETED("Completed")
}

data class TaskListState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedFilter: TaskFilter = TaskFilter.ALL
) {

    val filteredTasks: List<Task>
        get() = when (selectedFilter) {
            TaskFilter.ALL -> tasks
            TaskFilter.ACTIVE -> tasks.filter { !it.isCompleted }
            TaskFilter.COMPLETED -> tasks.filter { it.isCompleted }
        }

    val isEmpty: Boolean
        get() = !isLoading && filteredTasks.isEmpty()
}