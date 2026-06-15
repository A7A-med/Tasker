package com.example.tasker.presentation.task_form

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val DATE_FORMATTER = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
    timeZone = TimeZone.getTimeZone("UTC")
}

@Composable
fun TaskFormRoute(
    onBack: () -> Unit,
    viewModel: TaskFormViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = TaskFormViewModel.Factory
    ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is TaskFormViewModel.TaskFormEffect.NavigateBack -> onBack()
                is TaskFormViewModel.TaskFormEffect.ShowSnackbar ->
                    snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    TaskFormScreen(
        state             = state,
        snackbarHostState = snackbarHostState,
        onEvent           = viewModel::onEvent,
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFormScreen(
    state: TaskFormState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onEvent: (TaskFormEvent) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        rememberTopAppBarState()
    )
    val screenTitle = if (state.isEditing) "Edit Task" else "New Task"

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .navigationBarsPadding(),
        topBar = {
            LargeTopAppBar(
                title = { Text(screenTitle) },
                navigationIcon = {
                    IconButton(onClick = { onEvent(TaskFormEvent.OnBackClick) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back",
                        )
                    }
                },
                actions = {
                    SaveButton(
                        isSaving = state.isSaving,
                        onClick  = { onEvent(TaskFormEvent.OnSaveClick) },
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        TaskFormContent(
            state   = state,
            onEvent = onEvent,
            modifier = Modifier.padding(innerPadding),
        )
    }
}


@Composable
private fun TaskFormContent(
    state: TaskFormState,
    onEvent: (TaskFormEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        TitleField(
            value    = state.title,
            error    = state.titleError,
            onChange = { onEvent(TaskFormEvent.OnTitleChange(it)) },
        )

        DescriptionField(
            value    = state.description,
            onChange = { onEvent(TaskFormEvent.OnDescriptionChange(it)) },
        )

        PrioritySelector(
            selected = state.priority,
            onChange = { onEvent(TaskFormEvent.OnPriorityChange(it)) },
        )

        DueDateField(
            value    = state.dueDate,
            onChange = { onEvent(TaskFormEvent.OnDateChange(it)) },
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun TitleField(
    value: String,
    error: String?,
    onChange: (String) -> Unit,
) {
    Column {
        OutlinedTextField(
            value         = value,
            onValueChange = onChange,
            modifier      = Modifier.fillMaxWidth(),
            label         = { Text("Title") },
            placeholder   = { Text("What needs to be done?") },
            isError       = error != null,
            singleLine    = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction      = ImeAction.Next,
            ),
            trailingIcon  = {
                if (value.isNotEmpty()) {
                    IconButton(onClick = { onChange("") }) {
                        Icon(
                            imageVector        = Icons.Default.Close,
                            contentDescription = "Clear title",
                        )
                    }
                }
            },
        )
        AnimatedVisibility(
            visible = error != null,
            enter   = expandVertically(),
            exit    = shrinkVertically(),
        ) {
            Text(
                text   = error.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp),
            )
        }
    }
}

@Composable
private fun DescriptionField(
    value: String,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value         = value,
        onValueChange = onChange,
        modifier      = Modifier
            .fillMaxWidth()
            .height(140.dp),
        label         = { Text("Description") },
        placeholder   = { Text("Add more details (optional)") },
        maxLines      = 6,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction      = ImeAction.Default,
        ),
    )
}

@Composable
private fun PrioritySelector(
    selected: TaskPriority,
    onChange: (TaskPriority) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text   = "Priority",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier            = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TaskPriority.entries.forEach { priority ->
                PriorityChip(
                    priority = priority,
                    selected = priority == selected,
                    onClick  = { onChange(priority) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun PriorityChip(
    priority: TaskPriority,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = when (priority) {
        TaskPriority.LOW    -> MaterialTheme.colorScheme.tertiaryContainer
        TaskPriority.MEDIUM -> MaterialTheme.colorScheme.secondaryContainer
        TaskPriority.HIGH   -> MaterialTheme.colorScheme.errorContainer
    }
    val labelColor = when (priority) {
        TaskPriority.LOW    -> MaterialTheme.colorScheme.onTertiaryContainer
        TaskPriority.MEDIUM -> MaterialTheme.colorScheme.onSecondaryContainer
        TaskPriority.HIGH   -> MaterialTheme.colorScheme.onErrorContainer
    }

    FilterChip(
        selected = selected,
        onClick  = onClick,
        label    = {
            Text(
                text = priority.label
            )
        },
        leadingIcon = if (selected) {
            { Icon(Icons.Default.Check, contentDescription = null) }
        } else null,
        colors  = FilterChipDefaults.filterChipColors(
            selectedContainerColor    = containerColor,
            selectedLabelColor        = labelColor,
            selectedLeadingIconColor  = labelColor,
        ),
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DueDateField(
    value: String?,
    onChange: (String?) -> Unit,
) {
    var showPicker by remember { mutableStateOf(false) }

    val initialMillis = remember(value) {
        value?.let {
            runCatching {
                DATE_FORMATTER.parse(it)?.time
            }.getOrNull()
        }
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    OutlinedTextField(
        value         = value ?: "",
        onValueChange = {},
        modifier      = Modifier.fillMaxWidth(),
        label         = { Text("Due Date") },
        placeholder   = { Text("No due date set") },
        readOnly      = true,
        singleLine    = true,
        trailingIcon  = {
            Row {
                IconButton(onClick = { showPicker = true }) {
                    Icon(
                        imageVector        = Icons.Default.CalendarToday,
                        contentDescription = "Pick a due date",
                    )
                }
                if (value != null) {
                    IconButton(onClick = { onChange(null) }) {
                        Icon(
                            imageVector        = Icons.Default.Close,
                            contentDescription = "Clear due date",
                        )
                    }
                }
            }
        },
    )

    if (showPicker) {
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton    = {
                TextButton(
                    onClick = {
                        showPicker = false
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val isoDate = DATE_FORMATTER.format(Date(millis))
                            onChange(isoDate)
                        }
                    }
                ) { Text("OK") }
            },
            dismissButton    = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun SaveButton(
    isSaving: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick  = onClick,
        enabled  = !isSaving,
        modifier = Modifier.padding(end = 8.dp),
    ) {
        Icon(
            imageVector        = Icons.Default.Check,
            contentDescription = null,
        )
        Text(
            text     = if (isSaving) "Saving…" else "Save",
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}