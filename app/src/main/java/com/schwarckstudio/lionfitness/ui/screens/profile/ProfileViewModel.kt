package com.schwarckstudio.lionfitness.ui.screens.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.dao.JournalDao
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import com.schwarckstudio.lionfitness.data.repository.AvatarStore
import com.schwarckstudio.lionfitness.data.repository.CloudRepository
import com.schwarckstudio.lionfitness.data.repository.CloudStatus
import com.schwarckstudio.lionfitness.data.repository.ProgressPhotos
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.Badge
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.Challenge
import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.domain.logic.IslandLayout
import com.schwarckstudio.lionfitness.domain.logic.MenuLayout
import com.schwarckstudio.lionfitness.domain.logic.badgesOf
import com.schwarckstudio.lionfitness.domain.logic.challengesOf
import com.schwarckstudio.lionfitness.domain.logic.reference
import com.schwarckstudio.lionfitness.domain.logic.strongest
import com.schwarckstudio.lionfitness.domain.logic.weekStreak
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: UserEntity? = null,
    val isGuest: Boolean = true,
    /** Se puso una foto suya, que se puede quitar. */
    val hasOwnPhoto: Boolean = false,
    val workouts: Int = 0,
    val streakWeeks: Int = 0,
    val records: Int = 0,
    /** Lo que ha trabajado esta semana. */
    val week: BodyWork = BodyWork(),
    val weight: Double? = null,
    /** Cuánto ha cambiado el peso, y desde qué día. */
    val change: Pair<Double, LocalDate>? = null,
    /** Las insignias que se llevan más lejos. */
    val badges: List<Badge> = emptyList(),
    val challenges: List<Challenge> = emptyList(),
    /** Cómo se sintió la última vez que lo contó. */
    val felt: Pair<LocalDate, Int>? = null,
    val lastPhoto: LocalDate? = null,
    /** Lo que ya se abre desde la barra o su menú. */
    val atHand: Set<Destination> = emptySet()
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    getReports: GetWorkoutReportsUseCase, private val userRepository: UserRepository, private val avatar: AvatarStore, private val settings: SettingsRepository, private val auth: AuthRepository, body: BodyDao, journal: JournalDao, photos: ProgressPhotos,
    private val cloud: CloudRepository
) : ViewModel() {

    val cloudStatus: StateFlow<CloudStatus> = cloud.status.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CloudStatus())

    fun syncNow() = cloud.request()

    /** Lo que hay en este teléfono pasa a la cuenta con la que se ha entrado. */
    fun adoptPhone() {
        viewModelScope.launch { cloud.adoptPhone() }
    }

    /** Se borra en el servidor; en el teléfono se sigue sin cuenta y con todo lo suyo. */
    fun deleteAccount(onDone: () -> Unit, onFailed: () -> Unit) {
        viewModelScope.launch {
            try {
                val account = auth.getCurrentUser()?.id ?: return@launch
                userRepository.keepAsGuest(account)
                cloud.deleteAccount()
                settings.setGuest(true)
                onDone()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onFailed()
            }
        }
    }

    private val trained: Flow<ProfileUiState> = getReports().map { reports ->
        val today = LocalDate.now()
        ProfileUiState(
            workouts = reports.size, streakWeeks = weekStreak(reports.map { it.startTime.toLocalDate() }.toSet(), today), records = reports.sumOf { it.records.size },
            week = reports.filter { it.startTime.toLocalDate() >= today.weekStart() }.flatMap { report -> report.exercises.map { it.work } }.strongest(),
            badges = badgesOf(reports).filter { it.level > 0 }.sortedByDescending { it.level }.take(BADGES), challenges = challengesOf(reports, YearMonth.from(today))
        )
    }

    private val told: Flow<Triple<List<BodyMeasurementEntity>, Pair<LocalDate, Int>?, LocalDate?>> = combine(body.getAll(), journal.getEntries(), photos.all) { measures, entries, photos ->
        Triple(measures.filter { it.metric == BodyMetric.WEIGHT }, entries.firstOrNull { it.feeling != null && it.exerciseId == null && it.muscle == null }?.let { LocalDate.ofEpochDay(it.day) to it.feeling!! }, photos.lastOrNull()?.let { LocalDate.ofEpochDay(it.day) })
    }

    val uiState: StateFlow<ProfileUiState> = combine(trained, told, userRepository.profile, auth.currentUser, avatar.uri) { state, (weights, felt, photo), profile, account, own ->
        val last = weights.lastOrNull()
        val before = weights.reference()
        state.copy(
            profile = profile, isGuest = account == null, hasOwnPhoto = own != null, weight = last?.value, felt = felt, lastPhoto = photo,
            change = if (last != null && before != null) last.value - before.value to LocalDate.ofEpochDay(before.day) else null
        )
    }.combine(combine(settings.menu, settings.island) { menu, island -> IslandLayout.read(island).let { it + MenuLayout.read(menu, it).shown }.toSet() }) { state, atHand -> state.copy(atHand = atHand) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUiState())

    fun save(name: String, fields: ProfileForm) {
        viewModelScope.launch {
            userRepository.updateProfile {
                copy(
                    displayName = name.trim().ifEmpty { null }, goal = fields.goal?.value, gender = fields.gender?.value,
                    age = fields.ageValue, height = fields.heightValue
                )
            }
        }
    }

    fun setPhoto(from: Uri, onFailed: () -> Unit) {
        viewModelScope.launch { if (!avatar.set(from)) onFailed() }
    }

    fun removePhoto() {
        viewModelScope.launch { avatar.remove() }
    }

    /** Lo entrenado se queda en el teléfono; solo se cierra la cuenta. */
    fun leave(onDone: () -> Unit) {
        viewModelScope.launch {
            settings.setGuest(false)
            auth.signOut()
            onDone()
        }
    }

    private companion object {
        const val BADGES = 5
    }
}
