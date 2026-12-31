package com.schwarckstudio.lionfitness.watch

import kotlin.math.abs
import kotlin.math.sqrt

/** Una lectura del acelerómetro del reloj, con la gravedad dentro, en m/s². */
data class Motion(val millis: Long, val x: Float, val y: Float, val z: Float)

/** Lo contado, y si se puede enseñar: un movimiento sin ritmo no son repeticiones. [quiet]: cuánto hace de la última; [each]: lo que dura una. En milisegundos. */
data class RepCount(val reps: Int, val isSure: Boolean, val quiet: Long = 0, val each: Long = 0) {
    /** Si la serie ya se acabó. A quien va lento se le espera más: a media subida no ha terminado. */
    val isOver: Boolean get() = isSure && quiet >= quietFor(each)

    companion object {
        val None = RepCount(0, false)
        private const val LeastQuiet = 4_000L

        /** Cuánto tiene que pasar sin otra para dar la serie por acabada, si cada una dura [each]. */
        internal fun quietFor(each: Long): Long = maxOf(LeastQuiet, each * 9 / 5)
    }
}

/**
 * Cuenta repeticiones mirando cómo se mueve la muñeca. Sirve lo mismo si gira (curl, laterales: cambia hacia dónde tira la gravedad) que si solo sube y baja
 * (press, sentadilla: frena abajo y acelera hacia arriba). En los dos casos, cada repetición deja una ola en la dirección en la que más se mueve.
 *
 * 1. Se suaviza: fuera los temblores y los golpes de los discos.
 * 2. Se busca la dirección en la que más se mueve y se mira solo esa.
 * 3. Se cuentan las olas que son como las demás, en alto y en largo. Así no entran sacar la barra, dejarla ni secarse la frente.
 */
object RepCounter {
    private const val Smooth = 180L
    private const val Baseline = 6_000L
    private const val LeastMillis = 700L
    private const val MostMillis = 9_000L
    /** Por debajo de esto la muñeca está quieta. */
    private const val LeastSwing = 0.45
    private const val Alike = 0.42
    private const val FewestSure = 4
    /** El tramo más corto que se mira, y cuánto crece el siguiente. */
    private const val Shortest = 8_000.0
    private const val Longer = 1.22
    private const val ShapePoints = 24
    private const val SameShape = 0.93

    /**
     * La serie es lo último que tiene ritmo, no todo lo que se ha movido la muñeca: coger las mancuernas o hablar con alguien son gestos mucho más grandes que un press, y mirándolo todo
     * junto lo tapan. Se mira hacia atrás en tramos cada vez más largos y vale el que cuenta más repeticiones con seguridad.
     */
    fun count(motions: List<Motion>): RepCount {
        if (motions.isEmpty()) return RepCount.None
        var best = RepCount.None
        var length = Shortest
        while (true) {
            val from = motions.last().millis - length.toLong()
            val isAll = motions.first().millis >= from
            val one = countIn(if (isAll) motions else motions.subList(motions.indexOfFirst { it.millis >= from }, motions.size))
            if (one.isSure && !best.isSure || one.isSure == best.isSure && one.reps > best.reps) best = one
            if (isAll) return best
            length *= Longer
        }
    }

    private fun countIn(motions: List<Motion>): RepCount {
        if (motions.size < 20 || motions.last().millis - motions.first().millis < 2 * LeastMillis) return RepCount.None
        val wave = wave(motions)
        val peaks = peaks(motions, wave)
        if (peaks.isEmpty()) return RepCount.None
        val swing = peaks.map { it.height }.median()
        if (swing < LeastSwing) return RepCount.None
        val alike = longestRun(peaks.filter { it.height >= swing * Alike && it.height <= swing / Alike })
        return RepCount(alike.size, isSteady(alike, peaks.size) && looksAlike(motions, wave, alike), motions.last().millis - alike.last().millis, alike.zipWithNext { a, b -> (b.millis - a.millis).toDouble() }.median().toLong())
    }

    private class Peak(val millis: Long, val height: Double)

    private fun wave(motions: List<Motion>): DoubleArray {
        val axes = listOf(motions.map { it.x.toDouble() }, motions.map { it.y.toDouble() }, motions.map { it.z.toDouble() })
            .map { axis -> averaged(motions, axis, Smooth).let { smooth -> averaged(motions, smooth, Baseline).let { base -> DoubleArray(smooth.size) { smooth[it] - base[it] } } } }
        val main = mainDirection(axes)
        return DoubleArray(motions.size) { index -> axes.indices.sumOf { axes[it][index] * main[it] } }
    }

    /** La media de lo que cae cerca de cada momento, con una suma que se va moviendo. */
    private fun averaged(motions: List<Motion>, values: List<Double>, window: Long): List<Double> {
        val result = ArrayList<Double>(values.size)
        var from = 0
        var to = 0
        var sum = 0.0
        for (index in values.indices) {
            val now = motions[index].millis
            while (to < values.size && motions[to].millis <= now + window / 2) sum += values[to++]
            while (motions[from].millis < now - window / 2) sum -= values[from++]
            result += sum / (to - from)
        }
        return result
    }

