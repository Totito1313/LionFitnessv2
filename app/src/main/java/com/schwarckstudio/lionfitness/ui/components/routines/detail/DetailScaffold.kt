package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.dialogs.QrCodeDialog
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPose
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyTouch
import com.schwarckstudio.lionfitness.ui.components.exercises.TouchPoster
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSpinner
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalCardDepth
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.kit.asGround
import com.schwarckstudio.lionfitness.ui.components.kit.solid
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.PosterBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.components.navigation.overTravel
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberPosterMove
import com.schwarckstudio.lionfitness.ui.components.navigation.risesOver
import com.schwarckstudio.lionfitness.ui.components.navigation.staysWith
import com.schwarckstudio.lionfitness.ui.components.navigation.travels
import com.schwarckstudio.lionfitness.ui.components.navigation.waitsInside
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.routines.ShareState
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Lo que se puede hacer con una rutina, un plan semanal o un programa desde su menú. */
class DetailActions(
    val onEdit: () -> Unit,
    val onDuplicate: () -> Unit,
    val onShare: () -> Unit,
    val onToggleFavorite: () -> Unit,
    val onDelete: () -> Unit,
    /** Dejar de seguir el plan, con el motivo si se escribe. Null si no está en uso. */
    val onStop: ((reason: String?) -> Unit)? = null,
    /** Dejarlo para seguir luego por donde iba. Null si no se puede. */
    val onPause: (() -> Unit)? = null,
    /** Elegir su color. Null en lo que no lo tiene. */
    val onColor: (() -> Unit)? = null,
    /** Ponerla en una carpeta. Null en lo que no va en ninguna. */
    val onFolder: (() -> Unit)? = null,
    /** Qué más pasa al dejarlo, si pasa algo más. */
    val stopNote: String? = null
)

/** Aire entre las piezas de un detalle. */
val DetailSpacing = 12.dp

/** El cartel con el que empieza un detalle: su color, el cuerpo de lo que trabaja (o la foto que le puso la persona) y lo que lleva escrito. */
class DetailPoster(
    val color: Color, val body: BodyWork? = null, val kind: RoutineKind = RoutineKind.Full, val imageUrl: String? = null,
    /** Con él, el cuerpo se toca y se da la vuelta. */
    val touch: BodyTouch? = null, val onTurn: () -> Unit = {},
    /** De qué rutina es, para llegar creciendo desde su tarjeta. */
    val look: RoutineLook? = null,
    val content: @Composable ColumnScope.() -> Unit
)

/**
 * La estructura que comparten los detalles de rutina, plan semanal y programa. Con [poster], empieza con un cartel que llega hasta
 * arriba y lo demás va en un panel que lo tapa al subir; sin él, son tarjetas sobre el fondo de la app.
 */
@Composable
fun DetailScaffold(
    title: String,
    isLoading: Boolean,
    error: String?,
    isFavorite: Boolean,
    actions: DetailActions,
    /** Los planes que lo incluyen: se avisa antes de borrarlo. */
    usedIn: List<String>,
    shareState: ShareState?,
    onShareDismiss: () -> Unit,
    onBack: () -> Unit,
    bottomButton: @Composable () -> Unit,
    poster: DetailPoster? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var stopping by rememberSaveable { mutableStateOf(false) }
    val bar = remember { PosterBar() }
    ConfigureTopBar(
        title = title,
        onBackClick = onBack,
        actions = if (isLoading || error != null) emptyList() else listOf(TopBarAction(stringResource(R.string.common_edit), UiIcons.Edit, actions.onEdit), TopBarAction(stringResource(R.string.common_share), UiIcons.Share, actions.onShare)),
        menuItems = listOfNotNull(
            TopBarMenuItem(stringResource(R.string.detail_duplicate), actions.onDuplicate, UiIcons.Copy),
            actions.onColor?.let { TopBarMenuItem(stringResource(R.string.routine_color), it, UiIcons.Palette) },
            actions.onFolder?.let { TopBarMenuItem(stringResource(R.string.folder_move), it, UiIcons.Layers) },
            TopBarMenuItem(
                stringResource(if (isFavorite) R.string.detail_remove_favorite else R.string.detail_add_favorite),
                actions.onToggleFavorite,
                if (isFavorite) UiIcons.HeartFilled else UiIcons.Heart
            ),
            actions.onPause?.let { TopBarMenuItem(stringResource(R.string.program_pause), it, UiIcons.Pause) },
            actions.onStop?.let { TopBarMenuItem(stringResource(R.string.detail_stop), { stopping = true }, UiIcons.Close) },
            TopBarMenuItem(stringResource(R.string.common_delete), { confirmDelete = true }, UiIcons.Trash, LionTheme.colors.NegativeText)
        ),
        poster = bar.takeIf { poster != null && !isLoading && error == null }
    )
    ShareResult(shareState, onShareDismiss)
    if (confirmDelete) {
        LionConfirmSheet(
            title = stringResource(R.string.detail_delete_title),
            message = if (usedIn.isEmpty()) stringResource(R.string.detail_delete_message)
            else stringResource(R.string.detail_delete_used_message, usedIn.joinToString(", ")),
            confirmText = stringResource(R.string.common_delete),
            onConfirm = { confirmDelete = false; actions.onDelete() },
            onDismissRequest = { confirmDelete = false },
            icon = UiIcons.Trash,
            destructive = true
        )
    }

    if (stopping) StopSheet(actions.stopNote, { stopping = false }, { stopping = false; actions.onStop?.invoke(it) })

    Box(Modifier.fillMaxSize()) {
        when {
            error != null -> LionEmpty(
                icon = UiIcons.Search,
                title = stringResource(R.string.detail_missing_title),
                message = error,
                hero = true,
                modifier = Modifier.align(Alignment.Center)
            ) { LionButton(stringResource(R.string.train_go_back), onBack) }

            isLoading -> LionSpinner(Modifier.align(Alignment.Center), size = LionSize.Loader)

            poster != null -> PosterPage(poster, bar, bottomButton, content)

            else -> {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = LionSpace.x16),
                    verticalArrangement = Arrangement.spacedBy(DetailSpacing)
                ) {
                    Spacer(Modifier.height((LionTheme.tokens.topBar.height + LionTheme.tokens.topBar.gap).dp - DetailSpacing)) // La barra superior flota encima
                    content()
                    Spacer(Modifier.navigationBarsPadding().height(LionSpace.action))
                }
                BottomAction(Modifier.align(Alignment.BottomCenter), button = bottomButton)
            }
        }
    }
}

