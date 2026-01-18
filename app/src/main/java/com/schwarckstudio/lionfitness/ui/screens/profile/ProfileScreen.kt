package com.schwarckstudio.lionfitness.ui.screens.profile

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionTypography

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (uiState is ProfileUiState.Loading) {
            CircularProgressIndicator(color = LionTheme.colors.Primary)
        } else {
            Text(text = stringResource(R.string.profile_title), style = LionTypography.headlineLarge)
        }
    }
}
