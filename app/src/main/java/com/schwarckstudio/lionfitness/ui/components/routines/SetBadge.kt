package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check

/**
 * SetBadge - Circular badge displaying the set number with color-coded type indication.
 * Matches Figma design: Transparent background with colored border and text.
 */
@Composable
fun SetBadge(
    setNumber: Int,
    setType: SetType,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    isClickable: Boolean = false,
    isActive: Boolean = false,
    isCompleted: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val style = getSetBadgeStyle(setType, isCompleted)
    
    val backgroundColor by animateColorAsState(
        targetValue = style.containerColor,
        animationSpec = spring(),
        label = "badgeBg"
    )
    
    val borderColor by animateColorAsState(
        targetValue = style.borderColor,
        animationSpec = spring(),
        label = "badgeBorder"
    )

    val textColor by animateColorAsState(
        targetValue = style.textColor,
        animationSpec = spring(),
        label = "badgeText"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (isActive && !isCompleted) 1.1f else 1f,
        animationSpec = spring(),
        label = "badgeScale"
    )
    
    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .background(backgroundColor)
            .border(1.dp, borderColor, CircleShape)
            .then(
                if (isClickable && onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        val displayText = if (isCompleted) null else getSetBadgeText(setNumber, setType)
        
        if (isCompleted) {
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.5f)
            )
        } else {
            Text(
                text = displayText ?: "",
                color = textColor,
                fontSize = when {
                    size <= 24.dp -> 10.sp
                    size <= 28.dp -> 11.sp
                    else -> 12.sp
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}

data class SetBadgeStyle(
    val textColor: Color,
    val containerColor: Color,
    val borderColor: Color
)

@Composable
fun getSetBadgeStyle(type: SetType, isCompleted: Boolean): SetBadgeStyle {
    val colors = LionTheme.colors
    
    if (isCompleted) {
        return SetBadgeStyle(
            textColor = Color.White,
            containerColor = colors.AccentGreen,
            borderColor = colors.AccentGreen
        )
    }

    return when (type) {
        SetType.NORMAL -> SetBadgeStyle(
            textColor = colors.AccentBlue,
            containerColor = colors.AccentBlue.copy(alpha = 0.1f),
            borderColor = colors.AccentBlue.copy(alpha = 0.2f)
        )
        SetType.WARMUP -> SetBadgeStyle(
            textColor = colors.AccentOrange, // Using AccentOrange instead of Primary for consistency
            containerColor = colors.AccentOrange.copy(alpha = 0.1f),
            borderColor = colors.AccentOrange.copy(alpha = 0.2f)
        )
        SetType.DROP_SET -> SetBadgeStyle(
            textColor = colors.AccentPurple,
            containerColor = colors.AccentPurple.copy(alpha = 0.1f),
            borderColor = colors.AccentPurple.copy(alpha = 0.2f)
        )
        SetType.FAILURE -> SetBadgeStyle(
            textColor = colors.AccentRed,
            containerColor = colors.AccentRed.copy(alpha = 0.1f),
            borderColor = colors.AccentRed.copy(alpha = 0.2f)
        )
        SetType.TABATA -> SetBadgeStyle(
            textColor = colors.AccentGreen,
            containerColor = colors.AccentGreen.copy(alpha = 0.1f),
            borderColor = colors.AccentGreen.copy(alpha = 0.2f)
        )
        // Defaults for others
        else -> SetBadgeStyle(
            textColor = colors.TextSecondary,
            containerColor = colors.TextSecondary.copy(alpha = 0.1f),
            borderColor = colors.TextSecondary.copy(alpha = 0.2f)
        )
    }
}

/**
 * Legacy helper for direct color access if needed elsewhere
 */
@Composable
fun getSetTypeColor(setType: SetType): Color {
    return getSetBadgeStyle(setType, false).textColor
}

private fun getSetBadgeText(setNumber: Int, setType: SetType): String {
    val shortCode = setType.toShortCode()
    return if (shortCode.isEmpty()) {
        setNumber.toString()
    } else {
        shortCode
    }
}

