package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.util.forSearch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/** De qué app viene un historial. */
enum class HistorySource(val label: String) { Strong("Strong"), Hevy("Hevy") }

/** Una serie de otra app. [weight], en la unidad del archivo; lo demás, en segundos y metros. */
data class ImportedSet(val type: SetType, val weight: Double, val reps: Int, val seconds: Int?, val meters: Double?, val rpe: Float?)

data class ImportedExercise(val name: String, val sets: List<ImportedSet>, val superset: String? = null)

data class ImportedWorkout(val name: String, val start: LocalDateTime, val seconds: Long, val note: String?, val exercises: List<ImportedExercise>)

/** [inPounds]: si el archivo dice en qué van los pesos; null si no lo dice y hay que preguntarlo. */
data class ImportedHistory(val source: HistorySource, val workouts: List<ImportedWorkout>, val inPounds: Boolean?) {
    /** Los nombres distintos, del que más series tiene al que menos. */
    val names: List<String> by lazy { workouts.flatMap { it.exercises }.groupBy { it.name }.mapValues { (_, all) -> all.sumOf { it.sets.size } }.entries.sortedByDescending { it.value }.map { it.key } }

    /** En qué se mide un ejercicio que aquí no existe, por lo que se apuntó de él. */
    fun measureOf(name: String): Measure {
        val sets = workouts.flatMap { it.exercises }.filter { it.name == name }.flatMap { it.sets }
        return when {
            sets.any { (it.meters ?: 0.0) > 0 } -> Measure.DISTANCE
            sets.any { it.weight > 0 && it.reps > 0 } -> Measure.WEIGHT
            sets.any { it.reps > 0 } -> Measure.BODYWEIGHT
            sets.any { (it.seconds ?: 0) > 0 } -> Measure.TIME
            else -> Measure.WEIGHT
        }
    }
}

/** Lee el historial que exportan Strong y Hevy. Las dos dan una fila por serie, con las columnas en inglés. */
object HistoryImport {
    private const val METERS_PER_MILE = 1609.344

    /** Null si no es de ninguna de las dos, o si no trae ningún entrenamiento. */
    fun read(text: String): ImportedHistory? {
        val rows = table(text.removePrefix("\uFEFF"))
        val header = rows.firstOrNull()?.map { it.trim().lowercase() } ?: return null
        val body = rows.drop(1).filter { row -> row.any { it.isNotBlank() } }
        val history = when {
            "exercise_title" in header && "start_time" in header -> hevy(header, body)
            "exercise name" in header && "set order" in header -> strong(header, body)
            else -> null
        }
        return history?.takeIf { it.workouts.isNotEmpty() }
    }

    private class Row(private val header: List<String>, private val cells: List<String>) {
        /** La primera columna que se llame así o empiece así. */
        operator fun get(vararg names: String): String? =
            names.firstNotNullOfOrNull { name -> header.indexOf(name).takeIf { it >= 0 } ?: header.indexOfFirst { it.startsWith("$name (") }.takeIf { it >= 0 } }?.let(cells::getOrNull)?.trim()?.ifEmpty { null }

        fun number(vararg names: String): Double? = get(*names)?.replace(',', '.')?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    }

