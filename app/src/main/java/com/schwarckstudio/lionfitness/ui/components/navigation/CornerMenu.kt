package com.schwarckstudio.lionfitness.ui.components.navigation

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Radius
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import com.schwarckstudio.lionfitness.ui.theme.ComponentSize
import com.schwarckstudio.lionfitness.ui.theme.IconSize
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild

import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

/**
 * Corner Menu Component
 * Popup menu with profile, community, settings options - with real backdrop blur
 */
@Composable
fun CornerMenu(
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    onMenuItemClick: (String) -> Unit
) {
    val shape = RoundedCornerShape(Radius.cornerMenu)
    
    val isBlurEnabled = LionTheme.blurEnabled
    val bgAlpha = if (isBlurEnabled) 0.5f else 1f
    
    Box(
        modifier = modifier
            .width(ComponentSize.cornerMenuWidth)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                spotColor = LionTheme.colors.ShadowColor,
                ambientColor = LionTheme.colors.ShadowColor
            )
            .clip(shape)
            .then(
                if (isBlurEnabled) {
                     Modifier.hazeChild(
                        state = hazeState,
                        style = dev.chrisbanes.haze.HazeStyle(
                            backgroundColor = LionTheme.colors.fondoMenus,
                            blurRadius = 50.dp,
                            tint = null
                        )
                    )
                } else Modifier
            )
            .background(LionTheme.colors.fondoMenus.copy(alpha = bgAlpha))
            .border(1.dp, LionTheme.colors.CardBorder.copy(alpha = 0.1f), shape)
    ) {
        // Menu Content
        Column(
            modifier = Modifier.padding(vertical = 30.dp, horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            CornerMenuItem(
                label = stringResource(R.string.nav_profile),
                iconData = SvgPaths.PROFILE_VECTOR,
                onClick = { onMenuItemClick("Perfil") }
            )

            CornerMenuItem(
                label = stringResource(R.string.nav_community),
                iconData = SvgPaths.COMMUNITY_VECTOR,
                onClick = { onMenuItemClick("Comunidad") }
            )

            CornerMenuItem(
                label = stringResource(R.string.nav_exercises),
                iconList = SvgPaths.ENERGY_SCORE_PARTS,
                onClick = { onMenuItemClick("Ejercicios") }
            )

            DashedDivider()

            CornerMenuItem(
                label = stringResource(R.string.nav_news),
                iconData = SvgPaths.NEWS_VECTOR,
                onClick = { onMenuItemClick("Noticias") }
            )

            CornerMenuItem(
                label = stringResource(R.string.nav_settings),
                iconData = SvgPaths.SETTINGS_VECTOR,
                onClick = { onMenuItemClick("Configuraciones") }
            )
        }
    }
}

@Composable
private fun CornerMenuItem(
    label: String,
    iconData: String? = null,
    iconList: List<String>? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(
                vertical = ComponentSize.cornerMenuItemPaddingVertical,
                horizontal = ComponentSize.cornerMenuItemPaddingHorizontal
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Box(modifier = Modifier.size(IconSize.md)) {
            if (iconData != null) {
                DrawSvgPath(
                    pathData = iconData,
                    color = LionTheme.colors.TextPrimary,
                    viewportWidth = 24f,
                    viewportHeight = 24f
                )
            } else if (iconList != null) {
                val textPrimaryColor = LionTheme.colors.TextPrimary
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val viewportWidth = 20f
                    val viewportHeight = 20f
                    val scaleX = size.width / viewportWidth
                    val scaleY = size.height / viewportHeight
                    val finalScale = minOf(scaleX, scaleY)
                    val translateX = (size.width - (viewportWidth * finalScale)) / 2f
                    val translateY = (size.height - (viewportHeight * finalScale)) / 2f

                    scale(finalScale, pivot = Offset.Zero) {
                        translate(translateX / finalScale, translateY / finalScale) {
                            iconList.forEach { pathStr ->
                                drawPath(SvgPaths.parse(pathStr), textPrimaryColor)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(Spacing.xs))

        Text(
            text = label,
            style = LionTypography.titleMedium,
            color = LionTheme.colors.TextPrimary
        )
    }
}

@Composable
private fun DashedDivider() {
    val lineColor = LionTheme.colors.TextPrimary
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
    ) {
        drawLine(
            color = lineColor.copy(alpha = 0.3f),
            start = Offset(0f, size.height / 2),
            end = Offset(size.width, size.height / 2),
            strokeWidth = 1f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        )
    }
}

@Preview
@Composable
private fun PreviewCornerMenu() {
    val hazeState = remember { HazeState() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background),
        contentAlignment = Alignment.Center
    ) {
        CornerMenu(hazeState = hazeState, onMenuItemClick = {})
    }
}
