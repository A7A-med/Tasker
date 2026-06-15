package com.example.tasker.presentation.task_form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.tasker.TaskerApp
import com.example.tasker.domain.Task
import com.example.tasker.domain.TaskRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class TaskFormViewModel(
    private val taskRepository: TaskRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val taskId: String? = savedStateHandle["taskId"]

    // UI State
    private val _state = MutableStateFlow(TaskFormState(isEditing = taskId != null))
    val state: StateFlow<TaskFormState> = _state.asStateFlow()

    // One-shot effects
    private val _effects = Channel<TaskFormEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        if (taskId != null) loadTask(taskId)
    }

    private fun loadTask(id: String) {
        viewModelScope.launch {
            val task = taskRepository.getTaskById(id)
            if (task != null) {
                _state.update {
                    it.copy(
                        title = task.title,
                        description = task.description,
                        priority = TaskPriority.valueOf(task.priority),
                        dueDate = task.dueDate
                    )
                }
            }
        }
    }

    fun onEvent(event: TaskFormEvent) {
        when (event) {
            is TaskFormEvent.OnTitleChange       -> onTitleChange(event.value)
            is TaskFormEvent.OnDescriptionChange -> onDescriptionChange(event.value)
            is TaskFormEvent.OnPriorityChange    -> onPriorityChange(event.priority)
            is TaskFormEvent.OnDateChange        -> onDateChange(event.isoDate)
            TaskFormEvent.OnSaveClick            -> onSaveClick()
            TaskFormEvent.OnBackClick            -> onBackClick()
        }
    }

    private fun onTitleChange(value: String) {
        _state.update {
            it.copy(
                title = value,
                titleError = if (value.isNotBlank()) null else it.titleError,
            )
        }
    }

    private fun onDescriptionChange(value: String) {
        _state.update { it.copy(description = value) }
    }

    private fun onPriorityChange(priority: TaskPriority) {
        _state.update { it.copy(priority = priority) }
    }

    private fun onDateChange(isoDate: String?) {
        _state.update { it.copy(dueDate = isoDate) }
    }

    private fun onSaveClick() {
        if (!validate()) return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }

            val current = _state.value
            runCatching {
                val task = Task(
                    id = taskId ?: UUID.randomUUID().toString(),
                    title = current.title,
                    description = current.description,
                    priority = current.priority.name,
                    dueDate = current.dueDate,
                    isCompleted = false
                )

                if (current.isEditing) {
                    taskRepository.updateTask(taskId!!, task)
                } else {
                    taskRepository.createTask(task)
                }
            }.onSuccess {
                _state.update { it.copy(isSaving = false) }
                _effects.send(TaskFormEffect.NavigateBack)
                val message = if (current.isEditing) "Task updated" else "Task created"
                _effects.send(TaskFormEffect.ShowSnackbar(message))
            }.onFailure { error ->
                _state.update { it.copy(isSaving = false) }
                _effects.send(
                    TaskFormEffect.ShowSnackbar(error.message ?: "Something went wrong")
                )
            }
        }
    }

    private fun onBackClick() {
        viewModelScope.launch { _effects.send(TaskFormEffect.NavigateBack) }
    }

    private fun validate(): Boolean {
        val titleError = when {
            _state.value.title.isBlank() -> "Title cannot be empty"
            _state.value.title.length > 120 -> "Title must be 120 characters or fewer"
            else -> null
        }

        _state.update { it.copy(titleError = titleError) }
        return titleError == null
    }

    sealed interface TaskFormEffect {
        data object NavigateBack : TaskFormEffect
        data class ShowSnackbar(val message: String) : TaskFormEffect
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TaskerApp
                val savedStateHandle = extras.createSavedStateHandle()

                return TaskFormViewModel(
                    taskRepository = application.taskRepository,
                    savedStateHandle = savedStateHandle
                ) as T
            }
        }
    }
}