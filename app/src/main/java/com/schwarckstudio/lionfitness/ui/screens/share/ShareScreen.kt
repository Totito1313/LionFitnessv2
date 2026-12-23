package com.schwarckstudio.lionfitness.ui.screens.share

import com.schwarckstudio.lionfitness.ui.components.exercises.routineColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Color
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.ShareBack
import com.schwarckstudio.lionfitness.domain.logic.ShareData
import com.schwarckstudio.lionfitness.domain.logic.ShareLook
import com.schwarckstudio.lionfitness.domain.logic.SharePiece
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.StoryItem
import com.schwarckstudio.lionfitness.domain.logic.StoryLayout
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LionToolbar
import com.schwarckstudio.lionfitness.ui.components.kit.LionToolbarDivider
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.share.ShareCanvas
import com.schwarckstudio.lionfitness.ui.components.share.ShareCapture
import com.schwarckstudio.lionfitness.ui.components.share.StoryPage
import com.schwarckstudio.lionfitness.ui.components.share.copyImage
import com.schwarckstudio.lionfitness.ui.components.share.readPhoto
import com.schwarckstudio.lionfitness.ui.components.share.saveToGallery
import com.schwarckstudio.lionfitness.ui.components.share.shareImage
import com.schwarckstudio.lionfitness.ui.components.share.shareText
import com.schwarckstudio.lionfitness.ui.components.share.shareWords
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import java.time.YearMonth
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch

