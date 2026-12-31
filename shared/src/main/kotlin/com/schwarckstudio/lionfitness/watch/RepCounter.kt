package com.schwarckstudio.lionfitness.watch

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Una lectura del acelerómetro del reloj, con la gravedad dentro, en m/s². */
data class Motion(val millis: Long, val x: Float, val y: Float, val z: Float)

/** Lo contado, y si se puede enseñar: un movimiento sin ritmo no son repeticiones. [quiet]: cuánto hace de la última; [each]: lo que dura una, en milisegundos. [isLikely]: no
 * basta para empezar a contar, pero sí para seguir con lo que ya se contaba. */
data class RepCount(val reps: Int, val isSure: Boolean, val quiet: Long = 0, val each: Long = 0, val isLikely: Boolean = isSure) {
    companion object {
        val None = RepCount(0, false)
        private const val LeastQuiet = 4_000L

        /** Cuánto tiene que pasar sin otra para dar la serie por acabada, si cada una dura [each]. */
        internal fun quietFor(each: Long): Long = maxOf(LeastQuiet, each * 9 / 5)
    }
}

/**
 * Cuenta repeticiones mirando cómo se mueve la muñeca, en los tres ejes a la vez: ningún ejercicio va recto. Sirve lo mismo si gira (curl, laterales: cambia hacia dónde tira la gravedad) que si
 * solo sube y baja (press, sentadilla: frena abajo y acelera hacia arriba).
 *
 * 1. Se busca cada cuánto se repite el movimiento, comparándolo consigo mismo un rato antes. Un press da dos sacudones por repetición, pero solo se repite entero una vez.
 * 2. Con ese ritmo se suaviza lo justo y se marca una cresta por repetición, en la dirección en la que más se mueve.
 * 3. Desde la última se va hacia atrás mientras las de antes lleguen a su hora y se parezcan. Coger las mancuernas, colocarse o hablar con alguien no se parecen, y ahí se para.
 */
object RepCounter {
    private const val Hz = 25
    private const val Step = 1000L / Hz
    private const val Smooth = 5
    /** En cuánto rato se busca el ritmo, en segundos: poco para una serie rápida, más para una lenta. */
    private val Looks = intArrayOf(9, 14, 22)
    private const val LeastEach = 0.8
    private const val MostEach = 7.5
    private const val FewestSure = 4

    // Afinados con 316 series de 21 personas (MM-Fit), la mitad para afinar y la otra para comprobar, y con series propias. Ver docs/RELOJ.md
    /** Por debajo de esto la muñeca está quieta. */
    private const val LeastSwing = 0.25
    /** Cuánto se tiene que parecer el movimiento a sí mismo para empezar a contar, y para seguir. */
    private const val LeastRhythm = 0.66
    private const val LeastLikely = 0.45
    /** De los ritmos que casi empatan con el mejor vale el más corto. */
    private const val Tie = 0.77
    /** En repeticiones: cuánto se suaviza, sobre qué rato se mide la altura, y lo cerca y lo lejos que pueden ir dos crestas. */
    private const val Soft = 0.28
    private const val Base = 1.6
    private const val Apart = 0.68
    private const val Gap = 2.3
    /** Entre qué alturas está una repetición, si la de en medio mide 1. */
    private const val Low = 0.7
    private const val High = 2.75
    /** Lo que se le pide a la primera y a la última: parecerse, medir parecido y llegar a tiempo. */
    private const val LeastAlike = 0.46
    private const val EdgeSlack = 0.42
    private const val EdgeLow = 0.34
    private const val EdgeHigh = 2.6
    private const val EdgeLate = 1.4
    private const val WholeEdge = 0.6
    /** Lo que separa a dos valles si solo hay una repetición entre ellos, en repeticiones. */
    private const val LeastUnseen = 0.6
    private const val MostUnseen = 1.4

