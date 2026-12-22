package com.schwarckstudio.lionfitness.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.schwarckstudio.lionfitness.util.AppLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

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
}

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
}
