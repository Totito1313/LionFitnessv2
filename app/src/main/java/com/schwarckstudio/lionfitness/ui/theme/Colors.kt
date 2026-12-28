package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Los colores de la app, por lo que significan y no por su tono. Hay dos juegos, [LightLionColors] y [DarkLionColors];
 * cada uno está además en [ColorToken], que es la lista con la que Administración los enseña y los cambia.
 */
data class LionColors(
    /** El acento: botones principales, lo elegido y lo encendido. Lo pone [withAccent] según Ajustes. */
    val Primary: Color,
    val OnPrimary: Color,
    /** La acción que manda en la pantalla: negra en claro, blanca en oscuro. */
    val Cta: Color,
    val OnCta: Color,

    val Background: Color,
    val CardBackground: Color,
    /** Velo del color del texto para una cifra, una fila o un campo dentro de una tarjeta. */
    val Cell: Color,
    /** Fondo de hojas inferiores y diálogos. */
    val Sheet: Color,
    /** Fondo de los menús que se abren desde un botón. */
    val Menu: Color,
    /** El vidrio de la barra de navegación y de lo que flota con ella. */
    val Island: Color,
    /** El velo de los botones de la barra superior. */
    /** El descanso flota sobre todo lo demás: oscuro también en claro. */
    val Dock: Color,

    val TextPrimary: Color,
    val TextSecondary: Color,
    val TextTertiary: Color,
    /** Lo que no está elegido en la isla. */
    val InactiveColor: Color,
    /** Letras e íconos sobre un degradado, sobre un relleno de estado o sobre [Dock]. */
    val OnDark: Color,
    /** El papel de las fotos de ejercicios y de los códigos QR, claro en los dos temas, y su tinta. */
    val Paper: Color,
    val Ink: Color,

    /** Relleno neutro y opaco: casillas, pista del interruptor, controles sin Frost. */
    val Neutral: Color,
    /** El de [Neutral] mientras se presiona. */
    val Hover: Color,
    /** La opción elegida sobre una pista [Neutral]. */
    val Segment: Color,
    /** El borde de un botón de contorno. */
    val Separator: Color,
    val Hairline: Color,
    /** Tramo apagado de barras y anillos. */
    val Track: Color,
    /** La píldora de un interruptor apagado. */
    val Thumb: Color,
    val Scrim: Color,
    val ShadowColor: Color,

    // Letras con contraste AA sobre CardBackground. Los Accent* son para rellenos e íconos
    val PositiveText: Color,
    val NegativeText: Color,
    val WarningText: Color,
    val InfoText: Color,
    /** El acento cuando es una letra o un trazo fino. */
    val AccentText: Color,
    val TealText: Color,
    val PurpleText: Color,
    val GoldText: Color,
    val AccentGreen: Color,
    val AccentRed: Color,
    val AccentPurple: Color,
    /** Dorado de los récords personales. */
    val Gold: Color,
    /** Verde de «hecho», con contraste para texto blanco encima (4,6:1). */
    val SuccessFill: Color,
    /** Rojo de confirmar lo que no se deshace, y lo que va encima. */
    val DangerFill: Color,
    val OnDanger: Color,
    val Error: Color,

    // El color de los datos en las gráficas, el segundo cuando se comparan dos partes, y el calendario de actividad
    val Chart: Color,
    val ChartSecond: Color,
    val HeatLevel1: Color,
    val HeatLevel2: Color,
    val HeatLevel3: Color,
    val HeatLevel4: Color,

    // Los degradados de las tarjetas grandes, con OnDark encima
    val AquaStart: Color,
    val AquaEnd: Color,
    val SproutStart: Color,
    val SproutEnd: Color,
    val EmberStart: Color,
    val EmberEnd: Color,

    // Los reglamentarios de los discos: así se reconocen en el gimnasio
    val Plate25: Color,
    val Plate20: Color,
    val Plate15: Color,
    val Plate10: Color,
    val Plate5: Color,
    val Plate2: Color,
    val PlateSmall: Color,

    // Los rangos de los músculos, de menos a más. Son para rellenos y trazos: lo que se lee va al lado, en su color
    val RankIron: Color,
    val RankBronze: Color,
    val RankSilver: Color,
    val RankGold: Color,
    val RankDiamond: Color,
    val RankLion: Color,

    // De qué va una rutina. Son para rellenos con OnDark encima; en una tarjeta el dibujo los aclara lo justo
    val RoutinePush: Color,
    val RoutinePull: Color,
    val RoutineLegs: Color,
    val RoutineCore: Color,
    val RoutineFull: Color,
    val RoutineOther: Color,
    // Los demás que se le pueden poner a una
    val RoutineRed: Color,
    val RoutineOchre: Color,
    val RoutineOlive: Color,
    val RoutineCyan: Color,
    val RoutineIndigo: Color,
    val RoutineGraphite: Color,

    /** Con el acento en todo, en qué se convierte el color de cada rutina. Null si cada una lleva el suyo. */
    val tones: AccentTones? = null
)

