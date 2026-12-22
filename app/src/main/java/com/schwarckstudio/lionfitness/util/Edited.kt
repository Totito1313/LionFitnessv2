package com.schwarckstudio.lionfitness.util

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.transform

/**
 * Algo guardado que se ve cambiado al momento. Sin esto, lo que se suelta en su sitio nuevo vuelve atrás un instante,
 * hasta que se termina de escribir.
 */
class Edited<T : Any>(saved: Flow<T>) {
    private val mine = MutableStateFlow<T?>(null)

    val flow: Flow<T> = combine(
        // Cuando lo guardado alcanza a lo cambiado vuelve a mandar lo guardado: puede cambiarlo otra pantalla
        saved.transform { emit(it); if (it == mine.value) mine.value = null }, mine
    ) { saved, mine -> mine ?: saved }.distinctUntilChanged()

    fun set(value: T) {
        mine.value = value
    }
}
