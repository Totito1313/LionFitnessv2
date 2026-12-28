package com.schwarckstudio.lionfitness.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.Rank
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.Study
import com.schwarckstudio.lionfitness.domain.logic.TableSort
import com.schwarckstudio.lionfitness.domain.logic.bodyWork
import com.schwarckstudio.lionfitness.domain.logic.toggled
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.ProfilePhoto
import com.schwarckstudio.lionfitness.ui.components.coach.TipCard
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyAtlas
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMap
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPose
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyTouch
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseThumb
import com.schwarckstudio.lionfitness.ui.components.exercises.MiniBody
import com.schwarckstudio.lionfitness.ui.components.exercises.TouchPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.exercises.rememberSideOf
import com.schwarckstudio.lionfitness.ui.components.journal.MoodPicker
import com.schwarckstudio.lionfitness.ui.components.kit.AccordionItem
import com.schwarckstudio.lionfitness.ui.components.kit.DockAction
import com.schwarckstudio.lionfitness.ui.components.kit.DonutPart
import com.schwarckstudio.lionfitness.ui.components.kit.FallingFigure
import com.schwarckstudio.lionfitness.ui.components.kit.GroupPiece
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.Hints
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionAccordion
import com.schwarckstudio.lionfitness.ui.components.kit.LionAction
import com.schwarckstudio.lionfitness.ui.components.kit.LionActionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionActionDock
import com.schwarckstudio.lionfitness.ui.components.kit.LionActionMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionAlert
import com.schwarckstudio.lionfitness.ui.components.kit.LionArea
import com.schwarckstudio.lionfitness.ui.components.kit.LionBadge
import com.schwarckstudio.lionfitness.ui.components.kit.LionBarChart
import com.schwarckstudio.lionfitness.ui.components.kit.LionBlocks
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCalendar
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionCheckGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionCheckRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionColorPicker
import com.schwarckstudio.lionfitness.ui.components.kit.LionComboField
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfetti
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmContent
import com.schwarckstudio.lionfitness.ui.components.kit.LionDialog
import com.schwarckstudio.lionfitness.ui.components.kit.LionDonut
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionGoalBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionHeld
import com.schwarckstudio.lionfitness.ui.components.kit.LionHint
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionLineChart
import com.schwarckstudio.lionfitness.ui.components.kit.LionMeter
import com.schwarckstudio.lionfitness.ui.components.kit.LionMiniBars
import com.schwarckstudio.lionfitness.ui.components.kit.LionOrderRows
import com.schwarckstudio.lionfitness.ui.components.kit.LionPageDots
import com.schwarckstudio.lionfitness.ui.components.kit.LionPhrase
import com.schwarckstudio.lionfitness.ui.components.kit.LionPickerField
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionPopover
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadioGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionRangeSlider
import com.schwarckstudio.lionfitness.ui.components.kit.LionRing
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSegments
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSkeleton
import com.schwarckstudio.lionfitness.ui.components.kit.LionSkeletonRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSlider
import com.schwarckstudio.lionfitness.ui.components.kit.LionSparkline
import com.schwarckstudio.lionfitness.ui.components.kit.LionSpinner
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionStepper
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwap
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTable
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTimeWheel
import com.schwarckstudio.lionfitness.ui.components.kit.LionTimeline
import com.schwarckstudio.lionfitness.ui.components.kit.LionToast
import com.schwarckstudio.lionfitness.ui.components.kit.LionToggleButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionToggleGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LionToolbar
import com.schwarckstudio.lionfitness.ui.components.kit.LionToolbarDivider
import com.schwarckstudio.lionfitness.ui.components.kit.LionTooltip
import com.schwarckstudio.lionfitness.ui.components.kit.LocalHints
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.PhrasePart
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.PillTitle
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.components.kit.TableColumn
import com.schwarckstudio.lionfitness.ui.components.kit.TimelineEntry
import com.schwarckstudio.lionfitness.ui.components.kit.ToggleOption
import com.schwarckstudio.lionfitness.ui.components.kit.swipeTabs
import com.schwarckstudio.lionfitness.ui.components.muscles.RankMedal
import com.schwarckstudio.lionfitness.ui.components.navigation.QuickAction
import com.schwarckstudio.lionfitness.ui.components.navigation.QuickActionButton
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineStrip
import com.schwarckstudio.lionfitness.ui.screens.body.label
import com.schwarckstudio.lionfitness.ui.theme.LionGradients
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.toHsv
import com.schwarckstudio.lionfitness.util.AppLanguage
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.weekDayLetter
import com.schwarckstudio.lionfitness.util.weekDayName
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.delay

/** Los grupos del catálogo. Una pieza nueva del kit se apunta aquí, con una muestra que se pueda tocar. */
internal enum class CatalogGroup(private val es: String, private val en: String, val icon: ImageVector, val pieces: List<CatalogPiece>) {
    Buttons("Botones", "Buttons", UiIcons.Target, buttonPieces),
    Choose("Elegir", "Choosing", UiIcons.Check, choicePieces),
    Fields("Campos", "Fields", UiIcons.Edit, fieldPieces),
    Notices("Avisos", "Notices", UiIcons.Bell, noticePieces),
    Data("Datos", "Data", UiIcons.Trend, dataPieces),
    Lists("Tarjetas y listas", "Cards and lists", UiIcons.Layers, listPieces),
    Overlays("Hojas y menús", "Sheets and menus", UiIcons.Note, overlayPieces),
    Motion("Movimiento", "Motion", UiIcons.Sparkle, motionPieces);

    val title: String get() = inLanguage(es, en)
}

private fun option(number: Int) = "${AdminTexts.option} $number"

@Composable
private fun Line(content: @Composable RowScope.() -> Unit) =
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(LionSpace.x8), Alignment.CenterVertically, content)

@Composable
private fun Wrap(content: @Composable () -> Unit) =
    FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) { content() }

