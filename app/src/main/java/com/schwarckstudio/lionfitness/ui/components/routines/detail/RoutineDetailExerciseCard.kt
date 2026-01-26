package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutineDetailExerciseUiModel
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons

@Composable
fun RoutineDetailExerciseCard(
    uiModel: RoutineDetailExerciseUiModel,
    onClick: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(true) }
    val exercise = uiModel.exercise
    val sets = uiModel.sets

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = LionTheme.colors.CardBackground),
        border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Image / Icon
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(LionTheme.colors.SurfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val imageUrl = exercise.gifUrl ?: exercise.localMediaPath
                    if (imageUrl != null) {
                        val imageLoader = remember(context) {
                            coil.ImageLoader.Builder(context)
                                .components {
                                    if (android.os.Build.VERSION.SDK_INT >= 28) {
                                        add(ImageDecoderDecoder.Factory())
                                    } else {
                                        add(GifDecoder.Factory())
                                    }
                                }
                                .build()
                        }

                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(imageUrl)
                                .crossfade(true)
                                .size(coil.size.Size.ORIGINAL)
                                .build(),
                            imageLoader = imageLoader,
                            contentDescription = exercise.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White)
                        )
                    } else {
                        Icon(
                            imageVector = SamsungIcons.Gym,
                            contentDescription = null,
                            tint = LionTheme.colors.TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = LionTheme.colors.TextPrimary
                    )
                    Text(
                        text = "${sets.size} series",
                        style = MaterialTheme.typography.labelMedium,
                        color = LionTheme.colors.TextSecondary
                    )
                }

                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = LionTheme.colors.TextSecondary
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    // Column Headers
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.exercise_set_label),
                            modifier = Modifier.width(50.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = LionTheme.colors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = stringResource(R.string.exercise_kg_label),
                            modifier = Modifier.width(60.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = LionTheme.colors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.exercise_reps_label),
                            modifier = Modifier.width(80.dp), // Fixed width for viewing
                            style = MaterialTheme.typography.labelSmall,
                            color = LionTheme.colors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }

                    sets.forEachIndexed { index, set ->
                        DetailSetRow(index = index + 1, set = set)
                        if (index < sets.lastIndex) {
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailSetRow(
    index: Int,
    set: RoutineSetEntity
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Badge
        Box(
            modifier = Modifier.width(50.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        color = when (set.type) {
                            SetType.WARMUP -> LionTheme.colors.AccentOrange.copy(alpha = 0.2f)
                            SetType.DROP_SET -> LionTheme.colors.AccentPurple.copy(alpha = 0.2f)
                            SetType.FAILURE -> LionTheme.colors.AccentRed.copy(alpha = 0.2f)
                            else -> LionTheme.colors.AccentGreen.copy(alpha = 0.2f)
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                val label = when (set.type) {
                    SetType.WARMUP -> "W"
                    SetType.DROP_SET -> "D"
                    SetType.FAILURE -> "F"
                    else -> "$index"
                }
                val textColor = when (set.type) {
                    SetType.WARMUP -> LionTheme.colors.AccentOrange
                    SetType.DROP_SET -> LionTheme.colors.AccentPurple
                    SetType.FAILURE -> LionTheme.colors.AccentRed
                    else -> LionTheme.colors.AccentGreen
                }
                Text(
                    text = label,
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        Spacer(Modifier.weight(1f))

        // Weight
        Text(
            text = if (set.targetWeight != null && set.targetWeight > 0) "${set.targetWeight}" else "—",
            style = MaterialTheme.typography.bodyMedium,
            color = LionTheme.colors.TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .width(60.dp)
                .background(LionTheme.colors.SurfaceVariant, RoundedCornerShape(8.dp))
                .padding(vertical = 6.dp)
        )

        Spacer(Modifier.width(8.dp))

        // Reps
        val repsText = if (set.repsType == RepsTargetType.RANGE) {
            "${set.repsMin}-${set.repsMax ?: set.repsMin}"
        } else {
            "${set.repsMin}"
        }

        Text(
            text = repsText,
            style = MaterialTheme.typography.bodyMedium,
            color = LionTheme.colors.TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .width(80.dp) // Matches header
                .background(LionTheme.colors.SurfaceVariant, RoundedCornerShape(8.dp))
                .padding(vertical = 6.dp)
        )
    }
}
