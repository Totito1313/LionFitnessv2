package com.schwarckstudio.lionfitness.watch

/**
 * Lo contado en lo que va de serie, vez tras vez. [RepCounter] mira cada vez desde cero, y el gesto de dejar el peso puede hacerle dudar de lo que ya tenía claro; aquí no se olvida: una cuenta
 * segura solo sube, y se cierra cuando la muñeca lleva un rato sin otra repetición.
 */
class RepTally {
    var reps = 0
        private set
    /** Ya se cerró una cuenta: lo siguiente solo la cambia si es una serie más larga. */
    var isOver = false
        private set
    private var lastAt = 0L
    private var each = 0L

    /** Lo que se ve en [now]. Devuelve si hay algo nuevo que enseñar. */
    fun take(seen: RepCount, now: Long): Boolean {
        if (seen.isSure && !seen.isOver && seen.reps > reps) {
            reps = seen.reps
            isOver = false
            lastAt = now - seen.quiet
            each = seen.each
            return true
        }
        if (reps == 0 || isOver) return false
        if (seen.isSure && seen.reps == reps) lastAt = now - seen.quiet
        isOver = now - lastAt >= RepCount.quietFor(each)
        return isOver
    }
}
