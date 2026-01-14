package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.relation.ProgramWithWeeklyRoutines
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.ui.components.routines.ProgramCardData
import com.schwarckstudio.lionfitness.ui.components.routines.Routine
import com.schwarckstudio.lionfitness.ui.components.routines.WeeklyRoutineData
import com.schwarckstudio.lionfitness.ui.components.routines.WeeklyRoutineWorkout
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoutinesViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoutinesUiState())
    
    val uiState: StateFlow<RoutinesUiState> = combine(
        routinesRepository.getAllIndividualRoutines(),
        routinesRepository.getAllWeeklyRoutines(),
        routinesRepository.getAllPrograms()
    ) { routines, weeklyRoutines, programs ->
        RoutinesUiState(
            routines = routines.map { it.toUiModel() },
            weeklyRoutines = weeklyRoutines.map { it.toUiModel() },
            programs = programs.map { it.toUiModel() }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RoutinesUiState()
    )

    init {
        checkAndSeedData()
    }

    private fun checkAndSeedData() {
        viewModelScope.launch {
            if (!routinesRepository.hasRoutines() && !routinesRepository.hasWeeklyRoutines() && !routinesRepository.hasPrograms()) {
                seedData()
            }
        }
    }

    private suspend fun seedData() {
        // Seed Routines
        val sampleRoutines = generateSampleRoutineEntities()
        sampleRoutines.forEach { routinesRepository.insertRoutine(it) }

        // Seed Routine CrossRefs (Placeholder logic since we don't have Exercises yet, but structure is needed)
        // In reality we would seed exercises first, then link them. 
        // For now, assuming empty cross refs is fine as we just want the routine to exist without crashing.

        // Seed Weekly Routines
        val sampleWeekly = generateSampleWeeklyRoutineEntities()
        sampleWeekly.forEach { routinesRepository.insertWeeklyRoutine(it) }

        // Seed Programs
        val samplePrograms = generateSampleProgramEntities()
        samplePrograms.forEach { routinesRepository.insertProgram(it) }
    }

    // --- Mappers ---

    private fun RoutineWithExercises.toUiModel(): Routine {
        // Map pseudo-random colors based on ID for visual consistency
        val accentColor = when (routine.id.hashCode() % 4) {
            0 -> Color(0xFF6366F1) // Indigo
            1 -> Color(0xFFEC4899) // Pink
            2 -> Color(0xFF10B981) // Emerald
            else -> Color(0xFFF59E0B) // Amber
        }

        return Routine(
            id = routine.id,
            name = routine.name,
            description = routine.description ?: "Sin descripción",
            imageUrl = "",
            exercisesCount = exercises.size,
            estimatedMinutes = (routine.suggestedDuration / 60000).toInt(), // assuming ms
            accentColor = accentColor,
            isActive = false // Logic for active state could be checking execution status
        )
    }

    private fun WeeklyRoutineWithRoutines.toUiModel(): WeeklyRoutineData {
        // Mocking workout display data. In real app we'd map "routines" list to WeeklyRoutineWorkout objects.
        // For seed data "w1", let's manually reconstruct the workouts to keep the UI looking good.
        val workoutsList = when(weeklyRoutine.id) {
            "w1" -> listOf(
                WeeklyRoutineWorkout("1", "L", "Pecho y Bíceps", "Press Banca • Curl Barra"),
                WeeklyRoutineWorkout("2", "M", "Espalda y Tríceps", "Dominadas • Fondos"),
                WeeklyRoutineWorkout("3", "X", "Pierna Completa", "Sentadilla • Peso Muerto"),
                WeeklyRoutineWorkout("4", "J", "Hombro", "Press Militar • Elevaciones"),
                WeeklyRoutineWorkout("5", "V", "Brazo", "Curl Martillo • Press Francés")
            )
            "w2" -> listOf(
                WeeklyRoutineWorkout("1", "L", "Full Body A", "Sentadilla • Press Banca"),
                WeeklyRoutineWorkout("2", "M", "HIIT & Core", "Sprints • Burpees"),
                WeeklyRoutineWorkout("3", "X", "Full Body B", "Peso Muerto • Press Militar")
            )
            else -> emptyList()
        }

        return WeeklyRoutineData(
            id = weeklyRoutine.id,
            title = weeklyRoutine.name,
            tag = if(weeklyRoutine.id == "w1") "EN USO" else "Hace 3 meses", // Logic typically involves lastPerformed
            isActive = weeklyRoutine.id == "w1",
            workouts = workoutsList,
            daysPerWeek = if (workoutsList.isNotEmpty()) workoutsList.size else 5, // Fallback
            totalWorkouts = if (workoutsList.isNotEmpty()) workoutsList.size else 5,
            difficulty = weeklyRoutine.difficulty.value.toFloat() + 0.5f, // Map Enum 1/2/3 to Float if needed for UI stars
            quality = weeklyRoutine.compositionQuality
        )
    }

    private fun ProgramWithWeeklyRoutines.toUiModel(): ProgramCardData {
        val level = weeklyRoutines.firstOrNull()?.difficulty?.label ?: "Intermedio" // Simplified logic
        
        val color = when (program.id) {
            "p1" -> Color(0xFF6366F1)
            "p2" -> Color(0xFF10B981)
            else -> Color(0xFFEC4899)
        }

        return ProgramCardData(
            id = program.id,
            name = program.name,
            description = program.description ?: "",
            weeksDuration = ((program.endDate - program.startDate) / (7 * 24 * 60 * 60 * 1000)).toInt().coerceAtLeast(1),
            daysPerWeek = 4, // Placeholder/Average
            level = program.difficulty.label,
            accentColor = color,
            progress = if (program.isActive) 0.35f else 0f,
            isActive = program.isActive,
            caloriesBurned = ((program.executionCount * 300) / 7).coerceAtLeast(0) // Rough estimate
        )
    }

    // --- Sample Data Generators (Entities) ---

    private fun generateSampleRoutineEntities(): List<RoutineEntity> {
        return listOf(
            RoutineEntity(id="1", name="Push Day", description="Pecho, hombros y tríceps", isAiCreated=false, isSynced=false, executionCount=0, userNotes="", equipmentUsed=listOf(), muscleGroups=listOf(), lastPerformed=null, difficulty=Difficulty.INTERMEDIATE, recordsInRoutine=listOf(), weightVolume=0.0, setVolume=0, achievedRecords=listOf(), caloriesBurned=300, userBpm=0, avgRir=0f, activeDuration=0, userDuration=0, suggestedDuration=55*60000L),
            RoutineEntity(id="2", name="Pull Day", description="Espalda y bíceps", isAiCreated=false, isSynced=false, executionCount=0, userNotes="", equipmentUsed=listOf(), muscleGroups=listOf(), lastPerformed=null, difficulty=Difficulty.INTERMEDIATE, recordsInRoutine=listOf(), weightVolume=0.0, setVolume=0, achievedRecords=listOf(), caloriesBurned=300, userBpm=0, avgRir=0f, activeDuration=0, userDuration=0, suggestedDuration=50*60000L),
            RoutineEntity(id="3", name="Leg Day", description="Cuádriceps, isquios y glúteos", isAiCreated=false, isSynced=false, executionCount=0, userNotes="", equipmentUsed=listOf(), muscleGroups=listOf(), lastPerformed=null, difficulty=Difficulty.ADVANCED, recordsInRoutine=listOf(), weightVolume=0.0, setVolume=0, achievedRecords=listOf(), caloriesBurned=400, userBpm=0, avgRir=0f, activeDuration=0, userDuration=0, suggestedDuration=60*60000L),
            RoutineEntity(id="4", name="Full Body", description="Entrenamiento de cuerpo completo", isAiCreated=false, isSynced=false, executionCount=0, userNotes="", equipmentUsed=listOf(), muscleGroups=listOf(), lastPerformed=null, difficulty=Difficulty.ADVANCED, recordsInRoutine=listOf(), weightVolume=0.0, setVolume=0, achievedRecords=listOf(), caloriesBurned=500, userBpm=0, avgRir=0f, activeDuration=0, userDuration=0, suggestedDuration=45*60000L)
        )
    }

    private fun generateSampleWeeklyRoutineEntities(): List<WeeklyRoutineEntity> {
        return listOf(
            WeeklyRoutineEntity(
                id="w1", name="Mi Rutina de Volumen", isProgramExecution=false, isIndividualExecution=false, isSynced=false, isAiCreated=false, aiAnalysis="", executionCount=0, userNotes="", description="", startDate=0, endDate=0, 
                lastPerformed=System.currentTimeMillis(), difficulty=Difficulty.INTERMEDIATE, recordsInRoutine=listOf(), muscleFocusStats=mapOf(), compositionQuality=95f, weightVolume=0.0, totalTime=0, setVolume=0, dailyCalories=mapOf(), weeklyBpm=mapOf(), avgRir=0f
            ),
            WeeklyRoutineEntity(
                id="w2", name="Definición Verano", isProgramExecution=false, isIndividualExecution=false, isSynced=false, isAiCreated=false, aiAnalysis="", executionCount=0, userNotes="", description="", startDate=0, endDate=0, 
                lastPerformed=System.currentTimeMillis() - 86400000L * 90, difficulty=Difficulty.ADVANCED, recordsInRoutine=listOf(), muscleFocusStats=mapOf(), compositionQuality=88f, weightVolume=0.0, totalTime=0, setVolume=0, dailyCalories=mapOf(), weeklyBpm=mapOf(), avgRir=0f
            )
        )
    }

    private fun generateSampleProgramEntities(): List<ProgramEntity> {
        val now = System.currentTimeMillis()
        val week = 604800000L
        return listOf(
            ProgramEntity(
                id="p1", name="Hypertrophy Max", executionCount=10, isActive=true, isAiCreated=false, isSynced=false, userNotes="", description="Programa avanzado de hipertrofia muscular con periodización", aiAnalysis="", compositionQuality=90f, lastPerformed=now, 
                startDate=now - (4 * week), endDate=now + (8 * week), difficulty=Difficulty.ADVANCED, recordsInProgram=listOf(), weightVolume=0.0, setVolume=0, weeklyCalories=mapOf(), programBpm=mapOf()
            ),
            ProgramEntity(
                id="p2", name="Fuerza Funcional", executionCount=0, isActive=false, isAiCreated=false, isSynced=false, userNotes="", description="Mejora tu rendimiento atlético general", aiAnalysis="", compositionQuality=85f, lastPerformed=null, 
                startDate=now, endDate=now + (8 * week), difficulty=Difficulty.INTERMEDIATE, recordsInProgram=listOf(), weightVolume=0.0, setVolume=0, weeklyCalories=mapOf(), programBpm=mapOf()
            ),
            ProgramEntity(
                id="p3", name="Principiante Total", executionCount=0, isActive=false, isAiCreated=false, isSynced=false, userNotes="", description="Tu primer programa de entrenamiento con progresión guiada", aiAnalysis="", compositionQuality=80f, lastPerformed=null, 
                startDate=now, endDate=now + (6 * week), difficulty=Difficulty.BEGINNER, recordsInProgram=listOf(), weightVolume=0.0, setVolume=0, weeklyCalories=mapOf(), programBpm=mapOf()
            )
        )
    }
}

data class RoutinesUiState(
    val routines: List<Routine> = emptyList(),
    val weeklyRoutines: List<WeeklyRoutineData> = emptyList(),
    val programs: List<ProgramCardData> = emptyList()
)
