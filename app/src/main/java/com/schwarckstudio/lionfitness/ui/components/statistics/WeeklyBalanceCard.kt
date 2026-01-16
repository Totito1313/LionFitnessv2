package com.schwarckstudio.lionfitness.ui.components.statistics

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class WeeklyBalanceTab {
    RADAR,
    OBJETIVOS,
    AI_TIPS
}

/**
 * Weekly Balance Card - Main container with 3 tabs
 */
@Composable
fun WeeklyBalanceCard(
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(WeeklyBalanceTab.RADAR) }
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(28.dp),
                spotColor = LionTheme.colors.ShadowColorLight
            )
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(28.dp))
            .padding(20.dp)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
    ) {
        Column {
            // Title
            Text(
                text = "Balance Semanal",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = LionTheme.colors.TextPrimary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Tab Bar
            WeeklyBalanceTabBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Content based on selected tab
            androidx.compose.animation.AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    if (targetState.ordinal > initialState.ordinal) {
                        // Moving to the right: Slide in from right, slide out to left
                        (androidx.compose.animation.slideInHorizontally { height -> height } + androidx.compose.animation.fadeIn())
                            .togetherWith(androidx.compose.animation.slideOutHorizontally { height -> -height } + androidx.compose.animation.fadeOut())
                    } else {
                        // Moving to the left: Slide in from left, slide out to right
                        (androidx.compose.animation.slideInHorizontally { height -> -height } + androidx.compose.animation.fadeIn())
                            .togetherWith(androidx.compose.animation.slideOutHorizontally { height -> height } + androidx.compose.animation.fadeOut())
                    }
                },
                label = "weeklyBalanceContent"
            ) { targetTab ->
                when (targetTab) {
                    WeeklyBalanceTab.RADAR -> RadarTabContent()
                    WeeklyBalanceTab.OBJETIVOS -> GoalsTabContent()
                    WeeklyBalanceTab.AI_TIPS -> AITipsTabContent()
                }
            }
        }
    }
}

