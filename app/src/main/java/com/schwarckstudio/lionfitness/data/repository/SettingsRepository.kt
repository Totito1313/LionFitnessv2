package com.schwarckstudio.lionfitness.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.schwarckstudio.lionfitness.data.health.HealthMark
import com.schwarckstudio.lionfitness.domain.calculators.PlateCalculator
import com.schwarckstudio.lionfitness.domain.logic.AiSetup
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.Care
import com.schwarckstudio.lionfitness.domain.logic.CloudPlan
import com.schwarckstudio.lionfitness.domain.logic.CoachRules
import com.schwarckstudio.lionfitness.domain.logic.CoachWish
import com.schwarckstudio.lionfitness.domain.logic.ExerciseGoal
import com.schwarckstudio.lionfitness.domain.logic.Experience
import com.schwarckstudio.lionfitness.domain.logic.HealthPart
import com.schwarckstudio.lionfitness.domain.logic.HeatBy
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.model.GymShare
import com.schwarckstudio.lionfitness.util.AppLanguage
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.watch.WatchJson
import com.schwarckstudio.lionfitness.watch.WatchLooks
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

interface SettingsRepository {
    val language: Flow<String> // "es" or "en"
    /** Kilos y centímetros, o libras y pulgadas: ver [Units]. */
    val unitSystem: Flow<String>
    val themeMode: Flow<String> // "system", "light", "dark"
    val keepScreenOn: Flow<Boolean>
    val notificationsEnabled: Flow<Boolean>
    val soundEffects: Flow<Boolean>
    val hapticFeedback: Flow<Boolean>
    val restVibration: Flow<Boolean>
    val titleFont: Flow<String> // "Anton" or "Bebas Neue"
    val bodyFont: Flow<String> // "Phone" or "Quicksand"
    val isFirstRun: Flow<Boolean>

    /** Ya se vio entera la apertura con el león: desde entonces basta la corta. */
    val openingSeen: Flow<Boolean>

    /** Se eligió usar la app sin cuenta: todo queda en el teléfono. */
    val isGuest: Flow<Boolean>
    val restTimerDuration: Flow<Int> // Default: 90 seconds
    /** Lo de "la última vez" sale de la misma rutina, si ya se hizo; si no, de cualquier entrenamiento. */
    val previousFromSameRoutine: Flow<Boolean>
    /** El esfuerzo se muestra como repeticiones en reserva (RIR) en vez de RPE. Se guarda siempre en RPE. */
    val effortAsRir: Flow<Boolean>
    /** Si alguna vez se ha visto un reloj con la app. */
    val hasWatch: Flow<Boolean>
    /** A dónde se quiere llegar en cada ejercicio, por su id. */
    val exerciseGoals: Flow<Map<String, ExerciseGoal>>
    suspend fun setExerciseGoal(exerciseId: String, goal: ExerciseGoal?)
    /** Los ajustes del reloj, los mismos en los dos aparatos. */
    val watchLooks: Flow<WatchLooks>
    suspend fun setWatchLooks(looks: WatchLooks)
    /** Lo que hay en el gimnasio de cada quien, para la calculadora de discos. */
    val barWeight: Flow<Double>
    val availablePlates: Flow<Set<Double>>
    /** Cómo se ve la app: el nombre del acento y del fondo (null, los de fábrica), y si el fondo se mueve y hay Frost. */
    val accent: Flow<String?>
    /** Un acento propio, en hexadecimal (null, uno de los de la lista), y hasta dónde llega (null, lo de fábrica). */
    val ownAccent: Flow<String?>
    val accentReach: Flow<String?>
    val backdrop: Flow<String?>
    val backdropMoves: Flow<Boolean>
    /** Si el fondo acompaña al entrenamiento: las series, el descanso y los récords. */
    val backdropTrains: Flow<Boolean>
    val frost: Flow<Boolean>
    /** Sin rebotes ni olas, aunque el teléfono sí tenga animaciones. */
    val lessMotion: Flow<Boolean>
    suspend fun setLessMotion(enabled: Boolean)

    /** Ahorro de batería: todo el fondo en negro. */
    val batterySaver: Flow<Boolean>
    suspend fun setBatterySaver(enabled: Boolean)
    /** El león que ruge al abrir la app desde su ícono. */
    val showsOpening: Flow<Boolean>
    suspend fun setShowsOpening(enabled: Boolean)
    /** El descanso se alarga o se acorta según lo que costó la serie. */
    val restAdapts: Flow<Boolean>
    suspend fun setRestAdapts(enabled: Boolean)
    /** Al empezar un ejercicio, proponer sus series de calentamiento. */
    val offersWarmup: Flow<Boolean>
    suspend fun setOffersWarmup(enabled: Boolean)
    /** Con el teléfono quieto, el descanso ocupa la pantalla entera. */
    val bigClock: Flow<Boolean>
    /** Cuándo sale «Tu año» en Inicio, como lo escribe `YearShown`. */
    val yearShown: Flow<String?>
    suspend fun setYearShown(shown: String)
    /** Las formas de la notificación en vivo, como las escribe `LivePlan`. */
    val livePlan: Flow<String?>
    suspend fun setLivePlan(plan: String)
    suspend fun setBigClock(enabled: Boolean)
    /** A qué hora se recuerda el entreno del día, en minutos desde medianoche; null, no se recuerda. */
    val reminder: Flow<Int?>
    suspend fun setReminder(minutes: Int?)
    /** Cuánto lleva entrenando (null, no lo ha dicho) y qué zonas pide cuidar. */
    val experience: Flow<Experience?>
    suspend fun setExperience(experience: Experience?)
    val care: Flow<List<Care>>

