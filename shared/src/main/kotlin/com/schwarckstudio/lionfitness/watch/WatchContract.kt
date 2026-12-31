package com.schwarckstudio.lionfitness.watch

import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Por dónde se hablan el teléfono y el reloj. Los datos se quedan hasta que el otro aparece; los avisos, no. */
object WatchPaths {
    /** Lo dice la app del reloj en su `wear.xml`: así el teléfono sabe que está puesta. */
    const val CAPABILITY_WATCH = "lionfitness_watch"

    /** Del teléfono al reloj: las rutinas y lo que toca. */
    const val PLAN = "/watch/plan"

    /** Del reloj al teléfono: un entreno terminado, cada uno en su sitio. Quien lo borra es el teléfono, cuando ya lo guardó. */
    const val DONE = "/watch/done"
    const val BODY = "body"
    const val STAMP = "at"

    /** El entreno en marcha, uno por aparato: cada uno escribe el suyo y lee el del otro. */
    const val LIVE = "/watch/live"
    const val LIVE_PHONE = "$LIVE/phone"
    const val LIVE_WATCH = "$LIVE/watch"

    fun done(workoutId: String) = "$DONE/$workoutId"
}

val WatchJson = Json { ignoreUnknownKeys = true; encodeDefaults = false }

/** Comprimido, que el sistema corta los envíos a los 100 KB y con muchas rutinas se llega. */
fun packed(text: String): ByteArray = ByteArrayOutputStream().also { out -> GZIPOutputStream(out).use { it.write(text.encodeToByteArray()) } }.toByteArray()

/** Lee lo comprimido y también lo que venga sin comprimir. */
fun unpacked(bytes: ByteArray): String =
    if (bytes.size > 2 && bytes[0] == 0x1f.toByte() && bytes[1] == 0x8b.toByte()) GZIPInputStream(bytes.inputStream()).use { it.readBytes() }.decodeToString() else bytes.decodeToString()

/** En qué se mide un ejercicio, con los mismos nombres que en el teléfono. */
@Serializable
enum class WatchMeasure {
    WEIGHT, BODYWEIGHT, TIME, DISTANCE;

    val hasReps: Boolean get() = this == WEIGHT || this == BODYWEIGHT
}

/** Una serie como la pide la rutina, con el peso y las repeticiones de los que partir ya resueltos. */
@Serializable
data class WatchSet(
    val number: Int,
    val type: String = NORMAL,
    val weight: Double = 0.0,
    val reps: Int = 0,
    val seconds: Int? = null,
    val meters: Double? = null,
    /** «8-12» u «8», si la rutina lo pide. */
    val asked: String? = null,
    /** Lo que se descansa después; null es lo de siempre. */
    val rest: Int? = null,
    /** Lo que se hizo la última vez en esta misma serie. */
    val lastWeight: Double? = null,
    val lastReps: Int? = null
) {
    /** De cuántas repeticiones a cuántas se piden: «8-12» o «8» o, si la rutina no dice nada, las de siempre. */
    val goal: IntRange? get() = asked?.split('-')?.mapNotNull { it.trim().toIntOrNull() }?.takeIf { it.isNotEmpty() }?.let { it.first()..it.last() } ?: reps.takeIf { it > 0 }?.let { it..it }


    companion object {
        const val NORMAL = "NORMAL"
        const val WARMUP = "WARMUP"
    }
}

@Serializable
data class WatchExercise(
    val id: String,
    val name: String,
    /** Su dibujo, por el nombre que tiene en la app. */
    val figure: String,
    val measure: WatchMeasure = WatchMeasure.WEIGHT,
    /** De cuánto en cuánto sube el peso. */
    val step: Double = 2.5,
    /** Lo que pesa la barra, si va con discos. */
    val bar: Double? = null,
    /** Los seguidos con el mismo grupo se hacen en superserie. */
    val superset: String? = null,
    /** Si la muñeca se mueve lo bastante para contar las repeticiones. */
    val counts: Boolean = false,
    /** Lo que trabaja, para dibujarlo, y si se ve por la espalda. */
    val parts: Map<String, Float> = emptyMap(),
    val isBack: Boolean = false,
    val sets: List<WatchSet> = emptyList()
)

