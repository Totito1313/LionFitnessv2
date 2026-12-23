package com.schwarckstudio.lionfitness.domain.logic

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Qué aconseja la app y con qué criterios. Se apaga y se cambia en Administración. */
@Serializable
data class CoachRules(
    val enabled: Boolean = true,
    /** Qué peso probar en cada ejercicio. */
    val loads: Boolean = true,
    val load: LoadRules = LoadRules(),
    /** Consejos de descanso y de vuelta. */
    val rests: Boolean = true,
    val rest: RestRules = RestRules(),
    /** Rutinas hechas para lo que falta. */
    val routines: Boolean = true,
    val routine: RoutineRules = RoutineRules(),
    /** Consejos de la semana y del mes. */
    val tips: Boolean = true,
    val tip: TipRules = TipRules()
) {
    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** Lo que no se entienda vuelve a lo de fábrica: un criterio mal guardado no deja la app sin abrir. */
        fun read(saved: String?): CoachRules = saved?.let { runCatching { json.decodeFromString<CoachRules>(it) }.getOrNull() } ?: CoachRules()

        fun write(rules: CoachRules): String? = if (rules == CoachRules()) null else json.encodeToString(rules)
    }
}