private val buttonPieces = listOf(
    CatalogPiece("LionButton", "La acción de una pantalla o de una tarjeta.", "The action of a screen or a card.") {
        LionButtonStyle.entries.filter { it != LionButtonStyle.OnHero }.chunked(2).forEach { row ->
            Line {
                row.forEach { LionButton(it.name, {}, Modifier.weight(1f), it, icon = UiIcons.Plus) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Line { LionButtonSize.entries.forEach { LionButton(it.name, {}, size = it) } }
        var loading by remember { mutableStateOf(false) }
        LaunchedEffect(loading) { if (loading) { delay(1_500); loading = false } }
        LionButton(inLanguage("Guardar", "Save"), { loading = true }, Modifier.fillMaxWidth(), loading = loading)
        LionButton(inLanguage("Desactivado", "Disabled"), {}, Modifier.fillMaxWidth(), enabled = false)
    },
    CatalogPiece("LionSplitButton", "Un botón con otro al lado que abre las demás formas de hacerlo.", "A button with another next to it that opens the other ways to do it.") {
        var how by remember { mutableIntStateOf(0) }
        val ways = listOf(inLanguage("Empezar", "Start"), inLanguage("Empezar vacío", "Start empty"), inLanguage("Repetir el último", "Repeat the last one"))
        listOf(LionButtonStyle.Primary to true, LionButtonStyle.Secondary to false, LionButtonStyle.Outline to false).forEach { (style, fill) ->
            LionSplitButton(
                ways[how], {}, inLanguage("Otras formas de empezar", "Other ways to start"), icon = UiIcons.Play, style = style,
                size = if (fill) LionButtonSize.Large else LionButtonSize.Medium, fill = fill
            ) { close -> ways.forEachIndexed { index, it -> LionDropdownMenuItem(it, { how = index; close() }, selected = index == how) } }
        }
    },
    CatalogPiece("LionButtonGroup", "Varios botones pegados: con contador, con flecha o solo con íconos.", "Several joined buttons: with a count, an arrow or only icons.") {
        var liked by remember { mutableStateOf(true) }
        var page by remember { mutableIntStateOf(1) }
        Wrap {
            LionButtonGroup(
                listOf(GroupPiece({ liked = !liked }, inLanguage("Me gusta", "Like"), if (liked) UiIcons.HeartFilled else UiIcons.Heart, if (liked) "43" else "42", active = liked))
            )
            LionButtonGroup(
                listOf(
                    GroupPiece({}, icon = UiIcons.Copy, description = AdminTexts.copy), GroupPiece({}, icon = UiIcons.Share, description = AdminTexts.share),
                    GroupPiece({}, icon = UiIcons.More, description = AdminTexts.option)
                )
            )
        }
        LionButtonGroup(
            listOf(
                GroupPiece({ page-- }, inLanguage("Anterior", "Previous"), UiIcons.Back, enabled = page > 1),
                GroupPiece({ page++ }, inLanguage("Siguiente", "Next"), UiIcons.ChevronRight, "$page/9", iconLast = true, enabled = page < 9)
            ), size = LionButtonSize.Large, fill = true
        )
        Wrap {
            listOf(LionButtonStyle.Primary, LionButtonStyle.Outline, LionButtonStyle.Danger).forEach { style ->
                LionButtonGroup(
                    listOf(GroupPiece({}, style.name), GroupPiece({}, icon = UiIcons.Plus, description = AdminTexts.option)), style = style, size = LionButtonSize.Small
                )
            }
        }
    },
    CatalogPiece(
        "LionToggleButton · LionToggleGroup", "Se quedan pulsados: uno solo, uno de varios o varios a la vez.", "They stay pressed: a single one, one of many, or several at once."
    ) {
        var favourite by remember { mutableStateOf(false) }
        var side by remember { mutableStateOf(setOf(0)) }
        var days by remember { mutableStateOf(setOf(0, 2, 4)) }
        var loose by remember { mutableStateOf(setOf(1)) }
        Wrap {
            LionToggleButton(favourite, { favourite = it }, text = inLanguage("Favorito", "Favourite"), icon = if (favourite) UiIcons.HeartFilled else UiIcons.Heart)
            LionToggleGroup(listOf(ToggleOption("kg"), ToggleOption("lb")), side, { side = it })
        }
        LionToggleGroup(
            List(7) { ToggleOption(weekDayLetter(it), description = weekDayName(it)) }, days, { days = it }, Modifier.fillMaxWidth(), multiple = true, fill = true
        )
        LionToggleGroup(List(3) { ToggleOption(option(it + 1)) }, loose, { loose = it }, multiple = true, size = LionButtonSize.Small, apart = true)
    },
    CatalogPiece("LionToolbar", "Herramientas juntas en su píldora, en grupos separados por una línea.", "Tools together in their pill, in groups split by a line.") {
        var tools by remember { mutableStateOf(setOf(1)) }
        Box(Modifier.fillMaxWidth(), Alignment.Center) {
            LionToolbar {
                LionToggleGroup(
                    listOf(
                        ToggleOption(icon = UiIcons.Timer, description = inLanguage("Descanso", "Rest")), ToggleOption(icon = UiIcons.Note, description = inLanguage("Notas", "Notes")),
                        ToggleOption(icon = UiIcons.Camera, description = inLanguage("Foto", "Photo"))
                    ), tools, { tools = it }, multiple = true
                )
                LionToolbarDivider()
                LionIconButton(UiIcons.Undo, AdminTexts.reset, { tools = setOf(1) })
                LionIconButton(UiIcons.Trash, inLanguage("Quitar todo", "Remove all"), { tools = emptySet() }, tint = LionTheme.colors.NegativeText)
            }
        }
    },
    CatalogPiece(
        "LionActionButton · LionActionMenu", "El botón redondo que reúne varias acciones, cada una con su ícono y su explicación.",
        "The round button that gathers several actions, each with its icon and a line about it."
    ) {
        val toasts = LocalToasts.current
        Box(Modifier.fillMaxWidth(), Alignment.CenterEnd) {
            LionActionButton(sampleActions { toasts.show(it, LionTone.Success) }, inLanguage("Agregar", "Add"), title = inLanguage("Agregar", "Add"))
        }
    },
    CatalogPiece(
        "LionActionDock", "Lo que se hace con lo que hay en pantalla, donde va la isla: volver, lo principal y lo que toque.",
        "What to do with what is on screen, where the island goes: back, the main thing, and the rest.", bare = true
    ) {
        var ready by remember { mutableStateOf(false) }
        LionActionDock(
            if (ready) inLanguage("Guardar rutina", "Save routine") else inLanguage("Elige ejercicios", "Choose exercises"), { ready = !ready },
            subtitle = if (ready) inLanguage("4 ejercicios · 52 min", "4 exercises · 52 min") else inLanguage("Todavía no hay ninguno", "None yet"),
            icon = if (ready) UiIcons.Check else null, color = if (ready) LionTheme.colors.Primary else null,
            start = DockAction(UiIcons.Back, inLanguage("Volver", "Back")) { ready = false },
            end = DockAction(UiIcons.Trash, inLanguage("Quitar todo", "Remove all"), danger = true, enabled = ready) { ready = false }
        )
    },
    CatalogPiece("LionIconButton", "Un botón que solo lleva un ícono.", "A button with only an icon.") {
        Wrap {
            LionButtonSize.entries.forEach { LionIconButton(UiIcons.Edit, it.name, {}, size = it.height) }
            LionIconButton(UiIcons.Play, "Primary", {}, background = LionTheme.colors.Primary, tint = LionTheme.colors.OnPrimary)
            LionIconButton(UiIcons.Trash, "Danger", {}, tint = LionTheme.colors.NegativeText)
            LionIconButton(UiIcons.Bell, "Disabled", {}, enabled = false)
        }
    },
    CatalogPiece("QuickActionButton", "El botón de agregar que va encima de la isla. Mide lo que ella.", "The add button above the island. It is as tall as it.") {
        Line {
            QuickActionButton(QuickAction(inLanguage("Rutina", "Routine"), UiIcons.Plus) {})
            QuickActionButton(QuickAction(inLanguage("Rutina", "Routine"), UiIcons.Plus) {}, round = true)
        }
    },
    CatalogPiece("LionSlideToConfirm · LionHoldToConfirm", "Para lo que no se puede deshacer: deslizar, o mantener pulsado.", "For what cannot be undone: slide, or press and hold.") {
        SlideSample()
    }
)

@Composable
private fun sampleActions(onDone: (String) -> Unit): List<LionAction> {
    val colors = LionTheme.colors
    return listOf(
        LionAction(inLanguage("Rutina", "Routine"), UiIcons.Barbell, inLanguage("Tus ejercicios, en orden", "Your exercises, in order")) {
            onDone(inLanguage("Rutina creada", "Routine created"))
        },
        LionAction(inLanguage("Medida", "Measurement"), UiIcons.Ruler, inLanguage("Peso, cintura, brazo…", "Weight, waist, arm…"), colors.TealText) {
            onDone(inLanguage("Medida guardada", "Measurement saved"))
        },
        LionAction(inLanguage("Foto", "Photo"), UiIcons.Camera, inLanguage("Para comparar después", "To compare later"), colors.PurpleText) {
            onDone(inLanguage("Foto guardada", "Photo saved"))
        },
        LionAction(inLanguage("Borrar todo", "Delete all"), UiIcons.Trash, color = colors.NegativeText, enabled = false) {}
    )
}

private val choicePieces = listOf(
    CatalogPiece("LionTabs", "Una vista u otra de lo mismo.", "One view or another of the same thing.") {
        var plain by remember { mutableIntStateOf(0) }
        var coloured by remember { mutableIntStateOf(1) }
        LionTabs(List(3) { option(it + 1) }, plain, { plain = it })
        LionTabs(List(2) { option(it + 1) }, coloured, { coloured = it }, gradient = LionGradients.Aqua)
    },
    CatalogPiece("swipeTabs", "Deslizar lo de abajo cambia de pestaña.", "Swiping what is below changes the tab.") {
        var at by remember { mutableIntStateOf(0) }
        LionTabs(List(3) { option(it + 1) }, at, { at = it })
        LionCard(Modifier.fillMaxWidth().swipeTabs(3, at) { at = it }) {
            Text(option(at + 1), style = LionType.title, color = LionTheme.colors.TextPrimary)
            Text(inLanguage("Desliza aquí de lado", "Swipe sideways here"), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
    },
    CatalogPiece("LionChip", "Filtros que se ponen y se quitan.", "Filters you put on and take off.") {
        var chosen by remember { mutableStateOf(setOf(0)) }
        Wrap {
            MuscleGroup.entries.take(6).forEachIndexed { index, it ->
                LionChip(it.label, index in chosen, { chosen = toggled(chosen, index, multiple = true, required = false) })
            }
        }
    },
    CatalogPiece(
        "LionCheckbox · LionCheckGroup", "Varias a la vez. La de arriba las marca todas y se queda a medias si faltan.",
        "Several at once. The one on top checks them all and stays halfway if some are missing."
    ) {
        var chosen by remember { mutableStateOf(setOf(0, 2)) }
        LionCheckGroup(
            listOf(inLanguage("Mancuernas", "Dumbbells"), inLanguage("Barra", "Barbell"), inLanguage("Poleas", "Cables")), chosen, { chosen = it },
            all = inLanguage("Todo el equipo", "All equipment")
        )
    },
    CatalogPiece("LionCheckRow", "Una sola casilla, con su explicación o con lo que falta.", "A single checkbox, with a note or with what is missing.") {
        var warm by remember { mutableStateOf(true) }
        var terms by remember { mutableStateOf(emptySet<Int>()) }
        LionCheckRow(inLanguage("Contar el calentamiento", "Count warm-up sets"), warm, { warm = it }, subtitle = inLanguage("En el volumen de la semana", "In this week's volume"))
        LionCheckRow(inLanguage("Desactivada", "Disabled"), true, {}, enabled = false)
        Hairline()
        LionCheckGroup(
            listOf(inLanguage("Elige al menos una", "Choose at least one")), terms, { terms = it }, error = if (terms.isEmpty()) inLanguage("Falta marcarla", "It has to be checked") else null
        )
    },
    CatalogPiece("LionRadio · LionRadioGroup", "Una de pocas, todas a la vista.", "One of a few, all in sight.") {
        var level by remember { mutableStateOf<Int?>(1) }
        LionRadioGroup(listOf(inLanguage("Principiante", "Beginner"), inLanguage("Intermedio", "Intermediate"), inLanguage("Avanzado", "Advanced")), level, { level = it })
    },
    CatalogPiece("LionSwitchRow", "Encender o apagar algo, y pasa al momento.", "Turn something on or off, right away.") {
        var on by remember { mutableStateOf(true) }
        LionSwitchRow(inLanguage("Avisar del descanso", "Rest alerts"), on, { on = it }, icon = UiIcons.Bell, subtitle = inLanguage("Con sonido y vibración", "With sound and vibration"))
        LionSwitchRow(inLanguage("Desactivado", "Disabled"), false, {}, enabled = false)
    },
    CatalogPiece("LionSlider", "Un valor dentro de un recorrido, con un toque en cada paso.", "A value along a track, with a tick on each step.") {
        var value by remember { mutableIntStateOf(90) }
        Text(clockText(value.toLong()), style = LionType.number, color = LionTheme.colors.TextPrimary)
        LionSlider(value, { value = it }, 15..300, inLanguage("Descanso", "Rest"), step = 15, valueText = clockText(value.toLong()))
    },
    CatalogPiece("LionRangeSlider", "Desde dónde hasta dónde, con dos agarres que no se cruzan.", "From where to where, with two handles that never cross.") {
        var reps by remember { mutableStateOf(8..12) }
        Text("${reps.first} – ${reps.last} reps", style = LionType.number, color = LionTheme.colors.TextPrimary)
        LionRangeSlider(reps, { reps = it }, 1..20, inLanguage("Repeticiones", "Reps"))
    },
    CatalogPiece("LionStepper", "Un número que se sube y se baja. Dejando el dedo puesto, corre.", "A number that goes up and down. Hold your finger and it runs.") {
        var sets by remember { mutableIntStateOf(4) }
        var weight by remember { mutableIntStateOf(60) }
        Wrap {
            LionStepper(sets, { sets = it }, 1..12, inLanguage("Series", "Sets"))
            LionStepper(weight, { weight = it }, 0..300, inLanguage("Peso", "Weight"), step = 5, unit = "kg")
        }
    },
    CatalogPiece("LionCalendar", "Un día del mes. Los que tienen punto ya tienen algo.", "A day of the month. The ones with a dot already have something.") {
        val today = remember { LocalDate.now() }
        var day by remember { mutableStateOf<LocalDate?>(today) }
        val trained = remember { (1L..40L).filter { it % 3 == 1L }.map { today.minusDays(it) }.toSet() }
        LionCalendar(day, { day = it }, today, marked = trained, to = today)
    },
    CatalogPiece("LionTimeWheel · LionWheel", "La hora, girando. De 12 o de 24 horas, como el teléfono.", "The time, by spinning. In 12 or 24 hours, like the phone.") {
        var time by remember { mutableStateOf(LocalTime.of(18, 30)) }
        LionTimeWheel(time, { time = it })
    },
    CatalogPiece("LionPhrase", "Un formulario que se lee como una frase: lo subrayado se cambia.", "A form that reads like a sentence: what is underlined can be changed.") {
        var days by remember { mutableIntStateOf(2) }
        var length by remember { mutableIntStateOf(1) }
        var goal by remember { mutableIntStateOf(0) }
        val goals = listOf(inLanguage("ganar fuerza", "get stronger"), inLanguage("ganar músculo", "build muscle"), inLanguage("mantenerme", "stay in shape"))
        LionPhrase(
            listOf(
                PhrasePart.Words(inLanguage("Quiero", "I want to")), PhrasePart.Choice(goals, goal, inLanguage("Objetivo", "Goal")) { goal = it },
                PhrasePart.Words(inLanguage("entrenando", "training")),
                PhrasePart.Choice(List(5) { inLanguage("${it + 2} días", "${it + 2} days") }, days, inLanguage("Días", "Days")) { days = it },
                PhrasePart.Words(inLanguage("a la semana,", "a week,")),
                PhrasePart.Choice(listOf("30 min", "45 min", "60 min", "90 min"), length, inLanguage("Duración", "Length")) { length = it },
                PhrasePart.Words(inLanguage("cada vez.", "each time."))
            )
        )
    },
    CatalogPiece("LionColorPicker", "Un color, arrastrando un punto.", "A colour, by dragging a dot.") {
        val first = LionTheme.colors.Primary
        var color by remember { mutableStateOf(first.toHsv()) }
        LionColorPicker(color, { color = it })
    }
)

private val fieldPieces = listOf(
    CatalogPiece("LionTextField", "Lo que se escribe, con su unidad, su ayuda y su error.", "What you type, with its unit, its help and its error.") {
        var weight by remember { mutableStateOf("72,5") }
        var name by remember { mutableStateOf("") }
        LionTextField(weight, { weight = it }, label = inLanguage("Peso", "Weight"), suffix = "kg", icon = UiIcons.Weight, help = AdminTexts.sampleText)
        LionTextField(
            name, { name = it }, label = inLanguage("Nombre", "Name"), placeholder = inLanguage("Empuje A", "Push A"),
            error = if (name.isBlank()) inLanguage("Hace falta un nombre", "It needs a name") else null
        )
        LionTextField("", {}, placeholder = inLanguage("Desactivado", "Disabled"), enabled = false)
    },
    CatalogPiece("LionComboField", "Va ofreciendo lo que hay según se escribe.", "Offers what there is as you type.") {
        var muscle by remember { mutableStateOf("") }
        LionComboField(
            muscle, { muscle = it }, Muscle.entries.map { it.label }, label = inLanguage("Músculo", "Muscle"), placeholder = inLanguage("Escribe «ceps»", "Type “ceps”"), icon = UiIcons.Search
        )
    },
    CatalogPiece("LionPickerField", "Un campo que se elige de una lista.", "A field chosen from a list.") {
        var open by remember { mutableStateOf(false) }
        var chosen by remember { mutableStateOf<Int?>(null) }
        Box {
            LionPickerField(inLanguage("Nivel", "Level"), chosen?.let { option(it + 1) }, inLanguage("Elegir", "Choose"), { open = true })
            LionDropDownMenu(open, { open = false }) { repeat(3) { LionDropdownMenuItem(option(it + 1), { chosen = it; open = false }, selected = it == chosen) } }
        }
    }
)

private val noticePieces = listOf(
    CatalogPiece("LionToast", "Flota unos segundos y se va, o se arrastra fuera. Puede traer un botón.", "Floats for a few seconds and leaves, or gets dragged away. It can carry a button.") {
        ToastButtons()
    },
    CatalogPiece("LionAlert", "Se queda junto a lo que explica.", "Stays next to what it explains.") {
        var hidden by remember { mutableStateOf(false) }
        if (hidden) LionButton(AdminTexts.again, { hidden = false }, style = LionButtonStyle.Secondary, size = LionButtonSize.Medium)
        else LionAlert(
            inLanguage("Tienes un entreno a medias", "You have an unfinished workout"), text = inLanguage("Empuje A, de hace 20 minutos.", "Push A, from 20 minutes ago."),
            tone = LionTone.Accent, action = inLanguage("Seguir", "Continue"), onAction = { hidden = true }, onDismiss = { hidden = true },
            dismissDescription = inLanguage("Quitar", "Dismiss")
        )
        LionAlert(inLanguage("Copia de seguridad hecha", "Backup done"), tone = LionTone.Success)
        LionAlert(inLanguage("Llevas 9 días sin descansar", "9 days without a rest"), text = inLanguage("Un día libre también cuenta.", "A day off counts too."), tone = LionTone.Warning)
        LionAlert(inLanguage("No se pudo leer el archivo", "The file could not be read"), tone = LionTone.Danger)
        LionAlert(inLanguage("Las series al fallo cuentan igual", "Sets to failure count the same"))
    },
    CatalogPiece("LionBadge", "Lo que está sin ver, en la esquina de otra pieza.", "What is unseen, on the corner of another piece.") {
        var count by remember { mutableIntStateOf(3) }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x24)) {
            LionBadge(if (count > 0) "$count" else null) { LionIconButton(UiIcons.Bell, AdminTexts.option, { count = (count + 1) % 5 }) }
            LionBadge(null, dot = count > 0) { LionIconButton(UiIcons.News, AdminTexts.option, { count = if (count > 0) 0 else 3 }) }
            LionBadge("12", color = LionTheme.colors.SuccessFill) { IconCircle(UiIcons.Trophy, color = LionTheme.colors.GoldText, size = LionSize.Tile) }
        }
    },
    CatalogPiece("LionTooltip · LionPopover", "Una explicación o unos mandos en un globo, junto al botón.", "An explanation or some controls in a bubble, next to the button.") {
        var open by remember { mutableStateOf(false) }
        var warm by remember { mutableStateOf(true) }
        Wrap {
            LionTooltip(inLanguage("Las repeticiones que te quedaban antes de fallar.", "The reps you had left before failing."), title = "RIR") { show ->
                LionButton(inLanguage("¿Qué es RIR?", "What is RIR?"), show, style = LionButtonStyle.Secondary, size = LionButtonSize.Medium, icon = UiIcons.Info)
            }
            Box {
                LionButton(inLanguage("Filtros", "Filters"), { open = true }, style = LionButtonStyle.Secondary, size = LionButtonSize.Medium, icon = UiIcons.Filter)
                LionPopover(open, { open = false }) { LionCheckRow(inLanguage("Con calentamiento", "With warm-up"), warm, { warm = it }) }
            }
        }
    },
    CatalogPiece("LionHint", "Enseña algo nuevo una sola vez. Aquí sale siempre, para verlo.", "Teaches something new just once. Here it always shows, so you can see it.") {
        CompositionLocalProvider(LocalHints provides Hints(emptySet()) {}) { LionHint("catalog", AdminTexts.sample, AdminTexts.sampleText) }
    },
    CatalogPiece("LionHeld", "Lo que se mantiene pulsado se levanta, con una barra de lo que se le puede hacer.", "What you hold lifts up, with a bar of what you can do to it.") { HeldSample() },
    CatalogPiece("LionSkeleton", "El hueco de lo que está cargando, con la forma de lo que va a salir.", "The space of what is loading, shaped like what is coming.") {
        repeat(2) { LionSkeletonRow() }
        LionSkeleton(Modifier.fillMaxWidth().height(LionSpace.x40 * 2), LionShapes.Cell)
    },
    CatalogPiece("LionSpinner", "Una espera corta y sin forma.", "A short wait with no shape.") {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x16), verticalAlignment = Alignment.CenterVertically) {
            LionSpinner()
            LionSpinner(size = LionSize.Loader)
        }
    },
    CatalogPiece("LionEmpty", "Lo que se ve cuando todavía no hay nada.", "What you see when there is nothing yet.") {
        LionEmpty(UiIcons.Barbell, inLanguage("Todavía no hay entrenos", "No workouts yet"), AdminTexts.sampleText) { LionButton(inLanguage("Empezar", "Start"), {}, icon = UiIcons.Play) }
    },
    CatalogPiece("LionTag", "Una etiqueta de color dentro de otra pieza.", "A coloured label inside another piece.") {
        val colors = LionTheme.colors
        Wrap {
            listOf(colors.TextSecondary, colors.PositiveText, colors.NegativeText, colors.WarningText, colors.InfoText, colors.TealText, colors.PurpleText)
                .forEach { LionTag(AdminTexts.option, color = it, icon = UiIcons.Flame) }
        }
    }
)

@Composable
private fun ToastButtons() {
    val toasts = LocalToasts.current
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        LionButton(AdminTexts.showToast, { toasts.show(inLanguage("Entreno guardado", "Workout saved"), LionTone.Success) }, Modifier.fillMaxWidth())
        Wrap {
            LionButton(inLanguage("Con botón", "With a button"), {
                toasts.show(LionToast(inLanguage("Serie borrada", "Set deleted"), icon = UiIcons.Trash, action = inLanguage("Deshacer", "Undo")) {
                    toasts.show(inLanguage("Serie recuperada", "Set restored"), LionTone.Success)
                })
            }, style = LionButtonStyle.Secondary, size = LionButtonSize.Medium)
            LionButton(inLanguage("Atención", "Warning"), { toasts.show(inLanguage("Queda poca batería", "Battery is low"), LionTone.Warning) }, style = LionButtonStyle.Secondary, size = LionButtonSize.Medium)
            LionButton("Error", { toasts.show(inLanguage("Sin conexión", "No connection"), LionTone.Danger) }, style = LionButtonStyle.Secondary, size = LionButtonSize.Medium)
        }
    }
}

