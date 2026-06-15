package com.example.tasker.presentation.task_list

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tasker.domain.Task

private object Strings {
    const val SCREEN_TITLE         = "My Tasks"
    const val FAB_CONTENT_DESC     = "Add new task"
    const val EMPTY_ALL            = "No tasks yet — tap + to add one"
    const val EMPTY_ACTIVE         = "No active tasks. Great work!"
    const val EMPTY_COMPLETED      = "No completed tasks yet"
    const val DELETE_CONTENT_DESC  = "Delete task"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    onNavigateToAddTask: () -> Unit,
    onNavigateToEditTask: (String) -> Unit,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    viewModel: TaskListViewModel = viewModel(factory = TaskListViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is TaskListEffect.NavigateToAddTask -> onNavigateToAddTask()
                is TaskListEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    TaskListContent(
        state = state,
        snackbarHostState = snackbarHostState,
        isDarkMode = isDarkMode,
        onToggleTheme = onToggleTheme,
        onEvent = viewModel::onEvent,
        onNavigateToEditTask = onNavigateToEditTask
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListContent(
    state: TaskListState,
    snackbarHostState: SnackbarHostState,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onEvent: (TaskListEvent) -> Unit,
    onNavigateToEditTask: (String) -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = Strings.SCREEN_TITLE, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                        Text(text = "${state.filteredTasks.size} task${if (state.filteredTasks.size != 1) "s" else ""}", style = MaterialTheme.typography.bodySmall)
                    }
                },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = null)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onEvent(TaskListEvent.OnAddTaskClick) }, shape = CircleShape) {
                Icon(Icons.Filled.Add, contentDescription = Strings.FAB_CONTENT_DESC)
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            FilterChipRow(state.selectedFilter) { onEvent(TaskListEvent.OnFilterSelected(it)) }

            if (state.isLoading) LoadingIndicator()
            else if (state.isEmpty) EmptyState(state.selectedFilter)
            else TaskList(
                tasks = state.filteredTasks,
                onEvent = onEvent,
                onNavigateToEditTask = onNavigateToEditTask
            )
        }
    }
}

@Composable
private fun FilterChipRow(selectedFilter: TaskFilter, onFilterSelected: (TaskFilter) -> Unit) {
    LazyRow(contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(TaskFilter.entries) { filter ->
            FilterChip(
                selected = filter == selectedFilter,
                onClick = { onFilterSelected(filter) },
                label = { Text(filter.label) }
            )
        }
    }
}

@Composable
private fun TaskList(
    tasks: List<Task>,
    onEvent: (TaskListEvent) -> Unit,
    onNavigateToEditTask: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items = tasks, key = { it.id }) { task ->
            SwipeToDeleteTaskItem(
                task = task,
                onEvent = onEvent,
                onNavigateToEditTask = onNavigateToEditTask
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDeleteTaskItem(
    task: Task,
    onEvent: (TaskListEvent) -> Unit,
    onNavigateToEditTask: (String) -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it == SwipeToDismissBoxValue.EndToStart) {
                onEvent(TaskListEvent.OnDeleteTask(task.id)); true
            } else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = { SwipeDeleteBackground(dismissState) }
    ) {
        TaskCard(
            task = task,
            onEvent = onEvent,
            onTaskClick = { onNavigateToEditTask(task.id) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeDeleteBackground(dismissState: SwipeToDismissBoxState) {
    val color by animateColorAsState(if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant)
    Box(Modifier.fillMaxSize().background(color).padding(20.dp), contentAlignment = Alignment.CenterEnd) {
        Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun TaskCard(
    task: Task,
    onEvent: (TaskListEvent) -> Unit,
    onTaskClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .clickable { onTaskClick() },
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onEvent(TaskListEvent.OnTaskCheckedChange(task.id, it)) }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            PriorityBadge(task.priority)
        }
    }
}

@Composable
private fun PriorityBadge(priority: String) {
    val color = when (priority) {
        "HIGH" -> MaterialTheme.colorScheme.error
        "MEDIUM" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.secondary
    }
    Surface(shape = MaterialTheme.shapes.extraSmall, color = color.copy(0.15f)) {
        Text(text = priority, color = color, modifier = Modifier.padding(8.dp, 3.dp), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun LoadingIndicator() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
private fun EmptyState(filter: TaskFilter) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("No tasks to show for $filter")
    }
}