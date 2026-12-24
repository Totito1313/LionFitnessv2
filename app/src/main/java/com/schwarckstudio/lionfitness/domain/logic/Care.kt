package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.PainArea
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.util.inLanguage
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// Las zonas que la persona pide cuidar. No es un consejo médico: se dejan de proponer los ejercicios que más las cargan, y nada más.

/** El nombre se guarda: no se cambia. */
enum class CareLevel(private val es: String, private val en: String) {
    /** Molesta: fuera los que más la cargan. */
    Careful("Molesta", "Sore"),

    /** No tocar: fuera también los que van de ella. */
    Avoid("No tocar", "Avoid");

    val label: String get() = inLanguage(es, en)
}

enum class BodySide { Left, Right }

@Serializable
data class Care(val area: PainArea, val level: CareLevel = CareLevel.Careful, val side: BodySide? = null) {
    val label: String get() = if (side == null) area.label else inLanguage("${area.label} ${if (side == BodySide.Right) area.right else area.left}", "${if (side == BodySide.Right) "Right" else "Left"} ${area.label.lowercase()}")

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun read(saved: String?): List<Care> = saved?.let { runCatching { json.decodeFromString<List<Care>>(it) }.getOrNull() }.orEmpty()

        fun write(care: List<Care>): String? = if (care.isEmpty()) null else json.encodeToString(care)
    }
}

private val Masculine = setOf(PainArea.Neck, PainArea.Shoulder, PainArea.Elbow, PainArea.Chest, PainArea.Core, PainArea.Thigh, PainArea.Ankle)
private val PainArea.right: String get() = if (this in Masculine) "derecho" else "derecha"
private val PainArea.left: String get() = if (this in Masculine) "izquierdo" else "izquierda"

/** Lo que carga cada zona: trozos del id del catálogo incluido, que está en inglés y no cambia. */
private val Loads: Map<PainArea, Regex> = mapOf(
    PainArea.Neck to "shrug|behind_neck|behind_the_neck|upright|push_press|high_pull",
    PainArea.Shoulder to "behind_neck|behind_the_neck|upright|high_pull|dip|military|shoulder_press|overhead_squat|arnold|handstand|snatch|jerk|push_press|thruster|muscle_up|cuban|" +
        "standing_dumbbell_press|palms_in_dumbbell_press|turkish|windmill|wide_grip_barbell_bench|front_raise|front_plate|front_cable|pullover|jammer|battling",
    PainArea.Elbow to "skullcrusher|lying_triceps|lying_dumbbell_tricep|jm_press|tate_press|close_grip_b|dip|preacher|overhead_barbell_triceps|ez_bar_triceps|chin_up|muscle_up|rope_climb",
    PainArea.Wrist to "wrist|front_barbell_squat|clean|snatch|pushups|push_up|handstand|plate_pinch|reverse_barbell_curl|barbell_curl|drag_curl|renegade|burpees|mountain_climbers",
    PainArea.Chest to "flye|crossover|dip|wide_grip_barbell_bench|butterfly|pullover|plyo|svend",
    PainArea.UpperBack to "bent_over_b|bent_over_two|reverse_grip_bent|t_bar_row_with|long_bar_row|deadlift|shrug|good_morning|rack_pulls|high_pull|clean|snatch",
    PainArea.LowerBack to "deadlift|good_morning|bent_over_b|bent_over_two|reverse_grip_bent|machine_bent_over|barbell_squat|overhead_squat|box_squat|zercher|t_bar_row_with|long_bar_row|clean|snatch|swing|tire_flip|" +
        "rack_pulls|hyperext|side_bend|sit_up|windmill|renegade|standing_military|push_press|farmers|jerk|high_pull|barbell_lunge|walking_lunge|barbell_step|pull_through|slam",
    PainArea.Core to "sit_up|rollout|ab_roller|hanging|jackknife|twist|leg_raise|pike|slam|landmine|v_up",
    PainArea.Hip to "sumo|lunge|step_ups|pistol|plie|adduct|abduct|split_squat|turkish|monster|barbell_squat|overhead_squat|zercher|jump|sprint",
    PainArea.Thigh to "sprint|jump|lunge|leg_extension|stiff|romanian|sissy|glute_ham|deficit",
    PainArea.Knee to "lunge|jump|sissy|pistol|leg_extension|barbell_squat|hack_squat|machine_squat|front_squats|overhead_squat|zercher|split_squat|step_ups|sprint|running|stairmaster|burpees|high_knees|skating|plyo|thruster|jacks|deficit",
    PainArea.Calf to "jump|sprint|running|jacks|high_knees|skating|stairmaster|burpees|plyo|walking_treadmill",
    PainArea.Ankle to "jump|sprint|running|jacks|high_knees|skating|stairmaster|burpees|plyo|lunge|step_ups|pistol"
).mapValues { Regex(it.value) }

/** De qué va cada zona. Más corto que [muscles]: cuidar la espalda baja no quita el curl de piernas. */
private val PainArea.own: Set<Muscle>
    get() = when (this) {
        PainArea.Neck -> setOf(Muscle.TRAPS)
        PainArea.Shoulder -> setOf(Muscle.DELTS)
        PainArea.Elbow -> setOf(Muscle.BICEPS, Muscle.TRICEPS)
        PainArea.Wrist -> setOf(Muscle.FOREARMS)
        PainArea.Chest -> setOf(Muscle.CHEST)
        PainArea.UpperBack -> setOf(Muscle.UPPER_BACK, Muscle.TRAPS)
        PainArea.LowerBack -> setOf(Muscle.LOWER_BACK)
        PainArea.Core -> setOf(Muscle.ABDOMINALS, Muscle.OBLIQUES)
        PainArea.Hip -> setOf(Muscle.GLUTES, Muscle.ABDUCTORS, Muscle.ADDUCTORS)
        PainArea.Thigh, PainArea.Knee -> setOf(Muscle.QUADS)
        PainArea.Calf, PainArea.Ankle -> setOf(Muscle.CALVES)
    }