    /** Con qué IA se habla y qué se le cuenta, sin la clave. Null: no se ha puesto ninguna. */
    val aiSetup: Flow<AiSetup?>
    suspend fun setAiSetup(setup: AiSetup?)

    /** Lo que la persona no quiere ver. De fábrica, nada. */
    val modulesOff: Flow<Set<Module>>
    suspend fun setModulesOff(off: Set<Module>)

    /** Las etiquetas que ya traía una máquina, por su número, y de qué ejercicio son. */
    val stickers: Flow<Map<String, String>>
    suspend fun linkSticker(tag: String, exerciseId: String)

    /** Lo que se cruza con Health Connect. De fábrica, nada. */
    val healthParts: Flow<Set<HealthPart>>
    val healthMark: Flow<HealthMark>
    suspend fun setHealthPart(part: HealthPart, on: Boolean)
    suspend fun setHealthMark(mark: HealthMark)

    /** Cómo se me llama en la manada. Vacío si no se ha dicho. */
    val packName: Flow<String>

    /** Si los de la manada ven lo que levanto. */
    val packShowsWeight: Flow<Boolean>
    suspend fun setPackName(name: String)
    suspend fun setPackShowsWeight(on: Boolean)

    /** Lo que se le enseña a cada gimnasio, por su id. Sin nada, no está. */
    val gymShares: Flow<Map<String, GymShare>>

    /** De qué gimnasios no se quieren anuncios. */
    val gymsMuted: Flow<Set<String>>

    /** Los avisos de gimnasios que ya sonaron. */
    val gymTold: Flow<Set<String>>
    suspend fun setGymShare(gymId: String, share: GymShare?)
    suspend fun setGymMuted(gymId: String, on: Boolean)
    suspend fun setGymTold(keys: Set<String>)
    suspend fun setCare(care: List<Care>)
    /** Cómo se ve el borde de lo que se desplaza (null, el de fábrica). */
    val edgeStyle: Flow<String?>
    val figureDrop: Flow<String?>
    /** Lo cambiado en Administración, tal como lo escribe el tema (null, nada). */
    val designJson: Flow<String?>
    /** Lo que lleva la isla de navegación, como lo escribe `IslandLayout` (null, la de fábrica). */
    val island: Flow<String?>

    /** Cómo se ve lo de arriba de Inicio, por su nombre; null es la de fábrica. */
    val homeTop: Flow<String?>
    /** Con qué se tiñe el calendario de Entrenos. */
    val heatBy: Flow<HeatBy>
    suspend fun setHeatBy(by: HeatBy)
    /** Los globos que enseñan algo nuevo y ya se han visto. */
    val seenHints: Flow<Set<String>>
    suspend fun setHintSeen(vararg keys: String)
    /** Para que vuelvan a salir. */
    suspend fun forgetHints(vararg keys: String)
    suspend fun setHomeTop(name: String)
    /** Los bloques de una pantalla, como los escribe `BlockLayout` (null, los de fábrica). */
    fun blocks(page: BlockPage): Flow<String?>
    /** Cómo se quieren las tarjetas de un tema, como lo escribe `ShareLook` (null, las de fábrica). */
    fun shareLook(topic: ShareTopic): Flow<String?>
    /** Cuándo se guardó la última copia de seguridad. */
    val lastBackup: Flow<Long?>
    /** La nube que tiene, como la dijo el servidor la última vez, y cuándo se puso al día. */
    val cloudPlan: Flow<CloudPlan?>
    suspend fun setCloudPlan(plan: CloudPlan?)
    val lastSync: Flow<Long?>
    suspend fun setLastSync(date: Long)

    suspend fun setLanguage(language: String)
    suspend fun setUnitSystem(unitSystem: String)
    suspend fun setThemeMode(themeMode: String)
    suspend fun setKeepScreenOn(enabled: Boolean)
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setSoundEffects(enabled: Boolean)
    suspend fun setHapticFeedback(enabled: Boolean)
    suspend fun setRestVibration(enabled: Boolean)
    suspend fun setTitleFont(fontName: String)
    suspend fun setBodyFont(fontName: String)
    suspend fun setFirstRunCompleted()
    suspend fun setOpeningSeen()
    suspend fun setGuest(guest: Boolean)
    suspend fun setRestTimerDuration(seconds: Int)
    suspend fun setPreviousFromSameRoutine(enabled: Boolean)
    suspend fun setEffortAsRir(enabled: Boolean)
    suspend fun setHasWatch(has: Boolean)
    suspend fun setBarWeight(weight: Double)
    suspend fun setAvailablePlates(plates: Set<Double>)
    /** Elegir uno de la lista quita el propio. */
    suspend fun setAccent(name: String)
    suspend fun setOwnAccent(hex: String?)
    suspend fun setAccentReach(name: String)
    suspend fun setBackdrop(name: String)
    suspend fun setBackdropMoves(enabled: Boolean)
    suspend fun setBackdropTrains(enabled: Boolean)
    suspend fun setFrost(enabled: Boolean)
    suspend fun setEdgeStyle(name: String)
    suspend fun setFigureDrop(name: String)
    suspend fun setDesignJson(json: String?)
    suspend fun setIsland(items: String?)
    /** Lo que se ha cambiado del menú de la barra; null, como viene. */
    val menu: Flow<String?>
    suspend fun setMenu(items: String?)
    suspend fun setBlocks(page: BlockPage, blocks: String?)
    suspend fun setShareLook(topic: ShareTopic, look: String?)
    suspend fun setLastBackup(date: Long)

