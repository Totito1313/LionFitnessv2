package com.schwarckstudio.lionfitness.ui.components.watch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.service.LiveLink
import com.schwarckstudio.lionfitness.service.WatchCompanion
import com.schwarckstudio.lionfitness.service.WatchNow
import com.schwarckstudio.lionfitness.watch.WatchLooks
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** El reloj, para las pantallas que hablan de él: cómo está, cómo se quiere ver y ponerle la app. */
@HiltViewModel
class WatchLinkViewModel @Inject constructor(private val companion: WatchCompanion, live: LiveLink) : ViewModel() {
    val watch: StateFlow<WatchNow?> = companion.now
    val looks: StateFlow<WatchLooks> = companion.looks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WatchLooks())

    /** El entreno que el reloj lleva a la vez. */
    val shared: StateFlow<String?> = live.shared

    fun use(looks: WatchLooks) {
        viewModelScope.launch { companion.use(looks) }
    }

    /** Abre la tienda en el reloj. [onDone]: si se pudo. */
    fun install(onDone: (Boolean) -> Unit) {
        viewModelScope.launch { onDone(companion.openStoreThere()) }
    }

    fun open(onDone: (Boolean) -> Unit) {
        viewModelScope.launch { onDone(companion.openThere()) }
    }
}