    private fun strong(header: List<String>, body: List<List<String>>): ImportedHistory {
        val weightColumn = header.find { it.startsWith("weight (") }
        val rows = body.map { Row(header, it) }
        val unit = rows.firstNotNullOfOrNull { it["weight unit"] } ?: weightColumn?.substringAfter('(')?.substringBefore(')')
        val milesInHeader = header.any { it.startsWith("distance (mi") }
        val workouts = rows.filter { it["date"] != null }.groupBy { it["date"]!! to it["workout name"] }.mapNotNull { (key, all) ->
            val start = dateOf(key.first) ?: return@mapNotNull null
            ImportedWorkout(
                key.second ?: return@mapNotNull null, start, secondsOf(all.firstNotNullOfOrNull { it["duration", "workout duration"] }), all.firstNotNullOfOrNull { it["workout notes"] },
                all.exercises("exercise name") { row ->
                    // «Rest Timer» y «Note» también ocupan una fila, y no son series
                    val type = when (row["set order"]?.uppercase()) {
                        null -> return@exercises null
                        "W" -> SetType.WARMUP
                        "D" -> SetType.DROP_SET
                        "F" -> SetType.FAILURE
                        else -> if (row["set order"]!!.toDoubleOrNull() != null) SetType.NORMAL else return@exercises null
                    }
                    val distance = row.number("distance")?.takeIf { it > 0 }
                    val scale = when (row["distance unit"]?.lowercase()) { "km" -> 1000.0; "mi" -> METERS_PER_MILE; "m" -> 1.0; else -> if (milesInHeader) METERS_PER_MILE else if (header.any { it == "distance (meters)" || it == "distance (m)" }) 1.0 else 1000.0 }
                    ImportedSet(type, row.number("weight") ?: 0.0, row.number("reps")?.toInt() ?: 0, row.number("seconds")?.toInt()?.takeIf { it > 0 }, distance?.times(scale), rpeOf(row.number("rpe")))
                }
            )
        }
        return ImportedHistory(HistorySource.Strong, workouts.done(), unit?.lowercase()?.let { it.startsWith("lb") })
    }

    private fun hevy(header: List<String>, body: List<List<String>>): ImportedHistory {
        val rows = body.map { Row(header, it) }
        val inPounds = "weight_lbs" in header || "weight_lb" in header
        val inMiles = "distance_miles" in header
        val workouts = rows.filter { it["start_time"] != null }.groupBy { it["start_time"]!! to it["title"] }.mapNotNull { (key, all) ->
            val start = dateOf(key.first) ?: return@mapNotNull null
            val end = all.firstNotNullOfOrNull { it["end_time"] }?.let(::dateOf)
            ImportedWorkout(
                key.second ?: "Hevy", start, end?.let { java.time.Duration.between(start, it).seconds.coerceAtLeast(0) } ?: 0, all.firstNotNullOfOrNull { it["description"] },
                all.exercises("exercise_title", "superset_id") { row ->
                    val type = when (row["set_type"]?.lowercase()) { "warmup" -> SetType.WARMUP; "dropset" -> SetType.DROP_SET; "failure" -> SetType.FAILURE; else -> SetType.NORMAL }
                    val distance = row.number("distance_km", "distance_miles")?.takeIf { it > 0 }
                    ImportedSet(type, row.number("weight_kg", "weight_lbs", "weight_lb") ?: 0.0, row.number("reps")?.toInt() ?: 0, row.number("duration_seconds")?.toInt()?.takeIf { it > 0 }, distance?.times(if (inMiles) METERS_PER_MILE else 1000.0), rpeOf(row.number("rpe")))
                }
            )
        }
        return ImportedHistory(HistorySource.Hevy, workouts.done(), inPounds)
    }

    /** Las filas de un entreno, por ejercicio y en su orden. Los que no llevan ninguna serie hecha no se traen. */
    private inline fun List<Row>.exercises(name: String, superset: String? = null, set: (Row) -> ImportedSet?): List<ImportedExercise> =
        filter { it[name] != null }.groupBy { it[name]!! }.map { (title, rows) ->
            ImportedExercise(title, rows.mapNotNull { set(it) }.filter { it.reps > 0 || (it.seconds ?: 0) > 0 || (it.meters ?: 0.0) > 0 }, superset?.let { rows.first()[it] })
        }.filter { it.sets.isNotEmpty() }

    private fun List<ImportedWorkout>.done() = filter { it.exercises.isNotEmpty() }.sortedBy { it.start }

    private fun rpeOf(value: Double?): Float? = value?.toFloat()?.takeIf { it in 1f..10f }