/** Lo que se va a compartir, como una historia: el lienzo a pantalla entera y todo se pone, se mueve y se quita con el dedo. */
@Composable
fun ShareScreen(topic: ShareTopic, id: String?, viewModel: ShareViewModel = hiltViewModel()) {
    var month by rememberSaveable { mutableStateOf<String?>(null) }
    val subject = ShareSubject(topic, month ?: id)
    LaunchedEffect(subject) { viewModel.show(subject) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val data = state.data
    // Lo que quede de otro tema no se enseña ni un momento
    val isOther = state.subject?.topic != topic || (topic != ShareTopic.Month && state.subject != subject)
    if (isOther || data == null) {
        // Mientras llega no se pone nada: el lienzo no lleva barra, y la que se pusiera se quedaría encima
        if (isOther) return
        ConfigureTopBar(stringResource(R.string.common_share), onBackClick = { navigator.back() })
        Box(Modifier.fillMaxSize().padding(barsPadding()), contentAlignment = Alignment.Center) {
            LionEmpty(UiIcons.Share, stringResource(R.string.share_empty_title), stringResource(R.string.share_empty_message), hero = true)
        }
        return
    }
    Editor(state, data, StoryActions(viewModel::change, viewModel::mark, viewModel::drag, viewModel::keep), viewModel::undo) { month = it.toString() }
}

/** Qué se está escribiendo: un texto que ya estaba o, con [id] a cero, uno nuevo. */
internal data class Writing(val id: Int, val item: StoryItem)

@Composable
private fun Editor(state: ShareUiState, data: ShareData, actions: StoryActions, onUndo: () -> Unit, onMonth: (YearMonth) -> Unit) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val toasts = LocalToasts.current
    val scope = rememberCoroutineScope()
    val look = state.look
    val editor = remember { StoryEditor(actions) }
    editor.show(look, data)
    val own = routineColor(data.ownColor, remember(data.work) { kindOf(listOf(data.work to 1)) })
    val capture = remember { ShareCapture() }
    var drawer by rememberSaveable { mutableStateOf<StoryTab?>(null) }
    var writing by remember { mutableStateOf<Writing?>(null) }
    var picking by remember { mutableStateOf(false) }
    var comparing by remember { mutableStateOf(false) }

    var photoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val photo by produceState<ImageBitmap?>(null, photoUri) { value = photoUri?.let { context.readPhoto(it) } }
    val pickBack = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            photoUri = uri
            actions.onChange(editor.look.copy(back = ShareBack.Photo))
        }
    }
    val pickSticker = rememberLauncherForActivityResult(PickVisualMedia()) { uri -> if (uri != null) editor.add(StoryItem(0, photo = uri.toString())) }
    val images = PickVisualMediaRequest(PickVisualMedia.ImageOnly)

    // Qué se está haciendo con la imagen, para no pedirla dos veces
    var busy by remember { mutableStateOf(false) }
    val words = shareWords(data)
    val file = "LionFitness ${words.title}".replace(Regex("[^\\p{L}\\p{N} -]"), "").trim()
    val failed = stringResource(R.string.share_failed)
    fun use(done: String?, action: suspend (ImageBitmap) -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                val whole = capture.image()
                action(if (look.size.fits) editor.bounds()?.let(whole::cutTo) ?: whole else whole)
                if (done != null) toasts.show(done, LionTone.Success)
            } catch (stopped: CancellationException) {
                // Pedirla y que no llegue también se cancela así: solo se calla si la pantalla se fue
                if (stopped !is TimeoutCancellationException) throw stopped
                toasts.show(failed, LionTone.Danger)
            } catch (_: Exception) {
                toasts.show(failed, LionTone.Danger)
            } finally {
                busy = false
            }
        }
    }

    BackHandler(drawer != null || writing != null || editor.selected != StoryEditor.NONE) {
        if (writing != null) writing = null else if (drawer != null) drawer = null else editor.clear()
    }

    val density = LocalDensity.current
    var root by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var page by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val trashRadius = with(density) { TrashReach.toPx() }
    val trashUp = with(density) { TrashUp.toPx() }
    // La papelera está al pie del lienzo, en el centro
    fun isTrash(at: Offset) = (at - Offset(editor.shown.width / 2f, editor.shown.height - trashUp)).getDistance() < trashRadius

    val bar = BarHeight + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(Modifier.fillMaxSize().background(LionTheme.colors.Background).onGloballyPositioned { root = it }) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            // Una historia llega hasta arriba y los botones van sobre ella; lo más corto se centra
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = LionSpace.x8), contentAlignment = if (StoryLayout.heightOf(look.size) > TallFrom) Alignment.TopCenter else Alignment.Center) {
                Box(Modifier.onSizeChanged { editor.shown = it }.onGloballyPositioned { page = it }) {
                    ShareCanvas(capture, Modifier.clip(LionShapes.Card).then(if (look.back == ShareBack.Clear) Modifier.checkered(look.darkInk) else Modifier)) {
                        StoryPage(look, editor.items, data, photo, own, onMeasured = editor::measured)
                    }
                    StoryOverlay(editor, ::isTrash, Modifier.matchParentSize()) { hit ->
                        drawer = null
                        when {
                            hit == null -> editor.clear()
                            hit.id == editor.selected && hit.text != null -> writing = Writing(hit.id, hit)
                            else -> editor.select(hit.id)
                        }
                    }
                    Trash(editor, Modifier.align(Alignment.BottomCenter).padding(bottom = TrashUp - TrashSize / 2))
                }
            }
            Box(Modifier.fillMaxWidth().height(BarHeight), contentAlignment = Alignment.Center) {
                val motion = LionTheme.tokens.motion
                AnimatedContent(
                    editor.selected != StoryEditor.NONE && drawer == null, transitionSpec = { fadeIn(tween(motion.short)) togetherWith fadeOut(tween(motion.quick)) }, contentAlignment = Alignment.Center, label = "bar"
                ) { isChosen ->
                    if (isChosen) ItemToolbar(editor, onWrite = { writing = Writing(it.id, it) }, onCompare = { comparing = true })
                    else Row(Modifier.padding(horizontal = LionSpace.x16), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
                        val pieces = stringResource(R.string.share_items)
                        val icon = if (drawer == null) UiIcons.Plus else UiIcons.ChevronDown
                        val toggle = { drawer = if (drawer == null) StoryTab.Pieces else null }
                        // Con la letra grande en un teléfono estrecho, lo que no se corta es «Compartir»
                        if (LocalConfiguration.current.screenWidthDp < RoomForWords * density.fontScale) LionIconButton(icon, pieces, toggle)
                        else LionButton(pieces, toggle, style = LionButtonStyle.Secondary, icon = icon)
                        val saved = stringResource(R.string.share_saved)
                        val copied = stringResource(R.string.share_copied)
                        LionSplitButton(
                            stringResource(R.string.common_share), { use(null) { context.shareImage(it, file) } }, stringResource(R.string.share_more_ways), Modifier.weight(1f), UiIcons.Share, fill = true, enabled = !busy
                        ) { close ->
                            LionDropdownMenuItem(stringResource(R.string.share_save), { close(); use(saved) { context.saveToGallery(it, file) } }, icon = UiIcons.Save)
                            LionDropdownMenuItem(stringResource(R.string.share_copy), { close(); use(copied) { context.copyImage(it, file) } }, icon = UiIcons.Copy)
                            LionDropdownMenuItem(stringResource(R.string.share_as_text), { close(); context.shareText(words.plain()) }, icon = UiIcons.Note)
                            if (look != ShareLook()) LionDropdownMenuItem(stringResource(R.string.share_reset), { close(); editor.clear(); actions.onChange(ShareLook()) }, icon = UiIcons.Undo)
                        }
                    }
                }
            }
        }
        StoryTools(
            state.canUndo, isHidden = editor.isCarrying, onClose = { navigator.back() }, onUndo = onUndo, onWrite = { writing = Writing(StoryEditor.NONE, StoryItem(StoryEditor.NONE, text = "")) },
            onSticker = { picking = true }, onPhoto = { pickSticker.launch(images) }, onBack = { editor.clear(); drawer = StoryTab.Back }
        )
        StoryDrawer(
            drawer, { drawer = it }, editor, state, data, own, photo, Modifier.align(Alignment.BottomCenter).padding(bottom = bar),
            // Dónde está el dedo, en partes del lienzo
            whereOnPage = { at -> page?.takeIf { it.isAttached }?.let { it.windowToLocal(at) }?.let { Offset(it.x / editor.shown.width, it.y / editor.shown.height) } },
            isTrash = { at -> page?.takeIf { it.isAttached }?.windowToLocal(at)?.let(::isTrash) == true },
            onLook = actions.onChange, onMonth = onMonth, onPhotoBack = { pickBack.launch(images) }, onPhotoItem = { drawer = null; pickSticker.launch(images) },
            onWrite = { drawer = null; writing = Writing(StoryEditor.NONE, StoryItem(StoryEditor.NONE, text = "")) }
        )
        writing?.let { now ->
            StoryWriter(now.item, onDone = { done ->
                writing = null
                val isEmpty = done.text.isNullOrBlank()
                when {
                    now.id == StoryEditor.NONE -> if (!isEmpty) editor.add(done, y = FreeSpot)
                    isEmpty -> editor.remove(now.id)
                    else -> editor.change(now.id) { done }
                }
            })
        }
    }
    if (picking) StickerSheet({ picking = false }) { picking = false; editor.add(StoryItem(0, sticker = it)) }
    if (comparing) CompareSheet(data.volumeKg, look.thing, { comparing = false }) { comparing = false; actions.onChange(editor.look.copy(thing = it)) }
}

