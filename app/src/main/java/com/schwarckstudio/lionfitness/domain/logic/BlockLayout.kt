package com.schwarckstudio.lionfitness.domain.logic

/** Las pantallas hechas de bloques que se ordenan. El nombre se guarda: no se cambia. */
enum class BlockPage { Home, Progress, Body, Muscles }

/** Lo que ocupa un bloque en la rejilla de dos columnas: una celda, dos de ancho o cuatro. Cuanto más grande, más cuenta. */
enum class BlockSize { Small, Wide, Large }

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
    HomeActions(BlockPage.Home, Widget, BlockSize.Wide),
    HomeStrength(BlockPage.Home, Widget),
    HomeMuscles(BlockPage.Home, Widget),
    // Los discos de lo primero que toca
    HomeBar(BlockPage.Home, Widget, BlockSize.Wide),
    // La racha y la semana son dos cosas: cada una con su widget
    HomeRun(BlockPage.Home, Widget),
    HomeNear(BlockPage.Home, Widget),
    HomeSince(BlockPage.Home, Widget, BlockSize.Large),
    HomeVolume(BlockPage.Home, Widget, BlockSize.Wide),
    HomeRecords(BlockPage.Home, Widget),
    HomeWeight(BlockPage.Home, Widget),
    HomeVersus(BlockPage.Home, Widget, BlockSize.Wide),
    // Solo con un programa en marcha
    HomeProgram(BlockPage.Home, Widget, BlockSize.Wide),
    HomeChallenges(BlockPage.Home, Widget, BlockSize.Wide),
    HomeHour(BlockPage.Home, Widget),
    HomeMood(BlockPage.Home, Widget),
    HomeCoach(BlockPage.Home, Widget, BlockSize.Large),
    HomeRound(BlockPage.Home, Widget, BlockSize.Wide),
    HomeStreak(BlockPage.Home, Widget, BlockSize.Large),
    HomeRanks(BlockPage.Home, Widget, BlockSize.Wide),
    HomeThen(BlockPage.Home, Widget, BlockSize.Wide),
    HomeTape(BlockPage.Home, Widget, BlockSize.Wide),
    // A final de año o siempre, como se elija
    HomeYear(BlockPage.Home, Widget, BlockSize.Wide),
    HomeRoutines(BlockPage.Home, Widget, BlockSize.Large),
    HomeSets(BlockPage.Home, Widget, BlockSize.Large),
    HomeRecent(BlockPage.Home, Widget, BlockSize.Large),
    HomeTime(BlockPage.Home, Widget, placed = false),
    HomeRest(BlockPage.Home, Widget, placed = false),
    HomeMonth(BlockPage.Home, Widget, placed = false),
    HomeEffort(BlockPage.Home, Widget, placed = false),
    HomeBalance(BlockPage.Home, Widget, placed = false),
    // Los kilos, a lo ancho, ya dicen con qué se comparan
    HomeHeavy(BlockPage.Home, Widget, BlockSize.Wide, placed = false),
    // «Tu semana», en grande, ya es el mes entero
    HomeActivity(BlockPage.Home, Widget, BlockSize.Large, placed = false),
    ProgressStrength(BlockPage.Progress, Widget, BlockSize.Large),
    ProgressVolume(BlockPage.Progress, Widget),
    ProgressWorkouts(BlockPage.Progress, Widget),
    ProgressHeavy(BlockPage.Progress, Widget, BlockSize.Wide),
    ProgressRecords(BlockPage.Progress, Widget),
    ProgressMuscles(BlockPage.Progress, Widget),
    ProgressTime(BlockPage.Progress, Widget),
    ProgressMonth(BlockPage.Progress, Widget),
    ProgressNear(BlockPage.Progress, Widget, BlockSize.Wide),
    ProgressLifts(BlockPage.Progress, Widget, BlockSize.Large),
    ProgressHighlights(BlockPage.Progress, Widget, BlockSize.Large),
    ProgressRest(BlockPage.Progress, Widget),
    ProgressEffort(BlockPage.Progress, Widget),
    ProgressCoach(BlockPage.Progress, Widget, BlockSize.Large),
    ProgressConsistency(BlockPage.Progress, Widget, BlockSize.Large),
    ProgressRun(BlockPage.Progress, Widget, placed = false),
    ProgressChallenges(BlockPage.Progress, Widget, BlockSize.Large),
    ProgressSummary(BlockPage.Progress, Widget, BlockSize.Large),
    ProgressZones(BlockPage.Progress, Widget, BlockSize.Large),
    ProgressVersus(BlockPage.Progress, Widget, BlockSize.Wide, placed = false),
    ProgressThen(BlockPage.Progress, Widget, BlockSize.Large, placed = false),
    ProgressRound(BlockPage.Progress, Widget, BlockSize.Large, placed = false),
    ProgressHour(BlockPage.Progress, Widget, BlockSize.Large, placed = false),
    ProgressRanks(BlockPage.Progress, Widget, BlockSize.Large, placed = false),
    BodyWeight(BlockPage.Body),
    BodyGoal(BlockPage.Body),
    BodyChange(BlockPage.Body),
    BodyRest(BlockPage.Body),
    BodyCoach(BlockPage.Body),
    // La grasa ya sale en lo que ha cambiado
    BodyFat(BlockPage.Body, Widget, placed = false),
    BodyWaist(BlockPage.Body, Widget),
    BodyBmi(BlockPage.Body, Widget),
    BodyMuscle(BlockPage.Body, Widget),
    BodyWater(BlockPage.Body, Widget),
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

