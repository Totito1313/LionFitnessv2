package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.ReadyItem
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.Suggestion

/** Una carta de Inicio cuando no se sigue ningún plan. */
sealed interface OpenCard {
    /** La hecha para lo que falta esta semana. */
    data class Suited(val suggestion: Suggestion) : OpenCard

    data class Mine(val routine: RoutineLook) : OpenCard

    /** Una de las que vienen con la app, para quien aún no tiene ninguna. */
    data class Ready(val item: ReadyItem) : OpenCard

    /** Repartirlas en la semana. */
    data object Plan : OpenCard

    /** Armar la propia. */
    data object Create : OpenCard
}

private const val MOST_MINE = 5
private const val MOST_READY = 4

/**
 * Qué se ofrece hoy sin un plan que lo diga: lo que conviene, y las propias empezando por la que más tiempo lleva sin hacerse. Las que
 * no se han hecho nunca van detrás. Sin ninguna propia, las que vienen con la app y armar una.
 */
fun openCards(suggestion: Suggestion?, mine: List<RoutineLook>, ready: List<ReadyItem>): List<OpenCard> {
    val usable = mine.filter { it.exercises.isNotEmpty() }
    if (usable.isEmpty()) return ready.take(MOST_READY).map { OpenCard.Ready(it) } + OpenCard.Create
    val rested = usable.sortedWith(compareBy<RoutineLook, java.time.LocalDate?>(nullsLast()) { it.last?.day })
    return listOfNotNull(suggestion?.let { OpenCard.Suited(it) }) + rested.take(MOST_MINE).map { OpenCard.Mine(it) } + listOfNotNull(OpenCard.Plan.takeIf { usable.size > 1 })
}
