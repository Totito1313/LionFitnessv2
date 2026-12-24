package com.schwarckstudio.lionfitness.ui.components.workouts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.GlanceDay
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.weekDayLetter

/** Lo que ocupan de alto. */
val WeekMedalsHeight = 66.dp

/**
 * Los siete días de una semana, cada uno con lo que se hizo o, sin color, lo que toca. Va en el encabezado de Entrenos: al encogerse se
 * van las iniciales, según [lettersAlpha], y quedan los siete círculos.
 */
@Composable
fun WeekMedals(days: List<GlanceDay>, today: Int, modifier: Modifier = Modifier, lettersAlpha: () -> Float = { 1f }) {
    val done = days.count { it.isDone }
    val summary = pluralStringResource(R.plurals.workouts_days_trained, done, done)
    Row(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = summary }, horizontalArrangement = Arrangement.SpaceBetween) {
        days.forEachIndexed { index, day ->
            val isToday = index == today
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                Text(
                    weekDayLetter(index), Modifier.graphicsLayer { alpha = lettersAlpha().coerceIn(0f, 1f) }, if (isToday) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary,
                    style = LionType.control.copy(fontWeight = FontWeight.Bold)
                )
                Box(Modifier.size(MedalSize).then(if (isToday && !day.isDone) Modifier.border(2.dp, LionTheme.colors.TextPrimary, CircleShape) else Modifier), contentAlignment = Alignment.Center) {
                    if (day.routine != null) RoutineMedal(day.routine, size = MedalSize - if (isToday && !day.isDone) RingGap else 0.dp, resting = !day.isDone, isDone = day.isDone)
                    else Box(Modifier.size(MedalSize - if (isToday) RingGap else 0.dp).clip(CircleShape).background(LionTheme.colors.Cell), contentAlignment = Alignment.Center) { Box(Modifier.size(RestDot).clip(CircleShape).background(LionTheme.colors.TextTertiary)) }
                }
            }
        }
    }
}

private val MedalSize = 42.dp
private val RingGap = 8.dp
private val RestDot = 5.dp
