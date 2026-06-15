package com.example.tasker.presentation.task_form

data class TaskFormState(
    val title: String = "",
    val description: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDate: String? = null,
    val isEditing: Boolean = false,
    val titleError: String? = null,
    val isSaving: Boolean = false,
)

enum class TaskPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
}