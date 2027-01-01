package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.exercises.exerciseFigure
import com.schwarckstudio.lionfitness.ui.components.kit.FrostInside
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LocalPosterSource
import com.schwarckstudio.lionfitness.ui.components.kit.TourSpot
import com.schwarckstudio.lionfitness.ui.components.kit.asGround
import com.schwarckstudio.lionfitness.ui.components.kit.fadingHorizontalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.frostControl
import com.schwarckstudio.lionfitness.ui.components.kit.frostFill
import com.schwarckstudio.lionfitness.ui.components.kit.frostPanel
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.kit.solid
import com.schwarckstudio.lionfitness.ui.components.kit.tourSpot
import com.schwarckstudio.lionfitness.ui.components.kit.trainingWaves
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterButton
import com.schwarckstudio.lionfitness.ui.theme.Complete
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.OnComplete
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.planText
import com.schwarckstudio.lionfitness.util.text
import dev.chrisbanes.haze.HazeState
import kotlin.math.abs
import kotlin.math.roundToInt

/** Hasta dónde llega el velo que separa los títulos del cuerpo. */
private val TitleReach = 250.dp

/**
 * El fondo de entrenar: el color de la rutina y el cuerpo con lo que se está trabajando. Con [filled], el cuerpo entero llenándose
 * desde los pies: el descanso. [covered] es lo que tapa el panel desde abajo. Con [bare] solo queda el color, porque el cuerpo lo
 * dibuja otro; [away], de 0 a 1, lo encoge hacia arriba mientras se baja a ver todo el entreno.
 */
@Composable
fun TrainingPoster(exercise: ActiveWorkoutExercise?, tone: Color, filled: (() -> Float)?, modifier: Modifier = Modifier, covered: Dp = 0.dp, bare: Boolean = false, away: () -> Float = { 0f }) {
    val motion = LionTheme.tokens.motion
    val color by animateColorAsState(tone.asGround(), tween(motion.long), label = "poster")
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val height = LionTheme.tokens.poster.trainingBody.dp
    // Al saltar el descanso, el cuerpo se va por donde iba y no de golpe lleno
    val level = remember { mutableFloatStateOf(0f) }
    if (filled != null) level.floatValue = filled()
    Box(modifier.fillMaxSize().background(color).trainingWaves(LionTheme.colors.OnDark)) {
        val shown by animateFloatAsState(if (bare) 0f else 1f, tween(motion.medium), label = "bare")
        Crossfade(
            exercise?.exerciseId to (filled != null), Modifier.graphicsLayer {
                val gone = away().coerceIn(0f, 1f)
                val small = 1f - (1f - ShrunkBody) * gone
                scaleX = small
                scaleY = small
                transformOrigin = TransformOrigin(0.12f, 0.16f)
                alpha = shown * (1f - gone * 1.4f).coerceAtLeast(0f)
            }, animationSpec = tween(motion.medium), label = "body"
        ) { (id, resting) ->
            val work = remember(id) { exercise?.work ?: BodyWork() }
            when {
                resting -> BodyPoster(work.takeIf { !it.isEmpty } ?: AnyBody, height * 0.62f, centerX = 0.76f, focusY = 0.9f, headroom = top + LionSpace.x40 * 2, filled = { level.floatValue }, tone = tone)
                !work.isEmpty -> BodyPoster(work, height, centerX = 0.56f, focusY = 0.38f, headroom = top, tone = tone)
                exercise != null -> BigFigure(exercise)
                // Aún no se sabe qué se va a trabajar
                else -> BodyPoster(work, height * 0.7f, centerX = 0.76f, focusY = 0.9f, headroom = top + LionSpace.x40 * 3, tone = tone)
            }
        }
        // Encima van el nombre y el reloj: que un músculo en blanco no los deje sin leer
        Box(Modifier.fillMaxWidth().height(top + TitleReach).graphicsLayer { alpha = 1f - away().coerceIn(0f, 1f) }.background(Brush.verticalGradient(0f to color.copy(alpha = LionVeil.Dense), 0.6f to color.copy(alpha = LionVeil.Half), 1f to color.copy(alpha = 0f))))
        // Y abajo, las fichas de las series: el cuerpo se apaga desde ellas hasta el borde de la pantalla, por detrás del panel, sin ningún corte
        val veil by animateFloatAsState(if (covered > 0.dp && filled == null) VeilAlpha else 0f, tween(motion.medium), label = "veil")
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(covered + ChipsReach).drawBehind {
                drawRect(Brush.verticalGradient(listOf(color.copy(alpha = 0f), color.copy(alpha = veil)), endY = ChipsReach.toPx() * 0.6f))
            }
        )
    }
}

