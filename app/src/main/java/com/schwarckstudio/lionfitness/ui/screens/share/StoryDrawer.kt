package com.schwarckstudio.lionfitness.ui.screens.share

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.ShareBack
import com.schwarckstudio.lionfitness.domain.logic.ShareData
import com.schwarckstudio.lionfitness.domain.logic.ShareLook
import com.schwarckstudio.lionfitness.domain.logic.SharePiece
import com.schwarckstudio.lionfitness.domain.logic.ShareSize
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.StoryItem
import com.schwarckstudio.lionfitness.domain.logic.StoryLayout
import com.schwarckstudio.lionfitness.domain.logic.resized
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.GroupPiece
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionColorPicker
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadio
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.fadingHorizontalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.share.Shrunk
import com.schwarckstudio.lionfitness.ui.components.share.StoryPage
import com.schwarckstudio.lionfitness.ui.components.share.StoryPiece
import com.schwarckstudio.lionfitness.ui.components.share.monthText
import com.schwarckstudio.lionfitness.ui.components.share.rememberShareInk
import com.schwarckstudio.lionfitness.ui.components.share.shareBack
import com.schwarckstudio.lionfitness.ui.components.share.shareWords
import com.schwarckstudio.lionfitness.ui.screens.training.components.TrainingPanel
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalLionColors
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor
import com.schwarckstudio.lionfitness.ui.theme.toHex
import com.schwarckstudio.lionfitness.ui.theme.toHsv
import com.schwarckstudio.lionfitness.util.appLocale
import dev.chrisbanes.haze.HazeState
import java.time.YearMonth

/** Qué se está cambiando en la hoja de abajo. */
internal enum class StoryTab(val title: Int) { Pieces(R.string.share_items), Back(R.string.share_tab_back), Layout(R.string.share_tab_layout), Size(R.string.share_tab_size) }

/**
 * La hoja de la que salen las piezas. Está en la misma pantalla que el lienzo, y no en su propia ventana, para que una pieza se pueda
 * arrastrar de una al otro sin levantar el dedo: mientras se lleva, la hoja se aparta.
 */
@Composable
internal fun StoryDrawer(
    tab: StoryTab?, onTab: (StoryTab?) -> Unit, editor: StoryEditor, state: ShareUiState, data: ShareData, own: Color, photo: ImageBitmap?, behind: HazeState, modifier: Modifier,
    whereOnPage: (Offset) -> Offset?, isTrash: (Offset) -> Boolean, onLook: (ShareLook) -> Unit, onMonth: (YearMonth) -> Unit, onPhotoBack: () -> Unit, onPhotoItem: () -> Unit, onWrite: () -> Unit
) {
    val motion = LionTheme.tokens.motion
    val isUp = tab != null && !editor.isCarrying
    val shown by animateFloatAsState(if (isUp) 1f else 0f, spring(motion.slideDamping, motion.slideStiffness), label = "drawer")
    // La última que se vio: mientras baja no se queda en blanco
    var last by remember { mutableStateOf(StoryTab.Pieces) }
    if (tab != null) last = tab
    if (tab == null && shown == 0f) return
    val height = LocalConfiguration.current.screenHeightDp.dp * 0.52f
    TrainingPanel(modifier.padding(horizontal = LionSpace.x10).graphicsLayer { translationY = (1f - shown) * (size.height + SlideRoom.toPx()); alpha = shown.coerceIn(0f, 1f) }, scrolls = false, behind = behind) {
        LionTabs(StoryTab.entries.map { stringResource(it.title) }, last.ordinal, { onTab(StoryTab.entries[it]) })
        Spacer(Modifier.height(LionSpace.x12))
        key(last) {
            Column(Modifier.fillMaxWidth().heightIn(max = height).fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                when (last) {
                    StoryTab.Pieces -> Pieces(editor, state, data, own, whereOnPage, isTrash, onMonth, onPhotoItem, onWrite) { onTab(null) }
                    StoryTab.Back -> Backs(editor.look, own, photo != null, onLook, onPhotoBack)
                    StoryTab.Layout -> Layouts(editor.look, data, own, photo) { layout -> editor.clear(); onLook(editor.look.copy(items = layout.arrange(data, editor.look.size))) }
                    StoryTab.Size -> Sizes(editor.look) { onLook(editor.look.resized(it, data)) }
                }
            }
        }
    }
}

