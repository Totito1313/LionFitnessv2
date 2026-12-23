package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionGradients
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** La tarjeta principal de Inicio cuando no se sigue ningún plan: qué hacer ahora. */
@Composable
fun TodayCard(
    hasRoutines: Boolean,
    onFreeWorkout: () -> Unit,
    onOpenRoutines: () -> Unit,
    onCreateRoutine: () -> Unit,
    /** Null si la app no hace rutinas: se apaga en Administración. */
    onRecommend: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    when {
        hasRoutines -> HeroCard(
            eyebrow = stringResource(R.string.home_today), title = stringResource(R.string.home_free_title),
            text = stringResource(R.string.home_free_message), icon = UiIcons.Barbell, modifier = modifier
        ) {
            HeroButton(stringResource(R.string.home_choose_routine), UiIcons.Play, onOpenRoutines)
            if (onRecommend != null) HeroLink(stringResource(R.string.recommend_make), onRecommend)
            HeroLink(stringResource(R.string.home_free_workout), onFreeWorkout)
        }
        else -> HeroCard(
            eyebrow = stringResource(R.string.home_start), title = stringResource(R.string.home_first_title),
            text = stringResource(R.string.home_first_message), icon = UiIcons.Barbell, modifier = modifier
        ) {
            HeroButton(stringResource(R.string.plans_empty_routines_title), UiIcons.Plus, onCreateRoutine)
            if (onRecommend != null) HeroLink(stringResource(R.string.recommend_make), onRecommend)
            HeroLink(stringResource(R.string.home_free_workout), onFreeWorkout)
        }
    }
}

@Composable
private fun HeroCard(
    eyebrow: String,
    title: String,
    text: String,
    icon: ImageVector,
    modifier: Modifier,
    actions: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier.fillMaxWidth().clip(LionShapes.Card)
            .background(LionGradients.Aqua.diagonal)
    ) {
        Icon(
            icon, null, tint = LionTheme.colors.OnDark.copy(alpha = 0.10f),
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 38.dp, y = (-22).dp).size(190.dp).rotate(-18f)
        )
        Column(Modifier.fillMaxWidth().padding(LionSpace.x20)) {
            Text(
                eyebrow, style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.OnDark.copy(alpha = 0.88f),
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(end = LionSpace.x40 + LionSpace.x20)
            )
            Spacer(Modifier.height(LionSpace.x6))
            Text(title, style = LionType.headline, color = LionTheme.colors.OnDark, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(LionSpace.x6))
            Text(text, style = LionType.body, color = LionTheme.colors.OnDark.copy(alpha = 0.92f))
            Spacer(Modifier.height(LionSpace.x20))
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x4), content = actions)
        }
    }
}

@Composable
private fun HeroButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(52.dp).pressable(onClick).clip(LionShapes.Pill).background(LionTheme.colors.OnDark),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = LionTheme.colors.Ink, modifier = Modifier.size(LionIcon.Small))
        Text(text, Modifier.padding(start = LionSpace.x8), style = LionType.title, color = LionTheme.colors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun HeroLink(text: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = LionSpace.touch).pressable(onClick), contentAlignment = Alignment.Center) {
        Text(
            text, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.OnDark, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}
