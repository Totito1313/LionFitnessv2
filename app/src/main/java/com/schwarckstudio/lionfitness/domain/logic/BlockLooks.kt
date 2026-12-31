package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.inLanguage

/** Una manera de dibujar un widget: cuenta lo mismo que las demás de su tamaño. */
enum class BlockLook(private val es: String, private val en: String) {
    Pills("Píldoras", "Pills"), ByKilos("Según los kilos", "By weight"),
    Bar("Barra", "Barbell"), Flame("Llama", "Flame"), Ring("Anillo", "Ring"),
    Reps("Rep a rep", "Rep by rep"), Stairs("Escalera", "Stairs"), Loaded("Los discos", "The plates"),
    Closest("El más cercano", "The closest"), All("Todos", "All of them"), Rings("Anillos", "Rings"),
    Gold("Disco de oro", "Gold plate"), Days("Los días", "The days"), Last("El último", "The latest"),
    Poster("Póster", "Poster"), Moves("Con qué hacerlo", "How to do it"), Muscle("El músculo", "The muscle"),
    Count("Cuántos son", "How many"), Seesaw("Balanza", "Seesaw"),
    Wheel("Rueda", "Wheel"), WheelAndList("Rueda y lista", "Wheel and list"), Each("Por entreno", "Per workout"), Ribbon("Cinta", "Ribbon"), Towers("Torres", "Towers"), PerRoutine("Por rutina", "Per routine"),
    FromBody("Desde el cuerpo", "From the body"), Levels("Niveles", "Levels"), Rose("Rosa", "Rose"),
    Race("Carrera", "Race"), Piles("Pilas de discos", "Piles of plates"),
    Medals("Los siete días", "The seven days"), Capsule("Como en el reloj", "Like on the watch"),
    Reserve("Lo que te guardas", "What you keep"), ByWeek("Semana a semana", "Week by week");

    val label: String get() = inLanguage(es, en)
}

/** Las de un widget en un tamaño. */
private infix fun BlockSize.looks(looks: List<BlockLook>) = this to looks

private val Run = mapOf(BlockSize.Small looks listOf(BlockLook.Bar, BlockLook.Flame, BlockLook.Ring))
private val Near = mapOf(BlockSize.Small looks listOf(BlockLook.Reps, BlockLook.Stairs, BlockLook.Loaded))
private val Records = mapOf(BlockSize.Small looks listOf(BlockLook.Gold, BlockLook.Days, BlockLook.Last))
private val Challenges = mapOf(BlockSize.Small looks listOf(BlockLook.Closest, BlockLook.All, BlockLook.Rings))
private val Kilos = mapOf(BlockSize.Small looks listOf(BlockLook.Count, BlockLook.Seesaw))
private val Balances = mapOf(BlockSize.Wide looks listOf(BlockLook.FromBody, BlockLook.Levels, BlockLook.Rose))
private val Effort = mapOf(BlockSize.Large looks listOf(BlockLook.Reserve, BlockLook.ByWeek))
private val Month = mapOf(BlockSize.Wide looks listOf(BlockLook.Race, BlockLook.Piles), BlockSize.Large looks listOf(BlockLook.Race, BlockLook.Poster))
private val Time = mapOf(
    BlockSize.Small looks listOf(BlockLook.Wheel, BlockLook.Each), BlockSize.Wide looks listOf(BlockLook.Ribbon, BlockLook.WheelAndList), BlockSize.Large looks listOf(BlockLook.Towers, BlockLook.PerRoutine)
)

private val Block.allLooks: Map<BlockSize, List<BlockLook>>
    get() = when (this) {
        Block.HomeStreak -> mapOf(BlockSize.Small looks listOf(BlockLook.Pills, BlockLook.ByKilos), BlockSize.Wide looks listOf(BlockLook.Medals, BlockLook.Capsule))
        Block.HomeCoach -> mapOf(BlockSize.Small looks listOf(BlockLook.Poster, BlockLook.Moves, BlockLook.Muscle))
        Block.HomeRun, Block.ProgressRun -> Run
        Block.HomeNear, Block.ProgressNear -> Near
        Block.HomeRecords, Block.ProgressRecords -> Records
        Block.HomeChallenges, Block.ProgressChallenges -> Challenges
        Block.HomeVolume, Block.ProgressVolume -> Kilos
        Block.HomeBalance, Block.ProgressZones -> Balances
        Block.HomeEffort, Block.ProgressEffort -> Effort
        Block.HomeMonth, Block.ProgressMonth -> Month
        Block.HomeTime, Block.ProgressTime -> Time
        else -> emptyMap()
    }

/**
 * Las maneras de verlo en ese tamaño, la de fábrica primero. Vacío si solo hay una. Dentro de un widget, una que no es la de fábrica solo
 * vale para un tamaño: así se apuntan sin decir de cuál son.
 */
fun Block.looks(size: BlockSize): List<BlockLook> = allLooks[size].orEmpty()

/** Con la que se ve en [size]: la elegida o, si ahí no la hay, la primera. Null si solo hay una. */
fun PlacedBlock.lookIn(size: BlockSize): BlockLook? = block.looks(size).let { all -> all.find { it in looks } ?: all.firstOrNull() }
