package com.schwarckstudio.lionfitness.ui.screens.training

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.IntervalBlock
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.domain.logic.WorkoutMoment
import com.schwarckstudio.lionfitness.domain.logic.WorkoutMoments
import com.schwarckstudio.lionfitness.domain.logic.WorkoutOrder
import com.schwarckstudio.lionfitness.domain.logic.kind
import com.schwarckstudio.lionfitness.domain.logic.wantsWarmup
import com.schwarckstudio.lionfitness.domain.logic.warmupFor
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.exercises.routineColor
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionHoldToConfirm
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSlideToConfirm
import com.schwarckstudio.lionfitness.ui.components.kit.LionSpinner
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTour
import com.schwarckstudio.lionfitness.ui.components.kit.LocalFrostSource
import com.schwarckstudio.lionfitness.ui.components.kit.LocalPosterSource
import com.schwarckstudio.lionfitness.ui.components.kit.SlideState
import com.schwarckstudio.lionfitness.ui.components.kit.Tour
import com.schwarckstudio.lionfitness.ui.components.kit.TourSpot
import com.schwarckstudio.lionfitness.ui.components.kit.fadeUnder
import com.schwarckstudio.lionfitness.ui.components.kit.frostSource
import com.schwarckstudio.lionfitness.ui.components.kit.lionPagerFling
import com.schwarckstudio.lionfitness.ui.components.kit.position
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.kit.swipeTabs
import com.schwarckstudio.lionfitness.ui.components.kit.tourSpot
import com.schwarckstudio.lionfitness.ui.components.navigation.LightStatusIcons
import com.schwarckstudio.lionfitness.ui.components.workouts.IntervalSheet
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.pack.PackStrip
import com.schwarckstudio.lionfitness.ui.screens.training.components.BigRest
import com.schwarckstudio.lionfitness.ui.screens.training.components.BodyPins
import com.schwarckstudio.lionfitness.ui.screens.training.components.DonePanel
import com.schwarckstudio.lionfitness.ui.screens.training.components.EffortSheet
import com.schwarckstudio.lionfitness.ui.screens.training.components.ExerciseActions
import com.schwarckstudio.lionfitness.ui.screens.training.components.ExerciseTitle
import com.schwarckstudio.lionfitness.ui.screens.training.components.FoldedSet
import com.schwarckstudio.lionfitness.ui.screens.training.components.HistorySheet
import com.schwarckstudio.lionfitness.ui.screens.training.components.IntervalActions
import com.schwarckstudio.lionfitness.ui.screens.training.components.IntervalClock
import com.schwarckstudio.lionfitness.ui.screens.training.components.IntervalPanel
import com.schwarckstudio.lionfitness.ui.screens.training.components.NewRecord
import com.schwarckstudio.lionfitness.ui.screens.training.components.OrderPill
import com.schwarckstudio.lionfitness.ui.screens.training.components.PanelHandle
import com.schwarckstudio.lionfitness.ui.screens.training.components.PlateCalculatorSheet
import com.schwarckstudio.lionfitness.ui.screens.training.components.RecordRoar
import com.schwarckstudio.lionfitness.ui.screens.training.components.RestClock
import com.schwarckstudio.lionfitness.ui.screens.training.components.RestPanel
import com.schwarckstudio.lionfitness.ui.screens.training.components.SetChips
import com.schwarckstudio.lionfitness.ui.screens.training.components.SetPanel
import com.schwarckstudio.lionfitness.ui.screens.training.components.SetReferences
import com.schwarckstudio.lionfitness.ui.screens.training.components.TopFade
import com.schwarckstudio.lionfitness.ui.screens.training.components.TrainingPanel
import com.schwarckstudio.lionfitness.ui.screens.training.components.TrainingPoster
import com.schwarckstudio.lionfitness.ui.screens.training.components.TryLoad
import com.schwarckstudio.lionfitness.ui.screens.training.components.TryWarmup
import com.schwarckstudio.lionfitness.ui.screens.training.components.WatchPill
import com.schwarckstudio.lionfitness.ui.screens.training.components.WholeWorkout
import com.schwarckstudio.lionfitness.ui.screens.training.components.WorkoutActions
import com.schwarckstudio.lionfitness.ui.screens.training.components.WorkoutHeader
import com.schwarckstudio.lionfitness.ui.screens.training.components.rememberLoad
import com.schwarckstudio.lionfitness.ui.screens.training.components.rememberStillness
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.isOn
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Lo que está abierto encima del entrenamiento. */
private sealed interface TrainingSheet {
    data object Finish : TrainingSheet
    data class Effort(val exerciseId: String, val setIndex: Int) : TrainingSheet
    data class Plates(val exerciseId: String, val setIndex: Int) : TrainingSheet
    data class History(val exercise: ActiveWorkoutExercise) : TrainingSheet
    data class Note(val exercise: ActiveWorkoutExercise) : TrainingSheet
    data class Remove(val exercise: ActiveWorkoutExercise) : TrainingSheet
    data class Timing(val exerciseId: String) : TrainingSheet
}

/**
 * El entrenamiento en curso. Sin [routineId] ni [repeatSessionId] empieza uno libre. Si ya hay uno
 * en marcha, se vuelve a él.
 */
