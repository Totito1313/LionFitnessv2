package com.schwarckstudio.lionfitness.ui.screens.admin

import com.schwarckstudio.lionfitness.domain.logic.CoachRules
import com.schwarckstudio.lionfitness.domain.logic.LoadRules
import com.schwarckstudio.lionfitness.domain.logic.RestRules
import com.schwarckstudio.lionfitness.domain.logic.RoutineRules
import com.schwarckstudio.lionfitness.domain.logic.TipRules
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.toLocalText
import java.util.Locale
import kotlin.math.roundToInt

/** Un criterio de las recomendaciones: cómo se llama, qué cambia y entre qué valores se mueve, en pasos de [step]. */
internal class CoachKnob(
    private val es: String, private val en: String, private val noteEs: String, private val noteEn: String, private val from: Double, private val to: Double, private val step: Double, private val unit: String,
    private val read: (CoachRules) -> Double, private val write: (CoachRules, Double) -> CoachRules
) {
    val label: String get() = inLanguage(es, en)
    val note: String get() = inLanguage(noteEs, noteEn)
    val steps: Int get() = ((to - from) / step).roundToInt()

    fun position(rules: CoachRules): Int = ((read(rules) - from) / step).roundToInt().coerceIn(0, steps)
    fun move(rules: CoachRules, position: Int): CoachRules = write(rules, from + position * step)
    fun text(rules: CoachRules): String = read(rules).toLocalText(Locale.forLanguageTag(inLanguage("es", "en")), 1) + if (unit.isEmpty()) "" else " $unit"
    fun changed(rules: CoachRules): Boolean = position(rules) != position(CoachRules())
    fun reset(rules: CoachRules): CoachRules = write(rules, read(CoachRules()))
}

internal class CoachKnobGroup(private val es: String, private val en: String, val knobs: List<CoachKnob>) {
    val title: String get() = inLanguage(es, en)
}

private fun load(es: String, en: String, noteEs: String, noteEn: String, from: Double, to: Double, step: Double, unit: String, read: (LoadRules) -> Number, write: (LoadRules, Double) -> LoadRules) =
    CoachKnob(es, en, noteEs, noteEn, from, to, step, unit, { read(it.load).toDouble() }) { rules, value -> rules.copy(load = write(rules.load, value)) }

private fun rest(es: String, en: String, noteEs: String, noteEn: String, from: Double, to: Double, step: Double, unit: String, read: (RestRules) -> Number, write: (RestRules, Double) -> RestRules) =
    CoachKnob(es, en, noteEs, noteEn, from, to, step, unit, { read(it.rest).toDouble() }) { rules, value -> rules.copy(rest = write(rules.rest, value)) }

private fun routine(es: String, en: String, noteEs: String, noteEn: String, from: Double, to: Double, step: Double, unit: String, read: (RoutineRules) -> Number, write: (RoutineRules, Double) -> RoutineRules) =
    CoachKnob(es, en, noteEs, noteEn, from, to, step, unit, { read(it.routine).toDouble() }) { rules, value -> rules.copy(routine = write(rules.routine, value)) }

private fun tip(es: String, en: String, noteEs: String, noteEn: String, from: Double, to: Double, step: Double, unit: String, read: (TipRules) -> Number, write: (TipRules, Double) -> TipRules) =
    CoachKnob(es, en, noteEs, noteEn, from, to, step, unit, { read(it.tip).toDouble() }) { rules, value -> rules.copy(tip = write(rules.tip, value)) }