/** Lo de la página «Avisos y esperas», para verlo cambiar. */
@Composable
internal fun NoticeSample() = Preview {
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        ToastButtons()
        LionAlert(inLanguage("Llevas 9 días sin descansar", "9 days without a rest"), text = inLanguage("Un día libre también cuenta.", "A day off counts too."), tone = LionTone.Warning)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x24)) {
            LionBadge("3") { LionIconButton(UiIcons.Bell, AdminTexts.option, {}) }
            LionBadge(null, dot = true) { LionIconButton(UiIcons.News, AdminTexts.option, {}) }
            LionTooltip(AdminTexts.sampleText) { LionIconButton(UiIcons.Info, AdminTexts.option, it) }
        }
        LionSkeletonRow()
    }
}

/** Lo de la página «Fechas y datos», para verlo cambiar. */
@Composable
internal fun DataSample() = Preview {
    listOf("LionCalendar", "LionTimeWheel · LionWheel").forEach { name ->
        val piece = choicePieces.first { it.name == name }
        LionCard(Modifier.fillMaxWidth()) { piece.sample(this) }
    }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x18)) {
        DonutSample()
        TimelineSample()
        DotsSample()
    }
}

@Composable
private fun DonutSample() {
    val colors = LionTheme.colors
    LionDonut(
        listOf(
            DonutPart(inLanguage("Pecho", "Chest"), 14.0, colors.AccentText, "14"), DonutPart(inLanguage("Espalda", "Back"), 18.0, colors.InfoText, "18"),
            DonutPart(inLanguage("Piernas", "Legs"), 12.0, colors.PurpleText, "12"), DonutPart(inLanguage("Hombros", "Shoulders"), 6.0, colors.WarningText, "6")
        ), "50", inLanguage("series", "sets")
    )
}

