package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.inLanguage

/** Trabajar con el reloj y no por series sueltas. */
enum class IntervalKind(val key: String, private val es: String, private val en: String, private val noteEs: String, private val noteEn: String) {
    /** Cada minuto se empieza una serie; lo que sobre es el descanso. */
    Emom("emom", "Cada minuto", "Every minute", "Empiezas una serie en cada vuelta del reloj y descansas lo que te sobre. Se le llama EMOM.", "You start a set at every turn of the clock and rest whatever is left. It is called EMOM."),
    /** Todas las vueltas que salgan antes de que se acabe el tiempo. */
    Amrap("amrap", "Contra el reloj", "Against the clock", "Todas las vueltas que te salgan antes de que se acabe el tiempo. Se le llama AMRAP.", "As many rounds as you can before time runs out. It is called AMRAP."),
    /** Un rato a tope y otro parado, varias veces. */
    Tabata("tabata", "A intervalos", "Intervals", "Un rato a tope y otro parado, varias veces. Con 20 y 10 segundos es un Tabata.", "Go all out, stop, and repeat. With 20 and 10 seconds it is a Tabata.");

    val label: String get() = inLanguage(es, en)
    val note: String get() = inLanguage(noteEs, noteEn)
}

/** En qué punto va: la vuelta, desde 0; si se trabaja o se descansa, y lo que queda de ese trozo. */
data class IntervalMoment(val round: Int, val isWork: Boolean, val secondsLeft: Int, val phaseSeconds: Int, val isDone: Boolean = false)

/**
 * Un trabajo por tiempo. [workSeconds] es lo que dura cada vuelta; en [IntervalKind.Amrap], todo él, que es de una sola. [restSeconds], lo que se para entre
 * dos vueltas en [IntervalKind.Tabata].
 */
data class Interval(val kind: IntervalKind, val rounds: Int, val workSeconds: Int, val restSeconds: Int = 0) {
    private val lap: Int get() = workSeconds + restSeconds

    /** Después de la última vuelta ya no se descansa. */
    val totalSeconds: Int get() = rounds * lap - restSeconds

    fun at(elapsed: Int): IntervalMoment {
        if (elapsed >= totalSeconds) return IntervalMoment(rounds - 1, isWork = false, secondsLeft = 0, phaseSeconds = workSeconds, isDone = true)
        val round = elapsed.coerceAtLeast(0) / lap
        val inside = elapsed.coerceAtLeast(0) % lap
        return if (inside < workSeconds) IntervalMoment(round, true, workSeconds - inside, workSeconds) else IntervalMoment(round, false, lap - inside, restSeconds)
    }

    /** Cuántas vueltas se han acabado de trabajar a esa altura. En [IntervalKind.Amrap] las cuenta la persona. */
    fun finishedAt(elapsed: Int): Int = if (kind == IntervalKind.Amrap) 0 else (0 until rounds).count { elapsed >= it * lap + workSeconds }

    /** De quién es una vuelta cuando se reparten entre los [members] de una superserie. */
    fun memberOf(round: Int, members: Int): Int = if (members <= 1) 0 else round % members

    /** Las series que le tocan a cada uno. */
    fun setsOf(member: Int, members: Int): Int = if (kind == IntervalKind.Amrap) 1 else (0 until rounds).count { memberOf(it, members) == member }

    /** «emom:10x60», «amrap:1x600», «tabata:8x20/10»: cómo se guarda. */
    fun write(): String = "${kind.key}:${rounds}x$workSeconds" + if (restSeconds > 0) "/$restSeconds" else ""

    companion object {
        private val Written = Regex("([a-z]+):(\\d{1,3})x(\\d{1,4})(?:/(\\d{1,3}))?")

        fun read(saved: String?): Interval? = saved?.let(Written::matchEntire)?.destructured?.let { (key, rounds, work, rest) ->
            val kind = IntervalKind.entries.find { it.key == key } ?: return null
            Interval(kind, rounds.toInt(), work.toInt(), rest.toIntOrNull() ?: 0).takeIf { it.rounds > 0 && it.workSeconds > 0 }
        }

        /** Por dónde se empieza al elegir una. */
        fun usual(kind: IntervalKind): Interval = when (kind) {
            IntervalKind.Emom -> Interval(kind, 10, 60)
            IntervalKind.Amrap -> Interval(kind, 1, 10 * 60)
            IntervalKind.Tabata -> Interval(kind, 8, 20, 10)
        }
    }
}
