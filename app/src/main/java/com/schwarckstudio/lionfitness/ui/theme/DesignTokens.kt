package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.OpeningStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Cuánto mide, cuánto tapa y cómo se mueve cada pieza de la app. Las piezas no llevan números propios: los leen de
 * aquí por `LionTheme.tokens`, y Administración los cambia en vivo. Los valores por defecto son los de fábrica; en el
 * teléfono solo se guarda lo que se haya apartado de ellos.
 *
 * Las medidas van en dp, los tamaños de letra en sp, las opacidades de 0 a 1 y los tiempos en milisegundos.
 */
@Immutable
@Serializable
data class DesignTokens(
    val topBar: TopBarTokens = TopBarTokens(),
    val bottomFade: BottomFadeTokens = BottomFadeTokens(),
    val island: IslandTokens = IslandTokens(),
    val backdrop: BackdropTokens = BackdropTokens(),
    val frost: FrostTokens = FrostTokens(),
    val veil: VeilTokens = VeilTokens(),
    val edges: EdgeTokens = EdgeTokens(),
    val space: SpaceTokens = SpaceTokens(),
    val icon: IconTokens = IconTokens(),
    val size: SizeTokens = SizeTokens(),
    val card: CardTokens = CardTokens(),
    val poster: PosterTokens = PosterTokens(),
    val blocks: BlockTokens = BlockTokens(),
    val button: ButtonTokens = ButtonTokens(),
    val toggle: ToggleTokens = ToggleTokens(),
    val field: FieldTokens = FieldTokens(),
    val picker: PickerTokens = PickerTokens(),
    val sheet: SheetTokens = SheetTokens(),
    val swipe: SwipeTokens = SwipeTokens(),
    val menu: MenuTokens = MenuTokens(),
    val slide: SlideTokens = SlideTokens(),
    val hold: HoldTokens = HoldTokens(),
    val check: CheckTokens = CheckTokens(),
    val actions: ActionTokens = ActionTokens(),
    val notice: NoticeTokens = NoticeTokens(),
    val data: DataTokens = DataTokens(),
    val confetti: ConfettiTokens = ConfettiTokens(),
    val header: HeaderTokens = HeaderTokens(),
    val swap: SwapTokens = SwapTokens(),
    val motion: MotionTokens = MotionTokens(),
    val type: TypeTokens = TypeTokens(),
    val colors: ColorOverrides = ColorOverrides()
) {
    fun toJson(): String = TokenJson.encodeToString(serializer(), this)

    companion object {
        /** Lo guardado, o lo de fábrica si no se puede leer: un archivo raro no puede dejar la app sin abrir. */
        fun fromJson(json: String?): DesignTokens =
            if (json == null) DesignTokens() else runCatching { TokenJson.decodeFromString(serializer(), json) }.getOrDefault(DesignTokens())
    }
}

/** Sin los valores de fábrica: si mañana cambian, cambian también para quien no los tocó. */
private val TokenJson = Json {
    encodeDefaults = false
    ignoreUnknownKeys = true
    coerceInputValues = true
}

/** De qué está hecho el fondo de una barra y cómo se apaga hacia el contenido. */
@Immutable
@Serializable
data class BarMaterial(
    /** Desenfoca lo que pasa por debajo; apagado, el color del fondo. */
    val glass: Boolean = true,
    val blur: Float = 5f,
    /** El color del fondo sobre el desenfoque. */
    val tint: Float = 0.3f,
    val grain: Float = 0.05f,
    /** El desenfoque crece poco a poco; apagado, va parejo y solo se desvanece. */
    val progressive: Boolean = true,
    /** Cuánto del fondo se va apagando. Con más que su alto, todo él es un degradado. */
    val fade: Float = 200f
)

