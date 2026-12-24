package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.domain.logic.HeatBy
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.schwarckstudio.lionfitness.domain.calculators.PlateCalculator
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.CoachRules
import com.schwarckstudio.lionfitness.domain.logic.CoachWish
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.util.AppLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

interface SettingsRepository {
    val language: Flow<String> // "es" or "en"
    val unitSystem: Flow<String> // "metric" or "imperial"
    val themeMode: Flow<String> // "system", "light", "dark"
    val keepScreenOn: Flow<Boolean>
    val notificationsEnabled: Flow<Boolean>
    val soundEffects: Flow<Boolean>
    val hapticFeedback: Flow<Boolean>
    val titleFont: Flow<String> // "Anton" or "Bebas Neue"
    val bodyFont: Flow<String> // "One UI Sans" or "Google Sans"
    val isFirstRun: Flow<Boolean>

    /** Se eligió usar la app sin cuenta: todo queda en el teléfono. */
    val isGuest: Flow<Boolean>
    val restTimerDuration: Flow<Int> // Default: 90 seconds
    /** Lo de "la última vez" sale de la misma rutina, si ya se hizo; si no, de cualquier entrenamiento. */
    val previousFromSameRoutine: Flow<Boolean>
    /** El esfuerzo se muestra como repeticiones en reserva (RIR) en vez de RPE. Se guarda siempre en RPE. */
    val effortAsRir: Flow<Boolean>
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
    /** Cómo se ve el borde de lo que se desplaza (null, el de fábrica). */
    val edgeStyle: Flow<String?>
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
    suspend fun setHomeTop(name: String)
    /** Los bloques de una pantalla, como los escribe `BlockLayout` (null, los de fábrica). */
    fun blocks(page: BlockPage): Flow<String?>
    /** Cómo se quieren las tarjetas de un tema, como lo escribe `ShareLook` (null, las de fábrica). */
    fun shareLook(topic: ShareTopic): Flow<String?>
    /** Cuándo se guardó la última copia de seguridad. */
    val lastBackup: Flow<Long?>