    /** El cuerpo del mapa muscular, si se eligió uno; null es el del perfil. */
    val bodyForm: Flow<String?>
    suspend fun setBodyForm(name: String?)

    /** Las metas de series por semana que la persona cambió, como las escribe [com.schwarckstudio.lionfitness.domain.logic.SetGoals]. */
    val setGoals: Flow<String?>
    suspend fun setSetGoals(goals: String?)

    /** Lo que se quiere pesar, en kg; null si no se puso meta. */
    val weightGoal: Flow<Double?>
    suspend fun setWeightGoal(kilos: Double?)

    /** Qué aconseja la app y con qué criterios: `CoachRules`. */
    val coachRules: Flow<CoachRules>
    suspend fun setCoachRules(rules: CoachRules)

    /** Lo que se pidió la última vez al hacer una rutina recomendada: `CoachWish`. */
    val coachWish: Flow<CoachWish>
    suspend fun setCoachWish(wish: CoachWish)

    /** Los ajustes para una copia de seguridad, sin lo que es solo de este teléfono. */
    suspend fun snapshot(): SettingsSnapshot
    suspend fun restore(snapshot: SettingsSnapshot)

    /** Cómo está puesta la app, sin nada de quién la usa: para llevarla a otro teléfono o hacerla la de fábrica. */
    val preset: Flow<SettingsSnapshot>
    suspend fun applyPreset(preset: SettingsSnapshot)

    /** Con lo que sale la app: el `preset` de [FACTORY_FILE], o vacío si no trae ninguno. */
    val factory: SettingsSnapshot
}

/** El `preset` que viene en el APK. Se hace en Administración › Configuración actual: es el JSON de «settings» de ese archivo. */
const val FACTORY_FILE = "factory.json"

