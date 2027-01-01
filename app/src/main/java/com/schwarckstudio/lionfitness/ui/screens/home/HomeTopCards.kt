package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.DayState
import com.schwarckstudio.lionfitness.domain.logic.HomeTop
import com.schwarckstudio.lionfitness.domain.logic.dayState
import com.schwarckstudio.lionfitness.domain.logic.deckOrder
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPose
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.Mask
import com.schwarckstudio.lionfitness.ui.components.kit.PagerSync
import com.schwarckstudio.lionfitness.ui.components.kit.asGround
import com.schwarckstudio.lionfitness.ui.components.kit.bleed
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.components.kit.lionPagerFling
import com.schwarckstudio.lionfitness.ui.components.kit.position
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.tourSpot
import com.schwarckstudio.lionfitness.ui.components.kit.TourSpot
import com.schwarckstudio.lionfitness.ui.components.navigation.TravelKey
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberPosterMove
import com.schwarckstudio.lionfitness.ui.components.navigation.staysWith
import com.schwarckstudio.lionfitness.ui.components.navigation.travels
import com.schwarckstudio.lionfitness.ui.components.navigation.travelsName
import com.schwarckstudio.lionfitness.ui.components.navigation.travelsPart
import com.schwarckstudio.lionfitness.ui.components.routines.LocalDoing
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weekDayLetter
import com.schwarckstudio.lionfitness.util.weekDayName
import com.schwarckstudio.lionfitness.util.weekStart
import com.schwarckstudio.lionfitness.util.weightWords
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/** Lo que se puede hacer desde la carta de un día. */
class DayActions(
    val onStart: (routineId: String) -> Unit, val onRepeat: (sessionId: String) -> Unit, val onOpenRoutine: (id: String) -> Unit, val onOpenWorkout: (sessionId: String) -> Unit, val onFree: () -> Unit,
    /** Null si la app no hace rutinas. */
    val onRecommend: (() -> Unit)?
)

private const val WeekDays = 7
internal const val MostMarks = 4

/**
 * Lo de arriba de Inicio cuando se sigue un plan: los siete días y la carta del que se mira, en la forma que eligió la persona. Tocar
 * un día trae su carta. [top] es lo que mide la barra: el póster sube hasta el borde de la pantalla si va lo primero, y entonces lleva
 * él escrito el [title] de la pantalla.
 */
@Composable
fun HomeTopCards(style: HomeTop, plan: TodayPlan, actions: DayActions, top: Dp, isFirst: Boolean, modifier: Modifier = Modifier, title: String? = null) {
    var day by rememberSaveable(plan.today) { mutableIntStateOf(plan.today) }
    when (style) {
        HomeTop.Slide -> Column(modifier, verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            WeekIndex(plan, day, titled = true) { day = it }
            DayPager(day, { day = it }, Modifier.bleed(LionSpace.x16), PaddingValues(horizontal = LionSpace.x32)) { DayCard(plan, it, actions, Modifier.fillMaxWidth().height(cardHeight(CardHeight, AroundCard)), isChosen = it == day) }
        }
        HomeTop.Deck -> Column(modifier, verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            WeekIndex(plan, day, titled = false) { day = it }
            Deck(plan, day, actions) { day = it }
        }
        HomeTop.Poster -> FullPoster(plan, day, { day = it }, actions, top, isFirst, title, modifier)
    }
}

internal val CardHeight = 268.dp
private val DeckHeight = 300.dp
private val DeckStep = 52.dp

/** Con la letra grande lo escrito pide más alto; en un teléfono bajo, lo justo para que el botón quede por encima de la isla. [taken] es lo que ocupa lo demás. */
@Composable
internal fun cardHeight(base: Dp, taken: Dp): Dp {
    val room = (LocalConfiguration.current.screenHeightDp.dp - taken).coerceAtLeast(LeastCard)
    return minOf(base * LocalDensity.current.fontScale.coerceIn(1f, 1.35f), room)
}

private val LeastCard = 232.dp

/** La barra, los días y la isla. */
internal val AroundCard = 390.dp

