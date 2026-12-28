package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.inLanguage

/** Las páginas que Google pide enseñar dentro de la app. Están en la web para poder corregirlas sin sacar otra versión. */
enum class LegalPage(private val path: String) {
    Terms("condiciones"), Privacy("privacidad");

    /** En inglés, la misma página por su mitad en inglés. */
    val url: String get() = "https://schwarckdev.com/lionfitness/$path/" + inLanguage("", "#en")
}
