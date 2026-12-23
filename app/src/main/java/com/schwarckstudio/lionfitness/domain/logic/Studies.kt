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
    OtherSide("Andrushko et al.", 2018, "https://pubmed.ncbi.nlm.nih.gov/29800529/"),
    /** Entre quienes no usaban esteroides, el FFMI corregido no pasaba de 25. */
    LeanLimit("Kouri et al.", 1995, "https://doi.org/10.1097/00042752-199510000-00003"),
    /** El RPE contado en repeticiones que quedaban por hacer. */
    Effort("Zourdos et al.", 2016, "https://doi.org/10.1519/JSC.0000000000001049"),
    /** Más series por semana, más músculo: 34 grupos de 15 estudios. */
    Volume("Schoenfeld et al.", 2017, "https://pubmed.ncbi.nlm.nih.gov/27433992/"),
    /** Con las mismas series, cada músculo dos veces por semana rindió más que una. Trabajos posteriores no ven diferencia: nunca se vende como seguro. */
    Frequency("Schoenfeld et al.", 2016, "https://pubmed.ncbi.nlm.nih.gov/27102172/"),
    /** Cada serie de más suma menos que la anterior. Es un borrador: aún no lo había revisado una revista. */
    Diminishing("Pelland et al.", 2024, "https://sportrxiv.org/index.php/server/preprint/view/460"),
    /** Llegar al fallo no hace crecer más que quedarse cerca. */
    Failure("Refalo et al.", 2023, "https://pmc.ncbi.nlm.nih.gov/articles/PMC9935748/"),
    /** Algo de variedad con orden ayuda; cambiar sin ton ni son, no. */
    Variation("Kassiano et al.", 2022, "https://pubmed.ncbi.nlm.nih.gov/35438660/"),
    /** Bajar de peso más despacio dejó ganar músculo; más deprisa, no. */
    SlowLoss("Garthe et al.", 2011, "https://www.sponet.de/sponet/Record/4020931"),
    /** Más de 1,6 g de proteína por kilo y día no suman más músculo. */
    Protein("Morton et al.", 2018, "https://pubmed.ncbi.nlm.nih.gov/28698222/")
}
