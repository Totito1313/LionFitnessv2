package com.schwarckstudio.lionfitness.data.model

import com.schwarckstudio.lionfitness.util.inLanguage

/** Desde dónde se hizo la foto: solo se comparan las que se hicieron igual. */
enum class PhotoPose(private val es: String, private val en: String) {
    FRONT("De frente", "Front"),
    SIDE("De lado", "Side"),
    BACK("De espaldas", "Back");

    val label: String get() = inLanguage(es, en)
}