    fun count(motions: List<Motion>): RepCount {
        if (motions.size < 2 || motions.last().millis - motions.first().millis < 3_000) return RepCount.None
        val axes = even(motions)
        val size = axes[0].size
        var best = RepCount.None
        var last = 0
        for (look in Looks) {
            val from = maxOf(0, size - look * Hz)
            if (from == last && last == 0 && look != Looks.first() && best.reps > 0) break
            last = from
            val rhythm = rhythm(axes, from, size) ?: continue
            val found = walk(axes, rhythm, size)
            if (found.isSure && !best.isSure || found.isSure == best.isSure && found.reps > best.reps) best = found
        }
        return best
    }

    /** Lecturas a paso fijo y suavizadas: el sensor no las da siempre a su hora. */
    private fun even(motions: List<Motion>): Array<DoubleArray> {
        val start = motions.first().millis
        val size = ((motions.last().millis - start) / Step).toInt() + 1
        val axes = Array(3) { DoubleArray(size) }
        var at = 0
        for (index in 0 until size) {
            val now = start + index * Step
            while (at < motions.size - 2 && motions[at + 1].millis < now) at++
            val a = motions[at]
            val b = motions[minOf(at + 1, motions.lastIndex)]
            val share = if (b.millis == a.millis) 0.0 else ((now - a.millis).toDouble() / (b.millis - a.millis)).coerceIn(0.0, 1.0)
            axes[0][index] = a.x + (b.x - a.x) * share
            axes[1][index] = a.y + (b.y - a.y) * share
            axes[2][index] = a.z + (b.z - a.z) * share
        }
        return Array(3) { averaged(axes[it], Smooth) }
    }

    private class Rhythm(val each: Int, val strength: Double, val from: Int)

    /** Cada cuántas lecturas se repite lo que pasa entre [from] y [to], y cuánto se parece a sí mismo, de 0 a 1. */
    private fun rhythm(axes: Array<DoubleArray>, from: Int, to: Int): Rhythm? {
        val size = to - from
        val flat = Array(3) { axis -> DoubleArray(size) { axes[axis][from + it] }.let { cut -> averaged(averaged(cut, 8 * Hz), 4 * Hz).let { base -> DoubleArray(size) { cut[it] - base[it] } } } }
        val energy = DoubleArray(size + 1)
        for (i in 0 until size) energy[i + 1] = energy[i] + flat[0][i] * flat[0][i] + flat[1][i] * flat[1][i] + flat[2][i] * flat[2][i]
        if (sqrt(energy[size] / size) < LeastSwing) return null
        val least = (LeastEach * Hz).roundToInt()
        val most = minOf((MostEach * Hz).roundToInt(), (size / 2.4).toInt())
        if (most <= least + 2) return null
        val alike = DoubleArray(most + 2)
        for (lag in least - 1..most + 1) {
            var together = 0.0
            for (axis in flat) for (i in 0 until size - lag) together += axis[i] * axis[i + lag]
            val scale = sqrt(energy[size - lag] * (energy[size] - energy[lag]))
            alike[lag] = if (scale == 0.0) 0.0 else together / scale
        }
        val tops = (least..most).filter { alike[it] >= alike[it - 1] && alike[it] > alike[it + 1] }
        val top = tops.maxOfOrNull { alike[it] }?.takeIf { it > 0.2 } ?: return null
        // El doble del ritmo se parece igual de bien: vale el más corto de los que casi empatan
        val each = tops.first { alike[it] >= top * Tie }
        return Rhythm(each, alike[each], from)
    }

