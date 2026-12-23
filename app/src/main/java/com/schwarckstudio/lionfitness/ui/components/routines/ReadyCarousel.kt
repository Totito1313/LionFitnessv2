package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.ReadyRoutine
import com.schwarckstudio.lionfitness.domain.model.ReadyItem
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.bleed
import com.schwarckstudio.lionfitness.ui.components.kit.fadingHorizontalScroll
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** Las prearmadas en píldoras que se deslizan. Tocar una lleva a verla entera; [onAll], a todas. */
@Composable
fun ReadyCarousel(items: List<ReadyItem>, onOpen: (ReadyRoutine) -> Unit, onAll: () -> Unit, modifier: Modifier = Modifier) {
    val edge = LionSpace.x16
    Column(modifier, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        ListLabel(stringResource(R.string.ready_title), note = stringResource(R.string.ready_all, items.size), onNote = onAll)
        Row(Modifier.bleed(edge).fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Spacer(Modifier.width(edge - LionSpace.x8))
            items.forEach { item ->
                LionCard(Modifier.semantics(mergeDescendants = true) {}.padding(vertical = LionSpace.x4), LionShapes.Pill, contentPadding = PaddingValues(start = LionSpace.x8, end = LionSpace.x18, top = LionSpace.x8, bottom = LionSpace.x8), onClick = { onOpen(item.routine) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoutineMedal(item.look, size = LionSize.Large)
                        Column(Modifier.padding(start = LionSpace.x10)) {
                            Text(item.look.name, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1)
                            Text("${item.look.minutes} min", style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1)
                        }
                    }
                }
            }
            Spacer(Modifier.width(edge - LionSpace.x8))
        }
    }
}
