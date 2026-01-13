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

val Context.statisticsScreenDataStore: DataStore<Preferences> by preferencesDataStore(name = "statistics_screen_prefs")

interface StatisticsScreenRepository {
    val statisticsWidgetOrder: Flow<List<String>>
    suspend fun saveStatisticsWidgetOrder(order: List<String>)
}

@Singleton
class StatisticsScreenRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : StatisticsScreenRepository {

    private val dataStore = context.statisticsScreenDataStore

    private object Keys {
        val STATISTICS_WIDGET_ORDER = stringPreferencesKey("statistics_widget_order")
    }

    override val statisticsWidgetOrder: Flow<List<String>> = dataStore.data.map { preferences ->
        val orderString = preferences[Keys.STATISTICS_WIDGET_ORDER]
        if (orderString.isNullOrEmpty()) {
            // Default order
            listOf(
                "TIME_SUMMARY",
                "WORKOUTS_SUMMARY", 
                "BEST_RECORDS",
                "CONSISTENCY",
                "VOLUME_CHART",
                "LOAD_PROGRESS",
                "CALORIES_METRIC",
                "BPM_METRIC",
                "ACHIEVEMENTS"
            )
        } else {
            orderString.split(",")
        }
    }

    override suspend fun saveStatisticsWidgetOrder(order: List<String>) {
        dataStore.edit { preferences ->
            preferences[Keys.STATISTICS_WIDGET_ORDER] = order.joinToString(",")
        }
    }
}
