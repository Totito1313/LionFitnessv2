package com.schwarckstudio.lionfitness.ui.screens.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.schwarckstudio.lionfitness.ui.components.kit.LionSpinner
import com.schwarckstudio.lionfitness.ui.theme.LionSize

@Composable
fun AuthRouterScreen(onOnboarding: () -> Unit, onWelcome: () -> Unit, onLogin: () -> Unit, viewModel: AuthRouterViewModel = hiltViewModel()) {
    LaunchedEffect(Unit) { viewModel.determineDestination(onOnboarding, onWelcome, onLogin) }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LionSpinner(size = LionSize.Loader) }
}
