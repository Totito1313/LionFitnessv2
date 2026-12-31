package com.schwarckstudio.lionfitness.wear.data

import android.content.Context
import androidx.core.content.edit

/** Cómo se ve la serie: el número que se gira en grande, o los músculos a un lado. */
enum class SetLook { Number, Body }

/** Cómo se eligen las rutinas. */
enum class ShelfLook { Cards, Carousel, Pages }

/** Lo que la persona eligió en los ajustes del reloj. */
class Looks(context: Context) {
    private val kept = context.getSharedPreferences("looks", Context.MODE_PRIVATE)

    var set: SetLook
        get() = SetLook.entries.find { it.name == kept.getString("set", null) } ?: SetLook.Body
        set(value) = kept.edit { putString("set", value.name) }

    var shelf: ShelfLook
        get() = ShelfLook.entries.find { it.name == kept.getString("shelf", null) } ?: ShelfLook.Cards
        set(value) = kept.edit { putString("shelf", value.name) }

    /** Pasar solo al descanso cuando se llega a la meta. */
    var advances: Boolean
        get() = kept.getBoolean("advances", false)
        set(value) = kept.edit { putBoolean("advances", value) }

    var countsReps: Boolean
        get() = kept.getBoolean("counts", true)
        set(value) = kept.edit { putBoolean("counts", value) }
}
