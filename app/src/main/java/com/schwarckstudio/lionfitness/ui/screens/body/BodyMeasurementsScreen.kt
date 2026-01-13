package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.body.BodyMeasurementsControlCard
import com.schwarckstudio.lionfitness.ui.components.body.HistoryItemData
import com.schwarckstudio.lionfitness.ui.components.body.MeasurementHistorySection
import com.schwarckstudio.lionfitness.ui.components.body.MeasurementItemData
import com.schwarckstudio.lionfitness.ui.components.body.MetricCard
import com.schwarckstudio.lionfitness.ui.components.body.WeightChartCard
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState

/**
 * Widget data model for the Body dashboard.
 */
data class BodyDashboardWidget(
    val id: String,
    val type: BodyWidgetType,
    val span: Int // 1 or 2 columns
)

enum class BodyWidgetType {
    WEIGHT_CHART,
    FAT_METRIC,
    MUSCLE_METRIC,
    BODY_CONTROLS,
    HISTORY
}

/**
 * Body Measurements Screen with sh.calvin.reorderable drag-and-drop grid.
 */
@Composable
fun BodyMeasurementsScreen(
    modifier: Modifier = Modifier
) {
    val hapticFeedback = LocalHapticFeedback.current
    
    // Sample data
    val weight = "76.8"
    val weightChange = "1.7 kg"
    val isWeightDown = true
    
    val fatPerc = "18.5%"
    val fatChange = "↓ 1.2%"
    val muscle = "34.2kg"
    val muscleChange = "↑ 0.5kg"
    
    val measurementsList = remember {
        listOf(
            MeasurementItemData("PECHO", "108.5", "cm"),
            MeasurementItemData("CINTURA", "82.0", "cm"),
            MeasurementItemData("BÍCEPS", "38.2", "cm")
        )
    }
    
    val historyList = remember {
        listOf(
            HistoryItemData("Peso Corporal", "Hoy, 08:30", "76.8 kg"),
            HistoryItemData("Perímetro Cintura", "Hoy, 08:35", "82.0 cm"),
            HistoryItemData("Perímetro Pecho", "Ayer, 18:45", "108.5 cm")
        )
    }
    
    // Widget list - mutable state
    var widgets by remember {
        mutableStateOf(
            listOf(
                BodyDashboardWidget("1", BodyWidgetType.WEIGHT_CHART, 2),
                BodyDashboardWidget("2", BodyWidgetType.FAT_METRIC, 1),
                BodyDashboardWidget("3", BodyWidgetType.MUSCLE_METRIC, 1),
                BodyDashboardWidget("4", BodyWidgetType.BODY_CONTROLS, 2),
                BodyDashboardWidget("5", BodyWidgetType.HISTORY, 2)
            )
        )
    }
    
    var isEditMode by remember { mutableStateOf(false) }
    
    // LazyGrid state
    val lazyGridState = rememberLazyGridState()
    
    // Reorderable state from sh.calvin.reorderable
    val reorderableLazyGridState = rememberReorderableLazyGridState(lazyGridState) { from, to ->
        // Swap items
        widgets = widgets.toMutableList().apply {
            add(to.index, removeAt(from.index))
        }
        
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
                items = widgets,
                key = { it.id },
                span = { widget -> GridItemSpan(widget.span) }
            ) { widget ->
                ReorderableItem(
                    state = reorderableLazyGridState,
                    key = widget.id
                ) { isDragging ->
                    val elevation by animateDpAsState(
                        targetValue = if (isDragging) 8.dp else 0.dp,
                        label = "elevation"
                    )
                    
                    Surface(
                        shadowElevation = elevation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .longPressDraggableHandle(
                                onDragStarted = {
                                    isEditMode = true
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                                onDragStopped = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            )
                            .animateItem()
                    ) {
                        WidgetContent(
                            widget = widget,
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
        
        // Save FAB
        if (isEditMode) {
            FloatingActionButton(
                onClick = { 
                    isEditMode = false
                    // TODO: Save order to repository
                },
                containerColor = LionTheme.colors.Primary,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .padding(bottom = Spacing.massive)
            ) {
                Icon(Icons.Default.Check, contentDescription = "Save Order")
            }
        }
    }
}

/**
 * Renders the content for each widget type.
 */
@Composable
private fun WidgetContent(
    widget: BodyDashboardWidget,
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
    when (widget.type) {
        BodyWidgetType.WEIGHT_CHART -> {
            WeightChartCard(
                currentWeight = weight,
                weightChange = weightChange,
                isWeightDown = isWeightDown,
                modifier = Modifier.fillMaxWidth()
            )
        }
        BodyWidgetType.FAT_METRIC -> {
            MetricCard(
                title = "Grasa Corporal",
                value = fatPerc,
                change = fatChange,
                icon = SamsungIcons.WeightScale,
                iconColor = Color(0xFFFF9500),
                modifier = Modifier.fillMaxWidth()
            )
        }
        BodyWidgetType.MUSCLE_METRIC -> {
            MetricCard(
                title = "Masa Muscular",
                value = muscle,
                change = muscleChange,
                icon = SamsungIcons.BodyComposition,
                iconColor = Color(0xFF007AFF),
                modifier = Modifier.fillMaxWidth()
            )
        }
        BodyWidgetType.BODY_CONTROLS -> {
            BodyMeasurementsControlCard(
                measurements = measurementsList,
                onClick = { /* Navigate */ },
                modifier = Modifier.fillMaxWidth()
            )
        }
        BodyWidgetType.HISTORY -> {
            MeasurementHistorySection(
                historyItems = historyList,
                onViewAllClick = { /* Navigate */ },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
