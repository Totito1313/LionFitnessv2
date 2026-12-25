package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Care
import com.schwarckstudio.lionfitness.domain.logic.CareLevel
import com.schwarckstudio.lionfitness.domain.logic.ExerciseGuide
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Carga una zona que la persona dijo que cuida. No se le prohíbe: se le dice y se le ofrece otro que trabaja lo mismo sin cargarla. */
@Composable
internal fun CareCard(care: Care, instead: Exercise?, onOpen: (exerciseId: String) -> Unit) = LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconCircle(UiIcons.Warning, color = LionTheme.colors.WarningText)
        Column(Modifier.weight(1f).padding(start = LionSpace.x12)) {
            Text(stringResource(R.string.guide_care_title, care.label.lowercase()), style = LionType.title, color = LionTheme.colors.TextPrimary)
            Text(stringResource(if (care.level == CareLevel.Avoid) R.string.guide_care_avoid else R.string.guide_care_sore), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
    }
    if (instead != null) LionButton(
        stringResource(R.string.guide_care_instead, instead.name.replaceFirstChar { it.uppercase() }), { onOpen(instead.id) }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, LionButtonSize.Medium
    )
}

/** Lo que no cabe en los pasos: cómo prepararse, lo que más se falla y cuándo respirar. */
@Composable
internal fun GuideSection(guide: ExerciseGuide) = Column(Modifier.padding(top = LionSpace.x4), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    SectionTitle(stringResource(R.string.guide_heading))
    GuideCard(UiIcons.Check, LionTheme.colors.PositiveText, stringResource(R.string.guide_setup), listOf(guide.setup.text))
    GuideCard(UiIcons.Warning, LionTheme.colors.WarningText, stringResource(R.string.guide_mistakes), guide.mistakes.map { it.text })
    GuideCard(UiIcons.Timer, LionTheme.colors.InfoText, stringResource(R.string.guide_breath), listOf(guide.breath.text))
}

@Composable
private fun GuideCard(icon: ImageVector, color: Color, title: String, lines: List<String>) = LionCard(Modifier.fillMaxWidth()) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconCircle(icon, color = color)
        Text(title, Modifier.padding(start = LionSpace.x12), LionTheme.colors.TextPrimary, style = LionType.title)
    }
    Column(Modifier.padding(top = LionSpace.x10), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        lines.forEach { line ->
            Row {
                if (lines.size > 1) Icon(UiIcons.Close, null, Modifier.padding(top = LionSpace.x4, end = LionSpace.x8).size(LionIcon.Tiny), color)
                Text(line, style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextPrimary)
            }
        }
    }
}
