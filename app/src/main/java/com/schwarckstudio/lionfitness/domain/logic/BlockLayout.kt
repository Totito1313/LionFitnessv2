package com.schwarckstudio.lionfitness.domain.logic

/** Las pantallas hechas de bloques que se ordenan. El nombre se guarda: no se cambia. */
enum class BlockPage { Home, Progress, Body, Muscles }

/** Lo que ocupa un bloque en la rejilla de dos columnas: una celda, dos de ancho o cuatro. Cuanto más grande, más cuenta. */
enum class BlockSize { Small, Wide, Large }

private val Figure = listOf(BlockSize.Small, BlockSize.Wide)
private val Widget = BlockSize.entries.toList()

/**
 * Todos los bloques, en el orden de fábrica de su pantalla. El nombre se guarda: no se cambia.
 * [sizes]: en cuáles se puede poner; [size]: así viene; sin [placed], de fábrica espera en «Personalizar».
 */
enum class Block(val page: BlockPage, val sizes: List<BlockSize> = listOf(BlockSize.Wide), val size: BlockSize = sizes.first(), val placed: Boolean = true) {
    HomeToday(BlockPage.Home, Widget, BlockSize.Large),
    // Los domingos
    HomeRecap(BlockPage.Home),
    HomeStart(BlockPage.Home),
    HomeActions(BlockPage.Home),
    HomeStrength(BlockPage.Home, Widget),
    HomeMuscles(BlockPage.Home, Widget),
    HomeVolume(BlockPage.Home, Widget, BlockSize.Wide),
    HomeRecords(BlockPage.Home, Widget),
    HomeWeight(BlockPage.Home, Widget),
    HomeChallenges(BlockPage.Home, Widget, BlockSize.Wide),
    // Solo a final de año
    HomeYear(BlockPage.Home),
    HomeCoach(BlockPage.Home),
    HomeStreak(BlockPage.Home, Widget, BlockSize.Large),
    HomeRoutines(BlockPage.Home),
    HomeSets(BlockPage.Home),
    HomeRecent(BlockPage.Home),
    // Los kilos, a lo ancho, ya dicen con qué se comparan
    HomeHeavy(BlockPage.Home, listOf(BlockSize.Wide), placed = false),
    // La constancia, en grande, ya es el mes entero
    HomeActivity(BlockPage.Home, placed = false),
    // Lo de arriba ya cuenta la semana
    HomeWeek(BlockPage.Home, placed = false),
    ProgressStrength(BlockPage.Progress, Widget, BlockSize.Large),
    ProgressVolume(BlockPage.Progress, Widget),
    ProgressWorkouts(BlockPage.Progress, Figure),
    ProgressHeavy(BlockPage.Progress),
    ProgressRecords(BlockPage.Progress, Widget),
    ProgressMuscles(BlockPage.Progress, Widget),
    ProgressLifts(BlockPage.Progress),
    ProgressHighlights(BlockPage.Progress),
    ProgressCoach(BlockPage.Progress),
    ProgressConsistency(BlockPage.Progress),
    ProgressChallenges(BlockPage.Progress, Widget, BlockSize.Large),
    ProgressSummary(BlockPage.Progress),
    ProgressZones(BlockPage.Progress),
    BodyWeight(BlockPage.Body),
    BodyGoal(BlockPage.Body),
    BodyChange(BlockPage.Body),
    BodyCoach(BlockPage.Body),
    // La grasa ya sale en lo que ha cambiado
    BodyFat(BlockPage.Body, Figure, placed = false),
    BodyWaist(BlockPage.Body, Figure),
    BodyBmi(BlockPage.Body, Figure),
    BodyMuscle(BlockPage.Body, Figure),
    BodyWater(BlockPage.Body, Figure),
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

data class PlacedBlock(val block: Block, val size: BlockSize = block.size)

/** Qué bloques lleva cada pantalla, en qué orden y de qué tamaño. */
object BlockLayout {
    /** Cómo se escribe cada tamaño. Los dos primeros son los de cuando solo había media fila y entera: no se cambian. */
    private val words = mapOf(BlockSize.Small to "half", BlockSize.Wide to "whole", BlockSize.Large to "large")

    fun default(page: BlockPage): List<PlacedBlock> = Block.entries.filter { it.page == page && it.placed }.map { PlacedBlock(it) }

    /** Delante de lo guardado desde que se apunta también lo que se quitó. */
    private const val MARK = "2"
    private const val OUT = '-'

    /** Los que llegaron cuando aún no se apuntaba lo quitado: si no están, es que no se conocen. */
    private val ARRIVED = setOf(
        Block.HomeYear, Block.HomeRecap, Block.HomeStrength, Block.ProgressVolume, Block.ProgressWorkouts, Block.ProgressHeavy, Block.ProgressLifts,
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
        val saidThere = saved.split(',').map { it.trim() }
        fun blockOf(name: String) = Block.entries.firstOrNull { it.name == name && it.page == page }
        val mine = saidThere.mapNotNull { text ->
            val block = blockOf(text.substringBefore(':')) ?: return@mapNotNull null
            val size = text.substringAfter(':', "").let { said -> words.entries.find { it.value == said }?.key }
            PlacedBlock(block, size?.takeIf { it in block.sizes } ?: block.size)
        }.distinctBy { it.block }
        val out = saidThere.filter { it.startsWith(OUT) }.mapNotNull { blockOf(it.drop(1)) }
        val known = if (saidThere.first() == MARK) mine.map { it.block } + out else mine.map { it.block } + (Block.entries - ARRIVED)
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
        val mine = blocks.map { it.block.name + if (it.size == it.block.size) "" else ":${words[it.size]}" }
        return (listOf(MARK) + mine + missing(page, blocks).map { "$OUT${it.name}" }).joinToString(",")
    }

    fun missing(page: BlockPage, blocks: List<PlacedBlock>): List<Block> =
        Block.entries.filter { it.page == page } - blocks.map { it.block }.toSet()

    fun add(blocks: List<PlacedBlock>, block: Block) = if (blocks.any { it.block == block }) blocks else blocks + PlacedBlock(block)

    fun remove(blocks: List<PlacedBlock>, block: Block) = blocks.filter { it.block != block }

    fun resize(blocks: List<PlacedBlock>, block: Block, size: BlockSize) =
        blocks.map { if (it.block == block && size in block.sizes) it.copy(size = size) else it }

    /** Pone [block] en el sitio de [target]. Los que no se ven por no tener nada que enseñar no estorban: se cuenta por bloque, no por posición. */
    fun move(blocks: List<PlacedBlock>, block: Block, target: Block) =
        blocks.moved(blocks.indexOfFirst { it.block == block }, blocks.indexOfFirst { it.block == target })

    /** Lo que ocupa cada uno. Uno pequeño que se queda sin pareja se estira a lo ancho: no se deja un hueco. */
    fun sizes(blocks: List<PlacedBlock>): List<BlockSize> {
        val sizes = blocks.map { it.size }.toMutableList()
        var index = 0
        while (index < blocks.size) {
            if (sizes[index] == BlockSize.Small) if (blocks.getOrNull(index + 1)?.size == BlockSize.Small) index++ else sizes[index] = BlockSize.Wide
            index++
        }
        return sizes
    }
}