@Composable
fun ActiveTrainingScreen(
    routineId: String? = null,
    repeatSessionId: String? = null,
    onNavigateBack: () -> Unit,
    onNavigateToSummary: (String) -> Unit = {},
    /** Por dónde van los que entrenan contigo. */
    pack: @Composable () -> Unit = { PackStrip() },
    watch: @Composable (ActiveWorkoutState, Modifier) -> Unit = { state, modifier -> WatchPill(state, modifier) },
    viewModel: ActiveTrainingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val couldNotStart by viewModel.couldNotStart.collectAsStateWithLifecycle()
    val otherInProgress by viewModel.otherInProgress.collectAsStateWithLifecycle()
    val keepScreenOn by viewModel.keepScreenOn.collectAsStateWithLifecycle()
    val ownColor by viewModel.ownColor.collectAsStateWithLifecycle()
    val help by viewModel.help.collectAsStateWithLifecycle()
    val openSummary by rememberUpdatedState(onNavigateToSummary)
    val navigator = LocalNavigator.current

    LaunchedEffect(routineId, repeatSessionId) { viewModel.start(routineId, repeatSessionId) }

    val closedElsewhere by viewModel.closedElsewhere.collectAsStateWithLifecycle()
    val leave by rememberUpdatedState(onNavigateBack)
    LaunchedEffect(closedElsewhere) { if (closedElsewhere) leave() }

    // Al salir, no antes: así la pantalla no se vacía mientras se abre el resumen
    DisposableEffect(Unit) { onDispose { viewModel.forgetFinishedWorkout() } }

    if (state.isActive) AskForNotifications()

    val view = LocalView.current
    // Mientras corre el reloj de un trabajo por tiempo no se toca el teléfono: que no se apague
    val staysOn = keepScreenOn || state.interval != null
    DisposableEffect(view, staysOn) {
        view.keepScreenOn = staysOn
        onDispose { view.keepScreenOn = false }
    }

    if (otherInProgress) {
        LionConfirmSheet(
            title = stringResource(R.string.train_other_title),
            message = stringResource(R.string.train_other_message, state.routineName),
            confirmText = stringResource(R.string.train_other_replace),
            dismissText = stringResource(R.string.train_other_keep),
            onConfirm = { viewModel.replaceWorkout(routineId, repeatSessionId) },
            onDismissRequest = { navigator.replace(Screen.ActiveTraining) },
            icon = UiIcons.Barbell,
            destructive = true
        )
    }

    when {
        state.isActive || state.isFinished -> CompositionLocalProvider(LocalPosterSource provides remember { HazeState() }, LocalFrostSource provides remember { HazeState() }) {
            TrainingContent(state, ownColor, help, pack, watch, viewModel::onEvent, onNavigateBack, onFinished = { state.sessionId?.let { openSummary(it) } }) { weight, onUse, onClose ->
                val bar by viewModel.barWeight.collectAsStateWithLifecycle()
                val plates by viewModel.availablePlates.collectAsStateWithLifecycle()
                PlateCalculatorSheet(weight, bar, plates, viewModel::setBarWeight, viewModel::setAvailablePlates, onClose, onUse)
            }
        }
        couldNotStart -> CenteredMessage {
            LionEmpty(
                icon = UiIcons.Search,
                title = stringResource(R.string.train_missing_title),
                message = stringResource(R.string.train_missing_message),
                hero = true
            ) { LionButton(stringResource(R.string.train_go_back), onNavigateBack) }
        }
        else -> CenteredMessage { LionSpinner(size = LionSize.Loader) }
    }
}

/**
 * El permiso para la notificación del entrenamiento se pide aquí, donde se entiende para qué es, y no
 * al abrir la app. Si se dice que no, todo funciona igual, solo que sin verla.
 */
