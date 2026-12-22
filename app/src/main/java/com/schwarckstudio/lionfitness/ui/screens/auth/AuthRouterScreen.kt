package com.schwarckstudio.lionfitness.ui.screens.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

@Composable
fun AuthRouterScreen(onOnboarding: () -> Unit, onWelcome: () -> Unit, onLogin: () -> Unit, viewModel: AuthRouterViewModel = hiltViewModel()) {
    LaunchedEffect(Unit) { viewModel.determineDestination(onOnboarding, onWelcome, onLogin) }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = LionTheme.colors.TextPrimary) }
}
