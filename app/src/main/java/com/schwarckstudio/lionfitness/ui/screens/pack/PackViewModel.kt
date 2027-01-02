package com.schwarckstudio.lionfitness.ui.screens.pack

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.Pack
import com.schwarckstudio.lionfitness.domain.logic.PackPlan
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.manager.PackManager
import com.schwarckstudio.lionfitness.domain.manager.PackState
import com.schwarckstudio.lionfitness.domain.usecase.sharing.SaveSharedRoutineUseCase
import com.schwarckstudio.lionfitness.util.QrCodeGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** [name]: cómo me ven; si no lo he dicho, el de mi perfil. [isSame]: ya estoy haciendo el entreno de quien abrió la sala. */
data class PackUiState(val isLoading: Boolean = true, val pack: PackState = PackState(), val name: String = "", val showsWeight: Boolean = false, val isSame: Boolean = false, val names: Map<String, String> = emptyMap())

@HiltViewModel
class PackViewModel @Inject constructor(
    private val manager: PackManager, private val workouts: ActiveWorkoutManager, private val settings: SettingsRepository, private val routines: RoutinesRepository, private val save: SaveSharedRoutineUseCase,
    private val qr: QrCodeGenerator, users: UserRepository, exercises: ExerciseRepository
) : ViewModel() {
    val workout: StateFlow<ActiveWorkoutState> get() = workouts.state

    val state: StateFlow<PackUiState> = combine(manager.state, settings.packName, settings.packShowsWeight, users.profile, workouts.state) { pack, name, shows, profile, workout ->
        PackUiState(false, pack, name.ifEmpty { profile.displayName.orEmpty().trim().substringBefore(' ') }.take(Pack.LONGEST_NAME), shows, pack.plan != null && workout.isActive && workout.routineId == Pack.copyId(pack.plan.routine))
    }.combine(exercises.namesOf(manager.state.map { pack -> pack.mates.mapNotNull { it.status.exerciseId }.toSet() }).onStart { emit(emptyMap()) }) { state, names -> state.copy(names = names) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PackUiState())

    fun create(name: String) = named(name) { manager.create() }

    fun join(room: String, name: String) = named(name) { manager.join(room) }

    fun leave() = manager.leave()

    val roars get() = manager.roars
    fun roar(): Boolean = manager.roar()

    fun showWeight(on: Boolean) {
        viewModelScope.launch { settings.setPackShowsWeight(on) }
    }

    /** Guarda el entreno de quien abrió la sala, si no estaba ya, y dice cuál empezar. */
    fun doSame(plan: PackPlan, onReady: (routineId: String) -> Unit) {
        viewModelScope.launch {
            val id = Pack.copyId(plan.routine)
            try {
                if (routines.getRoutineWithExercises(id).first() == null) save(plan.routine, id)
                onReady(id)
            } catch (e: android.database.SQLException) {
                Log.e("Pack", "No se pudo guardar el entreno de otro", e)
            }
        }
    }

    suspend fun qrOf(content: String): Bitmap? = qr.generateQrCode(content).data

    private fun named(name: String, then: () -> Unit) {
        viewModelScope.launch {
            settings.setPackName(name)
            then()
        }
    }
}