/** Por debajo de esto no caben las figuras de los ejercicios sin empujar el botón. */
private val RoomForMarks = 214.dp

/** Los siete días, con su rutina: hechos, el de hoy y los que faltan. */
@Composable
private fun WeekIndex(plan: TodayPlan, chosen: Int, titled: Boolean, onChoose: (Int) -> Unit) {
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x8)) {
        if (titled) Row(Modifier.padding(start = LionSpace.x8, end = LionSpace.x8, top = LionSpace.x4, bottom = LionSpace.x4)) {
            Text(stringResource(R.string.home_your_week), Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.title)
            Text(stringResource(R.string.home_week_done_of, plan.completed.count { it }, plan.days.count { it != null }), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
        DayMarks(plan, chosen, onPoster = false, onChoose)
    }
}

@Composable
private fun DayMarks(plan: TodayPlan, chosen: Int, onPoster: Boolean, onChoose: (Int) -> Unit) {
    val colors = LionTheme.colors
    val ink = if (onPoster) colors.OnDark else colors.TextPrimary
    Row(Modifier.fillMaxWidth()) {
        plan.days.forEachIndexed { day, routine ->
            val isChosen = day == chosen
            val fill by animateColorAsState(if (!isChosen) ink.copy(alpha = 0f) else if (onPoster) ink.copy(alpha = LionTheme.tokens.poster.button) else colors.Cell, label = "day")
            val state = dayState(routine != null, plan.completed[day], day, plan.today)
            val label = listOfNotNull(
                weekDayName(day), stringResource(R.string.home_today).takeIf { day == plan.today }, routine?.name ?: stringResource(R.string.plans_free_day), stringResource(R.string.plans_done).takeIf { state == DayState.Done }
            ).joinToString(", ")
            Column(
                Modifier.weight(1f).background(fill, RoundedCornerShape(LionSpace.x24)).pressable({ onChoose(day) }).padding(vertical = LionSpace.x6)
                    .clearAndSetSemantics { contentDescription = label; selected = isChosen; role = Role.Tab; onClick { onChoose(day); true } },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)
            ) {
                Text(weekDayLetter(day), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = if (day == plan.today || onPoster) ink else colors.TextSecondary)
                Box(Modifier.size(LionSize.Medium), contentAlignment = Alignment.Center) {
                    if (routine != null) RoutineMedal(routine, size = LionSize.Medium, resting = state == DayState.Ahead && !onPoster, isDone = state == DayState.Done, ring = if (onPoster) Color.Transparent else colors.CardBackground)
                    else Box(Modifier.size(LionSize.Medium).clip(CircleShape).background(ink.copy(alpha = if (onPoster) 0.16f else 0.06f)), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(LionSpace.x6).clip(CircleShape).background(ink.copy(alpha = 0.45f)))
                    }
                }
            }
        }
    }
}

/** Las cartas de la semana, una por día. Deslizarlas cambia el día elegido, y elegirlo las desliza. */
@Composable
private fun DayPager(day: Int, onDay: (Int) -> Unit, modifier: Modifier, padding: PaddingValues, pager: PagerState = rememberPagerState(day) { WeekDays }, card: @Composable (Int) -> Unit) {
    PagerSync(pager, day, onDay)
    HorizontalPager(pager, modifier, padding, pageSpacing = if (padding == PaddingValues()) 0.dp else LionSpace.x10, beyondViewportPageCount = 1, flingBehavior = lionPagerFling(pager, most = 2)) { card(it) }
}

/** El color de un día: el de su rutina o, si es libre, uno apagado. */
@Composable
private fun TodayPlan.colorOf(day: Int): Color = days[day]?.color ?: LionTheme.colors.RoutineGraphite

