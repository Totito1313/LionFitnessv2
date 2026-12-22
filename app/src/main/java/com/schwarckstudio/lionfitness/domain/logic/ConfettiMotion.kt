package com.schwarckstudio.lionfitness.domain.logic

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class ConfettiShape { Paper, Ribbon, Plate }

/**
 * Un papelito. Las distancias y velocidades van en anchos o altos de pantalla, así que sube lo mismo en cualquier teléfono, salvo
 * [sway], que va en dp. El aire lo frena hasta que solo cae, despacio y meciéndose.
 */
class ConfettiPiece(
    val fromLeft: Boolean, val delay: Float, private val reach: Float, private val rise: Float, private val drag: Float, private val fall: Float,
    private val sway: Float, private val swaySpeed: Float, private val phase: Float, private val turnSpeed: Float, private val flipSpeed: Float,
    val size: Float, val shape: ConfettiShape, val color: Int
) {
    /** A qué altura sale: 1 es el borde de abajo. */
    private val start = StartsAt

    fun age(seconds: Float): Float = seconds - delay

    /** Lo que ya frenó el aire: de 0 a 1. */
    private fun slowed(age: Float) = 1f - exp(-drag * age)

    fun x(age: Float): Float = (if (fromLeft) -Outside + reach * slowed(age) else 1f + Outside - reach * slowed(age))

    fun y(age: Float): Float = start - (rise + fall) / drag * slowed(age) + fall * age

    /** Cuánto se mece, en dp. Al salir disparado no se mece. */
    fun swayAt(age: Float): Float = sway * sin(swaySpeed * age + phase) * min(1f, age / 0.9f)

    /** El giro en el plano, en grados: rápido al salir. */
    fun turn(age: Float): Float = phase * 57f + turnSpeed * (age + slowed(age))

    /** La vuelta que da sobre sí mismo, en radianes: su coseno es el ancho que se le ve, y el signo, la cara. */
    fun flip(age: Float): Float = phase + flipSpeed * age

    companion object {
        private const val Outside = 0.03f
        private const val StartsAt = 0.94f
    }
}

/** Dos cañones, uno en cada esquina de abajo, que disparan casi a la vez y sueltan un segundo golpe más corto. Con la misma [seed], el mismo confeti. */
fun throwConfetti(count: Int, colors: Int, seed: Int): List<ConfettiPiece> {
    val random = Random(seed)
    fun between(from: Float, to: Float) = from + random.nextFloat() * (to - from)
    return List(count) { index ->
        val second = index % 3 == 2
        val left = index % 2 == 0
        ConfettiPiece(
            fromLeft = left,
            delay = (if (left) 0f else 0.07f) + (if (second) 0.28f else 0f) + random.nextFloat() * 0.07f,
            reach = between(0.06f, 1f),
            rise = if (second) between(0.9f, 1.5f) else between(1.2f, 2.15f),
            drag = between(1.45f, 1.9f),
            fall = between(0.2f, 0.36f),
            sway = between(6f, 22f),
            swaySpeed = between(1.8f, 4.2f),
            phase = between(0f, 2f * PI.toFloat()),
            turnSpeed = between(-150f, 150f),
            flipSpeed = between(3.5f, 10f) * if (random.nextBoolean()) 1f else -1f,
            size = between(0.75f, 1.25f),
            shape = when (index % 9) { 0, 5 -> ConfettiShape.Ribbon; 3 -> ConfettiShape.Plate; else -> ConfettiShape.Paper },
            color = random.nextInt(colors.coerceAtLeast(1))
        )
    }
}