/** El cartel detrás y, subiendo por encima, el panel con el resto. */
@Composable
private fun BoxScope.PosterPage(poster: DetailPoster, bar: PosterBar, bottomButton: @Composable () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val scroll = rememberScrollState()
    val tokens = LionTheme.tokens
    val panel = LionTheme.colors.CardBackground
    val ground = poster.color.asGround()
    val corners = tokens.poster.radius.dp.let { RoundedCornerShape(topStart = it, topEnd = it) }
    val barBottom = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + tokens.topBar.height.dp
    val posterHeight = remember { mutableIntStateOf(0) }
    val barPx = with(LocalDensity.current) { barBottom.roundToPx() }
    LaunchedEffect(barPx) { snapshotFlow { scroll.value < posterHeight.intValue - barPx || posterHeight.intValue == 0 }.collect { bar.isOver = it } }

    // Llena la pantalla: quieto no tiene esquinas, y las de la tarjeta de la que sale se van cerrando por el camino
    val move = rememberPosterMove(poster.look, BodyPose(tokens.poster.body.dp, 0.76f, 0.52f, barBottom + LionSpace.x8))
    BoxWithConstraints(Modifier.fillMaxSize().background(panel)) {
        val screen = constraints.maxHeight
        Layout(
            content = {
                Box(Modifier.travels(poster.look, move).background(ground)) {
                    if (poster.imageUrl != null) {
                        AsyncImage(poster.imageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
                        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(LionTheme.colors.Ink.copy(alpha = LionVeil.Medium), LionTheme.colors.Ink.copy(alpha = 0.7f)))))
                    } else if (poster.body?.isEmpty == false) {
                        if (poster.touch != null) TouchPoster(poster.body, move.pose, poster.touch, kind = poster.kind, tone = poster.color, isMoving = move.isMoving)
                        else BodyPoster(poster.body, move.pose, kind = poster.kind, isMoving = move.isMoving, tone = poster.color)
                        // Lo escrito va a la izquierda: que un músculo en blanco no lo deje sin leer
                        Box(Modifier.matchParentSize().background(Brush.horizontalGradient(0f to ground, 0.38f to ground.copy(alpha = LionVeil.Dense), 0.62f to ground.copy(alpha = 0f))))
                        if (poster.touch != null) PosterButton(
                            UiIcons.Turn, stringResource(R.string.detail_turn_body), poster.onTurn, Modifier.align(Alignment.BottomEnd).staysWith(move).padding(end = LionSpace.x14, bottom = tokens.poster.radius.dp + LionSpace.x14)
                        )
                    }
                }
                val over = if (poster.look != null) Modifier.overTravel(move) else Modifier
                Column(over.padding(start = LionSpace.x20, end = LionSpace.x20, top = barBottom + LionSpace.x12, bottom = LionSpace.x28), content = poster.content)
                // Aquí dentro ya se está sobre una superficie, como en una tarjeta
                val rise: GraphicsLayerScope.() -> Float = { (screen - posterHeight.intValue).toFloat() }
                CompositionLocalProvider(LocalCardDepth provides 1) {
                    Column(
                        (if (poster.look != null) Modifier.risesOver(move, distance = rise) else Modifier).solid(panel, corners).then(if (poster.look != null) Modifier.waitsInside(move, rise) else Modifier)
                            .padding(horizontal = LionSpace.x18).padding(top = LionSpace.x20),
                        verticalArrangement = Arrangement.spacedBy(DetailSpacing)
                    ) {
                        content()
                        Spacer(Modifier.navigationBarsPadding().height(LionSpace.action))
                    }
                }
            },
            modifier = Modifier.verticalScroll(scroll)
        ) { (back, front, sheet), constraints ->
            val width = constraints.maxWidth
            val words = front.measure(Constraints(minWidth = width, maxWidth = width))
            // El color sigue por debajo de las esquinas del panel
            val color = back.measure(Constraints.fixed(width, words.height + tokens.poster.radius.dp.roundToPx()))
            val rest = sheet.measure(Constraints(minWidth = width, maxWidth = width, minHeight = (screen - words.height).coerceAtLeast(0)))
            posterHeight.intValue = words.height
            layout(width, words.height + rest.height) {
                color.place(0, 0)
                words.place(0, 0)
                rest.place(0, words.height)
            }
        }
        // Por encima del panel también mientras viajan: si no, aparecía, lo tapaba y volvía
        BottomAction(Modifier.align(Alignment.BottomCenter).then(if (poster.look != null) Modifier.risesOver(move, above = true) { size.height } else Modifier), panel, bottomButton)
    }
}

