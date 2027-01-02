package com.schwarckstudio.lionfitness.ui.navigation

import android.text.format.DateFormat
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.MainViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.domain.logic.FRIEND_LINK
import com.schwarckstudio.lionfitness.domain.logic.GYM_LINK
import com.schwarckstudio.lionfitness.domain.logic.IslandLayout
import com.schwarckstudio.lionfitness.domain.logic.Pack
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.minutes
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.service.COMMUNITY_LINK
import com.schwarckstudio.lionfitness.service.Door
import com.schwarckstudio.lionfitness.ui.components.kit.Aura
import com.schwarckstudio.lionfitness.ui.components.kit.BackdropState
import com.schwarckstudio.lionfitness.ui.components.kit.LionAction
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheetHost
import com.schwarckstudio.lionfitness.ui.components.kit.LionToastHost
import com.schwarckstudio.lionfitness.ui.components.kit.LionToasts
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalBackdrop
import com.schwarckstudio.lionfitness.ui.components.kit.LocalFrostSource
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.SwapFrom
import com.schwarckstudio.lionfitness.ui.components.kit.TourHost
import com.schwarckstudio.lionfitness.ui.components.kit.awaitCalm
import com.schwarckstudio.lionfitness.ui.components.kit.backdropReach
import com.schwarckstudio.lionfitness.ui.components.kit.backdropTouch
import com.schwarckstudio.lionfitness.ui.components.kit.frostSource
import com.schwarckstudio.lionfitness.ui.components.kit.lionBackdrop
import com.schwarckstudio.lionfitness.ui.components.kit.menuReveal
import com.schwarckstudio.lionfitness.ui.components.kit.rememberBackdropState
import com.schwarckstudio.lionfitness.ui.components.kit.rememberMenuMotion
import com.schwarckstudio.lionfitness.ui.components.navigation.BarBackdrop
import com.schwarckstudio.lionfitness.ui.components.navigation.CornerMenu
import com.schwarckstudio.lionfitness.ui.components.navigation.Face
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalHasIsland
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalPosterTravel
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalScreen
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState
import com.schwarckstudio.lionfitness.ui.components.navigation.NavigationBars
import com.schwarckstudio.lionfitness.ui.components.navigation.PosterMemory
import com.schwarckstudio.lionfitness.ui.components.navigation.QuickAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarState
import com.schwarckstudio.lionfitness.ui.components.navigation.TrainingActivePill
import com.schwarckstudio.lionfitness.ui.components.navigation.destination
import com.schwarckstudio.lionfitness.ui.components.navigation.faces
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberPosterTravel
import com.schwarckstudio.lionfitness.ui.components.navigation.screen
import com.schwarckstudio.lionfitness.ui.components.nfc.NfcReader
import com.schwarckstudio.lionfitness.ui.components.routines.LocalDoing
import com.schwarckstudio.lionfitness.ui.screens.admin.AdminScreen
import com.schwarckstudio.lionfitness.ui.screens.auth.AuthRouterScreen
import com.schwarckstudio.lionfitness.ui.screens.auth.LoginScreen
import com.schwarckstudio.lionfitness.ui.screens.auth.NewPassword
import com.schwarckstudio.lionfitness.ui.screens.body.BodyMeasurementsScreen
import com.schwarckstudio.lionfitness.ui.screens.challenges.ChallengesScreen
import com.schwarckstudio.lionfitness.ui.screens.coach.CoachScreen
import com.schwarckstudio.lionfitness.ui.screens.coach.RecommendScreen
import com.schwarckstudio.lionfitness.ui.screens.community.CommunityScreen
import com.schwarckstudio.lionfitness.ui.screens.community.FriendInvite
import com.schwarckstudio.lionfitness.ui.screens.community.GymAdminScreen
import com.schwarckstudio.lionfitness.ui.screens.community.GymInvite
import com.schwarckstudio.lionfitness.ui.screens.community.GymScreen
import com.schwarckstudio.lionfitness.ui.screens.compare.CompareScreen
import com.schwarckstudio.lionfitness.ui.screens.exercises.CreateCustomExerciseScreen
import com.schwarckstudio.lionfitness.ui.screens.exercises.ExerciseDetailScreen
import com.schwarckstudio.lionfitness.ui.screens.exercises.ExercisesScreen
import com.schwarckstudio.lionfitness.ui.screens.home.HomeScreen
import com.schwarckstudio.lionfitness.ui.screens.journal.JournalScreen
import com.schwarckstudio.lionfitness.ui.screens.muscles.MusclesScreen
import com.schwarckstudio.lionfitness.ui.screens.news.NewsScreen
import com.schwarckstudio.lionfitness.ui.screens.onboarding.GetStartedScreen
import com.schwarckstudio.lionfitness.ui.screens.onboarding.OnboardingExits
import com.schwarckstudio.lionfitness.ui.screens.onboarding.OnboardingScreen
import com.schwarckstudio.lionfitness.ui.screens.onboarding.WelcomeScreen
import com.schwarckstudio.lionfitness.ui.screens.pack.PackSheet
import com.schwarckstudio.lionfitness.ui.screens.photos.PhotosScreen
import com.schwarckstudio.lionfitness.ui.screens.profile.ProfileScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.ProgramDetailScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.ReadyRoutinesScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutineDetailScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutinesScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.WeeklyRoutineDetailScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.CreateProgramScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.CreateRoutineScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.CreateWeeklyRoutineScreen
import com.schwarckstudio.lionfitness.ui.screens.routines.scanSharedPlan
import com.schwarckstudio.lionfitness.ui.screens.settings.CreditsScreen
import com.schwarckstudio.lionfitness.ui.screens.settings.CustomizeScreen
import com.schwarckstudio.lionfitness.ui.screens.settings.FaultSheet
import com.schwarckstudio.lionfitness.ui.screens.settings.HealthPrivacySheet
import com.schwarckstudio.lionfitness.ui.screens.settings.IslandScreen
import com.schwarckstudio.lionfitness.ui.screens.settings.LicenseScreen
import com.schwarckstudio.lionfitness.ui.screens.settings.SettingsPageScreen
import com.schwarckstudio.lionfitness.ui.screens.settings.SettingsScreen
import com.schwarckstudio.lionfitness.ui.screens.settings.TrashBinScreen
import com.schwarckstudio.lionfitness.ui.screens.share.AiScreen
import com.schwarckstudio.lionfitness.ui.screens.share.ShareScreen
import com.schwarckstudio.lionfitness.ui.screens.sharing.ImportSheet
import com.schwarckstudio.lionfitness.ui.screens.statistics.StatisticsScreen
import com.schwarckstudio.lionfitness.ui.screens.statistics.YearScreen
import com.schwarckstudio.lionfitness.ui.screens.supplements.SubstanceScreen
import com.schwarckstudio.lionfitness.ui.screens.supplements.SupplementsScreen
import com.schwarckstudio.lionfitness.ui.screens.tools.ToolsScreen
import com.schwarckstudio.lionfitness.ui.screens.trainer.TrainerScreen
import com.schwarckstudio.lionfitness.ui.screens.training.ActiveTrainingScreen
import com.schwarckstudio.lionfitness.ui.screens.training.ActiveTrainingViewModel
import com.schwarckstudio.lionfitness.ui.screens.training.summary.WorkoutSummaryScreen
import com.schwarckstudio.lionfitness.ui.screens.workouts.CompareWorkoutsScreen
import com.schwarckstudio.lionfitness.ui.screens.workouts.EditWorkoutScreen
import com.schwarckstudio.lionfitness.ui.screens.workouts.WorkoutDetailsScreen
import com.schwarckstudio.lionfitness.ui.screens.workouts.WorkoutsScreen
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalEdgeColor
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.durationText
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import java.util.Date
import kotlin.math.roundToInt

