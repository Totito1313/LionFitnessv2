package com.schwarckstudio.lionfitness.data.local

import android.content.Context
import com.schwarckstudio.lionfitness.domain.logic.CompetitorTable
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

/** Lo que levantan quienes compiten, de OpenPowerlifting. Viene con la app: no hace falta conexión. */
@Singleton
class CompetitorData @Inject constructor(@ApplicationContext private val context: Context) {
    val table: CompetitorTable by lazy { context.assets.open("competitors.json").bufferedReader().use { Json.decodeFromString(it.readText()) } }
}
