package com.schwarckstudio.lionfitness.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import kotlinx.coroutines.delay

@Composable
fun AuthRouterScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToWelcomeBack: (Boolean) -> Unit, // Boolean: isFirstTime
    onNavigateToLogin: () -> Unit,
    viewModel: AuthRouterViewModel = hiltViewModel()
) {
    
    LaunchedEffect(Unit) {
        viewModel.determineDestination(
            onOnboarding = onNavigateToOnboarding,
            onWelcome = onNavigateToWelcomeBack,
            onLogin = onNavigateToLogin
        )
    }

    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}
