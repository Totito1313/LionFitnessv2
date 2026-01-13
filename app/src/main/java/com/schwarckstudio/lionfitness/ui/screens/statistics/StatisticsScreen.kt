package com.schwarckstudio.lionfitness.ui.screens.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState
import com.schwarckstudio.lionfitness.ui.components.statistics.*
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Statistics Screen
 * Charts, progress tracking and performance metrics
 * Implemented based on Figma Design
 */
@Composable
fun StatisticsScreen(
    modifier: Modifier = Modifier
) {
    // Defines sample data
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
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
    ) {
        val scrollState = rememberScrollState()
        val topBarState = LocalTopBarState.current
        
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
            
            // Top Stats Cards
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatSummaryCard(
                    data = StatSummaryData(
                        title = "Tiempo Total",
                        value = "8h 20m",
                        subtitle = null,
                        icon = SamsungIcons.Time,
                        badgeText = "↑ 12%",
                        badgeColor = LionTheme.colors.AccentGreen
                    ),
                    modifier = Modifier.weight(1f)
                )
                StatSummaryCard(
                    data = StatSummaryData(
                        title = "Entrenamientos",
                        value = "12",
                        subtitle = "Este mes",
                        icon = SamsungIcons.Workout,
                        badgeText = "↑ 2",
                        badgeColor = LionTheme.colors.AccentGreen
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Best Records
            BestRecordsCard(records = recordsList)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Consistency
            ConsistencyCard(
                trainedDays = 12,
                targetDays = 20
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Volume Chart
            VolumeChartCard(data = volumeData)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Load Progress
            LoadProgressCard()
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Bottom Stats Cards (Calories, BPM) -> Mini cards
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatSummaryCard(
                    data = StatSummaryData(
                        title = "Calorías",
                        value = "2.4k",
                        subtitle = null,
                        icon = Icons.Rounded.LocalFireDepartment,
                        iconColor = Color(0xFFFF9500), // Orange
                        badgeText = null,
                        chartData = listOf(2f, 4f, 3f, 6f, 4f, 7f, 5f), // Dummy bars
                        chartColor = Color(0xFFFF9500)
                    ),
                    modifier = Modifier.weight(1f)
                )
                StatSummaryCard(
                    data = StatSummaryData(
                        title = "BPM Promedio",
                        value = "145",
                        subtitle = null,
                        icon = Icons.Rounded.MonitorHeart,
                        iconColor = Color(0xFFF44336), // Red
                        badgeText = null,
                        chartData = listOf(140f, 150f, 142f, 148f, 155f, 145f, 140f), // Dummy curve
                        chartColor = Color(0xFFF44336)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
             
            // Achievements
            WeeklyAchievementsList(achievements = achievementsList)
            
            // Bottom padding
            Spacer(modifier = Modifier.height(Spacing.massive + Spacing.xxxl))
        }
    }
}

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun PreviewStatisticsScreen() {
    LionFitnessTheme {
        StatisticsScreen()
    }
}
