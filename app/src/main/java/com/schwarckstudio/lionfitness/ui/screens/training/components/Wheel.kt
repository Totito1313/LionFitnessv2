package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.calculateTargetValue
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import kotlin.math.abs
import kotlin.math.roundToInt

/** Lo que frena la rueda sola: con menos sigue girando más rato. */
private const val Friction = 0.8f

/** El resorte con el que va a una cifra exacta sin que la hayan tirado, y el más blando con el que se posa al frenar. */
private const val Step = 450f
private const val Softest = 20f

/** Lo que cede al tirar de ella cuando ya no hay más cifras por ese lado. */
private const val Give = 0.3f

/**
 * Cuánto ha girado una rueda de cifras. Se cuenta en cifras: 1,5 es a medio camino entre la segunda y la tercera de encima de la que había.
 * Lo que se guarda va por su cuenta: al soltarla se sabe ya dónde va a parar, así que se anota en ese momento y no al pararse; quien dé por
 * hecha la serie con la rueda aún girando se lleva la buena.
 */
@Stable
internal class WheelSpin(private val decay: DecayAnimationSpec<Float> = exponentialDecay(Friction)) {
    private var position by mutableFloatStateOf(0f)
    private var origin by mutableIntStateOf(0)
    private var goal = 0
    private var written: String? = null
    private var waiting = 0

    /** Dónde está respecto a la cifra guardada. Se lee al dibujar. */
    val turn: Float get() = position - origin

    /** La cifra que está más cerca del centro. */
    val nearest: Int by derivedStateOf { (position - origin).roundToInt() }
    val isStill: Boolean by derivedStateOf { position == origin.toFloat() }

    /** Lo guardado ya es [text]. Si lo cambió la rueda, sigue girando desde donde iba; si fue otra cosa, se queda en ello. */
    fun follow(text: String) {
        if (written == text) return
        if (written != null) {
            if (waiting != 0) origin += waiting else { origin = 0; position = 0f; goal = 0 }
        }
        waiting = 0
        written = text
    }

    /** Un tirón del dedo, en cifras. [least] y [most] son hasta dónde hay. */
    fun drag(by: Float, least: Int, most: Int) {
        val next = position + by
        val isPast = next < origin + least || next > origin + most
        position = if (isPast) position + by * Give else next
    }

    /** Dónde se para si se suelta con [velocity] cifras por segundo. */
    fun restingFrom(velocity: Float, least: Int, most: Int): Int = decay.calculateTargetValue(turn, velocity).roundToInt().coerceIn(least, most)

    /** Lo que falta para la cifra [steps] pasos más allá de a donde ya iba. */
    fun next(steps: Int): Int = goal - origin + steps

    /** Gira hasta [steps] cifras de la guardada. [save] la guarda, si es otra. */
    suspend fun goTo(steps: Int, velocity: Float = 0f, save: (steps: Int) -> Unit) {
        goal = origin + steps
        if (steps != 0) {
            waiting = steps
            save(steps)
        }
        val target = goal.toFloat()
        // Con esta fuerza, el resorte frena igual que frenaría una rueda suelta, pero acaba en la cifra
        val brake = if (abs(velocity) < 1f) Step else (velocity / (target - position).let { if (abs(it) < 0.2f) 0.2f else it }).let { it * it }.coerceIn(Softest, Step)
        AnimationState(position, velocity).animateTo(target, spring(1f, brake)) { position = value }
        position = target
    }
}