private const val TallFrom = 600f
private const val RoomForWords = 340

/** Donde el cartel de fábrica deja más sitio. */
private const val FreeSpot = 0.57f
private val BarHeight = 76.dp
private val TrashSize = 60.dp
private val TrashUp = 56.dp
private val TrashReach = 64.dp

/** La imagen recortada a [box]: izquierda, arriba, derecha y abajo. */
private fun ImageBitmap.cutTo(box: List<Float>): ImageBitmap {
    val left = box[0].toInt().coerceIn(0, width - 1)
    val top = box[1].toInt().coerceIn(0, height - 1)
    return android.graphics.Bitmap.createBitmap(
        asAndroidBitmap(), left, top, (box[2].roundToInt() - left).coerceIn(1, width - left), (box[3].roundToInt() - top).coerceIn(1, height - top)
    ).asImageBitmap()
}

/** Lo de encima del lienzo que no sale en la imagen: los dedos, el marco de lo elegido, las guías y, para TalkBack, qué hay puesto. */
@Composable
private fun StoryOverlay(editor: StoryEditor, isTrash: (Offset) -> Boolean, modifier: Modifier, onTap: (StoryItem?) -> Unit) {
    val density = LocalDensity.current
    val least = with(density) { LionSpace.touch.toPx() }
    val tap by rememberUpdatedState(onTap)
    val trash by rememberUpdatedState(isTrash)
    val frame = LionTheme.colors.OnDark
    val edge = LionTheme.colors.Ink.copy(alpha = 0.35f)
    val guide = LionTheme.colors.Primary
    Box(
        modifier.pointerInput(editor) { editStory(editor, least, { trash(it) }) { tap(it) } }.drawBehind {
            val item = editor.chosen ?: return@drawBehind
            val box = editor.boxOf(item) ?: return@drawBehind
            val scale = editor.scale
            if (editor.isCarrying) {
                if (item.x == 0.5f) drawLine(guide, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), 1.5.dp.toPx())
                if (item.y == 0.5f) drawLine(guide, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 1.5.dp.toPx())
            }
            val pad = 6.dp.toPx()
            val at = Offset((box.x - box.width / 2) / scale - pad, (box.y - box.height / 2) / scale - pad)
            val area = Size(box.width / scale + pad * 2, box.height / scale + pad * 2)
            rotate(box.turn, Offset(box.x / scale, box.y / scale)) {
                drawRoundRect(edge, at, area, CornerRadius(16.dp.toPx()), Stroke(4.dp.toPx()))
                drawRoundRect(frame, at, area, CornerRadius(16.dp.toPx()), Stroke(2.dp.toPx()))
            }
        }
    ) {
        val bigger = stringResource(R.string.share_bigger)
        val smaller = stringResource(R.string.share_smaller)
        val flip = stringResource(R.string.share_flip)
        val remove = stringResource(R.string.share_take_out)
        editor.items.forEach { item ->
            val box = editor.boxOf(item) ?: return@forEach
            val label = item.label()
            val (left, top, right, bottom) = box.bounds().map { it / editor.scale }
            Box(
                with(density) { Modifier.offset { IntOffset(left.roundToInt(), top.roundToInt()) }.size((right - left).toDp(), (bottom - top).toDp()) }.semantics {
                    contentDescription = label
                    selected = item.id == editor.selected
                    onClick { tap(item); true }
                    fun act(name: String, does: () -> Unit) = CustomAccessibilityAction(name) { editor.select(item.id); does(); true }
                    customActions = listOf(act(bigger) { editor.zoom(ZoomStep) }, act(smaller) { editor.zoom(1 / ZoomStep) }, act(flip, editor::flip), act(remove) { editor.remove(item.id) })
                }
            )
        }
    }
}

