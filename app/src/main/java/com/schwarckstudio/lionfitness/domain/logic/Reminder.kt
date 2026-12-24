package com.schwarckstudio.lionfitness.domain.logic

import java.time.LocalDateTime
import java.time.LocalTime

/** Cuándo suena la próxima vez un aviso diario puesto a esos minutos del día: hoy, si aún no ha llegado; si no, mañana. */
fun nextRing(now: LocalDateTime, minutes: Int): LocalDateTime {
    val today = now.toLocalDate().atTime(LocalTime.ofSecondOfDay(minutes.coerceIn(0, 24 * 60 - 1) * 60L))
    return if (today > now) today else today.plusDays(1)
}
