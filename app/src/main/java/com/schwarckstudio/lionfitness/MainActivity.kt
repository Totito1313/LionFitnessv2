package com.schwarckstudio.lionfitness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import com.schwarckstudio.lionfitness.service.ActiveWorkoutService
import com.schwarckstudio.lionfitness.ui.navigation.LionFitnessNavHost
import com.schwarckstudio.lionfitness.ui.navigation.rememberLionNavigator
import com.schwarckstudio.lionfitness.ui.theme.AntonFontFamily
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.BarlowFontFamily
import com.schwarckstudio.lionfitness.ui.theme.BebasNeueFontFamily
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.OneUiSansFontFamily
import com.schwarckstudio.lionfitness.ui.theme.QuicksandFontFamily
import com.schwarckstudio.lionfitness.ui.theme.QuicksandTitleFontFamily
import com.schwarckstudio.lionfitness.ui.theme.appearance
import com.schwarckstudio.lionfitness.util.AppLanguage
import dagger.hilt.android.AndroidEntryPoint
import io.github.jan.supabase.auth.handleDeeplinks
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Main Activity for LionFitness App
 * Single activity architecture with Compose Navigation
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    
    @javax.inject.Inject
    lateinit var settingsRepository: com.schwarckstudio.lionfitness.data.repository.SettingsRepository

    @javax.inject.Inject
    lateinit var supabaseClient: io.github.jan.supabase.SupabaseClient

    @javax.inject.Inject
    lateinit var workoutManager: ActiveWorkoutManager

    override fun attachBaseContext(newBase: android.content.Context) = super.attachBaseContext(AppLanguage.wrap(newBase))

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        
        android.util.Log.d("DEBUG_AUTH", "MainActivity onCreate. Intent data: ${intent?.data}")
        
        // Handle Supabase Deep Links
        try {
            supabaseClient.handleDeeplinks(intent)
        } catch (e: Exception) {
            android.util.Log.e("DEBUG_AUTH", "Error handling deeplink in onCreate", e)
        }
        
        splashScreen.setKeepOnScreenCondition {
            viewModel.isLoading.value
        }

        enableEdgeToEdge()
        openWorkoutIfAsked(intent)
        // El servicio solo puede arrancar con la app a la vista, y aquí lo está
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                workoutManager.state.map { it.isActive }.distinctUntilChanged().collect { if (it) ActiveWorkoutService.start(this@MainActivity) }
            }
        }

        setContent {
            val themeMode by viewModel.themeMode.collectAsState(initial = "system")
            val isSystemDark = isSystemInDarkTheme()
            val hapticEnabled by settingsRepository.hapticFeedback.collectAsState(initial = true)
            val appearance by remember { settingsRepository.appearance }.collectAsState(initial = Appearance())
            val effortAsRir by settingsRepository.effortAsRir.collectAsState(initial = false)
            val language by settingsRepository.language.collectAsState(initial = null)
            androidx.compose.runtime.LaunchedEffect(language) {
                val chosen = language ?: return@LaunchedEffect
                if (chosen != AppLanguage.current(this@MainActivity)) {
                    AppLanguage.save(this@MainActivity, chosen)
                    recreate()
                }
            }
            val titleFontName by settingsRepository.titleFont.collectAsState(initial = "Anton")
            val bodyFontName by settingsRepository.bodyFont.collectAsState(initial = "Quicksand")
            
            val titleFontFamily = when(titleFontName) {
                "Anton" -> AntonFontFamily
                "Bebas Neue" -> BebasNeueFontFamily
                "Barlow" -> BarlowFontFamily
                "Quicksand" -> QuicksandTitleFontFamily
                else -> AntonFontFamily
            }

            val bodyFontFamily = when(bodyFontName) {
                "One UI Sans" -> OneUiSansFontFamily
                "Quicksand" -> QuicksandFontFamily
                else -> OneUiSansFontFamily
            }
            
            val darkTheme = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemDark
            }

            androidx.compose.runtime.CompositionLocalProvider(
                com.schwarckstudio.lionfitness.ui.theme.LocalHapticFeedbackEnabled provides hapticEnabled,
                com.schwarckstudio.lionfitness.ui.theme.LocalEffortAsRir provides effortAsRir
            ) {
                LionFitnessTheme(
                    darkTheme = darkTheme,
                    titleFontFamily = titleFontFamily,
                    bodyFontFamily = bodyFontFamily,
                    appearance = appearance
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = LionTheme.colors.Background
                    ) {
                        val startDestination by viewModel.startDestination.collectAsState()
                        if (startDestination != null) {
                            // Translate the string destination to a Screen object if possible, or default to Home
                            // Note: ViewModel gives us a startDestination string or object? 
                            // It seems ViewModel provides Screen object based on previous code.
                            // Let's assume startDestination is Screen object or we convert it.
                            // Actually, looking at ViewModel (not seen here but inferred), it might be Screen.
                            
                            // Since we don't have the ViewModel code for `startDestination` type in this view, 
                            // and previous code assumed it, let's look at how to construct the navigator.
                            
                            val navigator = rememberLionNavigator(startDestination!!)
                            LionFitnessNavHost(navigator = navigator)
                        }
                    }
                }
            }
        }
    }
    
    /** Se tocó la notificación del entrenamiento. */
    private fun openWorkoutIfAsked(intent: android.content.Intent?) {
        if (intent?.action == ACTION_OPEN_WORKOUT) viewModel.openWorkout()
    }

    companion object {
        const val ACTION_OPEN_WORKOUT = "com.schwarckstudio.lionfitness.OPEN_WORKOUT"
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        android.util.Log.d("DEBUG_AUTH", "MainActivity onNewIntent. Intent data: ${intent?.data}")
        setIntent(intent) // Important: Update the intent for any future calls to getIntent()
        openWorkoutIfAsked(intent)
        
        val data = intent.data
        if (data != null && data.scheme == "lionfitness" && data.host == "share") {
             // Handle Share Deep Link
             val uuid = data.lastPathSegment
             android.util.Log.d("DEBUG_SHARE", "Share Deep Link detected. UUID: $uuid")
             // We need to navigate to the Import Dialog. 
             // Since navigation is handled in Compose, we might need a way to signal this to the UI.
             // We can use the ViewModel or a SharedFlow.
             viewModel.handleShareDeepLink(uuid)
        } else {
            try {
                supabaseClient.handleDeeplinks(intent)
                android.util.Log.d("DEBUG_AUTH", "Supabase handleDeeplinks called successfully")
            } catch (e: Exception) {
                android.util.Log.e("DEBUG_AUTH", "Error handling deeplink in onNewIntent", e)
            }
        }
    }
}