@Composable
private fun TimelineSample() = LionTimeline(
    listOf(
        TimelineEntry(inLanguage("Empezaste", "You started"), inLanguage("3 mar", "Mar 3"), value = "60 kg"),
        TimelineEntry(inLanguage("Primer récord", "First record"), inLanguage("18 may", "May 18"), inLanguage("5 repeticiones", "5 reps"), "72,5 kg", color = LionTheme.colors.GoldText),
        TimelineEntry(inLanguage("Meta", "Goal"), inLanguage("sin fecha", "no date"), value = "80 kg", done = false)
    )
)

/** La misma con dibujos en vez de puntos. */
@Composable
private fun MarkedTimelineSample() {
    val colors = LionTheme.colors
    LionTimeline(
        listOf(
            TimelineEntry(inLanguage("Tu racha más larga", "Your longest streak"), inLanguage("ahora", "now"), inLanguage("12 semanas", "12 weeks"), mark = { IconCircle(UiIcons.Flame, color = colors.OnDark, size = LionSize.Large, background = colors.RoutineLegs) }),
            TimelineEntry(inLanguage("Tu primer entreno", "Your first workout"), inLanguage("3 mar", "Mar 3"), "45 min", mark = { IconCircle(UiIcons.Barbell, color = colors.OnDark, size = LionSize.Large, background = colors.RoutinePush) })
        )
    )
}

