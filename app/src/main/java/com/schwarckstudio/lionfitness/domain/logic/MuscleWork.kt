package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.BodyArea
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.data.model.parts
import com.schwarckstudio.lionfitness.data.model.zone
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Cuánto cuenta una serie para un músculo que solo acompaña: media serie. */
const val SECONDARY_SHARE = 0.5f

/** Con esto delante se guarda una parte que solo acompaña. */
private const val HALF_MARK = '~'

/**
 * Cuánto se trabaja cada músculo y, donde se sabe, cada una de sus partes. Lo que hicieron ejercicios que no dicen qué parte
 * trabajan está en [loose]: cuenta para el músculo y no se reparte a ojo.
 */
data class BodyWork(
    val muscles: Map<Muscle, Float> = emptyMap(),
    val parts: Map<MusclePart, Float> = emptyMap(),
    val loose: Map<Muscle, Float> = emptyMap()
) {
    val isEmpty: Boolean get() = muscles.isEmpty()

    /** Cuánto se tiñe una parte en el dibujo: lo suyo y lo que se hizo por el músculo sin saber por dónde. */
    fun shade(part: MusclePart): Float = (parts[part] ?: 0f) + (loose[part.muscle] ?: 0f)

    companion object {
        /** De un músculo sin partes conocidas solo es exacta la de los que no se dividen. */
        fun ofMuscles(muscles: Map<Muscle, Float>): BodyWork {
            val single = muscles.mapNotNull { (muscle, share) -> muscle.parts.singleOrNull()?.let { it to share } }.toMap()
            return BodyWork(muscles, single, muscles - single.keys.map { it.muscle }.toSet())
        }
    }
}

/**
 * Lo que trabaja una serie de un ejercicio: 1 el músculo principal y [SECONDARY_SHARE] los que acompañan. Si se sabe qué
 * [parts] trabaja, mandan ellas: a un músculo le cuenta lo que a su parte más trabajada.
 */
fun bodyWork(target: String?, bodyPart: String? = null, secondary: List<String> = emptyList(), parts: String? = null): BodyWork {
    val known = readParts(parts)
    if (known.isNotEmpty()) return BodyWork(known.entries.groupBy({ it.key.muscle }, { it.value }).mapValues { it.value.max() }, known)
    val main = Muscle.allIn(target).ifEmpty { Muscle.allIn(bodyPart) }
    val helpers = secondary.mapNotNull(Muscle::parse).toSet() - main
    return BodyWork.ofMuscles(main.associateWith { 1f } + helpers.associateWith { SECONDARY_SHARE })
}

/** «CHEST_UPPER ~DELT_FRONT»: la primera a fondo y la segunda acompañando. */
fun readParts(saved: String?): Map<MusclePart, Float> =
    saved.orEmpty().split(' ').mapNotNull { word -> MusclePart.from(word.trimStart(HALF_MARK))?.let { it to if (word.startsWith(HALF_MARK)) SECONDARY_SHARE else 1f } }.toMap()

fun writeParts(parts: Map<MusclePart, Float>): String? =
    parts.entries.joinToString(" ") { (part, share) -> if (share < 1f) "$HALF_MARK${part.name}" else part.name }.ifEmpty { null }

/** Suma lo trabajado en varios ejercicios, cada uno con sus series. De más a menos. */
fun Iterable<Pair<BodyWork, Int>>.totalWork(): BodyWork {
    fun <T> total(of: (BodyWork) -> Map<T, Float>): Map<T, Float> {
        val sum = mutableMapOf<T, Float>()
        forEach { (work, sets) -> of(work).forEach { (area, share) -> sum.merge(area, share * sets, Float::plus) } }
        return sum.filterValues { it > 0f }.entries.sortedByDescending { it.value }.associate { it.toPair() }
    }
    return BodyWork(total { it.muscles }, total { it.parts }, total { it.loose })
}

/** Lo que se trabaja en cualquiera de ellos: a fondo (1) si alguno lo hace a fondo. Es lo que se dibuja, sin mirar cuántas series. */
fun Iterable<BodyWork>.strongest(): BodyWork {
    fun <T> most(of: (BodyWork) -> Map<T, Float>): Map<T, Float> = flatMap { of(it).entries }.groupBy({ it.key }, { it.value }).mapValues { it.value.max() }
    return BodyWork(most { it.muscles }, most { it.parts }, most { it.loose })
}

