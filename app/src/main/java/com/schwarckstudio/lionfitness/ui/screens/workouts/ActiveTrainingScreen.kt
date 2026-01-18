package com.schwarckstudio.lionfitness.ui.screens.workouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

@Composable
fun ActiveTrainingScreen() {
    val topBarState = LocalTopBarState.current
    val scrollState = rememberScrollState()

    // Pass scroll offset to TopBar for animation
    LaunchedEffect(scrollState.value) {
        topBarState.scrollOffset = scrollState.value.toFloat()
    }

    // Configure TopBar
    val titleText = stringResource(R.string.active_workout_ongoing_title)
    
    LaunchedEffect(Unit) {
        topBarState.update(
            variant = TopBarVariant.ActiveTraining,
            title = titleText, // Title is usually handled by TopBar logic or passed here depending on implementation
            isVisible = true,
            duration = "00:45:30",
            heartRate = "135",
            onBackClick = { /* Handle visually in preview, logic in NavHost */ },
            onActionClick = { /* Finish workout */ }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
            .verticalScroll(scrollState)
    ) {
        // Spacer for TopBar height (ActiveTrainingHeader is taller approx 120dp + status bars)
        Spacer(modifier = Modifier.height(140.dp))
        
        // Dummy Content to enable scrolling
        repeat(20) { index ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(100.dp)
                    .background(LionTheme.colors.Surface, shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
            ) {
                Text(
                    text = "Exercise Section ${index + 1}",
                    modifier = Modifier.padding(16.dp),
                    color = LionTheme.colors.TextPrimary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(100.dp)) // Bottom padding
    }
}