val LocalNavigator = staticCompositionLocalOf<LionNavigator> { error("No Navigator provided") }

/** Qué pestaña de Rutinas se verá al volver: la de lo que se acaba de crear. */
val LocalPlansTab = staticCompositionLocalOf<(Int) -> Unit> { {} }

/** Lo llama la primera pantalla cuando ya tiene qué enseñar: hasta entonces sigue puesta la de carga. */
val LocalScreenReady = staticCompositionLocalOf<() -> Unit> { {} }

/** La sección a la que pertenece una pantalla con la isla debajo; null si va a pantalla completa. */
private fun Screen.section(island: List<Destination>): Destination? = destination?.takeIf { IslandLayout.hasIsland(island, it) }

/** Las dos caras de la sección a la que pertenece; vacía si no es una de ellas. */
private val Screen.facesOfSection: List<Face> get() = destination?.faces.orEmpty()

/** El color del resplandor de fondo: el de la sección a la que se siente que pertenece cada pantalla. */
private val Screen.aura: Aura
    get() = when (this) {
        Screen.Statistics -> Aura.Statistics
        Screen.Workouts, is Screen.WorkoutDetail, is Screen.EditWorkout, is Screen.CompareWorkouts, is Screen.WorkoutSummary,
        Screen.ActiveTraining, is Screen.ActiveWorkout, is Screen.RepeatWorkout -> Aura.Workouts
        Screen.Routines, is Screen.RoutineDetail, is Screen.WeeklyRoutineDetail, is Screen.ProgramDetail,
        is Screen.CreateRoutine, is Screen.CreateWeeklyRoutine, is Screen.CreateProgram -> Aura.Routines
        Screen.Exercises, is Screen.ExerciseSelection, is Screen.ExerciseDetail, Screen.CreateCustomExercise -> Aura.Exercises
        Screen.Muscles, Screen.BodyMeasurements -> Aura.Body
        Screen.Settings, is Screen.SettingsPage, Screen.Profile, Screen.News, Screen.License, Screen.Credits, Screen.TrashBin, Screen.Island, is Screen.Admin, Screen.Supplements, is Screen.Substance -> Aura.Settings
        is Screen.Customize -> when (page) {
            BlockPage.Home -> Aura.Home
            BlockPage.Progress -> Aura.Statistics
            BlockPage.Muscles, BlockPage.Body -> Aura.Body
        }
        Screen.AiExport, Screen.Trainer, Screen.Challenges, is Screen.Year -> Aura.Statistics
        Screen.Journal, is Screen.Tools, Screen.Coach -> Aura.Workouts
        is Screen.Recommend, is Screen.ReadyRoutines -> Aura.Routines
        is Screen.Compare, is Screen.Photos -> Aura.Body
        is Screen.Share -> when (topic) {
            ShareTopic.Workout -> Aura.Workouts
            ShareTopic.Exercise -> Aura.Exercises
            ShareTopic.Month, ShareTopic.Progress, ShareTopic.Gym -> Aura.Statistics
            ShareTopic.Muscles, ShareTopic.Ranks -> Aura.Body
        }
        else -> Aura.Home
    }

