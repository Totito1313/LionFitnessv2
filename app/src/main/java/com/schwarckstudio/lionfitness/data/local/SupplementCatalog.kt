package com.schwarckstudio.lionfitness.data.local

import android.content.Context
import com.schwarckstudio.lionfitness.domain.logic.catalogOf
import com.schwarckstudio.lionfitness.domain.model.Substance
import com.schwarckstudio.lionfitness.domain.model.SubstanceFile
import com.schwarckstudio.lionfitness.util.AppLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.FileNotFoundException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

/**
 * El catálogo de suplementos. Lo escribe `scripts/suplementos/arma.py`. Mientras un profesional lo revisa, sus archivos solo van en la app de depuración y en la release armada
 * con `-Previsar`. Las medicinas y lo que no está aprobado van aparte: Google Play no admite apps que promuevan sustancias sin aprobar.
 */
@Singleton
class SupplementCatalog @Inject constructor(@ApplicationContext private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    private val files by lazy { listOfNotNull(read("supplements.json"), read("substances.json")) }

    /** Sin fichas no hay función: en lo que sube a Google Play no se enseña ni su entrada. */
    val isHere: Boolean by lazy { "supplements.json" in context.assets.list("").orEmpty() }

    fun all(): List<Substance> = files.flatMap { catalogOf(it, AppLanguage.locale.language == "en") }

    private fun read(name: String): SubstanceFile? = try {
        context.assets.open(name).bufferedReader().use { json.decodeFromString<SubstanceFile>(it.readText()) }
    } catch (e: FileNotFoundException) {
        null
    }
}
