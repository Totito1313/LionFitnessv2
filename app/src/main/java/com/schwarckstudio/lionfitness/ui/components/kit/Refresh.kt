package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

/** Tirar de una lista para ponerla al día. El aviso baja por debajo de la barra de arriba, no por encima. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LionRefresh(isRefreshing: Boolean, onRefresh: () -> Unit, modifier: Modifier = Modifier, below: Boolean = true, content: @Composable () -> Unit) {
    val state = rememberPullToRefreshState()
    val under = if (below) WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + LionTheme.tokens.topBar.height.dp else 0.dp
    PullToRefreshBox(isRefreshing, onRefresh, modifier.fillMaxSize(), state, indicator = {
        PullToRefreshDefaults.Indicator(state, isRefreshing, Modifier.align(Alignment.TopCenter).padding(top = under), containerColor = LionTheme.colors.Menu, color = LionTheme.colors.AccentText)
    }) { Box(Modifier.fillMaxSize()) { content() } }
}