@Composable
private fun DotsSample() {
    var page by remember { mutableIntStateOf(1) }
    Line {
        LionIconButton(UiIcons.Back, inLanguage("Anterior", "Previous"), { page-- }, enabled = page > 0)
        Box(Modifier.weight(1f), Alignment.Center) { LionPageDots(5, page) }
        LionIconButton(UiIcons.ChevronRight, inLanguage("Siguiente", "Next"), { page++ }, enabled = page < 4)
    }
}

@Composable
private fun HeldSample() {
    var at by remember { mutableStateOf<Rect?>(null) }
    var isHeld by remember { mutableStateOf(false) }
    @Composable
    fun Sample() = LionPill(false, { isHeld = true }, onHold = { isHeld = true }, header = { PillTitle(inLanguage("Mantenme pulsada", "Hold me"), Modifier.padding(start = LionSpace.x10)) }) {}
    Box(Modifier.fillMaxWidth().onGloballyPositioned { at = it.boundsInWindow() }) { Sample() }
    at?.takeIf { isHeld }?.let { place ->
        LionHeld(place, { isHeld = false }, toolbar = {
            LionIconButton(UiIcons.Edit, inLanguage("Editar", "Edit"), { isHeld = false }, background = Color.Transparent)
            LionToolbarDivider()
            LionIconButton(UiIcons.Trash, inLanguage("Borrar", "Delete"), { isHeld = false }, background = Color.Transparent, tint = LionTheme.colors.NegativeText)
        }) { Sample() }
    }
}

