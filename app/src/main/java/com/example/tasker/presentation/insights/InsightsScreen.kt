package com.example.tasker.presentation.insights

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.SentimentSatisfiedAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt

private val Indigo700  = Color(0xFF3730A3)
private val Indigo500  = Color(0xFF6366F1)
private val Indigo100  = Color(0xFFE0E7FF)
private val Emerald500 = Color(0xFF10B981)
private val Amber500   = Color(0xFFF59E0B)
private val SlateGray  = Color(0xFF64748B)
private val SlateBg    = Color(0xFFF1F5F9)

@Composable
fun InsightsScreen(
    onNavigateToAddTask: () -> Unit,
    viewModel: InsightsViewModel = viewModel(factory = InsightsViewModel.Factory)
){
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    InsightsContent(
        state = state,
        onRefresh = viewModel::refresh,
        onNavigateToAddTask = onNavigateToAddTask
    )
}

@Composable
fun InsightsContent(
    state: InsightsState,
    onRefresh: () -> Unit = {},
    onNavigateToAddTask: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBg),
    ) {
        when {
            state.isLoading -> FullScreenLoader()
            state.totalTasksCount == 0 -> EmptyState(onNavigateToAddTask)
            else -> Dashboard(state)
        }
    }
}

@Composable
private fun Dashboard(state: InsightsState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Your Insights",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Indigo700,
            ),
        )
        Text(
            text = "Here's how your productivity looks",
            style = MaterialTheme.typography.bodyMedium,
            color = SlateGray,
        )

        Spacer(Modifier.height(4.dp))

        CompletionRingCard(state.completionRate)

        Spacer(Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.Inventory2,
                iconTint = Indigo500,
                iconBackground = Indigo100,
                label = "Total",
                value = state.totalTasksCount.toString(),
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.CheckCircle,
                iconTint = Emerald500,
                iconBackground = Color(0xFFD1FAE5),
                label = "Done",
                value = state.completedTasksCount.toString(),
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.HourglassEmpty,
                iconTint = Amber500,
                iconBackground = Color(0xFFFEF3C7),
                label = "Pending",
                value = state.pendingTasksCount.toString(),
            )
        }

        Spacer(Modifier.height(4.dp))

        BreakdownCard(state)
    }
}

@Composable
private fun CompletionRingCard(completionRate: Float) {
    val animatedProgress = remember { Animatable(0f) }
    LaunchedEffect(completionRate) {
        animatedProgress.animateTo(
            targetValue = completionRate,
            animationSpec = tween(durationMillis = 1000, easing = EaseInOutCubic),
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFF5F3FF), Color.White),
                    )
                )
                .padding(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { 1f },
                        modifier = Modifier.size(160.dp),
                        color = Indigo100,
                        strokeWidth = 14.dp,
                        strokeCap = StrokeCap.Round,
                    )
                    CircularProgressIndicator(
                        progress = { animatedProgress.value },
                        modifier = Modifier.size(160.dp),
                        color = Indigo500,
                        strokeWidth = 14.dp,
                        strokeCap = StrokeCap.Round,
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(animatedProgress.value * 100).roundToInt()}%",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Indigo700,
                                fontSize = 36.sp,
                            ),
                        )
                        Text(
                            text = "complete",
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateGray,
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Completion Rate",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Indigo700,
                    ),
                )
                Text(
                    text = "Keep it up — you're making great progress!",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconTint: Color,
    iconBackground: Color,
    label: String,
    value: String,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconBackground),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
            }

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Indigo700,
                ),
            )

            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SlateGray,
            )
        }
    }
}

@Composable
private fun BreakdownCard(state: InsightsState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "Breakdown",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Indigo700,
                ),
            )

            Spacer(Modifier.height(20.dp))

            BreakdownRow(
                label = "Completed",
                count = state.completedTasksCount,
                total = state.totalTasksCount,
                barColor = Emerald500,
                trackColor = Color(0xFFD1FAE5),
            )

            Spacer(Modifier.height(16.dp))

            BreakdownRow(
                label = "Pending",
                count = state.pendingTasksCount,
                total = state.totalTasksCount,
                barColor = Amber500,
                trackColor = Color(0xFFFEF3C7),
            )
        }
    }
}

@Composable
private fun BreakdownRow(
    label: String,
    count: Int,
    total: Int,
    barColor: Color,
    trackColor: Color,
) {
    val fraction = if (total > 0) count.toFloat() / total else 0f
    val animatedFraction = remember { Animatable(0f) }
    LaunchedEffect(fraction) {
        animatedFraction.animateTo(
            targetValue = fraction,
            animationSpec = tween(800, easing = EaseInOutCubic),
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = Color(0xFF334155),
            )
            Text(
                text = "$count / $total",
                style = MaterialTheme.typography.bodySmall,
                color = SlateGray,
            )
        }

        LinearProgressBar(
            progress = animatedFraction.value,
            barColor = barColor,
            trackColor = trackColor,
        )
    }
}

@Composable
private fun LinearProgressBar(
    progress: Float,
    barColor: Color,
    trackColor: Color,
    height: Dp = 10.dp,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(trackColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(barColor),
        )
    }
}

@Composable
private fun FullScreenLoader() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CircularProgressIndicator(color = Indigo500)
            Text(
                text = "Loading insights…",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateGray,
            )
        }
    }
}

@Composable
private fun EmptyState(onNavigateToAddTask: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp),
        ) {
            Column(
                modifier = Modifier.padding(36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Indigo100),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SentimentSatisfiedAlt,
                        contentDescription = null,
                        tint = Indigo500,
                        modifier = Modifier.size(36.dp),
                    )
                }

                Text(
                    text = "Nothing to measure yet",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Indigo700,
                    ),
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = "Add your first task and your productivity stats will appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateGray,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = onNavigateToAddTask,
                    colors = ButtonDefaults.buttonColors(containerColor = Indigo500),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Add a task", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}