@Composable
private fun DayCard(plan: TodayPlan, day: Int, actions: DayActions, modifier: Modifier = Modifier, isChosen: Boolean = false) {
    val color = plan.colorOf(day)
    val corner = LionTheme.tokens.poster.radius.dp
    // Una rutina puede tocar dos días: solo viaja la carta del que se mira
    val move = rememberPosterMove(plan.days[day].takeIf { isChosen }, cardPose(LionTheme.tokens.poster.body.dp, corner = corner))
    val travelling = if (isChosen) modifier.travels(plan.days[day], move) else modifier
    Box(travelling.poster(color, RoundedCornerShape(corner))) {
        DayBody(plan.days[day], color, move.pose, move.isMoving)
        DayWords(plan, day, actions, Modifier.staysWith(move).fillMaxSize().padding(start = LionSpace.x22, end = LionSpace.x14, top = LionSpace.x18, bottom = LionSpace.x14), LionType.display, travels = isChosen)
        if (plan.completed[day] && plan.days[day] != null) Box(Modifier.align(Alignment.TopEnd).padding(LionSpace.x16).size(LionSize.Medium).clip(CircleShape).background(LionTheme.colors.OnDark), contentAlignment = Alignment.Center) {
            Icon(UiIcons.Check, null, tint = LionTheme.colors.Ink, modifier = Modifier.size(LionIcon.Large))
        }
    }
}

/**
 * El cuerpo de una carta de color [tone], que se apaga hacia lo escrito. [aside] es lo corrida que va la carta, de -1 a 1: el lado por el que se junta con la
 * de al lado se desvanece, para que la figura no quede cortada a cuchillo.
 */
@Composable
internal fun BoxScope.DayBody(routine: RoutineLook?, tone: Color, pose: () -> BodyPose, isMoving: () -> Boolean = { false }, aside: (() -> Float)? = null) {
    Box(
        Modifier.matchParentSize().then(
            if (aside == null) Modifier else Modifier.graphicsLayer { compositingStrategy = if (aside() == 0f) CompositingStrategy.Auto else CompositingStrategy.Offscreen }.drawWithContent {
                drawContent()
                val at = aside()
                val amount = (abs(at) * SeamGrows).coerceAtMost(1f)
                if (amount <= 0f) return@drawWithContent
                val wide = SeamWidth.toPx()
                val from = if (at > 0f) size.width else 0f
                drawRect(Brush.horizontalGradient(listOf(Mask.copy(alpha = 1f - amount), Mask), startX = from, endX = if (at > 0f) from - wide else wide), blendMode = BlendMode.DstIn)
            }
        )
    ) {
        // Capa propia: el cuerpo y su apagado se trazan una vez, y al deslizar solo se mueven
        Box(
            Modifier.fillMaxSize().drawnOnce().drawWithContent {
                drawContent()
                drawRect(Brush.horizontalGradient(0.2f to Mask.copy(alpha = 0.18f), 0.72f to Mask), blendMode = BlendMode.DstIn)
            }
        ) {
            if (routine != null) BodyPoster(routine.shape, pose, kind = routine.kind, isKept = false, isMoving = isMoving, tone = tone)
            else BodyPoster(BodyWork(), { pose().copy(focusY = 0.4f) }, isKept = false, tone = tone)
        }
    }
}

/** El cuerpo de una carta: a la derecha, y de cerca por donde trabaja. */
internal fun cardPose(height: Dp, focusY: Float = 0.5f, headroom: Dp = 0.dp, corner: Dp = 0.dp) = BodyPose(height, 0.78f, focusY, headroom, corner)

/** El ancho del desvanecido entre dos cartas, y lo deprisa que aparece al empezar a correrlas. */
private val SeamWidth = 110.dp
private const val SeamGrows = 7f