private class Lift(val name: String, val weight: Double, val sets: Int)

private val dataPieces = listOf(
    CatalogPiece("LionDonut", "Un total repartido. Al tocar una parte, el centro dice cuál es.", "A total split into parts. Tap one and the centre says which it is.") { DonutSample() },
    CatalogPiece("LionTable", "Datos en columnas. El título ordena, y otro toque le da la vuelta.", "Data in columns. The title sorts, and another tap turns it around.") {
        val lifts = remember {
            listOf(
                Lift(inLanguage("Sentadilla", "Squat"), 110.0, 5), Lift(inLanguage("Press de banca", "Bench press"), 72.5, 4), Lift(inLanguage("Peso muerto", "Deadlift"), 130.0, 3),
                Lift(inLanguage("Remo", "Row"), 65.0, 4)
            )
        }
        val columns = remember {
            listOf<TableColumn<Lift>>(
                TableColumn(inLanguage("Ejercicio", "Exercise"), 2f, order = compareBy { it.name }) { it.name },
                TableColumn("kg", numeric = true, order = compareBy { it.weight }) { it.weight.toLocalText(AppLanguage.locale) },
                TableColumn(inLanguage("Series", "Sets"), numeric = true, order = compareBy { it.sets }) { "${it.sets}" }
            )
        }
        LionTable(columns, lifts, initial = TableSort(1, descending = true), striped = true)
    },
    CatalogPiece("LionTimeline", "Lo que fue pasando, y lo que falta.", "What has happened, and what is left.") {
        TimelineSample()
        MarkedTimelineSample()
    },
    CatalogPiece("LionMeter", "Cuánto va de algo que tiene un tope. La raya es la meta.", "How much of something with a limit. The line is the goal.") {
        LionMeter(inLanguage("Pecho", "Chest"), 0.7f, inLanguage("14 de 20 series", "14 of 20 sets"), mark = 0.6f)
        LionMeter(inLanguage("Piernas", "Legs"), 0.35f, inLanguage("7 de 20 series", "7 of 20 sets"), color = LionTheme.colors.WarningText, mark = 0.6f)
    },
    CatalogPiece("LionBarChart", "Una cifra por semana. Se toca una barra para leerla.", "A figure per week. Tap a bar to read it.") {
        var chosen by remember { mutableStateOf<Int?>(null) }
        LionBarChart(listOf(8.0, 12.0, 0.0, 15.0, 11.0, 18.0), List(6) { "${it + 1}" }, chosen, { chosen = it }, AdminTexts.sample)
    },
    CatalogPiece("LionLineChart", "Cómo cambia algo con el tiempo.", "How something changes over time.") {
        var chosen by remember { mutableStateOf<Int?>(null) }
        LionLineChart(listOf(60.0, 62.5, 62.5, 67.5, 70.0, 72.5), "1", "6", chosen, { chosen = it }, AdminTexts.sample, { "$it" })
    },
    CatalogPiece("LionRadar", "Varias cifras de lo mismo alrededor de un centro; de puntos, otra para comparar.", "Several figures of a kind around a centre; dotted, another to compare.") {
        LionRadar(BodyZone.entries.map { it.label }, listOf(0.9f, 1f, 0.55f, 0.7f, 0.35f, 0.8f), AdminTexts.sample, before = listOf(0.7f, 0.75f, 0.6f, 0.5f, 0.4f, 0.5f))
    },
    CatalogPiece("MoodPicker", "Cómo te fue, con una cara. Con otros nombres, cómo se ve un músculo.", "How it went, with a face. With other names, how a muscle looks.") {
        var mood by remember { mutableStateOf<Int?>(4) }
        MoodPicker(mood, { mood = it })
    },
    CatalogPiece("TipCard", "Un consejo: qué, por qué y la fuente. Con un botón, si se puede hacer algo.", "A tip: what, why and the source. With a button, if something can be done.") {
        TipCard(UiIcons.Target, LionTheme.colors.InfoText, AdminTexts.sample, AdminTexts.sampleText, Study.Volume, action = AdminTexts.preview)
    },
    CatalogPiece("LionSparkline · LionMiniBars", "Las mismas, en pequeño, para una casilla.", "The same, small, for a tile.") {
        Line {
            LionSparkline(listOf(60.0, 62.5, 61.0, 67.5, 70.0, 72.5), AdminTexts.sample, Modifier.weight(1f).height(LionSpace.x40))
            LionMiniBars(listOf(3.0, 4.0, 0.0, 5.0, 2.0, 4.0), AdminTexts.sample, Modifier.weight(1f).height(LionSpace.x40))
        }
    },
    CatalogPiece("LionArea · LionBlocks", "Las de un widget: hacia dónde va algo y cuánto se hizo cada vez. Se dibujan solas al aparecer.", "The ones in a widget: where something is heading and how much was done each time. They draw themselves on arrival.") {
        LionArea(listOf(60.0, 61.0, 62.5, 62.5, 66.0, 70.0, 72.5), AdminTexts.sample, Modifier.fillMaxWidth().height(LionSpace.x40 * 2))
        LionBlocks(listOf(8.0, 12.0, 9.0, 15.0, 11.0, 13.0), AdminTexts.sample, Modifier.fillMaxWidth().height(LionSpace.x40 * 2), List(6) { "${it + 1}" })
    },
    CatalogPiece("LionProgressBar · LionSegments · LionRing", "Cuánto falta: en línea, por tramos o en círculo.", "How much is left: a line, in stretches or a circle.") {
        LionProgressBar(0.6f)
        LionSegments(listOf(1f, 1f, 0.5f, 0f))
        LionRing(0.75f) { Text("75", style = LionType.number, color = LionTheme.colors.TextPrimary) }
    },
    CatalogPiece("LionPageDots", "Por qué página se va.", "Which page you are on.") { DotsSample() },
    CatalogPiece("BodyMedal · ExerciseMark", "Una rutina, por lo que trabaja y con su color; un ejercicio, por su figura.", "A routine, by what it trains and in its colour; an exercise, by its figure.") {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            BodyMedal(bodyWork("chest", secondary = listOf("triceps")), RoutineKind.Push.color)
            BodyMedal(bodyWork("lats", secondary = listOf("biceps")), RoutineKind.Pull.color)
            BodyMedal(bodyWork("quads", secondary = listOf("glutes")), RoutineKind.Legs.color, resting = true)
            ExerciseMark("Press de banca", bodyWork("chest"), RoutineKind.Push.color, size = LionSize.Thumb)
            ExerciseMark("Sentadilla", bodyWork("quads"), RoutineKind.Legs.color, size = LionSize.Thumb)
        }
    },
    CatalogPiece("BodyPoster", "El cuerpo a tamaño de cartel, sobre un color vivo.", "The body at poster size, over a vivid colour.") {
        BodyPoster(bodyWork("chest", secondary = listOf("triceps", "delts")), 420.dp, Modifier.height(200.dp).clip(LionShapes.Card).background(RoutineKind.Push.color), focusY = 0.55f)
    },
    CatalogPiece("TouchPoster", "El mismo, que se toca: el músculo elegido se queda encendido y el cuerpo se da la vuelta.", "The same, but you can touch it: the muscle you pick stays lit and the body turns around.") { TouchPosterSample() },
    CatalogPiece("RoutineStrip", "Lo que encabeza una rutina abierta en una lista: su color, el cuerpo de cerca y su nombre.", "What heads an open routine in a list: its colour, the body up close and its name.") { RoutineStripSample() },
    CatalogPiece("BodyMap", "Los músculos y cuánto se entrenaron.", "The muscles and how much they were trained.") {
        BodyMap(sampleWork, Modifier.height(LionSpace.x40 * 6).align(Alignment.CenterHorizontally))
    },
    CatalogPiece("BodyAtlas", "El cuerpo que se toca: se acerca a lo elegido y apaga lo demás.", "The body you can touch: it moves closer to what you pick and dims the rest.") { AtlasSample() },
    CatalogPiece("MiniBody", "El mismo, para un día: media figura de frente y media de espaldas.", "The same, for a day: half a figure from the front and half from the back.") {
        Line { listOf(0, 1, 2).forEach { shift -> MiniBody({ ((it.ordinal + shift) % 5) / 4f }, Modifier.height(LionSpace.x40 * 2)) } }
    },
    CatalogPiece("LionGoalBar", "Una cifra frente a la zona en la que se quiere que esté.", "A figure against the zone you want it in.") {
        LionGoalBar(6.5f, 10f, 20f)
        LionGoalBar(14f, 10f, 20f)
        LionGoalBar(23f, 10f, 20f)
    },
    CatalogPiece("LionSplitBar", "Un total partido en dos. La marca señala la mitad cuando importa que vayan parejas.", "A total split in two. The mark shows the middle when both sides should match.") {
        LionSplitBar(0.8f)
        LionSplitBar(0.42f, middle = true)
    },
    CatalogPiece("RankMedal", "El rango de un músculo: un galón más por cada uno y, en León, la melena.", "A muscle's rank: one more stripe for each and, for Lion, the mane.") {
        Line { Rank.entries.forEach { RankMedal(it) } }
    }
)