/** Lo que ocupan las fichas de las series por encima del panel, con sitio para que el velo entre poco a poco. */
private val ChipsReach = 120.dp
private const val VeilAlpha = 0.72f

/** Hasta dónde encoge el cuerpo al bajar: lo que mide el de la tarjeta de lo que se lleva. */
private const val ShrunkBody = 0.2f

/** Un cuerpo del que no se sabe qué se trabaja: vale para llenarlo. */
private val AnyBody = BodyWork.ofMuscles(mapOf(Muscle.CHEST to 1f))

/** Lo que no trabaja ningún músculo en concreto, como correr: alguien haciéndolo. */
@Composable
private fun BigFigure(exercise: ActiveWorkoutExercise) {
    val figure = remember(exercise.exerciseName) { exerciseFigure(exercise.exerciseName) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val modifier = Modifier.align(Alignment.TopCenter).offset(y = maxHeight * 0.24f).size(maxWidth * 0.62f)
        val ink = LionTheme.colors.OnDark
        if (figure != null) Icon(painterResource(figure.drawable), null, tint = ink, modifier = modifier) else Icon(UiIcons.Heart, null, tint = ink, modifier = modifier)
    }
}

/** Lo que hace falta para el nombre en dos renglones. */
private val RoomForTitle = 120.dp

/** El nombre del ejercicio, en grande sobre el cartel. Con [onAll], tocarlo enseña todo el entreno: es lo que queda donde no cabe la pastilla de arriba. */
@Composable
fun ExerciseTitle(exercise: ActiveWorkoutExercise, modifier: Modifier = Modifier, onAll: (() -> Unit)? = null) {
    val seeAll = stringResource(R.string.train_see_all)
    BoxWithConstraints(modifier.padding(horizontal = LionSpace.x20)) {
        val isTight = maxHeight < RoomForTitle * LocalDensity.current.fontScale
        Row(
            Modifier.fillMaxWidth(if (isTight) 1f else 0.7f).then(if (onAll != null) Modifier.pressable(onAll, onClickLabel = seeAll) else Modifier), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)
        ) {
            Text(
                exercise.exerciseName, Modifier.weight(1f, fill = false).semantics { heading() }, LionTheme.colors.OnDark,
                style = if (isTight) LionType.section else if (exercise.exerciseName.length > 18) LionType.headline else LionType.hero, maxLines = if (isTight) 1 else 3, overflow = TextOverflow.Ellipsis
            )
            if (onAll != null) Icon(UiIcons.ChevronDown, null, tint = LionTheme.colors.OnDark, modifier = Modifier.size(LionIcon.Small))
        }
    }
}

/**
 * Las series del ejercicio, juntas en una pastilla que dice lo que son: las hechas, la que toca y las que faltan. Tocar una la trae al panel;
 * mantenerla cambia de qué tipo es o la quita. Al final, añadir otra.
 */
