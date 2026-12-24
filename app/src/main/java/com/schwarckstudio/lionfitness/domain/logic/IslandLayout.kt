package com.schwarckstudio.lionfitness.domain.logic

/** A dónde llevan la isla de navegación y su menú, en el orden del menú. El nombre se guarda: no se cambia. */
enum class Destination { Home, Progress, Training, Body, Profile, Community, Exercises, Journal, Challenges, Photos, Tools, Coach, News, Settings }

/** Qué lleva la isla. El menú va siempre al final de ella y tiene lo que no esté puesto. */
object IslandLayout {
    /** Con más, los nombres ya no caben en un teléfono. */
    const val MAX = 5
    val default = listOf(Destination.Home, Destination.Progress, Destination.Training, Destination.Body)

    /** Atrás siempre acaba en Inicio: quitarlo dejaría a la persona sin saber dónde está. */
    fun isFixed(destination: Destination) = destination == Destination.Home

    /** Lo guardado, sin lo que ya no exista ni lo repetido. Sin nada guardado, la de fábrica. */
    fun read(saved: String?): List<Destination> {
        val items = saved?.split(',')?.mapNotNull { name -> Destination.entries.firstOrNull { it.name == name.trim() } }?.distinct()
        if (items.isNullOrEmpty()) return default
        val withHome = if (items.any(::isFixed)) items else listOf(Destination.Home) + items
        // Si sobran, se queda Inicio aunque fuera el último
        return withHome.filterIndexed { index, it -> isFixed(it) || index - withHome.take(index).count(::isFixed) < MAX - 1 }
    }

    fun write(items: List<Destination>): String = items.joinToString(",") { it.name }

    fun inMenu(items: List<Destination>): List<Destination> = Destination.entries - items.toSet()

    fun canAdd(items: List<Destination>) = items.size < MAX

    fun add(items: List<Destination>, destination: Destination) =
        if (destination in items || !canAdd(items)) items else items + destination

    fun remove(items: List<Destination>, destination: Destination) = if (isFixed(destination)) items else items - destination

    /** Las secciones de siempre llevan la isla aunque no estén puestas en ella; el resto, solo si lo están. */
    fun hasIsland(items: List<Destination>, destination: Destination) = destination in items || destination in default
}

/** La lista con uno cambiado de sitio. Fuera de rango, la misma. */
fun <T> List<T>.moved(from: Int, to: Int): List<T> =
    if (from == to || from !in indices || to !in indices) this else toMutableList().apply { add(to, removeAt(from)) }