private val SlideRoom = 40.dp
private val TileHeight = 84.dp

/** Lo que se puede poner. Un toque lo deja en el centro; mantenerlo pulsado lo levanta para soltarlo donde se quiera. */
@Composable
private fun Pieces(
    editor: StoryEditor, state: ShareUiState, data: ShareData, own: Color, whereOnPage: (Offset) -> Offset?, isTrash: (Offset) -> Boolean, onMonth: (YearMonth) -> Unit,
    onPhotoItem: () -> Unit, onWrite: () -> Unit, onDone: () -> Unit
) {
    if (data.topic == ShareTopic.Month && state.months.size > 1) Row(Modifier.fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        state.months.take(MostMonths).forEach { month -> LionChip(monthText(month, appLocale), month == data.month, { onMonth(month) }) }
    }
    val words = shareWords(data)
    val tileLook = remember(editor.look.thing, editor.look.span) { ShareLook(thing = editor.look.thing, span = editor.look.span) }
    val ink = rememberShareInk(tileLook, own)
    val possible = SharePiece.entries.filter { it.isIn(data) }
    val used = editor.items.mapNotNull { it.piece }.toSet()
    val name = state.person
    Text(stringResource(R.string.share_drag_hint), Modifier.padding(horizontal = LionSpace.x4), LionTheme.colors.TextSecondary, style = LionType.secondary)
    TileGrid(possible.size + 2 + if (name != null) 1 else 0) { index ->
        when {
            index < possible.size -> {
                val piece = possible[index]
                PieceTile(piece.label, ink.accent, isUsed = piece in used, { StoryItem(0, piece, scale = if (piece == SharePiece.Body) 0.7f else 1f) }, editor, whereOnPage, isTrash, onDone) {
                    CompositionLocalProvider(LocalLionColors provides ink.colors, LocalAppearance provides LocalAppearance.current.copy(saver = false)) { StoryPiece(piece, data, tileLook, words, ink.panel) }
                }
            }
            index == possible.size -> ActionTile(stringResource(R.string.share_text_piece), onWrite) { Text("Aa", style = LionType.headline, color = LionTheme.colors.TextPrimary) }
            index == possible.size + 1 -> ActionTile(stringResource(R.string.share_photo_piece), onPhotoItem) { Icon(UiIcons.Image, null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(LionIcon.Large)) }
            else -> PieceTile(stringResource(R.string.share_name_piece), ink.accent, isUsed = false, { StoryItem(0, text = name) }, editor, whereOnPage, isTrash, onDone) {
                Text(name.orEmpty(), style = LionType.hero, color = ink.colors.TextPrimary)
            }
        }
    }
}

private const val MostMonths = 12
private const val TileColumns = 3

