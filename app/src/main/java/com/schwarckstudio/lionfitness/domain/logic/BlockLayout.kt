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
    HomeCoach(BlockPage.Home),
    HomeVolume(BlockPage.Home, canBeHalf = true),
    HomeWeight(BlockPage.Home, canBeHalf = true),
    HomeStreak(BlockPage.Home, canBeHalf = true),
    HomeRecords(BlockPage.Home, canBeHalf = true),
    HomeHeavy(BlockPage.Home, canBeHalf = true),
    HomeChallenges(BlockPage.Home, canBeHalf = true),
    HomeSets(BlockPage.Home),
    HomeRoutines(BlockPage.Home),
    HomeMuscles(BlockPage.Home),
    HomeRecent(BlockPage.Home),
    HomeActivity(BlockPage.Home),
    // El encabezado de Inicio ya cuenta la semana
    HomeWeek(BlockPage.Home, placed = false),
    ProgressStrength(BlockPage.Progress),
    ProgressHighlights(BlockPage.Progress),
    ProgressCoach(BlockPage.Progress),
    ProgressConsistency(BlockPage.Progress),
    ProgressChallenges(BlockPage.Progress),
    ProgressSummary(BlockPage.Progress),
    ProgressZones(BlockPage.Progress),
    // Los músculos tienen su propia pantalla
    ProgressMuscles(BlockPage.Progress, placed = false),
    ProgressRecords(BlockPage.Progress),
    BodyWeight(BlockPage.Body),
    BodyGoal(BlockPage.Body),
    BodyChange(BlockPage.Body),
    BodyCoach(BlockPage.Body),
    // La grasa ya sale en lo que ha cambiado
    BodyFat(BlockPage.Body, canBeHalf = true, placed = false),
    BodyWaist(BlockPage.Body, canBeHalf = true),
    BodyBmi(BlockPage.Body, canBeHalf = true),
    BodyMuscle(BlockPage.Body, canBeHalf = true),
    BodyWater(BlockPage.Body, canBeHalf = true),
    BodyTape(BlockPage.Body),
    BodyPerimeters(BlockPage.Body),
    BodySides(BlockPage.Body),
    BodyRatios(BlockPage.Body),
    BodyPhotos(BlockPage.Body),
    MusclesMap(BlockPage.Muscles),
    // Junto al dibujo: tocar un día lo cambia
    MusclesWeek(BlockPage.Muscles),
    MusclesShare(BlockPage.Muscles),
    MusclesCoach(BlockPage.Muscles),
    MusclesRanking(BlockPage.Muscles),
    MusclesBalance(BlockPage.Muscles),
    MusclesCompare(BlockPage.Muscles),
    MusclesGoals(BlockPage.Muscles)
}

data class PlacedBlock(val block: Block, val half: Boolean = block.half)

/** Qué bloques lleva cada pantalla, en qué orden y de qué ancho. */
object BlockLayout {
    private const val HALF = ":half"
    private const val WHOLE = ":whole"

    fun default(page: BlockPage): List<PlacedBlock> = Block.entries.filter { it.page == page && it.placed }.map { PlacedBlock(it) }

    /** Delante de lo guardado desde que se apunta también lo que se quitó. */
    private const val MARK = "2"
    private const val OUT = '-'

    /** Los que llegaron cuando aún no se apuntaba lo quitado: si no están, es que no se conocen. */
    private val ARRIVED = setOf(
        Block.HomeHeavy, Block.HomeChallenges, Block.HomeSets, Block.ProgressZones, Block.BodySides, Block.BodyRatios, Block.BodyPhotos, Block.MusclesShare, Block.MusclesCompare,
        Block.HomeCoach, Block.ProgressCoach, Block.BodyCoach, Block.MusclesCoach
    )

    /**
     * Lo guardado, sin lo que ya no exista ni lo repetido, y con lo que haya llegado después en su sitio de fábrica. Sin nada
     * guardado, lo de fábrica; vacío, es que se quitó todo.
     */
    fun read(page: BlockPage, saved: String?): List<PlacedBlock> {
        if (saved == null) return default(page)
        if (saved.isBlank()) return emptyList()
        val words = saved.split(',').map { it.trim() }
        fun blockOf(name: String) = Block.entries.firstOrNull { it.name == name && it.page == page }
        val mine = words.mapNotNull { text ->
            val block = blockOf(text.substringBefore(':')) ?: return@mapNotNull null
            PlacedBlock(block, block.canBeHalf && if (text.endsWith(HALF)) true else if (text.endsWith(WHOLE)) false else block.half)
        }.distinctBy { it.block }
        val out = words.filter { it.startsWith(OUT) }.mapNotNull { blockOf(it.drop(1)) }
        val known = if (words.first() == MARK) mine.map { it.block } + out else mine.map { it.block } + (Block.entries - ARRIVED)
        val order = default(page).map { it.block }
        return (order - known.toSet()).fold(mine) { all, new ->
            // Detrás del que tiene delante de fábrica; si no queda ninguno, el primero
            val before = order.take(order.indexOf(new)).reversed()
            val at = before.firstNotNullOfOrNull { one -> all.indexOfFirst { it.block == one }.takeIf { it >= 0 } } ?: -1
            all.take(at + 1) + PlacedBlock(new) + all.drop(at + 1)
        }
    }

    /** Lo de fábrica no se guarda: así llegan también los cambios de una versión nueva. */
    fun write(page: BlockPage, blocks: List<PlacedBlock>): String? {
        if (blocks == default(page)) return null
        val mine = blocks.map { it.block.name + if (it.half == it.block.half) "" else if (it.half) HALF else WHOLE }
        return (listOf(MARK) + mine + missing(page, blocks).map { "$OUT${it.name}" }).joinToString(",")
    }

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
