package com.schwarckstudio.lionfitness.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Los apartados del catálogo. El nombre de [key] es el de `scripts/suplementos`. [isSupplement]: lo demás son medicinas o productos sin aprobar. */
enum class SubstanceGroup(val key: String, val isSupplement: Boolean = true) {
    Protein("proteina"), Performance("rendimiento"), Energy("energia"), Health("salud"), Plants("plantas"), Fat("grasa"),
    Peptides("peptidos", false), WeightLoss("adelgazar", false), Hormones("hormonas", false), Sarms("sarms", false), Steroids("esteroides", false), Others("otros", false);

    companion object {
        fun of(key: String): SubstanceGroup? = entries.find { it.key == key }
    }
}

/** Cuánto respaldo tiene un suplemento para lo que se vende. */
enum class Evidence(val level: Int) {
    Strong(4), Fair(3), Weak(2), None(1);

    companion object {
        fun of(level: Int?): Evidence? = entries.find { it.level == level }
    }
}

/** Hasta dónde ha llegado algo que no es un suplemento. */
enum class Approval(val key: String) {
    /** Es o fue medicina para una enfermedad. */
    Medicine("aprobada"),
    Trials("estudio"),
    /** Nada útil en personas. */
    Animals("animales");

    companion object {
        fun of(key: String?): Approval? = entries.find { it.key == key }
    }
}

enum class Doping(val key: Int) { Allowed(0), MayBeTainted(1), Banned(2), Ask(3) }

/** En qué se mide una toma. El nombre de [key] se guarda: no se cambia. [grams]: cuánto pesa una, si es un peso. */
enum class DoseUnit(val key: String, val grams: Double? = null) {
    Gram("g", 1.0), Milligram("mg", 1e-3), Microgram("mcg", 1e-6), Milliliter("ml"), International("ui"), Pill("u"), Scoop("cazo");

    companion object {
        fun of(key: String?): DoseUnit? = entries.find { it.key == key }
    }
}

/** Lo que se dice de una sustancia, en un idioma. */
@Serializable
data class SubstanceWords(
    @SerialName("n") val name: String,
    @SerialName("q") val what: String,
    @SerialName("s") val science: String,
    /** Cuánto se ha estudiado y cuándo. Lo que no es un suplemento no lo lleva. */
    @SerialName("d") val amount: String? = null,
    @SerialName("t") val timing: String? = null,
    @SerialName("e") val effects: String,
    @SerialName("c") val careful: String? = null,
    @SerialName("l") val legal: String? = null
)

/** Lo que comparten las de una misma clase, como los esteroides. */
@Serializable
data class ClassWords(@SerialName("e") val effects: String, @SerialName("c") val careful: String)

@Serializable
data class ClassText(val es: ClassWords, val en: ClassWords)

@Serializable
data class Source(@SerialName("t") val title: String, @SerialName("w") val where: String = "", @SerialName("u") val url: String)

@Serializable
data class SubstanceEntry(
    @SerialName("i") val id: String,
    @SerialName("g") val group: String,
    @SerialName("v") val evidence: Int? = null,
    @SerialName("st") val approval: String? = null,
    @SerialName("m") val unit: String? = null,
    @SerialName("w") val doping: Int = 0,
    @SerialName("k") val family: String? = null,
    @SerialName("a") val aliases: String = "",
    @SerialName("x") val limit: Double? = null,
    @SerialName("xm") val limitUnit: String? = null,
    val es: SubstanceWords,
    val en: SubstanceWords,
    @SerialName("r") val sources: List<Int> = emptyList()
)

@Serializable
data class SubstanceFile(val sources: List<Source>, val items: List<SubstanceEntry>, val classes: Map<String, ClassText> = emptyMap())

/** Una ficha del catálogo, ya en el idioma de la app. */
data class Substance(
    val id: String, val group: SubstanceGroup, val words: SubstanceWords, val family: ClassWords?, val evidence: Evidence?, val approval: Approval?, val doping: Doping,
    val unit: DoseUnit, val limit: Amount?, val sources: List<Source>,
    /** Todos sus nombres, en los dos idiomas y listos para buscar. */
    val search: String
) {
    /** Lo que nadie puede recetar no se apunta ni se recuerda: la app no ayuda a tomarlo. */
    val canBePlanned: Boolean get() = group.isSupplement || approval == Approval.Medicine
}

data class Amount(val value: Double, val unit: DoseUnit)
