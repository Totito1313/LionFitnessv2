package com.schwarckstudio.lionfitness.ui.components.photos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.PhotoGroup
import com.schwarckstudio.lionfitness.domain.logic.forMuscle
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.screens.photos.PhotosViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** La primera foto y la última, juntas. Con [muscle], las que lo enseñan; sin ninguna, para qué sirven y dónde se hacen. */
@Composable
fun PhotosCard(onOpen: () -> Unit, modifier: Modifier = Modifier, muscle: Muscle? = null, viewModel: PhotosViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (state.isLoading) return
    val group = if (muscle != null) state.groups.forMuscle(muscle) else state.groups.firstOrNull()
    LionCard(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12), onClick = if (group != null) onOpen else null) {
        if (group == null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                IconCircle(UiIcons.Camera, color = LionTheme.colors.InfoText)
                Text(
                    stringResource(if (muscle != null && state.groups.isNotEmpty()) R.string.photos_muscle_none else R.string.photos_none), Modifier.weight(1f), style = LionType.secondary,
                    color = LionTheme.colors.TextSecondary
                )
            }
            LionButton(stringResource(R.string.photos_add), onOpen, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, LionButtonSize.Medium, UiIcons.Plus)
            return@LionCard
        }
        val shown = listOf(group.photos.first(), group.photos.last()).distinct()
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            shown.forEach { ProgressPhoto(it, viewModel.fileOf(it), Modifier.weight(1f).aspectRatio(if (shown.size > 1) PhotoRatio else 1f)) }
        }
        Text(
            if (group.span > 0) pluralStringResource(R.plurals.photos_span, group.span.toInt(), group.name(), group.span.toInt()) else stringResource(R.string.photos_first, group.name()),
            style = LionType.secondary, color = LionTheme.colors.TextSecondary
        )
    }
}

/** «De frente» o «Bíceps, de frente». */
fun PhotoGroup.name(): String = listOfNotNull(muscle?.label, if (muscle == null) pose.label else pose.label.lowercase()).joinToString(", ")
