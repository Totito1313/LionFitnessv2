package com.schwarckstudio.lionfitness.ui.screens.community

import android.graphics.Bitmap
import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.R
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** [members] y [training], null hasta que llegan: no se guardan en el teléfono. */
data class GymAdminUiState(
    val mine: MyGym? = null, val members: List<Membership>? = null, val roles: Map<String, GymRole> = emptyMap(), val training: List<SharedTraining>? = null, val goers: Map<String, Int> = emptyMap(), val isWorking: Boolean = false, val isOffline: Boolean = false,
    @StringRes val problem: Int? = null
)

@HiltViewModel
class GymAdminViewModel @Inject constructor(private val repository: GymRepository, private val qr: QrCodeGenerator) : ViewModel() {
    private val gymId = MutableStateFlow<String?>(null)
    private val own = MutableStateFlow(GymAdminUiState())

    val state: StateFlow<GymAdminUiState> = combine(repository.gyms, gymId, own) { gyms, id, own -> own.copy(mine = gyms.find { it.gym.id == id }) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GymAdminUiState())

    fun open(id: String) {
        if (gymId.value == id) return
        gymId.value = id
        reload()
    }

    fun reload() {
        val id = gymId.value ?: return
        viewModelScope.launch {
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
}
