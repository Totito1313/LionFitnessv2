package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.GymVisitEntity

/** Lo que se graba en la pegatina de la puerta. */
const val DOOR_LINK = "lionfitness://door"

/** Más de esto no se pasa en un gimnasio: es que se olvidó apuntar la salida, y no se inventa. */
private const val LONGEST_VISIT = 6 * 60 * 60_000L

/** Lo que dura. Null si aún se está allí o no se sabe cuándo se salió. */
val GymVisitEntity.minutes: Int? get() = leftAt?.let { ((it - arrivedAt) / 60_000).toInt() }

/** Dónde se está ahora mismo; null si no se está en el gimnasio. */
fun List<GymVisitEntity>.openAt(now: Long): GymVisitEntity? = filter { it.leftAt == null && now - it.arrivedAt in 0..LONGEST_VISIT }.maxByOrNull { it.arrivedAt }

/** Lo que se apunta al tocar el botón o la pegatina de la puerta: la salida si se estaba dentro y, si no, la llegada. */
fun List<GymVisitEntity>.throughTheDoor(now: Long): GymVisitEntity = openAt(now)?.copy(leftAt = now) ?: GymVisitEntity(now)

/** El rato de gimnasio en el que cayó un entreno. */
fun List<GymVisitEntity>.around(start: Long, end: Long): GymVisitEntity? = filter { it.arrivedAt <= end && (it.leftAt ?: (it.arrivedAt + LONGEST_VISIT)) >= start }.maxByOrNull { it.arrivedAt }

/** De cada cien minutos en el gimnasio, cuántos entrenando. Null sin salida, o si las horas no cuadran. */
fun GymVisitEntity.trainedShare(seconds: Long): Int? = minutes?.takeIf { it > 0 && seconds / 60 <= it }?.let { (seconds / 60.0 / it * 100).toInt() }

/** Una visita corregida a mano. Salir antes de entrar es pasar la medianoche; si ni así cuadra, no vale. */
fun GymVisitEntity.corrected(arrivedAt: Long, leftAt: Long?): GymVisitEntity? {
    val left = leftAt?.let { if (it <= arrivedAt) it + DAY else it }
    return GymVisitEntity(arrivedAt, left).takeIf { left == null || left - arrivedAt <= LONGEST_VISIT }
}

private const val DAY = 24 * 60 * 60_000L
