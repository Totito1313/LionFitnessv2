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

    /** El pulso, del reloj al teléfono, mientras se entrena. Es un aviso que no se guarda: el de hace un rato no le sirve a nadie. */
    const val BEAT = "/watch/beat"

    /** El enlace que abre la app del reloj desde el teléfono. */
    const val OPEN = "lionfitness://watch"

    /** Los ajustes del reloj, uno por aparato, como el entreno en marcha. */
    const val LOOKS_PHONE = "/watch/looks/phone"
    const val LOOKS_WATCH = "/watch/looks/watch"

    /** La batería y la versión, del reloj al teléfono. */
    const val STATE = "/watch/state"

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
    /**
     * Lo que se mueve de verdad en una repetición: lo apuntado, [times] veces, más [extra] kilos de la propia persona. Dos mancuernas son dos; unas dominadas, uno mismo; en una máquina
     * asistida lo apuntado resta. Lo decide el teléfono, y aquí solo se echa la cuenta, para que los dos digan los mismos kilos.
     */
    val times: Double = 1.0,
    val extra: Double = 0.0,
    /** Se apunta una y se levantan dos: «9 kg c/u». */
    val isEach: Boolean = false,
    /** A dónde se quiere llegar en este ejercicio, si se ha dicho. */
    val goalWeight: Double = 0.0,
    val goalReps: Int = 0,
    val sets: List<WatchSet> = emptyList()
) {
    fun moved(weight: Double, reps: Int): Double = (extra + weight * times).coerceAtLeast(0.0) * reps
}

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
    val name: String, val color: Int, val parts: Map<String, Float> = emptyMap(), val isBack: Boolean = false, val exercises: Int = 0, val minutes: Int = 0, val isDone: Boolean = false,
    /** Los que se movieron o, si aún no toca, los de la última vez. */
    val kilos: Double = 0.0
)

/** La semana entera, de lunes a domingo; null es descanso. Con el nombre de la rutina semanal que se sigue y, si la pone un programa, cuál y por dónde va. */
@Serializable
data class WatchWeek(
    val days: List<WatchDay?>, val name: String? = null, val program: String? = null, val programWeek: Int = 0, val programWeeks: Int = 0, val kilos: Double = 0.0, val sets: Int = 0, val minutes: Int = 0
) {
    val done: Int get() = days.count { it?.isDone == true }
    val planned: Int get() = days.count { it != null }
}

/** Cómo va la persona, para los widgets del reloj. */
@Serializable
data class WatchStats(
    /** Semanas seguidas entrenando. */
    val streak: Int = 0,
    /** Los kilos de cada semana, de la más vieja a esta. */
    val kilos: List<Double> = emptyList(),
    /** Cuánto se trabajó cada músculo esta semana, comparado con el que más: de 0 a 1. */
    val body: Map<String, Float> = emptyMap(),
    val record: WatchRecord? = null,
    /** Las series de cada semana, de la más vieja a esta. */
    val sets: List<Int> = emptyList(),
    /** Lo que se movió cada día del mes de [heatMonth], del uno en adelante: 0, nada; 4, lo que más. */
    val heat: List<Int> = emptyList(),
    /** De qué mes es [heat], en meses desde el año cero: el reloj puede pasar de mes antes de que el teléfono le mande otro. */
    val heatMonth: Int = 0
)

/** La última marca que se superó. [day], en días desde 1970. */
@Serializable
data class WatchRecord(val exercise: String, val weight: Double, val reps: Int, val seconds: Int? = null, val day: Long = 0, val parts: Map<String, Float> = emptyMap(), val isBack: Boolean = false, val color: Int = 0)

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
    val week: WatchWeek? = null,
    /** El pulso máximo que se le supone a la persona, para las zonas. */
    val topPulse: Int = PulseZone.UsualTop,
    val stats: WatchStats = WatchStats(),
    /** La persona lee los pesos en libras. Aquí van siempre en kilos. */
    val isPounds: Boolean = false,
    /** Los ejercicios que se hicieron hace menos, para el entreno libre: con las series y los números de la última vez. */
    val recentExercises: List<WatchExercise> = emptyList(),
    /** El color de un entreno sin rutina. */
    val freeColor: Int = 0xFF2468F2.toInt()
) {
    val today: WatchRoutine? get() = routines.find { it.id == todayId }

    /** Lo que se puede hacer sin preguntarle al teléfono: primero lo último que se hizo, luego lo que llevan las rutinas. */
    val pickable: List<WatchExercise> get() = (recentExercises + routines.flatMap { it.exercises }).filter { it.sets.isNotEmpty() }.distinctBy { it.id }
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
    val calories: Int = 0,
    /** Los kilos que se movieron, con lo que de verdad pesa cada ejercicio ([WatchExercise.moved]). */
    val moved: Double? = null,
    /** Los segundos en cada zona de pulso, de la primera a la última. Vacío, sin pulso. */
    val zones: List<Long> = emptyList(),
    /** La curva del pulso. Vacía, sin pulso o si viene de una versión que no la guardaba. */
    val line: PulseLine = PulseLine()
) {
    val kilos: Double get() = moved ?: sets.filter { it.type != WatchSet.WARMUP }.sumOf { it.weight * it.reps }
}

/** Una lectura del pulso, y las calorías que lleva el entreno. */
@Serializable
data class WatchBeat(val beats: Int, val calories: Int = 0, val at: Long = 0)
