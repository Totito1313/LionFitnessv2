package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.FeedItem
import com.schwarckstudio.lionfitness.domain.model.PostedRecord
import com.schwarckstudio.lionfitness.domain.model.PostedWork
import com.schwarckstudio.lionfitness.domain.model.PostedWorkout
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.wholeMinutes
import kotlin.math.roundToInt

/** Lo que lleva el QR de alguien. */
const val FRIEND_LINK = "lionfitness://friend/"

/** Lo que cuenta de un entreno quien lo publica. Con el peso del cuerpo no hay kilos que decir. */
fun postOf(report: WorkoutReport): PostedWorkout = PostedWorkout(
    report.name.take(LONGEST_NAME), wholeMinutes(report.seconds).toInt().coerceAtLeast(1), report.workingSets, report.volumeKg.roundToInt(), report.records.size, report.ownColor, PostedWork.of(report.muscleWork), report.kind.name
)

/** De qué va lo que otro contó. Lo de una versión que no lo decía se deduce de lo que trabaja. */
fun kindTold(name: String?, work: BodyWork): RoutineKind = RoutineKind.entries.find { it.name == name } ?: kindOf(listOf(work to 1))

/** Los récords de un entreno, de más a menos kilos. Los que no se miden en kilos no se comparan con los de otros. */
fun recordsOf(report: WorkoutReport): List<PostedRecord> = report.records.mapNotNull { exercise ->
    exercise.record?.takeIf { it.weight > 0 && it.reps > 0 }?.let { PostedRecord(exercise.exerciseId, exercise.name ?: return@mapNotNull null, it.weight, it.reps) }
}.sortedByDescending { it.kilos }

/** Los ejercicios que se nombran en lo que se ve, para decirlos en el idioma de este teléfono. */
fun List<FeedItem>.toldExercises(): Set<String> = flatMapTo(mutableSetOf()) { item -> item.record?.let { listOf(it.exerciseId) } ?: item.routine?.routine?.exercises?.map { it.exerciseId } ?: emptyList() }

/** El rugido se ve al momento, antes de que el servidor lo sepa. */
fun List<FeedItem>.roared(id: String, on: Boolean): List<FeedItem> = map { if (it.id != id || it.roared == on) it else it.copy(roared = on, roars = (it.roars + if (on) 1 else -1).coerceAtLeast(0)) }

/** Ir a un evento también se ve al momento. */
fun List<FeedItem>.goesTo(id: String, on: Boolean): List<FeedItem> = map { if (it.id != id || it.goes == on) it else it.copy(goes = on, going = (it.going + if (on) 1 else -1).coerceAtLeast(0)) }

/** De quién se quiere ver. */
enum class FeedFilter { All, Friends, Gym }

/** Lo de los amigos es lo que no va a un gimnasio; lo del gimnasio, lo que publica él y lo que su gente cuenta en él. */
fun List<FeedItem>.from(filter: FeedFilter): List<FeedItem> = when (filter) {
    FeedFilter.All -> this
    FeedFilter.Friends -> filter { it.gym == null }
    FeedFilter.Gym -> filter { it.gym != null }
}

/** Lo que llega más viejo se pone detrás, sin repetir. */
fun List<FeedItem>.withOlder(older: List<FeedItem>): List<FeedItem> = (this + older).distinctBy { it.id }

private const val LONGEST_NAME = 80
