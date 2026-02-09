package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Placeholder model for history entry, match with actual domain model if exists
data class ExerciseHistoryEntry(
    val date: Long,
    val sets: List<HistorySet>,
    val workoutName: String
)

data class HistorySet(
    val weight: Double,
    val reps: Int,
    val rpe: Float? = null
)

// Mock Data Source for UI dev
val MOCK_HISTORY_ENTRIES = listOf(
    ExerciseHistoryEntry(
        date = System.currentTimeMillis() - 86400000 * 2,
        sets = listOf(
            HistorySet(100.0, 10, 8f),
            HistorySet(100.0, 8, 9f),
            HistorySet(90.0, 12, 10f)
        ),
        workoutName = "Push Day"
    ),
    ExerciseHistoryEntry(
        date = System.currentTimeMillis() - 86400000 * 5,
        sets = listOf(
            HistorySet(95.0, 10, 8f),
            HistorySet(95.0, 10, 8.5f),
            HistorySet(95.0, 9, 9f)
        ),
        workoutName = "Push Day"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseHistorySheet(
    exerciseId: Long,
    exerciseName: String,
    onClose: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    // In real app, fetch history based on exerciseId. Using Mock for now.
    val history = MOCK_HISTORY_ENTRIES

    val bestWeight = remember(history) {
        history.flatMap { it.sets }.maxOfOrNull { it.weight } ?: 0.0
    }
    
    val bestVolume = remember(history) {
        history.maxOfOrNull { entry -> 
            entry.sets.sumOf { it.weight * it.reps }
        } ?: 0.0
    }
    
    val est1RM = remember(history) {
        history.flatMap { it.sets }.maxOfOrNull { set ->
            if (set.reps <= 12) set.weight * (1 + set.reps / 30.0) else 0.0
        } ?: 0.0
    }

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheetState,
        containerColor = LionTheme.colors.Surface,
        shape = RoundedCornerShape(topStart = LionTheme.radius.xl, topEnd = LionTheme.radius.xl)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = LionTheme.spacing.lg)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LionTheme.spacing.md, vertical = LionTheme.spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "History",
                        style = LionTypography.titleMedium,
                        color = LionTheme.colors.TextPrimary
                    )
                    Text(
                        text = exerciseName,
                        style = LionTypography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = LionTheme.colors.TextSecondary
                    )
                }
            }
            
            // Stats Row
            if (history.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = LionTheme.spacing.md, vertical = LionTheme.spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(LionTheme.spacing.sm)
                ) {
                    StatCard(
                        value = "${bestWeight.toInt()}kg",
                        label = "Best Weight",
                        color = LionTheme.colors.AccentBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = "${bestVolume.toInt()}kg",
                        label = "Best Volume",
                        color = LionTheme.colors.AccentOrange,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = "${est1RM.toInt()}kg",
                        label = "Est. 1RM",
                        color = LionTheme.colors.AccentGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(LionTheme.spacing.sm))
            
            // History List
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = LionTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(LionTheme.spacing.sm)
            ) {
                if (history.isEmpty()) {
                    item {
                        Text(
                            text = "No history available",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = LionTheme.spacing.xl),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = LionTheme.colors.TextSecondary
                        )
                    }
                } else {
                    items(history) { entry ->
                        HistoryEntryCard(entry)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(LionTheme.radius.md))
            .background(color.copy(alpha = 0.08f))
            .padding(LionTheme.spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = LionTypography.labelLarge, // Larger?
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = LionTypography.labelSmall,
            fontSize = 10.sp,
            color = LionTheme.colors.TextSecondary
        )
    }
}

@Composable
private fun HistoryEntryCard(entry: ExerciseHistoryEntry) {
    val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
    val dateStr = dateFormat.format(Date(entry.date))
    val volume = entry.sets.sumOf { it.weight * it.reps }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(LionTheme.radius.md))
            .background(LionTheme.colors.SurfaceVariant.copy(alpha = 0.5f))
            .padding(LionTheme.spacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = LionTheme.colors.TextSecondary,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = dateStr,
                    style = LionTypography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = LionTheme.colors.TextPrimary
                )
            }
            
            Text(
                text = "${daysAgo(entry.date)}",
                style = LionTypography.labelSmall,
                color = LionTheme.colors.TextSecondary,
                modifier = Modifier
                    .background(LionTheme.colors.SurfaceVariant, RoundedCornerShape(100))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(LionTheme.spacing.sm))
        
        // Sets
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            entry.sets.forEachIndexed { index, set ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}",
                        modifier = Modifier.width(24.dp),
                        style = LionTypography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = LionTheme.colors.TextSecondary
                    )
                    Text(
                        text = "${set.weight.toInt()}kg x ${set.reps}",
                        modifier = Modifier.weight(1f),
                        style = LionTypography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = LionTheme.colors.TextPrimary
                    )
                    
                    if (set.rpe != null) {
                        Text(
                            text = "RPE ${set.rpe}",
                            style = LionTypography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = LionTheme.colors.AccentOrange,
                            modifier = Modifier
                                .background(LionTheme.colors.AccentOrange.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(LionTheme.spacing.sm))
        androidx.compose.material3.HorizontalDivider(color = LionTheme.colors.CardBorder.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(LionTheme.spacing.xs))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.TrendingUp, null, tint = LionTheme.colors.TextSecondary, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Vol: ${volume.toInt()}kg",
                style = LionTypography.labelSmall,
                color = LionTheme.colors.TextSecondary
            )
        }
    }
}

private fun daysAgo(dateMillis: Long): String {
    val diff = System.currentTimeMillis() - dateMillis
    val days = diff / (1000 * 60 * 60 * 24)
    return when (days) {
        0L -> "Today"
        1L -> "Yesterday"
        else -> "${days}d ago"
    }
}