@Composable
private fun WeeklyBalanceTabBar(
    selectedTab: WeeklyBalanceTab,
    onTabSelected: (WeeklyBalanceTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(LionTheme.colors.Background, RoundedCornerShape(100.dp))
            .padding(4.dp)
            .height(IntrinsicSize.Min) // Ensure height is determined by children
    ) {
        // Sliding Indicator using Bias
        val indicatorBias by androidx.compose.animation.core.animateFloatAsState(
            targetValue = when (selectedTab) {
                WeeklyBalanceTab.RADAR -> -1f
                WeeklyBalanceTab.OBJETIVOS -> 0f
                WeeklyBalanceTab.AI_TIPS -> 1f
            },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "indicatorBias"
        )

        // Indicator Box
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.333f) // Exactly 1/3 width
                .align(androidx.compose.ui.BiasAlignment(indicatorBias, 0f))
                .shadow(elevation = 2.dp, shape = RoundedCornerShape(100.dp))
                .background(LionTheme.colors.CardBackground, RoundedCornerShape(100.dp))
        )

        // Tab Content
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TabItem(
                text = "Radar",
                isSelected = selectedTab == WeeklyBalanceTab.RADAR,
                onClick = { onTabSelected(WeeklyBalanceTab.RADAR) },
                modifier = Modifier.weight(1f)
            )
            TabItem(
                text = "Objetivos",
                isSelected = selectedTab == WeeklyBalanceTab.OBJETIVOS,
                onClick = { onTabSelected(WeeklyBalanceTab.OBJETIVOS) },
                modifier = Modifier.weight(1f)
            )
            TabItemWithIcon(
                text = "AI Tips",
                icon = SamsungIcons.AI,
                isSelected = selectedTab == WeeklyBalanceTab.AI_TIPS,
                onClick = { onTabSelected(WeeklyBalanceTab.AI_TIPS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TabItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor by animateColorAsState(
        targetValue = if (isSelected) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary,
        label = "tabText"
    )
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun TabItemWithIcon(
    text: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF7C3AED) else LionTheme.colors.TextSecondary,
        label = "tabContent"
    )
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

// -----------------------------------------------------------------------------
// RADAR TAB CONTENT
// -----------------------------------------------------------------------------

@Composable
private fun RadarTabContent(
    modifier: Modifier = Modifier
) {
    // Sample data
    val radarData = listOf(
        RadarDataPoint("Cardio", 0.85f),
        RadarDataPoint("Fuerza", 0.75f),
        RadarDataPoint("Flex.", 0.65f),
        RadarDataPoint("Sueño", 0.70f),
        RadarDataPoint("Recup.", 0.60f),
        RadarDataPoint("Dieta", 0.80f)
    )
    val score = 85
    
    Column(modifier = modifier.fillMaxWidth()) {
        // Score Badge
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopEnd
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(LionTheme.colors.Background)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Puntaje: $score/100",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = LionTheme.colors.TextSecondary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))
        
        // Radar Chart
        RadarChart(
            data = radarData,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        // Info Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoChip(
                icon = SamsungIcons.Bolt,
                iconColor = Color(0xFFFFB800),
                label = "Enfoque",
                value = "Resistencia",
                modifier = Modifier.weight(1f)
            )
            InfoChip(
                icon = Icons.Rounded.MonitorHeart,
                iconColor = Color(0xFF007AFF),
                label = "Intensidad",
                value = "Moderada",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private data class RadarDataPoint(
    val label: String,
    val value: Float // 0.0 - 1.0
)

@Composable
private fun RadarChart(
    data: List<RadarDataPoint>,
    modifier: Modifier = Modifier
) {
    val gridColor = LionTheme.colors.TextSecondary.copy(alpha = 0.3f)
    val fillColor = LionTheme.colors.TextSecondary.copy(alpha = 0.2f)
    val strokeColor = LionTheme.colors.TextPrimary
    val labelColor = LionTheme.colors.TextSecondary
    
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(40.dp)
        ) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = size.minDimension / 2
            val angleStep = (2 * PI / data.size).toFloat()
            
            // Draw grid circles
            for (level in 1..4) {
                val r = radius * level / 4
                drawCircle(
                    color = gridColor,
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            
            // Draw axis lines
            data.forEachIndexed { index, _ ->
                val angle = -PI.toFloat() / 2 + index * angleStep
                val endX = center.x + radius * cos(angle)
                val endY = center.y + radius * sin(angle)
                drawLine(
                    color = gridColor,
                    start = center,
                    end = Offset(endX, endY),
                    strokeWidth = 1.dp.toPx()
                )
            }
            
            // Draw data polygon
            val dataPath = Path()
            data.forEachIndexed { index, point ->
                val angle = -PI.toFloat() / 2 + index * angleStep
                val r = radius * point.value
                val x = center.x + r * cos(angle)
                val y = center.y + r * sin(angle)
                if (index == 0) {
                    dataPath.moveTo(x, y)
                } else {
                    dataPath.lineTo(x, y)
                }
            }
            dataPath.close()
            
            // Fill
            drawPath(
                path = dataPath,
                color = fillColor
            )
            
            // Stroke
            drawPath(
                path = dataPath,
                color = strokeColor,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        
        // Labels around the chart
        data.forEachIndexed { index, point ->
            val angleStep = 360f / data.size
            val angle = -90f + index * angleStep
            val labelRadius = 0.85f // Position labels outside the chart
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                contentAlignment = when (index) {
                    0 -> Alignment.TopCenter
                    1 -> Alignment.CenterEnd
                    2 -> Alignment.BottomEnd
                    3 -> Alignment.BottomCenter
                    4 -> Alignment.BottomStart
                    5 -> Alignment.CenterStart
                    else -> Alignment.Center
                }
            ) {
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun InfoChip(
    icon: ImageVector,
    iconColor: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(LionTheme.colors.Background)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = LionTheme.colors.TextSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = LionTheme.colors.TextPrimary
            )
        }
    }
}

// -----------------------------------------------------------------------------
// GOALS TAB CONTENT
// -----------------------------------------------------------------------------

@Composable
private fun GoalsTabContent(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Progress Cards Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GoalProgressCard(
                title = "CALORÍAS",
                current = 1850,
                target = 2200,
                icon = Icons.Rounded.LocalFireDepartment,
                iconColor = Color(0xFFFF9500),
                progressColor = Color(0xFFE0E0E0),
                modifier = Modifier.weight(1f)
            )
            GoalProgressCard(
                title = "ACTIVIDAD",
                current = 45,
                target = 60,
                icon = SamsungIcons.Time,
                iconColor = Color(0xFF007AFF),
                progressColor = Color(0xFF007AFF),
                modifier = Modifier.weight(1f)
            )
        }
        
        // PR Records
        PRRecordCard(
            exercise = "Bench Press",
            weight = "100",
            unit = "kg",
            improvement = "+5kg"
        )
        PRRecordCard(
            exercise = "Sqaut",
            weight = "140",
            unit = "kg",
            improvement = "+10kg"
        )
        PRRecordCard(
            exercise = "Sqaut",
            weight = "140",
            unit = "kg",
            improvement = "+10kg"
        )
    }
}

@Composable
private fun GoalProgressCard(
    title: String,
    current: Int,
    target: Int,
    icon: ImageVector,
    iconColor: Color,
    progressColor: Color,
    modifier: Modifier = Modifier
) {
    val progress = (current.toFloat() / target).coerceIn(0f, 1f)
    
    Box(
        modifier = modifier
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = LionTheme.colors.ShadowColorLight
            )
            .background(LionTheme.colors.Background, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp
                    ),
                    color = LionTheme.colors.TextSecondary
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = current.toString(),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = LionTheme.colors.TextPrimary
                )
                Text(
                    text = "/$target",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LionTheme.colors.TextSecondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Progress Bar
            Canvas(
                modifier = Modifier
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
                    color = progressColor,
                    size = Size(size.width * progress, size.height),
                    cornerRadius = CornerRadius(100f)
                )
            }
        }
    }
}

@Composable
private fun PRRecordCard(
    exercise: String,
    weight: String,
    unit: String,
    improvement: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = LionTheme.colors.ShadowColorLight
            )
            .background(LionTheme.colors.Background, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Trophy Icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFFFFF8E1), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Text content
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = exercise,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = LionTheme.colors.TextPrimary
                    )
                    // NEW PR Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "NEW PR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            ),
                            color = Color.White
                        )
                    }
                }
                Text(
                    text = "Superaste tu marca anterior",
                    style = MaterialTheme.typography.labelSmall,
                    color = LionTheme.colors.TextSecondary
                )
            }
            
            // Weight
            Column(horizontalAlignment = Alignment.End) {
                Row(
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = weight,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = LionTheme.colors.TextPrimary
                    )
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.bodySmall,
                        color = LionTheme.colors.TextSecondary,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
                Text(
                    text = improvement,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF00A63E)
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// AI TIPS TAB CONTENT
// -----------------------------------------------------------------------------

@Composable
private fun AITipsTabContent(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Insight Card with gradient border
        AIInsightCard(
            improvementPercentage = "12%",
            message = "Basado en tu historial, estás listo para aumentar la carga en sentadillas.",
            onGenerateRoutine = { /* TODO */ },
            onViewPrediction = { /* TODO */ }
        )
        
        // Weekly Goal Row
        WeeklyGoalRow(
            completedSessions = 4,
            totalSessions = 5,
            onClick = { /* TODO */ }
        )
    }
}

