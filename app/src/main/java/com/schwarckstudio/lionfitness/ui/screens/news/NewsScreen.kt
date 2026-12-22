package com.schwarckstudio.lionfitness.ui.screens.news

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Aún no hay de dónde sacar noticias. */
@Composable
fun NewsScreen() {
    val navigator = LocalNavigator.current
    ConfigureTopBar(stringResource(R.string.nav_news), onBackClick = { navigator.back() })
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        LionEmpty(UiIcons.News, stringResource(R.string.news_soon_title), stringResource(R.string.news_soon_message), hero = true)
    }
}
