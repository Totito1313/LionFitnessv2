package com.schwarckstudio.lionfitness.domain.logic

/** Con qué o cómo se hace, que en español va detrás: «Press de banca con barra». */
private val After = Regex("""\s+(?:[-(]|(?:con|en|de pie|sentado|sentada|tumbado|tumbada|with|on|using)(?=\s|$)).*""", RegexOption.IGNORE_CASE)

/** En inglés el aparato va delante: «Barbell bench press». */
private val Before = Regex("""^(?:(?:barbell|dumbbell|cable|machine|lever|smith|kettlebell|band|ez[- ]?bar|weighted|assisted)\s+)+""", RegexOption.IGNORE_CASE)

private const val LEAST = 4

/** Lo que distingue a un ejercicio, sin con qué se hace: para donde no cabe el nombre entero. */
fun shortName(name: String): String {
    val short = name.replace(Before, "").replace(After, "").trim()
    return if (short.length < LEAST) name else short.replaceFirstChar { it.uppercase() }
}

/** El nombre corto de cada uno. Si dos se quedan igual, esos van enteros: «Curl» y «Curl» no dicen cuál es cuál. */
fun shortNames(names: List<String>): Map<String, String> {
    val short = names.distinct().associateWith(::shortName)
    val repeated = short.values.groupingBy { it.lowercase() }.eachCount().filterValues { it > 1 }.keys
    return short.mapValues { (name, it) -> if (it.lowercase() in repeated) name else it }
}
