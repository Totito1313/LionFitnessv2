package com.schwarckstudio.lionfitness.ui.navigation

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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.schwarckstudio.lionfitness.ui.screens.exercises.ExercisesScreen
import com.schwarckstudio.lionfitness.ui.screens.exercises.ExerciseDetailScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.schwarckstudio.lionfitness.ui.components.navigation.CornerMenu
import com.schwarckstudio.lionfitness.ui.components.navigation.FloatingNavBar
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarState
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant
import com.schwarckstudio.lionfitness.ui.components.navigation.TrainingActivePill
import com.schwarckstudio.lionfitness.ui.components.navigation.ContextualNavBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ContextualOption
import com.schwarckstudio.lionfitness.ui.screens.body.BodyMeasurementsScreen
import com.schwarckstudio.lionfitness.ui.screens.body.VisualCompositionScreen
import com.schwarckstudio.lionfitness.ui.screens.home.HomeScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutinesScreen
import com.schwarckstudio.lionfitness.ui.screens.statistics.StatisticsScreen
import com.schwarckstudio.lionfitness.ui.screens.workouts.WorkoutsScreen
import com.schwarckstudio.lionfitness.ui.screens.workouts.ActiveTrainingScreen
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.screens.profile.ProfileScreen
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.screens.community.CommunityScreen
import com.schwarckstudio.lionfitness.ui.screens.exercises.ExercisesScreen
import com.schwarckstudio.lionfitness.ui.screens.news.NewsScreen
import com.schwarckstudio.lionfitness.ui.screens.settings.SettingsScreen
import com.schwarckstudio.lionfitness.ui.screens.onboarding.GetStartedScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.CreateRoutineScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.CreateWeeklyRoutineScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.CreateProgramScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.CreateAIRoutineScreen
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import com.schwarckstudio.lionfitness.ui.components.navigation.RoutineFloatingToolbar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze

val LocalNavController = staticCompositionLocalOf<NavHostController> {
    error("No NavController provided")
}

/**
 * Main Navigation Host for LionFitness App
 * Handles all screen navigation with FloatingNavBar and CornerMenu
 */
