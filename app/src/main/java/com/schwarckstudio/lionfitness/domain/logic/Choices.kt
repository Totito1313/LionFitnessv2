package com.schwarckstudio.lionfitness.domain.logic

import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot

/** Lo elegido en un grupo después de tocar [item]. Sin [multiple], uno solo; con [required], nunca queda vacío. */
fun <T> toggled(chosen: Set<T>, item: T, multiple: Boolean, required: Boolean): Set<T> = when {
    item !in chosen -> if (multiple) chosen + item else setOf(item)
    required && chosen.size == 1 -> chosen
    else -> chosen - item
}

/** Lo que enseña la casilla que resume a las demás: todas, ninguna o, con `null`, solo algunas. */
fun allChosen(chosen: Int, total: Int): Boolean? = when {
    chosen <= 0 -> false
    chosen >= total -> true
    else -> null
}

/** [range] con uno de sus extremos llevado a [to]. No se cruzan. */
fun movedRange(range: IntRange, start: Boolean, to: Int): IntRange =
    if (start) to.coerceAtMost(range.last)..range.last else range.first..to.coerceAtLeast(range.first)

/** Las semanas de [month], de lunes a domingo, con hueco en los días de otro mes. */
fun monthWeeks(month: YearMonth): List<List<LocalDate?>> {
    val before = month.atDay(1).dayOfWeek.value - 1
    val days = List<LocalDate?>(before) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
    return days.chunked(7).map { week -> week + List(7 - week.size) { null } }
}

/** Qué parte de una dona está en ([dx], [dy]), medidos desde el centro; ninguna si cae fuera de su aro. Empieza arriba y va como el reloj. */
fun donutPartAt(dx: Float, dy: Float, inner: Float, outer: Float, values: List<Double>): Int? {
    val total = values.sum()
    if (total <= 0.0 || hypot(dx, dy) !in inner..outer) return null
    val turn = ((atan2(dy, dx) / (2 * PI) + 1.25) % 1.0) * total
    var sum = 0.0
    values.forEachIndexed { index, value ->
        sum += value
        if (turn < sum) return index
    }
    return null
}

/** Por qué columna va ordenada una tabla. */
data class TableSort(val column: Int, val descending: Boolean)

/** El orden después de tocar el título de [column]: la que ya manda se da la vuelta; una nueva empieza de menor a mayor. */
fun tappedSort(current: TableSort?, column: Int): TableSort = TableSort(column, descending = current?.column == column && !current.descending)

/** Las filas en su orden. Las iguales se quedan como venían, también al darle la vuelta. */
fun <T> sortedRows(rows: List<T>, order: Comparator<T>?, descending: Boolean): List<T> =
    if (order == null) rows else rows.sortedWith(if (descending) Comparator { a, b -> order.compare(b, a) } else order)
