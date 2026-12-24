package com.schwarckstudio.lionfitness.domain.logic

/** Lo que se enciende entrenando, por orden: antes lo que se llena con el próximo entreno, y al final lo que pide semanas. */
private val LightsUp = listOf(
    Block.HomeVolume, Block.HomeRecords, Block.HomeRun, Block.HomeMood, Block.HomeNear, Block.HomeBar, Block.HomeStrength, Block.HomeSince, Block.HomeVersus, Block.HomeRanks, Block.HomeHour, Block.HomeRound,
    Block.HomeThen, Block.HomeTape
)

/** Con estos entrenos ya hay de qué hablar: lo que siga vacío deja de anunciarse. */
private const val STARTED = 8
private const val MOST_PENDING = 6

/** Los widgets por encender: cuáles se enseñan vacíos, cuántos hay encendidos y de cuántos. */
data class PendingBlocks(val next: List<Block> = emptyList(), val lit: Int = 0, val total: Int = 0)

/**
 * Qué enseñar vacío al empezar, entre lo que la persona tiene puesto. Con unos cuantos entrenos, o si ya no falta nada, nada: un hueco que no se llena
 * sobra.
 */
fun pendingBlocks(placed: List<Block>, workouts: Int, hasContent: (Block) -> Boolean): PendingBlocks {
    val mine = LightsUp.filter { it in placed }
    val lit = mine.count(hasContent)
    if (workouts >= STARTED) return PendingBlocks(lit = lit, total = mine.size)
    val next = mine.filterNot(hasContent).take(MOST_PENDING)
    // De dos en dos: media fila sola parece un error
    return PendingBlocks(next.dropLast(next.size % 2), lit, mine.size)
}
