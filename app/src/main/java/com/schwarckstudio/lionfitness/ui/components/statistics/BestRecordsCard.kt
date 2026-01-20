package com.schwarckstudio.lionfitness.ui.components.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons

/**
 * Data class for record items
 */
data class RecordItemData(
    val exercise: String,
    val weight: String,
    val date: String
)

/**
 * Card showing best 1RM records
 */
@Composable
fun BestRecordsCard(
    records: List<RecordItemData>,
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
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.stats_records_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = LionTheme.colors.TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.stats_records_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(0xFFFFF8E1), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = stringResource(R.string.content_desc_trophy),
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                records.forEach { record ->
                    RecordItem(record)
                }
            }
        }
    }
}

@Composable
fun RecordItem(record: RecordItemData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LionTheme.colors.Background, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(LionTheme.colors.CardBackground, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = SamsungIcons.Workout,
                contentDescription = null,
                tint = LionTheme.colors.TextPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = record.exercise,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = LionTheme.colors.TextPrimary
            )
            Text(
                text = record.date,
                style = MaterialTheme.typography.labelSmall,
                color = LionTheme.colors.TextSecondary
            )
        }
        
        Text(
            text = record.weight,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = LionTheme.colors.TextPrimary
        )
    }
}

// --- PREVIEWS ---

@Preview(showBackground = true)
@Composable
private fun PreviewBestRecordsCard() {
    LionFitnessTheme {
        BestRecordsCard(
            records = listOf(
                RecordItemData(stringResource(R.string.exercise_squat), "140 kg", "12 Ene"),
                RecordItemData(stringResource(R.string.exercise_bench_press), "100 kg", "05 Feb"),
                RecordItemData(stringResource(R.string.exercise_deadlift), "160 kg", "20 Ene"),
                RecordItemData(stringResource(R.string.exercise_military_press), "60 kg", "01 Feb")
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewRecordItem() {
    LionFitnessTheme {
        RecordItem(
            record = RecordItemData("Sentadilla", "140 kg", "12 Ene")
        )
    }
}
