package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.body.BodyMeasurementsControlCard
import com.schwarckstudio.lionfitness.ui.components.body.HistoryItemData
import com.schwarckstudio.lionfitness.ui.components.body.MeasurementHistorySection
import com.schwarckstudio.lionfitness.ui.components.body.MeasurementItemData
import com.schwarckstudio.lionfitness.ui.components.body.MetricCard
import com.schwarckstudio.lionfitness.ui.components.body.WeightChartCard
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState

/**
 * Body Measurements Screen with sh.calvin.reorderable drag-and-drop grid.
 * Uses ViewModel for state persistence and integrates with global TopBar.
 */
@Composable
fun BodyMeasurementsScreen(
    modifier: Modifier = Modifier,
    viewModel: BodyMeasurementsViewModel = hiltViewModel()
) {
    val hapticFeedback = LocalHapticFeedback.current
    val uiState by viewModel.uiState.collectAsState()
    
    // Sample data - TODO: Move to ViewModel/Repository
    val weight = "76.8"
    val weightChange = "1.7 kg"
    val isWeightDown = true
    
    val fatPerc = "18.5%"
    val fatChange = "↓ 1.2%"
    val muscle = "34.2kg"
    val muscleChange = "↑ 0.5kg"
    
    val measurementsList = listOf(
        MeasurementItemData(stringResource(R.string.measurement_chest), "108.5", "cm"),
        MeasurementItemData(stringResource(R.string.measurement_waist), "82.0", "cm"),
        MeasurementItemData(stringResource(R.string.measurement_biceps), "38.2", "cm")
    )
    
    val historyList = listOf(
        HistoryItemData(stringResource(R.string.measurement_body_weight), "Hoy, 08:30", "76.8 kg"),
        HistoryItemData(stringResource(R.string.measurement_waist_circumference), "Hoy, 08:35", "82.0 cm"),
        HistoryItemData(stringResource(R.string.measurement_chest_circumference), "Ayer, 18:45", "108.5 cm")
    )
    
    // Configure TopBar dynamically based on edit mode
    val topBarState = com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState.current
    val isEditMode = uiState.isEditMode
    
    // Update TopBar whenever isEditMode changes
    val titleText = stringResource(R.string.body_title)
    
    LaunchedEffect(isEditMode) {
        topBarState.update(
            variant = TopBarVariant.Standard,
            title = titleText,
            rightIcon = if (isEditMode) R.drawable.ic_samsung_check else R.drawable.ic_samsung_more,
            onActionClick = {
                // This is called when user clicks the action button
                // Since the lambda is recreated whenever isEditMode changes,
                // we can use viewModel methods directly
                viewModel.toggleEditMode() // This will save if currently in edit mode
            }
        )
    }
    
    // LazyGrid state
    val lazyGridState = rememberLazyGridState()
    
    // Reorderable state from sh.calvin.reorderable
    val reorderableLazyGridState = rememberReorderableLazyGridState(lazyGridState) { from, to ->
        // Move item via ViewModel
        viewModel.moveItem(from.index, to.index)
        
        // Haptic feedback during drag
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
                start = 16.dp,
                end = 16.dp,
                top = 100.dp,
                bottom = Spacing.massive + Spacing.xxxl
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                items = uiState.sections,
                key = { it.name },
                span = { section -> 
                    GridItemSpan(
                        when (section) {
                            BodySection.WEIGHT_CHART -> 2
                            BodySection.FAT_METRIC -> 1
                            BodySection.MUSCLE_METRIC -> 1
                            BodySection.WATER_METRIC -> 1
                            BodySection.BMI_METRIC -> 1
                            BodySection.MEASUREMENTS_CONTROL -> 2
                            BodySection.HISTORY -> 2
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
                            weight = weight,
                            weightChange = weightChange,
                            isWeightDown = isWeightDown,
                            fatPerc = fatPerc,
                            fatChange = fatChange,
                            muscle = muscle,
                            muscleChange = muscleChange,
                            measurementsList = measurementsList,
                            historyList = historyList
                        )
                    }
                }
            }
        }
    }
}

/**
 * Renders the content for each section type.
 */
@Composable
private fun SectionContent(
    section: BodySection,
    weight: String,
    weightChange: String,
    isWeightDown: Boolean,
    fatPerc: String,
    fatChange: String,
    muscle: String,
    muscleChange: String,
    measurementsList: List<MeasurementItemData>,
    historyList: List<HistoryItemData>
) {
    when (section) {
        BodySection.WEIGHT_CHART -> {
            WeightChartCard(
                currentWeight = weight,
                weightChange = weightChange,
                isWeightDown = isWeightDown,
                modifier = Modifier.fillMaxWidth()
            )
        }
        BodySection.FAT_METRIC -> {
            MetricCard(
                title = stringResource(R.string.body_fat_label),
                value = fatPerc,
                change = fatChange,
                icon = SamsungIcons.WeightScale,
                iconColor = Color(0xFFFF9500),
                modifier = Modifier.fillMaxWidth()
            )
        }
        BodySection.MUSCLE_METRIC -> {
            MetricCard(
                title = stringResource(R.string.body_muscle_label),
                value = muscle,
                change = muscleChange,
                icon = SamsungIcons.BodyComposition,
                iconColor = Color(0xFF007AFF),
                modifier = Modifier.fillMaxWidth()
            )
        }
        BodySection.WATER_METRIC -> {
            MetricCard(
                title = stringResource(R.string.body_water_label),
                value = "52.4%",
                change = "↑ 0.3%",
                icon = SamsungIcons.Sports,
                iconColor = Color(0xFF00C7BE),
                modifier = Modifier.fillMaxWidth()
            )
        }
        BodySection.BMI_METRIC -> {
            MetricCard(
                title = stringResource(R.string.body_bmi_label),
                value = "23.5",
                change = stringResource(R.string.metric_normal),
                icon = SamsungIcons.EnergyScore,
                iconColor = Color(0xFFAF52DE),
                modifier = Modifier.fillMaxWidth()
            )
        }
        BodySection.MEASUREMENTS_CONTROL -> {
            BodyMeasurementsControlCard(
                measurements = measurementsList,
                onClick = { /* Navigate */ },
                modifier = Modifier.fillMaxWidth()
            )
        }
        BodySection.HISTORY -> {
            MeasurementHistorySection(
                historyItems = historyList,
                onViewAllClick = { /* Navigate */ },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
