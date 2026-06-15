package com.example.tasker.presentation.insights
data class InsightsState(
    val totalTasksCount: Int = 0,
    val completedTasksCount: Int = 0,
    val pendingTasksCount: Int = 0,
    val completionRate: Float = 0f,
    val isLoading: Boolean = false,
) {
    val isEmpty: Boolean get() = !isLoading && totalTasksCount == 0
}