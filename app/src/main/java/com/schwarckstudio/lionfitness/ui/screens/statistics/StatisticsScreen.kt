package com.schwarckstudio.lionfitness.ui.screens.statistics

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant
import com.schwarckstudio.lionfitness.ui.components.statistics.*
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState

/**
 * Statistics Screen with reorderable grid
 * Charts, progress tracking and performance metrics
 */
@Composable
fun StatisticsScreen(
    modifier: Modifier = Modifier,
    viewModel: StatisticsScreenViewModel = hiltViewModel()
) {
    val hapticFeedback = LocalHapticFeedback.current
    val uiState by viewModel.uiState.collectAsState()
    
    // Sample data
    val volumeData = remember {
        listOf(
            VolumeDataPoint("Pecho", 12500f, Color.Black),
            VolumeDataPoint("Espalda", 14500f, Color(0xFF48484A)),
            VolumeDataPoint("Piernas", 16800f, Color(0xFF636366)),
            VolumeDataPoint("Hombros", 9200f, Color(0xFF8E8E93)),
            VolumeDataPoint("Brazos", 7500f, Color(0xFFAEAEB2))
        )
    }

    val recordsList = remember {
        listOf(
            RecordItemData("Sentadilla", "140 kg", "12 Ene"),
            RecordItemData("Press Banca", "100 kg", "05 Feb"),
            RecordItemData("Peso Muerto", "160 kg", "20 Ene"),
            RecordItemData("Press Militar", "60 kg", "01 Feb")
        )
    }

    val achievementsList = remember {
        listOf(
            AchievementData(
                "Calorías Totales",
                "1,240 kcal quemadas",
                0.85f,
                Color(0xFFFF9500),
                Icons.Rounded.LocalFireDepartment,
                Color(0xFFFFF3E0)
            ),
            AchievementData(
                "Tiempo Activo",
                "4h 30m esta semana",
                0.60f,
                Color(0xFF2196F3),
                SamsungIcons.Time,
                Color(0xFFE3F2FD)
            ),
            AchievementData(
                "Intensidad Media",
                "135 bpm promedio",
                0.92f,
                Color(0xFF00BFA5),
                Icons.Rounded.MonitorHeart,
                Color(0xFFE0F2F1)
            )
        )
    }
    
    // Configure TopBar dynamically based on edit mode
    val topBarState = LocalTopBarState.current
    val isEditMode = uiState.isEditMode
    
    LaunchedEffect(isEditMode) {
        topBarState.update(
            variant = TopBarVariant.Standard,
            title = "Estadísticas",
            rightIcon = if (isEditMode) R.drawable.ic_samsung_check else R.drawable.ic_samsung_more,
            onActionClick = {
                viewModel.toggleEditMode()
            }
        )
    }
    
    // LazyGrid state
    val lazyGridState = rememberLazyGridState()
    
    // Pass scroll offset to TopBar
    LaunchedEffect(lazyGridState.firstVisibleItemScrollOffset) {
        topBarState.scrollOffset = lazyGridState.firstVisibleItemScrollOffset.toFloat()
    }
    
    // Reorderable state
    val reorderableLazyGridState = rememberReorderableLazyGridState(lazyGridState) { from, to ->
        viewModel.moveItem(from.index, to.index)
        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = lazyGridState,
            contentPadding = PaddingValues(
                start = Spacing.screenHorizontal,
                end = Spacing.screenHorizontal,
                top = 100.dp,
                bottom = Spacing.massive + Spacing.xxxl
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                items = uiState.sections,
                key = { it.name },
                span = { section ->
                    GridItemSpan(
                        when (section) {
                            StatisticsSection.TIME_SUMMARY -> 1
                            StatisticsSection.WORKOUTS_SUMMARY -> 1
                            StatisticsSection.WEEKLY_BALANCE -> 2
                            StatisticsSection.BEST_RECORDS -> 2
                            StatisticsSection.CONSISTENCY -> 2
                            StatisticsSection.VOLUME_CHART -> 2
                            StatisticsSection.LOAD_PROGRESS -> 2
                            StatisticsSection.CALORIES_METRIC -> 1
                            StatisticsSection.BPM_METRIC -> 1
                            StatisticsSection.DISTANCE_METRIC -> 1
                            StatisticsSection.SETS_METRIC -> 1
                            StatisticsSection.ACHIEVEMENTS -> 2
                        }
                    )
                }
            ) { section ->
                ReorderableItem(
                    state = reorderableLazyGridState,
                    key = section.name
                ) { isDragging ->
                    val elevation by animateDpAsState(
                        targetValue = if (isDragging) 8.dp else 0.dp,
                        label = "elevation"
                    )
                    
                    Surface(
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                        shadowElevation = elevation,
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .longPressDraggableHandle(
                                onDragStarted = {
                                    if (!uiState.isEditMode) {
                                        viewModel.toggleEditMode()
                                    }
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                                onDragStopped = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            )
                            .animateItem()
                    ) {
                        SectionContent(
                            section = section,
                            volumeData = volumeData,
                            recordsList = recordsList,
                            achievementsList = achievementsList
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionContent(
    section: StatisticsSection,
    volumeData: List<VolumeDataPoint>,
    recordsList: List<RecordItemData>,
    achievementsList: List<AchievementData>
) {
    when (section) {
        StatisticsSection.TIME_SUMMARY -> {
            StatSummaryCard(
                title = "Tiempo Total",
                value = "8h 20m",
                change = "↑ 12%",
                icon = SamsungIcons.Time,
                iconColor = LionTheme.colors.TextPrimary,
                modifier = Modifier.fillMaxWidth()
            )
        }
        StatisticsSection.WORKOUTS_SUMMARY -> {
            StatSummaryCard(
                title = "Entrenamientos",
                value = "12",
                change = "↑ 2",
                icon = SamsungIcons.Workout,
                iconColor = Color(0xFF007AFF),
                modifier = Modifier.fillMaxWidth()
            )
        }
        StatisticsSection.WEEKLY_BALANCE -> {
            WeeklyBalanceCard()
        }
        StatisticsSection.BEST_RECORDS -> {
            BestRecordsCard(records = recordsList)
        }
        StatisticsSection.CONSISTENCY -> {
            ConsistencyCard(
                trainedDays = 12,
                targetDays = 20
            )
        }
        StatisticsSection.VOLUME_CHART -> {
            VolumeChartCard(data = volumeData)
        }
        StatisticsSection.LOAD_PROGRESS -> {
            LoadProgressCard()
        }
        StatisticsSection.CALORIES_METRIC -> {
            StatSummaryCard(
                title = "Calorías",
                value = "2.4k",
                change = "↑ 340",
                icon = Icons.Rounded.LocalFireDepartment,
                iconColor = Color(0xFFFF9500),
                modifier = Modifier.fillMaxWidth()
            )
        }
        StatisticsSection.BPM_METRIC -> {
            com.schwarckstudio.lionfitness.ui.components.body.MetricCard(
                title = "BPM Promedio",
                value = "145",
                change = "↑ 5 bpm",
                icon = Icons.Rounded.MonitorHeart,
                iconColor = Color(0xFFF44336),
                modifier = Modifier.fillMaxWidth()
            )
        }
        StatisticsSection.DISTANCE_METRIC -> {
            com.schwarckstudio.lionfitness.ui.components.body.MetricCard(
                title = "Distancia",
                value = "12.5 km",
                change = "↑ 2.3 km",
                icon = SamsungIcons.Sports,
                iconColor = Color(0xFF00BFA5),
                modifier = Modifier.fillMaxWidth()
            )
        }
        StatisticsSection.SETS_METRIC -> {
            com.schwarckstudio.lionfitness.ui.components.body.MetricCard(
                title = "Sets Totales",
                value = "284",
                change = "↑ 32",
                icon = SamsungIcons.Workout,
                iconColor = Color(0xFF9C27B0),
                modifier = Modifier.fillMaxWidth()
            )
        }
        StatisticsSection.ACHIEVEMENTS -> {
            WeeklyAchievementsList(achievements = achievementsList)
        }
    }
}

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun PreviewStatisticsScreen() {
    LionFitnessTheme {
        // Preview without ViewModel
    }
}
