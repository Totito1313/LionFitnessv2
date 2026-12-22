package com.schwarckstudio.lionfitness.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import coil3.compose.AsyncImage
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** La foto de la cuenta o, si no hay, la inicial del nombre. Es adorno: el nombre va siempre al lado. */
@Composable
fun ProfilePhoto(name: String?, photoUrl: String?, size: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(size).clip(CircleShape).background(LionTheme.colors.Primary), contentAlignment = Alignment.Center) {
        val initial = name?.trim()?.firstOrNull()?.uppercase()
        if (initial != null) Text(initial, style = LionType.display(TextUnit(size.value * 0.42f, TextUnitType.Sp)), color = LionTheme.colors.OnPrimary)
        else Icon(UiIcons.User, null, tint = LionTheme.colors.OnPrimary, modifier = Modifier.size(size * 0.45f))
        if (!photoUrl.isNullOrBlank()) AsyncImage(photoUrl, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}
