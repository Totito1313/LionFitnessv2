package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.forSearch

/** Los que llevan todo lo escrito en su nombre o en [words], sus otras maneras de llamarse. Primero los que empiezan así, luego los que lo llevan en el nombre. */
fun <T> matching(items: List<T>, query: String, title: (T) -> String, words: (T) -> String): List<T> {
    val wanted = query.forSearch().split(' ').filter { it.isNotBlank() }
    if (wanted.isEmpty()) return emptyList()
    return items.mapNotNull { item ->
        val name = title(item).forSearch()
        val all = "$name ${words(item).forSearch()}"
        if (wanted.any { it !in all }) null else item to (if (name.startsWith(wanted.first())) 0 else if (wanted.all { it in name }) 1 else 2)
    }.sortedBy { it.second }.map { it.first }
}

/** Dónde está en [title] lo que se buscó, para marcarlo; null si se encontró por otra palabra. Los acentos no cuentan. */
fun foundIn(title: String, query: String): IntRange? {
    val word = query.forSearch().trim().ifEmpty { return null }
    val plain = title.forSearch()
    val at = plain.indexOf(word).takeIf { it >= 0 && plain.length == title.length } ?: return null
    return at until at + word.length
}