    private fun walk(axes: Array<DoubleArray>, rhythm: Rhythm, size: Int): RepCount {
        val each = rhythm.each
        val smooth = Array(3) { averaged(axes[it], maxOf(Smooth, (each * Soft).toInt())) }
        val soft = Array(3) { axis -> averaged(smooth[axis], (each * Base).toInt()).let { base -> DoubleArray(size) { smooth[axis][it] - base[it] } } }
        val main = mainDirection(soft, rhythm.from, size)
        fun along(axes: Array<DoubleArray>, sign: Int = 1) = DoubleArray(size) { sign * (axes[0][it] * main[0] + axes[1][it] * main[1] + axes[2][it] * main[2]) }
        // Las crestas se buscan sin la deriva, pero se miden con ella: al quitarla, la primera y la última, que tienen la quietud al lado, saldrían más bajas que las demás
        val whole = along(smooth)
        val under = along(smooth, -1)
        val up = run(soft, along(soft), whole, rhythm, size)
        val down = run(soft, along(soft, -1), under, rhythm, size)
        // Cada repetición deja una cresta y un valle, y entre N repeticiones hay N - 1 valles: vale el lado que más ve. Salvo que lo que le sobra sea medio gesto, el de colocarse o el de soltar
        val (more, fewer) = if (up.size >= down.size) up to down else down to up
        val reps = if (more.size - fewer.size > 1 || isWhole(more, if (more === up) whole else under, each)) more else fewer
        if (reps.isEmpty()) return RepCount.None
        val pace = reps.zipWithNext { a, b -> (b - a).toDouble() }.median().takeIf { it > 0 } ?: each.toDouble()
        val isSure = reps.size >= FewestSure && rhythm.strength >= LeastRhythm
        // Entre dos valles seguidos hubo una cresta, aunque no se viera
        val other = if (reps === up) down else up
        val unseen = other.zipWithNext().count { (a, b) -> a > reps.first() && b < reps.last() && b - a in (pace * LeastUnseen).toInt()..(pace * MostUnseen).toInt() && reps.none { it in a..b } }
        return RepCount(reps.size + unseen, isSure, (size - 1 - reps.last()) * Step, (pace * Step).toLong(), isLikely = isSure || reps.size >= FewestSure && rhythm.strength >= LeastLikely)
    }

    /** Si la primera y la última miden algo parecido a las demás. */
    private fun isWhole(run: List<Int>, whole: DoubleArray, each: Int): Boolean {
        if (run.size < 3) return true
        val tall = run.map { prominence(whole, it, each) }
        return minOf(tall.first(), tall.last()) >= tall.median() * WholeEdge
    }

    /** Las crestas de la serie, de la primera a la última: se parte de las del tramo que marcó el ritmo y se sigue hacia atrás. */
    private fun run(soft: Array<DoubleArray>, wave: DoubleArray, whole: DoubleArray, rhythm: Rhythm, size: Int): List<Int> {
        val each = rhythm.each
        val tops = crests(wave, each)
        val near = tops.filter { it >= rhythm.from }
        if (near.size < 2) return near
        val height = near.map { prominence(whole, it, each) }.median()
        // Se vuelven a buscar entre las que sobresalen: el gesto de colocar el brazo deja una cresta que no es nada, y por estar cerca tapaba a la primera repetición
        val good = crests(wave, each) { prominence(whole, it, each) in height * Low..height * High }
        // Los tramos sin saltos; el que vale es el que más pisa el rato en el que se vio el ritmo
        val runs = mutableListOf<MutableList<Int>>()
        for (top in good) {
            val before = runs.lastOrNull()?.last()
            if (before != null && top - before <= each * Gap) runs.last() += top else runs += mutableListOf(top)
        }
        val run = runs.maxByOrNull { tramo -> tramo.count { it >= rhythm.from } * 1000 + tramo.size } ?: return emptyList()
        if (run.size < 3) return run
        val shapes = run.map { shape(soft, it, each, size) }
        val typical = typical(shapes.filterNotNull()) ?: return run
        val alike = shapes.map { if (it == null) 1.0 else likeness(it, typical) }
        // Coger el peso y dejarlo caen justo antes y justo después, y casi a su hora: a los extremos se les pide parecerse más, medir lo mismo y llegar a tiempo
        val tall = run.map { prominence(whole, it, each) }
        val middle = tall.median()
        val usual = alike.median()
        val pace = run.zipWithNext { a, b -> (b - a).toDouble() }.median()
        fun fits(at: Int, beside: Int): Boolean =
            alike[at] >= maxOf(LeastAlike, usual - EdgeSlack) && tall[at] in middle * EdgeLow..middle * EdgeHigh && abs(run[at] - run[beside]).toDouble() in pace * 0.5..pace * EdgeLate
        var first = 0
        var last = run.lastIndex
        while (last - first >= 2 && !fits(first, first + 1)) first++
        while (last - first >= 2 && !fits(last, last - 1)) last--
        return run.subList(first, last + 1)
    }

