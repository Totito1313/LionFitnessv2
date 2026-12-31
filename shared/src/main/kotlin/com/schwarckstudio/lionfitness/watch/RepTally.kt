package com.schwarckstudio.lionfitness.watch

import kotlin.math.abs

/** Una foto de la cuenta: las seguras, las que solo lo parecen y si ya se cerró. */
data class RepSeen(val reps: Int, val maybe: Int, val isOver: Boolean)

/**
 * Lo contado en lo que va de serie, vez tras vez. [RepCounter] mira cada vez desde cero, y el gesto de dejar el peso puede hacerle dudar de lo que ya tenía claro; aquí no se olvida: una cuenta
 * segura solo sube, y se cierra cuando la muñeca lleva un rato sin otra repetición. Lo que venga después se cuenta aparte y no se suma: son otra tanda, o alguien hablando.
 */
class RepTally(private val goal: IntRange? = null) {
    var reps = 0
        private set
    /** Ya se cerró una cuenta: lo siguiente solo la cambia si se parece más a la serie que tocaba. */
    var isOver = false
        private set
    /** Las que se ven sin tenerlo claro todavía: para enseñar que está atento. */
    var maybe = 0
        private set
    private var closed = 0
    /** Las que ya se llevaban cuando se paró a respirar. */
    private var base = 0
    private var since = Long.MIN_VALUE
    private var lastAt = 0L
    private var each = 0L

    val seen: RepSeen get() = RepSeen(reps, maybe, isOver)

    /** Todo lo que se ha movido la muñeca, hasta ahora. Devuelve si hay algo nuevo que enseñar. */
    fun hear(motions: List<Motion>): Boolean {
        if (motions.isEmpty()) return false
        val from = if (motions.first().millis >= since) 0 else motions.indexOfFirst { it.millis >= since }.let { if (it < 0) motions.size else it }
        return take(RepCounter.count(motions.subList(from, motions.size)), motions.last().millis)
    }

    /** Lo que se ve en [now]. Devuelve si hay algo nuevo que enseñar. */
    fun take(seen: RepCount, now: Long): Boolean {
        val isResting = seen.quiet >= RepCount.quietFor(seen.each)
        val before = maybe
        maybe = if (isResting) 0 else seen.reps
        if (isOver) {
            if (isResting || !seen.isSure) return maybe != before && maybe > 1
            // Un respiro a mitad de serie y a seguir: al mismo ritmo y sin haber llegado a lo que tocaba, es la misma
            val began = now - seen.quiet - seen.each * (seen.reps - 1)
            val goesOn = began - lastAt < Breath && abs(seen.each - each) < each * 0.4 && (goal == null || closed < goal.last)
            if (!goesOn && !prefers(seen.reps)) return false
            base = if (goesOn) closed else 0
            isOver = false
            return grow(seen, now)
        }
        // Empezar pide estar seguro; seguir, solo que cuadre con lo que ya se llevaba
        val follows = reps > 0 && seen.isLikely && base + seen.reps in reps + 1..reps + Leap
        if (!isResting && (follows || seen.isSure && base + seen.reps > reps)) return grow(seen, now)
        if (reps == 0) return maybe != before && maybe > 1
        if (seen.isLikely && base + seen.reps == reps) lastAt = maxOf(lastAt, now - seen.quiet)
        if (now - lastAt < RepCount.quietFor(each)) return false
        // Con la serie entera a la vista se sabe mejor cuál fue la última: el gesto de dejar el peso se quita. Pero solo si lo que falta es del final; si acaba donde siempre y ve menos, es que
        // ya no reconoce las primeras, y esas se hicieron
        val lost = reps - base - seen.reps
        if (seen.isSure && lost in 1..Extra && lastAt - (now - seen.quiet) >= each * (lost - 0.5)) reps -= lost
        isOver = true
        closed = reps
        since = now
        maybe = 0
        return true
    }

    private fun grow(seen: RepCount, now: Long): Boolean {
        reps = base + seen.reps
        lastAt = now - seen.quiet
        each = seen.each
        return true
    }

    /** Si estas pueden ser la serie de verdad y lo de antes un gesto: porque son más o porque se acercan más a lo que se pide. */
    private fun prefers(next: Int): Boolean = next > closed || goal != null && away(next) < away(closed)

    private fun away(reps: Int): Int = goal?.let { if (reps < it.first) it.first - reps else if (reps > it.last) reps - it.last else 0 } ?: abs(reps)

    private companion object {
        /** Cuántas se pueden haber colado al final. */
        const val Extra = 3
        /** Cuántas de golpe se aceptan sin estar seguro. */
        const val Leap = 2
        /** Lo que puede durar un respiro sin que sea otra serie. */
        const val Breath = 12_000L
    }
}
