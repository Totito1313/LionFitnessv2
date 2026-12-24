package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType

/**
 * Con qué serie de la última vez se compara cada una de hoy: la primera de verdad con la primera de verdad, y un calentamiento con otro. Por
 * orden a secas, si la otra vez se calentó y hoy no, la primera serie se compararía con un calentamiento.
 */
fun previousFor(today: List<SetType>, last: List<WorkoutSetEntity>): List<WorkoutSetEntity?> {
    val (warmups, working) = last.sortedBy { it.setNumber }.partition { it.type == SetType.WARMUP }
    var warmup = 0
    var work = 0
    return today.map { type -> if (type == SetType.WARMUP) warmups.getOrNull(warmup++) else working.getOrNull(work++) }
}