@Composable
fun LionFitnessNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Home.route
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    // Global States
    val topBarState = remember { TopBarState() }
    var isMenuOpen by remember { mutableStateOf(false) }
    
    // Haze State for Backdrop Blur
    val hazeState = remember { HazeState() }
    
    // Determine if we should show the navigation UI
    val showNavigation = currentRoute in listOf(
        Screen.Home.route,
        Screen.Statistics.route,
        Screen.Routines.route,
        Screen.Workouts.route,
        Screen.BodyMeasurements.route,
        Screen.VisualComposition.route
    )

    // Synchronous TopBar update based on current route
    remember(currentRoute) {
        topBarState.scrollOffset = 0f // Reset scroll offset on navigation
        when (currentRoute) {
            Screen.Home.route -> topBarState.update(
                variant = TopBarVariant.Home,
                title = "Inicio",
                userName = "Alan",
                isVisible = true,
                onActionClick = { navController.navigate(Screen.Profile.route) } // Profile button
            )
            // ... (Other cases same as before) ...
           Screen.Statistics.route -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Estadísticas",
                isVisible = true,
                onMenuClick = { /* Hamburger menu action */ },
                onSearchClick = { /* Search action */ },
                rightIcon = R.drawable.ic_samsung_more,
                onActionClick = { /* More action */ }
            )
            Screen.Routines.route -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Rutinas",
                isVisible = true,
                // No hamburger for Routines
                onMenuClick = null,
                onSearchClick = { /* Search action */ },
                rightIcon = R.drawable.ic_samsung_more,
                onActionClick = { /* More action */ }
            )
            Screen.Workouts.route -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Entrenamientos", // Different from Rutinas
                isVisible = true,
                onMenuClick = { /* Hamburger menu action */ },
                onSearchClick = { /* Search action */ },
                rightIcon = R.drawable.ic_samsung_more,
                onActionClick = { /* More action */ }
            )
            Screen.BodyMeasurements.route -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Medidas Corporales",
                isVisible = true,
                // Only More button
                onMenuClick = null,
                onSearchClick = null,
                rightIcon = R.drawable.ic_samsung_more,
                onActionClick = { /* More action */ }
            )
            Screen.VisualComposition.route -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Composición Visual",
                isVisible = true,
                // Only More button
                onMenuClick = null,
                onSearchClick = null,
                rightIcon = R.drawable.ic_samsung_more,
                onActionClick = { /* More action */ }
            )
            // Screens with Back Button
            Screen.Profile.route -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Perfil",
                isVisible = true,
                onBackClick = { navController.popBackStack() }
            )
            Screen.Community.route -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Comunidad",
                isVisible = true,
                onBackClick = { navController.popBackStack() }
            )
            Screen.Exercises.route -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Ejercicios",
                isVisible = true,
                onBackClick = { navController.popBackStack() }
            )
            Screen.News.route -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Noticias",
                isVisible = true,
                onBackClick = { navController.popBackStack() }
            )
            Screen.Settings.route -> topBarState.update(
                variant = TopBarVariant.Standard,
                title = "Configuraciones",
                isVisible = true,
                onBackClick = { navController.popBackStack() }
            )
            // Onboarding - Hide TopBar
            Screen.GetStarted.route -> topBarState.hide()
            Screen.Login.route -> topBarState.hide()

        }
        currentRoute 
    }

    // State Retention for Contextual Groups
    var lastWorkoutRoute by rememberSaveable { mutableStateOf(Screen.Workouts.route) }
    var lastBodyRoute by rememberSaveable { mutableStateOf(Screen.BodyMeasurements.route) }
    
    // Lifted state for Routines Tab (to allow Toolbar access from NavHost)
    var routinesSelectedTab by rememberSaveable { mutableIntStateOf(0) }

    // Update last routes when current route changes
    val contextualGroupA = listOf(Screen.BodyMeasurements.route, Screen.VisualComposition.route)
    val contextualGroupB = listOf(Screen.Workouts.route, Screen.Routines.route)
    
    LaunchedEffect(currentRoute) {
        if (currentRoute in contextualGroupA) {
            lastBodyRoute = currentRoute ?: Screen.BodyMeasurements.route
        }
        if (currentRoute in contextualGroupB) {
            lastWorkoutRoute = currentRoute ?: Screen.Workouts.route
        }
    }

    CompositionLocalProvider(
        LocalNavController provides navController,
        LocalTopBarState provides topBarState
    ) {
        Scaffold(
            bottomBar = {
                // Floating Navigation Bar Container
                // We handle visibility inside the Box to animate it properly
            },
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
        ) { padding ->
            // Use Box to overlay elements (Content < TopBar < Interactive Overlays)
            Box(modifier = Modifier
                .fillMaxSize()
                .padding(padding) // Usually 0 if we handle insets manually or via statusBarsPadding
            ) {
                // 1. Main Content (NavHost) - This is the source for backdrop blur
                // zIndex ensures NavHost content stays BEHIND TopBar during transitions
                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(-1f) // Ensure content is always behind TopBar
                        .haze(state = hazeState)
                ) {
                    // First Run Screen
                    composable(Screen.GetStarted.route) {
                        com.schwarckstudio.lionfitness.ui.screens.onboarding.GetStartedScreen(
                            onNavigateToLogin = {
                                navController.navigate(Screen.Login.route) {
                                    popUpTo(Screen.GetStarted.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    // Auth Routes
                    composable(Screen.Login.route) {
                        com.schwarckstudio.lionfitness.ui.screens.auth.LoginScreen(
                            onNavigateToHome = {
                                navController.navigate(Screen.AuthRouter.route) {
                                    popUpTo(Screen.Login.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(Screen.AuthRouter.route) {
                        // We need repositories injected. In NavHost we can't easily Hilt inject, 
                        // so we rely on the screen's ViewModel or pass dependencies if they were top level.
                        // But AuthRouterScreen uses HiltViewModel so it's fine.
                        // We pass dummy lambda for repositories param because the screen uses VM internally now, 
                        // but wait, I defined params in AuthRouterScreen signature. I should remove them if using VM.
                        // Let's assume I fix AuthRouterScreen to NOT take repos as params in the next step or I just ignored them in the implementation I wrote.
                        // Checked my previous write: I added params `authRepository` and `userRepository` to the composable BUT also initialized VM.
                        // I will fix AuthRouterScreen signature in a moment. For now, let's assume I pass null or get them.
                        // Actually I can just fix the NavHost to use a version that doesn't need them if the VM does the job.
                        
                        com.schwarckstudio.lionfitness.ui.screens.auth.AuthRouterScreen(
                            onNavigateToOnboarding = {
                                navController.navigate(Screen.Onboarding.route) {
                                    popUpTo(Screen.AuthRouter.route) { inclusive = true }
                                }
                            },
                            onNavigateToWelcomeBack = { isFirstTime ->
                                // Case B: Returns User -> WelcomeBack
                                // Note: isFirstTime logic in WelcomeBack might be redundant if we strictly separate "Welcome" vs "WelcomeBack".
                                // User req: "Welcome Screen" for New, "Welcome Back" for Returning.
                                // So checks:
                                // if New -> Onboarding -> Welcome
                                // if Returning -> WelcomeBack
                                
                                navController.navigate(Screen.WelcomeBack.createRoute(false)) { // isFirstTime false for returning
                                    popUpTo(Screen.AuthRouter.route) { inclusive = true }
                                }
                            },
                            onNavigateToLogin = {
                                navController.navigate(Screen.Login.route) {
                                    popUpTo(Screen.AuthRouter.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(Screen.Onboarding.route) {
                        // Case A: New User Flow
                        com.schwarckstudio.lionfitness.ui.screens.onboarding.OnboardingScreen(
                            onFinished = {
                                // Navigate to Welcome (New User Success)
                                navController.navigate(Screen.Welcome.route) {
                                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                                }
                            }
                        )
                    }
                    
                    composable(Screen.Welcome.route) {
                        // New User Success
                         com.schwarckstudio.lionfitness.ui.screens.onboarding.WelcomeScreen(
                             isNewUser = true,
                             onNavigateToHome = {
                                 navController.navigate(Screen.Home.route) {
                                     popUpTo(Screen.Welcome.route) { inclusive = true }
                                 }
                             }
                         )
                    }

                    composable(
                        route = Screen.WelcomeBack.route,
                        // keeping argument just in case, though logically we know it's returning if we land here usually
                        arguments = listOf(navArgument("isFirstTime") { type = NavType.BoolType })
                    ) { backStackEntry ->
                        val isFirstTime = backStackEntry.arguments?.getBoolean("isFirstTime") ?: false
                        
                        // We check "isFirstTime". If Screen.Welcome exists, maybe WelcomeBack route is ONLY for returning?
                        // But AuthViewModel logic sends returning users here.
                        
                        com.schwarckstudio.lionfitness.ui.screens.onboarding.WelcomeScreen(
                            isNewUser = isFirstTime, 
                            onNavigateToHome = {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.WelcomeBack.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(Screen.Home.route) {
                        HomeScreen(
                            onNavigateToRoutine = { routineId ->
                                navController.navigate(Screen.RoutineDetail.createRoute(routineId))
                            },
                            onStartWorkout = { routineId ->
                                navController.navigate(Screen.ActiveWorkout.createRoute(routineId))
                            },
                            onNavigateToAllRoutines = {
                                navController.navigate(Screen.Routines.route) {
                                    popUpTo(Screen.Home.route) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onNavigateToActiveTraining = {
                                navController.navigate(Screen.ActiveTraining.route)
                            }
                        )
                    }
                    
                    composable(Screen.Statistics.route) {
                        StatisticsScreen()
                    }
                    
                    composable(Screen.Routines.route) {
                        RoutinesScreen(
                            selectedTab = routinesSelectedTab,
                            onTabSelected = { routinesSelectedTab = it },
                            onNavigateToRoutine = { routineId ->
                                navController.navigate(Screen.RoutineDetail.createRoute(routineId))
                            },
                            onCreateRoutine = {
                                navController.navigate(Screen.CreateRoutine.route)
                            },
                            onCreateWeeklyRoutine = {
                                navController.navigate(Screen.CreateWeeklyRoutine.route)
                            },
                            onCreateProgram = {
                                navController.navigate(Screen.CreateProgram.route)
                            },
                            onCreateAiRoutine = {
                                navController.navigate(Screen.CreateAIRoutine.route)
                            }
                        )
                    }
                    
                    composable(Screen.BodyMeasurements.route) {
                        BodyMeasurementsScreen()
                    }
                    composable(Screen.VisualComposition.route) {
                        VisualCompositionScreen()
                    }

                    composable(Screen.Workouts.route) {
                        WorkoutsScreen(
                            onNavigateToWorkout = { workoutId ->
                                // Navigate to workout details
                            }
                        )
                    }
                    
                    // New Screens
                    composable(Screen.Profile.route) { ProfileScreen() }
                    composable(Screen.Community.route) { CommunityScreen() }

                    composable(Screen.News.route) { NewsScreen() }
                    composable(Screen.News.route) { NewsScreen() }
                    
                    composable(Screen.Settings.route) { 
                        SettingsScreen(
                            onNavigateToGetStarted = {
                                navController.navigate(Screen.GetStarted.route)
                            },
                            onLoggedOut = {
                                navController.navigate(Screen.Login.route) {
                                    // Clear backstack to avoid returning to settings or home
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        ) 
                    }
                    
                    
                    // Creation Screens
                    composable(Screen.CreateRoutine.route) { CreateRoutineScreen() }
                    composable(Screen.CreateWeeklyRoutine.route) { CreateWeeklyRoutineScreen() }
                    composable(Screen.CreateProgram.route) { CreateProgramScreen() }
                    
                    composable(Screen.Exercises.route) {
                        ExercisesScreen(navController = navController)
                    }
                    
                    composable(
                        route = Screen.ExerciseDetail.route,
                        arguments = listOf(navArgument("exerciseId") { type = NavType.StringType })
                    ) {
                        val exerciseId = it.arguments?.getString("exerciseId") ?: return@composable
                        ExerciseDetailScreen(navController = navController, exerciseId = exerciseId)
                    }

                    composable(Screen.CreateAIRoutine.route) { CreateAIRoutineScreen() }
                    
                    composable(Screen.ActiveTraining.route) { ActiveTrainingScreen() }
                }

                // 2. Navigation & Overlays Layer

                // Backdrop Gradient for Navigation Bar
                if (showNavigation) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(
                                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                    0.0f to LionTheme.colors.Background.copy(alpha = 0f),
                                    1.0f to LionTheme.colors.Background // Opaque at bottom
                                )
                            )
                    )
                }

                // Training Active Pill (Floating above NavBar)
                // Visibility Logic: If we are NOT in ActiveWorkout screen, AND we have an active workout (simulated check)
                val isWorkoutActive = false // Replace with actual state check later
                AnimatedVisibility(
                    visible = isWorkoutActive && currentRoute != Screen.ActiveWorkout.route,
                    enter = fadeIn() + slideInVertically { it },
                    exit = fadeOut() + slideOutVertically { it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (showNavigation) Spacing.massive + Spacing.xl else Spacing.lg) // Adjust based on NavBar
                ) {
                    TrainingActivePill(
                        duration = "00:12:45", // Mock data
                        heartRate = "124",
                        onClick = { /* Go to Active Workout */ },
                        onDismiss = { /* Stop or dismiss */ }
                    )
                }

                // Contextual Navigation Bar (Group A & B)
                // Defined variables moved up
                
                val showContextualNav = currentRoute in contextualGroupA || currentRoute in contextualGroupB
                
                AnimatedVisibility(
                    visible = showContextualNav,
                    enter = fadeIn(animationSpec = tween(300)) + slideInVertically(animationSpec = tween(300)) { it },
                    exit = fadeOut(animationSpec = tween(250)) + scaleOut(targetScale = 0.9f, animationSpec = tween(250)) + slideOutVertically(animationSpec = tween(250)) { it / 2 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .zIndex(1f) // Ensure Contextual Nav Bar stays above Routine Toolbar
                        .padding(bottom = Spacing.massive + Spacing.xxxl + 16.dp, end = 16.dp)
                ) {
                    val (options, index, onSelect) = when {
                        currentRoute in contextualGroupA -> {
                             // Body Context: Body (Man) vs Composition (Ruler/Scale?)
                            Triple(
                                listOf(
                                    ContextualOption(
                                        iconPath = "M12.89 5.88H5.11C3.4 5.88 2 7.28 2 8.99V20.35C2 21.8 3.04 22.42 4.31 21.71L8.24 19.52C8.66 19.29 9.34 19.29 9.75 19.52L13.68 21.71C14.96 22.41 16 21.8 16 20.35V8.99C16 7.28 14.6 5.88 12.89 5.88Z M22 5.11V16.47C22 17.92 20.96 18.53 19.69 17.83L17.76 16.75C17.6 16.66 17.5 16.49 17.5 16.31V8.99C17.5 6.45 15.43 4.38 12.89 4.38H8.82002C8.45002 4.38 8.19002 3.99 8.36002 3.67C8.88002 2.68 9.92002 2 11.11 2H18.89C20.6 2 22 3.4 22 5.11Z", // album.svg
                                        label = "Cuerpo"
                                    ), 
                                    ContextualOption(
                                        iconPath = "M18.7273 8.36363H5.27272C4.65454 8.36363 4.14545 8.87272 4.14545 9.4909C4.14545 10.1091 4.65454 10.6182 5.27272 10.6182L8.94545 10.9091C9.05454 10.9091 9.16363 10.9818 9.16363 11.0909C9.30908 11.6727 9.38181 12.0364 9.38181 12.6545C9.38181 12.9091 9.34545 13.1636 9.27272 13.3818L7.38181 20.0727C7.23636 20.6909 7.56363 21.3091 8.18181 21.4545C8.79999 21.6 9.41817 21.2727 9.56363 20.6545L11.6727 15.3818H12.0364L14.1454 20.6545C14.2909 21.2727 14.9091 21.6364 15.5273 21.4545C16.1454 21.3091 16.4727 20.6545 16.3273 20.0727L14.4364 13.3818C14.3636 13.1273 14.3273 12.8727 14.3273 12.6545C14.3273 12.0727 14.4 11.6727 14.5454 11.0909C14.5818 10.9818 14.6545 10.9091 14.7636 10.9091L18.6909 10.6182C19.3091 10.6182 19.8182 10.1091 19.8182 9.4909C19.8545 8.87272 19.3454 8.36363 18.7273 8.36363ZM11.8909 6.98181C13.1273 6.98181 14.1454 5.96363 14.1454 4.72726C14.1454 3.4909 13.1273 2.47272 11.8909 2.47272C10.6545 2.47272 9.63636 3.4909 9.63636 4.72726C9.63636 5.96363 10.6182 6.98181 11.8909 6.98181Z M11.8909 2.47271C13.1273 2.47271 14.1454 3.49089 14.1454 4.72725C14.1454 5.96361 13.1273 6.9818 11.8909 6.9818C10.6545 6.9818 9.63635 5.96361 9.63635 4.72725C9.63635 3.49089 10.6182 2.47271 11.8909 2.47271ZM18.7273 8.36362C19.3454 8.36362 19.8545 8.87271 19.8545 9.49089C19.8545 10.1091 19.3454 10.6182 18.7273 10.6182L14.8 10.9091C14.6909 10.9091 14.5818 10.9818 14.5818 11.0909C14.4363 11.6727 14.3636 12.0363 14.3636 12.6545C14.3636 12.9091 14.4 13.1636 14.4727 13.3818L16.3636 20.0727C16.5091 20.6909 16.1818 21.3091 15.5636 21.4545C15.4545 21.4909 15.3818 21.4909 15.2727 21.4909C14.7636 21.4909 14.3273 21.1636 14.1818 20.6545L12.0727 15.3818H11.7091L9.59998 20.6545C9.45453 21.1636 9.01816 21.4909 8.50907 21.4909C8.39998 21.4909 8.32725 21.4909 8.21816 21.4545C7.59998 21.3091 7.27271 20.6545 7.41816 20.0727L9.30907 13.3818C9.3818 13.1273 9.41816 12.8727 9.41816 12.6545C9.41816 12.0727 9.34544 11.6727 9.19998 11.0909C9.16362 10.9818 9.09089 10.9091 8.9818 10.9091L5.30907 10.6182C4.69089 10.6182 4.1818 10.1091 4.1818 9.49089C4.1818 8.87271 4.69089 8.36362 5.30907 8.36362H18.7273ZM11.8909 2.10907C10.4363 2.10907 9.27271 3.27271 9.27271 4.72725C9.27271 6.1818 10.4363 7.34543 11.8909 7.34543C13.3454 7.34543 14.5091 6.1818 14.5091 4.72725C14.5091 3.27271 13.3091 2.10907 11.8909 2.10907ZM18.7273 7.99998H5.27271C4.43634 7.99998 3.7818 8.65452 3.7818 9.49089C3.7818 10.3273 4.43634 10.9818 5.27271 10.9818L8.87271 11.2727C9.01816 11.7818 9.05453 12.1454 9.05453 12.6545C9.05453 12.8727 9.01816 13.0909 8.9818 13.3091L7.09089 20C6.87271 20.8 7.34544 21.6363 8.14544 21.8545C8.29089 21.8909 8.39998 21.8909 8.54544 21.8909C9.19998 21.8909 9.81816 21.4545 9.99998 20.8L11.9273 15.9273L13.8545 20.8C14.0363 21.4545 14.6182 21.8909 15.3091 21.8909C15.4545 21.8909 15.5636 21.8909 15.7091 21.8545C16.5091 21.6363 16.9818 20.8 16.7636 20L14.8727 13.3091C14.8 13.0909 14.8 12.8727 14.8 12.6545C14.8 12.1454 14.8727 11.7818 14.9818 11.2727L18.8363 10.9818C19.6363 10.9818 20.3273 10.2909 20.3273 9.49089C20.2182 8.69089 19.5636 7.99998 18.7273 7.99998Z", // accessibility_2.svg
                                        label = "Composición"
                                    )
                                ),
                                if (currentRoute == Screen.BodyMeasurements.route) 0 else 1,
                                { idx: Int -> 
                                    val target = if (idx == 0) Screen.BodyMeasurements.route else Screen.VisualComposition.route
                                    navController.navigate(target) {
                                        // Pop up to start dest to save state, or pop self
                                        // Standard tab pattern: popUpTo(startDest) { saveState = true }
                                        popUpTo(Screen.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                        currentRoute in contextualGroupB -> {
                            // Workout Context: Workouts (Run) vs Routines (List)
                            val iconWorkouts = "M9.49358 9.4572C9.87058 9.4392 10.2496 9.49121 10.5636 9.67721L20.6466 16.3622C20.9966 16.5512 21.2346 16.8982 21.2816 17.2912C21.3626 17.9602 20.8846 18.5702 20.2166 18.6502C19.9456 18.6842 19.6786 18.6272 19.4446 18.4852L13.3886 14.4872L12.4146 16.1042L15.0846 16.8192C15.5326 16.9672 15.8586 17.3652 15.9156 17.8332C15.9956 18.5012 15.5166 19.1102 14.8486 19.1912C14.6626 19.2142 14.4766 19.1932 14.2896 19.1282L10.4086 18.0622C9.90158 17.9122 9.52258 17.5512 9.36858 17.0702C9.21458 16.5902 9.31058 16.0742 9.63858 15.6502L11.3166 13.0832L9.89858 12.1232L7.56658 13.7252C7.10258 14.0532 6.82058 14.2472 6.37958 14.3082L6.35258 14.3112C5.91958 14.3632 5.47258 14.2382 5.12158 13.9632L3.32558 12.4562C2.98758 12.1532 2.78758 11.9172 2.71958 11.3782C2.63358 10.6982 3.10158 10.2392 3.68058 10.2422C4.32858 10.2462 4.32758 10.3442 4.74158 10.5382L6.07658 11.6862L8.24858 10.1042C8.76358 9.71421 9.12958 9.4752 9.49358 9.4572ZM13.4701 6.9966C13.8741 6.7466 14.3961 6.7416 14.7631 6.9836C15.1351 7.2276 15.3271 7.67561 15.2661 8.15061L14.7331 10.6736L10.9601 8.3776L13.4701 6.9966ZM7.48948 4.7998C8.59548 4.7998 9.49548 5.7008 9.49548 6.8078C9.49548 7.9118 8.59548 8.8108 7.48948 8.8108C6.38448 8.8108 5.48348 7.9118 5.48348 6.8078C5.48348 5.7008 6.38448 4.7998 7.48948 4.7998Z" // running.svg
                            val iconRoutines = "M19.875 17.6933C20.289 17.6933 20.625 18.0294 20.625 18.4433C20.625 18.8584 20.289 19.1933 19.875 19.1933H10.125C9.711 19.1933 9.375 18.8584 9.375 18.4433C9.375 18.0294 9.711 17.6933 10.125 17.6933H19.875ZM6.125 17.6933C6.539 17.6933 6.875 18.0294 6.875 18.4433C6.875 18.8584 6.539 19.1933 6.125 19.1933H4.125C3.711 19.1933 3.375 18.8584 3.375 18.4433C3.375 18.0294 3.711 17.6933 4.125 17.6933H6.125ZM19.875 11.25C20.289 11.25 20.625 11.5861 20.625 12C20.625 12.415 20.289 12.75 19.875 12.75H10.125C9.711 12.75 9.375 12.415 9.375 12C9.375 11.5861 9.711 11.25 10.125 11.25H19.875ZM6.125 11.25C6.539 11.25 6.875 11.5861 6.875 12C6.875 12.415 6.539 12.75 6.125 12.75H4.125C3.711 12.75 3.375 12.415 3.375 12C3.375 11.5861 3.711 11.25 4.125 11.25H6.125ZM19.875 4.8067C20.289 4.8067 20.625 5.1427 20.625 5.5567C20.625 5.9707 20.289 6.3067 19.875 6.3067H10.125C9.711 6.3067 9.375 5.9707 9.375 5.5567C9.375 5.1427 9.711 4.8067 10.125 4.8067H19.875ZM6.125 4.8067C6.539 4.8067 6.875 5.1427 6.875 5.5567C6.875 5.9707 6.539 6.3067 6.125 6.3067H4.125C3.711 6.3067 3.375 5.9707 3.375 5.5567C3.375 5.1427 3.711 4.8067 4.125 4.8067H6.125Z" // list.svg
                            
                            Triple(
                                listOf(
                                    ContextualOption(iconPath = iconWorkouts, label = "Entrenos"), 
                                    ContextualOption(iconPath = iconRoutines, label = "Rutinas")
                                ),
                                if (currentRoute == Screen.Workouts.route) 0 else 1,
                                { idx: Int -> 
                                    val target = if (idx == 0) Screen.Workouts.route else Screen.Routines.route
                                    navController.navigate(target) {
                                        popUpTo(Screen.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                           )
                       }
                       else -> Triple(emptyList<ContextualOption>(), 0, {})
                   }
                   
                   @Suppress("UNCHECKED_CAST")
                   val safeOptions = options as? List<ContextualOption>
                    @Suppress("UNCHECKED_CAST")
                    val safeOnSelect = onSelect as? (Int) -> Unit
                    
                    if (!safeOptions.isNullOrEmpty() && safeOnSelect != null) {
                        ContextualNavBar(
                            hazeState = hazeState,
                            currentOption = index as Int,
                            options = safeOptions,
                            onOptionSelected = safeOnSelect
                        )
                    }
                }
                
                // Routine Floating Toolbar (Lifted from RoutinesScreen)
                // Shows only when on Routines screen, stacked above Contextual Nav Bar if present (though Routines doesn't have Contextual Nav usually)
                // Note: The original implementation in RoutinesScreen had it stacked above ContextualNavBar padding.
                // Routines screen is in 'contextualGroupB', so it DOES have ContextualNavBar (Workouts/Routines toggle).
                // So we need to position it above the ContextualNavBar.
                // Calculate exact offset to slide from behind ContextualNavBar
                // Gap = (58.dp + 16.dp) = 74.dp
                val density = androidx.compose.ui.platform.LocalDensity.current
                val slideOffset = with(density) { 74.dp.roundToPx() }
                
                // Calculate offset to hide behind FloatingNavBar
                // Toolbar Bottom (170dp) - FloatingNavBar Bottom (20dp) = 150dp
                val behindNavOffset = with(density) { 150.dp.roundToPx() }
                val offScreenOffset = with(density) { 500.dp.roundToPx() }

                AnimatedVisibility(
                    visible = currentRoute == Screen.Routines.route,
                    enter = slideInVertically(
                        initialOffsetY = { slideOffset }, // Slide up from exactly behind NavBar
                        animationSpec = tween(300)
                    ),
                    exit = slideOutVertically(
                        // Conditional Exit: 
                        // 1. If switching to a tab with ContextualNavBar (e.g. Workouts), slide behind it (slideOffset).
                        // 2. If switching to a tab with FloatingNavBar but NO Contextual (e.g. Home), slide behind FloatingNavBar (behindNavOffset).
                        // 3. If leaving to a screen with NO Navbar (e.g. Create Routine), slide off screen (offScreenOffset).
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
                ) {
                    RoutineFloatingToolbar(
                        hazeState = hazeState,
                        onAddClick = {
                            when (routinesSelectedTab) {
                                0 -> navController.navigate(Screen.CreateRoutine.route)
                                1 -> navController.navigate(Screen.CreateWeeklyRoutine.route)
                                2 -> navController.navigate(Screen.CreateProgram.route)
                            }
                        },
                        onAiClick = { 
                            navController.navigate(Screen.CreateAIRoutine.route)
                        }
                    )
                }

               // Floating Navigation Bar
               AnimatedVisibility(
                   visible = showNavigation,
                   enter = fadeIn() + slideInVertically { it },
                   exit = fadeOut() + slideOutVertically { it },
                   modifier = Modifier
                       .align(Alignment.BottomCenter)
                       .zIndex(2f) // Ensure FloatingNavBar is above RoutineFloatingToolbar (0f) and ContextualNavBar (1f) ? Actually Contextual is usually distinct, but this ensures it covers the sliding toolbar.
                       .padding(bottom = Spacing.xl)
               ) {
                   FloatingNavBar(
                       currentRoute = currentRoute,
                       isMenuOpen = isMenuOpen,
                       onNavigate = { route ->
                           isMenuOpen = false
                           
                           // Determine actual target route based on state history
                           val targetRoute = when (route) {
                               Screen.Workouts.route -> lastWorkoutRoute
                               Screen.BodyMeasurements.route -> lastBodyRoute
                               else -> route
                           }
                           
                           navController.navigate(targetRoute) {
                               popUpTo(Screen.Home.route) {
                                   saveState = true
                               }
                               launchSingleTop = true
                               restoreState = true
                           }
                       },
                       onMenuClick = { isMenuOpen = !isMenuOpen },
                       hazeState = hazeState
                   )
               }
                
                // Overlay to close menu when clicking outside
                if (isMenuOpen) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(2.5f) // Place overlay above FloatingNavBar (2f) but below Menu (3f) for proper click capture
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
                                transformOrigin = TransformOrigin(1f, 1f), // iOS-style: from bottom-right corner
                                animationSpec = spring(
                                    dampingRatio = 0.7f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ),
                    exit = fadeOut(animationSpec = tween(durationMillis = 100)) + 
                           scaleOut(
                               targetScale = 0.5f,
                               transformOrigin = TransformOrigin(1f, 1f),
                               animationSpec = tween(durationMillis = 100)
                           ),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .zIndex(3f) // Ensure CornerMenu is above EVERYTHING (FloatingNavBar is 2f)
                        .padding(end = Spacing.lg, bottom = Spacing.massive + Spacing.xxxl + 16.dp)
                ) {
                    CornerMenu(
                        hazeState = hazeState,
                        onMenuItemClick = { item ->
                            isMenuOpen = false
                            when (item) {
                                "Perfil" -> navController.navigate(Screen.Profile.route)
                                "Configuraciones" -> navController.navigate(Screen.Settings.route)
                                "Ejercicios" -> navController.navigate(Screen.Exercises.route)
                                "Comunidad" -> navController.navigate(Screen.Community.route)
                                "Noticias" -> navController.navigate(Screen.News.route)
                            }
                        }
                    )
                }
                
                // 3. TopBar Layer (Fixed on Top)
                // zIndex ensures TopBar is ALWAYS rendered above NavHost content during transitions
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