private const val ZoomStep = 1.15f

@Composable
private fun StoryItem.label(): String = piece?.label ?: text?.takeIf { it.isNotBlank() } ?: stringResource(if (photo != null) R.string.share_item_photo else R.string.share_item_sticker)

/** Aparece al llevar algo: soltarlo encima lo quita. */
@Composable
private fun Trash(editor: StoryEditor, modifier: Modifier) {
    val motion = LionTheme.tokens.motion
    AnimatedVisibility(editor.isCarrying, modifier, enter = fadeIn(tween(motion.short)) + scaleIn(initialScale = 0.6f), exit = fadeOut(tween(motion.quick)) + scaleOut(targetScale = 0.6f)) {
        val grows by animateFloatAsState(if (editor.overTrash) 1.25f else 1f, label = "trash")
        val fill by animateColorAsState(if (editor.overTrash) LionTheme.colors.DangerFill else LionTheme.colors.Ink.copy(alpha = 0.6f), label = "trashFill")
        Box(Modifier.size(TrashSize).scale(grows).clip(CircleShape).background(fill), contentAlignment = Alignment.Center) {
            Icon(UiIcons.Trash, stringResource(R.string.share_trash), tint = LionTheme.colors.OnDark, modifier = Modifier.size(LionIcon.Large))
        }
    }
}

