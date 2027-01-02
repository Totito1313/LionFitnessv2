package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalEdgeColor
import com.schwarckstudio.lionfitness.ui.theme.LocalLionColors
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import dev.chrisbanes.haze.hazeSource

private val sheetPadding: PaddingValues
    @Composable get() = LionTheme.tokens.sheet.padding.dp.let { PaddingValues(start = it, end = it, bottom = it) }

/**
 * La hoja que sube desde abajo. Flota: va separada de los lados y del borde inferior, con las
 * cuatro esquinas redondas. La de Material queda transparente y la tarjeta se dibuja dentro, así
 * que el arrastre para cerrar y el teclado siguen funcionando. Se abre siempre entera. Se cierre como se
 * cierre, baja: basta con dejar de llamarla. Lo que no quepa se desplaza, con su sombra en el borde; con [scrolls]
 * apagado lo hace el contenido, que es lo que piden una lista larga o un botón que se queda fijo abajo.
 */
@Composable
fun LionSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    contentPadding: PaddingValues = sheetPadding,
    scrolls: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    HostedSheet(onDismissRequest) {
        val bottom = sheetBottom()
        val tall = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
        LionSheetCard(
            modifier = modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = LionTheme.tokens.sheet.margin.dp)
                .padding(bottom = bottom)
                // Con el teclado abierto queda menos sitio: que no se meta debajo de la hora
                .heightIn(max = minOf(tall * LionTheme.tokens.sheet.maxHeight, tall - bottom - WindowInsets.statusBars.asPaddingValues().calculateTopPadding())),
            title = title,
            subtitle = subtitle,
            onClose = onDismissRequest,
            contentPadding = contentPadding,
            scrolls = scrolls,
            content = content
        )
    }
}

/**
 * Cuánto se separa del borde de abajo: con los botones de navegación, los botones y el margen; con gestos, lo que
 * mida su barra. Con el teclado abierto se queda encima de él: Material no la sube, y se escribiría a ciegas.
 */
@Composable
private fun sheetBottom(): Dp {
    val buttons = WindowInsets.tappableElement.asPaddingValues().calculateBottomPadding()
    val gestures = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val keyboard = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val margin = LionTheme.tokens.sheet.margin.dp
    val resting = if (buttons > 0.dp) buttons + margin else gestures
    return maxOf(resting, margin, if (keyboard > 0.dp) keyboard + margin else 0.dp)
}

/**
 * El cuerpo de la hoja, sin su ventana: asa, título con ✕ y contenido. Con Frost desenfoca la pantalla que
 * tapa y, a la vez, es fuente para el menú o la hoja que se abra encima.
 */
@Composable
fun LionSheetCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    onClose: (() -> Unit)? = null,
    contentPadding: PaddingValues = sheetPadding,
    scrolls: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val depth = LocalFrostDepth.current
    val source = LocalFrostSource.current
    val colors = LionTheme.colors
    val tokens = LionTheme.tokens
    val frost = LocalAppearance.current.frost
    val inside = remember(colors, frost, tokens.frost) { if (frost) colors.onFrostSheet(tokens.frost.tint) else colors }
    CompositionLocalProvider(
        LocalFrostDepth provides depth + 1, LocalCardDepth provides LocalCardDepth.current + 1, LocalLionColors provides inside,
        LocalEdgeColor provides frostPanelColor(colors.Sheet)
    ) {
        Column(modifier.then(if (source != null) Modifier.hazeSource(source, zIndex = 2f + depth) else Modifier).frostPanel(LionShapes.Sheet)) {
            Box(Modifier.fillMaxWidth().padding(vertical = LionSpace.x12), contentAlignment = Alignment.Center) {
                Box(Modifier.size(tokens.sheet.handleWidth.dp, tokens.sheet.handleHeight.dp).clip(CircleShape).background(LionTheme.colors.Separator))
            }
            if (title != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = tokens.sheet.padding.dp).padding(bottom = LionSpace.x12),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = LionType.title,
                            color = LionTheme.colors.TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() }
                        )
                        if (subtitle != null) {
                            Text(subtitle, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (onClose != null) {
                        LionIconButton(UiIcons.Close, stringResource(R.string.kit_close), onClose)
                    }
                }
            }
            Column(Modifier.fillMaxWidth().then(if (scrolls) Modifier.weight(1f, fill = false).fadingVerticalScroll() else Modifier).padding(contentPadding), content = content)
        }
    }
}