/** Entrenando la pantalla está encendida una hora: ahí el fondo solo se mueve con lo que pasa en el entrenamiento. */
private val Screen.backdropMoves: Boolean
    get() = this != Screen.ActiveTraining && this !is Screen.ActiveWorkout && this !is Screen.RepeatWorkout

private fun stateKey(index: Int, screen: Screen) = "$index:$screen"

/** La app entera: las pantallas, las barras y, por encima, las hojas. */
@Composable
fun LionFitnessNavHost(navigator: LionNavigator = rememberLionNavigator(Screen.Home)) {
    val toasts = remember { LionToasts() }
    CompositionLocalProvider(LocalToasts provides toasts) { LionSheetHost { TourHost { ScreensAndBars(navigator) }; NewPassword() } }
}

/** Las pantallas y las barras que flotan encima de ellas. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun ScreensAndBars(navigator: LionNavigator) {
    val activity = LocalContext.current as ComponentActivity
    val currentScreen = navigator.currentScreen
    val topBarState = remember { TopBarState() }
    val hazeState = remember { HazeState() }
    val frostState = remember { HazeState() }
    val accent = LionTheme.colors.Primary
    var routinesTab by rememberSaveable { mutableIntStateOf(0) }
    var measuring by rememberSaveable { mutableStateOf(false) }
    var scrollingDown by remember { mutableStateOf(false) }
    // Cuánto ha bajado cada pantalla del historial: la barra tapa más si tiene algo debajo
    val scrolled = remember { mutableStateMapOf<String, Float>() }
    val currentKey by rememberUpdatedState(stateKey(navigator.backStack.lastIndex, currentScreen))
    val scrollWatcher = remember { ScrollWatcher({ scrollingDown = it }, { move -> scrolled[currentKey] = move(scrolled[currentKey] ?: 0f) }) }
    val covering by remember { derivedStateOf { (scrolled[currentKey] ?: 0f) > 0f } }

    LaunchedEffect(currentScreen) {
        scrollingDown = false
        if (currentScreen != Screen.BodyMeasurements) measuring = false
    }
    // Lo que cada pantalla del historial recuerda (el desplazamiento, lo abierto) dura lo que ella en él
    val savedScreens = rememberSaveableStateHolder()
    val savedKeys = rememberSaveable { mutableListOf<String>() }
    LaunchedEffect(navigator.backStack.toList()) {
        // Las dos caras de una sección duran lo mismo: están una al lado de la otra
        val alive = navigator.backStack.flatMapIndexed { index, it -> it.facesOfSection.map { face -> face.screen }.ifEmpty { listOf(it) }.map { screen -> stateKey(index, screen) } }
        (savedKeys - alive.toSet()).forEach { savedScreens.removeState(it); scrolled.remove(it) }
        savedKeys.clear()
        savedKeys.addAll(alive)
    }
    val mainViewModel = hiltViewModel<MainViewModel>(activity)
    val island by mainViewModel.island.collectAsStateWithLifecycle()
    val menu by mainViewModel.menu.collectAsStateWithLifecycle()
    BackToHomeThenExit(navigator, activity)
    val openWorkout by mainViewModel.openWorkout.collectAsStateWithLifecycle()
    LaunchedEffect(openWorkout) {
        if (!openWorkout) return@LaunchedEffect
        mainViewModel.workoutOpened()
        if (navigator.currentScreen.lets(Door.Free)) navigator.navigate(Screen.ActiveTraining)
    }
    val closedOnWatch by mainViewModel.closedOnWatch.collectAsStateWithLifecycle()
    LaunchedEffect(closedOnWatch) {
        val closed = closedOnWatch ?: return@LaunchedEffect
        val here = navigator.currentScreen
        // Si se está entrenando, esa pantalla ya va sola a su resumen
        if (here is Screen.ActiveTraining || here is Screen.ActiveWorkout || here is Screen.RepeatWorkout) return@LaunchedEffect mainViewModel.watchClosedSeen()
        mainViewModel.summaryShown()
        // Al abrir la app mucho después ya no viene a cuento: está en el historial
        if (System.currentTimeMillis() - closed.at > FRESH_SUMMARY || !here.lets(Door.Free)) return@LaunchedEffect
        val summary = Screen.WorkoutSummary(closed.sessionId)
        if (here is Screen.WorkoutSummary) navigator.replace(summary) else navigator.navigate(summary)
    }
    val gym by mainViewModel.openGym.collectAsStateWithLifecycle()
    LaunchedEffect(gym) {
        gym?.let { navigator.navigate(Screen.Gym(it)) }
        mainViewModel.openGym(null)
    }
    val knock by mainViewModel.knock.collectAsStateWithLifecycle()
    LaunchedEffect(knock) {
        val asked = knock ?: return@LaunchedEffect
        mainViewModel.answered()
        if (!navigator.currentScreen.lets(asked.door)) return@LaunchedEffect
        val target = when (asked.door) {
            Door.Train -> asked.routineId?.let { Screen.ActiveWorkout(it) }
            Door.Free -> Screen.ActiveTraining
            Door.Routine -> asked.routineId?.let { Screen.RoutineDetail(it) }
            Door.Weight -> { navigator.replaceAll(Screen.BodyMeasurements); measuring = true; null }
            Door.Week -> { navigator.replaceAll(Screen.Workouts); null }
            Door.Progress -> { navigator.replaceAll(Screen.Statistics); null }
            Door.Muscles -> { navigator.replaceAll(Screen.Muscles); null }
        }
        if (target != null && navigator.currentScreen != target) navigator.navigate(target)
    }

    val motion = LionTheme.tokens.motion
    val swap = LionTheme.tokens.swap
    val density = LocalDensity.current
    val from = rememberSwapFrom(navigator.backStack.size, currentScreen)
    // Por dónde va cada sección de dos caras: la píldora sigue al dedo
    val facePagers = remember { mutableStateMapOf<Destination, PagerState>() }
    val backdrop = rememberBackdropState(allowed = currentScreen.backdropMoves) { scrolled[currentKey] ?: 0f }
    LaunchedEffect(backdrop) { mainViewModel.workout.collect { (pulse, moment) -> backdrop.follow(pulse, moment) } }
    val doing by hiltViewModel<ActiveTrainingViewModel>().doing.collectAsStateWithLifecycle()
    val aura by animateColorAsState(currentScreen.aura.color(accent, LocalAppearance.current.backdropReach), tween(motion.long), label = "aura")
    CompositionLocalProvider(
        LocalNavigator provides navigator, LocalTopBarState provides topBarState, LocalFrostSource provides frostState,
        LocalBackdrop provides backdrop, LocalScreenReady provides mainViewModel::firstScreenReady,
        LocalPlansTab provides { routinesTab = it }, LocalDoing provides doing, LocalEdgeColor provides LionTheme.colors.Background
    ) {
        Box(Modifier.fillMaxSize().backdropTouch(backdrop).frostSource(frostState).background(LionTheme.colors.Background)) {
            // El fondo es uno para toda la app: al cambiar de pantalla cambia de tono, pero no se apaga ni vuelve a empezar
            val posters = remember { PosterMemory() }
            SharedTransitionLayout(Modifier.fillMaxSize().hazeSource(hazeState).lionBackdrop(aura, state = backdrop)) { rememberScreenTurn(currentScreen, backdrop).AnimatedContent(
                transitionSpec = {
                    // Lo viejo se va rápido y lo nuevo llega detrás, del lado del que se viene
                    val carried = posters.carries((targetState as? Screen.RoutineDetail)?.routineId, (initialState as? Screen.RoutineDetail)?.routineId)
                    val shift = if (carried) 0 else (motion.screenShift * density.density).roundToInt() * from.x
                    fadeIn(tween(motion.screenEnter, swap.wait, LionEasing)) + slideInHorizontally(tween(motion.screenEnter, swap.wait, LionEasing)) { shift } togetherWith
                        fadeOut(tween(motion.screenExit)) + slideOutHorizontally(tween(motion.screenExit)) { -shift } using null
                },
                modifier = Modifier.fillMaxSize().nestedScroll(scrollWatcher),
                contentKey = { if (it.facesOfSection.isEmpty()) it else it.destination!! }
            ) { screen ->
                val depth = remember { navigator.backStack.lastIndex }
                val travel = rememberPosterTravel(this@SharedTransitionLayout, this@AnimatedContent, posters, depth)
                val single: @Composable (Screen) -> Unit = { one ->
                    savedScreens.SaveableStateProvider(stateKey(depth, one)) {
                        CompositionLocalProvider(LocalScreen provides one, LocalHasIsland provides (one.section(island) != null), LocalPosterTravel provides travel) {
                            Box(Modifier.fillMaxSize()) {
                                when (one) {
                                    Screen.Routines -> RoutinesScreen(routinesTab, { routinesTab = it })
                                    Screen.BodyMeasurements -> BodyMeasurementsScreen(measuring, { measuring = it })
                                    else -> ScreenContent(one, navigator)
                                }
                            }
                        }
                    }
                }
                Box(Modifier.fillMaxSize()) {
                    val faces = screen.facesOfSection
                    if (faces.isEmpty()) single(screen) else {
                        val pager = rememberPagerState(faces.indexOfFirst { it.screen == screen }.coerceAtLeast(0)) { faces.size }
                        SideEffect { screen.destination?.let { facePagers[it] = pager } }
                        // Al irse de la sección ya no manda sobre la pantalla que toque
                        FacePager(pager, faces, screen, { if (navigator.currentScreen.destination == screen.destination) navigator.replace(it) }, single)
                    }
                }
            } }
            BottomBars(navigator, island, menu, quickAction(currentScreen, routinesTab, navigator) { measuring = true }.takeUnless { topBarState.content?.let { it.screen == currentScreen && it.hidesAction } == true }, facePagers[currentScreen.destination], hazeState, scrollingDown)
            TopBar(topBarState, currentScreen, hazeState, covering, Modifier.align(Alignment.TopCenter), from) { screen ->
                facePagers[screen.destination]?.let { pager -> screen.facesOfSection.indexOfFirst { it.screen == screen } - pager.facePosition } ?: 0f
            }
        }
        // Fuera de lo que toma el Frost: así el aviso desenfoca también las barras que tapa
        LionToastHost(LocalToasts.current)
        ImportSheet(mainViewModel.shareImportEvent)
        Stickers(mainViewModel, isTraining = navigator.currentScreen.let { it is Screen.ActiveTraining || it is Screen.ActiveWorkout || it is Screen.RepeatWorkout })
        val healthNote by mainViewModel.healthNote.collectAsStateWithLifecycle()
        if (healthNote) HealthPrivacySheet { mainViewModel.healthNote(false) }
        val fault by mainViewModel.fault.collectAsStateWithLifecycle()
        // A mitad de un entreno no se pregunta: ya se verá al acabar
        fault?.takeIf { navigator.currentScreen == Screen.Home }?.let { FaultSheet(it, mainViewModel::faultSeen) }
        val invite by mainViewModel.invite.collectAsStateWithLifecycle()
        invite?.let { link ->
            val room = Pack.roomOf(link).takeIf { link.startsWith(Pack.LINK) }
            if (room != null) PackSheet({ mainViewModel.invite(null) }, room)
            else if (link.startsWith(FRIEND_LINK)) FriendInvite(link.removePrefix(FRIEND_LINK)) { mainViewModel.invite(null) }
            else if (link.startsWith(COMMUNITY_LINK)) LaunchedEffect(link) { if (navigator.currentScreen != Screen.Community) navigator.navigate(Screen.Community); mainViewModel.invite(null) }
            else if (link.startsWith(GYM_LINK)) GymInvite(link.removePrefix(GYM_LINK), { mainViewModel.invite(null) })
        }
    }
}

/** Las pegatinas de las máquinas. Al entrenar se leen aquí también las que ya traía el gimnasio, que se reconocen por su número. */
@Composable
private fun Stickers(viewModel: MainViewModel, isTraining: Boolean) {
    if (isTraining) NfcReader { viewModel.stickerRead(it.link, it.number) }
    val toasts = LocalToasts.current
    val unknown = stringResource(R.string.sticker_unknown)
    LaunchedEffect(viewModel, unknown) { viewModel.unknownSticker.collect { toasts.show(unknown, LionTone.Warning) } }
    val context = LocalContext.current
    LaunchedEffect(viewModel, context) {
        viewModel.door.collect { visit ->
            val time = DateFormat.getTimeFormat(context).format(Date(visit.leftAt ?: visit.arrivedAt))
            toasts.show(visit.minutes?.let { context.getString(R.string.visit_left, time, durationText(it * 60L)) } ?: context.getString(R.string.visit_arrived, time), LionTone.Success)
        }
    }
    val startWith by viewModel.startWith.collectAsStateWithLifecycle()
    startWith?.let { (_, name) ->
        LionConfirmSheet(
            stringResource(R.string.sticker_start_title, name), stringResource(R.string.sticker_start_note), stringResource(R.string.sticker_start), onConfirm = { viewModel.startWithMachine(true) },
            onDismissRequest = { viewModel.startWithMachine(false) }, icon = UiIcons.Barbell
        )
    }
}

