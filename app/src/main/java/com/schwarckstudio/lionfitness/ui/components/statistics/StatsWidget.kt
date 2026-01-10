package com.schwarckstudio.lionfitness.ui.components.statistics

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.LionTextStyles
import com.schwarckstudio.lionfitness.ui.theme.Radius
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Stats Widget Component
 * Large widget for displaying key statistics
 */
object SamsungStatsIcons {
    const val Workout = "M9.4937 9.4572C9.8707 9.4392 10.2497 9.4912 10.5637 9.6772L20.6467 16.3622C20.9967 16.5512 21.2347 16.8982 21.2817 17.2912C21.3627 17.9602 20.8847 18.5702 20.2167 18.6502C19.9457 18.6842 19.6787 18.6272 19.4447 18.4852L13.3887 14.4872L12.4147 16.1042L15.0847 16.8192C15.5327 16.9672 15.8587 17.3652 15.9157 17.8332C15.9957 18.5012 15.5167 19.1102 14.8487 19.1912C14.6627 19.2142 14.4767 19.1932 14.2897 19.1282L10.4087 18.0622C9.9017 17.9122 9.5227 17.5512 9.3687 17.0702C9.2147 16.5902 9.3107 16.0742 9.6387 15.6502L11.3167 13.0832L9.8987 12.1232L7.5667 13.7252C7.1027 14.0532 6.8207 14.2472 6.3797 14.3082L6.3527 14.3112C5.9197 14.3632 5.4727 14.2382 5.1217 13.9632L3.3257 12.4562C2.9877 12.1532 2.7877 11.9172 2.7197 11.3782C2.6337 10.6982 3.1017 10.2392 3.6807 10.2422C4.3287 10.2462 4.3277 10.3442 4.7417 10.5382L6.0767 11.6862L8.2487 10.1042C8.7637 9.7142 9.1297 9.4752 9.4937 9.4572ZM13.4702 6.9966C13.8742 6.7466 14.3962 6.7416 14.7632 6.9836C15.1352 7.2276 15.3272 7.6756 15.2662 8.1506L14.7332 10.6736L10.9602 8.3776L13.4702 6.9966ZM7.4896 4.7998C8.5956 4.7998 9.4956 5.7008 9.4956 6.8078C9.4956 7.9118 8.5956 8.8108 7.4896 8.8108C6.3846 8.8108 5.4836 7.9118 5.4836 6.8078C5.4836 5.7008 6.3846 4.7998 7.4896 4.7998Z"
    const val Time = "M12.0004 4.53791C16.2323 4.53791 19.6754 7.98191 19.6754 12.2139C19.6754 14.5119 18.6583 16.5759 17.0534 17.9839L18.2113 19.3819C18.4753 19.7019 18.4303 20.1739 18.1113 20.4389C17.9713 20.5539 17.8013 20.6109 17.6334 20.6109C17.4174 20.6109 17.2034 20.5179 17.0553 20.3389L15.8314 18.8599C14.7034 19.5129 13.3954 19.8889 12.0004 19.8889C10.6054 19.8889 9.2963 19.5129 8.1684 18.8599L6.9443 20.3389C6.7964 20.5179 6.5823 20.6109 6.3664 20.6109C6.1983 20.6109 6.0283 20.5539 5.8883 20.4389C5.5693 20.1739 5.52441 19.7019 5.7894 19.3819L6.9464 17.9839C5.3414 16.5759 4.3244 14.5119 4.3244 12.2139C4.3244 7.98191 7.7674 4.53791 12.0004 4.53791ZM11.7224 7.29891C11.3074 7.29891 10.9724 7.63491 10.9724 8.04891V11.4859C10.9724 12.1519 11.5144 12.6939 12.1804 12.6939H14.7533C15.1684 12.6939 15.5033 12.3579 15.5033 11.9439C15.5033 11.5299 15.1684 11.1939 14.7533 11.1939H12.4724V8.04891C12.4724 7.63491 12.1363 7.29891 11.7224 7.29891ZM5.5875 3.60891C5.8804 3.31591 6.3565 3.31591 6.6484 3.60891C6.9415 3.90091 6.9415 4.37691 6.6484 4.66991L3.8774 7.44091C3.7304 7.58791 3.5385 7.66091 3.3464 7.66091C3.1544 7.66091 2.9625 7.58791 2.8165 7.44091C2.5234 7.14791 2.5234 6.67291 2.8165 6.37991L5.5875 3.60891ZM17.3515 3.60941C17.6436 3.31641 18.1196 3.31641 18.4125 3.60941L21.1835 6.38041C21.4765 6.67341 21.4765 7.14841 21.1835 7.44141C21.0375 7.58741 20.8456 7.66041 20.6535 7.66041C20.4615 7.66041 20.2696 7.58741 20.1225 7.44141L17.3515 4.66941C17.0585 4.37641 17.0585 3.90141 17.3515 3.60941Z"
    const val Equalizer = "M5.4924 11.6301L5.5 11.7499V19.1919C5.5 20.1919 4 20.1919 4 19.1919V11.7499C4 10.7916 5.3776 10.7516 5.4924 11.6301ZM9.0574 5.63011L9.065 5.74991V19.1919C9.065 20.1919 7.565 20.1919 7.565 19.1919V5.74991C7.565 4.79161 8.9426 4.75161 9.0574 5.63011ZM12.6223 9.38011L12.6299 9.49991V19.1919C12.6299 20.1919 11.1299 20.1919 11.1299 19.1919V9.49991C11.1299 8.54161 12.5075 8.50161 12.6223 9.38011ZM16.1873 15.3801L16.1949 15.4999V19.1919C16.1949 20.1919 14.6949 20.1919 14.6949 19.1919V15.4999C14.6949 14.5416 16.0725 14.5016 16.1873 15.3801ZM19.7522 12.8801L19.7598 12.9999V19.1919C19.7598 20.1919 18.2598 20.1919 18.2598 19.1919V12.9999C18.2598 12.0416 19.6374 12.0016 19.7522 12.8801Z"
    const val Energy = "M17 10.1956L6.441 21.5L10.4126 12.5113L6 12.5114L8.8367 3.5H15.0281L11.598 10.195L17 10.1956Z"
    const val Calendar = "M5 10.9558H11.25V7.45581H6.75C5.785 7.45581 5 8.24081 5 9.20581V10.9558ZM12.75 10.9558H19V9.20581C19 8.24081 18.215 7.45581 17.25 7.45581H12.75V10.9558ZM5.625 12.4558V17.2058C5.625 18.1708 6.41 18.9558 7.375 18.9558H11.25V12.4558H5.625ZM12.75 18.9558H16.625C17.59 18.9558 18.375 18.1708 18.375 17.2058V12.4558H12.75V18.9558ZM12 20.4568C11.987 20.4568 11.974 20.4568 11.961 20.4558H7.375C5.583 20.4558 4.125 18.9978 4.125 17.2058V12.2878C3.751 12.0718 3.5 11.6678 3.5 11.2058V9.20581C3.5 7.41381 4.958 5.95581 6.75 5.95581H10.144L8.533 4.87281C8.189 4.64281 8.098 4.17681 8.329 3.83281C8.56 3.48781 9.027 3.39581 9.37 3.62881L12 5.39581L14.63 3.62881C14.974 3.39581 15.44 3.48781 15.671 3.83281C15.902 4.17681 15.811 4.64281 15.467 4.87281L13.856 5.95581H17.25C19.042 5.95581 20.5 7.41381 20.5 9.20581V11.2058C20.5 11.6678 20.249 12.0718 19.875 12.2878V17.2058C19.875 18.9978 18.417 20.4558 16.625 20.4558H12.039C12.026 20.4568 12.013 20.4568 12 20.4568Z"
    const val Crown = "M3.441 10.997C3.662 10.997 3.871 10.946 4.059 10.858C4.03 10.946 4.023 11.045 4.051 11.147L5.849 17.804C6.086 18.676 6.877 19.281 7.781 19.281H16.218C17.122 19.281 17.913 18.676 18.149 17.804L19.948 11.147C19.975 11.045 19.969 10.946 19.939 10.858C20.128 10.946 20.337 10.997 20.558 10.997C21.375 10.997 22.039 10.325 22.039 9.49699C22.039 8.66799 21.375 7.99699 20.558 7.99699C19.74 7.99699 19.078 8.66799 19.078 9.49699C19.078 9.89299 19.23 10.253 19.478 10.52C19.396 10.518 19.311 10.532 19.229 10.576L16.766 12.393C16.087 12.755 15.244 12.545 14.814 11.905L12.415 7.82899C12.376 7.76999 12.326 7.72699 12.271 7.69199C12.96 7.56199 13.481 6.95299 13.481 6.21899C13.481 5.39099 12.817 4.71899 12 4.71899C11.181 4.71899 10.518 5.39099 10.518 6.21899C10.518 6.95299 11.04 7.56199 11.727 7.69199C11.673 7.72699 11.623 7.76999 11.584 7.82899L9.184 11.905C8.754 12.545 7.911 12.755 7.232 12.393L4.769 10.576C4.687 10.532 4.602 10.518 4.521 10.52C4.769 10.253 4.922 9.89299 4.922 9.49699C4.922 8.66799 4.258 7.99699 3.441 7.99699C2.623 7.99699 1.961 8.66799 1.961 9.49699C1.961 10.325 2.623 10.997 3.441 10.997Z"
}