@Composable
private fun AskForNotifications() {
    if (Build.VERSION.SDK_INT < 33) return
    val context = LocalContext.current
    var asked by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        val granted = context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (!granted && !asked) {
            asked = true
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Composable
private fun CenteredMessage(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TrainingContent(
    state: ActiveWorkoutState,
    ownColor: String?,
    help: TrainingHelp,
    pack: @Composable () -> Unit, watch: @Composable (ActiveWorkoutState, Modifier) -> Unit,
    onEvent: (ActiveTrainingEvent) -> Unit,
    onNavigateBack: () -> Unit,
    onFinished: () -> Unit,
    platesSheet: @Composable (weight: Double, onUse: (Double) -> Unit, onClose: () -> Unit) -> Unit
) {
    val navigator = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val haptics = rememberLionHaptics()
    // Los ejercicios en los que ya se dijo que no al calentamiento
    var coldOnes by rememberSaveable(stateSaver = listSaver({ it.toList() }, { it.toSet() })) { mutableStateOf(emptySet<String>()) }
    val moments = remember(state.sessionId) { WorkoutMoments() }
    var record by remember { mutableStateOf<NewRecord?>(null) }
    LaunchedEffect(state.sessionId, state.exercises) {
        if (moments.next(state) == WorkoutMoment.Record) state.exercises.flatMap { exercise -> exercise.sets.filter { it.isPersonalRecord }.map { exercise to it } }.maxByOrNull { it.second.completedAt ?: 0 }
            ?.let { (exercise, set) -> record = NewRecord(exercise.exerciseName, set.toLog(exercise.measure)) }
    }
    // El de la serie recién marcada, mientras se deja ver la marca
    var marked by remember { mutableStateOf<String?>(null) }
    var selectedSetId by rememberSaveable { mutableStateOf<String?>(null) }
    // Descansando se puede ir a ver o corregir las series sin que el descanso se pare
    var peeking by rememberSaveable { mutableStateOf(false) }
    // El panel plegado en una pastilla deja ver el cuerpo entero, con cada ejercicio señalado
    var folded by rememberSaveable { mutableStateOf(false) }
    var sheet by remember { mutableStateOf<TrainingSheet?>(null) }
    // Arriba, el cartel con la serie que toca; debajo, todo el entreno
    val pager = rememberPagerState { TrainingPages }
    val goTo = { page: Int -> scope.launch { pager.animateScrollToPage(page) }; Unit }

    val exercises = state.exercises
    val current = remember(exercises, state.openId, marked) { WorkoutOrder.current(exercises, marked ?: state.openId) }
    // Al volver a la pantalla se sigue por lo que toca, no por uno ya hecho que se estaba mirando
    LaunchedEffect(state.sessionId) { if (exercises.find { it.exerciseId == state.openId }?.isCompleted == true) onEvent(ActiveTrainingEvent.OpenExercise(null)) }

    fun open(exercise: ActiveWorkoutExercise) {
        onEvent(ActiveTrainingEvent.OpenExercise(exercise.exerciseId))
        // Con todo hecho no hay serie que toque: sin elegir una, saldría el final en lugar del ejercicio
        selectedSetId = exercise.sets.lastOrNull()?.id.takeIf { state.pendingSets == 0 }
    }

    // Mientras se elige el sustituto de un ejercicio en el catálogo, cuál es
    var replacing by rememberSaveable { mutableStateOf<String?>(null) }
    OnExercisesPicked { ids ->
        val replaced = replacing.also { replacing = null }
        if (replaced != null) {
            onEvent(ActiveTrainingEvent.ReplaceExercise(replaced, ids.first()))
            onEvent(ActiveTrainingEvent.OpenExercise(ids.first()))
            return@OnExercisesPicked
        }
        ids.forEach { onEvent(ActiveTrainingEvent.AddNewExercise(it)) }
        // Con un ejercicio a medias se sigue en él; si no queda nada pendiente, se abre el nuevo
        if (state.pendingSets == 0) onEvent(ActiveTrainingEvent.OpenExercise(ids.first()))
    }

    LaunchedEffect(state.isFinished) {
        if (!state.isFinished) return@LaunchedEffect
        // Se terminó desde la hoja: que dé tiempo a ver que quedó guardado
        if (sheet == TrainingSheet.Finish) delay(SAVED_MILLIS)
        sheet = null
        onFinished()
    }
    LaunchedEffect(state.isRestTimerRunning) { if (!state.isRestTimerRunning) peeking = false }

    val finish = {
        if (state.pendingSets == 0 && state.completedSets > 0) onEvent(ActiveTrainingEvent.FinishWorkout)
        else sheet = TrainingSheet.Finish
    }
    val addExercise = {
        replacing = null
        navigator.navigate(Screen.ExerciseSelection())
    }
    val typing = WindowInsets.isImeVisible
    val isResting = state.isRestTimerRunning && !peeking
    val isDone = exercises.isNotEmpty() && state.pendingSets == 0 && selectedSetId == null && !peeking
    val color = routineColor(ownColor, state.kind)
    val block = remember(exercises, current?.exerciseId) { IntervalBlock.of(exercises, current?.exerciseId) }
    val stage = when {
        exercises.isEmpty() -> TrainingStage.Empty
        // El reloj en marcha manda sobre todo lo demás
        state.interval != null -> TrainingStage.Interval
        isResting -> TrainingStage.Rest
        isDone -> TrainingStage.Done
        else -> TrainingStage.Set
    }

    LightStatusIcons(true)
    var panelHeight by remember { mutableIntStateOf(0) }
    val below = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + LionSpace.x10
    // Lo que flota sobre el cartel y las hojas lo desenfocan a él, no a lo que tengan debajo: así todo es del mismo tono
    val poster = LocalPosterSource.current ?: remember { HazeState() }
    val sheets = LocalFrostSource.current ?: poster
    TrainingPoster(
        current, color, modifier = Modifier.hazeSource(poster).frostSource(sheets), bare = folded && stage == TrainingStage.Set && current?.work?.isEmpty == false, away = { pager.currentPage + pager.currentPageOffsetFraction },
        covered = if (stage == TrainingStage.Set) with(LocalDensity.current) { panelHeight.toDp() } + below else 0.dp,
        filled = when (stage) {
            TrainingStage.Rest -> { { if (state.restTimeTotal > 0) 1f - state.restTimeRemaining / state.restTimeTotal.toFloat() else 1f } }
            TrainingStage.Done -> { { 1f } }
            TrainingStage.Interval -> block?.interval?.at(state.intervalSeconds)?.let { moment -> { if (state.intervalSeconds < 0) 0f else 1f - moment.secondsLeft / moment.phaseSeconds.toFloat() } }
            else -> null
        }
    )
    Column(Modifier.fillMaxSize().imePadding()) {
        WorkoutHeader(
            state = state,
            restLeft = state.restTimeRemaining.takeIf { state.isRestTimerRunning && peeking },
            onBack = onNavigateBack,
            onTogglePause = { onEvent(if (state.isPaused) ActiveTrainingEvent.ResumeWorkout else ActiveTrainingEvent.PauseWorkout) },
            onRest = { peeking = false; selectedSetId = null },
            onFinish = finish
        )
        if (!typing) pack()
        val motion = LionTheme.tokens.motion
        val fade = fadeIn(tween(motion.medium)) togetherWith fadeOut(tween(motion.short))
        val shownSet = current?.let { exercise -> exercise.sets.indexOfFirst { it.id == selectedSetId }.takeIf { it >= 0 } ?: exercise.nextSetIndex }
        val actions = current?.let { exercise ->
            exerciseActions(
                exercise, exercises, help, onEvent, onSheet = { sheet = it }, onSelectSet = { selectedSetId = it.id },
                onPostponed = { selectedSetId = null },
                onReplace = {
                    replacing = exercise.exerciseId
                    navigator.navigate(Screen.ExerciseSelection(replacing = exercise.exerciseId, exclude = exercises.map { it.exerciseId }))
                },
                onToggled = { index ->
                    val set = exercise.sets[index]
                    selectedSetId = null
                    // Cada cosa que se termina se nota distinta en la mano
                    val after = exercises.withSetDone(exercise.exerciseId, index)
                    if (set.isCompleted) haptics.tick() else if (after.all { it.isCompleted }) haptics.workoutDone() else if (after.first { it.exerciseId == exercise.exerciseId }.isCompleted) haptics.exerciseDone() else haptics.setDone()
                    // La que se acaba de hacer trae su propio descanso
                    if (!set.isCompleted) peeking = false
                    // Si lo que sigue es otro ejercicio (se acabó este, o toca el otro de la superserie) se pasa a él, tras dejar ver la marca
                    if (!set.isCompleted) {
                        marked = exercise.exerciseId
                        scope.launch {
                            delay(CHECK_MILLIS)
                            marked = null
                        }
                    }
                }
            )
        }
        val hasAll = current != null && actions != null && !typing
        LionTour(Tour.Train, hasAll && stage == TrainingStage.Set && pager.currentPage == 0 && !folded)
        // En un teléfono bajo, o con la letra grande, mandan el nombre, las series y el reloj: lo demás está deslizando
        val isTall = LocalConfiguration.current.screenHeightDp > RoomForPills * LocalDensity.current.fontScale
        val showsBelow = hasAll && isTall
        VerticalPager(pager, Modifier.fillMaxSize().fadeUnder(TopFade) { pager.position }, userScrollEnabled = hasAll, flingBehavior = lionPagerFling(pager)) { page ->
            if (page == 1 && current != null && actions != null) WholeWorkout(
                state, current, shownSet, color, actions,
                WorkoutActions(
                    onOpen = { open(it) }, onMove = { id, to -> onEvent(ActiveTrainingEvent.MoveExercise(id, to, current.exerciseId)) }, onAdd = addExercise, onUp = { goTo(0) }, onStartRest = { onEvent(ActiveTrainingEvent.StartRest) },
                    onAddRest = { onEvent(ActiveTrainingEvent.AddRestTime(it)) }, onSkipRest = { onEvent(ActiveTrainingEvent.CancelRestTimer) },
                    onRepsLeft = { id, index, rpe -> exercises.find { it.exerciseId == id }?.sets?.getOrNull(index)?.let { onEvent(ActiveTrainingEvent.UpdateSetValues(id, index, it.input.copy(rpe = rpe))) } }, onFinish = finish
                )
            )
            else Column(Modifier.fillMaxSize()) {
                Row(Modifier.padding(horizontal = LionSpace.x14), verticalAlignment = Alignment.CenterVertically) {
                    if (current != null && isTall && !typing && (stage == TrainingStage.Set || stage == TrainingStage.Rest)) OrderPill(
                        exercises, current, color, { open(it); if (state.isRestTimerRunning) peeking = true }, { goTo(1) }, Modifier.weight(1f).padding(vertical = LionSpace.x6).tourSpot(TourSpot.Order)
                    ) else Spacer(Modifier.weight(1f))
                    if (!typing) watch(state, Modifier.padding(start = LionSpace.x8).padding(vertical = LionSpace.x6).tourSpot(TourSpot.Watch))
                }
                    // Arriba cambia lo que se lee; el panel de abajo se queda quieto y solo cambia por dentro
                    // El ejercicio solo cuenta al hacer una serie: si cambia en pleno descanso, el reloj no parpadea
                    AnimatedContent(stage to current?.exerciseId.takeIf { stage == TrainingStage.Set }, Modifier.fillMaxWidth().weight(1f), transitionSpec = { fade using null }, label = "words") { (stage, id) ->
                        val exercise = exercises.find { it.exerciseId == id }
                        when (stage) {
                            TrainingStage.Empty -> PosterWords(stringResource(R.string.train_empty_title), stringResource(R.string.train_empty_message))
                            TrainingStage.Rest -> RestClock(state.restTimeRemaining, { onEvent(ActiveTrainingEvent.AddRestTime(it)) }, Modifier.fillMaxSize().padding(top = LionSpace.x10))
                            TrainingStage.Done -> PosterWords(stringResource(R.string.train_done_title), null)
                            TrainingStage.Interval -> { val run = state.interval; if (block != null && run != null) IntervalClock(block, run, state.intervalSeconds, Modifier.fillMaxSize().padding(top = LionSpace.x10)) }
                            // Con el teclado abierto no hay sitio para más que el panel
                            TrainingStage.Set -> if (exercise != null && actions != null && !typing) Column(Modifier.fillMaxSize()) {
                                val position = exercises.indexOf(exercise)
                                // Plegado, lo que se toca es el cuerpo
                                if (folded && !exercise.work.isEmpty) BodyPins(exercises, exercise, color, { open(it) }, Modifier.fillMaxWidth().weight(1f).padding(horizontal = LionSpace.x14, vertical = LionSpace.x10))
                                else Column(Modifier.fillMaxWidth().weight(1f).swipeTabs(exercises.size, position) { open(exercises[it]) }) {
                                    ExerciseTitle(exercise, Modifier.padding(top = LionSpace.x10), onAll = { goTo(1) }.takeIf { !isTall })
                                    Spacer(Modifier.weight(1f))
                                }
                                SetChips(exercise, shownSet.takeIf { exercise == current }, actions)
                            }
                        }
                    }
                    TrainingPanel(Modifier.align(Alignment.CenterHorizontally).then(if (showsBelow) Modifier else Modifier.navigationBarsPadding()).padding(start = LionSpace.x10, end = LionSpace.x10, bottom = if (showsBelow) 0.dp else LionSpace.x10).widthIn(max = PanelWidth).onSizeChanged { panelHeight = it.height }, behind = poster,
                        handle = if (stage == TrainingStage.Set && shownSet != null) ({ PanelHandle(folded) { folded = it } }) else null
                    ) {
                        AnimatedContent(stage to (folded && stage == TrainingStage.Set && shownSet != null), transitionSpec = { fade using SizeTransform { _, _ -> tween(motion.short, easing = LionEasing) } }, label = "panel") { (stage, isFolded) ->
                            Column(Modifier.fillMaxWidth()) {
                                when (stage) {
                                    TrainingStage.Empty -> LionButton(
                                        stringResource(R.string.train_add_exercise), addExercise, Modifier.fillMaxWidth().height(LionTheme.tokens.button.complete.dp), icon = UiIcons.Plus, tone = LionTheme.colors.Cta
                                    )
                                    TrainingStage.Rest -> RestPanel(
                                        state, color, help.restAdapts,
                                        onEffort = { exerciseId, index, rpe ->
                                            state.exercises.find { it.exerciseId == exerciseId }?.sets?.getOrNull(index)?.let { onEvent(ActiveTrainingEvent.UpdateSetValues(exerciseId, index, it.input.copy(rpe = rpe))) }
                                        },
                                        onSeeSets = { peeking = true }, onSkip = { onEvent(ActiveTrainingEvent.CancelRestTimer) }
                                    )
                                    TrainingStage.Done -> DonePanel(state.completedSets, finish, addExercise, { selectedSetId = current?.sets?.lastOrNull()?.id })
                                    TrainingStage.Interval -> if (block != null) IntervalPanel(block, state.interval, state.intervalSeconds, color, intervalActions(block, onEvent) { sheet = TrainingSheet.Timing(it) })
                                    TrainingStage.Set -> if (current != null && block != null && !block.isDone && block.members.all { it.completedSets == 0 }) IntervalPanel(block, null, 0, color, intervalActions(block, onEvent) { sheet = TrainingSheet.Timing(it) })
                                    else if (current != null && actions != null) {
                                        if (shownSet != null) key(current.exerciseId) { if (isFolded) FoldedSet(current, shownSet, actions) { folded = false } else SetPanelFor(current, shownSet, actions, help.offersWarmup && current.exerciseId !in coldOnes && wantsWarmup(exercises, current)) { coldOnes = coldOnes + current.exerciseId } }
                                        else ExerciseDone(exercises.firstOrNull { !it.isCompleted }) { open(it) }
                                    }
                                }
                            }
                        }
                    }
                if (showsBelow) AllBelow { goTo(1) }
            }
        }
    }

    // Con el teléfono en el banco, el descanso se lee desde lejos. Tocarlo lo quita hasta el siguiente
    var isAway by remember(state.restsFinished, state.completedSets) { mutableStateOf(false) }
    // Antes hay que poder contestar cuántas quedaban: el reloj taparía la pregunta
    var hasSettled by remember(state.completedSets) { mutableStateOf(false) }
    LaunchedEffect(state.completedSets, state.isRestTimerRunning) {
        hasSettled = false
        if (state.isRestTimerRunning) {
            delay(TimeToAnswer)
            hasSettled = true
        }
    }
    val isStill by rememberStillness(help.bigClock && state.isRestTimerRunning && hasSettled && !typing && sheet == null)
    BigRest(isStill && state.isRestTimerRunning && !isAway, state, color) { isAway = true }
    Box(Modifier.fillMaxSize()) { RecordRoar(record) { record = null } }
    TrainingSheets(sheet, state, onEvent, onNavigateBack, platesSheet) { sheet = null }
}

/** En qué momento está el entrenamiento, y con ello qué se enseña. */
private enum class TrainingStage { Empty, Set, Rest, Interval, Done }

/** Lo que se espera antes de mirar si el teléfono está quieto. */
private const val TimeToAnswer = 7_000L

private const val TrainingPages = 2

/** El alto con el que caben, además de la serie, la pastilla de los ejercicios y lo que dice que hay más debajo. */
private const val RoomForPills = 740f

/** Lo que dice que hay más debajo. Se desliza hacia arriba o se toca. */
@Composable
private fun AllBelow(onClick: () -> Unit) {
    val ink = LionTheme.colors.OnDark
    val moves = LocalMotionEnabled.current
    // Se asoma unas veces y se queda quieta: balancearse sin fin obliga a dibujar la pantalla entera todo el entreno
    val sway = remember { Animatable(0f) }
    LaunchedEffect(moves) { if (moves) repeat(SWAYS) { sway.animateTo(1f, tween(SWAY_MILLIS)); sway.animateTo(0f, tween(SWAY_MILLIS)) } }
    Row(
        Modifier.fillMaxWidth().pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide).navigationBarsPadding().height(LionSize.Large), Arrangement.spacedBy(LionSpace.x8, Alignment.CenterHorizontally), Alignment.CenterVertically
    ) {
        Text(stringResource(R.string.train_whole), style = LionType.title.copy(fontWeight = FontWeight.Bold), color = ink)
        Icon(UiIcons.ChevronDown, null, tint = ink, modifier = Modifier.size(LionIcon.Small).graphicsLayer { translationY = sway.value * 4.dp.toPx() })
    }
}

private const val SWAY_MILLIS = 900
private const val SWAYS = 3

/** En una pantalla ancha, el panel no se estira de lado a lado. */
private val PanelWidth = 560.dp

/** Lo que se deja ver una serie recién marcada antes de pasar a otro ejercicio. */
private const val CHECK_MILLIS = 500L

@Composable
private fun PosterWords(title: String, text: String?) {
    Column(Modifier.fillMaxWidth().padding(horizontal = LionSpace.x20, vertical = LionSpace.x12)) {
        Text(title, Modifier.fillMaxWidth(0.75f).semantics { heading() }, LionTheme.colors.OnDark, style = LionType.hero)
        if (text != null) Text(text, Modifier.fillMaxWidth(0.8f).padding(top = LionSpace.x8), LionTheme.colors.OnDark, style = LionType.body.copy(fontWeight = FontWeight.SemiBold))
    }
}

private fun intervalActions(block: IntervalBlock, onEvent: (ActiveTrainingEvent) -> Unit, onChange: (exerciseId: String) -> Unit) = IntervalActions(
    onStart = { onEvent(ActiveTrainingEvent.StartInterval(block.leader.exerciseId)) }, onPause = { onEvent(ActiveTrainingEvent.PauseInterval) }, onLap = { onEvent(ActiveTrainingEvent.LapInterval) },
    onStop = { onEvent(ActiveTrainingEvent.StopInterval) }, onChange = { onChange(block.leader.exerciseId) }, onValues = { id, input -> onEvent(ActiveTrainingEvent.UpdatePendingSets(id, input)) }
)

/** Todo lo que se puede hacer con el ejercicio abierto. [onToggled] llega después de marcar o desmarcar una serie. */
private fun exerciseActions(
    exercise: ActiveWorkoutExercise, exercises: List<ActiveWorkoutExercise>, help: TrainingHelp, onEvent: (ActiveTrainingEvent) -> Unit, onSheet: (TrainingSheet) -> Unit,
    onSelectSet: (ActiveWorkoutSet) -> Unit, onReplace: () -> Unit, onPostponed: () -> Unit, onToggled: (index: Int) -> Unit
): ExerciseActions {
    val id = exercise.exerciseId
    val below = exercises.getOrNull(exercises.indexOf(exercise) + 1)
    val inSuperset = exercise.supersetId != null
    val canWarmUp = exercise.completedSets == 0 && !inSuperset && exercise.measure == Measure.WEIGHT && exercise.sets.none { it.type == SetType.WARMUP }
    // Hasta la primera, no hasta la más pesada: si las series van subiendo, ellas mismas siguen calentando
    val warmup = if (canWarmUp) warmupFor(exercise.sets.firstNotNullOfOrNull { it.weightToLog } ?: 0.0, exercise.equipment, help.bar, help.plates) else emptyList()
    return ExerciseActions(
        onSelectSet = onSelectSet,
        onValuesChange = { index, input -> onEvent(ActiveTrainingEvent.UpdateSetValues(id, index, input)) },
        onTypeChange = { index, type -> onEvent(ActiveTrainingEvent.UpdateSetType(id, index, type)) },
        onToggleSet = { index, mark ->
            onEvent(ActiveTrainingEvent.CompleteSet(id, index, mark, exercise.sets[index].rpe))
            onToggled(index)
        },
        onDeleteSet = { index -> onEvent(ActiveTrainingEvent.RemoveSet(id, index)) },
        onAddSet = { onEvent(ActiveTrainingEvent.AddSet(id)) },
        onEffort = { index -> onSheet(TrainingSheet.Effort(id, index)) },
        onHistory = { onSheet(TrainingSheet.History(exercise)) },
        onUseLoad = { onEvent(ActiveTrainingEvent.UseNextLoad(id)) },
        onForgetLoad = { onEvent(ActiveTrainingEvent.ForgetNextLoad(id)) },
        warmup = warmup,
        onWarmup = { onEvent(ActiveTrainingEvent.AddWarmup(id, warmup)) },
        onPlates = { index -> onSheet(TrainingSheet.Plates(id, index)) },
        onNote = { onSheet(TrainingSheet.Note(exercise)) },
        onReplace = onReplace,
        onPostpone = { onEvent(ActiveTrainingEvent.PostponeExercise(id)); onPostponed() }.takeIf { !exercise.isCompleted && WorkoutOrder.group(exercises, id).last() != exercises.last() },
        onLink = { onEvent(ActiveTrainingEvent.LinkWithNext(id)) }.takeIf { below != null && (!inSuperset || below.supersetId != exercise.supersetId) },
        onUnlink = { onEvent(ActiveTrainingEvent.Unlink(id)) }.takeIf { inSuperset },
        onTiming = { onSheet(TrainingSheet.Timing(id)) }.takeIf { WorkoutOrder.group(exercises, id).all { it.completedSets == 0 } },
        onRemove = { if (exercise.completedSets == 0) onEvent(ActiveTrainingEvent.RemoveExercise(id)) else onSheet(TrainingSheet.Remove(exercise)) }
    )
}

/** La serie [index] con lo que la acompaña: qué peso probar, lo que se anotó del ejercicio y lo de la última vez. */
@Composable
private fun SetPanelFor(exercise: ActiveWorkoutExercise, index: Int, actions: ExerciseActions, offersWarmup: Boolean, onNoWarmup: () -> Unit) {
    val set = exercise.sets[index]
    SetPanel(
        set = set, total = exercise.sets.size, measure = exercise.measure, load = exercise.rememberLoad(), canDelete = exercise.sets.size > 1,
        onValuesChange = { actions.onValuesChange(index, it) }, onTypeChange = { actions.onTypeChange(index, it) }, onToggleCompleted = { actions.onToggleSet(index, it) },
        onDelete = { actions.onDeleteSet(index) }, onHistory = actions.onHistory,
        onPlates = { actions.onPlates(index) }.takeIf { exercise.measure == Measure.WEIGHT && Module.Loading.isOn }
    ) {
        Column(Modifier.padding(start = LionSpace.x4, end = LionSpace.x4, bottom = LionSpace.x10), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            if (exercise.nextLoad != null && exercise.completedSets == 0) TryLoad(
                exercise.nextLoad, actions.onUseLoad.takeIf { exercise.sets.any { it.type != SetType.WARMUP && (it.weightToLog != exercise.nextLoad.kilos || it.repsToLog != exercise.nextLoad.reps) } }, actions.onForgetLoad
            )
            // De una en una: primero con cuánto se va a trabajar y luego cómo llegar a ello
            else if (offersWarmup && Module.Loading.isOn && actions.warmup.isNotEmpty()) TryWarmup(actions.warmup, actions.onWarmup, onNoWarmup)
            SetReferences(set, exercise, { actions.onEffort(index) })
            if (!exercise.note.isNullOrBlank()) Row(
                Modifier.fillMaxWidth().pressable(actions.onNote, scaleDown = LionTheme.tokens.motion.pressWide).padding(vertical = LionSpace.x4), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)
            ) {
                Icon(UiIcons.Note, null, tint = LionTheme.colors.TextSecondary, modifier = Modifier.size(LionIcon.Small))
                Text(exercise.note, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** Este ejercicio ya está hecho y se volvió a él: seguir con lo que falta, o tocar una serie para corregirla. */
@Composable
private fun ExerciseDone(next: ActiveWorkoutExercise?, onOpen: (ActiveWorkoutExercise) -> Unit) {
    Text(stringResource(R.string.train_all_sets_done), Modifier.padding(start = LionSpace.x4, bottom = LionSpace.x12), LionTheme.colors.TextPrimary, style = LionType.title)
    if (next != null) LionButton(
        stringResource(R.string.train_next_exercise, next.exerciseName), { onOpen(next) }, Modifier.fillMaxWidth().height(LionTheme.tokens.button.complete.dp), tone = LionTheme.colors.Cta
    )
}

/** Cómo quedan los ejercicios al marcar una serie, para saber qué sigue antes de que el estado lo diga. */
private fun List<ActiveWorkoutExercise>.withSetDone(exerciseId: String, setIndex: Int) = map { exercise ->
    if (exercise.exerciseId != exerciseId) exercise
    else exercise.copy(sets = exercise.sets.mapIndexed { index, set -> if (index == setIndex) set.copy(isCompleted = true) else set })
}

/** Recoge lo elegido en la pantalla de ejercicios, que se abre encima de esta. */
@Composable
private fun OnExercisesPicked(onPicked: (List<String>) -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val callback by rememberUpdatedState(onPicked)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                NavigationResultManager.consumeResult()?.map { it.id }?.takeIf { it.isNotEmpty() }?.let(callback)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

@Composable
private fun TrainingSheets(
    sheet: TrainingSheet?,
    state: ActiveWorkoutState,
    onEvent: (ActiveTrainingEvent) -> Unit,
    onNavigateBack: () -> Unit,
    platesSheet: @Composable (weight: Double, onUse: (Double) -> Unit, onClose: () -> Unit) -> Unit,
    onClose: () -> Unit
) {
    when (sheet) {
        null -> Unit
        TrainingSheet.Finish -> FinishSheet(
            state = state,
            onFinish = { onEvent(ActiveTrainingEvent.FinishWorkout) },
            onDiscard = { onClose(); onEvent(ActiveTrainingEvent.CancelWorkout); onNavigateBack() },
            onDismiss = onClose
        )
        is TrainingSheet.Effort -> {
            val set = state.exercises.find { it.exerciseId == sheet.exerciseId }?.sets?.getOrNull(sheet.setIndex)
            EffortSheet(
                current = set?.rpe,
                onSelect = { rpe ->
                    set?.let { onEvent(ActiveTrainingEvent.UpdateSetValues(sheet.exerciseId, sheet.setIndex, it.input.copy(rpe = rpe))) }
                    onClose()
                },
                onDismiss = onClose
            )
        }
        is TrainingSheet.Plates -> {
            val set = state.exercises.find { it.exerciseId == sheet.exerciseId }?.sets?.getOrNull(sheet.setIndex)
            platesSheet(set?.weightToLog ?: 0.0, { kilos ->
                set?.let { onEvent(ActiveTrainingEvent.UpdateSetValues(sheet.exerciseId, sheet.setIndex, it.input.copy(weight = kilos))) }
                onClose()
            }, onClose)
        }
        is TrainingSheet.History -> HistorySheet(sheet.exercise.exerciseId, sheet.exercise.exerciseName, sheet.exercise.measure, onClose)
        is TrainingSheet.Timing -> IntervalSheet(IntervalBlock.of(state.exercises, sheet.exerciseId)?.interval, { onEvent(ActiveTrainingEvent.SetInterval(sheet.exerciseId, it)); onClose() }, onClose)
        is TrainingSheet.Note -> NoteSheet(
            exercise = sheet.exercise,
            onSave = { onEvent(ActiveTrainingEvent.UpdateExerciseNote(sheet.exercise.exerciseId, it)); onClose() },
            onDismiss = onClose
        )
        is TrainingSheet.Remove -> LionConfirmSheet(
            title = stringResource(R.string.train_remove_title, sheet.exercise.exerciseName),
            message = stringResource(R.string.train_remove_message),
            confirmText = stringResource(R.string.train_remove_confirm),
            onConfirm = { onEvent(ActiveTrainingEvent.RemoveExercise(sheet.exercise.exerciseId)); onClose() },
            onDismissRequest = onClose,
            icon = UiIcons.Trash,
            destructive = true
        )
    }
}

private const val SAVED_MILLIS = 700L

/** Qué pasa con lo que falta: guardar lo hecho, seguir, o tirar el entrenamiento. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinishSheet(state: ActiveWorkoutState, onFinish: () -> Unit, onDiscard: () -> Unit, onDismiss: () -> Unit) {
    val nothingDone = state.completedSets == 0
    var sent by remember { mutableStateOf(false) }
    val saving = when {
        state.isFinished -> SlideState.Done
        sent -> SlideState.Working
        else -> SlideState.Idle
    }
    val idle = saving == SlideState.Idle
    LionSheet(
        onDismissRequest = onDismiss,
        title = if (nothingDone) stringResource(R.string.train_finish_empty_title)
        else pluralStringResource(R.plurals.train_pending_title, state.pendingSets, state.pendingSets)
    ) {
        Text(
            text = if (nothingDone) stringResource(R.string.train_finish_empty_message)
            else pluralStringResource(R.plurals.train_pending_message, state.completedSets, state.completedSets),
            style = LionType.body,
            color = LionTheme.colors.TextSecondary,
            modifier = Modifier.padding(horizontal = LionSpace.x2)
        )
        Spacer(Modifier.height(LionSpace.x20))
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            if (!nothingDone) LionSlideToConfirm(
                stringResource(R.string.train_slide_finish), { sent = true; onFinish() }, icon = UiIcons.Check,
                state = saving, doneText = stringResource(R.string.train_saved)
            )
            LionButton(
                stringResource(R.string.train_keep_going),
                onDismiss,
                Modifier.fillMaxWidth(),
                style = if (nothingDone) LionButtonStyle.Primary else LionButtonStyle.Secondary,
                enabled = idle
            )
            // Sin series no hay nada que perder; con ellas, no basta un toque
            if (nothingDone) LionButton(stringResource(R.string.train_discard), onDiscard, Modifier.fillMaxWidth(), style = LionButtonStyle.Danger)
            else LionHoldToConfirm(stringResource(R.string.train_hold_discard), onDiscard, enabled = idle)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteSheet(exercise: ActiveWorkoutExercise, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var note by rememberSaveable { mutableStateOf(exercise.note.orEmpty()) }
    LionSheet(onDismissRequest = onDismiss, title = stringResource(R.string.train_note_title), subtitle = exercise.exerciseName) {
        LionTextField(
            value = note,
            onValueChange = { note = it },
            placeholder = stringResource(R.string.train_note_hint),
            singleLine = false,
            minLines = 3
        )
        Spacer(Modifier.height(LionSpace.x12))
        LionButton(stringResource(R.string.train_save), { onSave(note.trim()) }, Modifier.fillMaxWidth())
    }
}