    suspend fun setLanguage(language: String)
    suspend fun setUnitSystem(unitSystem: String)
    suspend fun setThemeMode(themeMode: String)
    suspend fun setKeepScreenOn(enabled: Boolean)
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setSoundEffects(enabled: Boolean)
    suspend fun setHapticFeedback(enabled: Boolean)
    suspend fun setTitleFont(fontName: String)
    suspend fun setBodyFont(fontName: String)
    suspend fun setFirstRunCompleted()
    suspend fun setGuest(guest: Boolean)
    suspend fun setRestTimerDuration(seconds: Int)
    suspend fun setPreviousFromSameRoutine(enabled: Boolean)
    suspend fun setEffortAsRir(enabled: Boolean)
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
}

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

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val UNIT_SYSTEM = stringPreferencesKey("unit_system")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val TITLE_FONT = stringPreferencesKey("title_font")
        val BODY_FONT = stringPreferencesKey("body_font")
        val FIRST_RUN = booleanPreferencesKey("first_run")
        val GUEST = booleanPreferencesKey("guest")
        val REST_TIMER_DURATION = intPreferencesKey("rest_timer_duration")
        val PREVIOUS_SAME_ROUTINE = booleanPreferencesKey("previous_same_routine")
        val EFFORT_AS_RIR = booleanPreferencesKey("effort_as_rir")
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
        val REMINDER = intPreferencesKey("reminder")
        val REST_ADAPTS = booleanPreferencesKey("rest_adapts")
        val OFFERS_WARMUP = booleanPreferencesKey("offers_warmup")
        val BIG_CLOCK = booleanPreferencesKey("big_clock")
        val BODY_FORM = stringPreferencesKey("body_form")
        val SET_GOALS = stringPreferencesKey("set_goals")
        val WEIGHT_GOAL = doublePreferencesKey("weight_goal")
        val COACH_RULES = stringPreferencesKey("coach_rules")
        val COACH_WISH = stringPreferencesKey("coach_wish")
        val EDGE_STYLE = stringPreferencesKey("edge_style")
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

        /** Dicen cómo está este teléfono, no qué prefiere la persona. */
        val OF_THIS_PHONE = setOf(FIRST_RUN, GUEST, LAST_BACKUP)
    }

    override val isFirstRun: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[Keys.FIRST_RUN] ?: true
    }

    override val isGuest: Flow<Boolean> = dataStore.data.map { it[Keys.GUEST] ?: false }

    override suspend fun setGuest(guest: Boolean) {
        dataStore.edit { it[Keys.GUEST] = guest }
    }

    override val language: Flow<String> = dataStore.data.map { preferences ->
        preferences[Keys.LANGUAGE] ?: AppLanguage.deviceDefault
    }

    override val unitSystem: Flow<String> = dataStore.data.map { preferences ->
        preferences[Keys.UNIT_SYSTEM] ?: "metric"
    }

    override val themeMode: Flow<String> = dataStore.data.map { preferences ->
        preferences[Keys.THEME_MODE] ?: "system"
    }

    override val keepScreenOn: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[Keys.KEEP_SCREEN_ON] ?: false
    }

    override val notificationsEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[Keys.NOTIFICATIONS_ENABLED] ?: true
    }

    override val soundEffects: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[Keys.SOUND_EFFECTS] ?: true
    }

    override val hapticFeedback: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[Keys.HAPTIC_FEEDBACK] ?: true
    }

    override val titleFont: Flow<String> = dataStore.data.map { preferences ->
        preferences[Keys.TITLE_FONT] ?: "Anton"
    }

    override val bodyFont: Flow<String> = dataStore.data.map { preferences ->
        preferences[Keys.BODY_FONT] ?: "Quicksand"
    }

    override suspend fun setLanguage(language: String) {
        dataStore.edit { it[Keys.LANGUAGE] = language }
    }

    override suspend fun setUnitSystem(unitSystem: String) {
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

    override suspend fun setTitleFont(fontName: String) {
        dataStore.edit { it[Keys.TITLE_FONT] = fontName }
    }

    override suspend fun setBodyFont(fontName: String) {
        dataStore.edit { it[Keys.BODY_FONT] = fontName }
    }

    override suspend fun setFirstRunCompleted() {
        dataStore.edit { it[Keys.FIRST_RUN] = false }
    }

    override val restTimerDuration: Flow<Int> = dataStore.data.map { preferences ->
        preferences[Keys.REST_TIMER_DURATION] ?: 90
    }

    override suspend fun setRestTimerDuration(seconds: Int) {
        dataStore.edit { it[Keys.REST_TIMER_DURATION] = seconds }
    }

    override val previousFromSameRoutine: Flow<Boolean> = dataStore.data.map { it[Keys.PREVIOUS_SAME_ROUTINE] ?: false }
    override val effortAsRir: Flow<Boolean> = dataStore.data.map { it[Keys.EFFORT_AS_RIR] ?: false }
    override val barWeight: Flow<Double> = dataStore.data.map { it[Keys.BAR_WEIGHT] ?: PlateCalculator.BARS.first() }
    override val availablePlates: Flow<Set<Double>> = dataStore.data.map { preferences ->
        preferences[Keys.PLATES]?.mapNotNull { it.toDoubleOrNull() }?.toSet()?.ifEmpty { null } ?: PlateCalculator.PLATES.toSet()
    }

    override val accent: Flow<String?> = dataStore.data.map { it[Keys.ACCENT] }
    override val ownAccent: Flow<String?> = dataStore.data.map { it[Keys.OWN_ACCENT] }
    override val accentReach: Flow<String?> = dataStore.data.map { it[Keys.ACCENT_REACH] }
    override val backdrop: Flow<String?> = dataStore.data.map { it[Keys.BACKDROP] }
    override val backdropMoves: Flow<Boolean> = dataStore.data.map { it[Keys.BACKDROP_MOVES] ?: true }
    override val backdropTrains: Flow<Boolean> = dataStore.data.map { it[Keys.BACKDROP_TRAINS] ?: true }
    override val bodyForm: Flow<String?> = dataStore.data.map { it[Keys.BODY_FORM] }
    override val setGoals: Flow<String?> = dataStore.data.map { it[Keys.SET_GOALS] }
    override val weightGoal: Flow<Double?> = dataStore.data.map { it[Keys.WEIGHT_GOAL] }
    override val frost: Flow<Boolean> = dataStore.data.map { it[Keys.FROST] ?: true }
    override val lessMotion: Flow<Boolean> = dataStore.data.map { it[Keys.LESS_MOTION] ?: false }
    override val reminder: Flow<Int?> = dataStore.data.map { it[Keys.REMINDER] }.distinctUntilChanged()

    override val restAdapts: Flow<Boolean> = dataStore.data.map { it[Keys.REST_ADAPTS] ?: true }.distinctUntilChanged()
    override val offersWarmup: Flow<Boolean> = dataStore.data.map { it[Keys.OFFERS_WARMUP] ?: true }.distinctUntilChanged()
    override val bigClock: Flow<Boolean> = dataStore.data.map { it[Keys.BIG_CLOCK] ?: true }.distinctUntilChanged()

    override suspend fun setRestAdapts(enabled: Boolean) {
        dataStore.edit { it[Keys.REST_ADAPTS] = enabled }
    }

    override suspend fun setOffersWarmup(enabled: Boolean) {
        dataStore.edit { it[Keys.OFFERS_WARMUP] = enabled }
    }

    override suspend fun setBigClock(enabled: Boolean) {
        dataStore.edit { it[Keys.BIG_CLOCK] = enabled }
    }

    override suspend fun setLessMotion(enabled: Boolean) {
        dataStore.edit { it[Keys.LESS_MOTION] = enabled }
    }

    override suspend fun setReminder(minutes: Int?) {
        dataStore.edit { if (minutes == null) it.remove(Keys.REMINDER) else it[Keys.REMINDER] = minutes }
    }

    override val edgeStyle: Flow<String?> = dataStore.data.map { it[Keys.EDGE_STYLE] }
    override val designJson: Flow<String?> = dataStore.data.map { it[Keys.DESIGN] }

    override val island: Flow<String?> = dataStore.data.map { it[Keys.ISLAND] }

    override val homeTop: Flow<String?> = dataStore.data.map { it[Keys.HOME_TOP] }

    override val heatBy: Flow<HeatBy> = dataStore.data.map { saved -> HeatBy.entries.find { it.name == saved[Keys.HEAT_BY] } ?: HeatBy.Volume }.distinctUntilChanged()

    override suspend fun setHeatBy(by: HeatBy) {
        dataStore.edit { it[Keys.HEAT_BY] = by.name }
    }

    override val seenHints: Flow<Set<String>> = dataStore.data.map { it[Keys.SEEN_HINTS].orEmpty() }.distinctUntilChanged()

    override suspend fun setHintSeen(vararg keys: String) {
        dataStore.edit { it[Keys.SEEN_HINTS] = it[Keys.SEEN_HINTS].orEmpty() + keys }
    }

    override suspend fun setHomeTop(name: String) {
        dataStore.edit { it[Keys.HOME_TOP] = name }
    }

    override val yearShown: Flow<String?> = dataStore.data.map { it[Keys.YEAR_SHOWN] }.distinctUntilChanged()

    override suspend fun setYearShown(shown: String) {
        dataStore.edit { it[Keys.YEAR_SHOWN] = shown }
    }

    override val livePlan: Flow<String?> = dataStore.data.map { it[Keys.LIVE_PLAN] }.distinctUntilChanged()

    override suspend fun setLivePlan(plan: String) {
        dataStore.edit { it[Keys.LIVE_PLAN] = plan }
    }

    override val menu: Flow<String?> = dataStore.data.map { it[Keys.MENU] }

    override suspend fun setMenu(items: String?) {
        dataStore.edit { if (items == null) it.remove(Keys.MENU) else it[Keys.MENU] = items }
    }

    override suspend fun setIsland(items: String?) {
        dataStore.edit { if (items == null) it.remove(Keys.ISLAND) else it[Keys.ISLAND] = items }
    }

    override fun blocks(page: BlockPage): Flow<String?> = dataStore.data.map { it[Keys.blocks(page)] }

    override suspend fun setBlocks(page: BlockPage, blocks: String?) {
        dataStore.edit { if (blocks == null) it.remove(Keys.blocks(page)) else it[Keys.blocks(page)] = blocks }
    }

    override fun shareLook(topic: ShareTopic): Flow<String?> = dataStore.data.map { it[Keys.shareLook(topic)] }

    override suspend fun setShareLook(topic: ShareTopic, look: String?) {
        dataStore.edit { if (look == null) it.remove(Keys.shareLook(topic)) else it[Keys.shareLook(topic)] = look }
    }

    override suspend fun setEdgeStyle(name: String) {
        dataStore.edit { it[Keys.EDGE_STYLE] = name }
    }

    override suspend fun setDesignJson(json: String?) {
        dataStore.edit { if (json == null) it.remove(Keys.DESIGN) else it[Keys.DESIGN] = json }
    }

    override suspend fun setAccent(name: String) {
        dataStore.edit {
            it[Keys.ACCENT] = name
            it.remove(Keys.OWN_ACCENT)
        }
    }

    override suspend fun setOwnAccent(hex: String?) {
        dataStore.edit { if (hex == null) it.remove(Keys.OWN_ACCENT) else it[Keys.OWN_ACCENT] = hex }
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

    override val coachRules: Flow<CoachRules> = dataStore.data.map { CoachRules.read(it[Keys.COACH_RULES]) }.distinctUntilChanged()

    override suspend fun setCoachRules(rules: CoachRules) {
        val text = CoachRules.write(rules)
        dataStore.edit { if (text == null) it.remove(Keys.COACH_RULES) else it[Keys.COACH_RULES] = text }
    }

    override val coachWish: Flow<CoachWish> = dataStore.data.map { CoachWish.read(it[Keys.COACH_WISH]) }.distinctUntilChanged()

    override suspend fun setCoachWish(wish: CoachWish) {
        dataStore.edit { it[Keys.COACH_WISH] = CoachWish.write(wish) }
    }

    override suspend fun setFrost(enabled: Boolean) {
        dataStore.edit { it[Keys.FROST] = enabled }
    }

    override suspend fun setPreviousFromSameRoutine(enabled: Boolean) {
        dataStore.edit { it[Keys.PREVIOUS_SAME_ROUTINE] = enabled }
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

    override val lastBackup: Flow<Long?> = dataStore.data.map { it[Keys.LAST_BACKUP] }

    override suspend fun setLastBackup(date: Long) {
        dataStore.edit { it[Keys.LAST_BACKUP] = date }
    }

    override suspend fun snapshot(): SettingsSnapshot {
        val values = dataStore.data.first().asMap().filterKeys { it !in Keys.OF_THIS_PHONE }.mapKeys { it.key.name }
        return SettingsSnapshot(
            booleans = values.only(), ints = values.only(), doubles = values.only(), strings = values.only(),
            sets = values.only<Set<*>>().mapValues { (_, set) -> set.map(Any?::toString).toSet() }
        )
    }

    override suspend fun restore(snapshot: SettingsSnapshot) {
        dataStore.edit { settings ->
            // Lo que no esté en la copia vuelve a como viene la app
            settings.asMap().keys.filter { it !in Keys.OF_THIS_PHONE }.forEach { settings.remove(it) }
            snapshot.booleans.forEach { (name, value) -> settings[booleanPreferencesKey(name)] = value }
            snapshot.ints.forEach { (name, value) -> settings[intPreferencesKey(name)] = value }
            snapshot.doubles.forEach { (name, value) -> settings[doublePreferencesKey(name)] = value }
            snapshot.strings.forEach { (name, value) -> settings[stringPreferencesKey(name)] = value }
            snapshot.sets.forEach { (name, value) -> settings[stringSetPreferencesKey(name)] = value }
        }
    }

    private inline fun <reified T> Map<String, Any>.only(): Map<String, T> =
        entries.mapNotNull { (name, value) -> (value as? T)?.let { name to it } }.toMap()
}
