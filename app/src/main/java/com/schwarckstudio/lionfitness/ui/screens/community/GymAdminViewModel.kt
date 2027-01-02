package com.schwarckstudio.lionfitness.ui.screens.community

import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.GymException
import com.schwarckstudio.lionfitness.data.repository.GymRepository
import com.schwarckstudio.lionfitness.domain.logic.GYM_LINK
import com.schwarckstudio.lionfitness.domain.model.Gym
import com.schwarckstudio.lionfitness.domain.model.GymPost
import com.schwarckstudio.lionfitness.domain.model.GymRole
import com.schwarckstudio.lionfitness.domain.model.Membership
import com.schwarckstudio.lionfitness.domain.model.MyGym
import com.schwarckstudio.lionfitness.domain.model.SharedTraining
import com.schwarckstudio.lionfitness.util.QrCodeGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** [members] y [training], null hasta que llegan: no se guardan en el teléfono. */
data class GymAdminUiState(
    val mine: MyGym? = null, val members: List<Membership>? = null, val roles: Map<String, GymRole> = emptyMap(), val training: List<SharedTraining>? = null, val goers: Map<String, Int> = emptyMap(), val isWorking: Boolean = false, val isOffline: Boolean = false, val isPulled: Boolean = false,
    /** Cómo se llaman aquí los ejercicios que enseñan los socios, por su id. */
    val names: Map<String, String> = emptyMap(),
    @StringRes val problem: Int? = null
)

@HiltViewModel
class GymAdminViewModel @Inject constructor(private val repository: GymRepository, private val qr: QrCodeGenerator, exercises: ExerciseRepository) : ViewModel() {
    private val gymId = MutableStateFlow<String?>(null)
    private val own = MutableStateFlow(GymAdminUiState())

    val state: StateFlow<GymAdminUiState> = combine(
        repository.gyms, gymId, own, exercises.namesOf(own.map { state -> state.training.orEmpty().flatMap { it.summary.records.orEmpty() }.mapNotNull { it.exerciseId }.toSet() }).onStart { emit(emptyMap()) }
    ) { gyms, id, own, names -> own.copy(mine = gyms.find { it.gym.id == id }, names = names) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GymAdminUiState())

    /** Cada vez que se abre se pregunta: en recepción la gente entra mientras se mira otra cosa. */
    fun open(id: String) {
        if (gymId.value != id) own.value = GymAdminUiState()
        gymId.value = id
        reload()
    }

    private var reloading: Job? = null
    private var reloadedAt = 0L

    /** Al volver a la pantalla: si hace poco que se preguntó, no se pregunta otra vez. */
    fun reloadIfOld() {
        if (reloadedAt != 0L && SystemClock.elapsedRealtime() - reloadedAt > FRESH) reload()
    }

    fun reload(isPulled: Boolean = false) {
        val id = gymId.value ?: return
        if (reloading?.isActive == true) return
        own.update { it.copy(isPulled = isPulled) }
        reloading = viewModelScope.launch {
            try {
                repository.refresh()
                val role = repository.myRole(id) ?: return@launch
                own.update { it.copy(isOffline = false) }
                if (role.runsIt) {
                    val members = repository.members(id)
                    val roles = repository.staff(id)
                    val goers = repository.goers(id)
                    own.update { it.copy(members = members, roles = roles, goers = goers) }
                }
                if (role.seesTraining) repository.training(id).let { training -> own.update { it.copy(training = training) } }
            } catch (e: GymException) {
                own.update { it.copy(isOffline = true) }
            } finally {
                reloadedAt = SystemClock.elapsedRealtime()
                own.update { it.copy(isPulled = false) }
            }
        }
    }

    /** Mientras se enseña el código de alguien, mira si ya lo leyó. */
    suspend fun watchCode(memberId: String, onJoined: () -> Unit) {
        repeat(WATCHES) {
            delay(WATCH_EVERY)
            try {
                if (repository.hasJoined(memberId)) {
                    reloadMembers()
                    return onJoined()
                }
            } catch (e: GymException) {
                Log.i("Gyms", "Sin saber si lo leyó: ${e.problem}")
            }
        }
    }

    fun saveGym(gym: Gym, onSaved: () -> Unit) = act { repository.saveGym(gym); onSaved() }

    fun savePost(post: GymPost, onSaved: () -> Unit) = act { repository.savePost(post.copy(gymId = gymId.value!!)); onSaved() }

    fun deletePost(id: String, onDeleted: () -> Unit) = act { repository.deletePost(id); onDeleted() }

    /** [onSaved]: la ficha recién creada, para enseñar su código; null si solo se corrigió. */
    fun saveMember(member: Membership, onSaved: (new: Membership?) -> Unit) = act {
        val known = own.value.members.orEmpty().map { it.id }.toSet()
        repository.saveMember(gymId.value!!, member)
        reloadMembers()
        onSaved(own.value.members?.find { it.id !in known }.takeIf { member.id.isEmpty() })
    }

    fun deleteMember(id: String, onDeleted: () -> Unit) = act { repository.deleteMember(id); reloadMembers(); onDeleted() }

    fun setRole(memberId: String, role: GymRole?) = act { repository.setRole(memberId, role); reloadMembers() }

    /** El código de alguien, para que lo lea con su teléfono. */
    suspend fun qrOf(content: String): Bitmap? = qr.generateQrCode(content).data

    fun problemShown() = own.update { it.copy(problem = null) }

    private suspend fun reloadMembers() {
        val id = gymId.value ?: return
        val members = repository.members(id)
        val roles = repository.staff(id)
        own.update { it.copy(members = members, roles = roles) }
    }

    private fun act(action: suspend () -> Unit) {
        if (own.value.isWorking) return
        own.update { it.copy(isWorking = true, problem = null) }
        viewModelScope.launch {
            val problem = try {
                action()
                null
            } catch (e: CancellationException) {
                throw e
            } catch (e: GymException) {
                e.problem.text
            } catch (e: Exception) {
                Log.e("Gyms", "No salió", e)
                R.string.gym_problem_failed
            }
            own.update { it.copy(isWorking = false, problem = problem) }
        }
    }

    private companion object {
        const val FRESH = 30_000L
        const val WATCH_EVERY = 4_000L
        const val WATCHES = 45
    }
}