/**
 * El paso de una pantalla a otra. Primero monta la nueva con la vieja quieta delante, y solo cuando los fotogramas vuelven a ir a su paso
 * empieza a moverlas: montarla cuesta, y si corriera el reloj la animación aparecería ya por la mitad. A quien cambia sin esperar a que
 * acabe la anterior no se le hace esperar.
 */
@Composable
private fun rememberScreenTurn(screen: Screen, backdrop: BackdropState): Transition<Screen> {
    val turn = remember { SeekableTransitionState(screen) }
    val most = LionTheme.tokens.motion.screenSettle
    LaunchedEffect(screen) {
        if (turn.currentState == turn.targetState && turn.currentState != screen) {
            turn.seekTo(0f, screen)
            awaitCalm(most)
        }
        if (turn.currentState != screen || turn.targetState != screen) turn.animateTo(screen)
    }
    LaunchedEffect(turn, backdrop) { snapshotFlow { turn.currentState != turn.targetState }.collect { backdrop.isHeld = it } }
    return rememberTransition(turn, label = "screen")
}

/** De qué lado llega la pantalla nueva: se compara cuántas había en el historial al cambiar con las que hay ahora. */
@Composable
private fun rememberSwapFrom(depth: Int, screen: Screen): SwapFrom {
    val last = remember { intArrayOf(depth) }
    return remember(screen) { SwapFrom.forDepth(depth - last[0]).also { last[0] = depth } }
}

