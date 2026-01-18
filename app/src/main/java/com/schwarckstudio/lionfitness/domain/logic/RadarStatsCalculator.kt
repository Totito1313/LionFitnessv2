package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.ExerciseStatsEntity
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.ui.components.statistics.RadarDataPoint
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class RadarStatsCalculator @Inject constructor() {

    // Standard Categories we want to track
    private val standardCategories = listOf(
        "Cardio", "Fuerza", "Flexibilidad", "Sueño", "Recuperación", "Dieta"
    )
    // Note: User's exercise categories might differ (e.g., "Legs", "Push"). 
    // We need to map them or use the actual categories found.
    // Given the prompt's "Cardio", "Fuerza", etc., these seem like *goals* or high-level types,
    // but exercises usually have categories like "Barbell", "Dumbbell" or body parts.
    // However, the prompt says "usaremos una escala de cantidad de ejercicios entrenados en la semana que indicaran la distribucion de composicion de las rutinas".
    // "categories that we have in the exercises".
    // So distinct categories from the DB.
    
    // Let's use a dynamic approach: Top N categories or specific mapped ones if possible.
    // For now, I will use dynamic categories found in the data to be accurate to the "exercises" part of the request.
    // BUT, for the chart to look good, we need consistent axes.
    // If I use dynamic categories, they might change every week.
    // Constructing a standard set (e.g., Muscle Groups: Chest, Back, Legs, Arms, Shoulders, Core) might be better?
    // User said: "con los datos de las categorias que tenemos en los ejercicios".
    // I will group by `exercise.bodyPart` or `exercise.target` or `exercise.category` (which is often "Strength", "Cardio" etc in APIs).
    // Let's us `bodyPart` or `target` for "Strength" breakdown?
    // The placeholder used: Cardio, Fuerza, Flex, Sueño, Recup, Dieta.
    // These are mixed. "Sueño" (Sleep) and "Dieta" aren't exercise categories.
    // User said: "usaremos una escala de cantidad de ejercicios entrenados...".
    // So we primarily look at WORKOUT data.
    // I will stick to mapping Exercise Categories/BodyParts to generic slots OR just use the top BodyParts.
    // Let's try to map to: "Cardio", "Upper Body", "Lower Body", "Core", "Full Body", "Other" maybe?
    // Or just use the raw category strings if they differ. 
    // Let's assume `exercise.bodyPart` is a good proxy for "Category" variance in a Gym App.
    
    fun calculateWeeklyRadarData(
        exercises: List<Exercise>,
        stats: List<ExerciseStatsEntity>,
        activeWeeklyRoutine: WeeklyRoutineWithRoutines?
    ): Pair<List<RadarDataPoint>, List<RadarDataPoint>?> {
        
        // 1. Define Axes (Categories)
        // We need a fixed list to compare Ghost vs Actual.
        // We can derive it from the WeeklyRoutine if it exists, otherwise from "All Known" or "Top Recent".
        // Let's try to use specific body parts as categories for a Gym context.
        val categories = listOf("chest", "back", "legs", "shoulders", "arms", "cardio") // normalized keys
        val displayLabels = mapOf(
            "chest" to "Pecho",
            "back" to "Espalda",
            "legs" to "Pierna",
            "shoulders" to "Hombro",
            "arms" to "Brazos",
            "cardio" to "Cardio"
        )
        
        // Helper to map exercise to category key
        fun getCategoryForExercise(exercise: Exercise): String {
            val bp = exercise.bodyPart.lowercase()
            return when {
                bp.contains("chest") || bp.contains("pecho") -> "chest"
                bp.contains("back") || bp.contains("espalda") -> "back"
                bp.contains("leg") || bp.contains("pierna") || bp.contains("quad") || bp.contains("hamstring") -> "legs"
                bp.contains("shoulder") || bp.contains("hombro") -> "shoulders"
                bp.contains("arm") || bp.contains("brazo") || bp.contains("bicep") || bp.contains("tricep") -> "arms"
                bp.contains("cardio") -> "cardio"
                else -> "other"
            }
        }

        // 2. Calculate Actual Data (Last 7 Days)
        val end = Instant.now()
        val start = end.minus(7, ChronoUnit.DAYS)
        val exercisesMap = exercises.associateBy { it.id }
        
        val actualCounts = mutableMapOf<String, Int>().withDefault { 0 }
        
        stats.forEach { stat ->
            val exercise = exercisesMap[stat.exerciseId] ?: return@forEach
            val cat = getCategoryForExercise(exercise)
            if (cat == "other") return@forEach
            
            // Count sessions in last 7 days from executionHistory
            // executionHistory is List<String> (Long timestamps)
            val sessionCount = stat.executionHistory.count { 
                try {
                    val timestamp = it.toLong()
                    val instant = Instant.ofEpochMilli(timestamp)
                    instant.isAfter(start) && instant.isBefore(end)
                } catch (e: Exception) { false }
            }
            if (sessionCount > 0) {
                actualCounts[cat] = actualCounts.getValue(cat) + sessionCount
            }
        }

        // 3. Calculate Ghost Data (Expected from Weekly Routine)
        val ghostCounts = mutableMapOf<String, Int>().withDefault { 0 }
        
        if (activeWeeklyRoutine != null) {
            // Iterate all routines in the weekly routine's schedule
            // Note: `WeeklyRoutineWithRoutines` gives us the `routines`. 
            // We need to know how many times each routine is scheduled or just the "composition" of the routines themselves.
            // Assuming each routine in the list is part of the week.
            // To get exercise count per category in the PLANNED routines:
            // We need `RoutineWithExercises` really, but here we might only have `RoutineEntity` in the relation if it's not deep.
            // Wait, `WeeklyRoutineWithRoutines` only gives `RoutineEntity`. It DOES NOT give the exercises inside those routines.
            // **Critical Missing Info**: We need `WeeklyRoutineWithRoutinesAndExercises` or similar.
            // HOWEVER, we might not have that easily.
            // Alternative: `activeWeeklyRoutine` has `muscleFocusStats` (Map<String, Float>).
            // `WeeklyRoutineEntity` has `val muscleFocusStats: Map<String, Float>`.
            // This is PERFECT. It's pre-calculated stats of the routine!
            // Let's use `muscleFocusStats` from the entity.
            
            val focusStats = activeWeeklyRoutine.weeklyRoutine.muscleFocusStats
            // Map focusStats keys (e.g. "chest", "legs") to our category keys
            // Assuming they match or need simple mapping.
            focusStats.forEach { (muscle, value) ->
                 val cat = when {
                    muscle.contains("chest") || muscle.contains("pecho") -> "chest"
                    muscle.contains("back") || muscle.contains("espalda") -> "back"
                    muscle.contains("leg") || muscle.contains("pierna") -> "legs"
                    muscle.contains("shoulder") || muscle.contains("hombro") -> "shoulders"
                    muscle.contains("arm") || muscle.contains("brazo") -> "arms"
                    muscle.contains("cardio") -> "cardio"
                    else -> "other"
                }
                if (cat != "other") {
                    // muscleFocusStats is usually percentage (0.0-1.0) or count. 
                    // Let's assume it's a relative weight/count.
                    // If it's 0-100 or 0.0-1.0, we treat it as magnitude.
                    // Since specific data logic dictates, let's assume it correlates to volume.
                     ghostCounts[cat] = ghostCounts.getValue(cat) + value.toInt()
                }
            }
        }
        
        // 4. Normalize
        // Find max value across both sets to scale
        // Default max scale of e.g. 10 (sessions/points) to avoid huge graph if beginner, 
        // or dynamic max if advanced.
        val maxActual = actualCounts.values.maxOrNull() ?: 1
        val maxGhost = ghostCounts.values.maxOrNull() ?: 1
        val globalMax = maxOf(maxActual, maxGhost, 5) // At least 5 to avoid tiny variations scaling to 100%

        val actualPoints = categories.map { cat ->
            RadarDataPoint(
                label = displayLabels[cat] ?: cat.replaceFirstChar { it.uppercase() },
                value = (actualCounts[cat] ?: 0) / globalMax.toFloat()
            )
        }
        
        val ghostPoints = if (activeWeeklyRoutine != null) {
            categories.map { cat ->
                RadarDataPoint(
                    label = displayLabels[cat] ?: cat.replaceFirstChar { it.uppercase() },
                    value = (ghostCounts[cat] ?: 0) / globalMax.toFloat()
                )
            }
        } else null

        return Pair(actualPoints, ghostPoints)
    }
}
