package com.schwarckstudio.lionfitness.ui.components.body

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

data class HistoryItemData(
    val title: String,
    val date: String,
    val value: String
)

@Composable
fun MeasurementHistorySection(
    historyItems: List<HistoryItemData>,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(28.dp),
                spotColor = LionTheme.colors.ShadowColorLight
            )
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(28.dp))
            .padding(20.dp)
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.measurement_history_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = LionTheme.colors.TextPrimary
                )
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF007AFF).copy(alpha = 0.1f))
                        .clickable { onViewAllClick() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.measurement_history_view_all),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF007AFF)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // List
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                historyItems.forEachIndexed { index, item ->
                    if (index > 0) {
                        HorizontalDivider(
                            color = LionTheme.colors.CardBorder.copy(alpha = 0.5f),
                            thickness = 0.5.dp,
                            modifier = Modifier.padding(start = 20.dp) // Indent divider
                        )
                    }
                    HistoryItemRow(item)
                }
            }
        }
    }
}

@Composable
fun HistoryItemRow(item: HistoryItemData) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Dot
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(Color(0xFF007AFF), CircleShape)
        )
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = LionTheme.colors.TextPrimary
            )
            Text(
                text = item.date,
                style = MaterialTheme.typography.labelMedium,
                color = LionTheme.colors.TextSecondary
            )
        }
        
        Text(
            text = item.value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = LionTheme.colors.TextPrimary
        )
    }
}

@Preview
@Composable
fun PreviewMeasurementHistorySection() {
    LionFitnessTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            MeasurementHistorySection(
                historyItems = listOf(
                    HistoryItemData("Peso Corporal", "Hoy, 08:30", "76.8 kg"),
                    HistoryItemData("Perímetro Cintura", "Hoy, 08:35", "82.0 cm"),
                    HistoryItemData("Perímetro Pecho", "Ayer, 18:45", "108.5 cm")
                ),
                onViewAllClick = {}
            )
        }
    }
}
