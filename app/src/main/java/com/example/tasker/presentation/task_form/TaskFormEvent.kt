package com.example.tasker.presentation.task_form
sealed interface TaskFormEvent {

    data class OnTitleChange(val value: String) : TaskFormEvent
    data class OnDescriptionChange(val value: String) : TaskFormEvent
    data class OnPriorityChange(val priority: TaskPriority) : TaskFormEvent
    data class OnDateChange(val isoDate: String?) : TaskFormEvent
    data object OnSaveClick : TaskFormEvent
    data object OnBackClick : TaskFormEvent
}