@Immutable
@Serializable
data class TopBarTokens(
    val material: BarMaterial = BarMaterial(),
    /** Con algo pasando por debajo, el fondo tapa y desenfoca más: si no, dos textos se leen a la vez. */
    val coveredTint: Float = 0.72f,
    val coveredBlur: Float = 12f,
    /** Lo que se alarga hacia abajo. */
    val coveredExtension: Float = 28f,
    val hairline: Boolean = false,
    val height: Float = 56f,
    /** El aire entre la barra y lo primero de la pantalla. El fondo termina de apagarse ahí. */
    val gap: Float = 12f,
    val side: Float = 16f,
    val titleSize: Float = 26f,
    val subtitle: Boolean = true,
    val buttonSize: Float = 46f,
    val buttonIcon: Float = 24f,
    /** Con el material de las tarjetas; sin él, lisos. */
    val buttonGlass: Boolean = true,
    val buttonBorder: Float = 0f,
    val buttonShadow: Float = 0.3f,
    val buttonShadowBlur: Float = 25f,
    val transition: Int = 300,
    /** En cuánto recorrido del encabezado se van el título y los botones, y el subtítulo. */
    val leaveOver: Float = 104f,
    val subtitleLeaveOver: Float = 18f,
    /** Cuánto suben por cada punto que se desplaza. */
    val leaveSpeed: Float = 0.5f
)

/** El fondo detrás de la isla: el espejo del de la barra de arriba. */
@Immutable
@Serializable
data class BottomFadeTokens(
    val enabled: Boolean = true,
    val material: BarMaterial = BarMaterial(),
    /** Cuánto asoma por encima de la isla. */
    val overhang: Float = 24f
)

/** Dónde se alterna entre las dos caras de una sección: encima de la isla, dentro de su opción o en una píldora que se le separa. */
enum class IslandStyle { Above, Nested, Mitosis }

/** Dónde va el botón de lo que más se hace en una pantalla. Redondo, solo lleva el ícono, junto a la píldora. */
enum class ActionPlace { Start, End, Round }

@Immutable
@Serializable
data class IslandTokens(
    val style: IslandStyle = IslandStyle.Nested,
    val action: ActionPlace = ActionPlace.Round,
    val height: Float = 58f,
    val maxWidth: Float = 380f,
    val side: Float = 7f,
    val bottom: Float = 6f,
    val offsetX: Float = 0f,
    /** La redondez de las esquinas: 1, una píldora. */
    val roundness: Float = 1f,
    val padding: Float = 5f,
    val icon: Float = 24f,
    val labels: Boolean = false,
    val blur: Float = 28f,
    val tint: Float = 0.68f,
    val border: Float = 0f,
    val shadowDark: Float = 0.45f,
    val shadowLight: Float = 0.13f,
    val shadowBlur: Float = 22f,
    val shadowY: Float = 6f,
    val indicator: Float = 0.10f,
    /** Cuánto se estira el indicador al ir de una opción a otra. */
    val stretch: Float = 0.10f,
    val damping: Float = 0.8f,
    val stiffness: Float = 500f,
    /** Se encoge al bajar por una lista, y cuánto. */
    val shrinks: Boolean = true,
    val shrink: Float = 0.07f,
    /** La píldora de las secciones y el botón de la acción, encima de la isla. */
    val rowHeight: Float = 58f,
    val rowGap: Float = 10f,
    val pillItem: Float = 54f,
    /** La píldora de dentro de la isla: la ancha o la delgada, y lo que mide cada una. */
    val nestedWide: Boolean = true,
    val nestedWidth: Float = 90f,
    val nestedSlimWidth: Float = 86f,
    /** Lo que separa la píldora de la isla al dividirse, y qué parte del camino aguanta el cuello antes de cortarse. */
    val splitGap: Float = 8f,
    val splitHold: Float = 0.55f,
    /** El resorte con el que se abre la píldora de dentro y se divide la isla. */
    val morphDamping: Float = 0.7f,
    val morphStiffness: Float = 240f,
    /** El aire entre lo último de una pantalla y la isla. */
    val clearance: Float = 28f
) {
    /** Lo que mide la píldora de las dos caras, y con ella el botón de la acción. */
    val pillWidth: Float get() = (pillItem + padding) * 2
}

/** Cuánto se deja ver un color puesto sobre otra cosa: de un velo que apenas se nota a casi liso. Se usan con [LionVeil]. */
@Immutable
@Serializable
data class VeilTokens(
    val faint: Float = 0.07f,
    val soft: Float = 0.14f,
    val light: Float = 0.2f,
    val medium: Float = 0.32f,
    val half: Float = 0.5f,
    val strong: Float = 0.62f,
    val dense: Float = 0.86f
)

