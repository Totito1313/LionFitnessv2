package com.schwarckstudio.lionfitness.ui.screens.body

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

@Composable
fun VisualCompositionScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${stringResource(R.string.body_visual)} (${stringResource(R.string.body_title)})",
            color = LionTheme.colors.TextPrimary
        )
    }
}
