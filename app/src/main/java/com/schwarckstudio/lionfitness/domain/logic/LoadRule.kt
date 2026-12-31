package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.util.forSearch

/**
 * Cuánto se mueve de verdad con lo que se apunta. En unas mancuernas se apunta una y se levantan dos; en unas dominadas se levanta uno mismo, y en una
 * máquina asistida lo que se apunta es la ayuda.
 */
data class LoadRule(
    /** Cuántas veces se levanta lo apuntado: dos mancuernas, dos. */
    val times: Int = 1,
    /** Qué parte del propio peso se levanta además, de 0 a 1. */
    val body: Float = 0f,
    /** Lo apuntado es lo que ayuda la máquina: resta. */
    val isHelp: Boolean = false,
    /** Primero un lado y luego el otro: se apunta uno y se hacen los dos. */
    val isSided: Boolean = false
) {
    /** Hace falta saber cuánto pesa la persona. */
    val needsBody: Boolean get() = body > 0f

    /** Los kilos de una repetición. Sin el peso de la persona, lo suyo no se inventa: no cuenta. */
    fun kilos(weight: Double, bodyKg: Double?): Double = ((bodyKg ?: 0.0) * body + if (isHelp) (if (bodyKg == null) 0.0 else -weight) else weight * times).coerceAtLeast(0.0)

    /** La marca para compararla con otras: con ayuda, menos es más. */
    fun ranked(mark: Mark): Mark = if (isHelp) mark.copy(weight = -mark.weight) else mark

    fun volume(mark: Mark, bodyKg: Double?): Double = kilos(mark.weight, bodyKg) * mark.reps * if (isSided) 2 else 1

    /** La misma regla en dos números, para el reloj: cuántas veces cuenta lo apuntado y qué se suma de la persona. Da siempre lo mismo que [volume]. */
    fun forWatch(bodyKg: Double?): Pair<Double, Double> {
        val sides = if (isSided) 2 else 1
        return when {
            !isHelp -> times.toDouble() * sides to (bodyKg ?: 0.0) * body * sides
            bodyKg == null -> 0.0 to 0.0
            else -> -1.0 * sides to bodyKg * body * sides
        }
    }

    /** «2», «2l», «b64», «b100h»: cómo se guarda lo que la persona decidió. */
    fun write(): String = buildString {
        if (body > 0f) append('b').append((body * 100).toInt()) else append(times)
        if (isHelp) append('h')
        if (isSided) append('l')
    }

    companion object {
        private val Written = Regex("(?:b(\\d{1,3})|(\\d))(h?)(l?)")

        fun read(saved: String?): LoadRule? = saved?.let(Written::matchEntire)?.destructured?.let { (body, times, help, sided) ->
            LoadRule(times.toIntOrNull()?.coerceIn(1, 4) ?: 1, ((body.toIntOrNull() ?: 0) / 100f).coerceIn(0f, 1f), help.isNotEmpty(), sided.isNotEmpty())
        }

        /** [saved] manda: es lo que dijo la persona. Si no, se deduce del ejercicio. */
        fun of(saved: String?, id: String, name: String, equipment: String, measure: Measure): LoadRule = read(saved) ?: guess(id, name, equipment, measure)

        private fun guess(id: String, name: String, equipment: String, measure: Measure): LoadRule {
            if (!measure.hasReps) return LoadRule()
            val words = "${id.replace('_', ' ')} ${name.forSearch()}"
            val sided = OneSide.containsMatchIn(words)
            val body = OwnWeight.firstOrNull { it.first.containsMatchIn(words) }?.second ?: 0f
            return when {
                equipment == "assisted" -> LoadRule(body = 1f, isHelp = true)
                // Con lastre o sin él, lo que manda es el cuerpo
                measure == Measure.BODYWEIGHT -> LoadRule(body = if (equipment.contains("band")) 0f else body, isSided = sided)
                equipment == "dumbbell" || equipment == "kettlebell" -> LoadRule(times = if (sided || SingleBell.containsMatchIn(words)) 1 else 2, isSided = sided)
                else -> LoadRule(isSided = sided)
            }
        }

        /** Se hace de un lado cada vez. Las zancadas alternas cuentan todas sus repeticiones, así que no están. */
        private val OneSide = Regex(
            "\\bone arm|\\bsingle arm|\\bone hand|\\bsingle leg|\\bone leg|\\ba una (mano|pierna)|\\bun brazo|split squat|bulgara|pistol|step ups?\\b|\\bconcentra|side bend|flexion lateral|external rotation|rotacion externa|pallof|" +
                "one side|unilateral|kickback cable|windmill|turkish|cross body"
        )

        /** Una sola pesa, aunque sea a dos manos. */
        private val SingleBell = Regex(
            "goblet|pullover|plie|sumo|swing|dumbbell triceps extension|extension de triceps (con|sobre)|frances (a dos|de pie)|plate|russian twist|giros? rusos|wood ?chop|lenador|figure 8|halo|hip thrust|puente|crunch|sit up"
        )

        /**
         * Qué parte del cuerpo se mueve. Lo de las flexiones está medido (Ebben y otros, 2011: 64 % normales, 41 a 55 % con las manos en alto, 70 a 74 % con los pies en alto); lo
         * demás es aproximado. Donde no se sabe, no se cuenta.
         */
        private val OwnWeight = listOf(
            Regex("incline push ?up|flexiones inclinadas") to 0.5f,
            Regex("decline push ?up|pies elevados|handstand|pino") to 0.72f,
            Regex("push ?up|pushups?|flexiones") to 0.64f,
            Regex("bench dip|fondos en banco") to 0.6f,
            Regex("pull ?up|pullups?|chin ?ups?|sternum chin|grip chin|side chins|muscle up|dominada|\\bdips?\\b|fondos|rope climb|trepar") to 1f,
            Regex("inverted row|suspended row|remo invertido|remo en suspension") to 0.6f,
            Regex("sissy|squat|sentadilla|lunge|zancada|step ups?|pistol") to 0.7f
        )
    }
}

/** El peso de la persona en un día: el último de antes o, si aún no se había pesado, el primero de después. */
class BodyWeights(measured: Map<Long, Double>, private val usual: Double? = null) {
    private val days = measured.toSortedMap()

    fun on(epochDay: Long): Double? = days.headMap(epochDay + 1).let { before -> if (before.isEmpty()) days.values.firstOrNull() else before.getValue(before.lastKey()) } ?: usual
}