@Immutable
@Serializable
data class FrostTokens(
    /** De 0, lo más transparente, a 1, liso. Manda en tarjetas, controles, menús, botones de la barra y hojas. */
    val tint: Float = 0.6f,
    val blur: Float = 20f,
    val grain: Float = 0f,
    val border: Float = 0f
)

@Immutable
@Serializable
data class EdgeTokens(
    val length: Float = 24f,
    val blur: Float = 10f,
    /** El desenfoque necesita más recorrido que los otros para notarse progresivo. */
    val blurReach: Float = 1.6f
)

enum class CardShadow { None, Soft, Medium }

/** Negro sobre negro, lo único que dice dónde acaba una superficie es su borde: lo llevan todas. */
fun DesignTokens.onBlack(): DesignTokens = copy(
    card = card.copy(border = card.border.coerceAtLeast(1f), borderOpacity = card.borderOpacity.coerceAtLeast(veil.light), shadow = CardShadow.None),
    menu = menu.copy(border = menu.border.coerceAtLeast(1f)), island = island.copy(border = island.border.coerceAtLeast(1f))
)

@Immutable
@Serializable
data class CardTokens(
    val radius: Float = 28f,
    val cellRadius: Float = 28f,
    val tileRadius: Float = 18.7f,
    /** La píldora de una lista, también cuando se abre. */
    val pillRadius: Float = 36f,
    val padding: Float = 16f,
    val cellPadding: Float = 12f,
    /** Entre tarjetas vecinas. */
    val gap: Float = 12f,
    val border: Float = 0f,
    val borderOpacity: Float = 0.08f,
    val shadow: CardShadow = CardShadow.None
)

/** El cartel del color de una rutina: el cuerpo en grande, con lo que se trabaja en blanco, y el panel que lo tapa por abajo. */
@Immutable
@Serializable
data class PosterTokens(
    val radius: Float = 40f,
    /** Cuánto oscurecen el color la silueta y, encima, los músculos que no se trabajan. */
    val silhouette: Float = 0.34f,
    val muscle: Float = 0.2f,
    /** Lo que solo acompaña, frente a lo que se trabaja a fondo. */
    val helper: Float = 0.55f,
    /** El velo blanco de los botones que van encima. */
    val button: Float = 0.2f,
    /** Lo que mide de alto el cuerpo: en el detalle y al entrenar. */
    val body: Float = 620f,
    val trainingBody: Float = 1180f,
    /** La franja de la rutina que toca, abierta en una lista. */
    val strip: Float = 148f
)

/** El aire de toda la app. Se lee por [LionSpace]. */
@Immutable
@Serializable
data class SpaceTokens(
    /** Por cuánto se multiplica cada separación: menos, todo más junto. */
    val density: Float = 1f,
    val touch: Float = 48f,
    val action: Float = 104f
)

/** Los íconos que van con un texto. Se leen por [LionIcon]. */
@Immutable
@Serializable
data class IconTokens(
    val tiny: Float = 14f,
    val small: Float = 16f,
    val medium: Float = 18f,
    val row: Float = 20f,
    val large: Float = 24f
)

/** Círculos con ícono, miniaturas, botones redondos y filas. Se leen por [LionSize]. */
@Immutable
@Serializable
data class SizeTokens(
    val dot: Float = 28f,
    val small: Float = 36f,
    val medium: Float = 40f,
    val large: Float = 44f,
    /** La miniatura de un ejercicio en una lista, y la grande. */
    val thumb: Float = 48f,
    val tile: Float = 56f,
    val row: Float = 60f,
    /** Lo que gira mientras carga una pantalla. */
    val loader: Float = 32f
)

/** Lo que llevan dentro los bloques de Inicio, Progreso y Cuerpo. */
@Immutable
@Serializable
data class BlockTokens(
    /** Lo mínimo que mide de alto uno de media fila. */
    val tile: Float = 130f,
    /** La gráfica pequeña de una cifra. */
    val chart: Float = 38f,
    /** El círculo de una acción rápida. */
    val action: Float = 54f,
    val bodyMap: Float = 176f,
    /** Lo más alto que se dibuja el cuerpo en la pantalla de músculos. */
    val atlas: Float = 440f,
    /** El cuerpo con la cinta puesta, en las medidas. */
    val tape: Float = 420f,
    /** Un trozo del cuerpo de cerca, dentro de una hoja. */
    val closeUp: Float = 112f
)

