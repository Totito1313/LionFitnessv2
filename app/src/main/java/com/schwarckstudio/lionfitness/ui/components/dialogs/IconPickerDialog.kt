package com.schwarckstudio.lionfitness.ui.components.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Radius
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild

/**
 * Dialog for selecting an icon for routines/programs.
 * Displays a grid of available LionIcons loaded from drawable resources.
 * Uses glassmorphism with blur effect matching the app's menu style.
 */
@Composable
fun IconPickerDialog(
    selectedIconKey: String?,
    onIconSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    hazeState: HazeState? = null
) {
    // Get all icons as key-resId pairs
    val allIcons = LionIcons.getAllIconResIds()
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val shape = RoundedCornerShape(Radius.cornerMenu)
        val isBlurEnabled = LionTheme.blurEnabled
        
        Box(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .heightIn(max = 520.dp) // Standard dialog width or customizable
                .shadow(
                    elevation = 8.dp,
                    shape = shape,
                    spotColor = LionTheme.colors.ShadowColor,
                    ambientColor = LionTheme.colors.ShadowColor
                )
                .clip(shape)
                .then(
                    if (isBlurEnabled && hazeState != null) {
                        Modifier.hazeChild(
                            state = hazeState,
                            style = dev.chrisbanes.haze.HazeStyle(
                                backgroundColor = LionTheme.colors.fondoMenus,
                                blurRadius = 50.dp,
                                tints = emptyList()
                            )
                        )
                    } else Modifier
                )
                .background(LionTheme.colors.fondoMenus.copy(alpha = if (isBlurEnabled && hazeState != null) 0.85f else 1f))
                .border(1.dp, LionTheme.colors.CardBorder.copy(alpha = 0.1f), shape)
                .padding(Spacing.lg)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                // Title
                Text(
                    text = "Seleccionar Icono",
                    style = LionTypography.headlineSmall,
                    color = LionTheme.colors.TextPrimary,
                    textAlign = TextAlign.Center
                )

                // Icon Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    items(allIcons) { (key, resId) ->
                        IconGridItem(
                            iconKey = key,
                            iconResId = resId,
                            isSelected = key == selectedIconKey,
                            onClick = { 
                                onIconSelected(key)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IconGridItem(
    iconKey: String,
    iconResId: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) {
        LionTheme.colors.AccentUser.copy(alpha = 0.2f)
    } else {
        LionTheme.colors.CardBackground.copy(alpha = 0.5f)
    }
    
    val borderColor = if (isSelected) {
        LionTheme.colors.AccentUser
    } else {
        Color.Transparent
    }

    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = iconResId),
            contentDescription = iconKey,
            tint = if (isSelected) LionTheme.colors.AccentUser else LionTheme.colors.TextPrimary,
            modifier = Modifier.size(28.dp)
        )
    }
}
