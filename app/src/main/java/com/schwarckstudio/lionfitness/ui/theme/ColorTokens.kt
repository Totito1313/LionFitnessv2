package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.schwarckstudio.lionfitness.ui.theme.ColorGroup.Accent
import com.schwarckstudio.lionfitness.ui.theme.ColorGroup.Data
import com.schwarckstudio.lionfitness.ui.theme.ColorGroup.Fills
import com.schwarckstudio.lionfitness.ui.theme.ColorGroup.Gradients
import com.schwarckstudio.lionfitness.ui.theme.ColorGroup.Plates
import com.schwarckstudio.lionfitness.ui.theme.ColorGroup.Ranks
import com.schwarckstudio.lionfitness.ui.theme.ColorGroup.Routines
import com.schwarckstudio.lionfitness.ui.theme.ColorGroup.Status
import com.schwarckstudio.lionfitness.ui.theme.ColorGroup.Surfaces
import com.schwarckstudio.lionfitness.ui.theme.ColorGroup.Text
import com.schwarckstudio.lionfitness.util.inLanguage

enum class ColorGroup(private val es: String, private val en: String) {
    Accent("Acento", "Accent"),
    Surfaces("Superficies", "Surfaces"),
    Text("Texto", "Text"),
    Fills("Controles y líneas", "Controls and lines"),
    Status("Estados", "States"),
    Data("Gráficas y calendario", "Charts and calendar"),
    Gradients("Degradados", "Gradients"),
    Plates("Discos", "Plates"),
    Ranks("Rangos", "Ranks"),
    Routines("Rutinas", "Routines");

    val label: String get() = inLanguage(es, en)
}

/**
 * Cada color de [LionColors] con su nombre para la persona. Con esta lista se enseñan, se cambian y se guardan: el
 * nombre de la entrada es también el que queda escrito en el teléfono, así que no se cambia.
 */
