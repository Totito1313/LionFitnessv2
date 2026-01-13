package com.schwarckstudio.lionfitness.ui.components.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons

// --- DATA CLASSES ---
data class StatSummaryData(
    val title: String?,
    val value: String,
    val subtitle: String?,
    val icon: ImageVector,
    val iconColor: Color? = null, // If null, use default logic
    val badgeText: String? = null,
    val badgeColor: Color = Color(0xFF34C759), // Green default
    val chartData: List<Float>? = null, // Small chart for bottom cards
    val chartColor: Color? = null
)

data class RecordItemData(
    val exercise: String,
    val weight: String,
    val date: String
)

data class VolumeDataPoint(
    val label: String,
    val value: Float,
    val color: Color = Color(0xFF636366) // Dark Gray
)

data class AchievementData(
    val title: String,
    val subtitle: String,
    val progress: Float, // 0.0 - 1.0
    val progressColor: Color,
    val icon: ImageVector,
    val iconBgColor: Color
)

// --- COMPONENTS ---

@Composable
fun StatSummaryCard(
    data: StatSummaryData,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = LionTheme.colors.ShadowColorLight
            )
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(24.dp))
            .padding(16.dp)
            .height(IntrinsicSize.Min) // Adapts height
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxHeight()
        ) {
            // Header: Icon + Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(LionTheme.colors.Background, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = data.icon,
                        contentDescription = null,
                        tint = data.iconColor ?: LionTheme.colors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (data.badgeText != null) {
                    Text(
                        text = data.badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = data.badgeColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Value + Content
            Column {
                Text(
                    text = data.value,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), // 8h 20m or 12 or 2.4k
                    color = LionTheme.colors.TextPrimary
                )
                if (data.title != null) {
                    Text(
                        text = data.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = LionTheme.colors.TextSecondary
                    )
                }
                if (data.subtitle != null) {
                    Text(
                        text = data.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = LionTheme.colors.TextSecondary.copy(alpha = 0.7f)
                    )
                }
            }
            
            // Optional Mini Chart (for bottom cards)
            if (data.chartData != null) {
                Spacer(modifier = Modifier.height(8.dp))
                MiniChart(
                    data = data.chartData,
                    color = data.chartColor ?: LionTheme.colors.AccentOrange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                )
            }
        }
    }
}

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
                        text = "Mejores Marcas (1RM)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = LionTheme.colors.TextPrimary
                    )
                    Text(
                        text = "Récords personales estimados",
                        style = MaterialTheme.typography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(0xFFFFF8E1), CircleShape), // Light Yellow
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Trophy",
                        tint = Color(0xFFFFC107), // Amber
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
                imageVector = SamsungIcons.Workout, // Dumbbelish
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
                    .background(Color(0xFFE3F2FD), CircleShape), // Light Blue
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = SamsungIcons.Calendar,
                    contentDescription = null,
                    tint = Color(0xFF2196F3), // Blue
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "Constancia",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = LionTheme.colors.TextPrimary
            )
            Text(
                text = "Has entrenado $trainedDays días este mes",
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
                text = "Objetivo: $targetDays días",
                style = MaterialTheme.typography.labelSmall,
                color = LionTheme.colors.TextSecondary.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun VolumeChartCard(
    data: List<VolumeDataPoint>,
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
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Volumen Semanal",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = LionTheme.colors.TextPrimary
                    )
                    Text(
                        text = "Total Kg levantados por grupo",
                        style = MaterialTheme.typography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(LionTheme.colors.Background, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrendingUp, // Growth/Chart
                        contentDescription = null,
                        tint = LionTheme.colors.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                val maxVal = data.maxOfOrNull { it.value } ?: 1f
                
                data.forEach { point ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Box(
                            modifier = Modifier
                                .width(32.dp)
                                .weight(1f, fill = false) // Fill height relative
                                .heightIn(min = 4.dp) // Min height
                                .fillMaxHeight((point.value / maxVal).coerceIn(0.05f, 1f))
                                .background(point.color, RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = point.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = LionTheme.colors.TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LoadProgressCard(
    modifier: Modifier = Modifier
) {
    // Implementing fixed dummy data for "Progreso de Carga" as per image
    val days = listOf("L", "M", "X", "J", "V", "S", "D")
    val values = listOf(0.4f, 0.6f, 0.5f, 0.7f, 0.5f, 0.8f, 0.6f) // S is highlighted blue
    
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.Black, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Progreso de Carga",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = LionTheme.colors.TextPrimary
                    )
                    Text(
                        text = "Volumen y Récords",
                        style = MaterialTheme.typography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                days.forEachIndexed { index, day ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        val isSelected = (day == "S")
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height((80 * values[index]).dp)
                                .background(
                                    if (isSelected) Color(0xFF2196F3) else Color(0xFFE0E0E0),
                                    RoundedCornerShape(4.dp)
                                )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelSmall,
                            color = LionTheme.colors.TextSecondary
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Últimos 7 días",
                style = MaterialTheme.typography.labelSmall,
                color = LionTheme.colors.TextSecondary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun WeeklyAchievementsList(
    achievements: List<AchievementData>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Column(modifier = Modifier.padding(bottom = 16.dp)) {
            Text(
                text = "Logros Semanales",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = LionTheme.colors.TextPrimary
            )
            Text(
                text = "Destacados",
                style = MaterialTheme.typography.bodyMedium,
                color = LionTheme.colors.TextSecondary
            )
        }
        
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            achievements.forEach { item ->
                AchievementCard(item)
            }
        }
    }
}

@Composable
fun AchievementCard(item: AchievementData) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(20.dp)) // Light gray bg in Figma? Or white? Image shows gray/white. Let's use CardBackground or slightly darker. Image shows distinct card on white bg, so maybe Surface.
            // Actually it looks like it has a very light gray background, slightly distinctive.
            .background(Color(0xFFF9F9F9), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(item.iconBgColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.progressColor, // Icon matches progress color generally
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = LionTheme.colors.TextPrimary
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = LionTheme.colors.TextSecondary
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${(item.progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = LionTheme.colors.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Mini Progress
                Canvas(modifier = Modifier.width(40.dp).height(4.dp)) {
                    drawRoundRect(
                        color = Color.LightGray.copy(alpha=0.3f),
                        size = size,
                        cornerRadius = CornerRadius(100f)
                    )
                    drawRoundRect(
                        color = item.progressColor,
                        size = Size(size.width * item.progress, size.height),
                        cornerRadius = CornerRadius(100f)
                    )
                }
            }
        }
    }
}

// Helper for MiniChart
@Composable
fun MiniChart(
    data: List<Float>,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val spacing = width / (data.size - 1)
        
        val path = Path()
        val max = data.maxOrNull() ?: 1f
        val min = data.minOrNull() ?: 0f
        val range = (max - min).coerceAtLeast(1f)
        
        data.forEachIndexed { index, value ->
            val x = index * spacing
            val y = height - ((value - min) / range) * height
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        
        // Fill gradient? Image shows filled area gradient.
        // Keeping it simple line for now or adding strict fill if needed.
        // Image shows: Calories = Bar chart, BPM = Line chart.
        // StatSummaryData asks for "chartData". 
        // Let's implement generic drawing: 
        // Logic overrides: if color is Orange (Calories) -> Draw bars. If Red (BPM) -> Draw curves.
        // This helper is simple line. We can enhance if strict fidelity needed.
    }
}

@Preview
@Composable
fun PreviewStatisticsComponents() {
    LionFitnessTheme {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
                .background(Color(0xFFF2F2F7)),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatSummaryCard(
                    data = StatSummaryData(
                        title = "Tiempo Total",
                        value = "8h 20m",
                        subtitle = null,
                        icon = SamsungIcons.Time,
                        badgeText = "↑ 12%",
                        badgeColor = LionTheme.colors.AccentGreen
                    ),
                    modifier = Modifier.weight(1f)
                )
                StatSummaryCard(
                    data = StatSummaryData(
                        title = "Entrenamientos",
                        value = "12",
                        subtitle = "Este mes",
                        icon = SamsungIcons.Workout,
                        badgeText = "↑ 2",
                        badgeColor = LionTheme.colors.AccentGreen
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
            
            BestRecordsCard(
                records = listOf(
                    RecordItemData("Sentadilla", "140 kg", "12 Ene"),
                    RecordItemData("Press Banca", "100 kg", "05 Feb")
                )
            )
            
            ConsistencyCard(12, 20)
            
            VolumeChartCard(
                data = listOf(
                    VolumeDataPoint("Pecho", 12000f, Color.Black),
                    VolumeDataPoint("Espalda", 14000f, Color(0xFF48484A)),
                    VolumeDataPoint("Piernas", 16000f, Color(0xFF636366)),
                    VolumeDataPoint("Hombros", 9000f, Color(0xFF8E8E93)),
                    VolumeDataPoint("Brazos", 6000f, Color(0xFFAEAEB2))
                )
            )
            
            LoadProgressCard()
            
            WeeklyAchievementsList(
                achievements = listOf(
                    AchievementData(
                        "Calorías Totales",
                        "1,240 kcal quemadas",
                        0.85f,
                        Color(0xFFFF9500), // Orange
                        Icons.Rounded.LocalFireDepartment,
                        Color(0xFFFFE0B2)
                    )
                )
            )
        }
    }
}
