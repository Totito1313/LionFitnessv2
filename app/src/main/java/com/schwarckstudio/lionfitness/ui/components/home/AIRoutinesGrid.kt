package com.schwarckstudio.lionfitness.ui.components.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme.colors
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons

/**
 * AI Routines Grid
 * Grid of AI recommended routines
 */

@Composable
fun AIRoutinesGrid(
    items: List<QuickRoutineItem>,
    title: String = "Recomendado por IA",
    emptyStateText: String = "No tienes rutinas IA",
    emptyStateButtonText: String = "Crear rutina IA",
    onItemClick: (QuickRoutineItem) -> Unit = {},
    onCreateClick: () -> Unit = {},
    onSeeAllClick: () -> Unit = {},
    onEmptyStateClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.TextPrimary,
                modifier = Modifier.padding(start = 0.dp)
            )
        }
        
        // Grid Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = colors.CardBackground, // Blur bg
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(10.dp)
        ) {
            if (items.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = SamsungIcons.ListAI,
                        contentDescription = null,
                        tint = colors.TextSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = emptyStateText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.TextSecondary
                    )
                     // Action Buttons Row
                     Row(
                         horizontalArrangement = Arrangement.spacedBy(12.dp),
                         verticalAlignment = Alignment.CenterVertically
                     ) {
                         // Action Button (Filled/Primary Style)
                         Box(
                             modifier = Modifier
                                 .height(36.dp)
                                 .clip(RoundedCornerShape(50))
                                 .background(colors.AccentUser)
                                 .clickable { onEmptyStateClick() }
                                 .padding(horizontal = 16.dp),
                             contentAlignment = Alignment.Center
                         ) {
                               Text(
                                  text = emptyStateButtonText,
                                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                  color = Color.White
                               )
                         }
                     }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    val chunkedItems = items.chunked(3)
                    chunkedItems.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { item ->
                                AIRoutineCard(
                                    item = item,
                                    onClick = { onItemClick(item) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            // Fill empty space if row is incomplete
                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AIRoutineCard(
    item: QuickRoutineItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconColor = colors.AccentUser
    Box(
        modifier = modifier
            .height(84.dp)
            .background(colors.Surface, RoundedCornerShape(23.dp))
            .clip(RoundedCornerShape(23.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        // Icon top left
        // Prioritize iconKey lookup
        val iconResId = item.iconKey?.let { com.schwarckstudio.lionfitness.ui.theme.LionIcons.getDrawableResId(it) }
        
        if (iconResId != null) {
             Icon(
                painter = androidx.compose.ui.res.painterResource(id = iconResId),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.TopStart)
            )
        } else if (item.iconPath != null) {
            androidx.compose.foundation.Canvas(modifier = Modifier
                .size(24.dp)
                .align(Alignment.TopStart)) {
                scale(size.width / 24f, size.height / 24f, pivot = androidx.compose.ui.geometry.Offset.Zero) {
                    val path = androidx.compose.ui.graphics.vector.PathParser().parsePathString(item.iconPath).toPath()
                    drawPath(path = path, color = iconColor)
                }
            }
        } else if (item.iconVector != null) {
            Icon(
                imageVector = item.iconVector,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.TopStart)
            )
        }
        
        // Title bottom left
        Text(
            text = item.title,
            fontSize = 13.sp,
            color = colors.TextPrimary,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 2.dp)
        )
        
        // Count bottom right
        if (item.count != null) {
            Text(
                text = item.count.toString(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colors.TextPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 2.dp)
            )
        }
    }
}

@Preview
@Composable
private fun PreviewAIRoutinesGrid() {
    val items = listOf(
        QuickRoutineItem(id = "1", title = "Full Body AI", iconPath = SamsungQuickRoutineIcons.Running, color = Color(0xFF30A198)),
        QuickRoutineItem(id = "2", title = "Cardio AI", iconPath = SamsungQuickRoutineIcons.EnergyScore, color = Color(0xFF30A198)),
        QuickRoutineItem(id = "3", title = "Fuerza AI", iconPath = SamsungQuickRoutineIcons.EnergyScore, color = Color(0xFF30A198))
    )
    
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.Background)
                .padding(16.dp)
        ) {
            AIRoutinesGrid(items = items)
        }
    }
}