/** [looks]: las variantes que se eligieron, como mucho una por tamaño. Al cambiar de tamaño y volver, sigue la que se puso. */
data class PlacedBlock(val block: Block, val size: BlockSize = block.size, val looks: Set<BlockLook> = emptySet())

/** Qué bloques lleva cada pantalla, en qué orden, de qué tamaño y con qué variante. */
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
            val said = text.split(':')
            val block = blockOf(said.first()) ?: return@mapNotNull null
            val size = words.entries.find { it.value == said.getOrNull(1) }?.key
            val looks = said.drop(1).mapNotNull { name -> BlockLook.entries.find { it.name == name } }.filter { look -> block.sizes.any { look in block.looks(it).drop(1) } }
            PlacedBlock(block, size?.takeIf { it in block.sizes } ?: block.size, looks.toSet())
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
        val mine = blocks.map { (listOfNotNull(it.block.name, words[it.size].takeIf { _ -> it.size != it.block.size }) + it.looks.map(BlockLook::name)).joinToString(":") }
        return (listOf(MARK) + mine + missing(page, blocks).map { "$OUT${it.name}" }).joinToString(",")
    }

    fun missing(page: BlockPage, blocks: List<PlacedBlock>): List<Block> =
        Block.entries.filter { it.page == page } - blocks.map { it.block }.toSet()

    fun add(blocks: List<PlacedBlock>, block: Block) = if (blocks.any { it.block == block }) blocks else blocks + PlacedBlock(block)

    fun remove(blocks: List<PlacedBlock>, block: Block) = blocks.filter { it.block != block }

    fun resize(blocks: List<PlacedBlock>, block: Block, size: BlockSize) =
        blocks.map { if (it.block == block && size in block.sizes) it.copy(size = size) else it }

    /** Pone a [block] la variante [look] en el tamaño que tiene. La de fábrica no se apunta. */
    fun restyle(blocks: List<PlacedBlock>, block: Block, look: BlockLook) = blocks.map { one ->
        val here = one.block.looks(one.size)
        if (one.block != block || look !in here) one else one.copy(looks = one.looks - here.toSet() + setOfNotNull(look.takeIf { it != here.first() }))
    }

    /** Pone [block] en el sitio de [target]. Los que no se ven por no tener nada que enseñar no estorban: se cuenta por bloque, no por posición. */
    fun move(blocks: List<PlacedBlock>, block: Block, target: Block) =
        blocks.moved(blocks.indexOfFirst { it.block == block }, blocks.indexOfFirst { it.block == target })

    /** Hasta dónde se busca pareja para uno pequeño: traer uno del final sería mover lo que la persona puso allí. */
    private const val NEAR = 2

    /** El orden en que se ven: si a uno pequeño le queda un hueco al lado, sube el siguiente pequeño que esté cerca. */
    fun flow(blocks: List<PlacedBlock>): List<PlacedBlock> {
        val left = blocks.toMutableList()
        val shown = mutableListOf<PlacedBlock>()
        while (left.isNotEmpty()) {
            val one = left.removeAt(0)
            shown += one
            if (one.size != BlockSize.Small) continue
            val pair = left.take(NEAR + 1).indexOfFirst { it.size == BlockSize.Small }
            if (pair >= 0) shown += left.removeAt(pair)
        }
        return shown
    }

    /** [blocks] con los que se ven en el orden de [shown], para mover sobre lo que hay en pantalla. */
    fun follow(blocks: List<PlacedBlock>, shown: List<PlacedBlock>): List<PlacedBlock> {
        val seen = shown.iterator()
        val names = shown.map { it.block }.toSet()
        return blocks.map { if (it.block in names) seen.next() else it }
    }

    /**
     * Lo que ocupa cada uno de los que se ven, ya en su orden. Cada cual, el tamaño que se le puso: estirar uno pequeño lo cambiaba por otro
     * widget. Solo se estira el que se ha quedado solo porque su pareja aún no tiene nada que enseñar ([all] es la pantalla entera).
     */
    fun sizes(shown: List<PlacedBlock>, all: List<PlacedBlock> = shown): List<BlockSize> {
        val paired = flow(all).let { flow -> alone(flow).let { alone -> flow.map { it.block } - alone.toSet() } }.toSet()
        val lonely = alone(shown).toSet()
        return shown.map { if (it.block in lonely && it.block in paired) BlockSize.Wide else it.size }
    }

    private fun alone(shown: List<PlacedBlock>): List<Block> {
        val alone = mutableListOf<Block>()
        var index = 0
        while (index < shown.size) {
            if (shown[index].size == BlockSize.Small) if (shown.getOrNull(index + 1)?.size == BlockSize.Small) index++ else alone += shown[index].block
            index++
        }
        return alone
    }
}