/** Pasar de pestaña deslizando lo que hay debajo. */
@Immutable
@Serializable
data class SwipeTokens(
    /** Cuánto hay que arrastrar, o a qué velocidad soltar, para que cambie. */
    val distance: Float = 64f,
    val velocity: Float = 420f,
    /** Qué parte del movimiento del dedo se ve. */
    val follow: Float = 0.35f
)

@Immutable
@Serializable
data class ButtonTokens(
    val large: Float = 44f,
    val medium: Float = 40f,
    val small: Float = 36f,
    val radius: Float = 24f,
    val chip: Float = 32f,
    val tab: Float = 36f,
    val tag: Float = 24f,
    /** «Completar serie»: más alto que los demás, porque se toca cansado y sin mirar. */
    val complete: Float = 54f
)

/** El interruptor y el deslizador. */
@Immutable
@Serializable
data class ToggleTokens(
    val switchWidth: Float = 48f,
    val switchHeight: Float = 24f,
    val track: Float = 20f,
    val thumb: Float = 28f
)

@Immutable
@Serializable
data class FieldTokens(val height: Float = 52f, val radius: Float = 28f)

/** El fondo de la pantalla, sobre lo que trae cada estilo: 1 es tal cual. */
@Immutable
@Serializable
data class BackdropTokens(
    val intensity: Float = 1f,
    val speed: Float = 1f,
    /** Cuánto se apartan del acento los otros dos tonos; a 0, todo es el acento. */
    val tones: Float = 1f,
    /** Cuánto responden al dedo y al desplazamiento los de pantalla completa. */
    val reaction: Float = 1f,
    /** Cuánto se nota en él el entrenamiento: las series, el descanso y los récords. */
    val training: Float = 1f
)

/** El selector de color: el cuadro de saturación y brillo, las barras y el círculo que se arrastra. */
@Immutable
@Serializable
data class PickerTokens(val square: Float = 188f, val bar: Float = 28f, val thumb: Float = 26f)

@Immutable
@Serializable
data class SheetTokens(
    val radius: Float = 28f,
    val margin: Float = 12f,
    val padding: Float = 16f,
    /** Lo más alta que llega a ser: siempre se ve por detrás la pantalla de la que sale. */
    val maxHeight: Float = 0.76f,
    val handleWidth: Float = 36f,
    val handleHeight: Float = 4f,
    val shadow: Float = 16f,
    /** Sube con un resorte, algo más pequeña de lo que queda, y baja en [exit] milisegundos. */
    val damping: Float = 0.82f,
    val stiffness: Float = 380f,
    val scale: Float = 0.94f,
    val exit: Int = 240
)

@Immutable
@Serializable
data class MenuTokens(
    val radius: Float = 28f,
    val width: Float = 230f,
    val maxHeight: Float = 420f,
    val shadow: Float = 12f,
    /** El filo que lo separa de una tarjeta que quede debajo. */
    val border: Float = 0.5f,
    /** Se abre con un resorte, desde esta parte de su tamaño y de su alto, y se cierra en [exit] milisegundos. */
    val damping: Float = 0.76f,
    val stiffness: Float = 420f,
    val scale: Float = 0.86f,
    val reveal: Float = 0.3f,
    val exit: Int = 160
)

@Immutable
@Serializable
data class SlideTokens(
    val height: Float = 57.4f,
    val inset: Float = 5f,
    /** Desde qué parte del recorrido, soltar confirma. */
    val threshold: Float = 0.85f,
    val shimmer: Boolean = true
)

/** Mantener pulsado para lo que no se deshace: cuánto hay que esperar y cuánto tarda en vaciarse al soltar, en milisegundos. */
@Immutable
@Serializable
data class HoldTokens(
    val millis: Int = 1100,
    val back: Int = 260,
    val shrink: Float = 0.97f,
    /** Cuánto llega a inclinarse el ícono, en grados. */
    val shake: Float = 14f
)

