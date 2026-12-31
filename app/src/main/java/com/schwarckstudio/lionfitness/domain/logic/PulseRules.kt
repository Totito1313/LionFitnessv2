package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.watch.PulseLine
import com.schwarckstudio.lionfitness.watch.PulseZone

/** Cómo se guardan los segundos de cada zona: «120,300,90,0,0». Null si no hubo ninguno. */
fun List<Long>.savedZones(): String? = takeIf { zones -> zones.any { it > 0 } }?.joinToString(",")

/** Los segundos en cada zona de un entreno guardado; vacío, si no se midió o no se entiende. */
fun zonesOf(saved: String?): Map<PulseZone, Long> {
    val seconds = saved?.split(",")?.map { it.trim().toLongOrNull() ?: return emptyMap() } ?: return emptyMap()
    return if (seconds.size == PulseZone.entries.size) PulseZone.entries.zip(seconds).toMap() else emptyMap()
}

/** Cómo se guarda la curva de un entreno que empezó en [start]: «12;5;72,80,0,95», desde qué segundo, cada cuántos y el pulso de cada tramo. Null si no hay curva. */
fun PulseLine.saved(start: Long): String? = takeIf { it.isDrawn }?.let { "${since(start).from / 1000};${step / 1000};${beats.joinToString(",")}" }

/** La curva guardada, con [PulseLine.from] desde que empezó el entreno. Null si no se midió o no se entiende. */
fun pulseLineOf(saved: String?): PulseLine? {
    val (from, step, beats) = saved?.split(";")?.takeIf { it.size == 3 } ?: return null
    val points = beats.split(",").map { it.toIntOrNull()?.takeIf { beat -> beat >= 0 } ?: return null }
    return PulseLine((from.toLongOrNull()?.takeIf { it >= 0 } ?: return null) * 1000, (step.toLongOrNull()?.takeIf { it > 0 } ?: return null) * 1000, points).takeIf { it.isDrawn }
}
