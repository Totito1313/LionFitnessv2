package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.GymPost
import com.schwarckstudio.lionfitness.domain.model.GymPostKind
import com.schwarckstudio.lionfitness.domain.model.GymRecord
import com.schwarckstudio.lionfitness.domain.model.GymShare
import com.schwarckstudio.lionfitness.domain.model.GymSummary
import com.schwarckstudio.lionfitness.domain.model.Membership
import com.schwarckstudio.lionfitness.domain.model.MyGym
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.Instant
import java.time.LocalDate
import kotlin.math.roundToInt

/** Las semanas que se le cuentan a un gimnasio. */
const val GYM_WEEKS = 8
private const val GYM_RECORDS = 10

/** Lo que se le manda al gimnasio, con solo lo que la persona eligió. */
fun gymSummary(reports: List<WorkoutReport>, share: GymShare, today: LocalDate): GymSummary {
    val monday = today.weekStart()
    val weeks = (GYM_WEEKS - 1 downTo 0).map { monday.minusWeeks(it.toLong()) }
    val byWeek = reports.groupBy { it.startTime.toLocalDate().weekStart() }
    return GymSummary(
        days = if (share.days) weeks.map { week -> byWeek[week].orEmpty().map { it.startTime.toLocalDate() }.distinct().size } else null,
        volume = if (share.volume) weeks.map { week -> byWeek[week].orEmpty().sumOf { it.volumeKg }.roundToInt() } else null,
        records = if (share.records) reports.filter { it.startTime.toLocalDate() >= weeks.first() }.sortedByDescending { it.startTime }
            .flatMap { report -> report.exercises.mapNotNull { one -> one.record?.takeIf { it.weight > 0 }?.let { GymRecord(one.name.orEmpty(), it.weight, it.reps, report.startTime.toLocalDate().toString(), one.exerciseId) } } }.take(GYM_RECORDS) else null,
        lastDay = if (share.days) reports.maxOfOrNull { it.startTime }?.toLocalDate()?.toString() else null
    )
}

/** Algo que avisar en el teléfono. [key] no se repite: lo avisado una vez no vuelve a sonar. */
sealed interface GymAlert {
    val key: String

    data class Ending(val gymId: String, val gymName: String, val daysLeft: Int, override val key: String) : GymAlert
    data class Ended(val gymId: String, val gymName: String, override val key: String) : GymAlert
    data class Posted(val gymId: String, val gymName: String, val post: GymPost) : GymAlert { override val key: String get() = "post ${post.id}" }
}

/** Cuándo se avisa de que se acaba la membresía: una semana antes, tres días antes y el último día. */
private val EndingDays = listOf(7, 3, 0)

/** Un aviso más viejo que esto ya no es noticia: al instalar la app no suenan los de todo el año. */
private const val FRESH_DAYS = 3L

/** Lo que hay que avisar ahora de todos los gimnasios. [muted]: aquellos de los que no se quieren anuncios; la membresía se avisa igual. */
fun gymAlerts(gyms: List<MyGym>, told: Set<String>, muted: Set<String>, now: Instant, today: LocalDate): List<GymAlert> = gyms.flatMap { mine ->
    listOfNotNull(mine.membership?.let { alertOf(it, mine) { left -> left <= today.toEpochDay() } ?: endingOf(it, mine, today) }) +
        if (mine.gym.id in muted) emptyList()
        else mine.posts.filter { it.type == GymPostKind.Notice && (it.created ?: Instant.EPOCH) >= now.minusSeconds(FRESH_DAYS * 86_400) }.map { GymAlert.Posted(mine.gym.id, mine.gym.name, it) }
}.filter { it.key !in told }

private fun alertOf(membership: Membership, mine: MyGym, hasPassed: (Long) -> Boolean): GymAlert? {
    val ends = membership.ends ?: return null
    if (membership.paused || !hasPassed(ends.toEpochDay() + 1)) return null
    return GymAlert.Ended(mine.gym.id, mine.gym.name, "ended ${membership.id} $ends")
}

private fun endingOf(membership: Membership, mine: MyGym, today: LocalDate): GymAlert? {
    val left = membership.daysLeft(today)?.takeIf { !membership.paused && it >= 0 } ?: return null
    // Del tramo en el que se está solo suena una vez, aunque el teléfono pasara días apagado
    val step = EndingDays.lastOrNull { left <= it } ?: return null
    return GymAlert.Ending(mine.gym.id, mine.gym.name, left, "ending ${membership.id} ${membership.expiresOn} $step")
}

/** Cómo se dicta un código: «ABCDE-FGHJK». */
fun spokenCode(code: String): String = code.chunked(5).joinToString("-")

/** Lo que lleva el QR de una membresía. */
const val GYM_LINK = "lionfitness://gym/"