@Composable
private fun StopSheet(note: String?, onDismiss: () -> Unit, onStop: (String?) -> Unit) {
    var reason by rememberSaveable { mutableStateOf("") }
    LionSheet(onDismiss, title = stringResource(R.string.detail_stop_title), subtitle = note ?: stringResource(R.string.detail_stop_message)) {
        LionTextField(
            reason, { reason = it.take(200) }, placeholder = stringResource(R.string.detail_stop_hint),
            singleLine = false, minLines = 2
        )
        Spacer(Modifier.height(LionSpace.x16))
        LionButton(stringResource(R.string.detail_stop), { onStop(reason.trim().ifBlank { null }) }, Modifier.fillMaxWidth(), LionButtonStyle.Danger)
    }
}

/** El botón principal, fijo abajo; el contenido se desvanece detrás. */
@Composable
fun BottomAction(modifier: Modifier = Modifier, background: Color = LionTheme.colors.Background, button: @Composable () -> Unit) {
    Box(
        modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(0f to background.copy(alpha = 0f), 0.45f to background.copy(alpha = 0.92f), 1f to background))
            .padding(start = LionSpace.x16, end = LionSpace.x16, top = LionSpace.x32, bottom = LionSpace.x16)
            .navigationBarsPadding()
    ) { button() }
}

@Composable
private fun ShareResult(state: ShareState?, onDismiss: () -> Unit) {
    val toasts = LocalToasts.current
    val navigator = LocalNavigator.current
    when (state) {
        ShareState.Creating, is ShareState.Ready -> QrCodeDialog((state as? ShareState.Ready)?.qr, onDismiss)
        ShareState.NeedsAccount -> LionConfirmSheet(
            title = stringResource(R.string.share_account_title),
            message = stringResource(R.string.share_account_message),
            confirmText = stringResource(R.string.settings_sign_in),
            onConfirm = { onDismiss(); navigator.navigate(Screen.Login) },
            onDismissRequest = onDismiss,
            icon = UiIcons.Share
        )
        ShareState.Failed -> {
            val message = stringResource(R.string.detail_share_error)
            LaunchedEffect(Unit) {
                toasts.show(message, LionTone.Warning)
                onDismiss()
            }
        }
        null -> Unit
    }
}

class DetailStat(val label: String, val value: String, val unit: String? = null, val icon: ImageVector? = null)

@Composable
fun DetailStats(vararg stats: DetailStat) {
    Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        stats.forEach {
            StatCell(it.label, it.value, Modifier.weight(1f), it.unit, it.icon, color = LionTheme.colors.CardBackground)
        }
    }
}

/** Junta los músculos por su grupo en español: "quads" y "glutes" son "Piernas". */
fun groupMuscles(muscles: Map<String, Float>): Map<String, Float> =
    muscles.entries.groupBy(
        { (name, _) -> MuscleGroup.labelOf(name) },
        { it.value }
    ).mapValues { it.value.sum() }
