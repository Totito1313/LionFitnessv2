package com.schwarckstudio.lionfitness.ui.components.workouts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons

import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

@Composable
fun WorkoutCard(
    title: String,
    duration: String,
    exerciseCount: Int,
    imageUrl: String?,
    intensity: String? = null,
    isHighIntensity: Boolean = true,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp) // Fixed height from Figma logic roughly
            .clip(RoundedCornerShape(32.dp))
            .background(LionTheme.colors.CardBackground) // Fallback if no image
    ) {
        // Background Image
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            // Placeholder background pattern or color
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.DarkGray)
            )
        }

        // Overlay Gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.3f), // Top slightly dark
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.8f)  // Bottom darker
                        )
                    )
                )
        )

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: "Siguiente Sesión" + Intensity Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.workout_next_session),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        letterSpacing = 0.6.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = Color.White.copy(alpha = 0.8f)
                )

                // Intensity Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isHighIntensity) {
                            Icon(
                                imageVector = SamsungIcons.Bolt,
                                contentDescription = null,
                                tint = LionTheme.colors.AccentOrange, // Keep tint for bolt as it was white in SVG but user wants accent
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = (intensity ?: stringResource(R.string.workout_intensity_high)).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                }
            }

            // Middle Section: Title & Stats
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Title
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 32.sp
                    ),
                    color = Color.White,
                    maxLines = 2
                )

                // Stats Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Duration
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = SamsungIcons.TimeOutline,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = duration,
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
                        )
                    }

                    // Exercise Count
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = SamsungIcons.Workout,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$exerciseCount ${stringResource(R.string.nav_exercises_short)}",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
                        )
                    }
                }
            }

            // Bottom Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .clickable { onStartClick() },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = SamsungIcons.Play,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.workout_start),
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.Black)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Light Mode")
@Composable
private fun PreviewWorkoutCardLight() {
    LionFitnessTheme(darkTheme = false) {
        Box(modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            WorkoutCard(
                title = "Espalda y Bíceps Hipertrofia",
                duration = "60 min",
                exerciseCount = 8,
                imageUrl = null, // Preview without image will show dark gray
                onStartClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "Dark Mode", backgroundColor = 0xFF000000, apiLevel = 35)
@Composable
private fun PreviewWorkoutCardDark() {
    LionFitnessTheme(darkTheme = true) {
        Box(modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            WorkoutCard(
                title = "Espalda y Bíceps Hipertrofia",
                duration = "60 min",
                exerciseCount = 8,
                imageUrl = null,
                onStartClick = {}
            )
        }
    }
}