@Composable
fun StatsWidget(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector? = null,
    iconPath: String? = null,
    accentColor: Color = LionTheme.colors.AccentUser,
    trend: String? = null,
    trendPositive: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(110.dp)
            .background(LionTheme.colors.Surface, RoundedCornerShape(23.dp))
            .padding(14.dp)
    ) {
        // Icon Top-Start
        if (iconPath != null) {
            androidx.compose.foundation.Canvas(modifier = Modifier
                .size(24.dp)
                .align(Alignment.TopStart)) {
                scale(size.width / 24f, size.height / 24f, pivot = androidx.compose.ui.geometry.Offset.Zero) {
                    val path = androidx.compose.ui.graphics.vector.PathParser().parsePathString(iconPath).toPath()
                    drawPath(path = path, color = accentColor)
                }
            }
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.TopStart)
            )
        }

        // Trend Top-End
        if (trend != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .background(
                        color = (if (trendPositive) LionTheme.colors.AccentGreen else LionTheme.colors.AccentRed).copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = trend,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (trendPositive) LionTheme.colors.AccentGreen else LionTheme.colors.AccentRed
                )
            }
        }

        // Content Bottom-Start
        Column(
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                color = LionTheme.colors.TextSecondary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = LionTheme.colors.TextPrimary
            )
        }
    }
}

