package com.schwarckstudio.lionfitness.data.model

import com.schwarckstudio.lionfitness.util.inLanguage

/** Dónde molesta: casi siempre es una articulación, y esas no están entre los músculos. El nombre se guarda: no se cambia. */
enum class PainArea(private val es: String, private val en: String) {
    Neck("Cuello", "Neck"),
    Shoulder("Hombro", "Shoulder"),
    Elbow("Codo", "Elbow"),
    Wrist("Muñeca", "Wrist"),
    Chest("Pecho", "Chest"),
    UpperBack("Espalda alta", "Upper back"),
    LowerBack("Zona lumbar", "Lower back"),
    Core("Abdomen", "Core"),
    Hip("Cadera", "Hip"),
    Thigh("Muslo", "Thigh"),
    Knee("Rodilla", "Knee"),
    Calf("Pantorrilla", "Calf"),
    Ankle("Tobillo", "Ankle");

    val label: String get() = inLanguage(es, en)
}
