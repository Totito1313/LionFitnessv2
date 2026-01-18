package com.schwarckstudio.lionfitness.ui.screens.community

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

@Composable
fun CommunityScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = stringResource(R.string.nav_community), style = LionTypography.headlineLarge)
    }
}
