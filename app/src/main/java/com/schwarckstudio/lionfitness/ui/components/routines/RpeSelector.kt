package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import kotlinx.coroutines.launch

/**
 * Data class representing an RPE value option.
 */
data class RpeOption(
    val value: Int,
    val description: String,
    val shortDescription: String
)

/**
 * RPE options following the standard 1-10 scale.
 */
val rpeOptions = listOf(
    RpeOption(1, "Muy fácil", "Fácil"),
    RpeOption(2, "Fácil", "Fácil"),
    RpeOption(3, "Moderado bajo", "Mod"),
    RpeOption(4, "Moderado", "Mod"),
    RpeOption(5, "Algo difícil", "Mod"),
    RpeOption(6, "Difícil", "Duro"),
    RpeOption(7, "Muy difícil", "Duro"),
    RpeOption(8, "Cerca del fallo", "Duro"),
    RpeOption(9, "1 rep reserva", "Máx"),
    RpeOption(10, "Fallo total", "Max")
)

/**
 * Returns the color for a given RPE value.
 * Lower values = Green (easy)
 * Medium values = Yellow/Orange (moderate)
 * Higher values = Red (hard/failure)
 */
@Composable
fun getRpeColor(rpe: Int): Color {
    return when (rpe) {
        1, 2 -> LionTheme.colors.AccentGreen
        3, 4 -> Color(0xFF7CB342) // Light green
        5, 6 -> LionTheme.colors.AccentOrange
        7, 8 -> LionTheme.colors.Primary // Orange
        9 -> Color(0xFFE53935) // Light red
        10 -> LionTheme.colors.AccentRed
        else -> LionTheme.colors.TextSecondary
    }
}

/**
 * RpeSelector - BottomSheet for selecting Rate of Perceived Exertion (RPE).
 * 
 * Features:
 * - 3-column grid layout with RPE values 1-10
 * - Color-coded by intensity (Green→Yellow→Orange→Red)
 * - Each button shows value + short description
 * - "Clear RPE" button at bottom
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RpeSelector(
    currentRpe: Float?,
    onRpeSelected: (Float?) -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val scope = rememberCoroutineScope()
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LionTheme.colors.Surface,
        shape = RoundedCornerShape(topStart = LionTheme.radius.xl, topEnd = LionTheme.radius.xl),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(LionTheme.colors.TextSecondary.copy(alpha = 0.3f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LionTheme.spacing.md)
                .padding(bottom = LionTheme.spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Text(
                text = "Seleccionar RPE",
                style = LionTypography.titleMedium,
                color = LionTheme.colors.TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            
            Spacer(modifier = Modifier.height(LionTheme.spacing.md))
            
            // 3-column grid of RPE options
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(horizontal = LionTheme.spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(LionTheme.spacing.sm),
                verticalArrangement = Arrangement.spacedBy(LionTheme.spacing.sm),
                modifier = Modifier.height(280.dp) // Fixed height for 4 rows
            ) {
                items(rpeOptions) { option ->
                    RpeButton(
                        option = option,
                        isSelected = currentRpe?.toInt() == option.value,
                        onClick = {
                            onRpeSelected(option.value.toFloat())
                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                onDismiss()
                            }
                        }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(LionTheme.spacing.md))
            
            // Clear RPE button
            TextButton(
                onClick = {
                    onRpeSelected(null)
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Limpiar RPE",
                    style = LionTypography.labelLarge,
                    color = LionTheme.colors.TextSecondary
                )
            }
        }
    }
}

/**
 * Individual RPE button in the grid.
 */
@Composable
private fun RpeButton(
    option: RpeOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) {
        getRpeColor(option.value)
    } else {
        LionTheme.colors.SurfaceVariant
    }
    
    val textColor = if (isSelected) {
        Color.White
    } else {
        LionTheme.colors.TextPrimary
    }
    
    val borderColor = if (isSelected) {
        getRpeColor(option.value)
    } else {
        LionTheme.colors.CardBorder
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(LionTheme.radius.md))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(LionTheme.radius.md)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = option.value.toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) textColor else getRpeColor(option.value)
            )
            Text(
                text = option.shortDescription,
                style = LionTypography.labelSmall,
                color = textColor.copy(alpha = if (isSelected) 0.9f else 0.6f),
                textAlign = TextAlign.Center
            )
        }
    }
}

// TODO: Add RpeDisplay component for inline display of RPE value