/** Con cuánto detalle se mira el cuerpo. */
enum class BodyLevel {
    Zones, Muscles, Parts;

    val areas: List<BodyArea> get() = when (this) {
        Zones -> BodyZone.entries
        Muscles -> Muscle.entries
        Parts -> MusclePart.entries
    }

    /** A qué trozo de este nivel pertenece una parte. */
    fun of(part: MusclePart): BodyArea = when (this) {
        Zones -> part.muscle.zone
        Muscles -> part.muscle
        Parts -> part
    }

    companion object {
        fun of(area: BodyArea): BodyLevel = when (area) {
            is BodyZone -> Zones
            is Muscle -> Muscles
            is MusclePart -> Parts
        }
    }
}

/** Las partes que forman un trozo del cuerpo. */
val BodyArea.pieces: List<MusclePart> get() = BodyLevel.of(this).let { level -> MusclePart.entries.filter { level.of(it) == this } }

/** Las series de trabajo de un ejercicio en un día de la semana, de lunes (0) a domingo (6). */
data class TrainedSets(val exerciseId: String, val name: String?, val day: Int, val sets: Int, val work: BodyWork) {
    /** Cuánto cuenta aquí una serie. En una zona, lo que a su músculo más trabajado: una serie nunca cuenta dos veces. */
    fun share(area: BodyArea): Float = when (area) {
        is BodyZone -> work.muscles.maxOfOrNull { (muscle, share) -> if (muscle.zone == area) share else 0f } ?: 0f
        is Muscle -> work.muscles[area] ?: 0f
        is MusclePart -> work.parts[area] ?: 0f
    }

    fun setsFor(area: BodyArea): Float = share(area) * sets
}

fun Iterable<TrainedSets>.setsFor(area: BodyArea): Float = sumOf { it.setsFor(area).toDouble() }.toFloat()

/** Un ejercicio y sus series; de ellas, las que cuentan en [counted] para lo que se mira. */
data class ExerciseSets(val exerciseId: String, val name: String?, val sets: Int, val counted: Float)

/** Con qué ejercicios se hicieron las series de [area], de más a menos; sin ella, todos. */
fun Iterable<TrainedSets>.exercisesFor(area: BodyArea? = null): List<ExerciseSets> =
    filter { area == null || it.share(area) > 0f }.groupBy { it.exerciseId }.map { (id, all) ->
        val sets = all.sumOf { it.sets }
        ExerciseSets(id, all.first().name, sets, area?.let(all::setsFor) ?: sets.toFloat())
    }.sortedByDescending { it.counted }

fun Iterable<TrainedSets>.total(): BodyWork = map { it.work to it.sets }.totalWork()

/** Las series de cada trozo del cuerpo en ese nivel; los que no se tocaron no están. */
fun Iterable<TrainedSets>.workAt(level: BodyLevel): Map<BodyArea, Float> = level.areas.associateWith { setsFor(it) }.filterValues { it > 0f }

/** Lo mismo parte a parte, para teñir el dibujo: cada una lleva lo del trozo del que es en ese nivel. */
fun Iterable<TrainedSets>.shades(level: BodyLevel): Map<MusclePart, Float> {
    if (level == BodyLevel.Parts) return total().let { work -> MusclePart.entries.associateWith(work::shade) }
    val work = workAt(level)
    return MusclePart.entries.associateWith { work[level.of(it)] ?: 0f }
}

/** Las series de trabajo de la semana que empieza en [monday], ejercicio a ejercicio y día a día. */
fun Iterable<WorkoutReport>.trainedIn(monday: LocalDate): List<TrainedSets> = flatMap { report ->
    val day = ChronoUnit.DAYS.between(monday, report.startTime.toLocalDate()).toInt()
    if (day !in 0..6) emptyList()
    else report.exercises.filter { it.workingSets.isNotEmpty() }.map { TrainedSets(it.exerciseId, it.name, day, it.workingSets.size, it.work) }
}.sortedBy { it.day }
