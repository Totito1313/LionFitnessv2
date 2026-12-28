package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.Interval
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.TrainedSets
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.domain.logic.muscles
import com.schwarckstudio.lionfitness.domain.logic.strongest
import com.schwarckstudio.lionfitness.domain.logic.totalWork
import java.time.LocalDate
import kotlinx.coroutines.flow.firstOrNull

/** Si un ejercicio va de un músculo, si solo lo usa de ayuda o si no lo toca. */
enum class Aim { Main, Helper, None }

/** Un ejercicio de una rutina, con las series que pide. */
data class PlannedLine(
    val exerciseId: String,
    val name: String,
    val work: BodyWork,
    val measure: Measure,
    val sets: List<RoutineSetEntity>,
    val supersetId: String? = null,
    /** Si se hace por tiempo, cómo. */
    val interval: Interval? = null
) {
    /** Las de calentamiento no cuentan para lo que se trabaja. */
    val workingSets: List<RoutineSetEntity> get() = sets.filter { it.type != SetType.WARMUP }

    /** Cómo trabaja ese músculo. */
    fun aimAt(muscle: Muscle): Aim = (work.muscles[muscle] ?: 0f).let { if (it >= 1f) Aim.Main else if (it > 0f) Aim.Helper else Aim.None }

    /** La que lo resume en una línea. */
    val main: RoutineSetEntity? get() = sets.firstOrNull { it.type == SetType.NORMAL } ?: workingSets.firstOrNull() ?: sets.firstOrNull()
}

/** Cómo fue la última vez de una rutina. */
data class LastTime(
    val sessionId: String,
    val day: LocalDate,
    val kilos: Double,
    val meters: Double,
    val seconds: Long,
    val sets: Int,
    /** Los kilos de más, o de menos, que la vez anterior; null si no hay con qué comparar. */
    val change: Double?
)

/** Una rutina como se enseña en cualquier parte: de qué va, qué lleva y cómo fue la última vez. */
data class RoutineLook(
    val id: String,
    val name: String,
    /** La figura que eligió la persona; sin ella se dibuja lo que trabaja. */
    val iconKey: String? = null,
    /** El color que le puso la persona; sin él, el de [kind]. */
    val ownColor: String? = null,
    val minutes: Int = 0,
    val isFavorite: Boolean = false,
    val isImported: Boolean = false,
    /** La carpeta en la que está, si está en alguna. */
    val folder: String? = null,
    /** Lo que la persona escribió de ella, su dificultad, si la propuso una IA y la foto que le puso. */
    val about: String? = null,
    val difficulty: Difficulty? = null,
    val isAiMade: Boolean = false,
    val imageUrl: String? = null,
    val exercises: List<PlannedLine> = emptyList(),
    val last: LastTime? = null
) {
    private val counted: List<Pair<BodyWork, Int>> get() = exercises.map { it.work to it.workingSets.size }
    val work: BodyWork by lazy { counted.totalWork() }
    /** Lo mismo, para dibujarlo: qué va a fondo y qué acompaña. */
    val shape: BodyWork by lazy { exercises.map { it.work }.strongest() }
    val kind: RoutineKind by lazy { kindOf(counted) }
    val sets: Int get() = exercises.sumOf { it.sets.size }

    /** Los kilos que pide, con las repeticiones del medio de su margen. 0 si no lleva pesos puestos. */
    val plannedKilos: Double get() = exercises.sumOf { line -> line.workingSets.sumOf { (it.targetWeight ?: 0.0) * (it.repsMin + maxOf(it.repsMin, it.repsMax ?: 0)) / 2.0 } }

    /** Los músculos que trabaja a fondo y con cuántas series, de más a menos. */
    val mainMuscles: List<Pair<Muscle, Int>>
        get() = exercises.flatMap { line -> line.work.muscles.filterValues { it >= 1f }.keys.map { it to line.workingSets.size } }
            .groupBy({ it.first }, { it.second }).mapValues { it.value.sum() }.filterValues { it > 0 }.toList().sortedByDescending { it.second }

    /** Sus ejercicios con los de ese músculo delante: primero los que van de él y luego los que lo ayudan. Entre iguales no cambia el orden. */
    fun aimedAt(muscle: Muscle?): List<PlannedLine> = if (muscle == null) exercises else exercises.sortedBy { it.aimAt(muscle) }

    /** Sus series, puestas en el día [day] de la semana. */
    fun on(day: Int): List<TrainedSets> = exercises.filter { it.workingSets.isNotEmpty() }.map { TrainedSets(it.exerciseId, it.name, day, it.workingSets.size, it.work) }
}
