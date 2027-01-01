package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.Gear
import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.BlockLayout
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.IslandLayout
import com.schwarckstudio.lionfitness.domain.logic.LiveLook
import com.schwarckstudio.lionfitness.domain.logic.LiveMoment
import com.schwarckstudio.lionfitness.domain.logic.LivePlan
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.domain.logic.YearShown
import com.schwarckstudio.lionfitness.service.LiveDemo
import com.schwarckstudio.lionfitness.ui.components.kit.Tour
import com.schwarckstudio.lionfitness.ui.theme.Accent
import com.schwarckstudio.lionfitness.ui.theme.AccentReach
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.Backdrop
import com.schwarckstudio.lionfitness.ui.theme.BodyFont
import com.schwarckstudio.lionfitness.ui.theme.EdgeStyle
import com.schwarckstudio.lionfitness.ui.theme.FigureDrop
import com.schwarckstudio.lionfitness.ui.theme.TitleFont
import com.schwarckstudio.lionfitness.ui.theme.appearance
import com.schwarckstudio.lionfitness.ui.theme.toHex
import com.schwarckstudio.lionfitness.util.AppLanguage
import com.schwarckstudio.lionfitness.util.Units
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: String = AppLanguage.deviceDefault,
    val units: String = Units.METRIC,
    val appearance: Appearance = Appearance(),
    val keepScreenOn: Boolean = false,
    val haptics: Boolean = true,
    val restSeconds: Int = 90,
    val sounds: Boolean = true,
    val restVibration: Boolean = true,
    val previousFromSameRoutine: Boolean = false,
    val effortAsRir: Boolean = false,
    val isGuest: Boolean = false,
    val profile: UserEntity? = null,
    /** El cuerpo que se eligió dibujar; null es el del perfil. */
    val bodyForm: BodyForm? = null,
    val download: Download? = null,
    /** Lo que hay en su gimnasio. */
    val bar: Double = 20.0,
    val plates: Set<Double> = emptySet(),
    val gear: Set<Gear> = Gear.entries.toSet(),
    /** Cuántos bloques lleva puestos cada pantalla, y cuántas secciones la barra. */
    val blocks: Map<BlockPage, Int> = emptyMap(),
    val sections: Int = 0,
    val inTrash: Int = 0,
    val lastBackup: Long? = null,
    /** A qué hora se recuerda el entreno del día, en minutos; null, apagado. */
    val reminder: Int? = null,
    val restAdapts: Boolean = true,
    val offersWarmup: Boolean = true,
    val bigClock: Boolean = true,
    /** El león al abrir la app. */
    val opening: Boolean = true
)

/** Las imágenes de los ejercicios que faltan por bajar. */
data class Download(val done: Int, val total: Int, val isFinished: Boolean = false)

enum class ThemeMode(val value: String) {
    SYSTEM("system"), LIGHT("light"), DARK("dark");

    companion object {
        fun from(value: String): ThemeMode = entries.find { it.value == value } ?: SYSTEM
    }
}

