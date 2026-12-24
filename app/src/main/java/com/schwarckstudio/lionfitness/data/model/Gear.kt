package com.schwarckstudio.lionfitness.data.model

import com.schwarckstudio.lionfitness.util.inLanguage

/** Con qué se entrena, agrupado como se piensa en el gimnasio: el catálogo distingue veinte cosas. El nombre se guarda: no se cambia. */
enum class Gear(private val es: String, private val en: String, private vararg val names: String) {
    Barbell("Barra", "Barbell", "barbell", "olympic barbell", "ez barbell", "trap bar", "plate"),
    Dumbbell("Mancuernas", "Dumbbells", "dumbbell"),
    Machine("Máquinas", "Machines", "leverage machine", "sled machine", "smith machine", "assisted"),
    Cable("Poleas", "Cables", "cable", "rope"),
    Body("Peso corporal", "Body weight", "body weight", "weighted"),
    Kettlebell("Pesa rusa", "Kettlebell", "kettlebell"),
    Band("Bandas y correas", "Bands and straps", "band", "resistance band", "suspension"),
    Wheel("Rueda y pelota", "Wheel and ball", "wheel roller", "stability ball", "bosu ball"),
    Other("Otros", "Other");

    val label: String get() = inLanguage(es, en)

    companion object {
        fun of(equipment: String): Gear = equipment.trim().lowercase().let { name -> entries.find { name in it.names } } ?: Other
    }
}