enum class ColorToken(
    val group: ColorGroup,
    private val es: String,
    private val en: String,
    val read: LionColors.() -> Color,
    internal val write: LionColors.(Color) -> LionColors
) {
    Primary(Accent, "Acento", "Accent", { Primary }, { copy(Primary = it) }),
    OnPrimary(Accent, "Sobre el acento", "On accent", { OnPrimary }, { copy(OnPrimary = it) }),
    AccentText(Accent, "Acento en letras", "Accent as text", { AccentText }, { copy(AccentText = it) }),
    Cta(Accent, "Acción principal", "Main action", { Cta }, { copy(Cta = it) }),
    OnCta(Accent, "Sobre la acción principal", "On main action", { OnCta }, { copy(OnCta = it) }),

    Background(Surfaces, "Fondo", "Background", { Background }, { copy(Background = it) }),
    CardBackground(Surfaces, "Tarjeta", "Card", { CardBackground }, { copy(CardBackground = it) }),
    Cell(Surfaces, "Celda", "Cell", { Cell }, { copy(Cell = it) }),
    Sheet(Surfaces, "Hoja", "Sheet", { Sheet }, { copy(Sheet = it) }),
    Menu(Surfaces, "Menú", "Menu", { Menu }, { copy(Menu = it) }),
    Island(Surfaces, "Isla de navegación", "Navigation island", { Island }, { copy(Island = it) }),
    Dock(Surfaces, "Descanso", "Rest dock", { Dock }, { copy(Dock = it) }),
    Paper(Surfaces, "Papel de las fotos", "Photo paper", { Paper }, { copy(Paper = it) }),

    TextPrimary(Text, "Principal", "Primary", { TextPrimary }, { copy(TextPrimary = it) }),
    TextSecondary(Text, "Secundario", "Secondary", { TextSecondary }, { copy(TextSecondary = it) }),
    TextTertiary(Text, "Terciario", "Tertiary", { TextTertiary }, { copy(TextTertiary = it) }),
    InactiveColor(Text, "Sin elegir en la isla", "Unselected in the island", { InactiveColor }, { copy(InactiveColor = it) }),
    OnDark(Text, "Sobre un degradado", "On a gradient", { OnDark }, { copy(OnDark = it) }),
    Ink(Text, "Sobre el papel", "On paper", { Ink }, { copy(Ink = it) }),

    Neutral(Fills, "Relleno neutro", "Neutral fill", { Neutral }, { copy(Neutral = it) }),
    Hover(Fills, "Relleno presionado", "Pressed fill", { Hover }, { copy(Hover = it) }),
    Segment(Fills, "Opción elegida", "Chosen option", { Segment }, { copy(Segment = it) }),
    Separator(Fills, "Contorno", "Outline", { Separator }, { copy(Separator = it) }),
    Hairline(Fills, "Línea fina", "Hairline", { Hairline }, { copy(Hairline = it) }),
    Track(Fills, "Pista de barras y anillos", "Bar and ring track", { Track }, { copy(Track = it) }),
    Thumb(Fills, "Píldora del interruptor", "Switch thumb", { Thumb }, { copy(Thumb = it) }),
    Scrim(Fills, "Velo tras una hoja", "Scrim behind a sheet", { Scrim }, { copy(Scrim = it) }),
    ShadowColor(Fills, "Sombra", "Shadow", { ShadowColor }, { copy(ShadowColor = it) }),

    PositiveText(Status, "Bien", "Positive", { PositiveText }, { copy(PositiveText = it) }),
    NegativeText(Status, "Mal", "Negative", { NegativeText }, { copy(NegativeText = it) }),
    WarningText(Status, "Aviso", "Warning", { WarningText }, { copy(WarningText = it) }),
    InfoText(Status, "Información", "Information", { InfoText }, { copy(InfoText = it) }),
    TealText(Status, "Turquesa", "Teal", { TealText }, { copy(TealText = it) }),
    PurpleText(Status, "Morado", "Purple", { PurpleText }, { copy(PurpleText = it) }),
    GoldText(Status, "Récord, en letras", "Record, as text", { GoldText }, { copy(GoldText = it) }),
    Gold(Status, "Récord", "Record", { Gold }, { copy(Gold = it) }),
    AccentGreen(Status, "Verde de rellenos", "Green for fills", { AccentGreen }, { copy(AccentGreen = it) }),
    AccentRed(Status, "Rojo de rellenos", "Red for fills", { AccentRed }, { copy(AccentRed = it) }),
    AccentPurple(Status, "Morado de rellenos", "Purple for fills", { AccentPurple }, { copy(AccentPurple = it) }),
    SuccessFill(Status, "Serie hecha", "Set done", { SuccessFill }, { copy(SuccessFill = it) }),
    DangerFill(Status, "Borrar", "Delete", { DangerFill }, { copy(DangerFill = it) }),
    OnDanger(Status, "Sobre borrar", "On delete", { OnDanger }, { copy(OnDanger = it) }),
    Error(Status, "Error", "Error", { Error }, { copy(Error = it) }),

    Chart(Data, "Datos", "Data", { Chart }, { copy(Chart = it) }),
    ChartSecond(Data, "Segundo dato", "Second series", { ChartSecond }, { copy(ChartSecond = it) }),
    HeatLevel1(Data, "Actividad 1", "Activity 1", { HeatLevel1 }, { copy(HeatLevel1 = it) }),
    HeatLevel2(Data, "Actividad 2", "Activity 2", { HeatLevel2 }, { copy(HeatLevel2 = it) }),
    HeatLevel3(Data, "Actividad 3", "Activity 3", { HeatLevel3 }, { copy(HeatLevel3 = it) }),
    HeatLevel4(Data, "Actividad 4", "Activity 4", { HeatLevel4 }, { copy(HeatLevel4 = it) }),

    AquaStart(Gradients, "Agua, inicio", "Aqua, start", { AquaStart }, { copy(AquaStart = it) }),
    AquaEnd(Gradients, "Agua, fin", "Aqua, end", { AquaEnd }, { copy(AquaEnd = it) }),
    SproutStart(Gradients, "Brote, inicio", "Sprout, start", { SproutStart }, { copy(SproutStart = it) }),
    SproutEnd(Gradients, "Brote, fin", "Sprout, end", { SproutEnd }, { copy(SproutEnd = it) }),
    EmberStart(Gradients, "Brasa, inicio", "Ember, start", { EmberStart }, { copy(EmberStart = it) }),
    EmberEnd(Gradients, "Brasa, fin", "Ember, end", { EmberEnd }, { copy(EmberEnd = it) }),

    Plate25(Plates, "25 kg", "25 kg", { Plate25 }, { copy(Plate25 = it) }),
    Plate20(Plates, "20 kg", "20 kg", { Plate20 }, { copy(Plate20 = it) }),
    Plate15(Plates, "15 kg", "15 kg", { Plate15 }, { copy(Plate15 = it) }),
    Plate10(Plates, "10 kg", "10 kg", { Plate10 }, { copy(Plate10 = it) }),
    Plate5(Plates, "5 kg", "5 kg", { Plate5 }, { copy(Plate5 = it) }),
    Plate2(Plates, "2,5 kg", "2.5 kg", { Plate2 }, { copy(Plate2 = it) }),
    PlateSmall(Plates, "1,25 kg y menos", "1.25 kg and under", { PlateSmall }, { copy(PlateSmall = it) }),

    RankIron(Ranks, "Hierro", "Iron", { RankIron }, { copy(RankIron = it) }),
    RankBronze(Ranks, "Bronce", "Bronze", { RankBronze }, { copy(RankBronze = it) }),
    RankSilver(Ranks, "Plata", "Silver", { RankSilver }, { copy(RankSilver = it) }),
    RankGold(Ranks, "Oro", "Gold", { RankGold }, { copy(RankGold = it) }),
    RankDiamond(Ranks, "Diamante", "Diamond", { RankDiamond }, { copy(RankDiamond = it) }),
    RankLion(Ranks, "León", "Lion", { RankLion }, { copy(RankLion = it) }),

    RoutinePush(Routines, "Empuje", "Push", { RoutinePush }, { copy(RoutinePush = it) }),
    RoutinePull(Routines, "Tirón", "Pull", { RoutinePull }, { copy(RoutinePull = it) }),
    RoutineLegs(Routines, "Pierna", "Legs", { RoutineLegs }, { copy(RoutineLegs = it) }),
    RoutineCore(Routines, "Abdomen", "Core", { RoutineCore }, { copy(RoutineCore = it) }),
    RoutineFull(Routines, "Cuerpo entero", "Full body", { RoutineFull }, { copy(RoutineFull = it) }),
    RoutineOther(Routines, "Lo demás", "Everything else", { RoutineOther }, { copy(RoutineOther = it) }),
    RoutineRed(Routines, "Rojo", "Red", { RoutineRed }, { copy(RoutineRed = it) }),
    RoutineOchre(Routines, "Ocre", "Ochre", { RoutineOchre }, { copy(RoutineOchre = it) }),
    RoutineOlive(Routines, "Oliva", "Olive", { RoutineOlive }, { copy(RoutineOlive = it) }),
    RoutineCyan(Routines, "Cian", "Cyan", { RoutineCyan }, { copy(RoutineCyan = it) }),
    RoutineIndigo(Routines, "Índigo", "Indigo", { RoutineIndigo }, { copy(RoutineIndigo = it) }),
    RoutineGraphite(Routines, "Grafito", "Graphite", { RoutineGraphite }, { copy(RoutineGraphite = it) });

    val label: String get() = inLanguage(es, en)
}