/** Todos los criterios, por temas. */
internal val CoachKnobGroups: List<CoachKnobGroup> = listOf(
    CoachKnobGroup("Rutinas: cuánto", "Routines: how much", listOf(
        routine("Series por ejercicio", "Sets per exercise", "Sube o baja una según falte mucho o poco", "One more or less depending on how much is missing", 2.0, 6.0, 1.0, "", { it.setsEach }) { rules, value -> rules.copy(setsEach = value.toInt()) },
        routine("Series de un músculo al día", "Sets per muscle a day", "El tope que se le da en una sola rutina", "The most it gets in a single routine", 4.0, 16.0, 1.0, "", { it.mostPerMuscle }) { rules, value -> rules.copy(mostPerMuscle = value.toInt()) },
        routine("Días de descanso", "Rest days", "Un músculo trabajado hace menos recibe un tercio", "A muscle worked more recently gets a third", 1.0, 5.0, 1.0, "", { it.restDays }) { rules, value -> rules.copy(restDays = value.toInt()) },
        routine("Esfuerzo que se pide", "Effort asked for", "RPE 8 es dejar dos repeticiones por hacer", "RPE 8 means leaving two reps", 6.0, 10.0, 0.5, "", { it.targetRpe }) { rules, value -> rules.copy(targetRpe = value.toFloat()) },
        routine("Compuestos, desde", "Compounds, from", "Repeticiones de los que mueven varias articulaciones", "Reps for multi-joint exercises", 1.0, 12.0, 1.0, "reps", { it.compoundFrom }) { rules, value -> rules.copy(compoundFrom = value.toInt(), compoundTo = maxOf(value.toInt(), rules.compoundTo)) },
        routine("Compuestos, hasta", "Compounds, up to", "", "", 1.0, 20.0, 1.0, "reps", { it.compoundTo }) { rules, value -> rules.copy(compoundTo = value.toInt(), compoundFrom = minOf(value.toInt(), rules.compoundFrom)) },
        routine("Aislados, desde", "Isolation, from", "Repeticiones de los que mueven una sola", "Reps for single-joint exercises", 4.0, 20.0, 1.0, "reps", { it.isolationFrom }) { rules, value -> rules.copy(isolationFrom = value.toInt(), isolationTo = maxOf(value.toInt(), rules.isolationTo)) },
        routine("Aislados, hasta", "Isolation, up to", "", "", 4.0, 30.0, 1.0, "reps", { it.isolationTo }) { rules, value -> rules.copy(isolationTo = value.toInt(), isolationFrom = minOf(value.toInt(), rules.isolationFrom)) },
        routine("Descanso en compuestos", "Rest on compounds", "", "", 45.0, 300.0, 15.0, "s", { it.compoundRest }) { rules, value -> rules.copy(compoundRest = value.toInt()) },
        routine("Descanso en aislados", "Rest on isolation", "", "", 30.0, 240.0, 15.0, "s", { it.isolationRest }) { rules, value -> rules.copy(isolationRest = value.toInt()) }
    )),
    CoachKnobGroup("Rutinas: qué ejercicios", "Routines: which exercises", listOf(
        routine("Compuesto", "Compound", "Lo que sube su nota", "How much its score goes up", 0.0, 100.0, 5.0, "%", { it.compoundBoost }) { rules, value -> rules.copy(compoundBoost = value.toInt()) },
        routine("Favorito", "Favourite", "Lo que sube su nota", "How much its score goes up", 0.0, 100.0, 5.0, "%", { it.favoriteBoost }) { rules, value -> rules.copy(favoriteBoost = value.toInt()) },
        routine("Ya lo hace", "Already does it", "Lo que sube su nota", "How much its score goes up", 0.0, 100.0, 5.0, "%", { it.knownBoost }) { rules, value -> rules.copy(knownBoost = value.toInt()) },
        routine("De toda la vida", "Staple", "Los que se encuentran en cualquier gimnasio", "The ones found in any gym", 0.0, 150.0, 5.0, "%", { it.standardBoost }) { rules, value -> rules.copy(standardBoost = value.toInt()) },
        routine("Poco corriente", "Uncommon", "Lo que baja si no lo ha hecho nunca", "How much it goes down if never done", 0.0, 90.0, 5.0, "%", { it.rareCut }) { rules, value -> rules.copy(rareCut = value.toInt()) },
        routine("Otro de lo mismo", "More of the same", "Lo que baja si aún hay zonas esperando", "How much it goes down while other areas wait", 0.0, 90.0, 5.0, "%", { it.repeatCut }) { rules, value -> rules.copy(repeatCut = value.toInt()) },
        routine("Cada semana sin hacerlo", "Each week without it", "Hasta tres semanas", "Up to three weeks", 0.0, 40.0, 1.0, "%", { it.awayBoost }) { rules, value -> rules.copy(awayBoost = value.toInt()) },
        routine("Parte olvidada", "Forgotten part", "Si da en lo que menos se ha tocado", "If it hits what was worked the least", 0.0, 100.0, 5.0, "%", { it.forgottenBoost }) { rules, value -> rules.copy(forgottenBoost = value.toInt()) }
    )),
    CoachKnobGroup("Qué peso probar", "Which weight to try", listOf(
        load("Fácil hasta", "Easy up to", "RPE medio con el que se sube aunque falte alguna repetición", "Average RPE that goes up even if a rep is missing", 5.0, 9.0, 0.5, "RPE", { it.easyRpe }) { rules, value -> rules.copy(easyRpe = value.toFloat()) },
        load("Demasiado desde", "Too much from", "RPE medio con el que no se sube", "Average RPE that doesn’t go up", 8.0, 10.0, 0.5, "RPE", { it.hardRpe }) { rules, value -> rules.copy(hardRpe = value.toFloat()) },
        load("Cuánto sube", "How much it goes up", "Se redondea a lo que se puede cargar", "Rounded to what can be loaded", 1.0, 10.0, 1.0, "%", { it.risePercent }) { rules, value -> rules.copy(risePercent = value.toInt()) },
        load("Cuánto baja", "How much it goes down", "Tras dos días sin llegar, o al volver", "After two days short, or when coming back", 5.0, 30.0, 1.0, "%", { it.dropPercent }) { rules, value -> rules.copy(dropPercent = value.toInt()) },
        load("Se considera una vuelta", "Counts as coming back", "Días sin hacer el ejercicio", "Days without the exercise", 7.0, 60.0, 1.0, "d", { it.awayDays }) { rules, value -> rules.copy(awayDays = value.toInt()) }
    )),
    CoachKnobGroup("Descanso y molestias", "Rest and pain", listOf(
        rest("Recordar una molestia", "Keep a pain in mind", "Días sin volver a hablar de ella", "Days without hearing about it", 7.0, 60.0, 1.0, "d", { it.painDays }) { rules, value -> rules.copy(painDays = value.toInt()) },
        rest("Mandar parar desde", "Stop from", "1 leve, 2 media, 3 fuerte, 4 tuvo que parar", "1 mild, 2 medium, 3 strong, 4 had to stop", 2.0, 4.0, 1.0, "", { it.stopPain }) { rules, value -> rules.copy(stopPain = value.toInt()) },
        rest("Hablar del parón", "Mention the break", "Días sin entrenar", "Days without training", 5.0, 30.0, 1.0, "d", { it.breakDays }) { rules, value -> rules.copy(breakDays = value.toInt()) },
        rest("Días con poca energía", "Low energy days", "Seguidos, para hablar de una descarga", "In a row, to mention a deload", 2.0, 8.0, 1.0, "", { it.lowEnergyTimes }) { rules, value -> rules.copy(lowEnergyTimes = value.toInt()) }
    )),
    CoachKnobGroup("Consejos: cuándo saltan", "Tips: when they show", listOf(
        tip("Músculo corto", "Muscle short", "Por debajo de esta parte de su meta, de media", "Below this share of its goal, on average", 30.0, 100.0, 5.0, "%", { it.behindPercent }) { rules, value -> rules.copy(behindPercent = value.toInt()) },
        tip("Demasiadas series", "Too many sets", "Series por semana de un músculo", "Weekly sets of a muscle", 15.0, 45.0, 1.0, "", { it.mostSets }) { rules, value -> rules.copy(mostSets = value.toInt()) },
        tip("Todo al límite", "Everything to the limit", "RPE medio de dos semanas", "Average RPE over two weeks", 8.0, 10.0, 0.1, "RPE", { it.hardRpe }) { rules, value -> rules.copy(hardRpe = value.toFloat()) },
        tip("Bajada rápida", "Fast weight loss", "Del peso, por semana", "Of body weight, per week", 0.3, 2.0, 0.1, "%", { it.lossPercent }) { rules, value -> rules.copy(lossPercent = value.toFloat()) },
        tip("Proteína", "Protein", "Por kilo de peso y día", "Per kilo of weight and day", 1.0, 2.4, 0.1, "g", { it.protein }) { rules, value -> rules.copy(protein = value.toFloat()) },
        tip("Diferencia entre lados", "Difference between sides", "Desde la que se comenta", "From which it is mentioned", 1.0, 15.0, 0.5, "%", { it.sidePercent }) { rules, value -> rules.copy(sidePercent = value.toFloat()) }
    ))
)
