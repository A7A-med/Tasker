package com.example.tasker.presentation.task_list

sealed interface TaskListEvent {

    data class OnTaskCheckedChange(
        val taskId: String,
        val checked: Boolean
    ) : TaskListEvent

    data class OnDeleteTask(val taskId: String) : TaskListEvent
    data class OnFilterSelected(val filter: TaskFilter) : TaskListEvent
    data object OnAddTaskClick : TaskListEvent
    data object OnRefresh : TaskListEvent
    data object OnErrorDismissed : TaskListEvent
}