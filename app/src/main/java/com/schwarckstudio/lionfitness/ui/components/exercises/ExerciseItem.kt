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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import androidx.compose.material.icons.filled.ChevronRight

@Composable
fun ExerciseItem(
    exercise: Exercise,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    onActionClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = LionTheme.colors.CardBackground
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Exercise Image/Thumbnail
            Card(
                modifier = Modifier.size(80.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = LionTheme.colors.Background
                )
            ) {
                if (exercise.gifUrl != null) {
                    coil.compose.AsyncImage(
                        model = coil.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                            .data(exercise.gifUrl)
                            .crossfade(true)
                            .size(coil.size.Size.ORIGINAL) // Or specific size to avoid resizing artifacts if needed
                            .build(),
                        contentDescription = exercise.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        // Placeholder if no image
                         Icon(
                             imageVector = Icons.Default.FitnessCenter,
                             contentDescription = null,
                             tint = LionTheme.colors.TextSecondary.copy(alpha = 0.5f),
                             modifier = Modifier.size(32.dp)
                         )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = exercise.name.lowercase().capitalizeCases(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = LionTheme.colors.TextPrimary,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${exercise.bodyPart.capitalizeCases()} • ${exercise.difficulty.capitalizeCases()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = LionTheme.colors.TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Action Button (Add or View Arrow)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = if (isSelected) LionTheme.colors.Primary else if (isSelectionMode) LionTheme.colors.SurfaceVariant else LionTheme.colors.Background,
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
                    .clickable { onActionClick?.invoke() }, // Forward action click if provided
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSelected) Icons.Default.Check else if (isSelectionMode) Icons.Default.Add else Icons.Default.ChevronRight,
                    contentDescription = if (isSelected) stringResource(R.string.common_selected) else if (isSelectionMode) stringResource(R.string.common_add) else stringResource(R.string.common_view_details),
                    tint = if (isSelected) LionTheme.colors.OnPrimary else if (isSelectionMode) LionTheme.colors.Primary else LionTheme.colors.TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

private fun String.capitalizeCases(): String {
    return this.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}
