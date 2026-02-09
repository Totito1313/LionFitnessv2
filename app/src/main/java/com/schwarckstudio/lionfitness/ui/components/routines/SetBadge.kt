package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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

/**
 * SetBadge - Circular badge displaying the set number with color-coded type indication.
 * 
 * Colors by SetType:
 * - NORMAL: Blue (AccentBlue)
 * - WARMUP: Orange (Primary/Warning)
 * - DROP_SET: Purple (AccentPurple)
 * - FAILURE: Red (AccentRed)
 * - Others: Various accent colors
 * 
 * Can be interactive (click to change type) or static (display only).
 */
@Composable
fun SetBadge(
    setNumber: Int,
    setType: SetType,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    isClickable: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val backgroundColor by animateColorAsState(
        targetValue = getSetTypeColor(setType),
        animationSpec = spring(),
        label = "badgeColor"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (isClickable) 1f else 1f,
        animationSpec = spring(),
        label = "badgeScale"
    )
    
    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .background(backgroundColor)
            .then(
                if (isClickable && onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        val displayText = getSetBadgeText(setNumber, setType)
        Text(
            text = displayText,
            color = Color.White,
            fontSize = when {
                size <= 24.dp -> 10.sp
                size <= 28.dp -> 11.sp
                else -> 12.sp
            },
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Returns the appropriate color for each SetType following the Figma design.
 */
@Composable
fun getSetTypeColor(setType: SetType): Color {
    return when (setType) {
        SetType.NORMAL -> LionTheme.colors.AccentBlue
        SetType.WARMUP -> LionTheme.colors.Primary // Orange
        SetType.DROP_SET -> LionTheme.colors.AccentPurple
        SetType.FAILURE -> LionTheme.colors.AccentRed
        SetType.TABATA -> LionTheme.colors.AccentGreen
        SetType.PARTIAL_REPS -> LionTheme.colors.AccentOrange
        SetType.MYO_REPS -> LionTheme.colors.AccentPurple.copy(alpha = 0.8f)
        SetType.FEEDER_SET -> LionTheme.colors.AccentBlue.copy(alpha = 0.7f)
        SetType.TOP_SET -> LionTheme.colors.AccentGreen
        SetType.BACK_OFF_SET -> LionTheme.colors.TextSecondary
    }
}

/**
 * Returns the text to display in the badge.
 * For NORMAL sets: just the number
 * For special sets: the short code (W, D, F, etc.)
 */
private fun getSetBadgeText(setNumber: Int, setType: SetType): String {
    val shortCode = setType.toShortCode()
    return if (shortCode.isEmpty()) {
        setNumber.toString()
    } else {
        shortCode
    }
}

// TODO: Add SetTypePicker component for dropdown selection of SetType
