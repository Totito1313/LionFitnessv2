package com.schwarckstudio.lionfitness.ui.components.home

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

// Samsung SVG Paths
private object SamsungIcons {
    val close = "M13.06 11.9994L19.031 6.03042C19.324 5.73742 19.324 5.26342 19.031 4.97042C18.738 4.67742 18.262 4.67742 17.97 4.97042L11.999 10.9384L6.02999 4.97042C5.73699 4.67742 5.26199 4.67742 4.96899 4.97042C4.67599 5.26342 4.67599 5.73742 4.96899 6.03042L10.939 11.9994L4.96899 17.9704C4.67599 18.2634 4.67599 18.7374 4.96899 19.0304C5.11599 19.1774 5.30699 19.2494 5.49899 19.2494C5.69199 19.2494 5.88299 19.1774 6.02999 19.0304L11.999 13.0614L17.97 19.0304C18.116 19.1774 18.308 19.2494 18.5 19.2494C18.692 19.2494 18.884 19.1774 19.031 19.0304C19.324 18.7374 19.324 18.2634 19.031 17.9704L13.06 11.9994Z"
    
    val running = "M9.49358 9.4572C9.87058 9.4392 10.2496 9.49121 10.5636 9.67721L20.6466 16.3622C20.9966 16.5512 21.2346 16.8982 21.2816 17.2912C21.3626 17.9602 20.8846 18.5702 20.2166 18.6502C19.9456 18.6842 19.6786 18.6272 19.4446 18.4852L13.3886 14.4872L12.4146 16.1042L15.0846 16.8192C15.5326 16.9672 15.8586 17.3652 15.9156 17.8332C15.9956 18.5012 15.5166 19.1102 14.8486 19.1912C14.6626 19.2142 14.4766 19.1932 14.2896 19.1282L10.4086 18.0622C9.90158 17.9122 9.52258 17.5512 9.36858 17.0702C9.21458 16.5902 9.31058 16.0742 9.63858 15.6502L11.3166 13.0832L9.89858 12.1232L7.56658 13.7252C7.10258 14.0532 6.82058 14.2472 6.37958 14.3082L6.35258 14.3112C5.91958 14.3632 5.47258 14.2382 5.12158 13.9632L3.32558 12.4562C2.98758 12.1532 2.78758 11.9172 2.71958 11.3782C2.63358 10.6982 3.10158 10.2392 3.68058 10.2422C4.32858 10.2462 4.32758 10.3442 4.74158 10.5382L6.07658 11.6862L8.24858 10.1042C8.76358 9.71421 9.12958 9.4752 9.49358 9.4572ZM13.4701 6.9966C13.8741 6.7466 14.3961 6.7416 14.7631 6.9836C15.1351 7.2276 15.3271 7.67561 15.2661 8.15061L14.7331 10.6736L10.9601 8.3776L13.4701 6.9966ZM7.48948 4.7998C8.59548 4.7998 9.49548 5.7008 9.49548 6.8078C9.49548 7.9118 8.59548 8.8108 7.48948 8.8108C6.38448 8.8108 5.48348 7.9118 5.48348 6.8078C5.48348 5.7008 6.38448 4.7998 7.48948 4.7998Z"
    
