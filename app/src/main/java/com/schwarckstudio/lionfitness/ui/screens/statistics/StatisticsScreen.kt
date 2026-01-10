package com.schwarckstudio.lionfitness.ui.screens.statistics

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant
import com.schwarckstudio.lionfitness.ui.components.statistics.ChartDataPoint
import com.schwarckstudio.lionfitness.ui.components.statistics.ProgressChart
import com.schwarckstudio.lionfitness.ui.components.statistics.StatsWidgetGrid
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Statistics Screen
 * Charts, progress tracking and performance metrics
 */
@Composable
fun StatisticsScreen(
    modifier: Modifier = Modifier
) {
    val weightData = remember { generateWeightData() }
    val volumeData = remember { generateVolumeData() }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
    ) {
        val scrollState = rememberScrollState()
        val topBarState = com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState.current
        
        LaunchedEffect(scrollState.value) {
            topBarState.scrollOffset = scrollState.value.toFloat()
        }
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = Spacing.screenHorizontal)
        ) {

    
            // Spacer for TopBar
            Spacer(modifier = Modifier.height(100.dp))
            
            Spacer(modifier = Modifier.height(Spacing.lg))
            
            // Stats grid
            Text(
                text = "Resumen del Mes",
                style = LionTypography.headlineMedium,
                color = LionTheme.colors.TextPrimary
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            
            StatsWidgetGrid(
                totalWorkouts = 24,
                totalMinutes = 1080,
                totalVolume = 45000,
                caloriesBurned = 8500
            )
            
            Spacer(modifier = Modifier.height(Spacing.sectionGap))
            
            // Weight progress chart
            Text(
                text = "Progreso",
                style = LionTypography.headlineMedium,
                color = LionTheme.colors.TextPrimary
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            
            ProgressChart(
                title = "Peso Corporal",
                data = weightData,
                unit = " kg",
                lineColor = LionTheme.colors.AccentBlue
            )
            
            Spacer(modifier = Modifier.height(Spacing.lg))
            
            ProgressChart(
                title = "Volumen Semanal",
                data = volumeData,
                unit = " kg",
                lineColor = LionTheme.colors.AccentGreen
            )
            
            Spacer(modifier = Modifier.height(Spacing.sectionGap))
            
            // Personal records section
            Text(
                text = "Récords Personales",
                style = LionTypography.headlineMedium,
                color = LionTheme.colors.TextPrimary
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            
            PersonalRecordsList()
            
            // Bottom padding for navbar
            Spacer(modifier = Modifier.height(Spacing.massive + Spacing.xxxl + Spacing.lg))
        }
    }
}

@Composable
private fun PersonalRecordsList() {
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        PersonalRecordItem("Press Banca", "100 kg", "Hace 2 semanas")
        PersonalRecordItem("Sentadilla", "120 kg", "Hace 1 semana")
        PersonalRecordItem("Peso Muerto", "140 kg", "Hace 3 días")
        PersonalRecordItem("Press Militar", "60 kg", "Hoy")
    }
}

@Composable
private fun PersonalRecordItem(
    exercise: String,
    weight: String,
    date: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LionTheme.colors.CardBackground, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .padding(Spacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = exercise,
                style = LionTypography.titleSmall,
                color = LionTheme.colors.TextPrimary
            )
            Text(
                text = date,
                style = LionTypography.labelSmall,
                color = LionTheme.colors.TextSecondary
            )
        }
        Text(
            text = weight,
            style = LionTypography.titleLarge,
            color = LionTheme.colors.AccentGreen
        )
    }
}

private fun generateWeightData(): List<ChartDataPoint> {
    return listOf(
        ChartDataPoint("Nov", 72f),
        ChartDataPoint("Dic 1", 71.5f),
        ChartDataPoint("Dic 2", 71f),
        ChartDataPoint("Dic 3", 70.5f),
        ChartDataPoint("Dic 4", 70f),
        ChartDataPoint("Ene", 69.5f)
    )
}

private fun generateVolumeData(): List<ChartDataPoint> {
    return listOf(
        ChartDataPoint("S1", 8500f),
        ChartDataPoint("S2", 9200f),
        ChartDataPoint("S3", 9800f),
        ChartDataPoint("S4", 10500f),
        ChartDataPoint("S5", 11000f),
        ChartDataPoint("S6", 11800f)
    )
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun PreviewStatisticsScreen() {
    LionFitnessTheme {
        StatisticsScreen()
    }
}
