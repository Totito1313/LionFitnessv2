package com.schwarckstudio.lionfitness.ui.screens.community

import android.content.Context
import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import com.schwarckstudio.lionfitness.data.repository.FlagRepository
import com.schwarckstudio.lionfitness.data.repository.GymException
import com.schwarckstudio.lionfitness.data.repository.GymProblem
import com.schwarckstudio.lionfitness.data.repository.GymRepository
import com.schwarckstudio.lionfitness.data.repository.ServerException
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.model.GymShare
import com.schwarckstudio.lionfitness.domain.model.MyGym
import com.schwarckstudio.lionfitness.domain.model.ReportReason
import com.schwarckstudio.lionfitness.service.GymWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GymsUiState(
    val isLoading: Boolean = true, val hasAccount: Boolean = false, val gyms: List<MyGym> = emptyList(), val shares: Map<String, GymShare> = emptyMap(), val muted: Set<String> = emptySet(),
    val isWorking: Boolean = false, @StringRes val problem: Int? = null
)

@get:StringRes
val GymProblem.text: Int
    get() = when (this) {
        GymProblem.Offline -> R.string.gym_problem_offline
        GymProblem.NoAccount -> R.string.gym_problem_account
        GymProblem.UnknownCode -> R.string.gym_problem_code
        GymProblem.TooManyNotices -> R.string.gym_problem_notices
        GymProblem.TooManyGyms -> R.string.gym_problem_gyms
        GymProblem.NoMemberAccount -> R.string.gym_problem_member
        GymProblem.Failed -> R.string.gym_problem_failed
    }

/** Mis gimnasios: lo guardado sale al momento y al entrar se pregunta si hay algo nuevo. */
@HiltViewModel
class GymViewModel @Inject constructor(
    @ApplicationContext private val context: Context, private val repository: GymRepository, private val settings: SettingsRepository, auth: AuthRepository,
    private val flags: FlagRepository
) : ViewModel() {
    private val work = MutableStateFlow(false to null as Int?)

    val state: StateFlow<GymsUiState> = combine(repository.gyms, settings.gymShares, settings.gymsMuted, auth.sessionStatus, work) { gyms, shares, muted, signedIn, (isWorking, problem) ->
        GymsUiState(false, signedIn, gyms, shares, muted, isWorking, problem)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GymsUiState())

    init {
        refresh()
    }

    /** Sin conexión no se dice nada: se ve lo que ya había. */
    fun refresh() {
        viewModelScope.launch {
            try {
                repository.refresh()
            } catch (e: GymException) {
                Log.i("Gyms", "Sin poner al día: ${e.problem}")
            }
        }
    }

    fun join(code: String, onJoined: (gymId: String) -> Unit) = act { repository.join(code).also { GymWorker.follow(context) }.let(onJoined) }

    fun create(name: String, city: String, onCreated: (gymId: String) -> Unit) = act { onCreated(repository.create(name, city)) }

    fun leave(gymId: String, onLeft: () -> Unit) = act { repository.leave(gymId); onLeft() }

    fun share(gymId: String, share: GymShare) = act { repository.share(gymId, share) }

    fun flag(postId: String, reason: ReportReason, onSent: () -> Unit) = act {
        try {
            flags.gymPost(postId, reason)
        } catch (e: ServerException) {
            throw GymException(if (e.said == null) GymProblem.Offline else GymProblem.Failed, e)
        }
        onSent()
    }

    fun mute(gymId: String, on: Boolean) {
        viewModelScope.launch { settings.setGymMuted(gymId, on) }
    }

    fun problemShown() {
        work.value = false to null
    }

    private fun act(action: suspend () -> Unit) {
        if (work.value.first) return
        work.value = true to null
        viewModelScope.launch {
            work.value = try {
                action()
                false to null
            } catch (e: CancellationException) {
                throw e
            } catch (e: GymException) {
                false to e.problem.text
            } catch (e: Exception) {
                Log.e("Gyms", "No salió", e)
                false to R.string.gym_problem_failed
            }
        }
    }
}
