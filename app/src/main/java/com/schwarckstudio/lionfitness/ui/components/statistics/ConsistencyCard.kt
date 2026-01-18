package com.schwarckstudio.lionfitness.ui.components.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons

/**
 * Consistency tracking card with progress bar
 */
@Composable
fun ConsistencyCard(
    trainedDays: Int,
    targetDays: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(28.dp),
                spotColor = LionTheme.colors.ShadowColorLight
            )
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(28.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFE3F2FD), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = SamsungIcons.Calendar,
                    contentDescription = null,
                    tint = Color(0xFF2196F3),
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = stringResource(R.string.stats_consistency_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = LionTheme.colors.TextPrimary
            )
            Text(
                text = stringResource(R.string.stats_consistency_subtitle_format, trainedDays),
                style = MaterialTheme.typography.bodySmall,
                color = LionTheme.colors.TextSecondary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress Bar
            val progress = (trainedDays.toFloat() / targetDays.toFloat()).coerceIn(0f, 1f)
            Canvas(modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
            ) {
                // Track
                drawRoundRect(
                    color = Color(0xFFF1F1F3),
                    size = size,
                    cornerRadius = CornerRadius(100f)
                )
                // Indicator
                drawRoundRect(
                    color = Color(0xFF2196F3),
                    size = Size(size.width * progress, size.height),
                    cornerRadius = CornerRadius(100f)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = stringResource(R.string.stats_consistency_goal_format, targetDays),
                style = MaterialTheme.typography.labelSmall,
                color = LionTheme.colors.TextSecondary.copy(alpha = 0.7f)
            )
        }
    }
}

// --- PREVIEWS ---

@Preview(showBackground = true)
@Composable
private fun PreviewConsistencyCard() {
    LionFitnessTheme {
        ConsistencyCard(
            trainedDays = 12,
            targetDays = 20,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewConsistencyCardFull() {
    LionFitnessTheme {
        ConsistencyCard(
            trainedDays = 20,
            targetDays = 20,
            modifier = Modifier.padding(16.dp)
        )
    }
}
