package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.schwarckstudio.lionfitness.ui.theme.LionTypography

@Composable
fun CreateWeeklyRoutineScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Create Weekly Routine Screen", style = LionTypography.titleLarge)
    }
}