@Composable
private fun AtlasSample() {
    var chosen by remember { mutableStateOf<MusclePart?>(null) }
    BodyAtlas(
        MusclePart.entries.associateWith { sampleWork.parts[it] ?: 0f }, setOfNotNull(chosen), { chosen = if (chosen == it) null else it }, chosen?.label ?: AdminTexts.sample,
        Modifier.fillMaxWidth()
    )
}

/** Un entreno de mentira: solo para ver el dibujo. */
private val sampleWork = BodyWork(
    Muscle.entries.associateWith { 1f }, MusclePart.entries.withIndex().associate { (index, part) -> part to (index % 5) / 4f }
)

private val listPieces = listOf(
    CatalogPiece("LionCard · LionCell · StatCell", "La superficie de casi todo, y las cifras que lleva dentro.", "The surface of almost everything, and the figures inside.", bare = true) { CardSample() },
    CatalogPiece("LionRow", "Una fila de ajustes o de una lista.", "A row of settings or of a list.") {
        LionRow(inLanguage("Recordatorios", "Reminders"), icon = UiIcons.Calendar, value = "3", onClick = {})
        Hairline()
        LionRow(inLanguage("Eliminar", "Delete"), icon = UiIcons.Trash, color = LionTheme.colors.NegativeText, onClick = {})
    },
    CatalogPiece("LionGroup · RowDivider", "Varias filas con su nombre en pequeño. La raya empieza donde el texto.", "Several rows under a small name. The line starts where the text does.", bare = true) {
        LionGroup(inLanguage("Tu gimnasio", "Your gym"), note = "2") {
            LionRow(inLanguage("Discos y barras", "Plates and bars"), icon = UiIcons.Plates, subtitle = inLanguage("Barra de 20", "20 bar"), onClick = {})
            RowDivider()
            LionRow(inLanguage("Papelera", "Trash"), icon = UiIcons.Trash, subtitle = inLanguage("Vacía", "Empty"), onClick = {})
        }
    },
    CatalogPiece("LionPill · PillHeader", "Una fila de lista en píldora. Al tocarla se abre y enseña lo suyo sin salir de ahí.", "A list row as a pill. Tapping it opens it and shows what it holds, without leaving.", bare = true) { PillSample() },
    CatalogPiece("LionAccordion", "Filas que se abren para enseñar lo suyo.", "Rows that open to show what they hold.") {
        LionAccordion(
            listOf(
                AccordionItem(inLanguage("Cómo se hace", "How to do it"), UiIcons.Info, inLanguage("4 pasos", "4 steps")) {
                    Text(AdminTexts.sampleText, style = LionType.body, color = LionTheme.colors.TextSecondary)
                },
                AccordionItem(inLanguage("Músculos", "Muscles"), UiIcons.User) { LionTag(Muscle.entries.first().label) },
                AccordionItem(inLanguage("Notas", "Notes"), UiIcons.Note) { Text(AdminTexts.sampleText, style = LionType.body, color = LionTheme.colors.TextSecondary) }
            ), initial = setOf(0)
        )
    },
    CatalogPiece("LionOrderRows", "Una lista que se ordena arrastrando del asa.", "A list you reorder by dragging the handle.") {
        var order by remember { mutableStateOf(listOf(1, 2, 3)) }
        LionOrderRows(order, { from, to -> order = order.toMutableList().apply { add(to, removeAt(from)) } }) { item, handle ->
            LionRow(option(item), icon = UiIcons.Barbell, trailing = handle)
        }
    },
    CatalogPiece("IconCircle · ProfilePhoto · ExerciseThumb", "El ícono, la persona o el ejercicio de una fila.", "The icon, the person or the exercise of a row.") {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12), verticalAlignment = Alignment.CenterVertically) {
            IconCircle(UiIcons.Flame, color = LionTheme.colors.WarningText)
            IconCircle(UiIcons.Trophy, color = LionTheme.colors.PositiveText, size = LionSize.Tile)
            ProfilePhoto("Leo", null, LionSize.Tile)
            ExerciseThumb(null, null, "chest")
        }
    },
    CatalogPiece("LionGradients", "Los fondos de color de las tarjetas grandes.", "The coloured backgrounds of the big cards.") {
        listOf(LionGradients.Aqua, LionGradients.Sprout, LionGradients.Ember).forEach {
            Box(Modifier.fillMaxWidth().height(LionSpace.x32 * 2).clip(LionShapes.Cell).background(it.diagonal).padding(horizontal = LionSpace.x16), Alignment.CenterStart) {
                Text(AdminTexts.sample, style = LionType.section, color = it.onTop)
            }
        }
    }
)