/** Cuándo, qué, cómo va, con qué ejercicios y el botón de lo que tiene sentido hacer con ese día. */
@Composable
private fun DayWords(plan: TodayPlan, day: Int, actions: DayActions, modifier: Modifier, title: TextStyle, travels: Boolean = false) {
    val ink = LionTheme.colors.OnDark
    val bold = LionType.body.copy(fontWeight = FontWeight.Bold)
    val routine = plan.days[day]
    val state = dayState(routine != null, plan.completed[day], day, plan.today)
    val date = LocalDate.now().weekStart().plusDays(day.toLong())
    // Lo de la última vez vale para un día hecho solo si fue esta semana
    val last = routine?.last?.takeIf { state != DayState.Done || it.day >= LocalDate.now().weekStart() }
    BoxWithConstraints(modifier) {
        val hasRoom = maxHeight > RoomForMarks * LocalDensity.current.fontScale
        Column(Modifier.fillMaxSize()) {
            val name = if (day == plan.today) stringResource(R.string.home_today) else date.text("EEEEd", appLocale).replaceFirstChar { it.uppercase() }
            Text(listOfNotNull(name, routine?.minutes?.takeIf { it > 0 && state != DayState.Done }?.let { "$it min" }).joinToString(", "), style = bold, color = ink, maxLines = 1)
            Text(routine?.name ?: stringResource(R.string.home_rest_day), (if (travels) Modifier.travelsName(routine?.id) else Modifier).fillMaxWidth(0.8f), ink, style = title, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val note = when (state) {
                DayState.Done -> last?.takeIf { it.kilos > 0 }?.let { stringResource(R.string.home_done_kilos, it.kilos.weightWords()) } ?: stringResource(R.string.plans_done)
                DayState.Missed -> stringResource(R.string.home_day_missed)
                DayState.Rest -> plan.after(day) ?: run {
                    val planned = plan.days.count { it != null }
                    val done = plan.completed.count { it }
                    if (done >= planned) stringResource(R.string.home_week_done) else stringResource(R.string.home_week_so_far, done, planned)
                }
                else -> last?.let { ChronoUnit.DAYS.between(it.day, LocalDate.now()).toInt() }?.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.home_days_since, it, it) } ?: stringResource(R.string.home_first_time)
            }
            Text(note, Modifier.fillMaxWidth(0.7f).padding(top = LionSpace.x2), ink, style = bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (routine != null && hasRoom) Row(Modifier.padding(top = LionSpace.x12).clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                routine.exercises.take(MostMarks).forEach {
                    ExerciseMark(it.name, it.work, ink.copy(alpha = LionTheme.tokens.poster.button), Modifier.travelsPart(TravelKey.mark(it.exerciseId, routine.id).takeIf { travels }), LionSize.Medium)
                }
            }
            Box(Modifier.weight(1f))
            DayButton(state, routine, last?.sessionId, actions, Modifier.fillMaxWidth(if (LocalDensity.current.fontScale > 1.15f) 1f else ButtonShare))
        }
    }
}

/** Lo que ocupa el botón de una carta: el cuerpo se ve a su lado. */
internal const val ButtonShare = 0.76f

/** Lo siguiente que toca después de un día libre: «Mañana, Pierna A». */
@Composable
private fun TodayPlan.after(day: Int): String? {
    val next = (day + 1..6).firstOrNull { days[it] != null && !completed[it] } ?: return null
    return stringResource(R.string.home_next_day, DayOfWeek.of(next + 1).getDisplayName(java.time.format.TextStyle.FULL, appLocale), days[next]!!.name)
}

@Composable
private fun DayButton(state: DayState, routine: RoutineLook?, lastSession: String?, actions: DayActions, modifier: Modifier) {
    val isDoing = routine != null && routine.id == LocalDoing.current
    val text = if (isDoing) stringResource(R.string.train_keep_going) else stringResource(
        when (state) {
            DayState.Rest -> R.string.train_empty_title
            DayState.Done -> if (lastSession != null) R.string.home_see_workout else R.string.plans_see_routine
            DayState.Missed -> R.string.home_do_today
            DayState.Today -> R.string.plans_start
            DayState.Ahead -> R.string.plans_start_early
        }
    )
    val act = {
        when {
            routine == null || isDoing -> actions.onFree()
            state == DayState.Done -> if (lastSession != null) actions.onOpenWorkout(lastSession) else actions.onOpenRoutine(routine.id)
            else -> actions.onStart(routine.id)
        }
    }
    LionSplitButton(text, act, stringResource(R.string.program_more), modifier, UiIcons.Play.takeIf { state != DayState.Done || isDoing }, fill = true, tone = LionTheme.colors.OnDark) { close ->
        if (routine != null) {
            LionDropdownMenuItem(stringResource(R.string.plans_see_routine), { close(); actions.onOpenRoutine(routine.id) }, icon = UiIcons.Barbell)
            if (state == DayState.Done) LionDropdownMenuItem(stringResource(R.string.home_again), { close(); actions.onStart(routine.id) }, icon = UiIcons.Play)
            routine.last?.let { LionDropdownMenuItem(stringResource(R.string.plans_repeat_last), { close(); actions.onRepeat(it.sessionId) }, icon = UiIcons.Repeat) }
            LionDropdownMenuItem(stringResource(R.string.train_empty_title), { close(); actions.onFree() }, icon = UiIcons.Plus)
        }
        actions.onRecommend?.let { LionDropdownMenuItem(stringResource(R.string.recommend_make), { close(); it() }, icon = UiIcons.Sparkle) }
    }
}

