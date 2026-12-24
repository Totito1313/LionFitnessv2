package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.domain.logic.HomeTop
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.lionBackdrop
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalPosterTravel
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil

/** Elegir entre las tres maneras, con lo que hace cada una. */
@Composable
fun HomeTopPicker(top: HomeTop, onTop: (HomeTop) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        LionTabs(HomeTop.entries.map { it.label }, top.ordinal, { onTop(HomeTop.entries[it]) })
        Text(top.note, Modifier.fillMaxWidth(), LionTheme.colors.TextSecondary, style = LionType.secondary, textAlign = TextAlign.Center)
    }
}

private val PageWidth = 411.dp
private val PreviewWidth = 236.dp
private val PreviewHeight = 320.dp

/** Inicio en pequeño, con el plan de verdad, para elegir viendo. Solo se mira. */
@Composable
fun HomeTopPreview(top: HomeTop, plan: TodayPlan, modifier: Modifier = Modifier) {
    val nothing = DayActions({}, {}, {}, {}, {}, null)
    val shape = RoundedCornerShape(LionSpace.x28)
    Box(
        modifier.width(PreviewWidth).height(PreviewHeight).clip(shape).lionBackdrop(LionTheme.colors.Primary).border(LionSpace.x4, LionTheme.colors.TextPrimary.copy(alpha = LionVeil.Soft), shape).clearAndSetSemantics { }
            // Lo de dentro tiene botones de verdad, que aquí no tocan
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial).changes.forEach { it.consume() } } },
        contentAlignment = Alignment.TopCenter
    ) {
        Layout({ Box(Modifier.padding(horizontal = LionSpace.x16).padding(top = PreviewTop)) {
                // Es una muestra: no se convierte en nada
                CompositionLocalProvider(LocalPosterTravel provides null) { HomeTopCards(top, plan, nothing, PreviewTop, isFirst = true) }
            } }, Modifier.fillMaxWidth().clipToBounds()) { measurables, constraints ->
            val placed = measurables.single().measure(Constraints.fixedWidth(PageWidth.roundToPx()))
            val scale = constraints.maxWidth / placed.width.toFloat()
            layout(constraints.maxWidth, constraints.maxHeight) { placed.placeWithLayer(0, 0) { scaleX = scale; scaleY = scale; transformOrigin = TransformOrigin(0f, 0f) } }
        }
    }
}

/** El sitio de la barra, que aquí no se dibuja. */
private val PreviewTop = 48.dp
