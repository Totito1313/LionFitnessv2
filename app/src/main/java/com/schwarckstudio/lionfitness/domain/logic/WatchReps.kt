package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.util.forSearch

/**
 * En qué ejercicios puede el reloj contar las repeticiones. Lo que se mueve es la muñeca, así que hace falta que la mano vaya con el peso: no vale si está
 * quieta en un agarre o en el suelo (dominadas, flexiones), ni si trabaja la pierna sola (prensa, extensiones), ni si el recorrido es de un palmo (gemelos) o una sola
 * repetición dura medio minuto (la levantada turca).
 */
object WatchReps {
    private val InHand = setOf("barbell", "dumbbell", "kettlebell", "ez barbell", "trap bar", "smith machine", "plate", "olympic barbell", "weighted", "medicine ball")
    private val Pulled = setOf("cable", "band", "resistance band", "leverage machine")
    private val Legs = setOf("quads", "hamstrings", "glutes")
    private val TooShort = setOf("calves", "forearms", "abs", "obliques", "adductors", "abductors", "cardiovascular system", "serratus anterior")

    private val StillHand = Regex("""push[ -]?ups?|pull[ -]?ups?|chin[ -]?ups?|muscle[ -]?ups?|\bdips?\b|inverted row|handstand|flexion(?:es)?\b|dominadas?|\bfondos?\b|remo invertido|\bpino\b""")
    private val Short = Regex("""shrugs?|encogimientos?|wrist|muneca|\bisometric|isometric[oa]|\bhold\b""")
    private val TooSlow = Regex("""stretch|estiramientos?|turkish|levantad[ao] turc[ao]""")
    private val LegAlone = Regex("""leg (?:press|extension|curl)|kick ?backs?|calf|calves|hack squat|prensa|patada|extension(?:es)? de (?:pierna|cuadriceps|rodilla)|curl (?:femoral|de pierna|nordico)|nordic|gemelos?""")
    private val WholeBody = Regex("""squats?|sentadillas?|lunges?|zancadas?|deadlifts?|peso muerto|pull[ -]?through|good morning|buenos dias""")
    private val ArmKick = Regex("""tricep""")

    /** Un abdominal en el que sube el tronco: con las manos en el pecho, la muñeca va con él. Colgado, con rueda o subiendo las piernas, no. */
    private val TrunkUp = Regex("""sit[ -]?ups?|crunch(?:es)?|\babdominales\b""")
    private val HandsBusy = Regex("""hang|colgad|tuck|rueda|wheel|roller|bicycle|bicicleta|reverse|invers|\blegs?\b|piernas?|rodillas?|knees?|side|lateral|oblicu|obliqu|twist|giro""")

    fun canCount(exercise: Exercise): Boolean = canCount(exercise.id, exercise.name, exercise.equipment, exercise.target, exercise.measure)

    fun canCount(id: String, name: String, equipment: String, target: String, measure: Measure): Boolean {
        if (!measure.hasReps) return false
        val words = "${id.replace('_', ' ')} ${name.forSearch()}"
        if (target == "abs" && equipment != "leverage machine" && TrunkUp.containsMatchIn(words) && !HandsBusy.containsMatchIn(words)) return true
        if (target in TooShort) return false
        if (StillHand.containsMatchIn(words) || Short.containsMatchIn(words) || TooSlow.containsMatchIn(words)) return false
        if (LegAlone.containsMatchIn(words) && !ArmKick.containsMatchIn(words) && target != "triceps") return false
        return when (equipment) {
            in InHand -> true
            // Con polea, banda o máquina la mano tira en el tren superior; en la pierna suele ir a un tobillo o a un rodillo
            in Pulled -> target !in Legs || equipment != "leverage machine" && WholeBody.containsMatchIn(words)
            // Sin peso, solo cuando sube y baja el cuerpo entero
            "body weight" -> target in Legs && WholeBody.containsMatchIn(words)
            else -> false
        }
    }
}
