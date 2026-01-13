package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator

@Composable
fun CreateCustomExerciseScreen() {
    val navigator = LocalNavigator.current
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Create Custom Exercise Screen (Under Construction)")
        // Add back button or logic here
    }
}
