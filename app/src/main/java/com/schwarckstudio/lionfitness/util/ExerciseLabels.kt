package com.schwarckstudio.lionfitness.util

import com.schwarckstudio.lionfitness.data.model.Difficulty

/** El equipo, en el idioma de la app; el catálogo lo trae en inglés. Lo que no se conoce se deja tal cual, con mayúscula. */
fun equipmentLabel(equipment: String): String =
    EQUIPMENT[equipment.trim().lowercase()]?.let { (es, en) -> inLanguage(es, en) } ?: equipment.trim().replaceFirstChar { it.uppercase() }

/** "intermediate" -> Difficulty.INTERMEDIATE.label. Null si el catálogo no lo dice. */
fun levelLabel(difficulty: String): String? = when (difficulty.trim().lowercase()) {
    "beginner", "principiante" -> Difficulty.BEGINNER.label
    "intermediate", "intermedio" -> Difficulty.INTERMEDIATE.label
    "advanced", "expert", "avanzado" -> Difficulty.ADVANCED.label
    else -> null
}

/** Lo que se puede elegir al crear un ejercicio propio. */
val EQUIPMENT_OPTIONS = listOf("barbell", "dumbbell", "cable", "leverage machine", "body weight", "kettlebell", "band", "other")

private val EQUIPMENT = mapOf(
    "barbell" to ("Barra" to "Barbell"), "olympic barbell" to ("Barra olímpica" to "Olympic bar"), "ez barbell" to ("Barra Z" to "EZ bar"), "trap bar" to ("Barra hexagonal" to "Trap bar"),
    "dumbbell" to ("Mancuernas" to "Dumbbells"), "cable" to ("Polea" to "Cable"), "leverage machine" to ("Máquina" to "Machine"), "sled machine" to ("Prensa" to "Sled"), "smith machine" to ("Multipower" to "Smith machine"),
    "body weight" to ("Peso corporal" to "Body weight"), "weighted" to ("Con lastre" to "Weighted"), "assisted" to ("Asistido" to "Assisted"), "kettlebell" to ("Pesa rusa" to "Kettlebell"),
    "band" to ("Banda" to "Band"), "resistance band" to ("Banda elástica" to "Resistance band"), "medicine ball" to ("Balón medicinal" to "Medicine ball"), "stability ball" to ("Fitball" to "Stability ball"),
    "bosu ball" to ("Bosu" to "Bosu"), "roller" to ("Rodillo" to "Roller"), "wheel roller" to ("Rueda abdominal" to "Ab wheel"), "rope" to ("Cuerda" to "Rope"), "hammer" to ("Maza" to "Hammer"), "tire" to ("Neumático" to "Tire"),
    "skierg machine" to ("SkiErg" to "SkiErg"), "stationary bike" to ("Bicicleta" to "Bike"), "elliptical machine" to ("Elíptica" to "Elliptical"), "stepmill machine" to ("Escaladora" to "Stair climber"),
    "treadmill" to ("Cinta" to "Treadmill"), "rowing machine" to ("Remo ergómetro" to "Rowing machine"), "plate" to ("Disco" to "Plate"), "suspension" to ("Correas" to "Straps"),
    "upper body ergometer" to ("Ergómetro" to "Ergometer"), "other" to ("Otro" to "Other")
)