/**
 * Un aviso en medio de la pantalla que hay que contestar. Es para lo que corta lo que se estaba haciendo; lo demás se pregunta
 * con [LionConfirmSheet], que queda a mano del pulgar.
 */
@Composable
fun LionDialog(onDismissRequest: () -> Unit, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    HostedSheet(onDismissRequest, centered = true) {
        val depth = LocalFrostDepth.current
        val colors = LionTheme.colors
        val tokens = LionTheme.tokens
        val frost = LocalAppearance.current.frost
        val inside = remember(colors, frost, tokens.frost) { if (frost) colors.onFrostSheet(tokens.frost.tint) else colors }
        CompositionLocalProvider(
            LocalFrostDepth provides depth + 1, LocalCardDepth provides LocalCardDepth.current + 1, LocalLionColors provides inside,
            LocalEdgeColor provides frostPanelColor(colors.Sheet)
        ) {
            Column(
                // Tocar el diálogo no es tocar fuera
                modifier.padding(horizontal = LionSpace.x24).widthIn(max = tokens.notice.toastWidth.dp).pointerInput(Unit) { detectTapGestures {} }
                    .frostPanel(LionShapes.Sheet).padding(LionSpace.x20),
                content = content
            )
        }
    }
}

/** Hoja de confirmación: ícono, pregunta, explicación y dos botones, lado a lado si caben. */
@Composable
fun LionConfirmSheet(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    dismissText: String = stringResource(R.string.kit_cancel),
    icon: ImageVector = UiIcons.Info,
    destructive: Boolean = false
) {
    LionSheet(onDismissRequest) {
        LionConfirmContent(title, message, confirmText, onConfirm, dismissText, onDismissRequest, icon, destructive)
    }
}

@Composable
fun LionConfirmContent(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String,
    onDismiss: () -> Unit,
    icon: ImageVector,
    destructive: Boolean
) {
    val accent = if (destructive) LionTheme.colors.NegativeText else LionTheme.colors.TextPrimary
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = LionSpace.x8).padding(top = LionSpace.x4, bottom = LionSpace.x8),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconCircle(icon, color = accent, size = LionSize.Tile, background = accent.copy(alpha = LionVeil.Soft))
        Spacer(Modifier.height(LionSpace.x16))
        Text(
            title, style = LionType.question, color = LionTheme.colors.TextPrimary, textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(LionSpace.x8))
        Text(message, style = LionType.secondary, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(LionSpace.x24))
        ButtonPair {
            LionButton(dismissText, onDismiss, style = LionButtonStyle.Secondary)
            LionButton(confirmText, onConfirm, style = if (destructive) LionButtonStyle.DangerSolid else LionButtonStyle.Primary)
        }
    }
}

/** Cancelar y confirmar, a medias. Si el texto de alguno no cabe en su mitad, uno sobre otro, con confirmar arriba. */
@Composable
private fun ButtonPair(buttons: @Composable () -> Unit) {
    Layout(buttons) { measurables, constraints ->
        val total = constraints.maxWidth
        val half = (total - 12.dp.roundToPx()) / 2
        val row = measurables.all { it.maxIntrinsicWidth(Constraints.Infinity) <= half }
        val width = if (row) half else total
        val (dismiss, confirm) = measurables.map { it.measure(Constraints(minWidth = width, maxWidth = width)) }
        val stacked = confirm.height + 8.dp.roundToPx()
        layout(total, if (row) maxOf(dismiss.height, confirm.height) else stacked + dismiss.height) {
            dismiss.placeRelative(0, if (row) 0 else stacked)
            confirm.placeRelative(if (row) total - half else 0, 0)
        }
    }
}