/**
 * Los colores de las rutinas pasados a tonos del [accent]: más claros o más oscuros y apenas girados, para que se distingan y sean de la misma
 * familia. [own] lleva cada color de fábrica a su tono; lo que se guarda es siempre el de fábrica, así que al quitarlo vuelve cada uno al suyo.
 */
data class AccentTones(val accent: Color, val own: Map<Color, Color>) {
    /** En qué se convierte [color]: uno mezclado a mano cae donde le toque por lo claro que es y por su tono. */
    fun of(color: Color): Color = own[color] ?: accent.fill(color.lightness.coerceIn(0.36f, 0.55f), ((color.hueDegrees ?: 180f) / 360f - 0.5f) * 36f)

    /** El color de fábrica que hay detrás de un tono. */
    fun behind(tone: Color): Color = own.entries.firstOrNull { it.value == tone }?.key ?: tone
}

/** Un relleno de la familia de este color sobre el que se lee en blanco. Un amarillo se oscurece hacia el ámbar, como el oro: sin girarlo, o hacia el otro lado, sale verdoso. */
private fun Color.fill(lightness: Float, turn: Float, vivid: Float = 1f): Color {
    val way = if (hueDegrees?.let { it in Yellows } == true) -AmberTurn - abs(turn) else turn
    return generateSequence(lightness) { it - 0.015f }.map { tone(it, way, vivid) }.first { contrastRatio(Color.White, it) >= 4.6f }
}

private val Yellows = 40f..80f
private const val AmberTurn = 14f

/** El color que se puso una persona, o su tono con el acento en todo. El de un gimnasio no pasa por aquí: es su marca. */
fun LionColors.personal(hex: String?): Color? = hex?.let(::parseHexColor)?.let { tones?.of(it) ?: it }

/** El botón de completar una serie. Verde, y con el acento en todo el acento vivo: en un tono suyo se confundiría con el cartel. Un acento que parezca un error lo deja en verde. */
val LionColors.Complete: Color get() = if (completesInAccent) Primary else SuccessFill
val LionColors.OnComplete: Color get() = if (completesInAccent) OnPrimary else OnDark
private val LionColors.completesInAccent: Boolean get() = tones != null && !Primary.clashesWith(NegativeText)

/** El tono de algo que dice de qué va una rutina, para marcarlo sobre una tarjeta: aclarado lo justo. En tonos del acento se separan más, que si no quedarían iguales. */
fun LionColors.markOf(fill: Color, ratio: Float = 3f): Color =
    if (tones == null || CardBackground.luminance() > 0.5f) fill.readableOn(CardBackground, ratio)
    else tones.accent.let { accent -> fill.tone(0.56f + (fill.lightness - 0.34f).coerceIn(0f, 0.22f) / 0.22f * (accent.lightness.coerceAtLeast(0.8f) - 0.56f)) }.readableOn(CardBackground, ratio)

