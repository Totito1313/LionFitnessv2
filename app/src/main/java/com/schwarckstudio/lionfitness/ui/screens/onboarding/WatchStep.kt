package com.schwarckstudio.lionfitness.ui.screens.onboarding

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.watch.TogetherArt
import com.schwarckstudio.lionfitness.ui.components.watch.WatchFeatures
import com.schwarckstudio.lionfitness.ui.components.watch.WatchLinkViewModel
import com.schwarckstudio.lionfitness.ui.screens.settings.HowToPair
import com.schwarckstudio.lionfitness.ui.theme.LionSpace

/** La invitación al reloj: los dos aparatos entrenando a la vez y lo que hace por uno. */
@Composable
internal fun ColumnScope.WatchStep(viewModel: WatchLinkViewModel = hiltViewModel()) {
    val watch by viewModel.watch.collectAsStateWithLifecycle()
    TogetherArt()
    Spacer(Modifier.height(LionSpace.x18))
    val isReady = watch?.isReady == true
    StartTitle(if (isReady) stringResource(R.string.start_watch_ready, watch?.name.orEmpty()) else stringResource(R.string.start_watch_title), stringResource(R.string.start_watch_note))
    WatchFeatures()
}

/** Con el reloj ya puesto solo queda seguir; si le falta la app, se le pone; y sin ninguno a la vista se cuenta cómo se vincula. */
@Composable
internal fun WatchButtons(onDone: () -> Unit, viewModel: WatchLinkViewModel = hiltViewModel()) {
    val watch by viewModel.watch.collectAsStateWithLifecycle()
    var asks by rememberSaveable { mutableStateOf(false) }
    if (asks) HowToPair { asks = false }
    val toasts = LocalToasts.current
    val byHand = stringResource(R.string.watch_install_by_hand)
    val sent = stringResource(R.string.watch_look_there)
    if (watch?.isReady == true) return LionButton(stringResource(R.string.start_watch_next), onDone, Modifier.fillMaxWidth())
    if (watch?.isNear == true) LionButton(stringResource(R.string.watch_install), { viewModel.install { toasts.show(if (it) sent else byHand, if (it) LionTone.Success else LionTone.Warning) } }, Modifier.fillMaxWidth())
    else LionButton(stringResource(R.string.watch_how), { asks = true }, Modifier.fillMaxWidth())
    LionButton(stringResource(R.string.start_not_now), onDone, Modifier.fillMaxWidth().padding(top = LionSpace.x4), LionButtonStyle.Ghost, LionButtonSize.Medium)
}
