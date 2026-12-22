package com.schwarckstudio.lionfitness.ui.screens.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.ConfettiEffect
import com.schwarckstudio.lionfitness.ui.components.ProfilePhoto
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.screens.profile.ProfileViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import kotlinx.coroutines.delay

private const val STAY_MILLIS = 6000L

/** Todo listo. Sigue sola a los seis segundos, o antes si se toca el botón. */
@Composable
fun WelcomeScreen(isNewUser: Boolean, onContinue: () -> Unit, viewModel: ProfileViewModel = hiltViewModel()) {
    val profile = viewModel.uiState.collectAsStateWithLifecycle().value.profile
    val name = profile?.displayName?.trim()?.substringBefore(' ')?.takeIf { it.isNotBlank() }
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, tween(900, easing = LionEasing)) }
    LaunchedEffect(Unit) {
        delay(STAY_MILLIS)
        onContinue()
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.align(Alignment.Center).padding(horizontal = LionSpace.x24).graphicsLayer {
                alpha = enter.value
                scaleX = 0.85f + 0.15f * enter.value
                scaleY = scaleX
            },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isNewUser) IconCircle(UiIcons.Check, size = 112.dp, color = LionTheme.colors.OnPrimary, background = LionTheme.colors.Primary)
            else ProfilePhoto(profile?.displayName, profile?.photoUrl, 112.dp)
            Spacer(Modifier.height(LionSpace.x28))
            Text(
                when {
                    isNewUser -> stringResource(R.string.welcome_all_set)
                    name != null -> stringResource(R.string.welcome_back_user_format, name)
                    else -> stringResource(R.string.welcome_back)
                },
                style = LionType.display, color = LionTheme.colors.TextPrimary, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(LionSpace.x8))
            Text(
                stringResource(if (isNewUser) R.string.welcome_new_user_subtitle else R.string.welcome_returning_user_subtitle),
                Modifier.widthIn(max = 320.dp), style = LionType.body, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.Center
            )
        }
        ConfettiEffect(Modifier.fillMaxSize())
        LionButton(
            stringResource(R.string.welcome_continue), onContinue,
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(LionSpace.x20).fillMaxWidth()
        )
    }
}
