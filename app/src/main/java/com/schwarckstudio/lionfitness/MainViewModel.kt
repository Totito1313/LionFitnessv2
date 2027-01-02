package com.schwarckstudio.lionfitness

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.FaultStore
import com.schwarckstudio.lionfitness.data.health.HealthSync
import com.schwarckstudio.lionfitness.data.local.dao.GymVisitDao
import com.schwarckstudio.lionfitness.data.local.entity.GymVisitEntity
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.repository.CloudRepository
import com.schwarckstudio.lionfitness.data.repository.CommunityException
import com.schwarckstudio.lionfitness.data.repository.CommunityRepository
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.GymException
import com.schwarckstudio.lionfitness.data.repository.GymRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.DOOR_LINK
import com.schwarckstudio.lionfitness.domain.logic.IslandLayout
import com.schwarckstudio.lionfitness.domain.logic.MenuLayout
import com.schwarckstudio.lionfitness.domain.logic.Opening
import com.schwarckstudio.lionfitness.domain.logic.StickerStep
import com.schwarckstudio.lionfitness.domain.logic.WorkoutMoment
import com.schwarckstudio.lionfitness.domain.logic.WorkoutMoments
import com.schwarckstudio.lionfitness.domain.logic.WorkoutPulse
import com.schwarckstudio.lionfitness.domain.logic.exerciseOf
import com.schwarckstudio.lionfitness.domain.logic.openingFor
import com.schwarckstudio.lionfitness.domain.logic.pulse
import com.schwarckstudio.lionfitness.domain.logic.stickerStep
import com.schwarckstudio.lionfitness.domain.logic.throughTheDoor
import com.schwarckstudio.lionfitness.domain.logic.without
import com.schwarckstudio.lionfitness.domain.manager.ChallengeTeller
import com.schwarckstudio.lionfitness.domain.manager.WearableManager
import com.schwarckstudio.lionfitness.domain.usecase.StartRoutineUseCase
import com.schwarckstudio.lionfitness.service.CommunityWorker
import com.schwarckstudio.lionfitness.service.GymWorker
import com.schwarckstudio.lionfitness.service.Knock
import com.schwarckstudio.lionfitness.service.LiveLink
import com.schwarckstudio.lionfitness.service.PhoneSurfaces
import com.schwarckstudio.lionfitness.service.SupplementReminder
import com.schwarckstudio.lionfitness.service.TrainingReminder
import com.schwarckstudio.lionfitness.service.WatchCompanion
import com.schwarckstudio.lionfitness.service.WatchInbox
import com.schwarckstudio.lionfitness.service.WatchSync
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
import kotlinx.coroutines.flow.drop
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
import kotlinx.coroutines.withTimeoutOrNull

/** Lo que se espera a Inicio, como mucho, antes de enseñarlo como esté. */
private const val LAUNCH_PATIENCE = 1_200L

/** Lo que se espera a saber si hay una sesión. Leerla del teléfono son milésimas. */
private const val SESSION_PATIENCE = 1_000L

