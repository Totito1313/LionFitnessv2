package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.toLocalText
import java.util.Locale

/** Con decimales solo si los hay: «6» y «4,5». */
private fun Float.short(): String = toDouble().toLocalText(Locale.forLanguageTag(inLanguage("es", "en")), 1)

/** «y», o «e» delante de un sonido «i»: glúteos e isquiotibiales. */
internal fun andBefore(word: String): String = if (word.startsWith("i", true) || word.startsWith("hi", true) && !word.startsWith("hie", true)) "e" else "y"

/** Dicho a la persona. No sale de una pantalla porque se guarda con la rutina. */
fun PickReason.text(): String = when (this) {
    is PickReason.Start -> muscle.label.lowercase().let { inLanguage("Para el objetivo de $from series de $it por semana.", "Towards the goal of $from $it sets a week.") }
    is PickReason.Behind -> {
        val name = muscle.label.lowercase()
        if (done == 0f) inLanguage("Llevas 7 días sin series de $name y tu meta son $from.", "You’ve had no $name sets in 7 days and your goal is $from.")
        else inLanguage("Llevas ${done.short()} series de $name en 7 días y tu meta son $from.", "You’ve done ${done.short()} $name sets in 7 days and your goal is $from.")
    }
    is PickReason.Room -> muscle.label.lowercase().let { inLanguage("A $it aún le caben series: llevas ${done.short()} y tu tope son $to.", "There’s still room for $it: ${done.short()} done and your top is $to.") }
    is PickReason.Forgotten -> part.label.lowercase().let { inLanguage("Da en $it, lo que menos has tocado en dos semanas.", "It hits the $it, what you’ve worked the least in two weeks.") }
    is PickReason.Away -> inLanguage("Hace $weeks semanas que no lo haces.", "You haven’t done it for $weeks weeks.")
    is PickReason.Compound -> muscles.map { it.label.lowercase() }.let { names ->
        val list = names.dropLast(1).joinToString(", ")
        inLanguage("Es compuesto: trabaja a la vez $list ${andBefore(names.last())} ${names.last()}.", "It’s a compound: it works $list and ${names.last()} at once.")
    }
    is PickReason.Comfortable -> inLanguage("Te sienta bien: sin molestias las $times veces que lo contaste.", "It feels good to you: no pain any of the $times times you logged it.")
    PickReason.New -> inLanguage("No lo has probado: empieza con poco peso.", "You haven’t tried it: start light.")
    PickReason.Favorite -> inLanguage("Es de tus favoritos.", "It’s one of your favourites.")
}
