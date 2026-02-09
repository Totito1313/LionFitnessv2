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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons

/**
 * Data for a single set in history.
 */
data class HistorySetData(
    val setNumber: Int,
    val weight: Double,
    val reps: Int,
    val rpe: Float? = null
)

/**
 * Data for a single session in history.
 */
data class HistorySessionData(
    val date: String, // Formatted date string "15 Feb 2025"
    val sets: List<HistorySetData>,
    val totalVolume: Double
)

/**
 * Summary stats for the exercise history.
 */
data class ExerciseHistorySummary(
    val bestWeight: Double?,
    val bestVolume: Double?,
    val estimated1RM: Double?
)

/**
 * ExerciseHistorySheet - BottomSheet showing past session data for an exercise.
 * 
 * Features:
 * - Header with exercise name
 * - Summary cards: Best Weight (Blue), Best Volume (Orange), Est. 1RM (Green)
 * - Session list with date, sets, RPE badges, total volume
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseHistorySheet(
    exerciseName: String,
    summary: ExerciseHistorySummary,
    sessions: List<HistorySessionData>,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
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
                .padding(bottom = LionTheme.spacing.lg)
        ) {
            // Header
            Text(
                text = exerciseName,
                style = LionTypography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = LionTheme.colors.TextPrimary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            
            Text(
                text = "Historial",
                style = LionTypography.labelMedium,
                color = LionTheme.colors.TextSecondary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(LionTheme.spacing.md))
            
            // Summary Cards Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryCard(
                    label = "Mejor Peso",
                    value = summary.bestWeight?.let { "${it.toInt()} kg" } ?: "—",
                    color = LionTheme.colors.AccentBlue
                )
                SummaryCard(
                    label = "Mejor Vol.",
                    value = summary.bestVolume?.let { formatVolume(it) } ?: "—",
                    color = LionTheme.colors.Primary // Orange
                )
                SummaryCard(
                    label = "Est. 1RM",
                    value = summary.estimated1RM?.let { "${it.toInt()} kg" } ?: "—",
                    color = LionTheme.colors.AccentGreen
                )
            }
            
            Spacer(modifier = Modifier.height(LionTheme.spacing.md))
            
            // Sessions List
            if (sessions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = SamsungIcons.Time,
                            contentDescription = null,
                            tint = LionTheme.colors.TextSecondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(LionTheme.spacing.sm))
                        Text(
                            text = "Sin historial",
                            style = LionTypography.bodyMedium,
                            color = LionTheme.colors.TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(LionTheme.spacing.sm)
                ) {
                    items(sessions) { session ->
                        SessionCard(session = session)
                    }
                }
            }
        }
    }
}

/**
 * Summary stat card (Best Weight, Best Volume, Est. 1RM).
 */
@Composable
private fun SummaryCard(
    label: String,
    value: String,
    color: Color
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(LionTheme.radius.md))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = LionTheme.spacing.md, vertical = LionTheme.spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = LionTypography.labelSmall,
            color = LionTheme.colors.TextSecondary
        )
    }
}

/**
 * Individual session card in the history list.
 */
@Composable
private fun SessionCard(session: HistorySessionData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(LionTheme.radius.md))
            .background(LionTheme.colors.SurfaceVariant)
            .padding(LionTheme.spacing.sm)
    ) {
        // Date header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = session.date,
                style = LionTypography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = LionTheme.colors.TextPrimary
            )
            Text(
                text = "Vol: ${formatVolume(session.totalVolume)}",
                style = LionTypography.labelSmall,
                color = LionTheme.colors.TextSecondary
            )
        }
        
        Spacer(modifier = Modifier.height(LionTheme.spacing.xs))
        
        HorizontalDivider(
            color = LionTheme.colors.CardBorder.copy(alpha = 0.5f),
            thickness = 1.dp
        )
        
        Spacer(modifier = Modifier.height(LionTheme.spacing.xs))
        
        // Sets summary
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(LionTheme.spacing.sm)
        ) {
            session.sets.forEach { set ->
                SetHistoryChip(set = set)
            }
        }
    }
}

/**
 * Compact chip showing set data: weight x reps with optional RPE badge.
 */
@Composable
private fun SetHistoryChip(set: HistorySetData) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(LionTheme.radius.sm))
            .background(LionTheme.colors.Background)
            .padding(horizontal = LionTheme.spacing.xs, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${set.weight.toInt()} x ${set.reps}",
            style = LionTypography.labelSmall,
            color = LionTheme.colors.TextPrimary
        )
        
        // RPE badge if present
        if (set.rpe != null) {
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(getRpeColor(set.rpe.toInt()).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = set.rpe.toInt().toString(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = getRpeColor(set.rpe.toInt())
                )
            }
        }
    }
}

/**
 * Format volume for display (abbreviated for large numbers).
 */
private fun formatVolume(kg: Double): String {
    return if (kg >= 1000) {
        String.format("%.1fk kg", kg / 1000)
    } else {
        "${kg.toInt()} kg"
    }
}

// TODO: Add pagination for sessions
// TODO: Add sorting options (by date, by weight, by volume)
// TODO: Add workout link to view full workout details
