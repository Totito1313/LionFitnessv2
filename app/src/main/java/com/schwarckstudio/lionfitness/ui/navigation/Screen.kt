package com.schwarckstudio.lionfitness.ui.navigation

import com.schwarckstudio.lionfitness.domain.logic.ReadyRoutine
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.ui.screens.tools.Tool
import kotlinx.serialization.Serializable

/**
 * LionFitness Navigation Destinations
 * Type-Safe definitions for Navigation 3
 */
@Serializable
sealed interface Screen {
    // Main tabs
    @Serializable data object Home : Screen
    @Serializable data object Statistics : Screen
    @Serializable data object Routines : Screen
    @Serializable data object Workouts : Screen
    @Serializable data object BodyMeasurements : Screen
    @Serializable data object Muscles : Screen
    
    // Onboarding
    @Serializable data object GetStarted : Screen
    @Serializable data object Onboarding : Screen
    @Serializable data object WelcomeBack : Screen
    
    @Serializable data object AuthRouter : Screen
    
    // Auth
    @Serializable data object Login : Screen

    // Detail screens
    @Serializable 
    data class RoutineDetail(val routineId: String) : Screen
    
    @Serializable 
    data class WeeklyRoutineDetail(val weeklyRoutineId: String) : Screen
    
    @Serializable 
    data class ProgramDetail(val programId: String, val ask: ProgramAsk? = null) : Screen
    
    @Serializable 
    data class WorkoutDetail(val workoutId: String) : Screen
    
    /** Corregir un entreno guardado. */
    @Serializable data class EditWorkout(val workoutId: String) : Screen

    /** Dos entrenos, uno junto a otro. */
    @Serializable data class CompareWorkouts(val first: String, val second: String) : Screen

    @Serializable data object ActiveTraining : Screen
    
    @Serializable 
    data class ActiveWorkout(val routineId: String) : Screen
    
    @Serializable 
    data class WorkoutSummary(val workoutId: String) : Screen
    
    @Serializable 
    data class RepeatWorkout(val sessionId: String) : Screen
    
    // Settings & Profile
    @Serializable data object Profile : Screen
    @Serializable data object Settings : Screen

    /** Una de las páginas de Ajustes. */
    @Serializable data class SettingsPage(val section: SettingsSection) : Screen
    @Serializable data object License : Screen
    @Serializable data object Credits : Screen
    @Serializable data object TrashBin : Screen

    /** Qué lleva la isla de navegación y en qué orden. */
    @Serializable data object Island : Screen

    /** La tarjeta de un tema, para retocarla y compartirla. [id] dice cuál, como en `shareDataOf`. */
    @Serializable data class Share(val topic: ShareTopic, val id: String? = null) : Screen

    /** Los retos del mes y las insignias. */
    @Serializable data object Challenges : Screen

    /** Un año de entrenos, en páginas que se deslizan y se comparten. */
    @Serializable data class Year(val year: Int) : Screen

    /** Cómo le fue a la persona en cada entreno, sus notas y cómo le sienta cada ejercicio. */
    @Serializable data object Journal : Screen

    /** Las fotos de progreso, para compararlas. Con un músculo, las suyas. */
    @Serializable data class Photos(val muscle: Muscle? = null) : Screen

    /** Las calculadoras, o una de ellas; [exerciseId], el ejercicio del que se quieren los porcentajes. */
    @Serializable data class Tools(val tool: Tool? = null, val exerciseId: String? = null) : Screen

    /** Todo lo que la app aconseja ahora. */
    @Serializable data object Coach : Screen

    /** Las rutinas que vienen con la app. Con [open], esa entra abierta. */
    @Serializable data class ReadyRoutines(val open: ReadyRoutine? = null) : Screen

    /** Una rutina hecha para lo que falta. Con un músculo, para ese. */
    @Serializable data class Recommend(val muscle: Muscle? = null) : Screen

    /** Dos ejercicios frente a frente. Sin decir cuáles, los que más sentido tiene comparar. */
    @Serializable data class Compare(val first: String? = null, val second: String? = null) : Screen

    /** Los datos de la persona, para contárselos a su IA. */
    @Serializable data object AiExport : Screen

    /** Hablar con una IA, con la clave de cada quien. */
    @Serializable data object Trainer : Screen

    /** Qué bloques lleva Inicio, Progreso o Cuerpo. */
    @Serializable data class Customize(val page: BlockPage) : Screen

    /** Lo que se toma y el catálogo de suplementos. En revisión: solo se llega desde Administración. */
    @Serializable data object Supplements : Screen
    @Serializable data class Substance(val id: String) : Screen

    /** Administración; con [page], una de sus páginas. */
    @Serializable data class Admin(val page: String? = null) : Screen
    @Serializable data object Exercises : Screen
    @Serializable data object Community : Screen
    @Serializable data object News : Screen
    @Serializable data class Gym(val gymId: String) : Screen

    /** Solo para quien lleva ese gimnasio. */
    @Serializable data class GymAdmin(val gymId: String) : Screen
    
    @Serializable 
    data class ExerciseDetail(val exerciseId: String) : Screen
    
    /** Elegir ejercicios del catálogo. Con [replacing] se elige uno solo, en lugar de ese; [exclude] no se ofrecen. */
    @Serializable data class ExerciseSelection(val replacing: String? = null, val exclude: List<String> = emptyList()) : Screen

    @Serializable data object CreateCustomExercise : Screen
    

    
    // Creation Screens
    @Serializable 
    data class CreateRoutine(
        val routineId: String? = null,
        val isEditMode: Boolean = false,
        val preloadedExerciseIds: List<String> = emptyList() // For creating from workout history
    ) : Screen
    @Serializable 
    data class CreateWeeklyRoutine(
        val weeklyRoutineId: String? = null,
        val isEditMode: Boolean = false
    ) : Screen
    @Serializable 
    data class CreateProgram(
        val programId: String? = null,
        val isEditMode: Boolean = false
    ) : Screen
    @Serializable    data object ImportRoutine : Screen {
        fun createRoute(routineJson: String) = "import_routine/$routineJson"
    }
    
    companion object {
        // Main navigation items usage helpers
        // We can check types directly now: screen is Screen.Home
    }
}

/** Las páginas de Ajustes. */
enum class SettingsSection { Look, Training, Watch, Layout, Modules, Community, Alerts, Data }

/** Lo que se quiere hacer con un programa al abrirlo. */
enum class ProgramAsk { ChangeWeek, Times }