private val overlayPieces = listOf(
    CatalogPiece(
        "LionSheet · LionConfirmSheet · LionDropDownMenu", "La hoja que sube, la que pregunta y el menú que se despliega.", "The sheet that rises, the one that asks and the menu that unfolds."
    ) { SheetSample() },
    CatalogPiece("LionDialog", "Corta lo que se estaba haciendo: hay que contestar.", "Interrupts what was going on: it has to be answered.") {
        var open by rememberSaveable { mutableStateOf(false) }
        if (open) LionDialog({ open = false }) {
            LionConfirmContent(
                inLanguage("¿Seguir con el entreno?", "Continue the workout?"), inLanguage("Lleva 3 horas abierto y sin series nuevas.", "It has been open for 3 hours with no new sets."),
                inLanguage("Seguir", "Continue"), { open = false }, inLanguage("Terminarlo", "Finish it"), { open = false }, UiIcons.Timer, destructive = false
            )
        }
        LionButton(inLanguage("Abrir un diálogo", "Open a dialog"), { open = true }, Modifier.fillMaxWidth())
    },
    CatalogPiece("LionActionMenu", "Un menú que explica cada acción, también desde un botón normal.", "A menu that explains each action, also from a regular button.") {
        val toasts = LocalToasts.current
        var open by remember { mutableStateOf(false) }
        Box {
            LionButton(inLanguage("Abrir el menú de acciones", "Open the action menu"), { open = true }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, icon = UiIcons.Plus)
            LionActionMenu(open, { open = false }, sampleActions { toasts.show(it, LionTone.Success) })
        }
    }
)

private val motionPieces = listOf(
    CatalogPiece("FallingFigure", "Una cifra que cae como una pesa hasta su valor.", "A figure that drops like a weight to its value.") {
        var value by remember { mutableIntStateOf(3873) }
        FallingFigure(value.toDouble().localText(0), LionType.celebration, unit = "kg")
        LionButton(AdminTexts.again, { value = (1_000..20_000).random() }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, icon = UiIcons.Repeat)
    },
    CatalogPiece("LionSwap", "Lo viejo se va rápido y lo nuevo llega por partes.", "The old leaves fast and the new arrives in parts.") {
        var turn by remember { mutableIntStateOf(1) }
        LionSwap(turn) {
            Column {
                Text(option(it), Modifier.piece(blur = true), style = LionType.section, color = LionTheme.colors.TextPrimary)
                Text(AdminTexts.sampleText, Modifier.piece(1), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            }
        }
        LionButton(AdminTexts.again, { turn = turn % 9 + 1 }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, icon = UiIcons.Repeat)
    },
    CatalogPiece("LionConfetti", "Al terminar un entreno con récord.", "When a workout ends with a record.") {
        var party by rememberSaveable { mutableIntStateOf(0) }
        Box(Modifier.fillMaxWidth().height(LionSpace.x40 * 5).clip(LionShapes.Cell)) { if (party > 0) key(party) { LionConfetti(Modifier.fillMaxSize()) } }
        LionButton(AdminTexts.confetti, { party++ }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, icon = UiIcons.Sparkle)
    },
    CatalogPiece(
        "staggerIn · iconGesture · pressBounce", "Entrar uno detrás de otro, el gesto de cada ícono y el rebote al tocar.", "Coming in one after another, each icon's gesture and the bounce when tapped.",
        bare = true
    ) { MotionSample() }
)

@Composable
private fun PillSample() {
    var open by rememberSaveable { mutableStateOf(false) }
    LionPill(open, { open = !open }, header = {
        PillHeader(inLanguage("Empuje A", "Push A"), "4 · 55 min", "3.873 kg", "+423", LionTheme.colors.PositiveText) { BodyMedal(bodyWork("chest", secondary = listOf("triceps")), RoutineKind.Push.color) }
    }) { Text(AdminTexts.sampleText, Modifier.padding(LionSpace.x8), LionTheme.colors.TextSecondary, style = LionType.body) }
}

@Composable
private fun TouchPosterSample() {
    var chosen by remember { mutableStateOf<Muscle?>(null) }
    val turned = rememberSideOf(chosen, false)
    TouchPoster(
        bodyWork("chest", secondary = listOf("triceps", "delts")), { BodyPose(420.dp, focusY = 0.55f) }, BodyTouch(chosen, turned, inLanguage("Un cuerpo de muestra", "A sample body")) { muscle -> chosen = muscle.takeIf { it != chosen } },
        Modifier.height(220.dp).clip(LionShapes.Card).background(RoutineKind.Push.color)
    )
}

@Composable
private fun RoutineStripSample() {
    val look = RoutineLook(
        "sample", inLanguage("Empuje A", "Push A"), minutes = 55,
        exercises = listOf(PlannedLine("bench", "Press", bodyWork("chest", secondary = listOf("triceps")), Measure.WEIGHT, List(3) { RoutineSetEntity(routineId = "", exerciseId = "bench", setNumber = it + 1, repsMin = 6) }))
    )
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        RoutineStrip(look, inLanguage("Mañana · 55 min", "Tomorrow · 55 min"), big = true, tag = "3.873 kg · +423")
        RoutineStrip(look, inLanguage("4 ejercicios · 55 min", "4 exercises · 55 min"))
    }
}