/** Los ajustes por su nombre, separados por tipo para que vuelvan tal como estaban. */
@Serializable
data class SettingsSnapshot(
    val booleans: Map<String, Boolean> = emptyMap(),
    val ints: Map<String, Int> = emptyMap(),
    val doubles: Map<String, Double> = emptyMap(),
    val strings: Map<String, String> = emptyMap(),
    val sets: Map<String, Set<String>> = emptyMap()
)

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : SettingsRepository {

    private val dataStore = context.dataStore

    override val factory: SettingsSnapshot by lazy {
        val file = context.assets.list("").orEmpty().find { it == FACTORY_FILE } ?: return@lazy SettingsSnapshot()
        Json { ignoreUnknownKeys = true }.decodeFromString(context.assets.open(file).bufferedReader().use { it.readText() })
    }

    /** Lo guardado por encima de lo de fábrica. Todo se lee de aquí. */
    private val settings: Flow<Preferences> = dataStore.data.map { it.over(factory) }

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val UNIT_SYSTEM = stringPreferencesKey("unit_system")
        val AI_SETUP = stringPreferencesKey("ai_setup")
        val MODULES_OFF = stringSetPreferencesKey("modules_off")
        val STICKERS = stringPreferencesKey("stickers")
        val HEALTH_PARTS = stringSetPreferencesKey("health_parts")
        val HEALTH_MARK = stringPreferencesKey("health_mark")
        val PACK_NAME = stringPreferencesKey("pack_name")
        val PACK_WEIGHT = booleanPreferencesKey("pack_weight")
        val GYM_SHARES = stringPreferencesKey("gym_shares")
        val GYMS_MUTED = stringSetPreferencesKey("gyms_muted")
        val GYM_TOLD = stringSetPreferencesKey("gym_told")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val REST_VIBRATION = booleanPreferencesKey("rest_vibration")
        val TITLE_FONT = stringPreferencesKey("title_font")
        val BODY_FONT = stringPreferencesKey("body_font")
        val FIRST_RUN = booleanPreferencesKey("first_run")
        val OPENING_SEEN = booleanPreferencesKey("opening_seen")
        val GUEST = booleanPreferencesKey("guest")
        val REST_TIMER_DURATION = intPreferencesKey("rest_timer_duration")
        val PREVIOUS_SAME_ROUTINE = booleanPreferencesKey("previous_same_routine")
        val EFFORT_AS_RIR = booleanPreferencesKey("effort_as_rir")
        val HAS_WATCH = booleanPreferencesKey("has_watch")
        val WATCH_LOOKS = stringPreferencesKey("watch_looks")
        val EXERCISE_GOALS = stringPreferencesKey("exercise_goals")
        val BAR_WEIGHT = doublePreferencesKey("bar_weight")
        val PLATES = stringSetPreferencesKey("plates")
        val ACCENT = stringPreferencesKey("accent")
        val OWN_ACCENT = stringPreferencesKey("own_accent")
        val ACCENT_REACH = stringPreferencesKey("accent_reach")
        val BACKDROP = stringPreferencesKey("backdrop")
        val BACKDROP_MOVES = booleanPreferencesKey("backdrop_moves")
        val FROST = booleanPreferencesKey("frost")
        val BACKDROP_TRAINS = booleanPreferencesKey("backdrop_trains")
        val LESS_MOTION = booleanPreferencesKey("less_motion")
        val BATTERY_SAVER = booleanPreferencesKey("battery_saver")
        val SHOWS_OPENING = booleanPreferencesKey("shows_opening")
        val REMINDER = intPreferencesKey("reminder")
        val REST_ADAPTS = booleanPreferencesKey("rest_adapts")
        val OFFERS_WARMUP = booleanPreferencesKey("offers_warmup")
        val BIG_CLOCK = booleanPreferencesKey("big_clock")
        val BODY_FORM = stringPreferencesKey("body_form")
        val SET_GOALS = stringPreferencesKey("set_goals")
        val WEIGHT_GOAL = doublePreferencesKey("weight_goal")
        val COACH_RULES = stringPreferencesKey("coach_rules")
        val COACH_WISH = stringPreferencesKey("coach_wish")
        val EXPERIENCE = stringPreferencesKey("experience")
        val CARE = stringPreferencesKey("care")
        val EDGE_STYLE = stringPreferencesKey("edge_style")
        val FIGURE_DROP = stringPreferencesKey("figure_drop")
        val DESIGN = stringPreferencesKey("design")
        val ISLAND = stringPreferencesKey("island")
        val LIVE_PLAN = stringPreferencesKey("live_plan")
        val YEAR_SHOWN = stringPreferencesKey("year_shown")
        val MENU = stringPreferencesKey("menu")
        val HOME_TOP = stringPreferencesKey("home_top")
        val HEAT_BY = stringPreferencesKey("heat_by")
        val SEEN_HINTS = stringSetPreferencesKey("seen_hints")
        fun blocks(page: BlockPage) = stringPreferencesKey("blocks_${page.name}")
        fun shareLook(topic: ShareTopic) = stringPreferencesKey("share_${topic.name}")
        val LAST_BACKUP = longPreferencesKey("last_backup")
        val CLOUD_PLAN = stringPreferencesKey("cloud_plan")
        val LAST_SYNC = longPreferencesKey("last_sync")

        /** Dicen cómo está este teléfono, no qué prefiere la persona. */
        val OF_THIS_PHONE = setOf(FIRST_RUN, OPENING_SEEN, GUEST, LAST_BACKUP, CLOUD_PLAN, LAST_SYNC, HEALTH_PARTS, HEALTH_MARK, AI_SETUP)

        /** Dicen quién la usa, no cómo está puesta la app: no van en un `preset`. */
        const val MOST_TOLD = 200
        val OF_THE_PERSON = setOf(STICKERS, PACK_NAME, PACK_WEIGHT, GYM_SHARES, GYMS_MUTED, GYM_TOLD, LANGUAGE, UNIT_SYSTEM, BODY_FORM, SET_GOALS, WEIGHT_GOAL, COACH_WISH, EXPERIENCE, CARE, REMINDER, SEEN_HINTS)
    }

    override val isFirstRun: Flow<Boolean> = settings.map { preferences ->
        preferences[Keys.FIRST_RUN] ?: true
    }

    override val openingSeen: Flow<Boolean> = settings.map { it[Keys.OPENING_SEEN] ?: false }

    override suspend fun setOpeningSeen() {
        dataStore.edit { it[Keys.OPENING_SEEN] = true }
    }

    override val isGuest: Flow<Boolean> = settings.map { it[Keys.GUEST] ?: false }

    override suspend fun setGuest(guest: Boolean) {
        dataStore.edit { it[Keys.GUEST] = guest }
    }

    override val language: Flow<String> = settings.map { preferences ->
        preferences[Keys.LANGUAGE] ?: AppLanguage.deviceDefault
    }

    override val unitSystem: Flow<String> = settings.map { preferences ->
        preferences[Keys.UNIT_SYSTEM] ?: Units.METRIC
    }

    override val themeMode: Flow<String> = settings.map { preferences ->
        preferences[Keys.THEME_MODE] ?: "system"
    }

    override val keepScreenOn: Flow<Boolean> = settings.map { preferences ->
        preferences[Keys.KEEP_SCREEN_ON] ?: false
    }

    override val notificationsEnabled: Flow<Boolean> = settings.map { preferences ->
        preferences[Keys.NOTIFICATIONS_ENABLED] ?: true
    }

    override val soundEffects: Flow<Boolean> = settings.map { preferences ->
        preferences[Keys.SOUND_EFFECTS] ?: true
    }

    override val hapticFeedback: Flow<Boolean> = settings.map { preferences ->
        preferences[Keys.HAPTIC_FEEDBACK] ?: true
    }

    // Quien había quitado toda la vibración sigue sin ella hasta que encienda esta
    override val restVibration: Flow<Boolean> = settings.map { preferences ->
        preferences[Keys.REST_VIBRATION] ?: preferences[Keys.HAPTIC_FEEDBACK] ?: true
    }

    override val titleFont: Flow<String> = settings.map { preferences ->
        preferences[Keys.TITLE_FONT] ?: "Anton"
    }

    override val bodyFont: Flow<String> = settings.map { preferences ->
        preferences[Keys.BODY_FONT] ?: "Quicksand"
    }

    override suspend fun setLanguage(language: String) {
        dataStore.edit { it[Keys.LANGUAGE] = language }
    }

    override suspend fun setUnitSystem(unitSystem: String) {
        // Antes que el ajuste: lo que cuelga de él ya se lee en la unidad nueva
        Units.set(context, unitSystem)
        dataStore.edit { it[Keys.UNIT_SYSTEM] = unitSystem }
    }

    override suspend fun setThemeMode(themeMode: String) {
        dataStore.edit { it[Keys.THEME_MODE] = themeMode }
    }

    override suspend fun setKeepScreenOn(enabled: Boolean) {
        dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    override suspend fun setSoundEffects(enabled: Boolean) {
        dataStore.edit { it[Keys.SOUND_EFFECTS] = enabled }
    }

    override suspend fun setHapticFeedback(enabled: Boolean) {
        dataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    }

    override suspend fun setRestVibration(enabled: Boolean) {
        dataStore.edit { it[Keys.REST_VIBRATION] = enabled }
    }

    override suspend fun setTitleFont(fontName: String) {
        dataStore.edit { it[Keys.TITLE_FONT] = fontName }
    }

    override suspend fun setBodyFont(fontName: String) {
        dataStore.edit { it[Keys.BODY_FONT] = fontName }
    }

    override suspend fun setFirstRunCompleted() {
        dataStore.edit { it[Keys.FIRST_RUN] = false }
    }

    override val restTimerDuration: Flow<Int> = settings.map { preferences ->
        preferences[Keys.REST_TIMER_DURATION] ?: 90
    }

    override suspend fun setRestTimerDuration(seconds: Int) {
        dataStore.edit { it[Keys.REST_TIMER_DURATION] = seconds }
    }

    override val previousFromSameRoutine: Flow<Boolean> = settings.map { it[Keys.PREVIOUS_SAME_ROUTINE] ?: false }
    override val effortAsRir: Flow<Boolean> = settings.map { it[Keys.EFFORT_AS_RIR] ?: false }
    override val hasWatch: Flow<Boolean> = settings.map { it[Keys.HAS_WATCH] ?: false }
    private fun goalsIn(all: Preferences): Map<String, ExerciseGoal> = all[Keys.EXERCISE_GOALS]?.let { runCatching { Json.decodeFromString<Map<String, ExerciseGoal>>(it) }.getOrNull() }.orEmpty()
    override val exerciseGoals: Flow<Map<String, ExerciseGoal>> = settings.map(::goalsIn).distinctUntilChanged()
    override suspend fun setExerciseGoal(exerciseId: String, goal: ExerciseGoal?) {
        dataStore.edit { all -> all[Keys.EXERCISE_GOALS] = Json.encodeToString(goalsIn(all).let { if (goal == null) it - exerciseId else it + (exerciseId to goal) }) }
    }
    override val watchLooks: Flow<WatchLooks> = settings.map { all -> all[Keys.WATCH_LOOKS]?.let { runCatching { WatchJson.decodeFromString(WatchLooks.serializer(), it) }.getOrNull() } ?: WatchLooks() }.distinctUntilChanged()
    override suspend fun setWatchLooks(looks: WatchLooks) {
        dataStore.edit { it[Keys.WATCH_LOOKS] = WatchJson.encodeToString(WatchLooks.serializer(), looks) }
    }
    override val barWeight: Flow<Double> = settings.map { PlateCalculator.barOf(it[Keys.BAR_WEIGHT]) }
    override val availablePlates: Flow<Set<Double>> = settings.map { preferences ->
        PlateCalculator.platesOf(preferences[Keys.PLATES]?.mapNotNull { it.toDoubleOrNull() })
    }

    override val accent: Flow<String?> = settings.map { it[Keys.ACCENT] }
    override val ownAccent: Flow<String?> = settings.map { it[Keys.OWN_ACCENT] }
    override val accentReach: Flow<String?> = settings.map { it[Keys.ACCENT_REACH] }
    override val backdrop: Flow<String?> = settings.map { it[Keys.BACKDROP] }
    override val backdropMoves: Flow<Boolean> = settings.map { it[Keys.BACKDROP_MOVES] ?: true }
    override val backdropTrains: Flow<Boolean> = settings.map { it[Keys.BACKDROP_TRAINS] ?: true }
    override val bodyForm: Flow<String?> = settings.map { it[Keys.BODY_FORM] }
    override val setGoals: Flow<String?> = settings.map { it[Keys.SET_GOALS] }
    override val weightGoal: Flow<Double?> = settings.map { it[Keys.WEIGHT_GOAL] }
    override val frost: Flow<Boolean> = settings.map { it[Keys.FROST] ?: true }
    override val lessMotion: Flow<Boolean> = settings.map { it[Keys.LESS_MOTION] ?: false }
    override val batterySaver: Flow<Boolean> = settings.map { it[Keys.BATTERY_SAVER] ?: false }
    override val reminder: Flow<Int?> = settings.map { it[Keys.REMINDER] }.distinctUntilChanged()

    override val restAdapts: Flow<Boolean> = settings.map { it[Keys.REST_ADAPTS] ?: true }.distinctUntilChanged()
    override val offersWarmup: Flow<Boolean> = settings.map { it[Keys.OFFERS_WARMUP] ?: true }.distinctUntilChanged()
    override val bigClock: Flow<Boolean> = settings.map { it[Keys.BIG_CLOCK] ?: true }.distinctUntilChanged()

    override suspend fun setRestAdapts(enabled: Boolean) {
        dataStore.edit { it[Keys.REST_ADAPTS] = enabled }
    }

    override suspend fun setOffersWarmup(enabled: Boolean) {
        dataStore.edit { it[Keys.OFFERS_WARMUP] = enabled }
    }

    override suspend fun setBigClock(enabled: Boolean) {
        dataStore.edit { it[Keys.BIG_CLOCK] = enabled }
    }

    override val showsOpening: Flow<Boolean> = settings.map { it[Keys.SHOWS_OPENING] ?: true }

    override suspend fun setShowsOpening(enabled: Boolean) {
        dataStore.edit { it[Keys.SHOWS_OPENING] = enabled }
    }

    override suspend fun setLessMotion(enabled: Boolean) {
        dataStore.edit { it[Keys.LESS_MOTION] = enabled }
    }

    override suspend fun setBatterySaver(enabled: Boolean) {
        dataStore.edit { it[Keys.BATTERY_SAVER] = enabled }
    }

    override suspend fun setReminder(minutes: Int?) {
        dataStore.edit { if (minutes == null) it.remove(Keys.REMINDER) else it[Keys.REMINDER] = minutes }
    }

    override val edgeStyle: Flow<String?> = settings.map { it[Keys.EDGE_STYLE] }
    override val figureDrop: Flow<String?> = settings.map { it[Keys.FIGURE_DROP] }
    override val designJson: Flow<String?> = settings.map { it[Keys.DESIGN] }

    override val island: Flow<String?> = settings.map { it[Keys.ISLAND] }

    override val homeTop: Flow<String?> = settings.map { it[Keys.HOME_TOP] }

    override val heatBy: Flow<HeatBy> = settings.map { saved -> HeatBy.entries.find { it.name == saved[Keys.HEAT_BY] } ?: HeatBy.Volume }.distinctUntilChanged()

    override suspend fun setHeatBy(by: HeatBy) {
        dataStore.edit { it[Keys.HEAT_BY] = by.name }
    }

    override val seenHints: Flow<Set<String>> = settings.map { it[Keys.SEEN_HINTS].orEmpty() }.distinctUntilChanged()

    override suspend fun forgetHints(vararg keys: String) {
        dataStore.edit { it[Keys.SEEN_HINTS] = it[Keys.SEEN_HINTS].orEmpty() - keys.toSet() }
    }

    override suspend fun setHintSeen(vararg keys: String) {
        dataStore.edit { it[Keys.SEEN_HINTS] = it[Keys.SEEN_HINTS].orEmpty() + keys }
    }

    override suspend fun setHomeTop(name: String) {
        dataStore.edit { it[Keys.HOME_TOP] = name }
    }

    override val yearShown: Flow<String?> = settings.map { it[Keys.YEAR_SHOWN] }.distinctUntilChanged()

    override suspend fun setYearShown(shown: String) {
        dataStore.edit { it[Keys.YEAR_SHOWN] = shown }
    }

    override val livePlan: Flow<String?> = settings.map { it[Keys.LIVE_PLAN] }.distinctUntilChanged()

    override suspend fun setLivePlan(plan: String) {
        dataStore.edit { it[Keys.LIVE_PLAN] = plan }
    }

    override val menu: Flow<String?> = settings.map { it[Keys.MENU] }

    override suspend fun setMenu(items: String?) {
        dataStore.edit { if (items == null) it.forget(Keys.MENU) else it[Keys.MENU] = items }
    }

    override suspend fun setIsland(items: String?) {
        dataStore.edit { if (items == null) it.forget(Keys.ISLAND) else it[Keys.ISLAND] = items }
    }

    override fun blocks(page: BlockPage): Flow<String?> = settings.map { it[Keys.blocks(page)] }

    override suspend fun setBlocks(page: BlockPage, blocks: String?) {
        dataStore.edit { if (blocks == null) it.forget(Keys.blocks(page)) else it[Keys.blocks(page)] = blocks }
    }

    override fun shareLook(topic: ShareTopic): Flow<String?> = settings.map { it[Keys.shareLook(topic)] }

    override suspend fun setShareLook(topic: ShareTopic, look: String?) {
        dataStore.edit { if (look == null) it.forget(Keys.shareLook(topic)) else it[Keys.shareLook(topic)] = look }
    }

    override suspend fun setEdgeStyle(name: String) {
        dataStore.edit { it[Keys.EDGE_STYLE] = name }
    }

    override suspend fun setFigureDrop(name: String) {
        dataStore.edit { it[Keys.FIGURE_DROP] = name }
    }

    override suspend fun setDesignJson(json: String?) {
        dataStore.edit { if (json == null) it.forget(Keys.DESIGN) else it[Keys.DESIGN] = json }
    }

    override suspend fun setAccent(name: String) {
        dataStore.edit {
            it[Keys.ACCENT] = name
            it.forget(Keys.OWN_ACCENT)
        }
    }

    override suspend fun setOwnAccent(hex: String?) {
        dataStore.edit { if (hex == null) it.forget(Keys.OWN_ACCENT) else it[Keys.OWN_ACCENT] = hex }
    }

    override suspend fun setAccentReach(name: String) {
        dataStore.edit { it[Keys.ACCENT_REACH] = name }
    }

    override suspend fun setBackdrop(name: String) {
        dataStore.edit { it[Keys.BACKDROP] = name }
    }

    override suspend fun setBackdropMoves(enabled: Boolean) {
        dataStore.edit { it[Keys.BACKDROP_MOVES] = enabled }
    }

    override suspend fun setBackdropTrains(enabled: Boolean) {
        dataStore.edit { it[Keys.BACKDROP_TRAINS] = enabled }
    }

    override suspend fun setBodyForm(name: String?) {
        dataStore.edit { if (name == null) it.remove(Keys.BODY_FORM) else it[Keys.BODY_FORM] = name }
    }

    override suspend fun setSetGoals(goals: String?) {
        dataStore.edit { if (goals == null) it.remove(Keys.SET_GOALS) else it[Keys.SET_GOALS] = goals }
    }

    override suspend fun setWeightGoal(kilos: Double?) {
        dataStore.edit { if (kilos == null) it.remove(Keys.WEIGHT_GOAL) else it[Keys.WEIGHT_GOAL] = kilos }
    }

    override val coachRules: Flow<CoachRules> = settings.map { CoachRules.read(it[Keys.COACH_RULES]) }.distinctUntilChanged()

    override suspend fun setCoachRules(rules: CoachRules) {
        val text = CoachRules.write(rules)
        dataStore.edit { if (text == null) it.forget(Keys.COACH_RULES) else it[Keys.COACH_RULES] = text }
    }

    override val coachWish: Flow<CoachWish> = settings.map { CoachWish.read(it[Keys.COACH_WISH]) }.distinctUntilChanged()

    override suspend fun setCoachWish(wish: CoachWish) {
        dataStore.edit { it[Keys.COACH_WISH] = CoachWish.write(wish) }
    }

    override val experience: Flow<Experience?> = settings.map { Experience.from(it[Keys.EXPERIENCE]) }.distinctUntilChanged()

    override suspend fun setExperience(experience: Experience?) {
        dataStore.edit { if (experience == null) it.remove(Keys.EXPERIENCE) else it[Keys.EXPERIENCE] = experience.name }
    }

    override val aiSetup: Flow<AiSetup?> = settings.map { saved -> saved[Keys.AI_SETUP]?.let { runCatching { Json.decodeFromString<AiSetup>(it) }.getOrNull() } }.distinctUntilChanged()

    override suspend fun setAiSetup(setup: AiSetup?) {
        dataStore.edit { if (setup == null) it.remove(Keys.AI_SETUP) else it[Keys.AI_SETUP] = Json.encodeToString(setup) }
    }

    override val modulesOff: Flow<Set<Module>> = settings.map { it[Keys.MODULES_OFF].orEmpty().mapNotNull(Module::of).toSet() }.distinctUntilChanged()

    override suspend fun setModulesOff(off: Set<Module>) {
        dataStore.edit { it[Keys.MODULES_OFF] = off.map { one -> one.name }.toSet() }
    }

    override val stickers: Flow<Map<String, String>> = settings.map { saved -> saved[Keys.STICKERS]?.let { runCatching { Json.decodeFromString<Map<String, String>>(it) }.getOrNull() }.orEmpty() }.distinctUntilChanged()

    override suspend fun linkSticker(tag: String, exerciseId: String) {
        val known = stickers.first()
        dataStore.edit { it[Keys.STICKERS] = Json.encodeToString(known + (tag to exerciseId)) }
    }

    override val healthParts: Flow<Set<HealthPart>> = settings.map { saved -> saved[Keys.HEALTH_PARTS].orEmpty().mapNotNull { name -> HealthPart.entries.find { it.name == name } }.toSet() }.distinctUntilChanged()
    override val healthMark: Flow<HealthMark> = settings.map { saved -> saved[Keys.HEALTH_MARK]?.let { runCatching { Json.decodeFromString<HealthMark>(it) }.getOrNull() } ?: HealthMark() }.distinctUntilChanged()

    override suspend fun setHealthPart(part: HealthPart, on: Boolean) {
        dataStore.edit { it[Keys.HEALTH_PARTS] = it[Keys.HEALTH_PARTS].orEmpty().let { old -> if (on) old + part.name else old - part.name } }
    }

    override suspend fun setHealthMark(mark: HealthMark) {
        dataStore.edit { it[Keys.HEALTH_MARK] = Json.encodeToString(mark) }
    }

    override val packName: Flow<String> = settings.map { it[Keys.PACK_NAME].orEmpty() }.distinctUntilChanged()
    override val packShowsWeight: Flow<Boolean> = settings.map { it[Keys.PACK_WEIGHT] ?: false }.distinctUntilChanged()

    override suspend fun setPackName(name: String) {
        dataStore.edit { it[Keys.PACK_NAME] = name.trim() }
    }

    override suspend fun setPackShowsWeight(on: Boolean) {
        dataStore.edit { it[Keys.PACK_WEIGHT] = on }
    }

    override val gymShares: Flow<Map<String, GymShare>> = settings.map { readShares(it[Keys.GYM_SHARES]) }.distinctUntilChanged()
    override val gymsMuted: Flow<Set<String>> = settings.map { it[Keys.GYMS_MUTED].orEmpty() }.distinctUntilChanged()
    override val gymTold: Flow<Set<String>> = settings.map { it[Keys.GYM_TOLD].orEmpty() }.distinctUntilChanged()

    private fun readShares(saved: String?): Map<String, GymShare> = saved?.let { runCatching { Json.decodeFromString<Map<String, GymShare>>(it) }.getOrNull() }.orEmpty()

    override suspend fun setGymShare(gymId: String, share: GymShare?) {
        dataStore.edit { it[Keys.GYM_SHARES] = Json.encodeToString(readShares(it[Keys.GYM_SHARES]).let { old -> if (share == null) old - gymId else old + (gymId to share) }) }
    }

    override suspend fun setGymMuted(gymId: String, on: Boolean) {
        dataStore.edit { it[Keys.GYMS_MUTED] = it[Keys.GYMS_MUTED].orEmpty().let { old -> if (on) old + gymId else old - gymId } }
    }

    // De los de hace mucho no hace falta acordarse: ya no pueden volver a sonar
    override suspend fun setGymTold(keys: Set<String>) {
        dataStore.edit { it[Keys.GYM_TOLD] = (it[Keys.GYM_TOLD].orEmpty().toList().takeLast(Keys.MOST_TOLD) + keys).toSet() }
    }

    override val care: Flow<List<Care>> = settings.map { Care.read(it[Keys.CARE]) }.distinctUntilChanged()

    override suspend fun setCare(care: List<Care>) {
        val text = Care.write(care)
        dataStore.edit { if (text == null) it.remove(Keys.CARE) else it[Keys.CARE] = text }
    }

    override suspend fun setFrost(enabled: Boolean) {
        dataStore.edit { it[Keys.FROST] = enabled }
    }

    override suspend fun setPreviousFromSameRoutine(enabled: Boolean) {
        dataStore.edit { it[Keys.PREVIOUS_SAME_ROUTINE] = enabled }
    }

    override suspend fun setHasWatch(has: Boolean) {
        dataStore.edit { it[Keys.HAS_WATCH] = has }
    }

    override suspend fun setEffortAsRir(enabled: Boolean) {
        dataStore.edit { it[Keys.EFFORT_AS_RIR] = enabled }
    }

    override suspend fun setBarWeight(weight: Double) {
        dataStore.edit { it[Keys.BAR_WEIGHT] = weight }
    }

    override suspend fun setAvailablePlates(plates: Set<Double>) {
        dataStore.edit { it[Keys.PLATES] = plates.map(Double::toString).toSet() }
    }

    override val cloudPlan: Flow<CloudPlan?> = settings.map { CloudPlan.read(it[Keys.CLOUD_PLAN]) }.distinctUntilChanged()

    override suspend fun setCloudPlan(plan: CloudPlan?) {
        dataStore.edit { if (plan == null) it.remove(Keys.CLOUD_PLAN) else it[Keys.CLOUD_PLAN] = CloudPlan.write(plan) }
    }

    override val lastSync: Flow<Long?> = settings.map { it[Keys.LAST_SYNC] }.distinctUntilChanged()

    override suspend fun setLastSync(date: Long) {
        dataStore.edit { it[Keys.LAST_SYNC] = date }
    }

    override val lastBackup: Flow<Long?> = settings.map { it[Keys.LAST_BACKUP] }

    override suspend fun setLastBackup(date: Long) {
        dataStore.edit { it[Keys.LAST_BACKUP] = date }
    }

    /** Se quita lo que se eligió. Si la app sale con otra cosa, se guarda vacío: quitarlo sin más volvería a ella. */
    private fun MutablePreferences.forget(key: Preferences.Key<String>) {
        if (key.name in factory.strings) this[key] = "" else remove(key)
    }

    override suspend fun snapshot(): SettingsSnapshot = dataStore.data.first().toSnapshot(except = Keys.OF_THIS_PHONE)

    override suspend fun restore(snapshot: SettingsSnapshot) = replace(snapshot, except = Keys.OF_THIS_PHONE)

    override val preset: Flow<SettingsSnapshot> = settings.map { it.toSnapshot(except = Keys.OF_THIS_PHONE + Keys.OF_THE_PERSON) }.distinctUntilChanged()

    override suspend fun applyPreset(preset: SettingsSnapshot) = replace(preset, except = Keys.OF_THIS_PHONE + Keys.OF_THE_PERSON)

    /** Lo que no esté en [snapshot] vuelve a como viene la app, y lo que se deja fuera se queda como estaba. */
    private suspend fun replace(snapshot: SettingsSnapshot, except: Set<Preferences.Key<*>>) {
        dataStore.edit { saved ->
            saved.asMap().keys.filter { it !in except }.forEach { saved.remove(it) }
            snapshot.toPreferences().asMap().filterKeys { it !in except }.forEach { (key, value) -> saved.put(key, value) }
        }
    }
}

