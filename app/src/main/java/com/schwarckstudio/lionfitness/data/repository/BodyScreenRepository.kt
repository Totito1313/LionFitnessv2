package com.schwarckstudio.lionfitness.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.bodyScreenDataStore: DataStore<Preferences> by preferencesDataStore(name = "body_screen_prefs")

interface BodyScreenRepository {
    val bodyMeasurementsOrder: Flow<List<String>>
    suspend fun saveBodyMeasurementsOrder(order: List<String>)
}

@Singleton
class BodyScreenRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : BodyScreenRepository {

    private val dataStore = context.bodyScreenDataStore

    private object Keys {
        val BODY_MEASUREMENTS_ORDER = stringPreferencesKey("body_measurements_order")
    }

    override val bodyMeasurementsOrder: Flow<List<String>> = dataStore.data.map { preferences ->
        val orderString = preferences[Keys.BODY_MEASUREMENTS_ORDER]
        if (orderString.isNullOrEmpty()) {
            // Default order
            listOf("WEIGHT_CHART", "FAT_METRIC", "MUSCLE_METRIC", "WATER_METRIC", "BMI_METRIC", "MEASUREMENTS_CONTROL", "HISTORY")
        } else {
            orderString.split(",")
        }
    }

    override suspend fun saveBodyMeasurementsOrder(order: List<String>) {
        dataStore.edit { preferences ->
            preferences[Keys.BODY_MEASUREMENTS_ORDER] = order.joinToString(",")
        }
    }
}