@Composable
private fun TileGrid(count: Int, tile: @Composable RowScope.(Int) -> Unit) {
    (0 until count).chunked(TileColumns).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            row.forEach { tile(it) }
            repeat(TileColumns - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun RowScope.PieceTile(
    label: String, color: Color, isUsed: Boolean, item: () -> StoryItem, editor: StoryEditor, whereOnPage: (Offset) -> Offset?, isTrash: (Offset) -> Boolean, onDone: () -> Unit, content: @Composable () -> Unit
) {
    var here by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val haptics = rememberLionHaptics()
    val make by rememberUpdatedState(item)
    val where by rememberUpdatedState(whereOnPage)
    val trash by rememberUpdatedState(isTrash)
    val done by rememberUpdatedState(onDone)
    Tile(
        label, Modifier.onGloballyPositioned { here = it }.pointerInput(editor) {
            var finger = Offset.Zero
            detectDragGesturesAfterLongPress(
                onDragStart = { at ->
                    finger = here?.localToWindow(at) ?: at
                    where(finger)?.let { to -> haptics.tap(); editor.lift(editor.add(make(), to.x.coerceIn(0f, 1f), to.y.coerceIn(0f, 1f)), isNew = true) }
                },
                onDrag = { change, step ->
                    change.consume()
                    finger += step
                    if (editor.isCarrying) editor.carry(step, isOverTrash = trash(finger))
                },
                onDragEnd = { if (editor.isCarrying) { editor.drop(); done() } },
                onDragCancel = { if (editor.isCarrying) { editor.drop(); done() } }
            )
        }, { editor.add(make()); done() }
    ) { Box(Modifier.fillMaxSize().background(color).alpha(if (isUsed) UsedAlpha else 1f).padding(LionSpace.x10)) { Shrunk(Modifier.fillMaxSize(), content = content) } }
}

/** Lo que ya está puesto se apaga, pero se puede volver a poner. */
private const val UsedAlpha = 0.45f

@Composable
private fun RowScope.ActionTile(label: String, onClick: () -> Unit, content: @Composable () -> Unit) =
    Tile(label, Modifier, onClick) { Box(Modifier.fillMaxSize().background(LionTheme.colors.Cell), contentAlignment = Alignment.Center) { content() } }

@Composable
private fun RowScope.Tile(label: String, modifier: Modifier, onClick: () -> Unit, isChosen: Boolean? = null, height: Dp = TileHeight, content: @Composable () -> Unit) {
    val edge = if (isChosen == true) Modifier.border(3.dp, LionTheme.colors.Primary, LionShapes.Card) else Modifier.border(1.dp, LionTheme.colors.Hairline, LionShapes.Card)
    Column(
        modifier.weight(1f).pressable(onClick).semantics(mergeDescendants = true) { if (isChosen != null) selected = isChosen }, verticalArrangement = Arrangement.spacedBy(LionSpace.x6),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.fillMaxWidth().height(height).clip(LionShapes.Card).then(edge)) { content() }
        Text(label, style = LionType.control.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}

/** El fondo: el color de la rutina, los de siempre, una foto, otro color o nada. */
@Composable
private fun Backs(look: ShareLook, own: Color, hasPhoto: Boolean, onLook: (ShareLook) -> Unit, onPhoto: () -> Unit) {
    var mixing by remember { mutableStateOf(false) }
    val colors = LionTheme.colors
    val kinds = listOf(RoutineKind.Push, RoutineKind.Pull, RoutineKind.Legs, RoutineKind.Core, RoutineKind.Full).map { it.color }.filter { it != own }
    val names = mapOf(colors.RoutinePush to R.string.share_blue, colors.RoutinePull to R.string.share_purple, colors.RoutineLegs to R.string.share_orange, colors.RoutineCore to R.string.share_green, colors.RoutineFull to R.string.share_pink)
    val plain = look.copy(back = ShareBack.Accent, accent = null)
    val options = listOf(stringResource(R.string.share_color_routine) to plain, ShareBack.Night.label to look.copy(back = ShareBack.Night, accent = null), ShareBack.Paper.label to look.copy(back = ShareBack.Paper, accent = null)) +
        kinds.map { stringResource(names[it] ?: R.string.share_color) to look.copy(back = ShareBack.Accent, accent = it.toHex()) } +
        listOf(ShareBack.Gradient.label to look.copy(back = ShareBack.Gradient, accent = null), ShareBack.Clear.label to look.copy(back = ShareBack.Clear))
    TileGrid(options.size) { index ->
        val (label, option) = options[index]
        val ink = rememberShareInk(option, own)
        val isChosen = look.back == option.back && (look.back == ShareBack.Clear || look.accent == option.accent)
        Tile(label, Modifier, { onLook(option) }, isChosen, BackHeight) { Box(Modifier.fillMaxSize().background(colors.Track).shareBack(option.back, ink, null)) }
    }
    LionButtonGroup(
        listOf(
            GroupPiece(onPhoto, stringResource(R.string.share_photo), UiIcons.Image, active = look.back == ShareBack.Photo),
            GroupPiece({ mixing = true }, stringResource(R.string.share_color_other), UiIcons.Palette, active = look.back == ShareBack.Accent && look.accent != null && kinds.none { it.toHex() == look.accent })
        ), Modifier.fillMaxWidth(), size = LionButtonSize.Large, fill = true
    )
    if ((look.back == ShareBack.Photo && hasPhoto) || look.back == ShareBack.Clear) LionTabs(
        listOf(stringResource(R.string.share_ink_light), stringResource(R.string.share_ink_dark)), if (look.darkInk) 1 else 0, { onLook(look.copy(darkInk = it == 1)) }
    )
    if (look.back == ShareBack.Clear) Text(stringResource(R.string.share_clear_note), Modifier.padding(horizontal = LionSpace.x4), LionTheme.colors.TextSecondary, style = LionType.secondary)
    if (mixing) {
        val start = look.accent?.let(::parseHexColor) ?: own
        var hsv by remember { mutableStateOf(start.toHsv()) }
        LionSheet({ mixing = false }, title = stringResource(R.string.share_color_other)) {
            LionColorPicker(hsv, { hsv = it })
            Spacer(Modifier.height(LionSpace.x18))
            LionButton(stringResource(R.string.settings_accent_use), { onLook(look.copy(back = ShareBack.Accent, accent = hsv.toColor().toHex())); mixing = false }, Modifier.fillMaxWidth(), icon = UiIcons.Check)
        }
    }
}

private val BackHeight = 68.dp

/** Tres maneras de colocarlo todo, con lo de verdad. Elegir una reemplaza lo que hay; se puede deshacer. */
@Composable
private fun Layouts(look: ShareLook, data: ShareData, own: Color, photo: ImageBitmap?, onPick: (StoryLayout) -> Unit) = Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    StoryLayout.entries.forEach { layout ->
        val items = remember(layout, data, look.size) { layout.arrange(data, look.size) }
        Column(
            Modifier.weight(1f).pressable({ onPick(layout) }).semantics(mergeDescendants = true) { selected = look.items?.let { it == items } ?: (layout == StoryLayout.Poster) }, verticalArrangement = Arrangement.spacedBy(LionSpace.x6),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Shrunk(Modifier.fillMaxWidth().aspectRatio(StoryLayout.WIDTH / StoryLayout.heightOf(look.size)).clip(LionShapes.Tile), asPage = true) { StoryPage(look, items, data, photo, own) }
            Text(layout.label, style = LionType.control.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
        }
    }
}

@Composable
private fun Sizes(look: ShareLook, onPick: (ShareSize) -> Unit) = Column {
    ShareSize.entries.forEach { size ->
        val isChosen = size == look.size
        Row(
            Modifier.fillMaxWidth().pressable({ onPick(size) }, scaleDown = LionTheme.tokens.motion.pressWide).semantics(mergeDescendants = true) { selected = isChosen }.heightIn(min = SizeRow).padding(horizontal = LionSpace.x4),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)
        ) {
            Box(Modifier.width(ShapeSide), contentAlignment = Alignment.Center) {
                val ratio = if (size.fits) 1.5f else size.width / size.height.toFloat()
                val shape = LionShapes.Tile
                val color = LionTheme.colors.TextPrimary
                Box(Modifier.size(ShapeSide * minOf(ratio, 1f), ShapeSide * minOf(1f / ratio, 1f)).clip(RoundedShape).then(if (size.fits) Modifier.border(2.dp, color, RoundedShape) else Modifier.background(color)))
            }
            Column(Modifier.weight(1f)) {
                Text(size.label, style = LionType.title, color = LionTheme.colors.TextPrimary)
                Text(stringResource(size.note), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            }
            LionRadio(isChosen)
        }
    }
}

private val SizeRow = 58.dp
private val ShapeSide = 40.dp
private val RoundedShape = androidx.compose.foundation.shape.RoundedCornerShape(7.dp)

private val ShareSize.note: Int
    get() = when (this) {
        ShareSize.Story -> R.string.share_size_story_note
        ShareSize.Reel -> R.string.share_size_reel_note
        ShareSize.Post -> R.string.share_size_post_note
        ShareSize.Square -> R.string.share_size_square_note
        ShareSize.Sticker -> R.string.share_size_sticker_note
    }
