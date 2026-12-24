package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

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
    val RoutineGraphite: Color
)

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
 * El acento también en lo que lleva color propio: datos, calendario, degradados e insignias, en tonos vecinos para que se
 * sigan distinguiendo. No toca lo que significa algo por su color (bien, mal, aviso, récord, serie hecha, borrar, discos, rangos, rutinas),
 * y si el acento se confunde con «mal», las insignias se quedan con el suyo.
 */
fun LionColors.withAccentEverywhere(): LionColors {
    val data = Primary.readableOn(CardBackground, 3f)
    val away = if (CardBackground.luminance() < 0.5f) Color.White else Color.Black
    fun heat(share: Float) = lerp(Track, data, share)
    fun deep(degrees: Float) = Primary.rotateHue(degrees).readableOn(OnDark, 4.6f)
    fun letters(degrees: Float) = Primary.rotateHue(degrees).readableOn(Background).readableOn(CardBackground)
    val badges = !Primary.clashesWith(NegativeText)
    return copy(
        Chart = data, ChartSecond = lerp(data.rotateHue(-48f), away, 0.35f).readableOn(CardBackground, 3f),
        HeatLevel1 = heat(0.35f), HeatLevel2 = heat(0.55f), HeatLevel3 = heat(0.78f), HeatLevel4 = data,
        AquaStart = deep(0f), AquaEnd = deep(-26f), SproutStart = deep(-26f), SproutEnd = deep(-50f), EmberStart = deep(28f), EmberEnd = deep(0f),
        InfoText = if (badges) AccentText else InfoText, TealText = if (badges) letters(-32f) else TealText, PurpleText = if (badges) letters(32f) else PurpleText,
        AccentGreen = data, AccentPurple = deep(28f)
    )
}

/** Encima, lo que se cambió a mano en Administración. Un acento propio trae también lo que se lee sobre él. */
fun LionColors.withOverrides(overrides: Map<String, String>): LionColors {
    if (overrides.isEmpty()) return this
    val chosen = ColorToken.entries.mapNotNull { token -> overrides[token.name]?.let(::parseHexColor)?.let { token to it } }
    val base = chosen.find { it.first == ColorToken.Primary }?.let { withAccent(it.second) } ?: this
    return chosen.fold(base) { colors, (token, color) -> token.write(colors, color) }
}
