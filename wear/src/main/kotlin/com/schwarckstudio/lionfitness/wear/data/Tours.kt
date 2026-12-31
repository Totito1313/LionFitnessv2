package com.schwarckstudio.lionfitness.wear.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Las guías que ya se vieron. Cada una sale una vez, y desde los ajustes se pueden volver a pedir. */
class Tours(context: Context) {
    private val kept = context.getSharedPreferences("tours", Context.MODE_PRIVATE)
    private val _seen = MutableStateFlow(kept.getStringSet(Seen, emptySet()).orEmpty().toSet())
    val seen: StateFlow<Set<String>> = _seen.asStateFlow()

    fun done(name: String) = keep(_seen.value + name)

    fun again() = keep(emptySet())

    private fun keep(names: Set<String>) {
        kept.edit { putStringSet(Seen, names) }
        _seen.value = names
    }

    private companion object { const val Seen = "seen" }
}
