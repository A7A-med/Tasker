package com.example.tasker.presentation.task_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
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

sealed interface TaskListEffect {
    data object NavigateToAddTask : TaskListEffect
    data class ShowSnackbar(val message: String) : TaskListEffect
}

class TaskListViewModel(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TaskListState())
    val state: StateFlow<TaskListState> = _state.asStateFlow()

    private val _effects = Channel<TaskListEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        loadTasks()
    }

    fun onEvent(event: TaskListEvent) {
        when (event) {
            is TaskListEvent.OnTaskCheckedChange -> handleCheckedChange(event)
            is TaskListEvent.OnDeleteTask        -> handleDeleteTask(event)
            is TaskListEvent.OnFilterSelected    -> handleFilterSelected(event)
            is TaskListEvent.OnAddTaskClick      -> handleAddTask()
            is TaskListEvent.OnRefresh           -> loadTasks()
            is TaskListEvent.OnErrorDismissed    -> clearError()
        }
    }

    private fun handleCheckedChange(event: TaskListEvent.OnTaskCheckedChange) {
        viewModelScope.launch {
            val currentTask = taskRepository.getTaskById(event.taskId)
            currentTask?.let { task ->
                val updatedTask = task.copy(isCompleted = event.checked)
                taskRepository.updateTask(task.id, updatedTask)
                loadTasks()
            }
        }
    }

    private fun handleDeleteTask(event: TaskListEvent.OnDeleteTask) {
        viewModelScope.launch {
            val currentTask = taskRepository.getTaskById(event.taskId)
            val taskTitle = currentTask?.title ?: "Task"

            taskRepository.deleteTask(event.taskId)

            loadTasks()

            _effects.send(TaskListEffect.ShowSnackbar("\"$taskTitle\" deleted"))
        }
    }

    private fun handleFilterSelected(event: TaskListEvent.OnFilterSelected) {
        _state.update { it.copy(selectedFilter = event.filter) }
    }

    private fun handleAddTask() {
        viewModelScope.launch {
            _effects.send(TaskListEffect.NavigateToAddTask)
        }
    }

    private fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    private fun loadTasks() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                taskRepository.getTasks().collect { tasksList ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            tasks = tasksList
                        )
                    }
                }
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Failed to load tasks"
                    )
                }
            }
        }
    }
    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TaskerApp
                return TaskListViewModel(
                    taskRepository = application.taskRepository
                ) as T
            }
        }
    }
}