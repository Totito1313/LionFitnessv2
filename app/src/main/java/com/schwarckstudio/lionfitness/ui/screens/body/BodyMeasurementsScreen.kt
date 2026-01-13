package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.body.BodyCompositionRow
import com.schwarckstudio.lionfitness.ui.components.body.BodyMeasurementsControlCard
import com.schwarckstudio.lionfitness.ui.components.body.HistoryItemData
import com.schwarckstudio.lionfitness.ui.components.body.MeasurementHistorySection
import com.schwarckstudio.lionfitness.ui.components.body.MeasurementItemData
import com.schwarckstudio.lionfitness.ui.components.body.WeightChartCard
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Body Measurements Screen
 * Track body measurements and composition
 */
@Composable
fun BodyMeasurementsScreen(
    modifier: Modifier = Modifier
) {
    // Defines sample data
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screenHorizontal)
        ) {
            // Spacer for TopBar
            Spacer(modifier = Modifier.height(100.dp))
            
            // Weight Chart Card
            WeightChartCard(
                currentWeight = weight,
                weightChange = weightChange,
                isWeightDown = isWeightDown,
                modifier = Modifier.fillMaxSize()
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Body Composition Row
            BodyCompositionRow(
                fatPercentage = fatPerc,
                fatChange = fatChange,
                muscleMass = muscle,
                muscleChange = muscleChange
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Measurements Control
            BodyMeasurementsControlCard(
                measurements = measurementsList,
                onClick = { /* Navigate to details */ }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Recent History
            MeasurementHistorySection(
                historyItems = historyList,
                onViewAllClick = { /* Navigate to history */ }
            )
            
            // Bottom padding
            Spacer(modifier = Modifier.height(Spacing.massive + Spacing.xxxl))
        }
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun PreviewBodyMeasurementsScreen() {
    LionFitnessTheme {
        BodyMeasurementsScreen()
    }
}

