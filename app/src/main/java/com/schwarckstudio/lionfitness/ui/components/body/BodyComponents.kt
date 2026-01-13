package com.schwarckstudio.lionfitness.ui.components.body

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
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
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons

/**
 * Data class for individual measurement items.
 */
data class MeasurementItemData(
    val label: String,
    val value: String,
    val unit: String
)

/**
 * Card displaying body measurements control with navigation.
 */
@Composable
fun BodyMeasurementsControlCard(
    measurements: List<MeasurementItemData>,
    onClick: () -> Unit,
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
            .clickable { onClick() }
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFFAF52DE).copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = SamsungIcons.Height,
                            contentDescription = null,
                            tint = Color(0xFFAF52DE),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Medidas Corporales",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = LionTheme.colors.TextPrimary
                        )
                        Text(
                            text = "8 puntos de control",
                            style = MaterialTheme.typography.bodySmall,
                            color = LionTheme.colors.TextSecondary
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    tint = LionTheme.colors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }

            // Items Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                measurements.take(3).forEach { item ->
                    MeasurementItemBox(
                        item = item,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Individual measurement item box.
 */
@Composable
fun MeasurementItemBox(
    item: MeasurementItemData,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(LionTheme.colors.Background, RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = LionTheme.colors.TextSecondary.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = item.value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = LionTheme.colors.TextPrimary
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = item.unit,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = LionTheme.colors.TextSecondary,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

@Preview
@Composable
fun PreviewBodyMeasurementsControlCard() {
    LionFitnessTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            BodyMeasurementsControlCard(
                measurements = listOf(
                    MeasurementItemData("PECHO", "108.5", "cm"),
                    MeasurementItemData("CINTURA", "82.0", "cm"),
                    MeasurementItemData("BÍCEPS", "38.2", "cm")
                ),
                onClick = {}
            )
        }
    }
}
