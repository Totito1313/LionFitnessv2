package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import java.time.LocalDate
import kotlinx.serialization.Serializable

/** Algo que conviene hacer, sacado de los datos de la persona. [study]: en qué se apoya; null si es de sentido común. */
sealed interface Advice {
    val study: Study?

    /** Dolió tanto que hubo que parar, o casi: esa zona descansa y, si sigue, la ve alguien que sepa. */
    data class RestPain(val pain: OpenPain, val days: Int) : Advice { override val study = null }

    /** Una molestia que deja entrenar: se vigila en lugar de pararlo todo. */
    data class WatchPain(val pain: OpenPain, val days: Int) : Advice { override val study = Study.PainMonitoring }

    /** Un parón corto: no se ha perdido fuerza que se note. */
    data class ShortBreak(val days: Int) : Advice { override val study = Study.Detraining }

    /** Un parón largo: se vuelve con menos. */
    data class LongBreak(val days: Int, val dropPercent: Int) : Advice { override val study = Study.Detraining }

    /** Varios entrenos seguidos sin energía: toca aflojar una semana. */
    data class LowEnergy(val times: Int) : Advice { override val study = Study.Deload }

    /** Una semana que se escapa tras una buena racha. */
    data class KeepHabit(val streak: Int) : Advice { override val study = Study.Habits }

    /** No hay tiempo para todo: con menos también se conserva. */
    data class KeepWithLess(val usual: Int, val enough: Int) : Advice { override val study = Study.Maintenance }
}

/** Cuándo se habla de descansar. Se cambia en Administración. */
@Serializable
data class RestRules(
    /** Días que se sigue preguntando por una molestia de la que no se ha vuelto a hablar. */
    val painDays: Int = 21,
    /** Desde aquí la molestia manda parar la zona. */
    val stopPain: Int = 3,
    /** Días sin entrenar desde los que se habla del parón. */
    val breakDays: Int = 10,
    /** Entrenos seguidos con la energía por los suelos. */
    val lowEnergyTimes: Int = 3
)

private const val LOW_ENERGY = 2
private const val GOOD_STREAK = 3

/** Lo que conviene saber para descansar bien y volver, de lo más urgente a lo menos. */
fun restAdvice(reports: List<WorkoutReport>, entries: List<JournalEntryEntity>, today: LocalDate, rules: CoachRules = CoachRules()): List<Advice> {
    val names = reports.flatMap { it.exercises }.mapNotNull { exercise -> exercise.name?.let { exercise.exerciseId to it } }.toMap()
    val away = daysAway(reports, today)
    return buildList {
        openPains(entries, names, today, rules.rest.painDays).forEach { pain ->
            val days = (today.toEpochDay() - pain.day.toEpochDay()).toInt()
            add(if (pain.level >= rules.rest.stopPain) Advice.RestPain(pain, days) else Advice.WatchPain(pain, days))
        }
        if (away != null && away >= rules.rest.breakDays) add(if (away >= rules.load.awayDays) Advice.LongBreak(away, rules.load.dropPercent) else Advice.ShortBreak(away))
        val energy = entries.filter { it.energy != null && it.day > today.toEpochDay() - rules.rest.painDays }.sortedByDescending { it.day }.take(rules.rest.lowEnergyTimes)
        if (energy.size == rules.rest.lowEnergyTimes && energy.all { it.energy!! <= LOW_ENERGY }) add(Advice.LowEnergy(energy.size))
        val streak = streakBefore(reports, today)
        if (away != null && away in 7 until rules.rest.breakDays && streak >= GOOD_STREAK) {
            add(Advice.KeepHabit(streak))
            val usual = usualSets(reports, today)
            if (usual >= 6) add(Advice.KeepWithLess(usual, (usual + 2) / 3))
        }
    }
}

/** Semanas seguidas entrenando hasta la última en que se entrenó. */
private fun streakBefore(reports: List<WorkoutReport>, today: LocalDate): Int = trainedWeeks(reports).let { weeks ->
    var week = weeks.maxOrNull() ?: return 0
    if (week < today.minusWeeks(2)) return 0
    var count = 0
    while (week in weeks) { count++; week = week.minusWeeks(1) }
    count
}
