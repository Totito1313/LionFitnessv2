package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.data.model.parts

/** De cuántas a cuántas series por semana se quiere hacer de un músculo. De 0 a 0 es que no se sigue. */
data class SetGoal(val from: Int, val to: Int) {
    val isFollowed: Boolean get() = to > 0
}

enum class GoalState { Short, Within, Over }

/** Cómo va un músculo esta semana frente a su meta. */
data class GoalProgress(val muscle: Muscle, val sets: Float, val goal: SetGoal) {
    val state: GoalState get() = if (sets < goal.from) GoalState.Short else if (sets > goal.to) GoalState.Over else GoalState.Within

    /** Las que faltan para entrar en la zona, o las que sobran. */
    val away: Float get() = when (state) {
        GoalState.Short -> goal.from - sets
        GoalState.Over -> sets - goal.to
        GoalState.Within -> 0f
    }
}

/**
 * Las metas de series por semana. Las de fábrica son la zona que se suele recomendar para ganar músculo: de 10 a 20 en los
 * grandes y menos en los pequeños, que ya trabajan acompañando. Cada quien pone la suya.
 */
object SetGoals {
    /** Hasta dónde se puede subir una meta. */
    const val MOST = 40

    fun suggested(muscle: Muscle): SetGoal = when (muscle) {
        Muscle.CHEST, Muscle.LATS, Muscle.QUADS -> SetGoal(10, 20)
        Muscle.UPPER_BACK, Muscle.BICEPS, Muscle.TRICEPS, Muscle.GLUTES -> SetGoal(8, 16)
        Muscle.DELTS -> SetGoal(8, 18)
        Muscle.HAMSTRINGS, Muscle.CALVES, Muscle.ABDOMINALS -> SetGoal(6, 14)
        Muscle.TRAPS -> SetGoal(4, 12)
        Muscle.OBLIQUES -> SetGoal(3, 10)
        Muscle.LOWER_BACK, Muscle.ADDUCTORS, Muscle.ABDUCTORS -> SetGoal(2, 8)
        Muscle.FOREARMS -> SetGoal(2, 10)
    }

    /** «CHEST:12-18,FOREARMS:0-0»: solo lo que la persona cambió. Lo que no se entienda se queda en lo sugerido. */
    fun read(saved: String?): Map<Muscle, SetGoal> {
        val own = saved.orEmpty().split(',').mapNotNull { text ->
            val muscle = Muscle.entries.find { it.name == text.substringBefore(':').trim() } ?: return@mapNotNull null
            val (from, to) = text.substringAfter(':', "").split('-').mapNotNull { it.trim().toIntOrNull() }.takeIf { it.size == 2 } ?: return@mapNotNull null
            muscle to SetGoal(from.coerceIn(0, MOST), to.coerceIn(0, MOST)).takeIf { it.from <= it.to }
        }.toMap()
        return Muscle.entries.associateWith { own[it] ?: suggested(it) }
    }

    fun write(goals: Map<Muscle, SetGoal>): String? =
        goals.filter { (muscle, goal) -> goal != suggested(muscle) }.entries.joinToString(",") { (muscle, goal) -> "${muscle.name}:${goal.from}-${goal.to}" }.ifEmpty { null }

    /** Los músculos que se siguen; los que más lejos van de su meta, primero. */
    fun progress(week: List<TrainedSets>, goals: Map<Muscle, SetGoal>): List<GoalProgress> =
        goals.filterValues { it.isFollowed }.map { (muscle, goal) -> GoalProgress(muscle, week.setsFor(muscle), goal) }
            .sortedBy { if (it.state == GoalState.Over) it.goal.to / it.sets else it.sets / it.goal.from.coerceAtLeast(1) }
}

/** Un ejercicio que se puede proponer. [timesDone]: en cuántos entrenos se ha hecho. */
data class ExerciseOption(val id: String, val name: String, val timesDone: Int, val work: BodyWork)

/** Con qué llegar a la meta: la parte más olvidada del músculo, si se sabe, y los ejercicios que la trabajan. */
data class GoalAdvice(val forgotten: MusclePart?, val exercises: List<ExerciseOption>)

/** Qué hacer por [muscle]: primero lo que trabaje a fondo su parte más olvidada y, entre eso, lo que la persona ya conoce. */
fun adviceFor(muscle: Muscle, week: List<TrainedSets>, options: List<ExerciseOption>, count: Int = 3): GoalAdvice {
    val useful = options.filter { it.work.muscles[muscle] == 1f }
    // Si parte del músculo se trabajó con ejercicios sin clasificar, no se sabe cuál quedó atrás
    val forgotten = muscle.parts.filter { part -> useful.any { it.work.parts[part] == 1f } }
        .takeIf { it.size > 1 && week.none { muscle in it.work.loose } }
        ?.map { it to week.setsFor(it) }
        ?.takeIf { all -> all.minOf { it.second } < all.maxOf { it.second } }
        ?.minBy { it.second }?.first
    return GoalAdvice(
        forgotten,
        useful.sortedWith(compareByDescending<ExerciseOption> { forgotten != null && it.work.parts[forgotten] == 1f }.thenByDescending { it.timesDone }).take(count)
    )
}
