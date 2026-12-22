package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import dev.chrisbanes.haze.hazeSource

private val SheetShape = RoundedCornerShape(30.dp)

/**
 * La hoja que sube desde abajo. Flota: va separada de los lados y del borde inferior, con las
 * cuatro esquinas redondas. La de Material queda transparente y la tarjeta se dibuja dentro, así
 * que el arrastre para cerrar y el teclado siguen funcionando. Se abre siempre entera.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LionSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    contentPadding: PaddingValues = PaddingValues(start = 18.dp, end = 18.dp, bottom = 18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RectangleShape,
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        dragHandle = null,
        scrimColor = LionTheme.colors.Scrim,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        val margin = 12.dp
        val bars = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val keyboard = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
        LionSheetCard(
            modifier = modifier
                .padding(horizontal = margin)
                .padding(bottom = (bars - keyboard).coerceAtLeast(margin))
                .heightIn(max = LocalConfiguration.current.screenHeightDp.dp * 0.9f),
            title = title,
            subtitle = subtitle,
            onClose = onDismissRequest,
            contentPadding = contentPadding,
            content = content
        )
    }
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
    contentPadding: PaddingValues = PaddingValues(start = 18.dp, end = 18.dp, bottom = 18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val depth = LocalFrostDepth.current
    val source = LocalFrostSource.current
    CompositionLocalProvider(LocalFrostDepth provides depth + 1, LocalCardDepth provides LocalCardDepth.current + 1) {
        Column(modifier.then(if (source != null) Modifier.hazeSource(source, zIndex = 2f + depth) else Modifier).frostPanel(SheetShape)) {
            Box(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 6.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(36.dp, 4.dp).clip(CircleShape).background(LionTheme.colors.TextPrimary.copy(alpha = 0.16f)))
            }
            if (title != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 14.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = LionType.section,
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
                        LionIconButton(UiIcons.Close, stringResource(R.string.kit_close), onClose, size = 40.dp, iconSize = 18.dp)
                    }
                }
            }
            Column(Modifier.fillMaxWidth().padding(contentPadding), content = content)
        }
    }
}

/** Hoja de confirmación: ícono, pregunta, explicación y dos botones apilados. */
@OptIn(ExperimentalMaterial3Api::class)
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
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconCircle(icon, color = accent, size = 56.dp)
        Spacer(Modifier.height(14.dp))
        Text(title, style = LionType.section, color = LionTheme.colors.TextPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(message, style = LionType.body, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LionButton(
                text = confirmText,
                onClick = onConfirm,
                style = if (destructive) LionButtonStyle.Danger else LionButtonStyle.Primary,
                modifier = Modifier.fillMaxWidth()
            )
            LionButton(dismissText, onDismiss, Modifier.fillMaxWidth(), style = LionButtonStyle.Secondary)
        }
    }
}
