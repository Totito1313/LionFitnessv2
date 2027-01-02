package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.ChallengePerson
import com.schwarckstudio.lionfitness.domain.model.GroupChallenge
import com.schwarckstudio.lionfitness.domain.model.GroupMetric
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

enum class ChallengePhase { Ahead, On, Over }

fun GroupChallenge.phase(today: LocalDate): ChallengePhase = if (today < first) ChallengePhase.Ahead else if (today > last) ChallengePhase.Over else ChallengePhase.On

/** Con hoy: el último día queda uno. */
fun GroupChallenge.daysLeft(today: LocalDate): Int = (ChronoUnit.DAYS.between(today, last) + 1).toInt().coerceAtLeast(0)

/** Si aún se puede contar lo que se lleva. Un entreno del último día puede llegar tarde, así que se dejan dos más. */
fun GroupChallenge.isOpen(today: LocalDate): Boolean = today >= first && today <= last.plusDays(LATE_DAYS)

/** Lo que uno lleva: de sus entrenos, solo los que caen dentro. */
fun GroupChallenge.reached(reports: List<WorkoutReport>): Int {
    val inside = reports.filter { it.startTime.toLocalDate() in first..last }
    return when (measures) {
        GroupMetric.Days -> inside.map { it.startTime.toLocalDate() }.distinct().size
        GroupMetric.Kilos -> inside.sumOf { it.volumeKg }.toInt()
        GroupMetric.Minutes -> (inside.sumOf { it.seconds } / 60).toInt()
        null -> 0
    }
}

/** Lo mismo con mi número puesto al día, sin esperar al servidor: el orden y la suma cambian con él. */
fun GroupChallenge.withMine(value: Int): GroupChallenge {
    val before = me ?: return this
    val order = top.map { if (it.mine) it.copy(value = value) else it }.sortedWith(compareByDescending<ChallengePerson> { it.value }.thenBy { it.place })
    // De los que no caben en la lista no se sabe nada: solo se recoloca a quien está entre los primeros
    val isWhole = top.size >= people
    return copy(total = total + value - before.value, top = if (isWhole) order.mapIndexed { index, one -> one.copy(place = index + 1) } else top.map { if (it.mine) it.copy(value = value) else it })
}

/** Quien va por delante. Nadie, si aún no ha entrenado nadie. */
fun GroupChallenge.leader() = top.minByOrNull { it.place }?.takeIf { it.value > 0 }

/** Quienes van primeros: más de uno si empatan. El servidor los numera por orden de llegada, y eso no le da la victoria a nadie. */
fun GroupChallenge.leaders(): List<ChallengePerson> = leader()?.let { best -> top.filter { it.value == best.value }.sortedBy { it.place } }.orEmpty()

/** El puesto de alguien: quien lleva lo mismo comparte puesto. De quien no cabe entre los primeros solo se sabe el que dice el servidor. */
fun GroupChallenge.placeOf(person: ChallengePerson): Int = if (person.place > top.size) person.place else 1 + top.count { it.value > person.value }

/** Hasta cuándo dura un reto que empieza hoy. */
enum class ChallengeSpan {
    Week, Seven, Thirty, Month;

    fun end(today: LocalDate): LocalDate = when (this) {
        Week -> today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        Seven -> today.plusDays(6)
        Thirty -> today.plusDays(29)
        Month -> today.with(TemporalAdjusters.lastDayOfMonth())
    }
}

private const val LATE_DAYS = 2L
