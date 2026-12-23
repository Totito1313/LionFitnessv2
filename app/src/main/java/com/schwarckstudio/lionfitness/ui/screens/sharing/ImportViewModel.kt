package com.schwarckstudio.lionfitness.ui.screens.sharing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.dto.remote.SharedContentDto
import com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.model.Resource
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.SharedContentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.schwarckstudio.lionfitness.data.repository.MissingExercise

@HiltViewModel
class ImportViewModel @Inject constructor(
    private val sharedContentRepository: SharedContentRepository,
    private val routinesRepository: com.schwarckstudio.lionfitness.data.repository.RoutinesRepository,
    private val exerciseRepository: ExerciseRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    private val _importState = MutableStateFlow<Resource<SharedContentDto>?>(null)
    val importState = _importState.asStateFlow()

    fun fetchSharedContent(uuid: String) {
        viewModelScope.launch {
            _importState.value = Resource.Loading()
            try {
                val result = sharedContentRepository.fetchContent(uuid)
                // result is already Resource<SharedContentDto>
                _importState.value = result
            } catch (e: Exception) {
                _importState.value = Resource.Error(e.message ?: "Error al obtener contenido")
            }
        }
    }

    private val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }

    fun confirmImport() {
        val currentContent = (_importState.value as? Resource.Success)?.data
        if (currentContent != null) {
            viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                _importState.value = Resource.Loading()
                try {
                    when (currentContent.type) {
                        "ROUTINE" -> importRoutine(currentContent.contentJson)
                        "WEEKLY_ROUTINE" -> importWeeklyRoutine(currentContent.contentJson)
                        "PROGRAM" -> importProgram(currentContent.contentJson)
                        else -> throw IllegalArgumentException("Unknown type: ${currentContent.type}")
                    }
                    _importState.value = null // Close dialog on success
                } catch (e: Exception) {
                    _importState.value = Resource.Error("Error al importar: ${e.message}")
                }
            }
        }
    }

    private suspend fun importRoutine(jsonElement: kotlinx.serialization.json.JsonElement) {
        val dto = json.decodeFromJsonElement(com.schwarckstudio.lionfitness.data.dto.export.RoutineExportDto.serializer(), jsonElement)
        saveRoutine(dto)
    }

    private suspend fun saveRoutine(dto: com.schwarckstudio.lionfitness.data.dto.export.RoutineExportDto): String {
        val newId = java.util.UUID.randomUUID().toString()
        // RoutineEntity fields (from entity file):
        // id, name, isAiCreated, isSynced, isImported, executionCount, userNotes, description,
        // muscleGroups, equipmentUsed, lastPerformed, difficulty, recordsInRoutine, weightVolume,
        // setVolume, achievedRecords, caloriesBurned, userBpm, avgRir, activeDuration, userDuration, suggestedDuration
        val entity = com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity(
            id = newId,
            name = dto.name,
            isAiCreated = false,
            isSynced = false,
            isImported = true,
            executionCount = 0,
            userNotes = dto.notes,
            description = dto.description,
            muscleGroups = dto.muscleGroups,
            equipmentUsed = dto.equipmentUsed,
            lastPerformed = null,
            difficulty = dto.difficulty,
            recordsInRoutine = emptyList(),
            weightVolume = 0.0,
            setVolume = dto.exercises.sumOf { it.sets },
            achievedRecords = emptyList(),
            caloriesBurned = 0,
            userBpm = 0,
            avgRir = 0f,
            activeDuration = 0L,
            userDuration = 0L,
            suggestedDuration = dto.estimatedDurationMs,
            iconKey = dto.iconKey,
            color = dto.color
        )
        exerciseRepository.addMissing(dto.exercises.map { MissingExercise(it.exerciseId, it.exerciseName, it.measure) }, settings.language.first())
        routinesRepository.saveRoutine(
            entity,
            dto.exercises.map {
                RoutineExerciseCrossRef(newId, it.exerciseId, it.orderIndex, it.sets, it.reps, it.supersetGroupId)
            },
            dto.exercises.flatMap { exercise ->
                exercise.setsDetails.map { set ->
                    RoutineSetEntity(
                        routineId = newId,
                        exerciseId = exercise.exerciseId,
                        setNumber = set.setNumber,
                        type = set.type,
                        repsType = set.repsType,
                        repsMin = set.repsMin,
                        repsMax = set.repsMax,
                        targetWeight = set.targetWeight,
                        targetRpe = set.targetRpe,
                        restTimeSeconds = set.restTimeSeconds,
                        timeDuration = set.timeDuration,
                        distance = set.distance
                    )
                }
            }
        )
        return newId
    }

    private suspend fun importWeeklyRoutine(jsonElement: kotlinx.serialization.json.JsonElement) {
        val dto = json.decodeFromJsonElement(com.schwarckstudio.lionfitness.data.dto.export.WeeklyRoutineExportDto.serializer(), jsonElement)
        saveWeeklyRoutine(dto)
    }

    private suspend fun saveWeeklyRoutine(dto: com.schwarckstudio.lionfitness.data.dto.export.WeeklyRoutineExportDto): String {
        val newId = java.util.UUID.randomUUID().toString()
        
        val routineIdMap = mutableMapOf<String, String>()
        dto.routines.forEach { routineDto ->
            val newRoutineId = saveRoutine(routineDto)
            routineIdMap[routineDto.id] = newRoutineId
        }

        // WeeklyRoutineEntity fields (from entity file):
        // id, name, isProgramExecution, isIndividualExecution, isSynced, isImported, isAiCreated, 
        // aiAnalysis, executionCount, userNotes, description, isActive, startDate, endDate, 
        // lastPerformed, difficulty, recordsInRoutine, muscleFocusStats, compositionQuality, 
        // weightVolume, totalTime, setVolume, dailyCalories, weeklyBpm, avgRir
        val entity = com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity(
            id = newId,
            name = dto.name,
            description = dto.description,
            difficulty = dto.difficulty,
            isActive = false,
            isImported = true,
            isProgramExecution = false,
            isIndividualExecution = true,
            isSynced = false,
            isAiCreated = false,
            aiAnalysis = "",
            executionCount = 0,
            userNotes = "",
            startDate = 0L,
            endDate = 0L,
            lastPerformed = null,
            recordsInRoutine = emptyList(),
            muscleFocusStats = dto.muscleFocus,
            compositionQuality = 0f,
            weightVolume = 0.0,
            totalTime = 0L,
            setVolume = 0,
            dailyCalories = emptyMap(),
            weeklyBpm = emptyMap(),
            avgRir = 0f,
            iconKey = dto.iconKey
        )
        routinesRepository.insertWeeklyRoutine(entity)

        dto.schedule.forEach { item ->
            val newRoutineId = routineIdMap[item.routineId] ?: return@forEach
            com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef(
                weeklyRoutineId = newId,
                routineId = newRoutineId,
                dayOfWeek = item.dayOfWeek,
                orderInDay = item.orderInDay
            ).also { routinesRepository.insertWeeklyRoutineRoutineCrossRef(it) }
        }
        return newId
    }

    private suspend fun importProgram(jsonElement: kotlinx.serialization.json.JsonElement) {
        val dto = json.decodeFromJsonElement(com.schwarckstudio.lionfitness.data.dto.export.ProgramExportDto.serializer(), jsonElement)
        saveProgram(dto)
    }

    private suspend fun saveProgram(dto: com.schwarckstudio.lionfitness.data.dto.export.ProgramExportDto) {
        val newId = java.util.UUID.randomUUID().toString()

        val weeklyRoutineIdMap = mutableMapOf<String, String>()
        dto.weeklyRoutines.forEach { wrDto ->
            val newWrId = saveWeeklyRoutine(wrDto)
            weeklyRoutineIdMap[wrDto.id] = newWrId
        }

        // ProgramEntity fields (from entity file):
        // id, name, executionCount, isActive, isAiCreated, isSynced, isImported, userNotes, 
        // description, aiAnalysis, compositionQuality, lastPerformed, startDate, endDate, 
        // difficulty, recordsInProgram, weightVolume, setVolume, weeklyCalories, programBpm
        val entity = com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity(
            id = newId,
            name = dto.name,
            description = dto.description,
            difficulty = dto.difficulty,
            isActive = false,
            isImported = true,
            executionCount = 0,
            isAiCreated = false,
            isSynced = false,
            userNotes = "",
            aiAnalysis = "",
            compositionQuality = 0f,
            lastPerformed = null,
            startDate = 0L,
            endDate = 0L,
            recordsInProgram = emptyList(),
            weightVolume = 0.0,
            setVolume = 0,
            weeklyCalories = emptyMap(),
            programBpm = emptyMap(),
            iconKey = dto.iconKey
        )
        routinesRepository.insertProgram(entity)

        dto.schedule.forEach { item ->
            val newWrId = weeklyRoutineIdMap[item.weeklyRoutineId] ?: return@forEach
            com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef(
                programId = newId,
                weeklyRoutineId = newWrId,
                weekNumber = item.weekNumber,
                phaseNumber = item.phaseNumber,
                phaseName = item.phaseName,
                phaseFocus = item.phaseFocus,
                phaseDescription = item.phaseDescription,
                phaseCalories = item.phaseCalories,
                phaseDietType = item.phaseDietType,
                phaseSupplements = item.phaseSupplements
            ).also { routinesRepository.insertProgramWeeklyRoutineCrossRef(it) }
        }
    }

    fun dismiss() {
        _importState.value = null
    }
}
