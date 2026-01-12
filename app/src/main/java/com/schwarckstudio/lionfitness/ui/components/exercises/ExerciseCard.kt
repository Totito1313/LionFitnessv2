package com.schwarckstudio.lionfitness.ui.components.exercises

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
import androidx.compose.material.icons.filled.FitnessCenter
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import coil.compose.AsyncImage
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

@Composable
fun ExercisesGrid(
    exercises: List<Exercise>,
    title: String? = null,
    titleIconPath: String? = null,
    onExerciseClick: (Exercise) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
    ) {
        if (title != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically, 
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = LionTheme.colors.TextPrimary,
                )
                if (titleIconPath != null) {
                    DrawSvgPath(
                        pathData = titleIconPath, 
                        color = LionTheme.colors.AccentBlue, // Use generic accent or TextPrimary
                        viewportWidth = 24f, 
                        viewportHeight = 24f, 
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = LionTheme.colors.CardBackground,
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(10.dp)
        ) {
            androidx.compose.foundation.layout.Column(
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(11.dp)
            ) {
                // Use 2 columns to accommodate ExerciseCard content
                val chunkedItems = exercises.chunked(2)
                chunkedItems.forEach { rowItems ->
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { exercise ->
                            ExerciseCard(
                                exercise = exercise,
                                onClick = { onExerciseClick(exercise) },
                                modifier = Modifier.weight(1f).height(100.dp)
                            )
                        }
                        // Fill empty space
                        repeat(2 - rowItems.size) {
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseCard(
    exercise: Exercise,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(LionTheme.colors.Surface, RoundedCornerShape(23.dp))
            .clip(RoundedCornerShape(23.dp))
            .clickable { onClick() }
    ) {
        // Background Image
        if (exercise.gifUrl != null) {
            AsyncImage(
                model = exercise.gifUrl,
                contentDescription = exercise.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Gradient Overlay for text visibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.6f)
                            )
                        )
                    )
            )
        } else {
            // Fallback icon centered if no image
            Box(
                 modifier = Modifier.fillMaxSize(),
                 contentAlignment = Alignment.Center
            ) {
                 Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = LionTheme.colors.TextSecondary.copy(alpha = 0.2f),
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Top Left: Body Part (Replacing Icon)
        Text(
            text = exercise.bodyPart.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (exercise.gifUrl != null) Color.White else LionTheme.colors.AccentUser,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        )
        
        // Bottom Left: Exercise Name (Replacing Title)
        Text(
            text = exercise.name.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (exercise.gifUrl != null) Color.White else LionTheme.colors.TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
        )
    }
}

@Preview
@Composable
private fun PreviewExerciseCard() {
    val sampleExercise = Exercise(
        id = "1",
        name = "Bench Press",
        bodyPart = "chest",
        equipment = "barbell",
        target = "pectorals",
        gifUrl = null,
        secondaryMuscles = listOf("triceps"),
        instructions = listOf("Push up"),
        category = "strength",
        description = "Standard bench press",
        difficulty = "intermediate",
        language = "en"
    )
    
    LionFitnessTheme {
        ExerciseCard(
            exercise = sampleExercise,
            onClick = {}
        )
    }
}

@Composable
private fun DrawSvgPath(
    pathData: String,
    color: Color,
    viewportWidth: Float,
    viewportHeight: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val path = PathParser().parsePathString(pathData).toPath()
        val scaleX = size.width / viewportWidth
        val scaleY = size.height / viewportHeight
        
        scale(scaleX, scaleY, pivot = Offset.Zero) {
            drawPath(path = path, color = color)
        }
    }
}
