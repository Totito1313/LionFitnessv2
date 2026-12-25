package com.schwarckstudio.lionfitness

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.repository.CloudRepository
import com.schwarckstudio.lionfitness.data.repository.GymRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.IslandLayout
import com.schwarckstudio.lionfitness.domain.logic.MenuLayout
import com.schwarckstudio.lionfitness.domain.logic.Opening
import com.schwarckstudio.lionfitness.domain.logic.WorkoutMoment
import com.schwarckstudio.lionfitness.domain.logic.WorkoutMoments
import com.schwarckstudio.lionfitness.domain.logic.WorkoutPulse
import com.schwarckstudio.lionfitness.domain.logic.openingFor
import com.schwarckstudio.lionfitness.domain.logic.pulse
import com.schwarckstudio.lionfitness.service.GymWorker
import com.schwarckstudio.lionfitness.service.Knock
import com.schwarckstudio.lionfitness.service.PhoneSurfaces
import com.schwarckstudio.lionfitness.service.TrainingReminder
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.design
import com.schwarckstudio.lionfitness.util.Units
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.auth.status.SessionStatus
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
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
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Lo que se espera a Inicio, como mucho, antes de enseñarlo como esté. */
private const val LAUNCH_PATIENCE = 1_200L

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val authRepository: com.schwarckstudio.lionfitness.data.repository.AuthRepository,
    private val workoutManager: com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager,
    private val catalog: com.schwarckstudio.lionfitness.data.local.BundledCatalog,
    private val routines: RoutinesRepository,
    private val reminder: TrainingReminder,
    private val surfaces: PhoneSurfaces,
    private val cloud: CloudRepository,
    private val gyms: GymRepository,
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context,
    userRepository: UserRepository
) : ViewModel() {

    init {
        // Al recuperar una copia llega el ajuste sin pasar por Ajustes
        settingsRepository.unitSystem.onEach { if ((it == Units.IMPERIAL) != Units.isImperial) settingsRepository.setUnitSystem(it) }.launchIn(viewModelScope)
    }

    /** Sigue puesta la pantalla de carga. */
    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    /** Ya hay algo que enseñar y se sabe cómo. */
    val isReady: Boolean get() = !_isLoading.value && _opening.value != null
    
    private val _opening = MutableStateFlow<Opening?>(null)
    /** Cómo se abre la app esta vez. Hasta que se sabe, sigue puesta la pantalla de carga. */
    val opening = _opening.asStateFlow()

    /** [fromIcon]: se abrió desde su ícono y de cero. [moves]: el teléfono tiene puestas las animaciones. */
    fun open(fromIcon: Boolean, moves: Boolean) {
        if (_opening.value != null) return
        if (!fromIcon || !moves) return opened()
        viewModelScope.launch {
            val training = workoutManager.state.value.isActive || workoutManager.restore()
            _opening.value = openingFor(
                settingsRepository.design.first().motion.opening, settingsRepository.showsOpening.first(), fromIcon, training, settingsRepository.openingSeen.first(), moves = !settingsRepository.lessMotion.first()
            )
        }
    }

    /** Ya se ve la app entera. */
    fun opened() {
        if (_opening.value == Opening.Long) viewModelScope.launch { settingsRepository.setOpeningSeen() }
        _opening.value = Opening.None
    }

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

    /** Lo que lleva su menú, sin lo que ya va en la isla. */
    val menu = combine(settingsRepository.menu, settingsRepository.island) { menu, island -> MenuLayout.read(menu, IslandLayout.read(island)).shown }
        .stateIn(viewModelScope, SharingStarted.Eagerly, MenuLayout.read(null, IslandLayout.default).shown)

    /** El cuerpo del mapa muscular. */
    val bodyForm = combine(settingsRepository.bodyForm, userRepository.profile) { chosen, profile -> BodyForm.of(chosen, profile.gender) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, BodyForm.Male)

    /** Cómo va el entrenamiento y lo que acaba de pasar en él, para el fondo. */
    val workout: Flow<Pair<WorkoutPulse, WorkoutMoment?>> = flow {
        val moments = WorkoutMoments()
        emitAll(workoutManager.state.map { it.pulse to moments.next(it) })
    }.distinctUntilChanged { before, now -> now.second == null && before.first == now.first }

    // Con la app cerrada, el enlace llega antes de que haya pantalla: espera a que la haya
    private val _shareImportEvent = Channel<String>(Channel.BUFFERED)
    val shareImportEvent = _shareImportEvent.receiveAsFlow()

    fun handleShareDeepLink(uuid: String?) {
        if (uuid != null) {
            _shareImportEvent.trySend(uuid)
        }
    }

    private val _invite = MutableStateFlow<String?>(null)
    /** El enlace de una sala o de un gimnasio que se tocó fuera de la app. */
    val invite = _invite.asStateFlow()

    fun invite(link: String?) {
        _invite.value = link
    }

    private val _openGym = MutableStateFlow<String?>(null)
    /** El gimnasio del que se tocó un aviso. */
    val openGym = _openGym.asStateFlow()

    fun openGym(id: String?) {
        _openGym.value = id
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

    /** Se abrió la app para otra cosa: el entrenamiento que quedó a medias espera en la isla en vez de ponerse delante. */
    private var cameForElse = false

    private val _knock = MutableStateFlow<Knock?>(null)
    /** Se ha entrado por un widget del teléfono o por un acceso del ícono. */
    val knock = _knock.asStateFlow()

    /** Con un entrenamiento a medias, empezar otro lleva al que hay: nunca se pierde uno. */
    fun knock(knock: Knock) {
        if (!knock.door.trains) cameForElse = true
        viewModelScope.launch {
            if (knock.door.trains && (workoutManager.state.value.isActive || workoutManager.restore())) _openWorkout.value = true else _knock.value = knock
        }
    }

    fun answered() {
        _knock.value = null
    }

    init {
        viewModelScope.launch { surfaces.follow() }
        viewModelScope.launch { cloud.follow() }
        // Con el primer gimnasio empieza a mirar si hay avisos; al salir de la cuenta no queda nada de ellos
        viewModelScope.launch { gyms.gyms.map { it.isNotEmpty() }.distinctUntilChanged().collect { if (it) GymWorker.follow(context) } }
        viewModelScope.launch { authRepository.initialSessionStatus.collect { if (it is SessionStatus.NotAuthenticated) gyms.forget() } }
        viewModelScope.launch {
            if (workoutManager.restore() && !cameForElse) _openWorkout.value = true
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

            // Inicio avisa cuando tiene sus datos: quitar antes la de carga deja ver un hueco negro. Pero nadie se queda esperando por ella
            if (_startDestination.value == Screen.Home) delay(LAUNCH_PATIENCE)
            _isLoading.value = false
        }
    }

    fun firstScreenReady() {
        _isLoading.value = false
    }

    /** Supabase tarda un momento en leer la sesión guardada: antes de eso parece que no hay cuenta. */
    private suspend fun awaitSession() {
        authRepository.initialSessionStatus.filter { it !is SessionStatus.Initializing }.first()
    }
}
