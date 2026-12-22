package com.schwarckstudio.lionfitness.util

/** El catálogo viene con el equipo en inglés. Lo que no se conoce se deja tal cual, con mayúscula. */
fun equipmentLabel(equipment: String): String = EQUIPMENT[equipment.trim().lowercase()] ?: equipment.trim().replaceFirstChar { it.uppercase() }

/** "intermediate" -> "Intermedio". Null si el catálogo no lo dice. */
fun levelLabel(difficulty: String): String? = when (difficulty.trim().lowercase()) {
    "beginner", "principiante" -> "Principiante"
    "intermediate", "intermedio" -> "Intermedio"
    "advanced", "expert", "avanzado" -> "Avanzado"
    else -> null
}

/** Lo que se puede elegir al crear un ejercicio propio. */
val EQUIPMENT_OPTIONS = listOf("barbell", "dumbbell", "cable", "leverage machine", "body weight", "kettlebell", "band", "other")

private val EQUIPMENT = mapOf(
    "barbell" to "Barra", "olympic barbell" to "Barra olímpica", "ez barbell" to "Barra Z", "trap bar" to "Barra hexagonal",
    "dumbbell" to "Mancuernas", "cable" to "Polea", "leverage machine" to "Máquina", "sled machine" to "Prensa", "smith machine" to "Multipower",
    "body weight" to "Peso corporal", "weighted" to "Con lastre", "assisted" to "Asistido", "kettlebell" to "Pesa rusa",
    "band" to "Banda", "resistance band" to "Banda elástica", "medicine ball" to "Balón medicinal", "stability ball" to "Fitball",
    "bosu ball" to "Bosu", "roller" to "Rodillo", "wheel roller" to "Rueda abdominal", "rope" to "Cuerda", "hammer" to "Maza", "tire" to "Neumático",
    "skierg machine" to "SkiErg", "stationary bike" to "Bicicleta", "elliptical machine" to "Elíptica", "stepmill machine" to "Escaladora",
    "upper body ergometer" to "Ergómetro", "other" to "Otro"
)
