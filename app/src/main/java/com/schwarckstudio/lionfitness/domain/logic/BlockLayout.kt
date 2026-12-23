package com.schwarckstudio.lionfitness.domain.logic

/** Las pantallas hechas de bloques que se ordenan. El nombre se guarda: no se cambia. */
enum class BlockPage { Home, Progress, Body, Muscles }

/**
 * Todos los bloques, en el orden de fábrica de su pantalla. El nombre se guarda: no se cambia.
 * [canBeHalf]: cabe en media fila; [half]: así viene; sin [placed], de fábrica espera en «Personalizar».
 */
enum class Block(val page: BlockPage, val canBeHalf: Boolean = false, val half: Boolean = canBeHalf, val placed: Boolean = true) {
    HomeToday(BlockPage.Home),
    HomeStart(BlockPage.Home),
    HomeActions(BlockPage.Home),
    HomeVolume(BlockPage.Home, canBeHalf = true),
    HomeWeight(BlockPage.Home, canBeHalf = true),
    HomeStreak(BlockPage.Home, canBeHalf = true),
    HomeRecords(BlockPage.Home, canBeHalf = true),
    HomeRoutines(BlockPage.Home),
    HomeMuscles(BlockPage.Home),
    HomeRecent(BlockPage.Home),
    HomeActivity(BlockPage.Home),
    // El encabezado de Inicio ya cuenta la semana
    HomeWeek(BlockPage.Home, placed = false),
    HomeChallenges(BlockPage.Home, canBeHalf = true, placed = false),
    ProgressStrength(BlockPage.Progress),
    ProgressHighlights(BlockPage.Progress),
    ProgressConsistency(BlockPage.Progress),
    ProgressChallenges(BlockPage.Progress),
    ProgressSummary(BlockPage.Progress),
    // Los músculos tienen su propia pantalla
    ProgressMuscles(BlockPage.Progress, placed = false),
    ProgressRecords(BlockPage.Progress),
    BodyWeight(BlockPage.Body),
    BodyGoal(BlockPage.Body),
    BodyChange(BlockPage.Body),
    // La grasa ya sale en lo que ha cambiado
    BodyFat(BlockPage.Body, canBeHalf = true, placed = false),
    BodyWaist(BlockPage.Body, canBeHalf = true),
    BodyBmi(BlockPage.Body, canBeHalf = true),
    BodyMuscle(BlockPage.Body, canBeHalf = true),
    BodyWater(BlockPage.Body, canBeHalf = true),
    BodyTape(BlockPage.Body),
    BodyPerimeters(BlockPage.Body),
    MusclesMap(BlockPage.Muscles),
    // Junto al dibujo: tocar un día lo cambia
    MusclesWeek(BlockPage.Muscles),
    MusclesRanking(BlockPage.Muscles),
    MusclesBalance(BlockPage.Muscles),
    MusclesGoals(BlockPage.Muscles)
}

data class PlacedBlock(val block: Block, val half: Boolean = block.half)

/** Qué bloques lleva cada pantalla, en qué orden y de qué ancho. */
object BlockLayout {
    private const val HALF = ":half"
    private const val WHOLE = ":whole"

    fun default(page: BlockPage): List<PlacedBlock> = Block.entries.filter { it.page == page && it.placed }.map { PlacedBlock(it) }

    /** Lo guardado, sin lo que ya no exista ni lo repetido. Sin nada guardado, lo de fábrica; vacío, es que se quitó todo. */
    fun read(page: BlockPage, saved: String?): List<PlacedBlock> {
        if (saved == null) return default(page)
        return saved.split(',').mapNotNull { text ->
            val block = Block.entries.firstOrNull { it.name == text.substringBefore(':').trim() && it.page == page } ?: return@mapNotNull null
            PlacedBlock(block, block.canBeHalf && if (text.endsWith(HALF)) true else if (text.endsWith(WHOLE)) false else block.half)
        }.distinctBy { it.block }
    }

    /** Lo de fábrica no se guarda: así llegan también los cambios de una versión nueva. */
    fun write(page: BlockPage, blocks: List<PlacedBlock>): String? =
        if (blocks == default(page)) null
        else blocks.joinToString(",") { it.block.name + if (it.half == it.block.half) "" else if (it.half) HALF else WHOLE }

    fun missing(page: BlockPage, blocks: List<PlacedBlock>): List<Block> =
        Block.entries.filter { it.page == page } - blocks.map { it.block }.toSet()

    fun add(blocks: List<PlacedBlock>, block: Block) = if (blocks.any { it.block == block }) blocks else blocks + PlacedBlock(block)

    fun remove(blocks: List<PlacedBlock>, block: Block) = blocks.filter { it.block != block }

    fun resize(blocks: List<PlacedBlock>, block: Block, half: Boolean) =
        blocks.map { if (it.block == block) it.copy(half = half && block.canBeHalf) else it }

    /** Pone [block] en el sitio de [target]. Los que no se ven por no tener nada que enseñar no estorban: se cuenta por bloque, no por posición. */
    fun move(blocks: List<PlacedBlock>, block: Block, target: Block) =
        blocks.moved(blocks.indexOfFirst { it.block == block }, blocks.indexOfFirst { it.block == target })

    /** Cuáles van en media fila. Una mitad que se queda sin pareja se estira: no se deja un hueco. */
    fun halves(blocks: List<PlacedBlock>): List<Boolean> {
        val halves = BooleanArray(blocks.size)
        var index = 0
        while (index < blocks.size) {
            if (blocks[index].half && blocks.getOrNull(index + 1)?.half == true) {
                halves[index++] = true
                halves[index] = true
            }
            index++
        }
        return halves.toList()
    }
}
