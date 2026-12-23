package com.schwarckstudio.lionfitness.data.model

import com.schwarckstudio.lionfitness.util.inLanguage

/** Un trozo del cuerpo que se puede mirar: una [BodyZone], un [Muscle] o una [MusclePart], de menos a más detalle. */
sealed interface BodyArea {
    val name: String
    val label: String
}

/** Las seis zonas. No son los [MuscleGroup] de los filtros: aquí bíceps, tríceps y antebrazo son un solo brazo. */
enum class BodyZone(private val es: String, private val en: String) : BodyArea {
    CHEST("Pecho", "Chest"), BACK("Espalda", "Back"), SHOULDERS("Hombros", "Shoulders"), ARMS("Brazos", "Arms"), CORE("Abdomen", "Core"), LEGS("Piernas", "Legs");

    override val label: String get() = inLanguage(es, en)
    val muscles: List<Muscle> get() = Muscle.entries.filter { it.zone == this }
}

val Muscle.zone: BodyZone
    get() = when (group) {
        MuscleGroup.CHEST -> BodyZone.CHEST
        MuscleGroup.BACK -> BodyZone.BACK
        MuscleGroup.SHOULDERS -> BodyZone.SHOULDERS
        MuscleGroup.BICEPS, MuscleGroup.TRICEPS -> BodyZone.ARMS
        MuscleGroup.ABS -> BodyZone.CORE
        else -> BodyZone.LEGS
    }

val Muscle.parts: List<MusclePart> get() = MusclePart.entries.filter { it.muscle == this }

/**
 * Las partes de cada músculo que se entrenan por separado. El nombre se guarda con el ejercicio, y es el que escribe
 * `scripts/build_exercise_catalog.py`: no se cambia.
 */
enum class MusclePart(val muscle: Muscle, private val es: String, private val en: String) : BodyArea {
    CHEST_UPPER(Muscle.CHEST, "Pecho superior", "Upper chest"),
    CHEST_MIDDLE(Muscle.CHEST, "Pecho medio", "Middle chest"),
    CHEST_LOWER(Muscle.CHEST, "Pecho inferior", "Lower chest"),
    SERRATUS(Muscle.CHEST, "Serrato", "Serratus"),
    TRAPS_UPPER(Muscle.TRAPS, "Trapecio superior", "Upper traps"),
    TRAPS_MIDDLE(Muscle.TRAPS, "Trapecio medio", "Middle traps"),
    TRAPS_LOWER(Muscle.TRAPS, "Trapecio inferior", "Lower traps"),
    RHOMBOIDS(Muscle.UPPER_BACK, "Romboides", "Rhomboids"),
    INFRASPINATUS(Muscle.UPPER_BACK, "Infraespinoso", "Infraspinatus"),
    TERES_MAJOR(Muscle.UPPER_BACK, "Redondo mayor", "Teres major"),
    LATISSIMUS(Muscle.LATS, "Dorsal ancho", "Latissimus dorsi"),
    ERECTORS(Muscle.LOWER_BACK, "Erectores lumbares", "Spinal erectors"),
    DELT_FRONT(Muscle.DELTS, "Deltoides anterior", "Front delt"),
    DELT_SIDE(Muscle.DELTS, "Deltoides lateral", "Side delt"),
    DELT_REAR(Muscle.DELTS, "Deltoides posterior", "Rear delt"),
    BICEPS_LONG(Muscle.BICEPS, "Bíceps, cabeza larga", "Biceps, long head"),
    BICEPS_SHORT(Muscle.BICEPS, "Bíceps, cabeza corta", "Biceps, short head"),
    BRACHIALIS(Muscle.BICEPS, "Braquial", "Brachialis"),
    TRICEPS_LATERAL(Muscle.TRICEPS, "Tríceps, cabeza lateral", "Triceps, lateral head"),
    TRICEPS_LONG(Muscle.TRICEPS, "Tríceps, cabeza larga", "Triceps, long head"),
    TRICEPS_MEDIAL(Muscle.TRICEPS, "Tríceps, cabeza medial", "Triceps, medial head"),
    BRACHIORADIALIS(Muscle.FOREARMS, "Braquiorradial", "Brachioradialis"),
    WRIST_FLEXORS(Muscle.FOREARMS, "Flexores de la muñeca", "Wrist flexors"),
    WRIST_EXTENSORS(Muscle.FOREARMS, "Extensores de la muñeca", "Wrist extensors"),
    ABS_UPPER(Muscle.ABDOMINALS, "Abdomen superior", "Upper abs"),
    ABS_LOWER(Muscle.ABDOMINALS, "Abdomen inferior", "Lower abs"),
    HIP_FLEXORS(Muscle.ABDOMINALS, "Flexores de la cadera", "Hip flexors"),
    EXTERNAL_OBLIQUE(Muscle.OBLIQUES, "Oblicuo externo", "External oblique"),
    GLUTE_MAX(Muscle.GLUTES, "Glúteo mayor", "Gluteus maximus"),
    RECTUS_FEMORIS(Muscle.QUADS, "Recto femoral", "Rectus femoris"),
    VASTUS_LATERALIS(Muscle.QUADS, "Vasto lateral", "Vastus lateralis"),
    VASTUS_MEDIALIS(Muscle.QUADS, "Vasto medial", "Vastus medialis"),
    BICEPS_FEMORIS(Muscle.HAMSTRINGS, "Bíceps femoral", "Biceps femoris"),
    SEMITENDINOSUS(Muscle.HAMSTRINGS, "Semitendinoso", "Semitendinosus"),
    SEMIMEMBRANOSUS(Muscle.HAMSTRINGS, "Semimembranoso", "Semimembranosus"),
    ADDUCTOR_GROUP(Muscle.ADDUCTORS, "Aductores", "Adductors"),
    GLUTE_MED(Muscle.ABDUCTORS, "Glúteo medio", "Gluteus medius"),
    TENSOR_FASCIAE(Muscle.ABDUCTORS, "Tensor de la fascia lata", "Tensor fasciae latae"),
    CALF_INNER(Muscle.CALVES, "Gemelo interno", "Inner calf"),
    CALF_OUTER(Muscle.CALVES, "Gemelo externo", "Outer calf"),
    SOLEUS(Muscle.CALVES, "Sóleo", "Soleus");

    override val label: String get() = inLanguage(es, en)

    /** Dentro de su músculo no hace falta repetirlo: «Cabeza larga». */
    val shortLabel: String get() = label.removePrefix("${muscle.label}, ").replaceFirstChar { it.uppercase() }

    companion object {
        fun from(name: String): MusclePart? = entries.find { it.name == name }
    }
}