/** Desde cualquier raíz se vuelve a Inicio; desde Inicio hay que presionar dos veces para salir. */
@Composable
private fun BackToHomeThenExit(navigator: LionNavigator, activity: ComponentActivity) {
    var lastPress by remember { mutableLongStateOf(0L) }
    val hint = stringResource(R.string.nav_exit_hint)
    val toasts = LocalToasts.current
    BackHandler {
        when {
            navigator.back() -> Unit
            System.currentTimeMillis() - lastPress < 2000 -> activity.finish()
            else -> {
                lastPress = System.currentTimeMillis()
                toasts.show(hint)
            }
        }
    }
}

/** Avisa si se está bajando por una lista (al subir o al detenerse, ya no) y lleva la cuenta de cuánto se ha bajado. */
private class ScrollWatcher(private val onChange: (Boolean) -> Unit, private val onMove: ((Float) -> Float) -> Unit) : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        // Lo que sobra al bajar el dedo es que ya se llegó arriba
        if (available.y > 0f) onMove { 0f } else if (consumed.y != 0f) onMove { (it - consumed.y).coerceAtLeast(0f) }
        if (consumed.y < -3f) onChange(true) else if (consumed.y > 3f) onChange(false)
        return Offset.Zero
    }

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
        onChange(false)
        return Velocity.Zero
    }
}

