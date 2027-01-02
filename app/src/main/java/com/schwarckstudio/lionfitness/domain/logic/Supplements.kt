package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.SupplementIntakeEntity
import com.schwarckstudio.lionfitness.data.local.entity.SupplementPlanEntity
import com.schwarckstudio.lionfitness.domain.model.Amount
import com.schwarckstudio.lionfitness.domain.model.Approval
import com.schwarckstudio.lionfitness.domain.model.Doping
import com.schwarckstudio.lionfitness.domain.model.DoseUnit
import com.schwarckstudio.lionfitness.domain.model.Evidence
import com.schwarckstudio.lionfitness.domain.model.Substance
import com.schwarckstudio.lionfitness.domain.model.SubstanceFile
import com.schwarckstudio.lionfitness.domain.model.SubstanceGroup
import com.schwarckstudio.lionfitness.util.forSearch
import java.time.LocalDate
import java.time.LocalDateTime

/** Las fichas de un archivo, en un idioma. Lo que esta versión no entienda se salta. */
fun catalogOf(file: SubstanceFile, english: Boolean): List<Substance> = file.items.mapNotNull { entry ->
    val group = SubstanceGroup.of(entry.group) ?: return@mapNotNull null
    val family = entry.family?.let(file.classes::get)
    Substance(
        entry.id, group, if (english) entry.en else entry.es, if (english) family?.en else family?.es, Evidence.of(entry.evidence), Approval.of(entry.approval),
        Doping.entries.find { it.key == entry.doping } ?: Doping.Ask, DoseUnit.of(entry.unit) ?: DoseUnit.Milligram, entry.limit?.let { Amount(it, DoseUnit.of(entry.limitUnit) ?: DoseUnit.Milligram) },
        entry.sources.mapNotNull(file.sources::getOrNull), listOf(entry.es.name, entry.en.name, entry.aliases).joinToString(" ").forSearch()
    )
}

/** Las que tienen todas las palabras de [query] en alguno de sus nombres. */
fun List<Substance>.matching(query: String): List<Substance> = query.forSearch().split(' ').filter { it.isNotBlank() }.let { words -> filter { item -> words.all { it in item.search } } }

// ── Lo que se toma ──────────────────────────────────────────────────────────

const val EVERY_DAY = 127

val SupplementPlanEntity.minutes: List<Int> get() = times.split(',').mapNotNull { it.trim().toIntOrNull() }.filter { it in 0 until 1440 }.distinct().sorted()
fun SupplementPlanEntity.isOn(day: LocalDate): Boolean = day.toEpochDay() >= startedOn && days shr (day.dayOfWeek.value - 1) and 1 == 1

/** Una toma que toca ese día. [intake]: si ya se hizo. */
data class Dose(val plan: SupplementPlanEntity, val day: LocalDate, val minute: Int, val intake: SupplementIntakeEntity?) {
    val isTaken: Boolean get() = intake != null
    val at: LocalDateTime get() = day.atStartOfDay().plusMinutes(minute.toLong())
}

fun dosesOn(day: LocalDate, plans: List<SupplementPlanEntity>, intakes: List<SupplementIntakeEntity>): List<Dose> {
    val done = intakes.filter { it.day == day.toEpochDay() }.associateBy { it.planId to it.minute }
    return plans.filter { it.isOn(day) }.flatMap { plan -> plan.minutes.map { Dose(plan, day, it, done[plan.id to it]) } }.sortedWith(compareBy({ it.minute }, { it.plan.name.lowercase() }))
}

/** Lo que se tomó ese día y ya no está en ningún plan: también cuenta. */
fun looseOn(day: LocalDate, plans: List<SupplementPlanEntity>, intakes: List<SupplementIntakeEntity>): List<SupplementIntakeEntity> {
    val expected = dosesOn(day, plans, intakes).mapNotNull { it.intake?.id }.toSet()
    return intakes.filter { it.day == day.toEpochDay() && it.id !in expected }
}

/** Cuándo tiene que sonar el próximo aviso: la primera toma que aún no se ha hecho. Mira una semana. */
fun nextReminder(now: LocalDateTime, plans: List<SupplementPlanEntity>, intakes: List<SupplementIntakeEntity>): LocalDateTime? {
    val asked = plans.filter { it.remind }
    return (0L..7L).firstNotNullOfOrNull { ahead ->
        dosesOn(now.toLocalDate().plusDays(ahead), asked, intakes).filterNot { it.isTaken }.map { it.at }.firstOrNull { it > now }
    }
}

/** Lo que tocaba hace más que esto ya no se avisa: el teléfono pudo estar apagado días. */
private const val TOO_LATE_HOURS = 12L

/** De lo que hay que avisar: lo que tocaba desde [since], la hora para la que se puso la alarma, y sigue sin tomarse. Android puede hacerla sonar tarde, hasta pasada la medianoche. */
fun dueSince(since: LocalDateTime, now: LocalDateTime, plans: List<SupplementPlanEntity>, intakes: List<SupplementIntakeEntity>): List<Dose> {
    val asked = plans.filter { it.remind }
    val from = maxOf(since, now.minusHours(TOO_LATE_HOURS))
    return listOf(now.toLocalDate().minusDays(1), now.toLocalDate()).flatMap { dosesOn(it, asked, intakes) }.filter { !it.isTaken && it.at in from..now }
}

/** Las hechas y las que tocaban en los últimos [days] días. Las de hoy que aún no llegan no cuentan, ni las que se pasaron el día que se apuntó: quizá ya era tarde. */
fun keptUp(now: LocalDateTime, plans: List<SupplementPlanEntity>, intakes: List<SupplementIntakeEntity>, days: Int = 7): Pair<Int, Int> {
    val today = now.toLocalDate()
    val all = (0L until days).flatMap { back ->
        val day = today.minusDays(back)
        dosesOn(day, plans, intakes).filter { it.isTaken || (it.plan.startedOn < day.toEpochDay() && (back > 0 || it.minute <= now.hour * 60 + now.minute)) }
    }
    return all.count { it.isTaken } to all.size
}

// ── Las cantidades ──────────────────────────────────────────────────────────

/** Lo mismo en otra unidad de peso; null si no se puede, como de mililitros a gramos. */
fun Amount.inUnit(other: DoseUnit): Amount? {
    if (unit == other) return this
    return Amount(value * (unit.grams ?: return null) / (other.grams ?: return null), other)
}

/** Lo que suman las tomas de ese día de [substance], si pasa de su tope. Cuenta lo tomado y lo que falta por tomar. */
fun overLimit(substance: Substance, doses: List<Dose>): Amount? {
    val limit = substance.limit ?: return null
    val total = doses.filter { it.plan.substanceId == substance.id }.sumOf { dose -> Amount(dose.plan.amount, DoseUnit.of(dose.plan.unit) ?: limit.unit).inUnit(limit.unit)?.value ?: 0.0 }
    return Amount(total, limit.unit).takeIf { total > limit.value * 1.0001 }
}
