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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** La primera vez que se abre la app: qué se puede hacer con ella. Oscura en los dos temas, como el héroe de Inicio. */
@Composable
fun GetStartedScreen(onContinue: () -> Unit, viewModel: GetStartedViewModel = hiltViewModel()) {
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(LionTheme.colors.HeroStart, LionTheme.colors.HeroEnd)))
            .statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Bottom) {
            Icon(
                painterResource(R.drawable.ic_launcher_logo), stringResource(R.string.app_logo_desc),
                Modifier.align(Alignment.CenterHorizontally).size(210.dp), tint = Color.White
            )
            Spacer(Modifier.height(28.dp))
            Text(stringResource(R.string.get_started_title), style = LionType.display(44.sp, 52.sp), color = Color.White)
            Spacer(Modifier.height(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Feature(UiIcons.Calendar, stringResource(R.string.get_started_plan))
                Feature(UiIcons.Barbell, stringResource(R.string.get_started_log))
                Feature(UiIcons.Trend, stringResource(R.string.get_started_progress))
            }
            Spacer(Modifier.height(28.dp))
        }
        LionButton(
            stringResource(R.string.onboarding_get_started), { viewModel.completeGetStarted(onContinue) }, Modifier.fillMaxWidth(), style = LionButtonStyle.OnHero
        )
    }
}

@Composable
private fun Feature(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        IconCircle(icon, color = Color.White, size = 42.dp)
        Text(text, Modifier.weight(1f), style = LionType.body, color = Color.White.copy(alpha = 0.86f))
    }
}
