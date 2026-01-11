package com.schwarckstudio.lionfitness.ui.navigation

/**
 * LionFitness Navigation Routes
 * Defines all navigation destinations in the app
 */
sealed class Screen(val route: String) {
    // Main tabs
    data object Home : Screen("home")
    data object Statistics : Screen("statistics")
    data object Routines : Screen("routines")
    data object Workouts : Screen("workouts")
    data object BodyMeasurements : Screen("body_measurements")
    data object VisualComposition : Screen("visual_composition")
    
    // Onboarding
    data object GetStarted : Screen("get_started")
    data object Onboarding : Screen("onboarding")
    data object Welcome : Screen("welcome") // New User Success
    data object WelcomeBack : Screen("welcome_back/{isFirstTime}") {
        fun createRoute(isFirstTime: Boolean) = "welcome_back/$isFirstTime"
    }
    data object AuthRouter : Screen("auth_router")
    
    // Auth
    data object Login : Screen("login")

    
    // Detail screens
    data object RoutineDetail : Screen("routine/{routineId}") {
        fun createRoute(routineId: String) = "routine/$routineId"
    }
    
    data object WorkoutDetail : Screen("workout/{workoutId}") {
        fun createRoute(workoutId: String) = "workout/$workoutId"
    }

    data object ActiveTraining : Screen("active_training")
    
    data object ActiveWorkout : Screen("active_workout/{routineId}") {
        fun createRoute(routineId: String) = "active_workout/$routineId"
    }
    
    data object WorkoutSummary : Screen("workout_summary/{workoutId}") {
        fun createRoute(workoutId: String) = "workout_summary/$workoutId"
    }
    
    // Settings & Profile
    data object Profile : Screen("profile")
    data object Settings : Screen("settings")
    data object Exercises : Screen("exercises")
    data object Community : Screen("community")
    data object News : Screen("news")
    
    data object ExerciseDetail : Screen("exercise_detail/{exerciseId}") {
        fun createRoute(exerciseId: String) = "exercise_detail/$exerciseId"
    }
    
    // Creation Screens
    data object CreateRoutine : Screen("create_routine")
    data object CreateWeeklyRoutine : Screen("create_weekly_routine")
    data object CreateProgram : Screen("create_program")
    data object CreateAIRoutine : Screen("create_ai_routine")
    
    companion object {
        // Main navigation items for FloatingNavBar
        val mainTabs = listOf(Home, Statistics, Routines, BodyMeasurements)
    }
}