val LightLionColors = LionColors(
    Primary = Color(0xFF00B8D4),
    OnPrimary = Color(0xFF000000),
    Cta = Color(0xFF000000),
    OnCta = Color(0xFFFFFFFF),

    Background = Color(0xFFF1F2F3),
    CardBackground = Color(0xFFFFFFFF),
    Cell = Color(0x0E000000),
    Sheet = Color(0xFFFFFFFF),
    Menu = Color(0xFFE8E8EA),
    Island = Color(0xFFFFFFFF),
    Dock = Color(0xFF0B0B0C),

    TextPrimary = Color(0xFF000000),
    TextSecondary = Color(0xFF676767),
    TextTertiary = Color(0xFF71717A),
    InactiveColor = Color(0xFF676767),
    OnDark = Color(0xFFFFFFFF),
    Paper = Color(0xFFFFFFFF),
    Ink = Color(0xFF000000),

    Neutral = Color(0xFFEBEBEC),
    Hover = Color(0xFFE1E1E2),
    Segment = Color(0xFFFFFFFF),
    Separator = Color(0xFFE4E4E7),
    Hairline = Color(0x14000000),
    Track = Color(0xFFE4E4E7),
    Thumb = Color(0xFFFCFCFF),
    Scrim = Color(0x66000000),
    ShadowColor = Color(0x40000000),

    PositiveText = Color(0xFF1E7F3C),
    NegativeText = Color(0xFFD70015),
    WarningText = Color(0xFF9A5B00),
    InfoText = Color(0xFF0B62C4),
    AccentText = Color(0xFF007687),
    TealText = Color(0xFF007687),
    PurpleText = Color(0xFF8A22A0),
    GoldText = Color(0xFF8A6100),
    AccentGreen = Color(0xFF4CAF50),
    AccentRed = Color(0xFFF44336),
    AccentPurple = Color(0xFF9C27B0),
    Gold = Color(0xFFF5B301),
    SuccessFill = Color(0xFF24833F),
    DangerFill = Color(0xFFFF383C),
    OnDanger = Color(0xFFFCFCFC),
    Error = Color(0xFFE53935),

    Chart = Color(0xFF0B7FE0),
    ChartSecond = Color(0xFFE06A00),
    HeatLevel1 = Color(0xFFBBDBF6),
    HeatLevel2 = Color(0xFF80BCEF),
    HeatLevel3 = Color(0xFF469EE7),
    HeatLevel4 = Color(0xFF0B7FE0),

    AquaStart = Color(0xFF1F6FE0),
    AquaEnd = Color(0xFF0A8068),
    SproutStart = Color(0xFF3A841B),
    SproutEnd = Color(0xFF08776F),
    EmberStart = Color(0xFF8A2BE2),
    EmberEnd = Color(0xFFC94A00),

    Plate25 = Color(0xFFD0312D),
    Plate20 = Color(0xFF1F6FD6),
    Plate15 = Color(0xFFF2C230),
    Plate10 = Color(0xFF2E9E4F),
    Plate5 = Color(0xFFF4F4F5),
    Plate2 = Color(0xFF3A3A3F),
    PlateSmall = Color(0xFF9A9AA2),

    RankIron = Color(0xFF6B6E76),
    RankBronze = Color(0xFF9A5B2E),
    RankSilver = Color(0xFF75828F),
    RankGold = Color(0xFFB98500),
    RankDiamond = Color(0xFF1C74C9),
    RankLion = Color(0xFFD4480F),

    RoutinePush = Color(0xFF2468F2),
    RoutinePull = Color(0xFF9B45DB),
    RoutineLegs = Color(0xFFB65A09),
    RoutineCore = Color(0xFF0C816B),
    RoutineFull = Color(0xFFCC3A64),
    RoutineOther = Color(0xFF5B6472),
    RoutineRed = Color(0xFFC92A2A),
    RoutineOchre = Color(0xFF8F6A00),
    RoutineOlive = Color(0xFF5C7A12),
    RoutineCyan = Color(0xFF0B7C94),
    RoutineIndigo = Color(0xFF5A51D6),
    RoutineGraphite = Color(0xFF4B5160)
)