val LANGUAGES = mapOf("es" to "Español", "en" to "English")
val REST_SECONDS = 30..300

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val authRepository: AuthRepository,
    private val exerciseRepository: ExerciseRepository,
    routines: RoutinesRepository,
    userRepository: UserRepository,
    private val live: LiveDemo
) : ViewModel() {

    private val download = MutableStateFlow<Download?>(null)

    private val state: Flow<SettingsUiState> = combine(settings.themeMode, settings.language, settings.unitSystem) { theme, language, units ->
        SettingsUiState(ThemeMode.from(theme), language, units)
    }.combine(combine(settings.keepScreenOn, settings.hapticFeedback, settings.restTimerDuration, ::Triple)) { state, (screen, haptics, rest) ->
        state.copy(keepScreenOn = screen, haptics = haptics, restSeconds = rest)
    }.combine(combine(settings.soundEffects, settings.previousFromSameRoutine, settings.effortAsRir, ::Triple)) { state, (sounds, previous, rir) ->
        state.copy(sounds = sounds, previousFromSameRoutine = previous, effortAsRir = rir)
    }.combine(settings.appearance) { state, appearance -> state.copy(appearance = appearance) }
        .combine(settings.restVibration) { state, on -> state.copy(restVibration = on) }
        .combine(settings.showsOpening) { state, opening -> state.copy(opening = opening) }
        .combine(settings.bodyForm) { state, form -> state.copy(bodyForm = BodyForm.entries.find { it.name == form }) }
        .combine(combine(settings.barWeight, settings.availablePlates, settings.coachWish, ::Triple)) { state, (bar, plates, wish) -> state.copy(bar = bar, plates = plates, gear = wish.gear) }
        .combine(combine(BlockPage.entries.map { page -> settings.blocks(page).map { page to BlockLayout.read(page, it).size } }) { it.toMap() }) { state, blocks -> state.copy(blocks = blocks) }
        .combine(combine(settings.restAdapts, settings.offersWarmup, settings.bigClock, ::Triple)) { state, (rest, warmup, clock) -> state.copy(restAdapts = rest, offersWarmup = warmup, bigClock = clock) }
        .combine(combine(settings.island, settings.lastBackup, settings.reminder, ::Triple)) { state, (island, backup, reminder) ->
            state.copy(sections = IslandLayout.read(island).size, lastBackup = backup, reminder = reminder)
        }
        .combine(combine(routines.getDeletedRoutines(), routines.getDeletedWeeklyRoutines(), routines.getDeletedPrograms()) { one, two, three -> one.size + two.size + three.size }) { state, count -> state.copy(inTrash = count) }

    val uiState: StateFlow<SettingsUiState> = combine(
        state, userRepository.profile, authRepository.currentUser.map { it == null }, download
    ) { state, profile, isGuest, download ->
        state.copy(profile = profile, isGuest = isGuest, download = download)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun setTheme(mode: ThemeMode) = change { setThemeMode(mode.value) }
    fun setLanguage(language: String) = change { setLanguage(language) }
    fun setUnits(system: String) = change { setUnitSystem(system) }
    fun setTitleFont(font: TitleFont) = change { setTitleFont(font.label) }
    fun setBodyFont(font: BodyFont) = change { setBodyFont(font.label) }
    fun setEdges(style: EdgeStyle) = change { setEdgeStyle(style.name) }
    fun setFigures(drop: FigureDrop) = change { setFigureDrop(drop.name) }
    fun setAccent(accent: Accent) = change { setAccent(accent.name) }
    fun setOwnAccent(color: Color) = change { setOwnAccent(color.toHex()) }
    fun setAccentReach(reach: AccentReach) = change { setAccentReach(reach.name) }
    fun setBackdrop(backdrop: Backdrop) = change { setBackdrop(backdrop.name) }
    fun setBackdropMoves(on: Boolean) = change { setBackdropMoves(on) }
    fun setBackdropTrains(on: Boolean) = change { setBackdropTrains(on) }
    fun setBodyForm(form: BodyForm?) = change { setBodyForm(form?.name) }
    fun setFrost(on: Boolean) = change { setFrost(on) }
    fun setRestAdapts(on: Boolean) = change { setRestAdapts(on) }
    fun setModulesOff(off: Set<Module>) = change { setModulesOff(off) }
    fun setOffersWarmup(on: Boolean) = change { setOffersWarmup(on) }
    fun setBigClock(on: Boolean) = change { setBigClock(on) }

    /** La forma de la notificación en vivo en cada momento, y la que se está probando ahora en la barra. */
    val livePlan: StateFlow<LivePlan> = settings.livePlan.map(LivePlan::read).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LivePlan())
    private val _playing = MutableStateFlow<Pair<LiveMoment, LiveLook>?>(null)
    val playing: StateFlow<Pair<LiveMoment, LiveLook>?> = _playing
    private var demo: Job? = null

    val yearShown: StateFlow<YearShown> = settings.yearShown.map(YearShown::read).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), YearShown.Season)
    fun setYearShown(shown: YearShown) = change { setYearShown(shown.name) }
    fun setLiveLook(moment: LiveMoment, look: LiveLook) = change { setLivePlan(LivePlan.read(livePlan.first()).with(moment, look).saved) }

    fun setForcesChip(on: Boolean) = change { setLivePlan(LivePlan.read(livePlan.first()).copy(forcesChip = on).saved) }

    /** Se prueba junto a lo elegido para el otro momento, que es como se va a ver. Null la para. */
    fun tryLook(trying: Pair<LiveMoment, LiveLook>?) {
        demo?.cancel()
        _playing.value = trying
        demo = trying?.let { (moment, look) ->
            viewModelScope.launch {
                live.play(livePlan.value.with(moment, look), moment)
                _playing.value = null
            }
        }
    }
    fun setLessMotion(on: Boolean) = change { setLessMotion(on) }
    fun setBatterySaver(on: Boolean) = change { setBatterySaver(on) }
    fun setOpening(on: Boolean) = change { setShowsOpening(on) }
    fun setBar(kilos: Double) = change { setBarWeight(kilos) }
    fun setPlates(plates: Set<Double>) = change { setAvailablePlates(plates) }
    fun setGear(gear: Set<Gear>) = change { setCoachWish(coachWish.first().copy(gear = gear)) }
    /** Las guías vuelven a salir al entrar en cada pantalla. */
    fun showToursAgain() = change { forgetHints(*Tour.entries.map { it.key }.toTypedArray()) }
    fun setReminder(minutes: Int?) = change { setReminder(minutes) }
    fun setKeepScreenOn(on: Boolean) = change { setKeepScreenOn(on) }
    fun setHaptics(on: Boolean) = change { setHapticFeedback(on) }
    fun setSounds(on: Boolean) = change { setSoundEffects(on) }
    fun setRestVibration(on: Boolean) = change { setRestVibration(on) }
    fun setPreviousFromSameRoutine(on: Boolean) = change { setPreviousFromSameRoutine(on) }
    fun setEffortAsRir(on: Boolean) = change { setEffortAsRir(on) }
    fun setRest(seconds: Int) = change { setRestTimerDuration(seconds.coerceIn(REST_SECONDS)) }

    private fun change(action: suspend SettingsRepository.() -> Unit) {
        viewModelScope.launch { settings.action() }
    }

    fun downloadImages() {
        if (download.value?.isFinished == false) return
        download.value = Download(0, 0)
        viewModelScope.launch {
            try {
                exerciseRepository.downloadMissingGifs(settings.language.first()) { _, done, total -> download.value = Download(done, total) }
            } finally {
                download.value = download.value?.copy(isFinished = true)
            }
        }
    }
}