@Composable
fun SetChips(exercise: ActiveWorkoutExercise, current: Int?, actions: ExerciseActions, modifier: Modifier = Modifier) {
    val glass = Modifier.frostControl(LionShapes.Pill, LionTheme.colors.CardBackground)
    val row = rememberScrollState()
    // La que toca se ve siempre, también con ocho series
    LaunchedEffect(current, exercise.sets.size) { if (current != null) row.animateScrollTo((row.maxValue * current / exercise.sets.lastIndex.coerceAtLeast(1).toFloat()).roundToInt()) }
    Row(
        modifier.fillMaxWidth().padding(horizontal = LionSpace.x14, vertical = LionSpace.x10), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)
    ) {
        Box(Modifier.weight(1f).tourSpot(TourSpot.Sets)) { FrostInside { Row(glass.height(LionSize.Medium).padding(horizontal = LionSpace.x4), Arrangement.spacedBy(LionSpace.x4), Alignment.CenterVertically) {
            Text(stringResource(R.string.train_sets_label), Modifier.padding(start = LionSpace.x10, end = LionSpace.x4), LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.Bold), maxLines = 1)
            Row(Modifier.weight(1f).fadingHorizontalScroll(row), Arrangement.spacedBy(LionSpace.x4), Alignment.CenterVertically) {
                exercise.sets.forEachIndexed { index, set ->
                    key(set.id) { SetChip(set, exercise.measure, index == current, exercise.sets.size > 1, { actions.onTypeChange(index, it) }, { actions.onDeleteSet(index) }) { actions.onSelectSet(set) } }
                }
            }
            LionIconButton(UiIcons.Plus, stringResource(R.string.train_add_set), actions.onAddSet, size = SetChipSize)
        } } }
        ExerciseMenu(exercise, actions)
    }
}

/** Con su margen, la píldora mide lo que el botón que tiene al lado. */
private val SetChipSize: Dp @Composable @ReadOnlyComposable get() = LionSize.Medium - LionSpace.x8

@Composable
private fun SetChip(set: ActiveWorkoutSet, measure: Measure, isCurrent: Boolean, canDelete: Boolean, onType: (SetType) -> Unit, onDelete: () -> Unit, onClick: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    val colors = LionTheme.colors
    val fill by animateColorAsState(
        when {
            isCurrent -> colors.TextPrimary
            set.isPersonalRecord -> colors.Gold
            // Lo hecho se apaga: lo que falta es lo que se busca
            set.isCompleted -> colors.Cell.copy(alpha = colors.Cell.alpha / 2)
            else -> colors.Cell
        }, label = "chip"
    )
    val ink = if (isCurrent) colors.Background else if (set.isPersonalRecord) colors.Ink else colors.TextPrimary
    val name = stringResource(R.string.train_set, set.setNumber)
    val label = listOfNotNull(
        name, set.type.toDisplayName().takeIf { set.type != SetType.NORMAL }, (if (set.isCompleted) set.toLog(measure).text() else set.planText(measure)).ifEmpty { null },
        stringResource(R.string.train_record).takeIf { set.isPersonalRecord }, stringResource(R.string.train_set_completed).takeIf { set.isCompleted }
    ).joinToString(", ")
    Box {
        Box(
            Modifier.pressable(onClick, role = Role.Tab, onLongClickLabel = stringResource(R.string.train_set_type), onLongClick = { open = true }).size(SetChipSize).clip(CircleShape).background(fill)
                .semantics { contentDescription = label; selected = isCurrent },
            contentAlignment = Alignment.Center
        ) {
            // Una que no es normal lleva su letra: que cambió se ve sin abrirla
            val code = set.type.letter()
            if (set.isCompleted) Icon(if (set.isPersonalRecord) UiIcons.Trophy else UiIcons.Check, null, tint = ink, modifier = Modifier.size(LionIcon.Small))
            else Text(code ?: set.setNumber.toString(), Modifier.clearAndSetSemantics { }, ink, style = LionType.number.copy(fontWeight = FontWeight.Bold), maxLines = 1)
        }
        LionDropDownMenu(open, { open = false }) { SetOptions(set, canDelete, onType, onDelete) { open = false } }
    }
}

/**
 * El panel de abajo, que flota sobre el cartel con el material de cualquier tarjeta: [behind] es lo que tapa, para desenfocarlo. Con letra muy
 * grande o el teclado abierto, se desplaza por dentro; con [scrolls] a falso, de eso se ocupa lo que lleve.
 */