/** El mazo: la del día elegido delante y las dos que siguen asomando debajo, con su nombre. Tocar una la trae. */
@Composable
private fun Deck(plan: TodayPlan, front: Int, actions: DayActions, onDay: (Int) -> Unit) {
    val behind = deckOrder(front, WeekDays, DeckBehind)
    val height = cardHeight(DeckHeight, AroundCard)
    Box(Modifier.fillMaxWidth().height(height + DeckStep * DeckBehind)) {
        // Cada día es siempre la misma carta. Las que no asoman siguen ahí, sin dibujarse: quitarlas y ponerlas a mitad de una animación cerraba la app
        for (day in 0 until WeekDays) key(day) { DeckCard(plan, day, if (day == front) 0 else behind.indexOf(day) + 1, day == front, height, actions, onDay) }
    }
}

/** Una carta del mazo: [place] es cuántas tiene delante, y 0 en una que no es la de delante ([isFront]), que espera escondida detrás de la última. */
@Composable
private fun DeckCard(plan: TodayPlan, day: Int, place: Int, isFront: Boolean, height: Dp, actions: DayActions, onDay: (Int) -> Unit) {
    val motion = LionTheme.tokens.motion
    val shape = RoundedCornerShape(LionTheme.tokens.poster.radius.dp)
    val isShown = isFront || place > 0
    val step = if (isShown) place else DeckBehind
    val y by animateDpAsState(DeckStep * step, spring(motion.slideDamping, motion.slideStiffness), label = "deck")
    val open = animateFloatAsState(if (isFront) 1f else 0f, tween(motion.short), label = "deckOpen")
    val isMoving by remember { derivedStateOf { open.value > 0f } }
    val depth = if (isFront) WeekDays else WeekDays - 1 - step - (if (isShown) 0 else 1)
    Box(
        Modifier.offset { IntOffset(0, y.roundToPx()) }.zIndex(depth.toFloat()).fillMaxWidth().height(height)
            .then(if (isShown || isMoving) Modifier.shadow(LionSpace.x8, shape, clip = false).poster(plan.colorOf(day), shape) else Modifier)
    ) {
        if (isFront || isMoving) Box(Modifier.fillMaxSize().graphicsLayer { alpha = open.value }) { DayCard(plan, day, actions, Modifier.fillMaxSize(), isChosen = isFront) }
        if (!isFront && isShown) Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(DeckStep).pressable({ onDay(day) }, scaleDown = motion.pressWide).semantics(mergeDescendants = true) { role = Role.Button }.padding(horizontal = LionSpace.x22),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val style = LionType.title.copy(fontWeight = FontWeight.Bold)
            Text(plan.days[day]?.name ?: stringResource(R.string.home_rest_day), Modifier.weight(1f), LionTheme.colors.OnDark, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(weekDayName(day), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.OnDark)
        }
    }
}

/** Cuántas asoman detrás de la de delante. */
private const val DeckBehind = 2

private val PosterHeight = 452.dp
private val IslandRoom = 100.dp