/** Lee el entreno aquí dentro: el reloj cambia cada segundo y así no se rehace toda la barra. */
@Composable
private fun ActivePill(training: ActiveTrainingViewModel, onClick: () -> Unit) {
    val workout by training.state.collectAsStateWithLifecycle()
    val ownColor by training.ownColor.collectAsStateWithLifecycle()
    TrainingActivePill(workout, ownColor, onClick)
}

/** Las que ponen algo suyo abajo: un botón, un panel o el campo de escribir. */
private val Screen.fillsBottom: Boolean
    get() = when (this) {
        Screen.ActiveTraining, is Screen.ActiveWorkout, is Screen.RepeatWorkout, Screen.Login, Screen.GetStarted, Screen.Onboarding, Screen.WelcomeBack, Screen.AuthRouter, is Screen.WorkoutSummary, is Screen.ExerciseSelection, is Screen.CreateCustomExercise, is Screen.EditWorkout, Screen.Trainer, Screen.AiExport, is Screen.Share, is Screen.Recommend, is Screen.WorkoutDetail, is Screen.RoutineDetail, is Screen.WeeklyRoutineDetail, is Screen.ProgramDetail,
        is Screen.CreateRoutine, is Screen.CreateWeeklyRoutine, is Screen.CreateProgram, is Screen.Year -> true
        else -> false
    }

