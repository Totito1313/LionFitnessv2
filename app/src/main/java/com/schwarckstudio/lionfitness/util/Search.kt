package com.schwarckstudio.lionfitness.util

import java.text.Normalizer

/** El texto sin tildes ni mayúsculas: "Tríceps" y "triceps" se buscan igual. */
fun String.forSearch(): String = Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

/** Lo que se puede ofrecer al escribir [query]: primero lo que empieza así, después lo que lo lleva dentro. Nada si ya está escrito entero. */
fun suggestionsFor(query: String, options: List<String>, limit: Int): List<String> {
    val wanted = query.trim().forSearch()
    if (wanted.isEmpty()) return options.take(limit)
    val found = options.map { it to it.forSearch() }.filter { wanted in it.second }
    if (found.any { it.second == wanted }) return emptyList()
    return found.sortedBy { !it.second.startsWith(wanted) }.map { it.first }.take(limit)
}
