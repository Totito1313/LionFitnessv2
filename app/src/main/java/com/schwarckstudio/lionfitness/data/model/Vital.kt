package com.schwarckstudio.lionfitness.data.model

/**
 * Lo que mide el reloj sin que la persona haga nada, o casi. El nombre se guarda: no se cambia. [least] y [most]: fuera de ahí es un error de la medida.
 * No está con las medidas del cuerpo porque es más íntimo: se queda en el teléfono y no va a la copia en la nube.
 */
enum class Vital(val unit: String, val least: Double, val most: Double, val decimals: Int = 0) {
    /** Horas dormidas, sin los ratos despierto. */
    SLEEP("h", 0.25, 20.0, 1),
    /** El pulso medio mientras se duerme. */
    PULSE("ppm", 25.0, 160.0),
    OXYGEN("%", 50.0, 100.0),
    VO2("ml/kg/min", 10.0, 100.0, 1),
    /** Lo que gasta el cuerpo en un día sin moverse. */
    BASAL("kcal", 500.0, 6_000.0);

    /** Si se mide muchas veces al día cuenta la media; si es un cálculo del reloj, el último. */
    val isAveraged: Boolean get() = this == PULSE || this == OXYGEN
}
