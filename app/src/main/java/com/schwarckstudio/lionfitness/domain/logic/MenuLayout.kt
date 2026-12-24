package com.schwarckstudio.lionfitness.domain.logic

/** Lo que lleva el menú de la barra, en qué orden y qué se ha quitado de él. */
data class MenuItems(val shown: List<Destination>, val hidden: List<Destination>)

/** Qué hay en el menú de la barra. Lo que esté puesto en la isla no se repite en él. */
object MenuLayout {
    private const val OUT = '-'

    /** Se llega a ella desde otros sitios; quien la quiera a un toque la pone. */
    private val waiting = setOf(Destination.Coach)

    /** Desde Ajustes se vuelve a poner todo lo demás: sin él no habría vuelta atrás. */
    fun isFixed(destination: Destination) = destination == Destination.Settings

    /** Lo guardado, menos lo que ya va en la [island]. Lo que llegue con una versión nueva se pone en su sitio de siempre, para que se vea. */
    fun read(saved: String?, island: List<Destination>): MenuItems {
        fun named(name: String) = Destination.entries.firstOrNull { it.name == name.trim() }
        val said = saved.orEmpty().split(',').filter { it.isNotBlank() }
        val hidden = if (said.isEmpty()) waiting else said.filter { it.startsWith(OUT) }.mapNotNull { named(it.drop(1)) }.filterNot(::isFixed).toSet()
        val placed = said.filterNot { it.startsWith(OUT) }.mapNotNull(::named).distinct()
        val shown = Destination.entries.filter { it !in placed && it !in hidden }.fold(placed) { all, new ->
            val before = Destination.entries.take(new.ordinal).reversed().firstNotNullOfOrNull { one -> all.indexOf(one).takeIf { it >= 0 } } ?: -1
            all.take(before + 1) + new + all.drop(before + 1)
        }
        return MenuItems(shown.filter { it !in island && it !in hidden }, Destination.entries.filter { it in hidden && it !in island })
    }

    /** Null si es la de fábrica: así llegan también los cambios de una versión nueva. */
    fun write(items: MenuItems): String? {
        val text = (items.shown.map { it.name } + items.hidden.map { "$OUT${it.name}" }).joinToString(",")
        return text.takeIf { read(it, emptyList()) != read(null, emptyList()) }
    }

    fun hide(items: MenuItems, destination: Destination) = if (isFixed(destination) || destination !in items.shown) items else MenuItems(items.shown - destination, items.hidden + destination)
    fun show(items: MenuItems, destination: Destination) = if (destination !in items.hidden) items else MenuItems(items.shown.dropLast(1) + destination + items.shown.takeLast(1), items.hidden - destination)
}