@Serializable
data class WatchRoutine(
    val id: String,
    val name: String,
    /** El color del cartel, ya resuelto por el teléfono. */
    val color: Int,
    val figure: String,
    val minutes: Int = 0,
    /** El último día que se hizo, en días desde 1970. */
    val lastDay: Long? = null,
    /** Qué partes del cuerpo se encienden en el cartel, de 0 a 1, y por qué lado y en qué cuerpo se ven. */
    val parts: Map<String, Float> = emptyMap(),
    val isBack: Boolean = false,
    val isWoman: Boolean = false,
    /** Los kilos de la última vez. */
    val lastKilos: Double = 0.0,
    val isFavorite: Boolean = false,
    /** Viene con la app: no es de las suyas hasta que la guarda en el teléfono. */
    val isReady: Boolean = false,
    val exercises: List<WatchExercise> = emptyList()
) {
    val sets: Int get() = exercises.sumOf { it.sets.size }
}

/** Un día de la semana: lo que se hizo o, si aún no, lo que toca. */
@Serializable
data class WatchDay(
    val name: String, val color: Int, val parts: Map<String, Float> = emptyMap(), val isBack: Boolean = false, val exercises: Int = 0, val minutes: Int = 0, val isDone: Boolean = false
)

/** La semana entera, de lunes a domingo; null es descanso. Con el nombre de la rutina semanal que se sigue y, si la pone un programa, cuál y por dónde va. */
@Serializable
data class WatchWeek(
    val days: List<WatchDay?>, val name: String? = null, val program: String? = null, val programWeek: Int = 0, val programWeeks: Int = 0, val kilos: Double = 0.0, val sets: Int = 0, val minutes: Int = 0
) {
    val done: Int get() = days.count { it?.isDone == true }
    val planned: Int get() = days.count { it != null }
}

/** Un entreno ya guardado, para el historial pequeño del reloj. */
@Serializable
data class WatchPast(
    val id: String, val name: String, val color: Int, val figure: String, val startedAt: Long, val minutes: Int, val kilos: Double, val sets: Int, val records: Int = 0, val lines: List<WatchPastLine> = emptyList()
)

/** Lo que se hizo de un ejercicio: cuántas series y la mejor. */
@Serializable
data class WatchPastLine(val name: String, val figure: String, val sets: Int, val weight: Double = 0.0, val reps: Int = 0, val seconds: Int? = null, val isRecord: Boolean = false, val counted: Boolean = false)

/** Todo lo que el reloj sabe sin preguntar. */
@Serializable
data class WatchPlan(
    val sentAt: Long,
    val routines: List<WatchRoutine> = emptyList(),
    /** La que toca hoy, si toca alguna y no está hecha. */
    val todayId: String? = null,
    /** De lunes a domingo, si se entrenó. */
    val trained: List<Boolean> = emptyList(),
    /** En qué semana está contado: pasada esa, no vale. En días desde 1970, el lunes. */
    val monday: Long = 0,
    /** Los días que pide el plan. */
    val planned: Int? = null,
    val restSeconds: Int = 90,
    /** Si se pregunta cuántas más se podían. */
    val asksEffort: Boolean = true,
    /** Los discos que tiene la persona, de más a menos. */
    val plates: List<Double> = DefaultPlates,
    /** Los últimos entrenos, del más nuevo al más viejo. */
    val recent: List<WatchPast> = emptyList(),
    val week: WatchWeek? = null
) {
    val today: WatchRoutine? get() = routines.find { it.id == todayId }
}

/** Una serie hecha, como la guarda el teléfono. */
@Serializable
data class DoneSet(
    val exerciseId: String,
    val number: Int,
    val type: String = WatchSet.NORMAL,
    val weight: Double = 0.0,
    val reps: Int = 0,
    val seconds: Int? = null,
    val meters: Double? = null,
    /** Del 1 al 10, como en el teléfono. */
    val rpe: Float? = null,
    val at: Long = 0,
    val pulse: Int? = null,
    val superset: String? = null,
    /** Las repeticiones las contó el reloj y la persona no las cambió. */
    val counted: Boolean = false
)

/** Un entreno terminado en el reloj. */
@Serializable
data class DoneOnWatch(
    val id: String,
    val routineId: String? = null,
    val name: String,
    val startedAt: Long,
    val endedAt: Long,
    /** Sin contar las pausas. */
    val seconds: Long,
    val sets: List<DoneSet>,
    val averagePulse: Int = 0,
    val topPulse: Int = 0,
    val calories: Int = 0
) {
    val kilos: Double get() = sets.filter { it.type != WatchSet.WARMUP }.sumOf { it.weight * it.reps }
}