    private val Exact = listOf("yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM-dd'T'HH:mm:ss", "dd/MM/yyyy HH:mm", "yyyy/MM/dd HH:mm:ss").map { DateTimeFormatter.ofPattern(it, Locale.ROOT) }
    private val Told = Regex("(\\d{1,2})\\s+(?:de\\s+)?(\\p{L}{3,})\\.?\\s+(?:de\\s+)?(\\d{4}),?\\s+(\\d{1,2}):(\\d{2})")
    private val ToldAmerican = Regex("(\\p{L}{3,})\\.?\\s+(\\d{1,2}),\\s+(\\d{4}),?\\s+(\\d{1,2}):(\\d{2})(?::\\d{2})?\\s*([ap]m)?", RegexOption.IGNORE_CASE)

    /** Los meses por sus tres primeras letras, en los idiomas de Hevy que las cambian. */
    private val Months = listOf("jan ene gen", "feb fev", "mar mär", "apr abr avr", "may mai mag", "jun giu", "jul lug", "aug ago aou", "sep set", "oct out okt ott", "nov", "dec dic dez déc").map { it.forSearch().split(' ') }

    private fun month(name: String): Int? {
        val start = name.forSearch()
        // En francés, juin y juillet empiezan igual
        if (start.startsWith("juin")) return 6
        if (start.startsWith("juil")) return 7
        return Months.indexOfFirst { start.take(3) in it }.takeIf { it >= 0 }?.plus(1)
    }

    internal fun dateOf(text: String): LocalDateTime? {
        val clean = text.trim()
        Exact.forEach { format -> try { return LocalDateTime.parse(clean, format) } catch (_: DateTimeParseException) { } }
        return try {
            Told.find(clean)?.destructured?.let { (day, name, year, hour, minute) -> month(name)?.let { LocalDateTime.of(year.toInt(), it, day.toInt(), hour.toInt(), minute.toInt()) } }
                ?: ToldAmerican.find(clean)?.destructured?.let { (name, day, year, hour, minute, half) ->
                    val at = hour.toInt() % (if (half.isEmpty()) 24 else 12) + if (half.equals("pm", ignoreCase = true)) 12 else 0
                    month(name)?.let { LocalDateTime.of(year.toInt(), it, day.toInt(), at, minute.toInt()) }
                }
        } catch (_: java.time.DateTimeException) {
            null
        }
    }

    /** «1h 2m», «55min», «45s» o los segundos de golpe. */
    internal fun secondsOf(text: String?): Long {
        val clean = text?.trim()?.lowercase() ?: return 0
        clean.toLongOrNull()?.let { return it }
        return Regex("(\\d+)\\s*([hms])").findAll(clean).sumOf { found -> found.groupValues[1].toLong() * when (found.groupValues[2]) { "h" -> 3600; "m" -> 60; else -> 1 } }
    }

    /** Las celdas de una hoja, con sus comillas y sus saltos de línea dentro. Se separan con coma o con punto y coma. */
    internal fun table(text: String): List<List<String>> {
        val first = text.lineSequence().firstOrNull().orEmpty()
        val separator = if (first.count { it == ';' } > first.count { it == ',' }) ';' else ','
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val cell = StringBuilder()
        var quoted = false
        var at = 0
        fun endCell() { row.add(cell.toString()); cell.setLength(0) }
        fun endRow() { endCell(); rows.add(row); row = mutableListOf() }
        while (at < text.length) {
            val char = text[at]
            when {
                quoted && char == '"' && text.getOrNull(at + 1) == '"' -> { cell.append('"'); at++ }
                char == '"' -> quoted = !quoted
                quoted -> cell.append(char)
                char == separator -> endCell()
                char == '\n' -> endRow()
                char != '\r' -> cell.append(char)
            }
            at++
        }
        if (cell.isNotEmpty() || row.isNotEmpty()) endRow()
        return rows
    }
}
