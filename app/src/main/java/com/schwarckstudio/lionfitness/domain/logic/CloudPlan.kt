package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.inLanguage
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** La nube que tiene una persona, como la dice el servidor. [until], hasta cuándo, en milisegundos; null, para siempre. */
@Serializable
data class CloudPlan(val product: String, val status: String, val until: Long? = null) {

    /** Sin red se cree lo último que se supo, hasta su fecha: quien pagó no se queda fuera por estar en un sótano. */
    fun isActive(now: Long): Boolean = status in Alive && (until == null || until > now)

    val label: String
        get() = when (product) {
            "monthly" -> inLanguage("Mensual", "Monthly")
            "quarterly" -> inLanguage("Trimestral", "Quarterly")
            "yearly" -> inLanguage("Anual", "Yearly")
            "lifetime" -> inLanguage("Para siempre", "Lifetime")
            else -> inLanguage("Regalo", "Gift")
        }

    companion object {
        private val Alive = setOf("trial", "active", "grace")
        private val json = Json { ignoreUnknownKeys = true }

        fun read(saved: String?): CloudPlan? = saved?.let { runCatching { json.decodeFromString<CloudPlan>(it) }.getOrNull() }

        fun write(plan: CloudPlan): String = json.encodeToString(plan)
    }
}