/**
 * Quita de abajo la hoja redondeada que asoma. Se recorta y no se pinta encima: el fondo de la app se tiñe mientras se entrena, y una hoja
 * de color liso dejaría una costura. Se recorta con un rectángulo redondeado, que la gráfica resuelve sola: con el contorno entero del
 * póster, el teléfono volvía a trazar la pantalla en cada fotograma.
 */
private fun Modifier.sheetBelow(radius: Dp): Modifier = clipToBounds().drawWithCache {
    val r = radius.toPx().coerceAtMost(size.width / 2)
    val sheet = Path().apply { addRoundRect(RoundRect(0f, size.height - r, size.width, size.height + r, CornerRadius(r))) }
    onDrawWithContent { clipPath(sheet, ClipOp.Difference) { this@onDrawWithContent.drawContent() } }
}

/** El póster entero: el color del día llega hasta arriba y a los lados, con la semana encima. Lo demás de Inicio asoma en una hoja debajo. */
@Composable
private fun FullPoster(plan: TodayPlan, day: Int, onDay: (Int) -> Unit, actions: DayActions, top: Dp, isFirst: Boolean, title: String?, modifier: Modifier) {
    val tones = (0 until WeekDays).map { plan.colorOf(it) }
    val colors = tones.map { it.asGround() }
    val pager = rememberPagerState(day) { WeekDays }
    val radius = LionTheme.tokens.poster.radius.dp
    val above = if (isFirst) top else 0.dp
    val height = cardHeight(PosterHeight, above + IslandRoom)
    Box(
        modifier.then(if (isFirst) Modifier.bleed(LionSpace.x16) else Modifier).layout { measurable, constraints ->
            // Sube por debajo de la barra: lo que mide de más no empuja a lo que sigue
            val extra = above.roundToPx()
            val tail = if (isFirst) (radius / 2).roundToPx() else 0
            val placed = measurable.measure(constraints)
            layout(placed.width, placed.height - extra - tail) { placed.place(0, -extra) }
        }.then(if (isFirst) Modifier.sheetBelow(radius) else Modifier.clip(RoundedCornerShape(radius))).drawBehind {
            // El color va con el dedo: pasa de un día a otro mientras se desliza, sin esperar a que se pose
            val at = pager.position.coerceIn(0f, colors.lastIndex.toFloat())
            val from = at.toInt()
            drawRect(lerp(colors[from], colors[(from + 1).coerceAtMost(colors.lastIndex)], at - from))
        }
    ) {
        DayPager(day, onDay, Modifier.fillMaxWidth(), PaddingValues(), pager) { shown ->
            Box(Modifier.fillMaxWidth().height(height + above)) {
                DayBody(plan.days[shown], tones[shown], cardPose(LionTheme.tokens.poster.body.dp * 1.35f, 0.62f, above + LionSpace.x10).let { pose -> { pose } }) { pager.position - shown }
                DayWords(
                    plan, shown, actions, Modifier.fillMaxSize().padding(start = LionSpace.x20, end = LionSpace.x16, top = above + LionSize.Tile + LionSpace.x40, bottom = if (isFirst) radius + LionSpace.x14 else LionSpace.x16), LionType.hero
                )
            }
        }
        Box(Modifier.fillMaxWidth().padding(top = above + LionSpace.x4, start = LionSpace.x10, end = LionSpace.x10).heightIn(min = LionSize.Tile)) { DayMarks(plan, day, onPoster = true, onDay) }
        Box(Modifier.matchParentSize().padding(top = above, bottom = if (isFirst) radius else 0.dp).tourSpot(TourSpot.Poster))
        if (isFirst && title != null) {
            // Como lo pone la barra, que sobre un cartel no lleva título: así se va con él al desplazar
            val bar = LionTheme.tokens.topBar
            Box(Modifier.padding(top = above - (bar.height + bar.gap).dp, start = LionSpace.x24).height(bar.height.dp), contentAlignment = Alignment.CenterStart) {
                Text(title, style = LionType.display(bar.titleSize.sp, bar.titleSize.sp * 1.27f), color = LionTheme.colors.OnDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