/** La isla de navegación y, encima, lo que cambia con la sección: acción principal, entreno en marcha y píldora. */
@Composable
private fun BottomBars(navigator: LionNavigator, items: List<Destination>, menuItems: List<Destination>, action: QuickAction?, facePager: PagerState?, hazeState: HazeState, scrollingDown: Boolean) {
    val screen = navigator.currentScreen
    val section = screen.section(items)
    var menuOpen by remember { mutableStateOf(false) }
    LaunchedEffect(screen) { menuOpen = false }
    BackHandler(menuOpen) { menuOpen = false }

    val training = hiltViewModel<ActiveTrainingViewModel>()
    val isTraining by training.isActive.collectAsStateWithLifecycle()
    val island = LionTheme.tokens.island
    val fade = LionTheme.tokens.bottomFade
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(section != null && fade.enabled, Modifier.align(Alignment.BottomCenter), enter = fadeIn(), exit = fadeOut()) {
            BarBackdrop(hazeState, bottomInset + (island.bottom + island.height + fade.overhang).dp, fade.material, atBottom = true)
        }
        // Donde no hay isla, lo que se desplaza tampoco se corta en seco contra el borde del teléfono
        AnimatedVisibility(section == null && fade.enabled && !screen.fillsBottom, Modifier.align(Alignment.BottomCenter), enter = fadeIn(), exit = fadeOut()) {
            BarBackdrop(hazeState, bottomInset + (island.clearance + fade.overhang).dp, fade.material, atBottom = true)
        }
        if (menuOpen) {
            Box(Modifier.fillMaxSize().clickable(remember { MutableInteractionSource() }, indication = null) { menuOpen = false })
        }
        val faces = section?.faces.orEmpty()
        NavigationBars(
            items = items,
            current = section,
            isMenuOpen = menuOpen,
            onNavigate = {
                menuOpen = false
                if (it != section) navigator.replaceAll(it.screen)
            },
            onMenuClick = { menuOpen = !menuOpen },
            hazeState = hazeState,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = island.side.dp).padding(bottom = island.bottom.dp),
            face = faces.indexOfFirst { it.screen == screen }.coerceAtLeast(0),
            onFace = { navigator.replace(faces[it].screen) },
            facePosition = facePager?.let { { it.facePosition } },
            action = action,
            workout = if (isTraining) { { ActivePill(training) { navigator.navigate(Screen.ActiveTraining) } } } else null,
            compact = scrollingDown
        )
        // Nace del botón que lo abre, en la esquina de la isla
        val menu = rememberMenuMotion(menuOpen)
        if (menu.isPresent) Box(
            Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(end = island.side.dp, bottom = (island.bottom + island.height + island.rowGap).dp)
                .menuReveal(menu, LionTheme.tokens.menu.radius.dp) { TransformOrigin(1f, 1f) }
        ) {
            CornerMenu(menuItems, hazeState, {
                menuOpen = false
                if (IslandLayout.hasIsland(items, it)) navigator.replaceAll(it.screen) else navigator.navigate(it.screen)
            })
        }
    }
}

/** Lo que más se hace en la pantalla; el resto de pantallas no tiene. */
@Composable
private fun quickAction(screen: Screen, routinesTab: Int, navigator: LionNavigator, onMeasure: () -> Unit): QuickAction? = when (screen) {
    Screen.BodyMeasurements -> QuickAction(stringResource(R.string.body_log), UiIcons.Plus, onClick = onMeasure)
    Screen.Workouts -> QuickAction(stringResource(R.string.quick_train), UiIcons.Play) { navigator.navigate(Screen.ActiveTraining) }
    Screen.Routines -> QuickAction(stringResource(if (routinesTab == 0) R.string.quick_new_feminine else R.string.quick_new), UiIcons.Plus, stringResource(R.string.quick_create), createActions(navigator))
    else -> null
}

/** Todo lo que se puede crear, cada cosa de su color. */
@Composable
private fun createActions(navigator: LionNavigator): List<LionAction> {
    val scan = scanSharedPlan()
    return with(LionTheme.colors) {
        listOf(
            LionAction(stringResource(R.string.quick_a_routine), UiIcons.Scale, stringResource(R.string.quick_a_routine_note), RoutinePush) { navigator.navigate(Screen.CreateRoutine()) },
            LionAction(stringResource(R.string.create_made), UiIcons.Bolt, stringResource(R.string.quick_made_note), RoutinePull) { navigator.navigate(Screen.Recommend()) },
            LionAction(stringResource(R.string.quick_a_plan), UiIcons.Week, stringResource(R.string.quick_a_plan_note), RoutineCore) { navigator.navigate(Screen.CreateWeeklyRoutine()) },
            LionAction(stringResource(R.string.quick_a_program), UiIcons.Target, stringResource(R.string.quick_a_program_note), RoutineLegs) { navigator.navigate(Screen.CreateProgram()) },
            LionAction(stringResource(R.string.quick_scan), UiIcons.Scan, stringResource(R.string.quick_scan_note), RoutineOther, onClick = scan)
        )
    }
}

/** El editor que corresponde a cada pestaña de Rutinas. */
fun newPlanScreen(routinesTab: Int): Screen = when (routinesTab) {
    0 -> Screen.CreateRoutine()
    1 -> Screen.CreateWeeklyRoutine()
    else -> Screen.CreateProgram()
}

/** Hasta cuándo se enseña al abrir la app el resumen de un entreno que se terminó en el reloj. */
private const val FRESH_SUMMARY = 15 * 60_000L