val DarkLionColors = LightLionColors.copy(
    Primary = Color(0xFF00E5FF),
    Cta = Color(0xFFFFFFFF),
    OnCta = Color(0xFF000000),

    Background = Color(0xFF000000),
    CardBackground = Color(0xFF131315),
    Cell = Color(0x12FFFFFF),
    Sheet = Color(0xFF18181B),
    Menu = Color(0xFF1C1C1E),
    Island = Color(0xFF1C1C1E),
    Dock = Color(0xFF242428),

    TextPrimary = Color(0xFFFFFFFF),
    TextSecondary = Color(0xFFB0B0B0),
    TextTertiary = Color(0xFF8E8E93),
    InactiveColor = Color(0xFFA0A0A0),

    Neutral = Color(0xFF27272A),
    Hover = Color(0xFF3F3F46),
    Segment = Color(0xFF2A2A2B),
    Separator = Color(0xFF3F3F46),
    Hairline = Color(0x14FFFFFF),
    Track = Color(0xFF2A2A2E),
    Thumb = Color(0xFF111111),
    Scrim = Color(0x80000000),
    ShadowColor = Color(0x80000000),

    PositiveText = Color(0xFF4CD964),
    NegativeText = Color(0xFFFF6961),
    WarningText = Color(0xFFFFB340),
    InfoText = Color(0xFF64B5FF),
    AccentText = Color(0xFF4DD0E1),
    TealText = Color(0xFF4DD0E1),
    PurpleText = Color(0xFFD08BE0),
    GoldText = Color(0xFFFFD36B),
    AccentGreen = Color(0xFF66BB6A),
    AccentRed = Color(0xFFEF5350),
    AccentPurple = Color(0xFFBA68C8),
    Gold = Color(0xFFFFC83D),
    Error = Color(0xFFEF5350),

    Chart = Color(0xFF3987E5),
    ChartSecond = Color(0xFFD97A1A),
    HeatLevel1 = Color(0xFF1E334F),
    HeatLevel2 = Color(0xFF274F81),
    HeatLevel3 = Color(0xFF306BB3),
    HeatLevel4 = Color(0xFF3987E5),

    RankIron = Color(0xFF8B8F98),
    RankBronze = Color(0xFFC98452),
    RankSilver = Color(0xFFC2CCD8),
    RankGold = Color(0xFFFFC83D),
    RankDiamond = Color(0xFF6FB7FF),
    RankLion = Color(0xFFFF7A45)
)

/** El color de un disco, el de competición: dice cuánto pesa sin leerlo. */
fun LionColors.plateColor(weight: Double): Color = when {
    weight >= 25 -> Plate25
    weight >= 20 -> Plate20
    weight >= 15 -> Plate15
    weight >= 10 -> Plate10
    weight >= 5 -> Plate5
    weight >= 2.5 -> Plate2
    else -> PlateSmall
}

/** La paleta con el acento elegido en Ajustes. */
fun LionColors.withAccent(accent: Color): LionColors = copy(
    Primary = accent,
    OnPrimary = contentColorOn(accent),
    AccentText = accent.readableOn(Background).readableOn(CardBackground)
)

/**
 * El acento también en lo que lleva color propio: datos, calendario, degradados, insignias, rutinas y lo hecho, en tonos suyos más claros y más
 * oscuros para que se sigan distinguiendo, y un poco en las superficies. No toca lo que significa algo por su color (bien, mal, aviso, récord,
 * borrar, discos, rangos), y si el acento se confunde con «mal», las insignias y lo hecho se quedan con el suyo.
 */
fun LionColors.withAccentEverywhere(): LionColors = withTintedSurfaces().withAccent(Primary).withAccentShades()

/** Las superficies, con la misma luz y un poco del acento: lo escrito encima se lee igual. El negro y el blanco se quedan. */
private fun LionColors.withTintedSurfaces(): LionColors {
    val vivid = Primary.convert(ColorSpaces.Oklab).let { hypot(it.green, it.blue) }.coerceAtLeast(0.001f)
    fun Color.tinted(share: Float) = lightness.let { if (it > 0.995f || it < 0.02f) this else Primary.tone(it, vivid = (share / vivid).coerceAtMost(1f)) }
    return copy(
        Background = Background.tinted(0.012f), CardBackground = CardBackground.tinted(0.012f), Sheet = Sheet.tinted(0.014f), Menu = Menu.tinted(0.016f), Island = Island.tinted(0.016f), Dock = Dock.tinted(0.016f),
        Neutral = Neutral.tinted(0.018f), Hover = Hover.tinted(0.02f), Segment = Segment.tinted(0.018f), Separator = Separator.tinted(0.018f), Track = Track.tinted(0.02f)
    )
}

