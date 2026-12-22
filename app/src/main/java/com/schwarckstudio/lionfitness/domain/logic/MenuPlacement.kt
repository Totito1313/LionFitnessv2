package com.schwarckstudio.lionfitness.domain.logic

/** Dónde se abre un menú y desde qué punto suyo crece, de 0 a 1 en cada eje: el que queda sobre el botón. */
data class MenuPlacement(val x: Int, val y: Int, val originX: Float, val originY: Float)

/**
 * Coloca un menú de [width] × [height] junto a su botón, que ocupa de [left] a [right] y de [top] a [bottom] en una ventana de
 * [windowWidth] × [windowHeight]. Va debajo, separado [gap]; si no cabe, encima; y si tampoco, donde menos se corte. Se alinea con
 * el borde izquierdo del botón o, si se saldría, con el derecho. Con [covering] tapa el botón, desde su esquina de arriba a la
 * derecha. Nunca se acerca a los bordes más de [margin].
 */
fun placeMenu(
    left: Int, top: Int, right: Int, bottom: Int, width: Int, height: Int, windowWidth: Int, windowHeight: Int, gap: Int, margin: Int,
    covering: Boolean = false
): MenuPlacement {
    fun within(value: Int, size: Int, window: Int) = value.coerceIn(margin.coerceAtMost((window - size).coerceAtLeast(0)), (window - size - margin).coerceAtLeast(margin.coerceAtMost((window - size).coerceAtLeast(0))))
    val x = within(if (covering || left + width > windowWidth - margin) right - width else left, width, windowWidth)
    val below = bottom + gap
    val above = top - gap - height
    // Un botón a medias fuera de la pantalla no se lleva el menú con él
    val y = within(
        when {
            covering -> top
            below + height <= windowHeight - margin -> below
            above >= margin -> above
            else -> if (windowHeight - bottom >= top) below else above
        }, height, windowHeight
    )
    // El punto del menú más cercano al centro del botón; si lo tapa, su esquina
    fun origin(anchor: Int, start: Int, size: Int) = if (size <= 0) 0f else ((anchor - start).toFloat() / size).coerceIn(0f, 1f)
    return MenuPlacement(
        x, y, if (covering) origin(right, x, width) else origin((left + right) / 2, x, width),
        if (covering) origin(top, y, height) else origin((top + bottom) / 2, y, height)
    )
}
