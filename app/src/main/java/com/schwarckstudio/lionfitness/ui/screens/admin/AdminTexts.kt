package com.schwarckstudio.lionfitness.ui.screens.admin

import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.util.inLanguage

/** Lo que dice Administración fuera de sus mandos. Es una herramienta interna: vive junta y no llena `strings.xml`. */
internal object AdminTexts {
    val title get() = inLanguage("Administración", "Administration")
    val inSettings get() = inLanguage("Tema, acento y fondo", "Theme, accent and backdrop")
    val inSettingsNote get() = inLanguage("Se eligen en Ajustes › Apariencia", "Chosen in Settings › Appearance")
    val inTrial get() = inLanguage("En revisión", "Under review")
    val supplements get() = inLanguage("Suplementos", "Supplements")
    val supplementsNote get() = inLanguage("Catálogo, tomas y avisos. Nadie más lo ve", "Catalogue, doses and alerts. Nobody else sees it")
    val reset get() = inLanguage("Restablecer", "Reset")
    val resetPage get() = inLanguage("Dejar esta página como de fábrica", "Set this page back to factory")
    val preview get() = inLanguage("Vista previa", "Preview")
    val light get() = inLanguage("Claro", "Light")
    val dark get() = inLanguage("Oscuro", "Dark")

    val colorsHint get() = inLanguage(
        "Cambiar el acento cambia también lo que va encima y el acento en letras, salvo que los ajustes aparte.",
        "Changing the accent also changes what goes on top and the accent as text, unless you set them apart."
    )
    val hex get() = inLanguage("Color, en RRGGBB o AARRGGBB", "Colour, in RRGGBB or AARRGGBB")
    val hexWrong get() = inLanguage("Son seis u ocho cifras, de 0 a F", "Six or eight digits, from 0 to F")

    val titleFont get() = inLanguage("Letra de los títulos", "Title font")
    val bodyFont get() = inLanguage("Letra del texto", "Text font")
    val sample get() = inLanguage("Press de banca 72,5 kg", "Bench press 72.5 kg")
    val sampleText get() = inLanguage("Cuatro series de ocho, con dos minutos de descanso.", "Four sets of eight, with two minutes of rest.")

    val islandContents get() = inLanguage("Qué lleva la isla", "What the island has")
    val islandContentsNote get() = inLanguage("Las secciones y su orden", "The sections and their order")
    fun destination(it: Destination) = when (it) {
        Destination.Home -> inLanguage("Inicio", "Home")
        Destination.Progress -> inLanguage("Progreso", "Progress")
        Destination.Training -> inLanguage("Entrenos", "Workouts")
        Destination.Body -> inLanguage("Cuerpo", "Body")
        Destination.Profile -> inLanguage("Perfil", "Profile")
        Destination.Community -> inLanguage("Comunidad", "Community")
        Destination.Exercises -> inLanguage("Ejercicios", "Exercises")
        Destination.Journal -> inLanguage("Diario", "Journal")
        Destination.Challenges -> inLanguage("Retos", "Challenges")
        Destination.Photos -> inLanguage("Fotos", "Photos")
        Destination.Tools -> inLanguage("Herramientas", "Tools")
        Destination.Coach -> inLanguage("Consejos", "Tips")
        Destination.News -> inLanguage("Noticias", "News")
        Destination.Settings -> inLanguage("Ajustes", "Settings")
    }
    val frostSwitchNote get() = inLanguage("Hojas, menús, tarjetas, botones y campos", "Sheets, menus, cards, buttons and fields")

    val openSheet get() = inLanguage("Abrir una hoja", "Open a sheet")
    val openConfirm get() = inLanguage("Abrir una confirmación", "Open a confirmation")
    val openMenu get() = inLanguage("Abrir un menú", "Open a menu")
    val option get() = inLanguage("Opción", "Option")
    val search get() = inLanguage("Buscar", "Search")
    val again get() = inLanguage("Otra vez", "Again")
    val slide get() = inLanguage("Desliza para terminar", "Slide to finish")
    val hold get() = inLanguage("Mantén pulsado para borrar", "Hold to delete")

    val haptics get() = inLanguage("Vibraciones", "Haptics")
    val figures get() = inLanguage("Cifras que giran", "Rolling figures")
    val confetti get() = inLanguage("Confeti", "Confetti")
    val waiting get() = inLanguage("Avances y esperas", "Progress and waiting")
    val components get() = inLanguage("Componentes", "Components")
    val icons get() = inLanguage("Íconos", "Icons")

    fun searchPiece(count: Int) = inLanguage("Buscar entre $count piezas", "Search $count components")
    val noPiece get() = inLanguage("Ninguna se llama así", "None has that name")
    val noPieceNote get() = inLanguage("Prueba con lo que hace, como «filtros» o «menú».", "Try what it does, like “filters” or “menu”.")
    val showToast get() = inLanguage("Enseñar un aviso", "Show a notice")

    val setupHint get() = inLanguage(
        "Es cómo está puesta la app: Administración y todos los ajustes, con los widgets de cada página y el menú. No lleva tus entrenamientos, tus metas ni tu idioma: se puede mandar tal cual, o usarla como la de fábrica.",
        "This is how the app is set up: Administration and every setting, with the widgets on each page and the menu. It carries none of your workouts, goals or language: you can send it as is, or use it as the factory one."
    )
    val onlyChanged get() = inLanguage("Solo lo cambiado", "Only changes")
    val everything get() = inLanguage("Todo", "Everything")
    val copy get() = inLanguage("Copiar", "Copy")
    val share get() = inLanguage("Compartir", "Share")
    val paste get() = inLanguage("Pegar", "Paste")
    val open get() = inLanguage("Abrir archivo", "Open file")
    val copied get() = inLanguage("Configuración copiada", "Setup copied")
    val pasted get() = inLanguage("Configuración aplicada", "Setup applied")
    val notASetup get() = inLanguage("No es una configuración de LionFitness", "That is not a LionFitness setup")
    val resetAll get() = inLanguage("Dejar todo como de fábrica", "Set everything back to factory")
    val resetAllTitle get() = inLanguage("¿Dejar todo como de fábrica?", "Set everything back to factory?")
    val resetAllMessage get() = inLanguage(
        "Vuelve todo a como sale la app: colores, letra, medidas, widgets y ajustes. Tus entrenamientos, tus metas y tu idioma no se tocan.",
        "Everything goes back to how the app ships: colours, fonts, sizes, widgets and settings. Your workouts, goals and language are not touched."
    )

    val workoutBackdrop get() = inLanguage("Mientras entrenas", "While you train")
    val workoutBackdropNote get() = inLanguage(
        "El fondo sube con cada serie, baja con el descanso y se pone dorado con un récord.", "The backdrop rises with each set, drops with the rest and turns gold with a record."
    )
    val workoutSet get() = inLanguage("Serie hecha", "Set done")
    val workoutRecord get() = inLanguage("Récord", "Record")
    val workoutRestOver get() = inLanguage("Fin del descanso", "Rest over")
    fun workoutSets(done: Int, all: Int) = inLanguage("$done de $all series", "$done of $all sets")
}
