package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons

/**
 * Single Stat Box for Summary Row
 */
@Composable
fun ExerciseSummaryStat(
    modifier: Modifier = Modifier,
    icon: ImageVector, // Keep it generic if possible, or pass painter
    iconTint: Color,
    iconBg: Color,
    value: String,
    label: String
) {
    val secondaryTextColor = LionTheme.colors.TextSecondary

    Column(
        modifier = modifier
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(16.dp))
            .padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(iconBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = LionTypography.titleMedium.copy(fontSize = 16.sp), // Slightly bigger
            color = LionTheme.colors.TextPrimary
        )
        Text(
            text = label,
            style = LionTypography.labelSmall.copy(fontSize = 10.sp),
            color = secondaryTextColor
        )
    }
}

@Preview
@Composable
fun PreviewSummaryRow() {
    LionFitnessTheme {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .background(LionTheme.colors.Background),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExerciseSummaryStat(
                Modifier.weight(1f),
                icon = SamsungIcons.WeightScale, // Placeholder icon
                iconTint = Color(0xFFFBC02D),
                iconBg = Color(0xFFFFF9C4),
                value = "32 kg",
                label = "1RM Est."
            )
            ExerciseSummaryStat(
                Modifier.weight(1f),
                icon = SamsungIcons.TimeOutline,
                iconTint = Color(0xFF42A5F5),
                iconBg = Color(0xFFE3F2FD),
                value = "142",
                label = "Series Tot."
            )
            ExerciseSummaryStat(
                Modifier.weight(1f),
                icon = SamsungIcons.EnergyScore,
                iconTint = Color(0xFF66BB6A),
                iconBg = Color(0xFFE8F5E9),
                value = "1,200 kg",
                label = "Vol. Max"
            )
        }
    }
}

/**
 * List Item for Recent History
 */
@Composable
fun ExerciseHistoryItem(
    date: String,
    details: String,
    weight: String
) {
    val secondaryTextColor = LionTheme.colors.TextSecondary
    val backgroundColor = LionTheme.colors.Background

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Calendar Icon Container
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(backgroundColor, CircleShape), // Light gray bg
            contentAlignment = Alignment.Center
        ) {
             Icon(
                 imageVector = Icons.Default.DateRange, // Using generic Vector instead of potentially missing drawable
                 contentDescription = null,
                 tint = secondaryTextColor,
                 modifier = Modifier.size(20.dp)
             )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = date,
                style = LionTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = LionTheme.colors.TextPrimary
            )
            Text(
                text = details,
                style = LionTypography.labelMedium,
                color = secondaryTextColor
            )
        }
        
        Text(
            text = weight,
            style = LionTypography.titleMedium,
            color = LionTheme.colors.TextPrimary
        )
    }
}

@Preview
@Composable
fun PreviewHistoryItem() {
    LionFitnessTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ExerciseHistoryItem("05 Feb", "4 Series x 7 Reps", "30 kg")
            ExerciseHistoryItem("02 Feb", "4 Series x 6 Reps", "30 kg")
        }
    }
}
