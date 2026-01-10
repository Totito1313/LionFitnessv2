package com.schwarckstudio.lionfitness.ui.components.home

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme

/**
 * Home Workout History Card
 * Based on Figma node 7:1736 "Tarjeta de entrenamiento01"
 * Horizontal list item with rounded corners, routine info, duration and options
 */

// Samsung Workout Icon Path
private const val SamsungWorkoutIconPath = "M9.4937 9.4572C9.8707 9.4392 10.2497 9.4912 10.5637 9.6772L20.6467 16.3622C20.9967 16.5512 21.2347 16.8982 21.2817 17.2912C21.3627 17.9602 20.8847 18.5702 20.2167 18.6502C19.9457 18.6842 19.6787 18.6272 19.4447 18.4852L13.3887 14.4872L12.4147 16.1042L15.0847 16.8192C15.5327 16.9672 15.8587 17.3652 15.9157 17.8332C15.9957 18.5012 15.5167 19.1102 14.8487 19.1912C14.6627 19.2142 14.4767 19.1932 14.2897 19.1282L10.4087 18.0622C9.9017 17.9122 9.5227 17.5512 9.3687 17.0702C9.2147 16.5902 9.3107 16.0742 9.6387 15.6502L11.3167 13.0832L9.8987 12.1232L7.5667 13.7252C7.1027 14.0532 6.8207 14.2472 6.3797 14.3082L6.3527 14.3112C5.9197 14.3632 5.4727 14.2382 5.1217 13.9632L3.3257 12.4562C2.9877 12.1532 2.7877 11.9172 2.7197 11.3782C2.6337 10.6982 3.1017 10.2392 3.6807 10.2422C4.3287 10.2462 4.3277 10.3442 4.7417 10.5382L6.0767 11.6862L8.2487 10.1042C8.7637 9.7142 9.1297 9.4752 9.4937 9.4572ZM13.4702 6.9966C13.8742 6.7466 14.3962 6.7416 14.7632 6.9836C15.1352 7.2276 15.3272 7.6756 15.2662 8.1506L14.7332 10.6736L10.9602 8.3776L13.4702 6.9966ZM7.4896 4.7998C8.5956 4.7998 9.4956 5.7008 9.4956 6.8078C9.4956 7.9118 8.5956 8.8108 7.4896 8.8108C6.3846 8.8108 5.4836 7.9118 5.4836 6.8078C5.4836 5.7008 6.3846 4.7998 7.4896 4.7998Z"

@Composable
fun HomeWorkoutHistoryCard(
    routineName: String,
    date: String,
    duration: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = LionTheme.colors.CardBackground,
                shape = RoundedCornerShape(50.dp) // pill shape
            )
            .clip(RoundedCornerShape(50.dp))
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp), // Height seems simpler in design
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon (Left)
        val accentUser = LionTheme.colors.AccentUser
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(LionTheme.colors.Surface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(24.dp)) {
                scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
                    val path = PathParser().parsePathString(SamsungWorkoutIconPath).toPath()
                    drawPath(path = path, color = accentUser) 
                }
            }
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        // Text (Middle)
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = routineName,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = LionTheme.colors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = date,
                fontSize = 14.sp,
                color = LionTheme.colors.TextSecondary
            )
        }
        
        // Duration Pill (Right)
        Box(
            modifier = Modifier
                .background(LionTheme.colors.Surface, RoundedCornerShape(50.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = duration,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LionTheme.colors.TextPrimary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = LionTheme.colors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.width(10.dp))
        
        // More Options (Far Right)
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(LionTheme.colors.Surface, CircleShape)
                .clickable { /* options */ },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Opciones",
                tint = LionTheme.colors.TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview
@Composable
private fun PreviewHomeWorkoutHistoryCard() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LionTheme.colors.Background)
                .padding(16.dp)
        ) {
            HomeWorkoutHistoryCard(
                routineName = "Pierna",
                date = "Lunes, 12 Mayo",
                duration = "1h 13m"
            )
        }
    }
}
