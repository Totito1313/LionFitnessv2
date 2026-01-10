package com.schwarckstudio.lionfitness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.schwarckstudio.lionfitness.ui.navigation.LionFitnessNavHost
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main Activity for LionFitness App
 * Single activity architecture with Compose Navigation
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    
    @javax.inject.Inject
    lateinit var settingsRepository: com.schwarckstudio.lionfitness.data.repository.SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        
        splashScreen.setKeepOnScreenCondition {
            viewModel.isLoading.value
        }

        enableEdgeToEdge()
        
        setContent {
            val themeMode by viewModel.themeMode.collectAsState(initial = "system")
            val isSystemDark = isSystemInDarkTheme()
            val hapticEnabled by settingsRepository.hapticFeedback.collectAsState(initial = true)
            
            val darkTheme = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemDark
            }

            androidx.compose.runtime.CompositionLocalProvider(
                com.schwarckstudio.lionfitness.ui.theme.LocalHapticFeedbackEnabled provides hapticEnabled
            ) {
                LionFitnessTheme(darkTheme = darkTheme) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = LionTheme.colors.Background
                    ) {
                        LionFitnessNavHost()
                    }
                }
            }
        }
    }
}