@Composable
private fun AIInsightCard(
    improvementPercentage: String,
    message: String,
    onGenerateRoutine: () -> Unit,
    onViewPrediction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradientBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF7C3AED), // Purple
            Color(0xFFEC4899), // Pink
            Color(0xFF3B82F6)  // Blue
        )
    )
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = 2.dp,
                brush = gradientBrush,
                shape = RoundedCornerShape(20.dp)
            )
            .background(LionTheme.colors.Background)
            .padding(16.dp)
    ) {
        Column {
            // Header with AI icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = SamsungIcons.AI,
                    contentDescription = null,
                    tint = Color(0xFF7C3AED),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Resumen Inteligente",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF7C3AED)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Message with highlighted percentage
            Text(
                text = buildAnnotatedString {
                    append("Tu rendimiento de fuerza ha mejorado un ")
                    withStyle(SpanStyle(color = Color(0xFF7C3AED), fontWeight = FontWeight.Bold)) {
                        append(improvementPercentage)
                    }
                    append(message)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = LionTheme.colors.TextPrimary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Action Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Primary Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color(0xFF007AFF))
                        .clickable(onClick = onGenerateRoutine)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Generar Rutina",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                }
                
                // Secondary Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .border(1.dp, Color(0xFF007AFF), RoundedCornerShape(100.dp))
                        .clickable(onClick = onViewPrediction)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Ver Predicción",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF007AFF)
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyGoalRow(
    completedSessions: Int,
    totalSessions: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = LionTheme.colors.ShadowColorLight
            )
            .background(LionTheme.colors.Background, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFFE8F5E9), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Flag,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Text
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Objetivo Semanal",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = LionTheme.colors.TextPrimary
                )
                Text(
                    text = "$completedSessions/$totalSessions sesiones completadas",
                    style = MaterialTheme.typography.labelSmall,
                    color = LionTheme.colors.TextSecondary
                )
            }
            
            // Chevron
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = LionTheme.colors.TextSecondary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// --- PREVIEWS ---

@Preview(showBackground = true)
@Composable
private fun PreviewWeeklyBalanceCard() {
    LionFitnessTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            WeeklyBalanceCard()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GoalsTabContentPreview() {
    LionFitnessTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            GoalsTabContent()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AITipsTabContentPreview() {
    LionFitnessTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            AITipsTabContent()
        }
    }
}
