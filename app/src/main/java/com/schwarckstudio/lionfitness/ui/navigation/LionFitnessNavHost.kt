package com.schwarckstudio.lionfitness.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.navigation.ContextualNavBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ContextualOption
import com.schwarckstudio.lionfitness.ui.components.navigation.CornerMenu
import com.schwarckstudio.lionfitness.ui.components.navigation.FloatingNavBar
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState
import com.schwarckstudio.lionfitness.ui.components.navigation.RoutineFloatingToolbar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarState
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.saveable.Saver
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import com.schwarckstudio.lionfitness.ui.components.navigation.TrainingActivePill
import com.schwarckstudio.lionfitness.ui.screens.auth.AuthRouterScreen
import com.schwarckstudio.lionfitness.ui.screens.auth.LoginScreen
import com.schwarckstudio.lionfitness.ui.screens.body.BodyMeasurementsScreen
import com.schwarckstudio.lionfitness.ui.screens.body.VisualCompositionScreen
import com.schwarckstudio.lionfitness.ui.screens.community.CommunityScreen
import com.schwarckstudio.lionfitness.ui.screens.exercises.CreateCustomExerciseScreen
import com.schwarckstudio.lionfitness.ui.screens.exercises.ExerciseDetailScreen
import com.schwarckstudio.lionfitness.ui.screens.exercises.ExercisesScreen
import com.schwarckstudio.lionfitness.ui.screens.home.HomeScreen
import com.schwarckstudio.lionfitness.ui.screens.news.NewsScreen
import com.schwarckstudio.lionfitness.ui.screens.onboarding.GetStartedScreen
import com.schwarckstudio.lionfitness.ui.screens.onboarding.OnboardingScreen
import com.schwarckstudio.lionfitness.ui.screens.onboarding.WelcomeScreen
import com.schwarckstudio.lionfitness.ui.screens.profile.ProfileScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutinesScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutineDetailScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.WeeklyRoutineDetailScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.ProgramDetailScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.CreateAIRoutineScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.CreateProgramScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.CreateRoutineScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.CreateWeeklyRoutineScreen
import com.schwarckstudio.lionfitness.ui.screens.settings.SettingsScreen
import com.schwarckstudio.lionfitness.ui.screens.statistics.StatisticsScreen
import com.schwarckstudio.lionfitness.ui.screens.training.ActiveTrainingScreen
import com.schwarckstudio.lionfitness.ui.screens.workouts.WorkoutsScreen
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze

val LocalNavigator = staticCompositionLocalOf<LionNavigator> {
    error("No Navigator provided")
}

/**
 * Main Navigation Host for LionFitness App (Navigation 3 Edition)
 * Handles all screen navigation with manual State Management
 */
