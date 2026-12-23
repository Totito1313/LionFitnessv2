package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.exercises.exerciseFigure
import com.schwarckstudio.lionfitness.ui.components.kit.LocalCardDepth
import com.schwarckstudio.lionfitness.ui.components.kit.fadingHorizontalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.trainingWaves
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterButton
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalEdgeColor
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.planText
import com.schwarckstudio.lionfitness.util.text

/** Hasta dónde llega el velo que separa los títulos del cuerpo. */
private val TitleReach = 250.dp

/**
 * El fondo de entrenar: el color de la rutina y el cuerpo con lo que se está trabajando. Con [filled], el cuerpo entero llenándose
 * desde los pies: el descanso. [covered] es lo que tapa el panel desde abajo.
 */
@Composable
fun TrainingPoster(exercise: ActiveWorkoutExercise?, tone: Color, filled: (() -> Float)?, modifier: Modifier = Modifier, covered: Dp = 0.dp) {
    val motion = LionTheme.tokens.motion
    val color by animateColorAsState(tone, tween(motion.long), label = "poster")
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val height = LionTheme.tokens.poster.trainingBody.dp
    // Al saltar el descanso, el cuerpo se va por donde iba y no de golpe lleno
    val level = remember { mutableFloatStateOf(0f) }
    if (filled != null) level.floatValue = filled()
    Box(modifier.fillMaxSize().background(color).trainingWaves(LionTheme.colors.OnDark)) {
        Crossfade(exercise?.exerciseId to (filled != null), animationSpec = tween(motion.medium), label = "body") { (id, resting) ->
            val work = remember(id) { exercise?.work ?: BodyWork() }
            when {
                resting -> BodyPoster(work.takeIf { !it.isEmpty } ?: AnyBody, height * 0.62f, centerX = 0.76f, focusY = 0.9f, headroom = top + LionSpace.x40 * 2, filled = { level.floatValue })
                !work.isEmpty -> BodyPoster(work, height, centerX = 0.56f, focusY = 0.38f, headroom = top)
                exercise != null -> BigFigure(exercise)
                // Aún no se sabe qué se va a trabajar
                else -> BodyPoster(work, height * 0.7f, centerX = 0.76f, focusY = 0.9f, headroom = top + LionSpace.x40 * 3)
            }
        }
        // Encima van el nombre y el reloj: que un músculo en blanco no los deje sin leer
        Box(Modifier.fillMaxWidth().height(top + TitleReach).background(Brush.verticalGradient(0f to color.copy(alpha = 0.85f), 0.6f to color.copy(alpha = 0.5f), 1f to color.copy(alpha = 0f))))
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

/** Lo que hace falta para el nombre en dos renglones y la píldora de debajo. */
private val RoomForTitle = 170.dp

/** El nombre del ejercicio y por cuál se va. Tocarlo enseña todos. */
@Composable
fun ExerciseTitle(exercise: ActiveWorkoutExercise, position: Int, total: Int, onList: () -> Unit, modifier: Modifier = Modifier) {
    val seeAll = stringResource(R.string.train_see_all)
    BoxWithConstraints(modifier.padding(horizontal = LionSpace.x20)) {
        // En un teléfono pequeño solo cabe un renglón: entonces el propio nombre abre la lista
        val isTight = maxHeight < RoomForTitle * LocalDensity.current.fontScale
        Column {
            Row(
                Modifier.fillMaxWidth(if (isTight) 1f else 0.66f).then(if (isTight) Modifier.pressable(onList, onClickLabel = seeAll) else Modifier), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)
            ) {
                Text(
                    exercise.exerciseName, Modifier.weight(1f, fill = false).semantics { heading() }, LionTheme.colors.OnDark,
                    style = if (isTight) LionType.section else if (exercise.exerciseName.length > 18) LionType.headline else LionType.hero, maxLines = if (isTight) 1 else 3, overflow = TextOverflow.Ellipsis
                )
                if (isTight) Icon(UiIcons.ChevronDown, null, tint = LionTheme.colors.OnDark, modifier = Modifier.size(LionIcon.Small))
            }
            if (!isTight) PosterPill(onList, Modifier.padding(top = LionSpace.x10), height = LionSize.Medium, onClickLabel = seeAll) { ink ->
                Text(stringResource(R.string.train_exercise_of, position, total), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = ink)
                Icon(UiIcons.ChevronDown, null, tint = ink, modifier = Modifier.size(LionIcon.Tiny))
            }
        }
    }
}

/** Las series del ejercicio en fichas: las hechas, la que toca y las que faltan. Tocar una la trae al panel. Al final, añadir otra. */
@Composable
fun SetChips(exercise: ActiveWorkoutExercise, current: Int?, actions: ExerciseActions, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = LionSpace.x14, vertical = LionSpace.x10), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)
    ) {
        Row(Modifier.weight(1f).fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            exercise.sets.forEachIndexed { index, set -> SetChip(set, exercise.measure, index == current) { actions.onSelectSet(set) } }
            PosterButton(UiIcons.Plus, stringResource(R.string.train_add_set), actions.onAddSet, size = LionSize.Medium)
        }
        ExerciseMenu(exercise, actions)
    }
}

@Composable
private fun SetChip(set: ActiveWorkoutSet, measure: Measure, isCurrent: Boolean, onClick: () -> Unit) {
    val colors = LionTheme.colors
    val fill by animateColorAsState(
        when {
            isCurrent -> colors.OnDark
            set.isPersonalRecord -> colors.Gold
            set.isCompleted -> colors.Ink.copy(alpha = 0.32f)
            else -> colors.OnDark.copy(alpha = LionTheme.tokens.poster.button)
        }, label = "chip"
    )
    val ink = if (isCurrent || set.isPersonalRecord) colors.Ink else colors.OnDark
    val name = stringResource(R.string.train_set, set.setNumber)
    val label = listOfNotNull(
        name, set.type.toDisplayName().takeIf { set.type != SetType.NORMAL }, (if (set.isCompleted) set.toLog(measure).text() else set.planText(measure)).ifEmpty { null },
        stringResource(R.string.train_record).takeIf { set.isPersonalRecord }, stringResource(R.string.train_set_completed).takeIf { set.isCompleted }
    ).joinToString(", ")
    Box(
        Modifier.pressable(onClick, role = Role.Tab).size(LionSize.Medium).clip(CircleShape).background(fill).semantics { contentDescription = label; selected = isCurrent }, contentAlignment = Alignment.Center
    ) {
        if (set.isCompleted) Icon(if (set.isPersonalRecord) UiIcons.Trophy else UiIcons.Check, null, tint = ink, modifier = Modifier.size(LionIcon.Medium))
        else Text(set.setNumber.toString(), Modifier.clearAndSetSemantics { }, ink, style = LionType.number.copy(fontWeight = FontWeight.Bold))
    }
}

/** El panel de abajo, que flota sobre el cartel. Con letra muy grande o el teclado abierto, se desplaza por dentro; con [scrolls] a falso, de eso se ocupa lo que lleve. */
@Composable
fun TrainingPanel(modifier: Modifier = Modifier, scrolls: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val tokens = LionTheme.tokens
    val shape = RoundedCornerShape(tokens.poster.radius.dp)
    val color = LionTheme.colors.CardBackground
    CompositionLocalProvider(LocalCardDepth provides 1, LocalEdgeColor provides color) {
        Column(
            modifier.fillMaxWidth().shadow(tokens.sheet.shadow.dp, shape, clip = false).clip(shape).background(color)
                .then(if (scrolls) Modifier.fadingVerticalScroll() else Modifier).padding(LionSpace.x16),
            content = content
        )
    }
}