    val aiSparkles = listOf(
        "M7.78192 4.4269L8.34692 2.9999C8.41492 2.8669 8.60692 2.8669 8.67492 2.9999L9.23992 4.4269L10.3549 4.9889C10.4899 5.0559 10.4899 5.2469 10.3549 5.3149L9.23992 5.8769L8.67492 7.3039C8.60692 7.4369 8.41492 7.4369 8.34692 7.3039L7.78192 5.8769L6.66692 5.3149C6.53192 5.2469 6.53192 5.0559 6.66692 4.9889L7.78192 4.4269Z",
        "M17.6091 18.0419L18.1741 16.6139C18.2421 16.4809 18.4341 16.4809 18.5021 16.6139L19.0671 18.0419L20.1821 18.6029C20.3161 18.6709 20.3161 18.8619 20.1821 18.9289L19.0671 19.4909L18.5021 20.9179C18.4341 21.0519 18.2421 21.0519 18.1741 20.9179L17.6091 19.4909L16.4941 18.9289C16.3591 18.8619 16.3591 18.6709 16.4941 18.6029L17.6091 18.0419Z",
        "M7.64596 8.75803C7.79696 8.45403 8.22296 8.45403 8.37396 8.75803L8.88796 10.092L8.47696 10.302C7.04496 11.054 7.31796 12.454 8.44496 12.95L8.47696 12.967L11.247 14.372L11.274 14.442L9.62596 15.295L8.37396 18.538C8.22296 18.842 7.79696 18.842 7.64596 18.538L6.39396 15.295L3.92396 14.019C3.62496 13.865 3.62496 13.431 3.92396 13.277L6.39396 12.001L7.64596 8.75803Z",
        "M16.3279 9.46197L14.6339 5.14797C14.4289 4.74397 13.8529 4.74397 13.6479 5.14797L11.9529 9.46197L8.60891 11.159C8.20491 11.363 8.20491 11.94 8.60891 12.145L11.9529 13.842L13.6479 18.156C13.8529 18.56 14.4289 18.56 14.6339 18.156L16.3279 13.842L19.6729 12.145C20.0759 11.94 20.0759 11.363 19.6729 11.159L16.3279 9.46197Z"
    )
}

/**
 * Missed Workout Card Component
 * Pixel-perfect implementation based on Figma node 35:2930
 */
@Composable
fun MissedWorkoutCard(
    routineName: String,
    onStartWorkout: () -> Unit = {},
    onPostpone: () -> Unit = {},
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(
                color = LionTheme.colors.AccentRed.copy(alpha = 0.15f),
                shape = RoundedCornerShape(50.dp)
            )
            .border(
                width = 1.dp,
                color = LionTheme.colors.AccentRed.copy(alpha = 0.2f),
                shape = RoundedCornerShape(50.dp)
            )
            .clip(RoundedCornerShape(50.dp))
            .padding(all = 10.dp),
        contentAlignment = Alignment.Center
        
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Content: Icon + Text
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Error Icon
                Icon(
                    imageVector = Icons.Default.Error,
                    contentDescription = null,
                    tint = LionTheme.colors.AccentRed,
                    modifier = Modifier.size(34.dp)
                )
                
                // Text Column
                Column(
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.home_missed_workout_line1),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = LionTheme.colors.TextPrimary,
                        lineHeight = 16.sp
                    )
                    Text(
                        text = stringResource(R.string.home_missed_workout_line2),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = LionTheme.colors.TextPrimary,
                        lineHeight = 16.sp
                    )
                }
            }
            
            // Right Content: Action Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Close Button
                SamsungIconButton(
                    paths = listOf(SamsungIcons.close),
                    contentDescription = "Dismiss",
                    onClick = onDismiss
                )
                
                // Postpone Button (Running)
                SamsungIconButton(
                    paths = listOf(SamsungIcons.running),
                    contentDescription = "Postpone",
                    onClick = onPostpone
                )
                
                // Start Button (AI Sparkles)
                SamsungIconButton(
                    paths = SamsungIcons.aiSparkles,
                    contentDescription = "Start",
                    onClick = onStartWorkout
                )
            }
        }
    }
}

@Composable
private fun SamsungIconButton(
    paths: List<String>,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = Color.White
    
    Box(
        modifier = modifier
            .size(40.dp)
            .background(LionTheme.colors.AccentRed, CircleShape)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scaleX = size.width / 24f
            val scaleY = size.height / 24f
            
            scale(scaleX, scaleY, pivot = androidx.compose.ui.geometry.Offset.Zero) {
                paths.forEach { pathData ->
                    val path = PathParser().parsePathString(pathData).toPath()
                    drawPath(
                        path = path,
                        color = primaryColor
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MissedWorkoutCardPreview() {
    LionFitnessTheme {
        MissedWorkoutCard(
            routineName = "Pierna",
            modifier = Modifier.padding(16.dp)
        )
    }
}