/** Casillas y opciones de una lista. */
@Immutable
@Serializable
data class CheckTokens(
    val size: Float = 22f,
    val radius: Float = 7f,
    val stroke: Float = 2f,
    /** Desde qué parte de su tamaño salta la marca al aparecer. */
    val from: Float = 0.4f
)

/** Lo que junta varias acciones: los botones pegados, la barra de herramientas y el menú de acciones. */
@Immutable
@Serializable
data class ActionTokens(
    /** La línea entre dos botones pegados: qué parte de su alto mide y cuánto se nota. */
    val divider: Float = 0.5f,
    val dividerOpacity: Float = 0.15f,
    /** Cuánto se pinta del acento el que se queda pulsado, y cuánto se oscurece el que se está presionando. */
    val active: Float = 0.2f,
    val pressed: Float = 0.1f,
    val menuWidth: Float = 268f,
    val menuIcon: Float = 36f
)

/** Lo que avisa o espera: avisos fijos y flotantes, globos, insignias y el hueco de lo que está cargando. */
@Immutable
@Serializable
data class NoticeTokens(
    /** Cuánto dura uno flotante; con un botón, el doble. */
    val toastMillis: Int = 3000,
    val toastWidth: Float = 420f,
    val toastTop: Boolean = false,
    /** A cuánto queda del borde de la pantalla: por encima de la isla o por debajo de la barra. */
    val toastLift: Float = 88f,
    /** Cuánto se pinta un aviso de su color. */
    val tint: Float = 0.12f,
    val badge: Float = 18f,
    val badgeDot: Float = 10f,
    val bubble: Float = 260f,
    val skeletonMillis: Int = 1400,
    val skeletonShine: Float = 0.1f
)

/** Las fechas, las horas y los datos en lista. */
@Immutable
@Serializable
data class DataTokens(
    val day: Float = 40f,
    val wheelRow: Float = 44f,
    /** Cuántas filas de la rueda se ven, contando la elegida. */
    val wheelRows: Int = 5,
    val timelineDot: Float = 12f,
    val timelineLine: Float = 2f,
    val donut: Float = 132f,
    val donutStroke: Float = 18f,
    /** La separación entre dos partes de la dona. */
    val donutGap: Float = 3f,
    val pageDot: Float = 8f
)

@Immutable
@Serializable
data class ConfettiTokens(
    val pieces: Int = 140,
    val size: Float = 10f,
    val seconds: Float = 4.6f,
    /** 1 es el ritmo normal; menos, más lento. */
    val speed: Float = 1f
)

/** El encabezado con la cifra grande que se encoge hasta caber en la barra. */
@Immutable
@Serializable
data class HeaderTokens(
    val figure: Float = 56f,
    /** A cuánto queda la cifra encogida, de su tamaño. */
    val figureScale: Float = 0.46f,
    val labelScale: Float = 0.92f,
    val damping: Float = 0.85f,
    val stiffness: Float = 400f
)

/** El relevo de lo que ocupa el mismo sitio en dos pantallas: el título, los botones, el encabezado. En milisegundos y dp. */
@Immutable
@Serializable
data class SwapTokens(
    val exit: Int = 150,
    /** Lo que espera lo nuevo, y lo que tarda. */
    val wait: Int = 30,
    val enter: Int = 280,
    /** Lo que se retrasa cada pieza detrás de la anterior. */
    val step: Int = 30,
    val shift: Float = 12f,
    val blur: Float = 6f
)

