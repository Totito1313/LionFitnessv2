package com.schwarckstudio.lionfitness.ui.components.home

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Weekly Routine Card - Pixel-perfect Figma implementation
 * Based on Figma node 4:1071 and user screenshot
 */

// Samsung Galaxy AI / Activity icon path
private object SamsungRoutineIcons {

    val calendar = "M19 4H18V2H16V4H8V2H6V4H5C3.89 4 3.01 4.9 3.01 6L3 20C3 21.1 3.89 22 5 22H19C20.1 22 21 21.1 21 20V6C21 4.9 20.1 4 19 4ZM19 20H5V9H19V20ZM7 11H12V16H7V11Z"
}

data class FigmaRoutineDay(
    val letter: String,
    val dayNumber: Int,
    val isWorkoutDay: Boolean,
    val isCompleted: Boolean = false,
    val isRest: Boolean = false,
    val isToday: Boolean = false
)

data class FigmaWeeklyRoutine(
    val id: String,
    val name: String,
    val subtitle: String,
    val weekLabel: String = "SEMANA 1",
    val days: List<FigmaRoutineDay>,
    val completedCount: Int = 0,
    val totalWorkoutDays: Int = 5,
    val gradientStart: Color = Color(0xFF66A1F3),
    val gradientEnd: Color = Color(0xFF22C9A6),
    val isActive: Boolean = false
)

@Composable
fun FigmaWeeklyRoutineCard(
    routine: FigmaWeeklyRoutine,
    onClick: () -> Unit = {},
    onCreateRoutineClick: () -> Unit = {},
    onActivateWeeklyClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Main Card Container
    Column(
        modifier = modifier
            .width(338.dp) // Fixed width from Figma
            .background(
                color = LionTheme.colors.CardBackground,
                shape = RoundedCornerShape(28.dp)
            )
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .padding(12.dp), // Padding around internal content
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(routine.gradientStart, routine.gradientEnd)
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Text Content (Left)
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp), // Tighter spacing
                modifier = Modifier.weight(1f)
            ) {
                // Top Row: "HOY TOCA - SEMANA X"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                
                    val todayPrefix = androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.weekly_routine_today_prefix)
                    Text(
                        text = "$todayPrefix  -  ${routine.weekLabel}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.9f),
                        letterSpacing = 0.5.sp
                    )
                }
                
                // Routine Name
                Text(
                    text = routine.name,
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                    letterSpacing = (1).sp
                )
                
                // Subtitle
                Text(
                    text = routine.subtitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
            
            // Calendar Icon (Right)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = Color.White.copy(alpha = 0.25f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
                        val path = PathParser().parsePathString(SamsungRoutineIcons.calendar).toPath()
                        drawPath(path = path, color = Color.White)
                    }
                }
            }
        }
        
        // 2. Days Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween // Spread days evenly
        ) {
            routine.days.forEach { day ->
                FigmaDayItem(day)
            }
        }
        
        // 3. Footer: Completed text
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val completedSuffix = androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.weekly_routine_completed_suffix)
            Text(
                text = "${routine.completedCount}/${routine.totalWorkoutDays} $completedSuffix",
                fontSize = 12.sp,
                color = LionTheme.colors.TextSecondary, // Cool Gray
                fontWeight = FontWeight.Medium
            )
        }

        // 4. Action Buttons
        // Only show "Activate" button if NOT active. If active, maybe show "Stop" or nothing?
        // Original logic had "Crear" always and "Activate" if !active.
        // User wants "Crear" gone.
        
        if (!routine.isActive) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(routine.gradientStart, routine.gradientEnd)
                        )
                    )
                    .clickable { onActivateWeeklyClick() },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = SamsungIcons.Calendar, // Or a check/activate icon
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Activar",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun FigmaDayItem(day: FigmaRoutineDay) {
    val accentColor = LionTheme.colors.AccentUser
    val grayLetterColor = LionTheme.colors.TextSecondary
    val darkNumberColor = LionTheme.colors.TextPrimary
    val dayColumnBg = LionTheme.colors.Background // Light gray for inactive days
    val restDayBg = LionTheme.colors.AccentUser.copy(alpha = 0.15f) // Light Accent for Rest indicator
    
    // Container Styling
    val shape = RoundedCornerShape(24.dp)
    val borderWidth = 2.dp
    
    val containerModifier = Modifier
        .width(42.dp) // Wider to match screenshot
        .clip(shape) // Clip content to shape
        .background(if (day.isToday) LionTheme.colors.Surface else dayColumnBg) // White for today, Gray for others
        .then(
            if (day.isToday) Modifier.border(borderWidth, accentColor, shape)
            else Modifier
        )
        .padding(vertical = 12.dp) // Taller padding

    Column(
        modifier = containerModifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        // 1. Day Letter
        Text(
            text = day.letter,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (day.isToday) darkNumberColor else grayLetterColor
        )
        
        // 2. Day Number
        Text(
            text = day.dayNumber.toString(),
            fontSize = 18.sp,
            fontWeight = FontWeight.Black, // Thicker font
            color = if (day.isToday) accentColor else darkNumberColor
        )
        
        Spacer(modifier = Modifier.weight(1f)) // Push indicator to bottom
        
        // 3. Status Indicator
        Box(
            modifier = Modifier.size(30.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                day.isToday -> {
                    // Today: Ring with filled center
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .border(2.dp, accentColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(accentColor, CircleShape)
                            )
                    }
                }
                day.isCompleted -> {
                    // Completed: Filled Teal Circle + Check
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(accentColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                day.isRest -> {
                    // Rest: Light Teal Circle + "R"
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(restDayBg, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "D",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                }
                else -> {
                    // Future: White Circle + Gray Border
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(LionTheme.colors.Surface, CircleShape)
                            .border(1.dp, LionTheme.colors.TextSecondary.copy(alpha = 0.3f), CircleShape)
                    )
                }
            }
        }

    }
}