@Composable
private fun ScreenContent(screen: Screen, navigator: LionNavigator) {
    val back: () -> Unit = { navigator.back() }
    val toSummary: (String) -> Unit = { navigator.replace(Screen.WorkoutSummary(it)) }
    when (screen) {
        Screen.GetStarted -> GetStartedScreen(
            onStart = { navigator.replaceAll(Screen.Onboarding) }, onAccount = { navigator.replaceAll(Screen.Login) }, onRestored = { navigator.replaceAll(Screen.Home) }
        )
        // Quien entró desde Comunidad o Ajustes vuelve allí; quien empieza por aquí, a la bienvenida
        Screen.Login -> LoginScreen(onDone = { navigator.replace(Screen.AuthRouter) })
        Screen.AuthRouter -> AuthRouterScreen(
            onOnboarding = { navigator.replaceAll(Screen.Onboarding) },
            onWelcome = { if (!navigator.back()) navigator.replaceAll(Screen.WelcomeBack) },
            onLogin = { navigator.replaceAll(Screen.Login) }
        )
        Screen.Onboarding -> {
            fun homeThen(next: Screen) {
                navigator.replaceAll(Screen.Home)
                navigator.navigate(next)
            }
            OnboardingScreen(OnboardingExits(
                onLeave = back.takeIf { navigator.backStack.size > 1 }, onHome = { navigator.replaceAll(Screen.Home) }, onTrain = { homeThen(Screen.ActiveWorkout(it)) }, onEditWeek = { homeThen(Screen.CreateWeeklyRoutine(it)) }, onCreate = { homeThen(Screen.CreateRoutine()) }
            ))
        }
        Screen.WelcomeBack -> WelcomeScreen(onContinue = { navigator.replaceAll(Screen.Home) })

        Screen.Home -> HomeScreen()
        Screen.Statistics -> StatisticsScreen()
        Screen.Workouts -> WorkoutsScreen()
        Screen.Muscles -> MusclesScreen()

        Screen.Profile -> ProfileScreen()
        Screen.Community -> CommunityScreen()
        is Screen.Gym -> GymScreen(screen.gymId)
        is Screen.GymAdmin -> GymAdminScreen(screen.gymId)
        Screen.News -> NewsScreen()
        is Screen.Year -> YearScreen(screen.year)
        Screen.Settings -> SettingsScreen()
        is Screen.SettingsPage -> SettingsPageScreen(screen.section)
        Screen.License -> LicenseScreen()
        Screen.Credits -> CreditsScreen()
        Screen.TrashBin -> TrashBinScreen()
        Screen.Island -> IslandScreen()
        is Screen.Customize -> CustomizeScreen(screen.page)
        is Screen.Share -> ShareScreen(screen.topic, screen.id)
        Screen.AiExport -> AiScreen()
        Screen.Trainer -> TrainerScreen()
        Screen.Challenges -> ChallengesScreen()
        Screen.Journal -> JournalScreen()
        is Screen.Compare -> CompareScreen(screen.first, screen.second)
        is Screen.Photos -> PhotosScreen(screen.muscle)
        is Screen.Tools -> ToolsScreen(screen.tool, screen.exerciseId)
        Screen.Coach -> CoachScreen()
        is Screen.Recommend -> RecommendScreen(screen.muscle)
        is Screen.ReadyRoutines -> ReadyRoutinesScreen(screen.open)
        is Screen.Admin -> AdminScreen(screen.page)
        Screen.Supplements -> SupplementsScreen()
        is Screen.Substance -> SubstanceScreen(screen.id)

        Screen.Exercises -> ExercisesScreen()
        is Screen.ExerciseSelection -> ExercisesScreen(isSelectionMode = true, replacing = screen.replacing, exclude = screen.exclude)
        is Screen.ExerciseDetail -> ExerciseDetailScreen(screen.exerciseId)
        Screen.CreateCustomExercise -> CreateCustomExerciseScreen()

        is Screen.RoutineDetail -> RoutineDetailScreen(screen.routineId)
        is Screen.WeeklyRoutineDetail -> WeeklyRoutineDetailScreen(screen.weeklyRoutineId)
        is Screen.ProgramDetail -> ProgramDetailScreen(screen.programId, screen.ask)
        is Screen.CreateRoutine -> CreateRoutineScreen(screen.routineId, screen.isEditMode, screen.preloadedExerciseIds)
        is Screen.CreateWeeklyRoutine -> CreateWeeklyRoutineScreen(screen.weeklyRoutineId, screen.isEditMode)
        is Screen.CreateProgram -> CreateProgramScreen(screen.programId, screen.isEditMode, onBack = back)

        Screen.ActiveTraining -> ActiveTrainingScreen(onNavigateBack = back, onNavigateToSummary = toSummary)
        is Screen.ActiveWorkout -> ActiveTrainingScreen(routineId = screen.routineId, onNavigateBack = back, onNavigateToSummary = toSummary)
        is Screen.RepeatWorkout -> ActiveTrainingScreen(repeatSessionId = screen.sessionId, onNavigateBack = back, onNavigateToSummary = toSummary)
        is Screen.WorkoutSummary -> WorkoutSummaryScreen(workoutId = screen.workoutId, onNavigateHome = { navigator.replaceAll(Screen.Home) })
        is Screen.WorkoutDetail -> WorkoutDetailsScreen(screen.workoutId)
        is Screen.EditWorkout -> EditWorkoutScreen(screen.workoutId)
        is Screen.CompareWorkouts -> CompareWorkoutsScreen(screen.first, screen.second)
        // Las dibuja quien guarda su estado, o no tienen pantalla propia
        Screen.Routines, Screen.BodyMeasurements, Screen.ImportRoutine -> Unit
    }
}
