package com.schwarckstudio.lionfitness

import com.schwarckstudio.lionfitness.service.TrainingReminder
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.IslandLayout
import com.schwarckstudio.lionfitness.domain.logic.WorkoutMoment
import com.schwarckstudio.lionfitness.domain.logic.WorkoutMoments
import com.schwarckstudio.lionfitness.domain.logic.WorkoutPulse
import com.schwarckstudio.lionfitness.domain.logic.pulse
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.auth.status.SessionStatus
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val authRepository: com.schwarckstudio.lionfitness.data.repository.AuthRepository,
    private val workoutManager: com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager,
    private val catalog: com.schwarckstudio.lionfitness.data.local.BundledCatalog,
    private val routines: RoutinesRepository,
    private val reminder: TrainingReminder,
    userRepository: UserRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()
    
    private val _startDestination = MutableStateFlow<Screen?>(null)
    val startDestination = _startDestination.asStateFlow()

    val themeMode = settingsRepository.themeMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "system"
        )

    /** Lo que lleva la isla de navegación, en su orden. */
    val island = settingsRepository.island.map(IslandLayout::read)
        .stateIn(viewModelScope, SharingStarted.Eagerly, IslandLayout.default)

    /** El cuerpo del mapa muscular. */
    val bodyForm = combine(settingsRepository.bodyForm, userRepository.profile) { chosen, profile -> BodyForm.of(chosen, profile.gender) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, BodyForm.Male)

    /** Cómo va el entrenamiento y lo que acaba de pasar en él, para el fondo. */
    val workout: Flow<Pair<WorkoutPulse, WorkoutMoment?>> = flow {
        val moments = WorkoutMoments()
        emitAll(workoutManager.state.map { it.pulse to moments.next(it) })
    }.distinctUntilChanged { before, now -> now.second == null && before.first == now.first }

    private val _shareImportEvent = kotlinx.coroutines.flow.MutableSharedFlow<String>()
    val shareImportEvent = _shareImportEvent.asSharedFlow()

    fun handleShareDeepLink(uuid: String?) {
        if (uuid != null) {
            viewModelScope.launch {
                _shareImportEvent.emit(uuid)
            }
        }
    }

    private val _openWorkout = MutableStateFlow(false)
    /** Hay que ir al entrenamiento en curso: se tocó su notificación o quedó a medias al cerrarse la app. */
    val openWorkout = _openWorkout.asStateFlow()

    fun openWorkout() {
        viewModelScope.launch {
            workoutManager.restore()
            _openWorkout.value = workoutManager.state.value.isActive
        }
    }

    /** Con la app a la vista: puede haber cambiado de semana desde la última vez, y con ella el plan. */
    fun syncPlans() {
        viewModelScope.launch { routines.syncPlans() }
    }

    fun workoutOpened() {
        _openWorkout.value = false
    }

    init {
        viewModelScope.launch {
            if (workoutManager.restore()) _openWorkout.value = true
        }
        viewModelScope.launch { settingsRepository.reminder.collect { reminder.schedule() } }
        // Los ejercicios que vienen con la app, en su idioma; si ya están puestos no toca nada
        viewModelScope.launch {
            settingsRepository.language.distinctUntilChanged().collect { catalog.install(it) }
        }
        viewModelScope.launch {
            // El APK de prueba entra sin cuenta, como quien toca "Seguir sin cuenta"
            if (BuildConfig.SKIP_LOGIN) {
                awaitSession()
                if (authRepository.getCurrentUser() == null) settingsRepository.setGuest(true)
            }

            val isFirstRun = settingsRepository.isFirstRun.first()
            
            if (isFirstRun) {
                _startDestination.value = Screen.GetStarted
            } else {
                awaitSession()

                // Check for active session
                val session = authRepository.getCurrentUser()
                _startDestination.value = if (session != null || settingsRepository.isGuest.first()) {
                    Screen.Home
                } else {
                    Screen.Login
                }
            }

            _isLoading.value = false
        }
    }

    /** Supabase tarda un momento en leer la sesión guardada: antes de eso parece que no hay cuenta. */
    private suspend fun awaitSession() {
        authRepository.initialSessionStatus.filter { it !is SessionStatus.Initializing }.first()
    }
}
