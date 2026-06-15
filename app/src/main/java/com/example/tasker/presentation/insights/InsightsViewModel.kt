package com.example.tasker.presentation.insights

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tasker.TaskerApp
import com.example.tasker.domain.TaskRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.count
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InsightsViewModel(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InsightsState(isLoading = true))
    val uiState: StateFlow<InsightsState> = _uiState.asStateFlow()

    init {
        loadInsights()
    }

    private fun loadInsights() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                taskRepository.getTasks().collect { tasks ->
                    val total = tasks.size
                    val completed = tasks.count { it.isCompleted }
                    val pending = total - completed
                    val rate = if (total > 0) completed.toFloat() / total.toFloat() else 0f

                    _uiState.update {
                        InsightsState(
                            totalTasksCount = total,
                            completedTasksCount = completed,
                            pendingTasksCount = pending,
                            completionRate = rate,
                            isLoading = false
                        )
                    }
                }
            } catch (error: Exception) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun refresh() {
        _uiState.update { InsightsState(isLoading = true) }
        loadInsights()
    }
    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return object : ViewModelProvider.Factory {
                }.create(modelClass)
            }

            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: androidx.lifecycle.viewmodel.CreationExtras
            ): T {
                val application = extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TaskerApp
                return InsightsViewModel(
                    taskRepository = application.taskRepository
                ) as T
            }
        }
    }
}