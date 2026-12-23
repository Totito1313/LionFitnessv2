package com.schwarckstudio.lionfitness.data.model

import com.schwarckstudio.lionfitness.util.inLanguage

/**
 * Un músculo concreto, más fino que [MuscleGroup]: "Piernas" no distingue una sentadilla de un curl femoral.
 * [names] son las formas en que lo escriben los catálogos, en inglés y en español.
 */
enum class Muscle(val group: MuscleGroup, private val es: String, private val en: String, private vararg val names: String) : BodyArea {
    CHEST(MuscleGroup.CHEST, "Pecho", "Chest", "chest", "upper chest", "pectorals", "pectorales", "pecs", "serratus anterior", "serrato anterior"),
    TRAPS(MuscleGroup.BACK, "Trapecio", "Traps", "traps", "trapezius", "trapecio", "trapecios", "levator scapulae", "elevador de la escápula"),
    UPPER_BACK(MuscleGroup.BACK, "Espalda alta", "Upper back", "upper back", "middle back", "rhomboids", "espalda alta", "espalda superior", "romboides"),
    LATS(MuscleGroup.BACK, "Dorsales", "Lats", "lats", "latissimus dorsi", "dorsal", "dorsales", "dorsal ancho"),
    LOWER_BACK(MuscleGroup.BACK, "Lumbares", "Lower back", "lower back", "spine", "lumbares", "espalda baja", "columna vertebral"),
    DELTS(MuscleGroup.SHOULDERS, "Hombros", "Shoulders", "delts", "deltoids", "rear deltoids", "shoulders", "rotator cuff", "deltoides", "hombros", "manguito rotador"),
    BICEPS(MuscleGroup.BICEPS, "Bíceps", "Biceps", "biceps", "brachialis", "bíceps", "braquial"),
    TRICEPS(MuscleGroup.TRICEPS, "Tríceps", "Triceps", "triceps", "tríceps"),
    FOREARMS(MuscleGroup.BICEPS, "Antebrazos", "Forearms", "forearms", "lower arms", "wrists", "wrist flexors", "wrist extensors", "grip muscles", "hands", "antebrazos", "muñecas"),
    ABDOMINALS(MuscleGroup.ABS, "Abdomen", "Abs", "abs", "abdominals", "lower abs", "core", "waist", "hip flexors", "abdominales", "abdomen", "flexores de la cadera"),
    OBLIQUES(MuscleGroup.ABS, "Oblicuos", "Obliques", "obliques", "oblicuos"),
    GLUTES(MuscleGroup.LEGS, "Glúteos", "Glutes", "glutes", "glúteos", "gluteos"),
    QUADS(MuscleGroup.LEGS, "Cuádriceps", "Quads", "quads", "quadriceps", "cuádriceps", "cuadriceps"),
    HAMSTRINGS(MuscleGroup.LEGS, "Isquiotibiales", "Hamstrings", "hamstrings", "isquiotibiales", "isquios", "femoral"),
    ADDUCTORS(MuscleGroup.LEGS, "Aductores", "Adductors", "adductors", "inner thighs", "groin", "aductores"),
    ABDUCTORS(MuscleGroup.LEGS, "Abductores", "Abductors", "abductors", "abductores"),
    CALVES(MuscleGroup.LEGS, "Pantorrillas", "Calves", "calves", "soleus", "lower legs", "ankles", "shins", "gemelos", "pantorrillas", "sóleo");

    override val label: String get() = inLanguage(es, en)

    /** Como lo nombra el catálogo. */
    val id: String get() = names.first()

    companion object {
        private val byName: Map<String, Muscle> = entries.flatMap { muscle -> muscle.names.map { it to muscle } }.toMap()

        /** El músculo que nombra el catálogo, o null si nombra un grupo entero ("legs"), cardio o nada. */
        fun parse(name: String?): Muscle? = byName[name?.trim()?.lowercase()]

        /** Los músculos detrás de un nombre: uno, o todos los del grupo si solo se sabe el grupo. */
        fun allIn(name: String?): Set<Muscle> {
            parse(name)?.let { return setOf(it) }
            return when (val group = MuscleGroup.parse(name)) {
                MuscleGroup.FULL_BODY -> entries.toSet()
                MuscleGroup.BICEPS -> setOf(BICEPS)
                else -> entries.filter { it.group == group }.toSet()
            }
        }
    }
}
