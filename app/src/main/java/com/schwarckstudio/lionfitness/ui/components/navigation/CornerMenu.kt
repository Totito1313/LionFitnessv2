package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import dev.chrisbanes.haze.HazeState

/** Lo que no cabe en la barra, en la esquina de donde sale. */
@Composable
fun CornerMenu(hazeState: HazeState, onOpen: (Screen) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.width(224.dp).glass(hazeState, RoundedCornerShape(28.dp)).padding(8.dp)
    ) {
        MenuRow(stringResource(R.string.nav_profile), { onOpen(Screen.Profile) }, SvgPaths.PROFILE_VECTOR)
        MenuRow(stringResource(R.string.nav_community), { onOpen(Screen.Community) }, SvgPaths.COMMUNITY_VECTOR)
        MenuRow(stringResource(R.string.nav_exercises), { onOpen(Screen.Exercises) }, *SvgPaths.ENERGY_SCORE_PARTS.toTypedArray(), grid = 20f)
        Hairline(Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
        MenuRow(stringResource(R.string.nav_news), { onOpen(Screen.News) }, SvgPaths.NEWS_VECTOR)
        MenuRow(stringResource(R.string.nav_settings), { onOpen(Screen.Settings) }, SvgPaths.SETTINGS_VECTOR)
    }
}

@Composable
private fun MenuRow(label: String, onClick: () -> Unit, vararg paths: String, grid: Float = 24f) {
    Row(
        Modifier.pressable(onClick, scaleDown = 0.97f).fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.size(24.dp)) {
            paths.forEach { DrawSvgPath(it, LionTheme.colors.TextPrimary, Modifier.fillMaxSize(), viewportWidth = grid, viewportHeight = grid) }
        }
        Text(label, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
    }
}
