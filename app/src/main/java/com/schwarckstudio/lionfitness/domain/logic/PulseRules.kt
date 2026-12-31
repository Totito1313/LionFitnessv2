package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.watch.PulseZone

/** Cómo se guardan los segundos de cada zona: «120,300,90,0,0». Null si no hubo ninguno. */
fun List<Long>.savedZones(): String? = takeIf { zones -> zones.any { it > 0 } }?.joinToString(",")

/** Los segundos en cada zona de un entreno guardado; vacío, si no se midió o no se entiende. */
fun zonesOf(saved: String?): Map<PulseZone, Long> {
    val seconds = saved?.split(",")?.map { it.trim().toLongOrNull() ?: return emptyMap() } ?: return emptyMap()
    return if (seconds.size == PulseZone.entries.size) PulseZone.entries.zip(seconds).toMap() else emptyMap()
}
