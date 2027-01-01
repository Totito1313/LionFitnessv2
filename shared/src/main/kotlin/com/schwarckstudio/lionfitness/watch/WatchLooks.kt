package com.schwarckstudio.lionfitness.watch

import kotlinx.serialization.Serializable

/** Cómo se ve la serie en el reloj: el número que se gira en grande, o los músculos a un lado. */
@Serializable
enum class SetLook { Number, Body }

/** Cómo se eligen las rutinas en el reloj. */
@Serializable
enum class ShelfLook { Cards, Carousel, Pages }

/**
 * Los ajustes del reloj. Se cambian en el reloj o en el teléfono y son los mismos: cada cambio lleva su hora en [stamp] y vale el último, venga de donde venga.
 */
@Serializable
data class WatchLooks(
    val set: SetLook = SetLook.Body,
    val shelf: ShelfLook = ShelfLook.Cards,
    /** Contar las repeticiones con el movimiento. */
    val countsReps: Boolean = true,
    /** Dar la serie por hecha al llegar a la meta. */
    val advances: Boolean = false,
    /** Medir el pulso mientras se entrena. */
    val pulse: Boolean = true,
    /** Que la pantalla no se apague mientras se hace la serie. */
    val staysOn: Boolean = true,
    val sounds: Boolean = true,
    /** Los toques en la muñeca al girar y al tocar. Los avisos del descanso y de cada repetición se notan siempre. */
    val touch: Boolean = true,
    /** Ahorro de batería: todo el fondo en negro, que en la pantalla del reloj está apagado. */
    val saver: Boolean = false,
    val stamp: Long = 0
) {
    fun newer(other: WatchLooks?): WatchLooks = if (other == null || other.stamp <= stamp) this else other
}

/** Cómo está el reloj, para verlo desde el teléfono. */
@Serializable
data class WatchState(val battery: Int, val isCharging: Boolean = false, val version: String = "", val at: Long = 0)
