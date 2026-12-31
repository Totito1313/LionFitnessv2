package com.schwarckstudio.lionfitness.domain.logic

/**
 * Lo que se puede apagar entero. Apagado desaparece de la vista y no se borra nada: al encenderlo, todo sigue ahí. El nombre se guarda: no se cambia.
 * [destinations] y [blocks]: las secciones del menú y los bloques que se van con él.
 */
enum class Module(val destinations: Set<Destination> = emptySet(), val blocks: Set<Block> = emptySet()) {
    Effort(blocks = setOf(Block.HomeEffort, Block.ProgressEffort)),
    Loading(blocks = setOf(Block.HomeBar)),
    Strength(setOf(Destination.Tools), setOf(Block.HomeStrength, Block.ProgressStrength, Block.ProgressLifts)),
    Ranks(blocks = setOf(Block.HomeRanks, Block.ProgressRanks, Block.MusclesRanking)),
    Motivation(
        setOf(Destination.Challenges),
        setOf(
            Block.HomeRun, Block.HomeNear, Block.HomeChallenges, Block.HomeRound, Block.HomeYear, Block.HomeRecap, Block.HomeThen,
            Block.ProgressRun, Block.ProgressNear, Block.ProgressChallenges, Block.ProgressRound, Block.ProgressThen
        )
    ),
    Coach(setOf(Destination.Coach), setOf(Block.HomeCoach, Block.HomeRest, Block.ProgressCoach, Block.ProgressRest, Block.BodyCoach, Block.MusclesCoach)),
    Journal(setOf(Destination.Journal), setOf(Block.HomeMood)),
    Measures(setOf(Destination.Photos), setOf(Block.HomeWeight, Block.HomeTape, Block.BodyPhotos)),
    Community(setOf(Destination.Community)),
    Watch;

    companion object {
        fun of(name: String): Module? = entries.find { it.name == name }
    }
}

/** Conjuntos ya preparados: con todo, o solo para apuntar lo que se levanta. [off]: lo que apaga cada uno. */
enum class ModuleSet(val off: Set<Module>) { Everything(emptySet()), Essential(Module.entries.toSet() - setOf(Module.Loading, Module.Watch)) }

/** Las que siguen a la vista con esos módulos apagados. */
fun List<Destination>.without(off: Set<Module>): List<Destination> = off.flatMap { it.destinations }.toSet().let { gone -> filter { it !in gone } }

/** Quien apaga este bloque; null si se ve. */
fun Block.offIn(off: Set<Module>): Module? = off.find { this in it.blocks }