@Composable
fun LionFitnessNavHost(
    navigator: LionNavigator = rememberLionNavigator(Screen.Home) // Default start destination
) {
    // Current Type-Safe Screen
    val currentScreen = navigator.currentScreen
    
  
    // Intercept Back Handler
    val context = androidx.compose.ui.platform.LocalContext.current
    var backPressedTime by remember { androidx.compose.runtime.mutableStateOf(0L) }
    
    BackHandler(enabled = true) {
        val isHomeRoute = currentScreen is Screen.Home
        val isRootScreen = navigator.backStack.size <= 1
        
        if (!isRootScreen) {
             // Normal back navigation
            navigator.back()
        } else {
            // We are at a root screen (size == 1)
            // If we are at Home, handle double press to exit
            if (isHomeRoute) {
                val currentTime = System.currentTimeMillis()
                if (currentTime - backPressedTime < 2000) {
                    // Exit App
                    (context as? android.app.Activity)?.finish()
                } else {
                    backPressedTime = currentTime
                    android.widget.Toast.makeText(context, "Presiona de nuevo para salir", android.widget.Toast.LENGTH_SHORT).show()
                }
            } else {
                // If we are at another root screen (e.g. Routines, Profile) but NOT Home,
                // we should probably navigate TO Home instead of exiting.
                // Assuming Home is the true 'start' destination.
                 navigator.replaceAll(Screen.Home)
            }
        }
    }

    // Global States
    val topBarState = remember { TopBarState() }
    var isMenuOpen by remember { mutableStateOf(false) }

    // Haze State for Backdrop Blur
    val hazeState = remember { HazeState() }

    // Import Logic
    val mainViewModel: com.schwarckstudio.lionfitness.MainViewModel = hiltViewModel(context as androidx.activity.ComponentActivity)
    val importViewModel: com.schwarckstudio.lionfitness.ui.screens.sharing.ImportViewModel = hiltViewModel()
    val importState by importViewModel.importState.collectAsState()

    LaunchedEffect(Unit) {
        mainViewModel.shareImportEvent.collect { uuid ->
            importViewModel.fetchSharedContent(uuid)
        }
    }
    
    if (importState != null) {
        if (importState is com.schwarckstudio.lionfitness.data.model.Resource.Success) {
            val content = (importState as com.schwarckstudio.lionfitness.data.model.Resource.Success).data!!
            com.schwarckstudio.lionfitness.ui.components.dialogs.ImportContentDialog(
                title = content.title ?: "",
                description = content.description ?: "",
                exporterName = "Usuario ${content.exporterId.take(4)}...",
                difficulty = com.schwarckstudio.lionfitness.data.model.Difficulty.entries.find { it.name == content.difficulty }?.label ?: com.schwarckstudio.lionfitness.data.model.Difficulty.BEGINNER.label,
                typeLabel = content.type,
                itemCount = content.itemCount,
                onConfirm = { importViewModel.confirmImport() },
                onDismiss = { importViewModel.dismiss() }
            )
        } else if (importState is com.schwarckstudio.lionfitness.data.model.Resource.Error) {
             // Show Error Toast or Dialog
             // For now just Log and Dismiss
             android.widget.Toast.makeText(context, (importState as com.schwarckstudio.lionfitness.data.model.Resource.Error).message, android.widget.Toast.LENGTH_LONG).show()
             importViewModel.dismiss()
        } else if (importState is com.schwarckstudio.lionfitness.data.model.Resource.Loading) {
             Box(
                 modifier = Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha=0.3f)).zIndex(100f),
                 contentAlignment = Alignment.Center
            ) {
                 androidx.compose.material3.CircularProgressIndicator(color = LionTheme.colors.Primary)
            }
        }
    }

    // Determine if we should show the navigation UI
    val showNavigation = currentScreen is Screen.Home ||
            currentScreen is Screen.Statistics ||
            currentScreen is Screen.Routines ||
            currentScreen is Screen.Workouts ||
            currentScreen is Screen.BodyMeasurements ||
            currentScreen is Screen.VisualComposition

    // Synchronous TopBar update based on current screen
    // We update this whenever currentScreen changes
    LaunchedEffect(currentScreen) {
        topBarState.scrollOffset = 0f // Reset scroll offset on navigation
        
        when (currentScreen) {
             is Screen.Home -> topBarState.update(
                variant = TopBarVariant.Home,
                title = "Inicio",
                userName = "Alan", // Fetch from user state ideally
                isVisible = true,
                onActionClick = { navigator.navigate(Screen.Profile) }
            )
            is Screen.Statistics -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Estadísticas",
                isVisible = true,
                onMenuClick = { /* Hamburger menu action */ },
                onSearchClick = { /* Search action */ },
                rightIcon = R.drawable.ic_samsung_more,
                onActionClick = { /* More action */ }
            )

            is Screen.Workouts -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = context.getString(R.string.nav_workouts),
                isVisible = true,
                onMenuClick = { /* Hamburger menu action */ },
                onSearchClick = { /* Search action */ },
                rightIcon = R.drawable.ic_samsung_more,
                onActionClick = { /* More action */ }
            )
             is Screen.BodyMeasurements -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Medidas Corporales",
                isVisible = true,
                onMenuClick = null,
                onSearchClick = null,
                rightIcon = R.drawable.ic_samsung_more,
                onActionClick = { /* More action */ }
            )
             is Screen.VisualComposition -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Composición Visual",
                isVisible = true,
                onMenuClick = null,
                onSearchClick = null,
                rightIcon = R.drawable.ic_samsung_more,
                onActionClick = { /* More action */ }
            )
            // Screens with Back Button
             is Screen.Profile -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Perfil",
                isVisible = true,
                onBackClick = { navigator.back() }
            )
             is Screen.Community -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Comunidad",
                isVisible = true,
                onBackClick = { navigator.back() }
            )
             is Screen.Exercises -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Ejercicios",
                isVisible = true,
                onBackClick = { navigator.back() }
            )
             is Screen.News -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Noticias",
                isVisible = true,
                onBackClick = { navigator.back() }
            )
             is Screen.Settings -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Configuraciones",
                isVisible = true,
                onBackClick = { navigator.back() }
            )
            is Screen.License -> topBarState.update(
                variant = TopBarVariant.Detail,
                title = "Licencias y Derechos",
                isVisible = true,
                onBackClick = { navigator.back() }
            )
            is Screen.TrashBin -> topBarState.update(
                variant = TopBarVariant.Detail,
                title = "Papelera",
                isVisible = true,
                onBackClick = { navigator.back() }
            )
            // Onboarding - Hide TopBar
            is Screen.GetStarted, is Screen.Login -> topBarState.hide()
            
            // Active Training - Hide Global TopBar
            is Screen.ActiveTraining, is Screen.ActiveWorkout, is Screen.RepeatWorkout -> topBarState.hide()
            
                else -> {
                    // Default handling for other screens if needed
                    // E.g. Detail screens usually show Back button + Title
                    // Note: RoutineDetail, WeeklyRoutineDetail, ProgramDetail, ExerciseDetail, and WorkoutDetail now manage their own TopBar via ConfigureTopBar
                    if (currentScreen is Screen.CreateCustomExercise) {
                        topBarState.update(
                            variant = TopBarVariant.Detail,
                            title = "Detalles", // Simplified title
                            isVisible = true,
                            onBackClick = { navigator.back() }
                        )
                    }
                    else {
                        // Keep previous state or hide
                    }
                }
        }
    }

    // State Retention for Contextual Groups
    val screenSaver = Saver<Screen, String>(
        save = { Json.encodeToString(it) },
        restore = { try { Json.decodeFromString(it) } catch (e: Exception) { Screen.Home } }
    )

    var lastWorkoutRoute: Screen by rememberSaveable(stateSaver = screenSaver) { mutableStateOf(Screen.Workouts) }
    var lastBodyRoute: Screen by rememberSaveable(stateSaver = screenSaver) { mutableStateOf(Screen.BodyMeasurements) }

    // Lifted state for Routines Tab
    var routinesSelectedTab by rememberSaveable { mutableStateOf(0) }

    // Update last routes
    val isBodyGroup = currentScreen is Screen.BodyMeasurements || currentScreen is Screen.VisualComposition
    val isWorkoutGroup = currentScreen is Screen.Workouts || currentScreen is Screen.Routines

    LaunchedEffect(currentScreen) {
        if (isBodyGroup) {
            lastBodyRoute = currentScreen
        }
        if (isWorkoutGroup) {
            lastWorkoutRoute = currentScreen
        }
    }

    CompositionLocalProvider(
        LocalNavigator provides navigator,
        LocalTopBarState provides topBarState
    ) {
        Scaffold(
            bottomBar = { },
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // 1. Main Content (The "NavDisplay")
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(-1f)
                        .haze(state = hazeState)
                ) {
                    // Manual AnimatedContent to replace NavHost
                    AnimatedContent(
                        targetState = currentScreen,
                        label = "MainNavigation",
                        // Simple Fade, or can be customized per screen
                        transitionSpec = {
                             fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                        }
                    ) { target ->
                        when (target) {
                            Screen.GetStarted -> GetStartedScreen(
                                onNavigateToLogin = {
                                    navigator.navigate(Screen.Login)
                                }
                            )
                            Screen.Login -> LoginScreen(
                                onNavigateToHome = {
                                    android.util.Log.d("DEBUG_NAV", "LionFitnessNavHost: Login -> Home (AuthRouter)")
                                    // Use replaceAll to safely swap the stack root without risking empty stack
                                    navigator.replaceAll(Screen.AuthRouter)
                                }
                            )
                            Screen.AuthRouter -> AuthRouterScreen(
                                onNavigateToOnboarding = {
                                    android.util.Log.d("DEBUG_NAV", "LionFitnessNavHost: AuthRouter -> Onboarding")
                                    navigator.replaceAll(Screen.Onboarding)
                                },
                                onNavigateToWelcomeBack = { isFirstTime ->
                                    android.util.Log.d("DEBUG_NAV", "LionFitnessNavHost: AuthRouter -> WelcomeBack")
                                    navigator.replaceAll(Screen.WelcomeBack(isFirstTime))
                                },
                                onNavigateToLogin = {
                                    android.util.Log.d("DEBUG_NAV", "LionFitnessNavHost: AuthRouter -> Login")
                                    navigator.replaceAll(Screen.Login)
                                }
                            )
                            Screen.Onboarding -> OnboardingScreen(
                                onFinished = {
                                    android.util.Log.d("DEBUG_NAV", "LionFitnessNavHost: Onboarding -> Welcome")
                                    navigator.replaceAll(Screen.Welcome)
                                }
                            )
                            Screen.Welcome -> WelcomeScreen(
                                isNewUser = true,
                                onNavigateToHome = {
                                    android.util.Log.d("DEBUG_NAV", "LionFitnessNavHost: Welcome -> Home")
                                    navigator.replaceAll(Screen.Home)
                                }
                            )
                            is Screen.WelcomeBack -> WelcomeScreen(
                                isNewUser = target.isFirstTime,
                                onNavigateToHome = {
                                    android.util.Log.d("DEBUG_NAV", "LionFitnessNavHost: WelcomeBack -> Home")
                                    navigator.replaceAll(Screen.Home)
                                }
                            )
                            Screen.Home -> HomeScreen(
                                onNavigateToRoutine = { id -> navigator.navigate(Screen.RoutineDetail(id)) },
                                onStartWorkout = { id -> navigator.navigate(Screen.ActiveWorkout(id)) },
                                onNavigateToAllRoutines = { 
                                    navigator.navigate(Screen.Routines) 
                                },
                                onNavigateToActiveTraining = { navigator.navigate(Screen.ActiveTraining) },
                                onNavigateToCreateRoutine = { navigator.navigate(Screen.CreateRoutine()) },
                                onNavigateToCreateWeeklyRoutine = { navigator.navigate(Screen.CreateWeeklyRoutine()) },
                                onNavigateToCreateProgram = { navigator.navigate(Screen.CreateProgram()) },
                                onNavigateToCreateAIRoutine = { navigator.navigate(Screen.CreateAIRoutine) },
                                onNavigateToWorkouts = { navigator.navigate(Screen.Workouts) }
                            )
                            Screen.Statistics -> StatisticsScreen()
                            Screen.Routines -> RoutinesScreen(
                                selectedTab = routinesSelectedTab,
                                onTabSelected = { routinesSelectedTab = it },
                                onNavigateToRoutine = { id -> navigator.navigate(Screen.RoutineDetail(id)) },
                                onNavigateToWeeklyRoutine = { id -> navigator.navigate(Screen.WeeklyRoutineDetail(id)) },
                                onNavigateToProgram = { id -> navigator.navigate(Screen.ProgramDetail(id)) },
                                onCreateRoutine = { navigator.navigate(Screen.CreateRoutine()) },
                                onCreateWeeklyRoutine = { navigator.navigate(Screen.CreateWeeklyRoutine()) },
                                onCreateProgram = { navigator.navigate(Screen.CreateProgram()) },
                                onCreateAiRoutine = { navigator.navigate(Screen.CreateAIRoutine) },
                                onCopyRoutine = { id -> navigator.navigate(Screen.CreateRoutine(routineId = id, isEditMode = false)) },
                                onCopyWeeklyRoutine = { id -> navigator.navigate(Screen.CreateWeeklyRoutine(weeklyRoutineId = id, isEditMode = false)) },
                                onCopyProgram = { id -> navigator.navigate(Screen.CreateProgram(programId = id, isEditMode = false)) },
                                onEditRoutine = { id -> navigator.navigate(Screen.CreateRoutine(routineId = id, isEditMode = true)) },
                                onEditWeeklyRoutine = { id -> navigator.navigate(Screen.CreateWeeklyRoutine(weeklyRoutineId = id, isEditMode = true)) },
                                onEditProgram = { id -> navigator.navigate(Screen.CreateProgram(programId = id, isEditMode = true)) }
                            )
                            Screen.BodyMeasurements -> BodyMeasurementsScreen()
                            Screen.VisualComposition -> VisualCompositionScreen()
                            Screen.Workouts -> WorkoutsScreen(
                                onNavigateToWorkout = { id -> navigator.navigate(Screen.WorkoutDetail(id)) },
                                onStartEmptyWorkout = { navigator.navigate(Screen.ActiveTraining) },
                                onRepeatWorkout = { sessionId -> 
                                    navigator.navigate(Screen.RepeatWorkout(sessionId)) 
                                },
                                onCreateRoutineFromWorkout = { exerciseIds ->
                                    navigator.navigate(Screen.CreateRoutine(preloadedExerciseIds = exerciseIds))
                                }
                            )
                            Screen.Profile -> ProfileScreen()
                            Screen.Community -> CommunityScreen()
                            Screen.News -> NewsScreen()
                            Screen.Settings -> SettingsScreen(
                                onNavigateToGetStarted = { navigator.navigate(Screen.GetStarted) },
                                onNavigateToLicense = { navigator.navigate(Screen.License) },
                                onNavigateToProfile = { navigator.navigate(Screen.Profile) },
                                onNavigateToTrashBin = { navigator.navigate(Screen.TrashBin) },
                                onLoggedOut = {
                                    // Fix: Add Login FIRST, then clear the rest to avoid empty stack crash
                                    navigator.navigate(Screen.Login)
                                    while (navigator.backStack.size > 1) {
                                        navigator.backStack.removeAt(0)
                                    }
                                }
                            )
                            is Screen.License -> com.schwarckstudio.lionfitness.ui.screens.settings.LicenseScreen()
                            is Screen.TrashBin -> com.schwarckstudio.lionfitness.ui.screens.settings.TrashBinScreen()
                            is Screen.CreateRoutine -> CreateRoutineScreen(
                                routineId = target.routineId,
                                isEditMode = target.isEditMode,
                                preloadedExerciseIds = target.preloadedExerciseIds
                            )
                            is Screen.CreateWeeklyRoutine -> CreateWeeklyRoutineScreen(
                                weeklyRoutineId = target.weeklyRoutineId,
                                isEditMode = target.isEditMode
                            )
                            is Screen.CreateProgram -> CreateProgramScreen(
                                programId = target.programId,
                                isEditMode = target.isEditMode,
                                onBack = { navigator.back() }
                            )
                            Screen.Exercises -> ExercisesScreen(isActive = (target == currentScreen))
                            is Screen.ExerciseDetail -> ExerciseDetailScreen(exerciseId = target.exerciseId, isActive = (target == currentScreen))
                            Screen.CreateCustomExercise -> CreateCustomExerciseScreen()
                            Screen.ExerciseSelection -> ExercisesScreen(isSelectionMode = true, isActive = (target == currentScreen))
                            Screen.CreateAIRoutine -> CreateAIRoutineScreen()
                            Screen.ActiveTraining -> ActiveTrainingScreen(
                                onNavigateBack = { navigator.back() },
                                onNavigateToSummary = { id -> navigator.replace(Screen.WorkoutSummary(id)) }
                            )
                            is Screen.RoutineDetail -> RoutineDetailScreen(routineId = target.routineId, isActive = (target == currentScreen))
                            is Screen.WeeklyRoutineDetail -> WeeklyRoutineDetailScreen(weeklyRoutineId = target.weeklyRoutineId, isActive = (target == currentScreen))
                            is Screen.ProgramDetail -> ProgramDetailScreen(programId = target.programId, isActive = (target == currentScreen))
                            is Screen.WorkoutDetail -> com.schwarckstudio.lionfitness.ui.screens.workouts.WorkoutDetailsScreen(
                                sessionId = target.workoutId,
                                onNavigateBack = { navigator.back() },
                                hazeState = hazeState,
                                isActive = (target == currentScreen)
                            )
                            is Screen.ActiveWorkout -> ActiveTrainingScreen(
                                routineId = target.routineId,
                                onNavigateBack = { navigator.back() },
                                onNavigateToSummary = { id -> navigator.replace(Screen.WorkoutSummary(id)) }
                            )
                            is Screen.RepeatWorkout -> ActiveTrainingScreen(
                                repeatSessionId = target.sessionId,
                                onNavigateBack = { navigator.back() },
                                onNavigateToSummary = { id -> navigator.replace(Screen.WorkoutSummary(id)) }
                            )
                            is Screen.WorkoutSummary -> com.schwarckstudio.lionfitness.ui.screens.training.summary.WorkoutSummaryScreen(
                                workoutId = target.workoutId,
                                onNavigateHome = {
                                    navigator.replaceAll(Screen.Home)
                                }
                            )
                            Screen.ImportRoutine -> { }

                        }
                    }
                }

                // 2. Navigation & Overlays Layer
                
                 if (showNavigation) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(
                                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                    0.0f to LionTheme.colors.Background.copy(alpha = 0f),
                                    1.0f to LionTheme.colors.Background
                                )
                            )
                    )
                }

                // Training Active Pill
                val isWorkoutActive = false
                AnimatedVisibility(
                    visible = isWorkoutActive && currentScreen !is Screen.ActiveWorkout, // Type check!
                    enter = fadeIn() + slideInVertically { it },
                    exit = fadeOut() + slideOutVertically { it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (showNavigation) Spacing.massive + Spacing.xl else Spacing.lg)
                ) {
                    TrainingActivePill(
                        duration = "00:12:45",
                        heartRate = "124",
                        onClick = { /* navigator.navigate(Screen.ActiveWorkout(...)) */ },
                        onDismiss = { }
                    )
                }

                // Contextual Navigation Bar
                val showContextualNav = isBodyGroup || isWorkoutGroup
                
                AnimatedVisibility(
                    visible = showContextualNav,
                    enter = fadeIn(animationSpec = tween(300)) + slideInVertically(animationSpec = tween(300)) { it },
                    exit = fadeOut(animationSpec = tween(250)) + scaleOut(targetScale = 0.9f, animationSpec = tween(250)) + slideOutVertically(animationSpec = tween(250)) { it / 2 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .zIndex(1f)
                        .padding(bottom = Spacing.massive + Spacing.xxxl + 16.dp, end = 16.dp)
                        .offset(x = 20.dp, y = 20.dp)
                ) {
                     val (options, index, onSelect) = when {
                        isBodyGroup -> {
                            val contextOptions = listOf(
                                ContextualOption(
                                    iconPath = "M12.89 5.88H5.11C3.4 5.88 2 7.28 2 8.99V20.35C2 21.8 3.04 22.42 4.31 21.71L8.24 19.52C8.66 19.29 9.34 19.29 9.75 19.52L13.68 21.71C14.96 22.41 16 21.8 16 20.35V8.99C16 7.28 14.6 5.88 12.89 5.88Z M22 5.11V16.47C22 17.92 20.96 18.53 19.69 17.83L17.76 16.75C17.6 16.66 17.5 16.49 17.5 16.31V8.99C17.5 6.45 15.43 4.38 12.89 4.38H8.82002C8.45002 4.38 8.19002 3.99 8.36002 3.67C8.88002 2.68 9.92002 2 11.11 2H18.89C20.6 2 22 3.4 22 5.11Z",
                                    label = "Cuerpo"
                                ),
                                ContextualOption(
                                    iconPath = "M18.7273 8.36363H5.27272C4.65454 8.36363 4.14545 8.87272 4.14545 9.4909C4.14545 10.1091 4.65454 10.6182 5.27272 10.6182L8.94545 10.9091C9.05454 10.9091 9.16363 10.9818 9.16363 11.0909C9.30908 11.6727 9.38181 12.0364 9.38181 12.6545C9.38181 12.9091 9.34545 13.1636 9.27272 13.3818L7.38181 20.0727C7.23636 20.6909 7.56363 21.3091 8.18181 21.4545C8.79999 21.6 9.41817 21.2727 9.56363 20.6545L11.6727 15.3818H12.0364L14.1454 20.6545C14.2909 21.2727 14.9091 21.6364 15.5273 21.4545C16.1454 21.3091 16.4727 20.6545 16.3273 20.0727L14.4364 13.3818C14.3636 13.1273 14.3273 12.8727 14.3273 12.6545C14.3273 12.0727 14.4 11.6727 14.5454 11.0909C14.5818 10.9818 14.6545 10.9091 14.7636 10.9091L18.6909 10.6182C19.3091 10.6182 19.8182 10.1091 19.8182 9.4909C19.8545 8.87272 19.3454 8.36363 18.7273 8.36363ZM11.8909 6.98181C13.1273 6.98181 14.1454 5.96363 14.1454 4.72726C14.1454 3.4909 13.1273 2.47272 11.8909 2.47272C10.6545 2.47272 9.63636 3.4909 9.63636 4.72726C9.63636 5.96363 10.6182 6.98181 11.8909 6.98181Z M11.8909 2.47271C13.1273 2.47271 14.1454 3.49089 14.1454 4.72725C14.1454 5.96361 13.1273 6.9818 11.8909 6.9818C10.6545 6.9818 9.63635 5.96361 9.63635 4.72725C9.63635 3.49089 10.6182 2.47271 11.8909 2.47271ZM18.7273 8.36362C19.3454 8.36362 19.8545 8.87271 19.8545 9.49089C19.8545 10.1091 19.3454 10.6182 18.7273 10.6182L14.8 10.9091C14.6909 10.9091 14.5818 10.9818 14.5818 11.0909C14.4363 11.6727 14.3636 12.0363 14.3636 12.6545C14.3636 12.9091 14.4 13.1636 14.4727 13.3818L16.3636 20.0727C16.5091 20.6909 16.1818 21.3091 15.5636 21.4545C15.4545 21.4909 15.3818 21.4909 15.2727 21.4909C14.7636 21.4909 14.3273 21.1636 14.1818 20.6545L12.0727 15.3818H11.7091L9.59998 20.6545C9.45453 21.1636 9.01816 21.4909 8.50907 21.4909C8.39998 21.4909 8.32725 21.4909 8.21816 21.4545C7.59998 21.3091 7.27271 20.6545 7.41816 20.0727L9.30907 13.3818C9.3818 13.1273 9.41816 12.8727 9.41816 12.6545C9.41816 12.0727 9.34544 11.6727 9.19998 11.0909C9.16362 10.9818 9.09089 10.9091 8.9818 10.9091L5.30907 10.6182C4.69089 10.6182 4.1818 10.1091 4.1818 9.49089C4.1818 8.87271 4.69089 8.36362 5.30907 8.36362H18.7273ZM11.8909 2.10907C10.4363 2.10907 9.27271 3.27271 9.27271 4.72725C9.27271 6.1818 10.4363 7.34543 11.8909 7.34543C13.3454 7.34543 14.5091 6.1818 14.5091 4.72725C14.5091 3.27271 13.3091 2.10907 11.8909 2.10907ZM18.7273 7.99998H5.27271C4.43634 7.99998 3.7818 8.65452 3.7818 9.49089C3.7818 10.3273 4.43634 10.9818 5.27271 10.9818L8.87271 11.2727C9.01816 11.7818 9.05453 12.1454 9.05453 12.6545C9.05453 12.8727 9.01816 13.0909 8.9818 13.3091L7.09089 20C6.87271 20.8 7.34544 21.6363 8.14544 21.8545C8.29089 21.8909 8.39998 21.8909 8.54544 21.8909C9.19998 21.8909 9.81816 21.4545 9.99998 20.8L11.9273 15.9273L13.8545 20.8C14.0363 21.4545 14.6182 21.8909 15.3091 21.8909C15.4545 21.8909 15.5636 21.8909 15.7091 21.8545C16.5091 21.6363 16.9818 20.8 16.7636 20L14.8727 13.3091C14.8 13.0909 14.8 12.8727 14.8 12.6545C14.8 12.1454 14.8727 11.7818 14.9818 11.2727L18.8363 10.9818C19.6363 10.9818 20.3273 10.2909 20.3273 9.49089C20.2182 8.69089 19.5636 7.99998 18.7273 7.99998Z",
                                    label = "Composición"
                                )
                            )
                            Triple(
                                contextOptions,
                                if (currentScreen is Screen.BodyMeasurements) 0 else 1,
                                { idx: Int -> 
                                    navigator.replace(
                                        if (idx == 0) Screen.BodyMeasurements else Screen.VisualComposition
                                    )
                                }
                            )
                        }
                        isWorkoutGroup -> {
                            val iconWorkouts = "M9.49358 9.4572C9.87058 9.4392 10.2496 9.49121 10.5636 9.67721L20.6466 16.3622C20.9966 16.5512 21.2346 16.8982 21.2816 17.2912C21.3626 17.9602 20.8846 18.5702 20.2166 18.6502C19.9456 18.6842 19.6786 18.6272 19.4446 18.4852L13.3886 14.4872L12.4146 16.1042L15.0846 16.8192C15.5326 16.9672 15.8586 17.3652 15.9156 17.8332C15.9956 18.5012 15.5166 19.1102 14.8486 19.1912C14.6626 19.2142 14.4766 19.1932 14.2896 19.1282L10.4086 18.0622C9.90158 17.9122 9.52258 17.5512 9.36858 17.0702C9.21458 16.5902 9.31058 16.0742 9.63858 15.6502L11.3166 13.0832L9.89858 12.1232L7.56658 13.7252C7.10258 14.0532 6.82058 14.2472 6.37958 14.3082L6.35258 14.3112C5.91958 14.3632 5.47258 14.2382 5.12158 13.9632L3.32558 12.4562C2.98758 12.1532 2.78758 11.9172 2.71958 11.3782C2.63358 10.6982 3.10158 10.2392 3.68058 10.2422C4.32858 10.2462 4.32758 10.3442 4.74158 10.5382L6.07658 11.6862L8.24858 10.1042C8.76358 9.71421 9.12958 9.4752 9.49358 9.4572ZM13.4701 6.9966C13.8741 6.7466 14.3961 6.7416 14.7631 6.9836C15.1351 7.2276 15.3271 7.67561 15.2661 8.15061L14.7331 10.6736L10.9601 8.3776L13.4701 6.9966ZM7.48948 4.7998C8.59548 4.7998 9.49548 5.7008 9.49548 6.8078C9.49548 7.9118 8.59548 8.8108 7.48948 8.8108C6.38448 8.8108 5.48348 7.9118 5.48348 6.8078C5.48348 5.7008 6.38448 4.7998 7.48948 4.7998Z"
                            val iconRoutines = "M19.875 17.6933C20.289 17.6933 20.625 18.0294 20.625 18.4433C20.625 18.8584 20.289 19.1933 19.875 19.1933H10.125C9.711 19.1933 9.375 18.8584 9.375 18.4433C9.375 18.0294 9.711 17.6933 10.125 17.6933H19.875ZM6.125 17.6933C6.539 17.6933 6.875 18.0294 6.875 18.4433C6.875 18.8584 6.539 19.1933 6.125 19.1933H4.125C3.711 19.1933 3.375 18.8584 3.375 18.4433C3.375 18.0294 3.711 17.6933 4.125 17.6933H6.125ZM19.875 11.25C20.289 11.25 20.625 11.5861 20.625 12C20.625 12.415 20.289 12.75 19.875 12.75H10.125C9.711 12.75 9.375 12.415 9.375 12C9.375 11.5861 9.711 11.25 10.125 11.25H19.875ZM6.125 11.25C6.539 11.25 6.875 11.5861 6.875 12C6.875 12.415 6.539 12.75 6.125 12.75H4.125C3.711 12.75 3.375 12.415 3.375 12C3.375 11.5861 3.711 11.25 4.125 11.25H6.125ZM19.875 4.8067C20.289 4.8067 20.625 5.1427 20.625 5.5567C20.625 5.9707 20.289 6.3067 19.875 6.3067H10.125C9.711 6.3067 9.375 5.9707 9.375 5.5567C9.375 5.1427 9.711 4.8067 10.125 4.8067H19.875ZM6.125 4.8067C6.539 4.8067 6.875 5.1427 6.875 5.5567C6.875 5.9707 6.539 6.3067 6.125 6.3067H4.125C3.711 6.3067 3.375 5.9707 3.375 5.5567C3.375 5.1427 3.711 4.8067 4.125 4.8067H6.125Z"
                            
                            Triple(
                                listOf(
                                    ContextualOption(iconPath = iconWorkouts, label = "Entrenos"),
                                    ContextualOption(iconPath = iconRoutines, label = "Rutinas")
                                ),
                                if (currentScreen is Screen.Workouts) 0 else 1,
                                { idx: Int ->
                                     navigator.replace(
                                         if (idx == 0) Screen.Workouts else Screen.Routines
                                     )
                                }
                            )
                        }
                        else -> Triple(emptyList(), 0, {})
                    }
                    
                    @Suppress("UNCHECKED_CAST")
                    val safeOptions = options as? List<ContextualOption>
                    
                    if (!safeOptions.isNullOrEmpty()) {
                        ContextualNavBar(
                            hazeState = hazeState,
                            currentOption = index as Int,
                            options = safeOptions,
                            onOptionSelected = onSelect as (Int) -> Unit
                        )
                    }
                }

                // Routine Floating Toolbar
                val density = androidx.compose.ui.platform.LocalDensity.current
                val slideOffset = with(density) { 74.dp.roundToPx() }
                val behindNavOffset = with(density) { 150.dp.roundToPx() }
                val offScreenOffset = with(density) { 500.dp.roundToPx() }

                AnimatedVisibility(
                    visible = currentScreen is Screen.Routines,
                    enter = slideInVertically(
                        initialOffsetY = { slideOffset },
                        animationSpec = tween(300)
                    ),
                    exit = slideOutVertically(
                        targetOffsetY = { 
                            if (showContextualNav) slideOffset 
                            else if (showNavigation) behindNavOffset
                            else offScreenOffset 
                        }, 
                        animationSpec = tween(300)
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = Spacing.massive + Spacing.xxxl + 16.dp + 58.dp + 16.dp)
                        .offset(x = 20.dp, y = 20.dp)
                ) {
                    RoutineFloatingToolbar(
                        hazeState = hazeState,
                        onAddClick = {
                            when (routinesSelectedTab) {
                                0 -> navigator.navigate(Screen.CreateRoutine())
                                1 -> navigator.navigate(Screen.CreateWeeklyRoutine())
                                2 -> navigator.navigate(Screen.CreateProgram())
                            }
                        },
                        onAiClick = { 
                            navigator.navigate(Screen.CreateAIRoutine)
                        }
                    )
                }

                // Floating Navigation Bar (UPDATED to Screen)
                AnimatedVisibility(
                    visible = showNavigation,
                    enter = fadeIn() + slideInVertically { it },
                    exit = fadeOut() + slideOutVertically { it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .zIndex(2f)
                        .padding(bottom = Spacing.xl)
                        .offset(y = 20.dp)
                ) {
                    FloatingNavBar(
                        currentScreen = currentScreen,
                        isMenuOpen = isMenuOpen,
                        onNavigate = { screen ->
                            isMenuOpen = false
                            navigator.replace(screen)
                        },
                        onMenuClick = { isMenuOpen = !isMenuOpen },
                        hazeState = hazeState
                    )
                }

                if (isMenuOpen) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(2.5f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { isMenuOpen = false }
                    )
                }

                // Corner Menu
                AnimatedVisibility(
                    visible = isMenuOpen,
                    enter = fadeIn(animationSpec = tween(durationMillis = 150)) + 
                            scaleIn(
                                initialScale = 0.5f,
                                transformOrigin = TransformOrigin(1f, 1f),
                                animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)
                            ),
                    exit = fadeOut(animationSpec = tween(durationMillis = 100)) + 
                           scaleOut(
                               targetScale = 0.5f,
                               transformOrigin = TransformOrigin(1f, 1f),
                               animationSpec = tween(durationMillis = 100)
                           ),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .zIndex(3f)
                        .padding(end = Spacing.lg, bottom = Spacing.massive + Spacing.xxxl + 16.dp)
                ) {
                    CornerMenu(
                        hazeState = hazeState,
                        onMenuItemClick = { item ->
                            isMenuOpen = false
                            when (item) {
                                "Perfil" -> navigator.navigate(Screen.Profile)
                                "Configuraciones" -> navigator.navigate(Screen.Settings)
                                "Ejercicios" -> navigator.navigate(Screen.Exercises)
                                "Comunidad" -> navigator.navigate(Screen.Community)
                                "Noticias" -> navigator.navigate(Screen.News)
                            }
                        }
                    )
                }

                TopBar(
                    state = topBarState,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(10f),
                    hazeState = hazeState
                )
            }
        }
    }
}