/** Lo que tarda un entreno en estar guardado, de sobra. */
private const val SAVED_BY = 2_000L

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val authRepository: com.schwarckstudio.lionfitness.data.repository.AuthRepository,
    private val workoutManager: com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager,
    private val catalog: com.schwarckstudio.lionfitness.data.local.BundledCatalog,
    private val routines: RoutinesRepository,
    private val reminder: TrainingReminder,
    private val supplements: SupplementReminder,
    private val surfaces: PhoneSurfaces,
    private val wearable: WearableManager,
    private val watch: WatchSync,
    private val companion: WatchCompanion,
    private val inbox: WatchInbox,
    private val live: LiveLink,
    private val cloud: CloudRepository,
    private val gyms: GymRepository,
    private val community: CommunityRepository,
    private val health: HealthSync,
    private val exercises: ExerciseRepository,
    private val visits: GymVisitDao,
    private val startRoutine: StartRoutineUseCase,
    private val faults: FaultStore,
    private val challenges: ChallengeTeller,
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
    val island = combine(settingsRepository.island, settingsRepository.modulesOff) { island, off -> IslandLayout.read(island).without(off) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, IslandLayout.default)

    /** Lo que lleva su menú, sin lo que ya va en la isla. */
    val menu = combine(settingsRepository.menu, settingsRepository.island, settingsRepository.modulesOff) { menu, island, off -> MenuLayout.read(menu, IslandLayout.read(island)).shown.without(off) }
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

    private val _startWith = MutableStateFlow<Pair<String, String>?>(null)
    /** El ejercicio de una máquina a la que se acercó el teléfono sin estar entrenando, y su nombre: se pregunta antes de empezar. */
    val startWith = _startWith.asStateFlow()

    /** Se acercó el teléfono a una etiqueta: [link] es lo que trae y [tag], su número. */
    fun stickerRead(link: String?, tag: String? = null) {
        viewModelScope.launch {
            val known = settingsRepository.stickers.first()[tag]
            if (link == DOOR_LINK || known == DOOR_LINK) return@launch throughTheDoor()
            val id = exerciseOf(link) ?: known ?: return@launch _unknownSticker.send(Unit)
            val exercise = exercises.getExerciseById(id).first() ?: return@launch _unknownSticker.send(Unit)
            workoutManager.restore()
            when (stickerStep(workoutManager.state.value, id)) {
                StickerStep.Ask -> _startWith.value = id to exercise.name
                StickerStep.Open -> goTo(id)
                StickerStep.Add -> {
                    workoutManager.addExercise(id)
                    goTo(id)
                }
            }
        }
    }

    private suspend fun throughTheDoor() {
        val visit = visits.getAll().first().throughTheDoor(System.currentTimeMillis())
        visits.save(visit)
        _door.send(visit)
    }

    private val _door = Channel<GymVisitEntity>(Channel.CONFLATED)
    /** Se acercó el teléfono a la pegatina de la puerta: lo que quedó apuntado. */
    val door = _door.receiveAsFlow()

    private val _unknownSticker = Channel<Unit>(Channel.CONFLATED)
    /** Una etiqueta que no es de ningún ejercicio. */
    val unknownSticker = _unknownSticker.receiveAsFlow()

    private fun goTo(exerciseId: String) {
        workoutManager.openExercise(exerciseId)
        _openWorkout.value = true
    }

    /** Empieza un entreno libre con el ejercicio de la máquina. Sin [yes], se queda como estaba. */
    fun startWithMachine(yes: Boolean) {
        val (id, _) = _startWith.value ?: return
        _startWith.value = null
        if (yes) viewModelScope.launch {
            startRoutine(null)
            workoutManager.addExercise(id)
            goTo(id)
        }
    }

    private val _fault = MutableStateFlow<String?>(null)
    /** El informe de la última vez que la app se cerró sola, para ofrecer enviarlo. */
    val fault = _fault.asStateFlow()

    fun faultSeen() {
        faults.seen()
        _fault.value = null
    }

    private val _healthNote = MutableStateFlow(false)
    /** Android pide explicar para qué son los permisos de salud. */
    val healthNote = _healthNote.asStateFlow()

    fun healthNote(show: Boolean) {
        _healthNote.value = show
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
        // Fuera de la app Android no deja leer nada de salud: se cruza al abrirla
        viewModelScope.launch { health.sync() }
        viewModelScope.launch { if (gyms.gyms.first().isNotEmpty()) GymWorker.look(context) }
        viewModelScope.launch { if (community.state.first().me != null) CommunityWorker.look(context) }
    }

    /** Un entreno que se acaba de terminar en el reloj: su resumen se enseña aquí también, se esté donde se esté. */
    val closedOnWatch = live.closed

    /** Ya se está viendo, o ya no viene a cuento. El entreno terminado se suelta para que el siguiente empiece de cero. */
    fun summaryShown() {
        live.closedSeen()
        if (workoutManager.state.value.isFinished) workoutManager.cancelWorkout()
    }

    fun watchClosedSeen() = live.closedSeen()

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
        wearable.look()
        viewModelScope.launch { watch.follow() }
        viewModelScope.launch { companion.catchUp() }
        live.start()
        viewModelScope.launch { inbox.catchUp() }
        viewModelScope.launch { _fault.value = faults.unseen() }
        viewModelScope.launch { cloud.follow() }
        // Con el primer gimnasio empieza a mirar si hay avisos; al salir de la cuenta no queda nada de ellos
        viewModelScope.launch { gyms.gyms.map { it.isNotEmpty() }.distinctUntilChanged().collect { if (it) GymWorker.follow(context) } }
        // Al acabar un entreno, los retos con otros se ponen al día
        viewModelScope.launch {
            workoutManager.state.map { it.isActive }.distinctUntilChanged().drop(1).filter { !it }.collect {
                delay(SAVED_BY)
                try { challenges.tell() } catch (e: CommunityException) { Log.i("Community", "Reto sin contar: ${e.problem}") }
            }
        }
        viewModelScope.launch { community.state.map { it.me != null && it.alerts }.distinctUntilChanged().collect { if (it) CommunityWorker.follow(context) } }
        viewModelScope.launch {
            authRepository.initialSessionStatus.collect { status ->
                if (status is SessionStatus.NotAuthenticated) {
                    gyms.forget()
                    community.forget()
                }
                else if (status is SessionStatus.Authenticated) try { gyms.refresh() } catch (e: GymException) { Log.i("Gyms", "Sin poner al día: ${e.problem}") }
            }
        }
        viewModelScope.launch {
            if (workoutManager.restore() && !cameForElse) _openWorkout.value = true
        }
        viewModelScope.launch { settingsRepository.reminder.collect { reminder.schedule() } }
        viewModelScope.launch { supplements.schedule() }
        // Los ejercicios que vienen con la app, en su idioma; si ya están puestos no toca nada
        viewModelScope.launch {
            settingsRepository.language.distinctUntilChanged().collect { catalog.install(it) }
        }
        viewModelScope.launch {
            val isFirstRun = settingsRepository.isFirstRun.first()
            
            if (isFirstRun) {
                _startDestination.value = Screen.GetStarted
            } else {
                // Sin saberlo a tiempo es que hay una sesión que renovar y no hay internet: se entra, y ya se renovará
                val isKnown = withTimeoutOrNull(SESSION_PATIENCE) { awaitSession() } != null
                _startDestination.value = if (!isKnown || authRepository.getCurrentUser() != null || settingsRepository.isGuest.first()) Screen.Home else Screen.Login
            }

            // Inicio avisa cuando tiene sus datos: quitar antes la de carga deja ver un hueco negro. Pero nadie se queda esperando por ella
            if (_startDestination.value == Screen.Home) delay(LAUNCH_PATIENCE)
            _isLoading.value = false
        }
    }

    fun firstScreenReady() {
        _isLoading.value = false
    }

    /** Supabase tarda un momento en leer la sesión guardada: antes de eso parece que no hay cuenta. Si además caducó, la renueva antes de decir nada, y con señal pero sin internet eso son veinte segundos. */
    private suspend fun awaitSession() {
        authRepository.initialSessionStatus.filter { it !is SessionStatus.Initializing }.first()
    }
}
