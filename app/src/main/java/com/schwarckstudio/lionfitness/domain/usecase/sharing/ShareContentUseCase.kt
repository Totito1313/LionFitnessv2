package com.schwarckstudio.lionfitness.domain.usecase.sharing

import com.schwarckstudio.lionfitness.data.dto.export.ExportDto
import com.schwarckstudio.lionfitness.data.dto.export.ExportType
import com.schwarckstudio.lionfitness.data.dto.remote.SharedContentDto
import com.schwarckstudio.lionfitness.data.mapper.ExportMapper
import com.schwarckstudio.lionfitness.data.model.Resource
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SharedContentRepository
import io.github.jan.supabase.auth.Auth
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.encodeToJsonElement
import javax.inject.Inject

class ShareContentUseCase @Inject constructor(
    private val routinesRepository: RoutinesRepository,
    private val sharedContentRepository: SharedContentRepository,
    private val auth: Auth
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    suspend operator fun invoke(id: String, type: ExportType): Resource<String> {
        return try {
            val user = auth.currentUserOrNull() ?: return Resource.Error("User not logged in")

            val exportDto: ExportDto = when (type) {
                ExportType.ROUTINE -> {
                    val routine = routinesRepository.getRoutineWithExercises(id).first()
                        ?: return Resource.Error("Routine not found")
                    val details = routinesRepository.getRoutineExercisesDetails(id).first()
                    val setDetails = routinesRepository.getRoutineSets(id).first()
                    ExportMapper.mapToExportDto(routine, details, setDetails)
                }
                ExportType.WEEKLY_ROUTINE -> {
                    val weekly = routinesRepository.getWeeklyRoutineWithRoutines(id).first()
                        ?: return Resource.Error("Weekly Routine not found")
                    val crossRefs = routinesRepository.getWeeklyRoutineCrossRefs(id).first()
                    
                    // Fetch details for all routines in this weekly routine
                    val routineDetailsMap = weekly.routines.associate { routine ->
                        val details = routinesRepository.getRoutineExercisesDetails(routine.id).first()
                        routine.id to details
                    }

                    val routineSetsMap = weekly.routines.associate { routine ->
                        val sets = routinesRepository.getRoutineSets(routine.id).first()
                        routine.id to sets
                    }

                    ExportMapper.mapToExportDto(weekly, crossRefs, routineDetailsMap, routineSetsMap)
                }
                ExportType.PROGRAM -> {
                    val program = routinesRepository.getProgramWithWeeklyRoutines(id).first()
                        ?: return Resource.Error("Program not found")
                    val crossRefs = routinesRepository.getProgramWeeklyRoutineCrossRefs(id).first()
                    
                    // We need to fetch and map each Unique Weekly Routine contained in the program
                    // ProgramWithWeeklyRoutines gives us the Entities (which might be duplicated if reused), 
                    // but for export definition we only need distinct definitions.
                    
                    val distinctWeeklyRoutines = program.weeklyRoutines.distinctBy { it.id }

                    val weeklyExportList = distinctWeeklyRoutines.map { wrEntity ->
                        val wrDetails = routinesRepository.getWeeklyRoutineWithRoutines(wrEntity.id).first()!!
                        val wrCrossRefs = routinesRepository.getWeeklyRoutineCrossRefs(wrEntity.id).first()
                        
                        // Fetch details for all routines in this weekly routine
                        val routineDetailsMap = wrDetails.routines.associate { routine ->
                            val details = routinesRepository.getRoutineExercisesDetails(routine.id).first()
                            routine.id to details
                        }

                        val routineSetsMap = wrDetails.routines.associate { routine ->
                             val sets = routinesRepository.getRoutineSets(routine.id).first()
                             routine.id to sets
                        }
                        
                        ExportMapper.mapToExportDto(wrDetails, wrCrossRefs, routineDetailsMap, routineSetsMap)
                    }

                    ExportMapper.mapToExportDto(program, weeklyExportList, crossRefs)
                }
            }

            // Create Shared Content DTO
            val contentJson = json.encodeToJsonElement(exportDto)
            
            val (title, description, difficulty, count) = when(exportDto) {
                 is com.schwarckstudio.lionfitness.data.dto.export.RoutineExportDto -> 
                     Quadruple(exportDto.name, exportDto.description, exportDto.difficulty.name, exportDto.exercises.size)
                 is com.schwarckstudio.lionfitness.data.dto.export.WeeklyRoutineExportDto -> 
                     Quadruple(exportDto.name, exportDto.description, exportDto.difficulty.name, exportDto.schedule.size)
                 is com.schwarckstudio.lionfitness.data.dto.export.ProgramExportDto -> 
                     Quadruple(exportDto.name, exportDto.description, exportDto.difficulty.name, exportDto.weeklyRoutines.size)
                 else -> Quadruple("", "", "", 0)
            }

            val sharedContent = SharedContentDto(
                type = type.name,
                contentJson = contentJson,
                exporterId = user.id,
                title = title,
                description = description,
                difficulty = difficulty,
                itemCount = count
            )

            val result = sharedContentRepository.uploadContent(sharedContent)
            
            if (result is Resource.Success) {
                // Generate Deep Link
                val uuid = result.data!!
                Resource.Success("lionfitness://share/$uuid")
            } else {
                Resource.Error((result as Resource.Error).message ?: "Unknown upload error")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown sharing error")
        }
    }
    
    // Helper data class
    data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
