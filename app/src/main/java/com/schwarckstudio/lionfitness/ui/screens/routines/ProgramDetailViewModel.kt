package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.relation.ProgramWithWeeklyRoutines
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.serialization.json.Json
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseSupplement

data class ProgramPhaseUi(
    val number: Int,
    val name: String,
    val weekRange: String,
    val weeks: IntRange,
    val focus: String,
    val weeklyRoutines: List<WeeklyRoutineEntity>,
    val description: String = "",
    val calories: Int? = null,
    val dietType: String? = null,
    val supplements: List<PhaseSupplement> = emptyList()
)

data class ProgramDetailUiState(
    val program: ProgramEntity? = null,
    val phases: List<ProgramPhaseUi> = emptyList(),
    val executions: List<com.schwarckstudio.lionfitness.data.local.entity.ProgramExecutionEntity> = emptyList(),
    val totalWeeks: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ProgramDetailViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository,
    private val shareContentUseCase: com.schwarckstudio.lionfitness.domain.usecase.sharing.ShareContentUseCase,
    private val qrCodeGenerator: com.schwarckstudio.lionfitness.util.QrCodeGenerator
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ProgramDetailUiState())
    val uiState: StateFlow<ProgramDetailUiState> = _uiState.asStateFlow()
    
    // Sharing State
    private val _shareState = MutableStateFlow<com.schwarckstudio.lionfitness.data.model.Resource<android.graphics.Bitmap>?>(null)
    val shareState: StateFlow<com.schwarckstudio.lionfitness.data.model.Resource<android.graphics.Bitmap>?> = _shareState.asStateFlow()

    fun clearShareState() {
        _shareState.value = null
    }

    fun shareProgram(programId: String) {
        viewModelScope.launch {
            _shareState.value = com.schwarckstudio.lionfitness.data.model.Resource.Loading()
            
            val linkResult = shareContentUseCase(programId, com.schwarckstudio.lionfitness.data.dto.export.ExportType.PROGRAM)
            
            if (linkResult is com.schwarckstudio.lionfitness.data.model.Resource.Success) {
                // Generate QR from Link
                val qrResult = qrCodeGenerator.generateQrCode(linkResult.data!!)
                _shareState.value = qrResult
            } else {
                _shareState.value = com.schwarckstudio.lionfitness.data.model.Resource.Error((linkResult as com.schwarckstudio.lionfitness.data.model.Resource.Error).message ?: "Error generando enlace")
            }
        }
    }
    
    private var loading: Job? = null

    fun loadProgram(programId: String) {
        // Se sigue un solo programa: el anterior, si cambia, no debe volver a pantalla
        loading?.cancel()
        loading = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.program?.id != programId, error = null) }
            
            try {
                combine(
                    routinesRepository.getProgramWithWeeklyRoutines(programId),
                    routinesRepository.getProgramWeeklyRoutineCrossRefs(programId)
                ) { programWithWeekly: ProgramWithWeeklyRoutines?, crossRefs: List<ProgramWeeklyRoutineCrossRef> ->
                    Pair(programWithWeekly, crossRefs)
                }.collect { (programWithWeekly, crossRefs) ->
                    if (programWithWeekly != null) {
                        // Calculate duration in weeks based on crossRefs or dates
                        val maxWeek = crossRefs.maxOfOrNull { it.weekNumber } ?: 0
                        val totalWeeksFromRefs = maxWeek
                        
                        // Use dates as fallback or primary if refs are empty?
                        // Let's use maxWeek from refs as it's more accurate to structure.
                        // Or existing date logic if refs empty.
                        val durationMs = programWithWeekly.program.endDate - programWithWeekly.program.startDate
                        val estimatedWeeks = (durationMs / (7L * 24L * 60L * 60L * 1000L)).toInt().coerceAtLeast(1)
                        
                        val totalWeeks = if (totalWeeksFromRefs > 0) totalWeeksFromRefs else estimatedWeeks
 
                        // Build phases from cross-refs using phase data
                        val weeklyMap = programWithWeekly.weeklyRoutines.associateBy { it.id }
                        
                        // Group cross-refs by phase number
                        val phasesGrouped = crossRefs
                            .groupBy { it.phaseNumber }
                            .toSortedMap()
                        
                        val phases = phasesGrouped.map { (phaseNum, phaseRefs) ->
                            // Get phase metadata from first ref (all refs in same phase have same name/focus)
                            val firstRef = phaseRefs.first()
                            val phaseName = firstRef.phaseName.ifEmpty { "Fase $phaseNum" }
                            val phaseFocus = firstRef.phaseFocus.ifEmpty { "General" }
                            
                            // Calculate week range for this phase
                            val minWeek = phaseRefs.minOf { it.weekNumber }
                            val maxWeekInPhase = phaseRefs.maxOf { it.weekNumber }
                            val weekRange = if (minWeek == maxWeekInPhase) {
                                "Semana $minWeek"
                            } else {
                                "Semanas $minWeek-$maxWeekInPhase"
                            }
                            
                            // Get weekly routines WITH their week counts (not distinct!)
                            // Group by weeklyRoutineId to get counts, then map to entity
                            val routinesWithCounts = phaseRefs
                                .groupBy { it.weeklyRoutineId }
                                .mapNotNull { (wrId, refs) ->
                                    weeklyMap[wrId]?.let { entity ->
                                        // Create a copy with metadata about how many weeks it spans
                                        // We'll add repetition info in the UI layer
                                        entity to refs.size
                                    }
                                }
                            
                            // For now, expand the list to show each occurrence
                            // This preserves the full structure while allowing UI to show "x4 semanas"
                            val phaseWeeklyRoutines = routinesWithCounts.flatMap { (entity, count) ->
                                // Return the entity once per week it appears
                                // The UI will group consecutive identical routines
                                List(count) { entity }
                            }
                            
                            // Parse supplements JSON
                            val supplementsList = try {
                                if (!firstRef.phaseSupplements.isNullOrBlank()) {
                                    Json.decodeFromString<List<PhaseSupplement>>(firstRef.phaseSupplements)
                                } else emptyList()
                            } catch (e: Exception) {
                                emptyList()
                            }

                            ProgramPhaseUi(
                                number = phaseNum,
                                name = phaseName,
                                weekRange = weekRange,
                                weeks = minWeek..maxWeekInPhase,
                                focus = phaseFocus,
                                weeklyRoutines = phaseWeeklyRoutines,
                                description = firstRef.phaseDescription ?: "",
                                calories = firstRef.phaseCalories,
                                dietType = firstRef.phaseDietType,
                                supplements = supplementsList
                            )
                        }
                        
                        val executions = routinesRepository.getProgramExecutionHistory(programId)

                        _uiState.update {
                            it.copy(
                                program = programWithWeekly.program,
                                phases = phases,
                                executions = executions,
                                totalWeeks = totalWeeks,
                                isLoading = false,
                                error = null
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "Programa no encontrado"
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error desconocido"
                    )
                }
            }
        }
    }

    fun activateProgram(programId: String) {
        viewModelScope.launch {
            routinesRepository.activateProgram(programId)
            loadProgram(programId) // La lista de veces que se siguió no se observa sola
        }
    }

    fun stopProgram(programId: String, reason: String?, week: Int) {
        viewModelScope.launch {
            routinesRepository.stopProgram(programId, reason, endWeek = week)
            loadProgram(programId)
        }
    }

    fun softDeleteProgram(programId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            routinesRepository.softDeleteProgram(programId)
            onDeleted()
        }
    }

    fun toggleFavorite(programId: String) {
        viewModelScope.launch {
            routinesRepository.toggleProgramFavorite(programId)
        }
    }
}