@Suppress("UNCHECKED_CAST")
private fun MutablePreferences.put(key: Preferences.Key<*>, value: Any) = set(key as Preferences.Key<Any>, value)

internal fun SettingsSnapshot.toPreferences(): Preferences = mutablePreferencesOf().also { all ->
    booleans.forEach { (name, value) -> all[booleanPreferencesKey(name)] = value }
    ints.forEach { (name, value) -> all[intPreferencesKey(name)] = value }
    doubles.forEach { (name, value) -> all[doublePreferencesKey(name)] = value }
    strings.forEach { (name, value) -> all[stringPreferencesKey(name)] = value }
    sets.forEach { (name, value) -> all[stringSetPreferencesKey(name)] = value }
}

internal fun Preferences.toSnapshot(except: Set<Preferences.Key<*>>): SettingsSnapshot {
    val values = asMap().filterKeys { it !in except }.mapKeys { it.key.name }
    return SettingsSnapshot(
        booleans = values.only(), ints = values.only(), doubles = values.only(), strings = values.only(),
        sets = values.only<Set<*>>().mapValues { (_, set) -> set.map(Any?::toString).toSet() }
    )
}

/** Lo que eligió la persona por encima de [factory]. Un texto vacío es que quitó lo que traía la app. */
internal fun Preferences.over(factory: SettingsSnapshot): Preferences {
    if (factory == SettingsSnapshot()) return this
    val all = factory.toPreferences().toMutablePreferences()
    all += this
    all.asMap().filterValues { it == "" }.keys.forEach { all.remove(it) }
    return all
}

private inline fun <reified T> Map<String, Any>.only(): Map<String, T> =
    entries.mapNotNull { (name, value) -> (value as? T)?.let { name to it } }.toMap()
