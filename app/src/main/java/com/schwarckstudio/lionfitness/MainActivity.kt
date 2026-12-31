package com.schwarckstudio.lionfitness

import android.animation.ValueAnimator
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.schwarckstudio.lionfitness.domain.logic.Opening
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import com.schwarckstudio.lionfitness.service.ActiveWorkoutService
import com.schwarckstudio.lionfitness.service.Door
import com.schwarckstudio.lionfitness.service.Knock
import com.schwarckstudio.lionfitness.ui.components.exercises.LocalBodyForm
import com.schwarckstudio.lionfitness.ui.components.exercises.loadBody
import com.schwarckstudio.lionfitness.ui.components.kit.Hints
import com.schwarckstudio.lionfitness.ui.components.kit.LocalBackdropCovered
import com.schwarckstudio.lionfitness.ui.components.kit.LocalHints
import com.schwarckstudio.lionfitness.ui.components.opening.LionOpening
import com.schwarckstudio.lionfitness.ui.navigation.LionFitnessNavHost
import com.schwarckstudio.lionfitness.ui.navigation.rememberLionNavigator
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalModulesOff
import com.schwarckstudio.lionfitness.ui.theme.SystemBars
import com.schwarckstudio.lionfitness.ui.theme.appearance
import com.schwarckstudio.lionfitness.ui.theme.design
import com.schwarckstudio.lionfitness.util.AppLanguage
import dagger.hilt.android.AndroidEntryPoint
import io.github.jan.supabase.auth.handleDeeplinks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    @javax.inject.Inject
    lateinit var authRepository: com.schwarckstudio.lionfitness.data.repository.AuthRepository

    /** Ya no está la pantalla de carga de Android. */
    private var splashGone by mutableStateOf(false)

    override fun attachBaseContext(newBase: android.content.Context) = super.attachBaseContext(AppLanguage.wrap(newBase))

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        signInFrom(intent)
        viewModel.open(fromIcon = savedInstanceState == null && intent.isFromIcon, moves = ValueAnimator.areAnimatorsEnabled())
        splashScreen.setKeepOnScreenCondition { !viewModel.isReady }
        splashScreen.setOnExitAnimationListener { splash ->
            val leave = {
                splash.remove()
                // Al quitarla, Android pone los íconos de las barras según el tema del teléfono, que puede no ser el de la app
                SystemBars.paint(this)
                splashGone = true
            }
            // Debajo está ya el mismo león en el mismo sitio. Si no hay apertura, se funde con lo que haya, en vez de saltar de una a otra
            if (viewModel.opening.value != Opening.None) leave() else splash.view.animate().alpha(0f).setDuration(SPLASH_EXIT).withEndAction(leave).start()
        }

        enableEdgeToEdge()
        // Al girar el teléfono la pantalla se rehace con lo mismo que la abrió: solo cuenta la primera vez
        if (savedInstanceState == null) openIfAsked(intent)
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
            val hasWatch by settingsRepository.hasWatch.collectAsState(initial = false)
            val modulesOff by remember { settingsRepository.modulesOff }.collectAsState(initial = emptySet())
            val seenHints by settingsRepository.seenHints.collectAsState(initial = null)
            val hints = androidx.compose.runtime.remember(seenHints) { Hints(seenHints) { key -> lifecycleScope.launch { settingsRepository.setHintSeen(key) } } }
            val language by settingsRepository.language.collectAsState(initial = null)
            androidx.compose.runtime.LaunchedEffect(language) {
                val chosen = language ?: return@LaunchedEffect
                if (chosen != AppLanguage.current(this@MainActivity)) {
                    AppLanguage.save(this@MainActivity, chosen)
                    recreate()
                }
            }
            val tokens by remember { settingsRepository.design }.collectAsState(initial = DesignTokens())

            val bodyForm by viewModel.bodyForm.collectAsState()
            val opening by viewModel.opening.collectAsState()
            // Leer los trazos tarda un momento: se hace antes de que haga falta
            androidx.compose.runtime.LaunchedEffect(bodyForm) { withContext(Dispatchers.Default) { loadBody(bodyForm) } }

            val darkTheme = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemDark
            }

            androidx.compose.runtime.CompositionLocalProvider(
                com.schwarckstudio.lionfitness.ui.theme.LocalHapticFeedbackEnabled provides hapticEnabled,
                com.schwarckstudio.lionfitness.ui.theme.LocalEffortAsRir provides effortAsRir,
                com.schwarckstudio.lionfitness.ui.theme.LocalHasWatch provides (hasWatch && com.schwarckstudio.lionfitness.domain.logic.Module.Watch !in modulesOff),
                LocalModulesOff provides modulesOff,
                LocalBodyForm provides bodyForm,
                LocalHints provides hints,
                LocalBackdropCovered provides remember { { opening != Opening.None } }
            ) {
                LionFitnessTheme(
                    darkTheme = darkTheme,
                    appearance = appearance,
                    tokens = tokens
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = LionTheme.colors.Background
                    ) {
                        val startDestination by viewModel.startDestination.collectAsState()
                        if (startDestination != null) {
                            val navigator = rememberLionNavigator(startDestination!!)
                            LionFitnessNavHost(navigator = navigator)
                        }
                    }
                    val loading by viewModel.isLoading.collectAsState()
                    // Android no siempre enseña su pantalla de carga, y entonces no avisa de que la quita
                    LaunchedEffect(loading, opening == null) {
                        if (loading || opening == null) return@LaunchedEffect
                        delay(SPLASH_PATIENCE)
                        splashGone = true
                    }
                    if (opening != Opening.None) LionOpening(opening, begins = splashGone && !loading && opening != null, onDone = viewModel::opened)
                }
            }
        }
    }
    
    override fun onStart() {
        super.onStart()
        viewModel.syncPlans()
    }

    /** Se tocó la notificación del entrenamiento, un widget del teléfono o un acceso del ícono. */
    private fun openIfAsked(intent: android.content.Intent?) {
        // Volver desde las apps recientes trae el mismo encargo, que ya se atendió
        if (intent == null || intent.flags and android.content.Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return
        if (intent.action == ACTION_OPEN_WORKOUT) viewModel.openWorkout()
        if (intent.action == ACTION_OPEN_GYM) intent.getStringExtra(GYM)?.let(viewModel::openGym)
        intent.data?.takeIf { it.scheme == "lionfitness" }?.let { link -> when (link.host) { "share" -> viewModel.handleShareDeepLink(link.lastPathSegment); "exercise", "door" -> viewModel.stickerRead(link.toString()); else -> viewModel.invite(link.toString()) } }
        if (intent.action in HealthNotes) viewModel.healthNote(true)
        Door.of(intent.action)?.let { viewModel.knock(Knock(it, intent.getStringExtra(Door.ROUTINE))) }
    }

    companion object {
        private const val SPLASH_EXIT = 180L

        /** Lo que dice el enlace de quien olvidó su contraseña. */
        private const val RECOVERY = "recovery"
        private const val SPLASH_PATIENCE = 500L
        private val android.content.Intent.isFromIcon get() = action == android.content.Intent.ACTION_MAIN && hasCategory(android.content.Intent.CATEGORY_LAUNCHER)
        const val ACTION_OPEN_WORKOUT = "com.schwarckstudio.lionfitness.OPEN_WORKOUT"

        /** Un aviso de un gimnasio: [GYM] dice cuál. */
        const val ACTION_OPEN_GYM = "com.schwarckstudio.lionfitness.OPEN_GYM"
        const val GYM = "gym"

        /** Desde los permisos de Health Connect, antes de Android 14 y después. */
        private val HealthNotes = setOf("androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE", "android.intent.action.VIEW_PERMISSION_USAGE")
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openIfAsked(intent)
        if (intent.data?.scheme != "lionfitness") signInFrom(intent)
    }

    /** El enlace con el que vuelve el acceso con Google. Lleva la llave de la sesión: no se escribe en ningún registro. */
    private fun signInFrom(intent: android.content.Intent) {
        try {
            supabaseClient.handleDeeplinks(intent, onSessionSuccess = { session -> if (session.type == RECOVERY) authRepository.beginRecovery() }, onError = { authRepository.rejectLink() })
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "No se pudo usar el enlace de acceso: ${e.javaClass.simpleName}")
        }
    }
}