/** Salir, deshacer y lo que se añade sin abrir nada. Va encima del lienzo y se aparta mientras se mueve algo. */
@Composable
private fun BoxScope.StoryTools(
    canUndo: Boolean, isHidden: Boolean, onClose: () -> Unit, onUndo: () -> Unit, onWrite: () -> Unit, onSticker: () -> Unit, onPhoto: () -> Unit, onBack: () -> Unit
) {
    val motion = LionTheme.tokens.motion
    val ink = LionTheme.colors.OnDark
    val glass = LionTheme.colors.Ink.copy(alpha = 0.42f)
    AnimatedVisibility(!isHidden, Modifier.align(Alignment.TopCenter), enter = fadeIn(tween(motion.short)), exit = fadeOut(tween(motion.quick))) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = LionSpace.x20, vertical = LionSpace.x12), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
            LionIconButton(UiIcons.Close, stringResource(R.string.kit_close), onClose, size = ToolSize, background = glass, tint = ink)
            if (canUndo) LionIconButton(UiIcons.Undo, stringResource(R.string.share_undo), onUndo, size = ToolSize, background = glass, tint = ink)
            Spacer(Modifier.weight(1f))
            Row(Modifier.clip(LionShapes.Pill).background(glass)) {
                val write = stringResource(R.string.share_write)
                Box(Modifier.pressable(onWrite).size(ToolSize).semantics { contentDescription = write }, contentAlignment = Alignment.Center) {
                    Text("Aa", style = LionType.title.copy(fontWeight = FontWeight.Bold), color = ink)
                }
                LionIconButton(UiIcons.Barbell, stringResource(R.string.share_stickers), onSticker, size = ToolSize, background = Color.Transparent, tint = ink)
                LionIconButton(UiIcons.Camera, stringResource(R.string.share_photo_sticker), onPhoto, size = ToolSize, background = Color.Transparent, tint = ink)
                LionIconButton(UiIcons.Drop, stringResource(R.string.share_background), onBack, size = ToolSize, background = Color.Transparent, tint = ink)
            }
        }
    }
}

private val ToolSize = 46.dp

/** Lo que se le puede hacer a lo elegido. */
@Composable
private fun ItemToolbar(editor: StoryEditor, onWrite: (StoryItem) -> Unit, onCompare: () -> Unit) {
    val item = editor.chosen ?: return
    val size = LionSize.Row
    val inks = storyInks()
    LionToolbar {
        LionIconButton(UiIcons.Minus, stringResource(R.string.share_smaller), { editor.zoom(1 / ZoomStep) }, size = size)
        LionIconButton(UiIcons.Plus, stringResource(R.string.share_bigger), { editor.zoom(ZoomStep) }, size = size)
        LionToolbarDivider()
        if (item.text != null) LionIconButton(UiIcons.Edit, stringResource(R.string.share_edit_text), { onWrite(item) }, size = size)
        if (item.piece == SharePiece.Volume) LionIconButton(UiIcons.Scale, stringResource(R.string.share_compare_with), onCompare, size = size)
        // Cada toque pasa al siguiente color
        if (item.sticker != null) LionIconButton(UiIcons.Drop, stringResource(R.string.share_color), { editor.change(item.id) { it.copy(ink = inks[(inks.indexOf(it.ink) + 1) % inks.size]) } }, size = size)
        LionIconButton(UiIcons.Layers, stringResource(R.string.share_flip), editor::flip, size = size)
        LionIconButton(UiIcons.Copy, stringResource(R.string.share_duplicate), editor::copy, size = size)
        LionToolbarDivider()
        LionIconButton(UiIcons.Trash, stringResource(R.string.share_take_out), { editor.remove() }, size = size, tint = LionTheme.colors.NegativeText)
    }
}

/** El tablero de siempre para lo transparente, claro u oscuro según lo que se escriba encima. No sale en la imagen. */
@Composable
private fun Modifier.checkered(darkInk: Boolean): Modifier {
    val base = if (darkInk) LionTheme.colors.OnDark else LionTheme.colors.Ink
    val one = base.copy(alpha = 0.12f)
    val other = base.copy(alpha = 0.6f)
    return drawBehind {
        val cell = CheckSize.toPx()
        drawRect(other)
        for (row in 0..(size.height / cell).toInt()) for (column in (row % 2)..(size.width / cell).toInt() step 2) {
            drawRect(one, Offset(column * cell, row * cell), Size(cell, cell))
        }
    }
}

private val CheckSize = 8.dp