    /** Hacia dónde se mueve más: se multiplica varias veces por la matriz de lo que varían juntos los ejes. */
    private fun mainDirection(axes: List<DoubleArray>): DoubleArray {
        val together = Array(3) { row -> DoubleArray(3) { column -> axes[row].indices.sumOf { axes[row][it] * axes[column][it] } } }
        var main = DoubleArray(3) { if (together[it][it] == (0..2).maxOf { axis -> together[axis][axis] }) 1.0 else 0.1 }
        repeat(24) {
            val next = DoubleArray(3) { row -> (0..2).sumOf { together[row][it] * main[it] } }
            val length = sqrt(next.sumOf { it * it })
            if (length == 0.0) return main
            main = DoubleArray(3) { next[it] / length }
        }
        return main
    }

    /** Las crestas, con lo que suben desde el valle más hondo de al lado. Se mira por arriba y por abajo, y vale el lado que da olas más parejas. */
    private fun peaks(motions: List<Motion>, wave: DoubleArray): List<Peak> {
        val up = crests(motions, wave)
        val down = crests(motions, DoubleArray(wave.size) { -wave[it] })
        return listOf(up, down).filter { it.isNotEmpty() }.minByOrNull { uneven(it) } ?: emptyList()
    }

    private fun crests(motions: List<Motion>, wave: DoubleArray): List<Peak> {
        val range = wave.max() - wave.min()
        val turn = range * 0.22
        val found = mutableListOf<Peak>()
        var top = 0
        var valley = 0
        var climbing = true
        for (index in wave.indices) {
            if (climbing) {
                if (wave[index] > wave[top]) top = index
                if (wave[top] - wave[index] > turn) {
                    val height = wave[top] - wave[valley]
                    val last = found.lastOrNull()
                    if (height > turn) if (last == null || motions[top].millis - last.millis >= LeastMillis) found += Peak(motions[top].millis, height) else if (height > last.height) found[found.lastIndex] = Peak(motions[top].millis, height)
                    climbing = false
                    valley = index
                }
            } else {
                if (wave[index] < wave[valley]) valley = index
                if (wave[index] - wave[valley] > turn) {
                    climbing = true
                    top = index
                }
            }
        }
        return found
    }

    /** El tramo más largo sin un parón en medio: lo de antes de sacar la barra y lo de después no es de la serie. */
    private fun longestRun(peaks: List<Peak>): List<Peak> {
        if (peaks.size < 2) return peaks
        val gaps = peaks.zipWithNext { a, b -> b.millis - a.millis }
        val most = minOf(MostMillis, (gaps.map { it.toDouble() }.median() * 2.4).toLong())
        val runs = mutableListOf(mutableListOf(peaks.first()))
        peaks.zipWithNext { a, b -> if (b.millis - a.millis <= most) runs.last() += b else runs += mutableListOf(b) }
        return runs.maxBy { it.size }
    }

    /** Con ritmo y todas parecidas. Cuantas menos hay, más iguales tienen que ser: tres gestos sueltos se parecen por casualidad. */
    private fun isSteady(reps: List<Peak>, seen: Int): Boolean {
        if (reps.size < FewestSure || reps.size < seen * 0.6) return false
        val slack = if (reps.size < 5) 0.18 else 0.34
        return spread(reps.zipWithNext { a, b -> (b.millis - a.millis).toDouble() }) < slack && spread(reps.map { it.height }) < slack
    }

    /** Si las olas tienen el mismo dibujo: se ponen todas del mismo largo y se comparan con la del medio. Los gestos sueltos pueden medir lo mismo, pero no se parecen. */
    private fun looksAlike(motions: List<Motion>, wave: DoubleArray, reps: List<Peak>): Boolean {
        val length = reps.zipWithNext { a, b -> (b.millis - a.millis).toDouble() }.median()
        val shapes = reps.mapNotNull { rep -> shapeAround(motions, wave, rep.millis, length) }
        if (shapes.size < 2) return false
        val typical = DoubleArray(ShapePoints) { point -> shapes.map { it[point] }.median() }
        return shapes.map { alikeness(it, typical) }.median() > SameShape && shapes.count { alikeness(it, typical) > SameShape - 0.12 } >= shapes.size * 0.8
    }

    private fun shapeAround(motions: List<Motion>, wave: DoubleArray, peak: Long, length: Double): DoubleArray? {
        val from = peak - length * 0.45
        if (from < motions.first().millis || peak + length * 0.45 > motions.last().millis) return null
        var index = 0
        return DoubleArray(ShapePoints) { point ->
            val at = from + length * 0.9 * point / (ShapePoints - 1)
            while (index < motions.lastIndex && motions[index].millis < at) index++
            wave[index]
        }
    }

    /** Cuánto se parecen dos dibujos, de -1 a 1, sin mirar cuánto suben. */
    private fun alikeness(one: DoubleArray, other: DoubleArray): Double {
        val a = one.average()
        val b = other.average()
        val together = one.indices.sumOf { (one[it] - a) * (other[it] - b) }
        val size = sqrt(one.sumOf { (it - a) * (it - a) } * other.sumOf { (it - b) * (it - b) })
        return if (size == 0.0) 0.0 else together / size
    }

    private fun uneven(peaks: List<Peak>): Double = spread(peaks.map { it.height }) + if (peaks.size > 2) spread(peaks.zipWithNext { a, b -> (b.millis - a.millis).toDouble() }) else 1.0

    /** Cuánto se apartan del del medio, como parte de él. */
    private fun spread(values: List<Double>): Double = values.median().let { middle -> if (middle == 0.0) 1.0 else values.map { abs(it - middle) }.average() / middle }

    private fun List<Double>.median(): Double = if (isEmpty()) 0.0 else sorted().let { (it[(size - 1) / 2] + it[size / 2]) / 2 }
}