@Immutable
@Serializable
data class MotionTokens(
    /** A cuánto se encoge lo que se presiona y cuánto rebota: menos es más rebote. */
    val pressScale: Float = 0.93f,
    val pressDamping: Float = 0.45f,
    /** Lo mismo en lo que ocupa todo el ancho, que con el otro se movería demasiado. */
    val pressWide: Float = 0.98f,
    /** Cuánto tarda un cambio: de color al presionar, de elegido a no elegido, de tamaño, y el llenado de una barra. */
    val quick: Int = 100,
    val short: Int = 200,
    val medium: Int = 300,
    val long: Int = 500,
    /** El resorte de lo que corre por una pista: interruptores, pestañas, deslizadores. */
    val slideDamping: Float = 0.7f,
    val slideStiffness: Float = 400f,
    /** El resorte de lo que salta al elegirlo, al agarrarlo o al aparecer. */
    val popDamping: Float = 0.6f,
    val popStiffness: Float = 450f,
    /** Qué parte de una página hay que correrla para pasar a la siguiente, y con qué resorte se posa. */
    val pagePull: Float = 0.18f,
    val pageStiffness: Float = 550f,
    /** Lo que espera cada fila detrás de la anterior al entrar, y lo que tarda. */
    val stagger: Int = 40,
    val enter: Int = 420,
    /** Lo que tarda en dibujarse una gráfica la primera vez. */
    val roll: Int = 650,
    /** A qué paso caen las cifras: más es más lento. */
    val dropPace: Float = 1f,
    val screenEnter: Int = 260,
    /** Lo que se le espera, como mucho, a que esté montada antes de moverla: si no, se saltaría el principio. */
    val screenSettle: Int = 140,
    val screenExit: Int = 150,
    /** Lo que se corre de lado una pantalla al entrar en ella o al volver. */
    val screenShift: Float = 28f,
    /** Lo que se espera el segundo deslizamiento para salir de una pantalla con pestañas. */
    val leaveWait: Int = 2500,
    /** Cuánto hay que correrla para que cuente, y cuánto cede mientras tanto. */
    val leavePull: Float = 40f,
    val leaveShift: Float = 18f,
    val iconGestures: Boolean = true,
    /** Una vuelta de la rueda de espera, y lo que tarda en cruzar el brillo del deslizador y en volver a salir. */
    val spinner: Int = 800,
    val shimmer: Int = 1800,
    val shimmerRest: Int = 400,
    /** Lo que se espera tras la serie para celebrar un récord, y lo que dura el rugido. */
    val roarWait: Int = 260,
    val roar: Int = 1300,
    /** Con qué se abre la app, a qué paso va, y lo que se espera como mucho a que lo de detrás esté montado. */
    val opening: OpeningStyle = OpeningStyle.Daily,
    val openingPace: Float = 1f,
    val openingSettle: Int = 200
) {
    /** Los mismos cambios sin que nada rebote, gire ni se corra de sitio: se sigue viendo qué cambió. */
    fun calm(): MotionTokens = copy(pressScale = 1f, pressWide = 1f, pressDamping = 1f, slideDamping = 1f, popDamping = 1f, stagger = 0, enter = short, roll = 0, screenShift = 0f, iconGestures = false)
}

/** El tamaño de cada papel de la letra. */
@Immutable
@Serializable
data class TypeTokens(
    /** De mayor a menor, los que van en la letra de títulos. [question] y lo que sigue, en la del texto. */
    val clock: Float = 116f,
    val celebration: Float = 72f,
    val hero: Float = 48f,
    val display: Float = 42f,
    val headline: Float = 36f,
    val figure: Float = 32f,
    val tile: Float = 28f,
    val section: Float = 24f,
    val stat: Float = 22f,
    val question: Float = 20f,
    val title: Float = 17f,
    val button: Float = 16f,
    val body: Float = 15f,
    val control: Float = 14f,
    val secondary: Float = 13f,
    val caption: Float = 12f,
    val label: Float = 11f,
    val nav: Float = 10f,
    val micro: Float = 10f
)

/** Los colores cambiados a mano, por su nombre en [LionColors] y en `AARRGGBB`, aparte en claro y en oscuro. */
@Immutable
@Serializable
data class ColorOverrides(val light: Map<String, String> = emptyMap(), val dark: Map<String, String> = emptyMap()) {
    fun of(dark: Boolean): Map<String, String> = if (dark) this.dark else light
}

val LocalDesignTokens = staticCompositionLocalOf { DesignTokens() }

/** Lo ajustado en Administración, en vivo. */
val SettingsRepository.design: Flow<DesignTokens>
    get() = designJson.map { DesignTokens.fromJson(it) }.distinctUntilChanged()

/** Guarda [tokens]; si son los de fábrica, no guarda nada. */
suspend fun SettingsRepository.saveDesign(tokens: DesignTokens) = setDesignJson(tokens.takeIf { it != DesignTokens() }?.toJson())