private fun LionColors.withAccentShades(): LionColors {
    val data = Primary.readableOn(CardBackground, 3f)
    fun heat(share: Float) = lerp(Track, data, share)
    val isDark = CardBackground.luminance() < 0.5f
    fun letters(degrees: Float) = Primary.tone(Primary.lightness, degrees).readableOn(Background).readableOn(CardBackground)
    val routines = listOf(RoutinePush, RoutinePull, RoutineLegs, RoutineCore, RoutineFull, RoutineOther, RoutineRed, RoutineOchre, RoutineOlive, RoutineCyan, RoutineIndigo, RoutineGraphite)
        .zip(RoutineSteps) { own, (light, turn, vivid) -> own to Primary.fill(light, turn, vivid) }.toMap()
    val badges = !Primary.clashesWith(NegativeText)
    return copy(
        Chart = data, ChartSecond = data.tone(if (isDark) { if (data.lightness > 0.72f) 0.56f else 0.88f } else if (data.lightness > 0.5f) 0.36f else 0.62f, -10f).readableOn(CardBackground, 3f),
        HeatLevel1 = heat(0.35f), HeatLevel2 = heat(0.55f), HeatLevel3 = heat(0.78f), HeatLevel4 = data,
        AquaStart = Primary.fill(0.55f, 0f), AquaEnd = Primary.fill(0.38f, -12f), SproutStart = Primary.fill(0.5f, -10f), SproutEnd = Primary.fill(0.35f, -20f),
        EmberStart = Primary.fill(0.42f, 14f), EmberEnd = Primary.fill(0.55f, 4f),
        InfoText = if (badges) AccentText else InfoText, TealText = if (badges) letters(-14f) else TealText, PurpleText = if (badges) letters(14f) else PurpleText,
        AccentGreen = data, AccentPurple = Primary.fill(0.46f, 12f), SuccessFill = if (badges) Primary.fill(0.55f, 0f) else SuccessFill,
        RoutinePush = routines.getValue(RoutinePush), RoutinePull = routines.getValue(RoutinePull), RoutineLegs = routines.getValue(RoutineLegs), RoutineCore = routines.getValue(RoutineCore),
        RoutineFull = routines.getValue(RoutineFull), RoutineOther = routines.getValue(RoutineOther), RoutineRed = routines.getValue(RoutineRed), RoutineOchre = routines.getValue(RoutineOchre),
        RoutineOlive = routines.getValue(RoutineOlive), RoutineCyan = routines.getValue(RoutineCyan), RoutineIndigo = routines.getValue(RoutineIndigo), RoutineGraphite = routines.getValue(RoutineGraphite),
        tones = AccentTones(Primary, routines)
    )
}

/**
 * El tono de cada color de rutina: lo claro que es, lo que se gira y lo vivo. Los cinco que casi siempre van juntos (empuje, tirón, pierna,
 * abdomen y cuerpo entero) son los que más se separan.
 */
private val RoutineSteps = listOf(
    Triple(0.55f, 0f, 1f), Triple(0.43f, 12f, 1f), Triple(0.5f, -16f, 1f), Triple(0.36f, -5f, 1f), Triple(0.47f, 18f, 0.9f), Triple(0.44f, 0f, 0.35f),
    Triple(0.53f, -24f, 1f), Triple(0.4f, -14f, 0.85f), Triple(0.47f, -4f, 0.6f), Triple(0.54f, 14f, 0.75f), Triple(0.35f, 16f, 1f), Triple(0.38f, 0f, 0.2f)
)

/** Encima, lo que se cambió a mano en Administración. Un acento propio trae también lo que se lee sobre él. */
fun LionColors.withOverrides(overrides: Map<String, String>): LionColors {
    if (overrides.isEmpty()) return this
    val chosen = ColorToken.entries.mapNotNull { token -> overrides[token.name]?.let(::parseHexColor)?.let { token to it } }
    val base = chosen.find { it.first == ColorToken.Primary }?.let { withAccent(it.second) } ?: this
    return chosen.fold(base) { colors, (token, color) -> token.write(colors, color) }
}
