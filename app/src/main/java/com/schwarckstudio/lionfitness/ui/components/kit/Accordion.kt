package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.toggled
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Una parte de un [LionAccordion]: su título siempre a la vista y [content] al abrirla. */
@Immutable
class AccordionItem(val title: String, val icon: ImageVector? = null, val subtitle: String? = null, val content: @Composable ColumnScope.() -> Unit)

/** Filas que se abren para enseñar lo suyo. Al abrir una se cierra la otra, salvo con [multiple]. */
@Composable
fun LionAccordion(items: List<AccordionItem>, modifier: Modifier = Modifier, multiple: Boolean = false, initial: Set<Int> = emptySet()) {
    var open by rememberSaveable(stateSaver = listSaver({ it.toList() }, { it.toSet() })) { mutableStateOf(initial) }
    Column(modifier) {
        items.forEachIndexed { index, item ->
            if (index > 0) Hairline()
            AccordionRow(item, index in open) { open = toggled(open, index, multiple, required = false) }
        }
    }
}

@Composable
private fun AccordionRow(item: AccordionItem, open: Boolean, onToggle: () -> Unit) {
    val motion = LionTheme.tokens.motion
    val turn by animateFloatAsState(if (open) 180f else 0f, spring(motion.slideDamping, motion.slideStiffness), label = "accordionTurn")
    val state = stringResource(if (open) R.string.kit_open else R.string.kit_closed)
    LionRow(
        item.title, Modifier.semantics { stateDescription = state }, icon = item.icon, subtitle = item.subtitle, onClick = onToggle,
        trailing = { Icon(UiIcons.ChevronDown, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Row).rotate(turn)) }
    )
    AnimatedVisibility(
        open,
        enter = expandVertically(spring(motion.slideDamping, motion.slideStiffness)) + fadeIn(tween(motion.short)),
        exit = shrinkVertically(tween(motion.short, easing = LionEasing)) + fadeOut(tween(motion.quick))
    ) { Column(Modifier.fillMaxWidth().padding(bottom = LionSpace.x14), content = item.content) }
}
