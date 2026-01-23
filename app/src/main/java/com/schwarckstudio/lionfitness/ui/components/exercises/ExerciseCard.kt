package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.foundation.background
import androidx.compose.ui.draw.shadow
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
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.zIndex
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import coil.compose.AsyncImage
import coil.imageLoader
import androidx.compose.ui.platform.LocalContext
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues

@Composable
fun ExercisesGrid(
    modifier: Modifier = Modifier,
    exercises: List<Exercise>,
    title: String? = null,
    titleIconPath: String? = null,
    onExerciseClick: (Exercise) -> Unit,
) {
    // State to track which exercise is currently playing its GIF
    var playingExerciseId by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
    ) {
        if (title != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically, 
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 16.dp) // Align title with content padding
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = LionTheme.colors.TextPrimary,
                )
                if (titleIconPath != null) {
                    DrawSvgPath(
                        pathData = titleIconPath, 
                        color = LionTheme.colors.AccentBlue, 
                        viewportWidth = 24f, 
                        viewportHeight = 24f, 
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Horizontal Carousel
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp), // Standard padding, items scroll edge-to-edge
            modifier = Modifier.fillMaxWidth()
        ) {
            items(exercises) { exercise ->
                 ExerciseCard(
                     exercise = exercise,
                     isPlaying = exercise.id == playingExerciseId,
                     onPlayToggle = { shouldPlay ->
                         playingExerciseId = if (shouldPlay) exercise.id else null
                     },
                     onClick = { onExerciseClick(exercise) },
                     modifier = Modifier.width(170.dp) // Smaller, more compact width
                 )
            }
        }
    }
}

@Composable
fun ExerciseCard(
    exercise: Exercise,
    isPlaying: Boolean = false,
    onPlayToggle: ((Boolean) -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val staticImageLoader = context.imageLoader
    val gifImageLoader = androidx.compose.runtime.remember(context) {
        coil.ImageLoader.Builder(context)
            .components {
                if (android.os.Build.VERSION.SDK_INT >= 28) {
                    add(coil.decode.ImageDecoderDecoder.Factory())
                } else {
                    add(coil.decode.GifDecoder.Factory())
                }
            }
            .build()
    }

    // Modern "Polaroid" Style Card
    Column(
        modifier = modifier
            // Shadow for depth
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = LionTheme.colors.ShadowColor.copy(alpha = 0.2f),
                ambientColor = LionTheme.colors.ShadowColor.copy(alpha = 0.1f)
            )
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        // 1. Image Area (Square Aspect Ratio)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f) // Square image
                .background(Color.White)
        ) {
            if (exercise.gifUrl != null) {
                // Static Layer
                AsyncImage(
                    model = coil.request.ImageRequest.Builder(context)
                        .data(exercise.gifUrl)
                        .crossfade(true)
                        .size(coil.size.Size.ORIGINAL)
                        .build(),
                    imageLoader = staticImageLoader,
                    contentDescription = exercise.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )

                // Playing Layer
                if (isPlaying) {
                     AsyncImage(
                        model = coil.request.ImageRequest.Builder(context)
                            .data(exercise.gifUrl)
                            .crossfade(false)
                            .setParameter("playing", "true")
                            .size(coil.size.Size.ORIGINAL)
                            .build(),
                        imageLoader = gifImageLoader,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }

                 // Play Button Overlay (Top Right of Image)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .zIndex(2f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp) // Smaller play button
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(LionTheme.colors.GlassBackground.copy(alpha = 0.1f))
                            .background(Color.Black.copy(alpha = 0.05f))
                            .clickable(
                                interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null
                            ) {
                                onPlayToggle?.invoke(!isPlaying)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Stop" else "Play",
                            tint = Color.Black,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                
            } else {
                // Placeholder
                Box(
                     modifier = Modifier.fillMaxSize().background(LionTheme.colors.SurfaceVariant),
                     contentAlignment = Alignment.Center
                ) {
                     Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = LionTheme.colors.TextSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        // 2. Info Area (Bottom)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
             // Body Part Tag
            Box(
                modifier = Modifier
                    .background(LionTheme.colors.Primary.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = exercise.bodyPart.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold, 
                        fontSize = 10.sp
                    ),
                    color = LionTheme.colors.Primary,
                    maxLines = 1
                )
            }
            
            // Exercise Name with Fixed Height for Consistency
            // Estimating height for 2 lines: ~40.dp (14.sp * 1.4 line height * 2 lines)
            Box(modifier = Modifier.height(40.dp)) {
                Text(
                    text = exercise.name.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = LionTheme.colors.TextPrimary,
                    maxLines = 2,
                    minLines = 2, // Ensure it reserves space for 2 lines (Compose 1.5+)
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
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
