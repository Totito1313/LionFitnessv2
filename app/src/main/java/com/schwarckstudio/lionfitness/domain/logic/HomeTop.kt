package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.inLanguage

/** Cómo se ve lo de arriba de Inicio cuando se sigue un plan. Lo elige la persona. */
enum class HomeTop(private val es: String, private val en: String, private val noteEs: String, private val noteEn: String) {
    Slide("Deslizar", "Slide", "Una carta y las otras asomando a los lados", "One card, with the others peeking at the sides"),
    Poster("Póster entero", "Full poster", "Lo de hoy llena la parte de arriba", "Today fills the whole top"),
    Deck("Mazo", "Deck", "Lo de hoy delante y lo que sigue asomando debajo", "Today in front, with what’s next peeking below");

    val label: String get() = inLanguage(es, en)
    val note: String get() = inLanguage(noteEs, noteEn)

    companion object {
        fun read(saved: String?): HomeTop = entries.find { it.name == saved } ?: Slide
    }
}

/** En qué está un día del plan, visto desde hoy. */
enum class DayState { Rest, Done, Missed, Today, Ahead }

fun dayState(hasRoutine: Boolean, isDone: Boolean, day: Int, today: Int): DayState = when {
    !hasRoutine -> DayState.Rest
    isDone -> DayState.Done
    day < today -> DayState.Missed
    day == today -> DayState.Today
    else -> DayState.Ahead
}

/** Los días que asoman debajo del que se mira: los siguientes de la semana y, al acabarse, los del principio. */
fun deckOrder(front: Int, days: Int, shown: Int): List<Int> = (1..minOf(shown, days - 1)).map { (front + it) % days }
