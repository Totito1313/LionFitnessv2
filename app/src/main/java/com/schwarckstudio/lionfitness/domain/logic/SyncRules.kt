package com.schwarckstudio.lionfitness.domain.logic

/** Qué se hace con algo que llega de la nube. */
enum class SyncChoice { Take, Keep }

/**
 * Gana lo último que hizo la persona, lo hiciera donde lo hiciera. Si aquí no se ha tocado, se toma lo que llega; si se tocó en los dos
 * sitios a la vez, se toma lo de la nube, para que todos los teléfonos acaben igual.
 */
fun chooseSide(changedHere: Long?, changedThere: Long): SyncChoice =
    if (changedHere != null && changedHere > changedThere) SyncChoice.Keep else SyncChoice.Take

/**
 * Si lo que hay en el teléfono se puede juntar con esa cuenta. Lo que se hizo sin cuenta pasa a ser de la primera con la que se entra; lo de
 * otra cuenta no se mezcla nunca, porque sería meterle a una persona los entrenamientos de otra.
 */
fun canJoin(owner: String?, account: String): Boolean = owner == null || owner == account

/** Reparte lo que hay que subir en tandas de como mucho [items] cosas y [weight] letras. Lo que pesa más que eso va solo. */
fun <T> inBatches(all: List<T>, items: Int, weight: Int, weigh: (T) -> Int): List<List<T>> {
    val batches = mutableListOf<MutableList<T>>()
    var filled = 0
    all.forEach { one ->
        val heavy = weigh(one)
        if (batches.isEmpty() || batches.last().size == items || filled + heavy > weight) {
            batches += mutableListOf<T>()
            filled = 0
        }
        batches.last() += one
        filled += heavy
    }
    return batches
}
