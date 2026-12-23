package com.schwarckstudio.lionfitness.domain.logic

/** Los artículos en los que se apoya lo que la app aconseja. Quien quiera comprobarlo tiene el enlace. */
enum class Study(val authors: String, val year: Int, val url: String) {
    /** Con un tercio del volumen se conserva lo ganado; los mayores necesitan algo más para no perder músculo. */
    Maintenance("Bickel et al.", 2011, "https://pubmed.ncbi.nlm.nih.gov/21131862/"),
    /** La fuerza aguanta hasta unas tres semanas sin entrenar. */
    Detraining("McMaster et al.", 2013, "https://pubmed.ncbi.nlm.nih.gov/23529287/"),
    /** Seguir moviéndose vigilando la molestia no empeoró la recuperación del tendón de Aquiles. */
    PainMonitoring("Silbernagel et al.", 2007, "https://search.pedro.org.au/search-results/record-detail/18389"),
    /** Faltar una vez no frena la formación de un hábito. */
    Habits("Lally et al.", 2010, "https://doi.org/10.1002/ejsp.674"),
    /** Qué es una descarga y para qué, según entrenadores expertos. */
    Deload("Bell et al.", 2023, "https://pmc.ncbi.nlm.nih.gov/articles/PMC10511399/"),
    /** Moverse suave al día siguiente baja algo las agujetas. */
    ActiveRecovery("Dupuy et al.", 2018, "https://pmc.ncbi.nlm.nih.gov/articles/PMC5932411"),
    /** Entrenar el lado sano frena la pérdida de fuerza del que está inmovilizado. */
    OtherSide("Andrushko et al.", 2018, "https://pubmed.ncbi.nlm.nih.gov/29800529/")
}
