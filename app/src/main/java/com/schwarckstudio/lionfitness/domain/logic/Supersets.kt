package com.schwarckstudio.lionfitness.domain.logic

/**
 * Quién va con quién en una lista de ejercicios. Cada posición lleva el id de su superserie, o null.
 * Sirve igual para la rutina que se planea y para el entrenamiento en curso.
 */
object Supersets {

    /** Une el de [index] con el de abajo; si alguno ya estaba en una superserie, se amplía esa. */
    fun link(ids: List<String?>, index: Int, newId: () -> String): List<String?> {
        if (index !in 0 until ids.lastIndex) return ids
        val absorbed = ids[index + 1]
        val superset = ids[index] ?: absorbed ?: newId()
        return ids.mapIndexed { i, id -> if (i == index || i == index + 1 || (absorbed != null && id == absorbed)) superset else id }
    }

    /** Saca el de [index] de su superserie. */
    fun unlink(ids: List<String?>, index: Int): List<String?> = tidy(ids.mapIndexed { i, id -> id.takeIf { i != index } })

    /**
     * Una superserie son al menos dos ejercicios seguidos. Lo que quede suelto deja de serlo, y si algo
     * la partió en dos, cada parte sigue por su cuenta.
     */
    fun tidy(ids: List<String?>): List<String?> {
        val result = ids.toMutableList()
        val used = mutableSetOf<String>()
        var start = 0
        while (start < ids.size) {
            var end = start + 1
            while (end < ids.size && ids[end] == ids[start]) end++
            val id = ids[start]
            if (id != null) {
                val kept = if (end - start < 2) null else if (used.add(id)) id else "$id-$start"
                for (i in start until end) result[i] = kept
            }
            start = end
        }
        return result
    }
}