@Composable
fun StatsWidgetGrid(
    totalWorkouts: Int,
    totalMinutes: Int,
    totalVolume: Int,
    caloriesBurned: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Grid Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = LionTheme.colors.CardBackground, // Blur bg
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(10.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                // Row 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    StatsWidget(
                        iconPath = SamsungStatsIcons.Workout,
                        title = "Entrenamientos",
                        value = "$totalWorkouts",
                        subtitle = "Este mes",
                        accentColor = LionTheme.colors.AccentBlue,
                        trend = "+15%",
                        trendPositive = true,
                        modifier = Modifier.weight(1f)
                    )
                    StatsWidget(
                        iconPath = SamsungStatsIcons.Time,
                        title = "Tiempo Total",
                        value = "${totalMinutes / 60}h ${totalMinutes % 60}m",
                        subtitle = "Este mes",
                        accentColor = LionTheme.colors.AccentGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
                
                // Row 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    StatsWidget(
                        iconPath = SamsungStatsIcons.Equalizer,
                        title = "Volumen Total",
                        value = "${totalVolume / 1000}k kg",
                        subtitle = "Este mes",
                        accentColor = Color(0xFF8B5CF6),
                        trend = "+8%",
                        trendPositive = true,
                        modifier = Modifier.weight(1f)
                    )
                    StatsWidget(
                        iconPath = SamsungStatsIcons.Energy,
                        title = "Calorías",
                        value = "$caloriesBurned",
                        subtitle = "Este mes",
                        accentColor = LionTheme.colors.AccentOrange,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 3 (New)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    StatsWidget(
                        iconPath = SamsungStatsIcons.Calendar,
                        title = "Racha Actual",
                        value = "5 días",
                        subtitle = "Esta semana",
                        accentColor = Color(0xFFE91E63),
                        trend = "+2",
                        trendPositive = true,
                        modifier = Modifier.weight(1f)
                    )
                    StatsWidget(
                        iconPath = SamsungStatsIcons.Crown,
                        title = "Récords",
                        value = "12",
                        subtitle = "Totales",
                        accentColor = Color(0xFFFFC107),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun PreviewStatsWidget() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .background(LionTheme.colors.Background)
                .padding(16.dp)
        ) {
            StatsWidget(
                icon = Icons.Default.FitnessCenter,
                title = "Entrenamientos",
                value = "24",
                subtitle = "Este mes",
                trend = "+15%"
            )
        }
    }
}

@Preview
@Composable
private fun PreviewStatsWidgetGrid() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LionTheme.colors.Background)
                .padding(16.dp)
        ) {
            StatsWidgetGrid(
                totalWorkouts = 24,
                totalMinutes = 1080,
                totalVolume = 45000,
                caloriesBurned = 8500
            )
        }
    }
}