    private fun crests(wave: DoubleArray, each: Int, isGood: (Int) -> Boolean = { true }): List<Int> {
        val apart = (each * Apart).toInt().coerceAtLeast(1)
        val tops = (1 until wave.size - 1).filter { wave[it] > 0 && wave[it] >= wave[it - 1] && wave[it] > wave[it + 1] && isGood(it) }.sortedByDescending { wave[it] }
        val kept = java.util.TreeSet<Int>()
        for (top in tops) {
            val before = kept.floor(top)
            val after = kept.ceiling(top)
            if ((before == null || top - before >= apart) && (after == null || after - top >= apart)) kept += top
        }
        return kept.toList()
    }

    /** Lo que sobresale una cresta de lo que tiene a los lados, a menos de una repetición. */
    private fun prominence(wave: DoubleArray, top: Int, each: Int): Double {
        var left = wave[top]
        var right = wave[top]
        for (i in maxOf(0, top - each)..top) if (wave[i] < left) left = wave[i]
        for (i in top..minOf(wave.lastIndex, top + each)) if (wave[i] < right) right = wave[i]
        return wave[top] - maxOf(left, right).let { if (top + each / 2 > wave.lastIndex) left else it }
    }

    private const val ShapePoints = 16

    /** El dibujo de una repetición en los tres ejes; null si se sale de lo grabado. */
    private fun shape(soft: Array<DoubleArray>, top: Int, each: Int, size: Int): DoubleArray? {
        val from = top - each / 2
        if (from < 0 || from + each >= size) return null
        return DoubleArray(ShapePoints * 3) { soft[it / ShapePoints][from + each * (it % ShapePoints) / (ShapePoints - 1)] }
    }

    private fun typical(shapes: List<DoubleArray>): DoubleArray? = if (shapes.size < 2) null else DoubleArray(ShapePoints * 3) { point -> shapes.map { it[point] }.median() }

    /** Cuánto se parecen dos dibujos, de -1 a 1, sin mirar cuánto se mueven. */
    private fun likeness(one: DoubleArray, other: DoubleArray): Double {
        var together = 0.0
        var a = 0.0
        var b = 0.0
        for (i in one.indices) { together += one[i] * other[i]; a += one[i] * one[i]; b += other[i] * other[i] }
        return if (a == 0.0 || b == 0.0) 0.0 else together / sqrt(a * b)
    }

    /** Hacia dónde se mueve más: se multiplica varias veces por la matriz de lo que varían juntos los ejes. */
    private fun mainDirection(axes: Array<DoubleArray>, from: Int, to: Int): DoubleArray {
        val together = Array(3) { row -> DoubleArray(3) { column -> var sum = 0.0; for (i in from until to) sum += axes[row][i] * axes[column][i]; sum } }
        var main = DoubleArray(3) { if (together[it][it] == (0..2).maxOf { axis -> together[axis][axis] }) 1.0 else 0.1 }
        repeat(24) {
            val next = DoubleArray(3) { row -> (0..2).sumOf { together[row][it] * main[it] } }
            val length = sqrt(next.sumOf { it * it })
            if (length == 0.0) return main
            main = DoubleArray(3) { next[it] / length }
        }
        return main
    }

    /** La media de [window] lecturas alrededor de cada una. */
    private fun averaged(values: DoubleArray, window: Int): DoubleArray {
        val sums = DoubleArray(values.size + 1)
        for (i in values.indices) sums[i + 1] = sums[i] + values[i]
        val half = window / 2
        return DoubleArray(values.size) { val from = maxOf(0, it - half); val to = minOf(values.size, it + half + 1); (sums[to] - sums[from]) / (to - from) }
    }

    private fun List<Double>.median(): Double = if (isEmpty()) 0.0 else sorted().let { (it[(size - 1) / 2] + it[size / 2]) / 2 }
}
