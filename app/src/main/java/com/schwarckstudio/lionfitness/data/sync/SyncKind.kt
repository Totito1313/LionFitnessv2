package com.schwarckstudio.lionfitness.data.sync

/** Una tabla de las que forman algo que se sincroniza. [key] es la columna que dice de quién es cada fila; [skip], lo que no sale del teléfono. */
class SyncTable(val name: String, val key: String, val skip: Set<String> = emptySet(), val only: String? = null)

/**
 * Lo que se sube y se baja entero, de una pieza: una rutina va con sus ejercicios y sus series, y un entrenamiento con las suyas. Así nunca
 * llega medio. El orden es el de guardarlo: lo que otros necesitan, primero.
 *
 * Las fotos de progreso no están, a propósito: no salen del teléfono.
 */
enum class SyncKind(val key: String, vararg val tables: SyncTable) {
    /** Los ejercicios que ha creado la persona. */
    EXERCISE("exercise", SyncTable("exercises", "id", skip = setOf("localMediaPath"), only = "isCustom = 1")),

    /** Lo que ha apuntado en uno del catálogo: su nota y si es favorito. */
    MARK("mark", SyncTable("exercises", "id", only = "isCustom = 0")),
    ROUTINE(
        "routine", SyncTable("routines", "id", skip = setOf("isSynced")),
        SyncTable("routine_exercise_cross_ref", "routineId"), SyncTable("routine_sets", "routineId", skip = setOf("id"))
    ),
    WEEK("week", SyncTable("weekly_routines", "id", skip = setOf("isSynced")), SyncTable("weekly_routine_routine_cross_ref", "weeklyRoutineId")),
    PROGRAM("program", SyncTable("programs", "id", skip = setOf("isSynced")), SyncTable("program_weekly_routine_cross_ref", "programId")),
    WEEK_RUN("week_run", SyncTable("weekly_routine_executions", "executionId"), SyncTable("daily_routine_completions", "executionId")),
    PROGRAM_RUN("program_run", SyncTable("program_executions", "executionId")),
    WORKOUT("workout", SyncTable("workout_sessions", "id", skip = setOf("isSynced", "updatedAt")), SyncTable("workout_sets", "sessionId", skip = setOf("id"))),
    MEASURE("measure", SyncTable("body_measurements", "metric || ':' || day")),
    JOURNAL("journal", SyncTable("journal_entries", "id")),
    VISIT("visit", SyncTable("gym_visits", "arrivedAt")),

    /** Lo que cuenta de sí misma. El correo y el plan son de la cuenta, no de aquí. */
    PROFILE("profile", SyncTable("users", "'$ME'", skip = setOf("id", "email", "tier", "photoUrl"), only = "isOnboarded = 1"));

    val root: SyncTable get() = tables.first()

    companion object {
        fun of(key: String): SyncKind? = entries.find { it.key == key }
    }
}

/** El perfil es uno por persona, lleve la cuenta que lleve. */
const val ME = "me"
