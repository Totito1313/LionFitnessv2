package com.schwarckstudio.lionfitness.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.navigation.LightStatusIcons
import com.schwarckstudio.lionfitness.ui.theme.LionGradients
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** La primera vez que se abre la app: qué se puede hacer con ella. Oscura en los dos temas, como el héroe de Inicio. */
@Composable
fun GetStartedScreen(onContinue: () -> Unit, viewModel: GetStartedViewModel = hiltViewModel()) {
    LightStatusIcons(true)
    Column(
        Modifier.fillMaxSize().background(LionGradients.Aqua.diagonal)
            .statusBarsPadding().navigationBarsPadding().padding(horizontal = LionSpace.x24, vertical = LionSpace.x20)
    ) {
        Column(Modifier.weight(1f).fadingVerticalScroll(), verticalArrangement = Arrangement.Bottom) {
            Icon(
                painterResource(R.drawable.ic_launcher_logo), stringResource(R.string.app_logo_desc),
                Modifier.align(Alignment.CenterHorizontally).size(210.dp), tint = LionTheme.colors.OnDark
            )
            Spacer(Modifier.height(LionSpace.x28))
            Text(stringResource(R.string.get_started_title), style = LionType.display, color = LionTheme.colors.OnDark)
            Spacer(Modifier.height(LionSpace.x20))
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
                Feature(UiIcons.Calendar, stringResource(R.string.get_started_plan))
                Feature(UiIcons.Barbell, stringResource(R.string.get_started_log))
                Feature(UiIcons.Trend, stringResource(R.string.get_started_progress))
            }
            Spacer(Modifier.height(LionSpace.x28))
        }
        LionButton(
            stringResource(R.string.onboarding_get_started), { viewModel.completeGetStarted(onContinue) }, Modifier.fillMaxWidth(), style = LionButtonStyle.OnHero
        )
    }
}

@Composable
private fun Feature(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        IconCircle(icon, color = LionTheme.colors.OnDark, size = LionSize.Medium)
        Text(text, Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.OnDark.copy(alpha = LionVeil.Dense))
    }
}
