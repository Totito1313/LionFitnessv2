package com.schwarckstudio.lionfitness.ui.components.body

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

@Composable
fun WeightChartCard(
    currentWeight: String,
    weightChange: String,
    isWeightDown: Boolean,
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
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.weight_chart_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = LionTheme.colors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = currentWeight,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp
                            ),
                            color = LionTheme.colors.TextPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.unit_kg),
                            style = MaterialTheme.typography.bodyMedium,
                            color = LionTheme.colors.TextSecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }

                // Change Badge (kept as is, assumes weightChange passed in is localized or number)

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(if (isWeightDown) LionTheme.colors.AccentGreen.copy(alpha = 0.1f) else LionTheme.colors.AccentRed.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    // ... icon ...
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isWeightDown) {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = null,
                                tint = LionTheme.colors.AccentGreen,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = weightChange,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isWeightDown) LionTheme.colors.AccentGreen else LionTheme.colors.AccentRed
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.weight_chart_last_30_days),
                style = MaterialTheme.typography.labelSmall,
                color = LionTheme.colors.TextSecondary,
                modifier = Modifier.align(Alignment.End)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Graph Placeholder
            WeightGraph(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                points = listOf(0.5f, 0.4f, 0.6f, 0.3f, 0.7f, 0.5f) // Dummy data relative 0-1
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // X-Axis Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Localized Mock Dates
                val jan = stringResource(R.string.month_short_jan)
                val feb = stringResource(R.string.month_short_feb)
                val dates = listOf(
                    "1 $jan", "8 $jan", "15 $jan", "22 $jan", "29 $jan", "5 $feb"
                )
                dates.forEach { date ->
                    Text(
                        text = date,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = LionTheme.colors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun WeightGraph(
    modifier: Modifier = Modifier,
    points: List<Float>,
    lineColor: Color = Color(0xFF4A90E2) // Blue like in design
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val spacing = width / (points.size - 1)

        val path = Path()
        val dots = mutableListOf<Offset>()

        points.forEachIndexed { index, ratio ->
            val x = index * spacing
            val y = height - (ratio * height)
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
            dots.add(Offset(x, y))
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        )

        dots.forEach { dot ->
            drawCircle(
                color = Color.White,
                radius = 6.dp.toPx(),
                center = dot
            )
            drawCircle(
                color = lineColor,
                radius = 4.dp.toPx(),
                center = dot
            )
        }
    }
}

@Preview
@Composable
fun PreviewWeightChartCard() {
    LionFitnessTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            WeightChartCard(
                currentWeight = "76.8",
                weightChange = "1.7 kg",
                isWeightDown = true
            )
        }
    }
}
