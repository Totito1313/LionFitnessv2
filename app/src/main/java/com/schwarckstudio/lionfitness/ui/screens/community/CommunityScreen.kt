package com.schwarckstudio.lionfitness.ui.screens.community

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Aún no existe. Mientras tanto, lo que sí se puede hacer: compartir un plan con un código. */
@Composable
fun CommunityScreen() {
    val navigator = LocalNavigator.current
    ConfigureTopBar(stringResource(R.string.nav_community), onBackClick = { navigator.back() })
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        LionEmpty(UiIcons.Users, stringResource(R.string.community_soon_title), stringResource(R.string.community_soon_message), hero = true, color = LionTheme.colors.RoutinePush) {
            LionButton(stringResource(R.string.community_soon_action), { navigator.replaceAll(Screen.Routines) })
        }
    }
}