/** Si conviene no proponerlo a quien cuida esas zonas. */
fun Exercise.strains(care: List<Care>): Boolean = care.any { one ->
    Loads.getValue(one.area).containsMatchIn(id) || one.level == CareLevel.Avoid && work.muscles.any { (muscle, share) -> share >= 1f && muscle in one.area.own }
}

/** Qué se ha dejado fuera y por qué: «Sin peso muerto, por tu espalda baja». */
val Care.note: String
    get() = when (area) {
        PainArea.Neck -> inLanguage("Sin encogimientos, por tu cuello", "No shrugs, for your neck")
        PainArea.Shoulder -> inLanguage("Sin press por encima de la cabeza, por tu hombro", "No overhead pressing, for your shoulder")
        PainArea.Elbow -> inLanguage("Sin press francés, por tu codo", "No skull crushers, for your elbow")
        PainArea.Wrist -> inLanguage("Sin curl con barra recta, por tu muñeca", "No straight bar curls, for your wrist")
        PainArea.Chest -> inLanguage("Sin aperturas, por tu pecho", "No flyes, for your chest")
        PainArea.UpperBack -> inLanguage("Sin remo con barra, por tu espalda alta", "No barbell rows, for your upper back")
        PainArea.LowerBack -> inLanguage("Sin peso muerto, por tu espalda baja", "No deadlifts, for your lower back")
        PainArea.Core -> inLanguage("Sin elevaciones colgado, por tu abdomen", "No hanging raises, for your core")
        PainArea.Hip -> inLanguage("Sin zancadas, por tu cadera", "No lunges, for your hip")
        PainArea.Thigh -> inLanguage("Sin zancadas, por tu muslo", "No lunges, for your thigh")
        PainArea.Knee -> inLanguage("Sin zancadas ni saltos, por tu rodilla", "No lunges or jumps, for your knee")
        PainArea.Calf -> inLanguage("Sin saltos, por tu pantorrilla", "No jumps, for your calf")
        PainArea.Ankle -> inLanguage("Sin saltos, por tu tobillo", "No jumps, for your ankle")
    }

// Dónde se toca en el dibujo

/** Un sitio del cuerpo: [x] del centro hacia fuera e [y] de la cabeza a los pies, en partes de la altura. Con [paired], hay uno a cada lado. */
private class Spot(val area: PainArea, val x: Float, val y: Float, val paired: Boolean = x > 0f)

private val FrontSpots = listOf(
    Spot(PainArea.Neck, 0f, 0.125f), Spot(PainArea.Shoulder, 0.115f, 0.222f), Spot(PainArea.Chest, 0f, 0.24f), Spot(PainArea.Elbow, 0.168f, 0.39f), Spot(PainArea.Wrist, 0.205f, 0.50f),
    Spot(PainArea.Core, 0f, 0.36f), Spot(PainArea.Hip, 0.075f, 0.48f), Spot(PainArea.Thigh, 0.07f, 0.585f), Spot(PainArea.Knee, 0.07f, 0.725f), Spot(PainArea.Calf, 0.075f, 0.82f), Spot(PainArea.Ankle, 0.06f, 0.94f)
)
private val BackSpots = listOf(
    Spot(PainArea.Neck, 0f, 0.125f), Spot(PainArea.Shoulder, 0.115f, 0.222f), Spot(PainArea.UpperBack, 0f, 0.255f), Spot(PainArea.Elbow, 0.168f, 0.39f), Spot(PainArea.Wrist, 0.205f, 0.50f),
    Spot(PainArea.LowerBack, 0f, 0.415f), Spot(PainArea.Hip, 0.075f, 0.485f), Spot(PainArea.Thigh, 0.07f, 0.61f), Spot(PainArea.Knee, 0.07f, 0.72f), Spot(PainArea.Calf, 0.075f, 0.81f), Spot(PainArea.Ankle, 0.06f, 0.94f)
)

/** Un punto del dibujo, en partes de su altura: [x] desde el eje del cuerpo, negativo a la izquierda de quien mira. */
data class BodyPoint(val x: Float, val y: Float)

private const val Reach = 0.12f

/** La zona más cercana a donde se tocó; null si se tocó fuera del cuerpo. De frente, su derecha queda a la izquierda de quien mira. */
fun careAt(point: BodyPoint, behind: Boolean): Care? {
    val spots = if (behind) BackSpots else FrontSpots
    fun away(spot: Spot): Float {
        val dx = if (spot.paired) kotlin.math.abs(point.x) - spot.x else point.x
        // El tronco es ancho: hacia los lados se perdona más que hacia arriba
        return kotlin.math.hypot(if (spot.paired) dx else dx * 0.6f, point.y - spot.y)
    }
    val spot = spots.minBy(::away).takeIf { away(it) <= Reach } ?: return null
    val seenLeft = point.x < 0f
    return Care(spot.area, side = if (!spot.paired) null else if (seenLeft != behind) BodySide.Right else BodySide.Left)
}

/** Dónde va su marca por ese lado; null si por ahí no se ve. */
fun Care.pointOn(behind: Boolean): BodyPoint? {
    // Lo que se ve por los dos lados se marca de frente
    val front = FrontSpots.any { it.area == area }
    if (front == behind) return null
    val spot = (if (behind) BackSpots else FrontSpots).first { it.area == area }
    return BodyPoint(if (side == null) spot.x else if ((side == BodySide.Right) != behind) -spot.x else spot.x, spot.y)
}