@Composable
fun TrainingPanel(modifier: Modifier = Modifier, scrolls: Boolean = true, behind: HazeState? = LocalPosterSource.current, handle: (@Composable () -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(LionTheme.tokens.poster.radius.dp)
    val panel = modifier.fillMaxWidth().frostPanel(shape, LionTheme.colors.CardBackground, source = behind)
    FrostInside {
        Column(panel) {
            handle?.invoke()
            Column(
                (if (scrolls) Modifier.fadingVerticalScroll() else Modifier).padding(start = LionSpace.x16, end = LionSpace.x16, bottom = LionSpace.x16, top = if (handle != null) LionSpace.x2 else LionSpace.x16), content = content
            )
        }
    }
}

/** Una tarjeta sobre el cartel, del mismo material que las demás: lo de detrás es un color liso, así que no hay nada que desenfocar. */
@Composable
fun PosterCard(modifier: Modifier = Modifier, contentPadding: PaddingValues = PaddingValues(LionSpace.x12), onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    FrostInside {
        Column(
            modifier.fillMaxWidth().then(if (onClick != null) Modifier.pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide) else Modifier).then(if (LocalAppearance.current.frost) Modifier.clip(LionShapes.RowPill).background(frostFill()) else Modifier.solid(LionTheme.colors.CardBackground, LionShapes.RowPill)).padding(contentPadding), content = content
        )
    }
}

/** El asa del panel: tocarla, o arrastrarla, lo pliega en una pastilla y lo vuelve a abrir. */
@Composable
fun PanelHandle(folded: Boolean, onFold: (Boolean) -> Unit) {
    val label = stringResource(if (folded) R.string.train_unfold else R.string.train_fold)
    val fold by rememberUpdatedState(onFold)
    val reach = with(LocalDensity.current) { LionSpace.x24.toPx() }
    val moved = remember { floatArrayOf(0f) }
    val drag = rememberDraggableState { delta ->
        moved[0] += delta
        if (abs(moved[0]) > reach) {
            fold(moved[0] > 0)
            moved[0] = 0f
        }
    }
    Box(
        Modifier.fillMaxWidth().draggable(drag, Orientation.Vertical, onDragStarted = { moved[0] = 0f }).pressable({ onFold(!folded) }, scaleDown = 1f).height(LionSpace.x24).semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) { Box(Modifier.size(LionSpace.x40, 5.dp).clip(LionShapes.Pill).background(LionTheme.colors.TextPrimary.copy(alpha = 0.28f))) }
}

/** La serie plegada: qué toca y darla por hecha, sin tapar el cuerpo. */
@Composable
fun FoldedSet(exercise: ActiveWorkoutExercise, index: Int, actions: ExerciseActions, onUnfold: () -> Unit) {
    val set = exercise.sets[index]
    val haptics = rememberLionHaptics()
    val mark = set.toLog(exercise.measure)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Column(Modifier.weight(1f).pressable(onUnfold, scaleDown = LionTheme.tokens.motion.pressWide).padding(start = LionSpace.x4)) {
            Text(stringResource(R.string.train_set_of, set.setNumber, exercise.sets.size), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            Text(if (mark.isEmpty) stringResource(R.string.train_no_figures) else mark.text(), style = LionType.section, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        LionIconButton(UiIcons.ArrowUp, stringResource(R.string.train_unfold), onUnfold, size = LionSize.Thumb, background = LionTheme.colors.Cell)
        val label = stringResource(if (set.isCompleted) R.string.train_set_completed else R.string.train_complete_set)
        Box(
            Modifier.pressable({ if (mark.isEmpty && !set.isCompleted) { haptics.reject(); onUnfold() } else actions.onToggleSet(index, mark) }).height(LionTheme.tokens.button.complete.dp).width(LionSize.Tile + LionSpace.x20)
                .clip(LionShapes.Pill).background(LionTheme.colors.Complete).semantics { contentDescription = label },
            contentAlignment = Alignment.Center
        ) { Icon(if (set.isCompleted) UiIcons.Undo else UiIcons.Check, null, tint = LionTheme.colors.OnComplete, modifier = Modifier.size(LionIcon.Large)) }
    }
}