@Composable
fun FigmaWeeklyRoutineSection(
    routines: List<FigmaWeeklyRoutine>,
    onRoutineClick: (String) -> Unit = {},
    onCreateRoutineClick: () -> Unit = {},
    onActivateWeeklyClick: () -> Unit = {},
    initialScrollIndex: Int = 0,
    modifier: Modifier = Modifier
) {
    val listState = androidx.compose.foundation.lazy.rememberLazyListState(
        initialFirstVisibleItemIndex = initialScrollIndex
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section title removed (Moved to HomeScreen for persistence)
        /*
        Text(
            text = androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.weekly_routine_card_title),
            style = MaterialTheme.typography.headlineMedium,
            color = LionTheme.colors.TextPrimary,
            modifier = Modifier.padding(start = Spacing.screenHorizontal)
        )
        */
        
        // Horizontal scroll of cards
        // Horizontal scroll of cards
        if (routines.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = SamsungIcons.Calendar,
                    contentDescription = null,
                    tint = LionTheme.colors.TextSecondary.copy(alpha = 0.5f),
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "No tienes rutinas semanales",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LionTheme.colors.TextSecondary
                )
                 // Action Buttons Row
                 Row(
                     horizontalArrangement = Arrangement.spacedBy(12.dp),
                     verticalAlignment = Alignment.CenterVertically
                 ) {
                     // Action Button (Filled/Primary Style)
                     Box(
                         modifier = Modifier
                             .height(36.dp)
                             .clip(RoundedCornerShape(50))
                             .background(LionTheme.colors.AccentUser)
                             .clickable { onCreateRoutineClick() }
                             .padding(horizontal = 16.dp),
                         contentAlignment = Alignment.Center
                     ) {
                           Text(
                              text = "Crear rutina semanal",
                              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                              color = Color.White
                           )
                     }
                 }
            }
        } else {
            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier.fillMaxWidth(),
                state = listState,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = Spacing.screenHorizontal) // Use Spacing.screenHorizontal
            ) {
                items(routines) { routine ->
                    FigmaWeeklyRoutineCard(
                        routine = routine,
                        onClick = { onRoutineClick(routine.id) },
                        onCreateRoutineClick = onCreateRoutineClick,
                        onActivateWeeklyClick = onActivateWeeklyClick
                    )
                }
            }
        }
    }
}

@Composable
fun NoActiveWeeklyRoutineCard(
    onCreateRoutineClick: () -> Unit,
    onSelectRoutineClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(
                color = LionTheme.colors.CardBackground,
                shape = RoundedCornerShape(28.dp)
            )
            .padding(10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = SamsungIcons.Calendar,
                contentDescription = null,
                tint = LionTheme.colors.TextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "Sin rutina semanal activa",
                style = MaterialTheme.typography.bodyMedium,
                color = LionTheme.colors.TextSecondary
            )

            // Action Buttons Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Crear Rutina Button (Outlined/Secondary Style)
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .border(
                            width = 1.dp,
                            color = LionTheme.colors.AccentUser,
                            shape = RoundedCornerShape(50)
                        )
                        .clip(RoundedCornerShape(50))
                        .clickable { onCreateRoutineClick() }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Crear",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = LionTheme.colors.AccentUser
                    )
                }

                // Seleccionar Rutina Button (Filled/Primary Style)
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(50))
                        .background(LionTheme.colors.AccentUser)
                        .clickable { onSelectRoutineClick() }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Seleccionar",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewFigmaWeeklyRoutineCard() {
    val sampleRoutine = FigmaWeeklyRoutine(
        id = "1",
        name = "Pierna",
        subtitle = "Mié 22 • 45 min",
        weekLabel = "SEMANA 1",
        completedCount = 2,
        totalWorkoutDays = 5,
        days = listOf(
            FigmaRoutineDay("L", 20, true, isCompleted = true),
            FigmaRoutineDay("M", 21, true, isCompleted = true),
            FigmaRoutineDay("X", 22, true, isToday = true),
            FigmaRoutineDay("J", 23, false, isRest = true),
            FigmaRoutineDay("V", 24, true),
            FigmaRoutineDay("S", 25, true),
            FigmaRoutineDay("D", 26, false, isRest = true)
        )
    )
    
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LionTheme.colors.Background)
                .padding(2.dp)
        ) {
            FigmaWeeklyRoutineCard(routine = sampleRoutine)
        }
    }
}