/** «#0BD1C9», «0BD1C9» o «800BD1C9» (con la opacidad delante). Null si no es un color. */
fun parseHexColor(text: String): Color? {
    val hex = text.trim().removePrefix("#")
    if (hex.length != 6 && hex.length != 8) return null
    val value = hex.toLongOrNull(16) ?: return null
    return Color(if (hex.length == 6) 0xFF000000 or value else value)
}

/** Al revés: seis cifras si es opaco, ocho si no. */
fun Color.toHex(): String {
    val argb = "%08X".format(toArgb())
    return if (argb.startsWith("FF")) argb.drop(2) else argb
}

/** Pone o, sin [hex], quita el color propio de [token]. */
fun ColorOverrides.with(token: ColorToken, dark: Boolean, hex: String?): ColorOverrides {
    fun Map<String, String>.changed() = if (hex == null) this - token.name else this + (token.name to hex)
    return if (dark) copy(dark = this.dark.changed()) else copy(light = light.changed())
}

/** Los colores cambiados. Uno que la app ya no tiene puede venir en una configuración vieja: ese no cuenta. */
fun ColorOverrides.changed(dark: Boolean): Map<ColorToken, String> =
    of(dark).mapNotNull { (name, hex) -> ColorToken.entries.firstOrNull { it.name == name }?.let { it to hex } }.toMap()
