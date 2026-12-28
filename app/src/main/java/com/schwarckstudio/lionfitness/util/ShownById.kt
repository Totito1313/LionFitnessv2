package com.schwarckstudio.lionfitness.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.stateIn

/**
 * Lo que enseña una pantalla de detalle, un estado por cada cosa. El ViewModel es el mismo para todas las rutinas: con un solo estado, abrir una
 * empezaba enseñando la anterior y a mitad de camino se convertía en ella. Lo ya visto se queda, y al volver a entrar sale al momento.
 */
class ShownById<T>(private val scope: CoroutineScope, private val empty: T, private val read: (id: String) -> Flow<T>) {
    private class One<T>(val state: StateFlow<T>, val stop: () -> Unit)

    private val shown = mutableMapOf<String, One<T>>()

    operator fun get(id: String): StateFlow<T> = shown.getOrPut(id) {
        var isLeaving = false
        One(read(id).filter { !isLeaving }.stateIn(scope, SharingStarted.WhileSubscribed(5000), empty)) { isLeaving = true }
    }.state

    /** Se borra: quien la tenga delante la sigue viendo como estaba hasta salir, y si se recupera se vuelve a leer. */
    fun leave(id: String) {
        shown.remove(id)?.stop?.invoke()
    }
}
