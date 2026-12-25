package com.schwarckstudio.lionfitness.ui.screens.share

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.statusBars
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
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
import com.schwarckstudio.lionfitness.ui.components.exercises.routineColor
import com.schwarckstudio.lionfitness.ui.components.kit.EmptyPage
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LionToolbar
import com.schwarckstudio.lionfitness.ui.components.kit.LionToolbarDivider
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.share.ShareCanvas
import com.schwarckstudio.lionfitness.ui.components.share.ShareCapture
import com.schwarckstudio.lionfitness.ui.components.share.StoryPage
import com.schwarckstudio.lionfitness.ui.components.share.StoryPull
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
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import java.time.YearMonth
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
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
        EmptyPage(UiIcons.Share, stringResource(R.string.share_empty_title), stringResource(R.string.share_empty_message), color = LionTheme.colors.RoutinePull)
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
    var inking by remember { mutableStateOf(false) }
    LaunchedEffect(editor.selected) { inking = false }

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

    val behind = remember { HazeState() }
    val density = LocalDensity.current
    var root by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var page by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var pageTop by remember { mutableStateOf(0.dp) }
    val trashRadius = with(density) { TrashReach.toPx() }
    val trashUp = with(density) { TrashUp.toPx() }
    // La papelera está al pie del lienzo, en el centro. Solo ella tira: sacar algo por un borde lo devuelve adonde se vea
    fun isTrash(at: Offset) = (at - Offset(editor.shown.width / 2f, editor.shown.height - trashUp)).getDistance() < trashRadius

    val haptics = rememberLionHaptics()
    LaunchedEffect(editor, haptics) {
        editor.onFeel = { feel ->
            when (feel) { StoryFeel.Lift -> haptics.tap(); StoryFeel.Snap -> haptics.tick(); StoryFeel.OnBin -> haptics.threshold(); StoryFeel.OffBin -> haptics.tick(); StoryFeel.Gone -> haptics.confirm() }
        }
    }
    // La papelera tira de lo que se le acerca: se encoge y queda justo encima, a punto de caer
    val sunk by animateFloatAsState(if (editor.overTrash) 1f else 0f, spring(LionTheme.tokens.motion.slideDamping, LionTheme.tokens.motion.slideStiffness), label = "sunk")
    val pull = if (!editor.isCarrying || editor.shown.height == 0) null else with(density) {
        StoryPull(editor.carried, Offset(editor.shown.width / 2f, editor.shown.height - trashUp - TrashSize.toPx() * 0.92f) * editor.scale, SunkSize.toPx() * editor.scale) { sunk }
    }
    // En un formato corto las herramientas quedan fuera del lienzo: van sobre el fondo de la app y no sobre la imagen
    val isTall = StoryLayout.heightOf(look.size) > TallFrom

    val bar = BarHeight + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(Modifier.fillMaxSize().background(LionTheme.colors.Background).onGloballyPositioned { root = it }) {
        Column(Modifier.fillMaxSize().hazeSource(behind).statusBarsPadding().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            // En medio de lo que queda libre, y en una historia los botones van sobre ella
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = LionSpace.x8), contentAlignment = Alignment.Center) {
                Box(Modifier.onSizeChanged { editor.shown = it }.onGloballyPositioned { page = it; pageTop = with(density) { it.positionInRoot().y.toDp() } }) {
                    ShareCanvas(capture, Modifier.clip(LionShapes.Card).then(if (look.back == ShareBack.Clear) Modifier.checkered(look.darkInk) else Modifier)) {
                        StoryPage(look, editor.items, data, photo, own, pull = pull, onMeasured = editor::measured)
                    }
                    StoryOverlay(editor, ::isTrash, { sunk }, Modifier.matchParentSize().clip(LionShapes.Card)) { hit ->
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
                val bottom = when {
                    writing != null -> StoryBar.None
                    editor.isCarrying -> StoryBar.Carrying
                    editor.selected == StoryEditor.NONE || drawer != null -> StoryBar.Share
                    inking -> StoryBar.Inks
                    else -> StoryBar.Tools
                }
                AnimatedContent(bottom, transitionSpec = { fadeIn(tween(motion.short)) togetherWith fadeOut(tween(motion.quick)) }, contentAlignment = Alignment.Center, label = "bar") { now ->
                    when (now) {
                        StoryBar.None -> Spacer(Modifier.fillMaxWidth())
                        StoryBar.Carrying -> Text(
                            stringResource(if (editor.overTrash) R.string.share_trash_now else R.string.share_trash_hint), Modifier.fillMaxWidth(), LionTheme.colors.TextPrimary, textAlign = TextAlign.Center,
                            style = LionType.body.copy(fontWeight = FontWeight.Bold)
                        )
                        StoryBar.Tools -> ItemToolbar(editor, onWrite = { writing = Writing(it.id, it) }, onCompare = { comparing = true }, onInk = { inking = true })
                        StoryBar.Inks -> LionToolbar {
                            InkDots(editor.chosen?.ink) { ink -> editor.change(editor.selected) { it.copy(ink = ink) } }
                            LionToolbarDivider()
                            LionIconButton(UiIcons.Check, stringResource(R.string.share_ink_done), { inking = false }, size = LionSize.Row, background = Color.Transparent)
                        }
                        StoryBar.Share -> Row(Modifier.padding(horizontal = LionSpace.x16), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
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
        }
        StoryTools(
            state.canUndo, isHidden = editor.isCarrying || editor.isPulling || writing != null, isOver = isTall, top = if (isTall) pageTop else WindowInsets.statusBars.asPaddingValues().calculateTopPadding(), onClose = { navigator.back() }, onUndo = onUndo, onWrite = { writing = Writing(StoryEditor.NONE, StoryItem(StoryEditor.NONE, text = "")) },
            onSticker = { picking = true }, onPhoto = { pickSticker.launch(images) }, onBack = { editor.clear(); drawer = StoryTab.Back }
        )
        StoryDrawer(
            drawer, { drawer = it }, editor, state, data, own, photo, behind, Modifier.align(Alignment.BottomCenter).padding(bottom = bar),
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
    if (comparing) CompareSheet(data, look, { comparing = false }, { actions.onChange(editor.look.copy(span = it, thing = null)) }) { comparing = false; actions.onChange(editor.look.copy(thing = it)) }
}

private const val TallFrom = 600f
private const val RoomForWords = 340

/** Donde el cartel de fábrica deja más sitio. */
private const val FreeSpot = 0.57f
private val BarHeight = 76.dp
private val TrashSize = 60.dp
private val TrashUp = 56.dp
private val TrashReach = 46.dp

/** Lo que mide como mucho lo que está a punto de caer en la papelera. */
private val SunkSize = 92.dp

/** Lo que hay al pie: compartir, lo que se le hace a lo elegido, sus colores, adónde llevarlo para quitarlo o, mientras se escribe, nada. */
private enum class StoryBar { Share, Tools, Inks, Carrying, None }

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
private fun StoryOverlay(editor: StoryEditor, isTrash: (Offset) -> Boolean, sunk: () -> Float, modifier: Modifier, onTap: (StoryItem?) -> Unit) {
    val density = LocalDensity.current
    val least = with(density) { LionSpace.touch.toPx() }
    val tap by rememberUpdatedState(onTap)
    val trash by rememberUpdatedState(isTrash)
    val frame = LionTheme.colors.OnDark
    val edge = LionTheme.colors.Ink.copy(alpha = LionVeil.Medium)
    val guide = LionTheme.colors.Primary
    Box(
        modifier.pointerInput(editor) { editStory(editor, least, { trash(it) }) { tap(it) } }.drawBehind {
            val item = editor.chosen ?: return@drawBehind
            val box = editor.boxOf(item) ?: return@drawBehind
            val scale = editor.scale
            // Lo que ya cae en la papelera no lleva marco: el suyo sería el de antes de encogerse
            val shown = 1f - sunk()
            if (shown <= 0.05f) return@drawBehind
            if (editor.isCarrying) {
                if (item.x == 0.5f) drawLine(guide, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), 1.5.dp.toPx())
                if (item.y == 0.5f) drawLine(guide, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 1.5.dp.toPx())
            }
            val pad = 6.dp.toPx()
            val at = Offset((box.x - box.width / 2) / scale - pad, (box.y - box.height / 2) / scale - pad)
            val area = Size(box.width / scale + pad * 2, box.height / scale + pad * 2)
            rotate(box.turn, Offset(box.x / scale, box.y / scale)) {
                drawRoundRect(edge, at, area, CornerRadius(16.dp.toPx()), Stroke(4.dp.toPx()), alpha = shown)
                drawRoundRect(frame, at, area, CornerRadius(16.dp.toPx()), Stroke(2.dp.toPx()), alpha = shown)
            }
        }
    ) {
        // De aquí se tira para girarlo y agrandarlo con un solo dedo
        editor.handle(least / 2)?.let { at ->
            Box(
                Modifier.offset { IntOffset((at.x - HandleSize.toPx() / 2).roundToInt(), (at.y - HandleSize.toPx() / 2).roundToInt()) }.size(HandleSize).shadow(6.dp, CircleShape).clip(CircleShape).background(LionTheme.colors.OnDark),
                contentAlignment = Alignment.Center
            ) { Icon(UiIcons.Expand, stringResource(R.string.share_corner), tint = LionTheme.colors.Ink, modifier = Modifier.size(LionIcon.Medium).graphicsLayer { rotationZ = 90f + (editor.chosen?.turn ?: 0f) }) }
        }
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
private val HandleSize = 30.dp

@Composable
private fun StoryItem.label(): String = piece?.label ?: text?.takeIf { it.isNotBlank() } ?: stringResource(if (photo != null) R.string.share_item_photo else R.string.share_item_sticker)

/** Aparece al llevar algo: soltarlo encima lo quita. */
@Composable
private fun Trash(editor: StoryEditor, modifier: Modifier) {
    val motion = LionTheme.tokens.motion
    // Al tirar algo da un trago antes de irse
    val gulp = remember { Animatable(0f) }
    LaunchedEffect(editor.thrown) {
        if (editor.thrown == 0) return@LaunchedEffect
        gulp.snapTo(1f)
        gulp.animateTo(0f, tween(motion.medium))
    }
    AnimatedVisibility(editor.isCarrying || gulp.value > 0f, modifier, enter = fadeIn(tween(motion.short)) + scaleIn(initialScale = 0.6f), exit = fadeOut(tween(motion.quick)) + scaleOut(targetScale = 0.6f)) {
        val isHot = editor.overTrash || gulp.value > 0f
        val grows by animateFloatAsState(if (isHot) 1.2f else 1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "trash")
        val fill by animateColorAsState(if (isHot) LionTheme.colors.DangerFill else LionTheme.colors.Ink.copy(alpha = LionVeil.Strong), label = "trashFill")
        Box(Modifier.size(TrashSize).graphicsLayer { val size = grows + 0.18f * sin(gulp.value * PI.toFloat()); scaleX = size; scaleY = size }.clip(CircleShape).background(fill), contentAlignment = Alignment.Center) {
            Icon(UiIcons.Trash, stringResource(R.string.share_trash), tint = LionTheme.colors.OnDark, modifier = Modifier.size(LionIcon.Large))
        }
    }
}

/** Salir, deshacer y lo que se añade sin abrir nada. Va encima del lienzo y se aparta mientras se mueve algo. */
@Composable
private fun BoxScope.StoryTools(
    canUndo: Boolean, isHidden: Boolean, isOver: Boolean, top: Dp, onClose: () -> Unit, onUndo: () -> Unit, onWrite: () -> Unit, onSticker: () -> Unit, onPhoto: () -> Unit, onBack: () -> Unit
) {
    val motion = LionTheme.tokens.motion
    val ink = if (isOver) LionTheme.colors.OnDark else LionTheme.colors.TextPrimary
    val glass = if (isOver) LionTheme.colors.Ink.copy(alpha = 0.42f) else LionTheme.colors.CardBackground
    AnimatedVisibility(!isHidden, Modifier.align(Alignment.TopCenter), enter = fadeIn(tween(motion.short)), exit = fadeOut(tween(motion.quick))) {
        Row(Modifier.fillMaxWidth().padding(top = top).padding(horizontal = LionSpace.x20, vertical = LionSpace.x12), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
            LionIconButton(UiIcons.Close, stringResource(R.string.kit_close), onClose, size = ToolSize, background = glass, tint = ink)
            if (canUndo) LionIconButton(UiIcons.Undo, stringResource(R.string.share_undo), onUndo, size = ToolSize, background = glass, tint = ink)
            Spacer(Modifier.weight(1f))
            Row(Modifier.clip(LionShapes.Pill).background(glass)) {
                val write = stringResource(R.string.share_write)
                Box(Modifier.pressable(onWrite).size(ToolSize).semantics { contentDescription = write }, contentAlignment = Alignment.Center) {
                    Text("Aa", style = LionType.title.copy(fontWeight = FontWeight.Bold), color = ink)
                }
                LionIconButton(UiIcons.Sticker, stringResource(R.string.share_stickers), onSticker, size = ToolSize, background = Color.Transparent, tint = ink)
                LionIconButton(UiIcons.Image, stringResource(R.string.share_photo_sticker), onPhoto, size = ToolSize, background = Color.Transparent, tint = ink)
                LionIconButton(UiIcons.Palette, stringResource(R.string.share_background), onBack, size = ToolSize, background = Color.Transparent, tint = ink)
            }
        }
    }
}

private val ToolSize = 46.dp

/** Lo que se le puede hacer a lo elegido. */
@Composable
private fun ItemToolbar(editor: StoryEditor, onWrite: (StoryItem) -> Unit, onCompare: () -> Unit, onInk: () -> Unit) {
    val item = editor.chosen ?: return
    @Composable
    fun Tool(icon: ImageVector, label: Int, tint: Color = LionTheme.colors.TextPrimary, onClick: () -> Unit) =
        LionIconButton(icon, stringResource(label), onClick, size = LionSize.Large, background = Color.Transparent, tint = tint)
    LionToolbar {
        Tool(UiIcons.Minus, R.string.share_smaller) { editor.zoom(1 / ZoomStep) }
        Tool(UiIcons.Plus, R.string.share_bigger) { editor.zoom(ZoomStep) }
        LionToolbarDivider()
        if (item.text != null) Tool(UiIcons.Edit, R.string.share_edit_text) { onWrite(item) }
        if (item.piece == SharePiece.Volume) Tool(UiIcons.Turn, R.string.share_compare_with, onClick = onCompare)
        if (item.sticker != null || item.text != null) Tool(UiIcons.Palette, R.string.share_color, onClick = onInk)
        Tool(UiIcons.UpDown, R.string.share_flip, onClick = editor::flip)
        Tool(UiIcons.Copy, R.string.share_duplicate, onClick = editor::copy)
        LionToolbarDivider()
        Tool(UiIcons.Trash, R.string.share_take_out, LionTheme.colors.NegativeText) { editor.remove() }
    }
}

/** El tablero de siempre para lo transparente, claro u oscuro según lo que se escriba encima. No sale en la imagen. */
@Composable
private fun Modifier.checkered(darkInk: Boolean): Modifier {
    val base = if (darkInk) LionTheme.colors.OnDark else LionTheme.colors.Ink
    val one = base.copy(alpha = LionVeil.Soft)
    val other = base.copy(alpha = LionVeil.Strong)
    return drawBehind {
        val cell = CheckSize.toPx()
        drawRect(other)
        for (row in 0..(size.height / cell).toInt()) for (column in (row % 2)..(size.width / cell).toInt() step 2) {
            drawRect(one, Offset(column * cell, row * cell), Size(cell, cell))
        }
    }
}

private val CheckSize = 8.dp
