package com.schwarckstudio.lionfitness.ui.components.routines

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Spacing

data class Routine(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String, // Kept for compatibility, though not used in this specific card design
    val exercisesCount: Int,
    val estimatedMinutes: Int,
    val accentColor: Color, // Not used in this specific card design but kept for data model
    val isActive: Boolean = false
)

@Composable
fun RoutineCard(
    routine: Routine,
    onClick: () -> Unit = {},
    onMoreClick: () -> Unit = {},
    onCopyClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50.dp))
            .background(LionTheme.colors.CardBackground) // Handles Light/Dark automatically
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Icon (Left) - Runner
        // Using AccentUser or specific Blue. Figma had #64C5F9. 
        // AccentUser is #00BCD4 (Cyan), AccentBlue is #2196F3 (Blue).
        // Let's use AccentUser as it's often the "Brand" color in this app, or a hardcoded one if brand specific.
        // User requested "palette", so sticking to theme is safest.
        Icon(
            imageVector = SamsungIcons.Workout,
            contentDescription = null,
            tint = LionTheme.colors.AccentUser, // Adapts to theme
            modifier = Modifier.size(32.dp)
        )

        // 2. Info (Title & Description)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = routine.name,
                style = LionTypography.titleMedium.copy(fontSize = 16.sp), // Ensure size but use theme font
                color = LionTheme.colors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = routine.description,
                style = LionTypography.bodyMedium.copy(fontSize = 14.sp), // bodyMedium is 14sp
                color = LionTheme.colors.TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp
            )
        }

        // 3. Stats Block (Time & Exercises)
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(LionTheme.colors.Background) // F1F1F3 (Light) / Black (Dark) - Check contrast
                // If CardBackground is SurfaceVariant or similar in Dark, we need contrast.
                // Light: Card=White, Pill=Background(F1F1F3). Good.
                // Dark: Card=0C0C0C, Pill=Background(000000). Good contrast.
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Time Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = SamsungIcons.TimeOutline,
                    contentDescription = null,
                    tint = LionTheme.colors.TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${routine.estimatedMinutes} min",
                    style = LionTypography.labelMedium.copy(fontSize = 12.sp), 
                    color = LionTheme.colors.TextSecondary
                )
            }
            
            // Exercises Row (Energy Icon)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = SamsungIcons.EnergyScore,
                    contentDescription = null,
                    tint = LionTheme.colors.TextSecondary, // Or AccentOrange if desired
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${routine.exercisesCount} ejerc...",
                    style = LionTypography.labelMedium.copy(fontSize = 12.sp),
                    color = LionTheme.colors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 4. Actions (Copy & More)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Copy Button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(LionTheme.colors.Background) // Matches pill style
                    .clickable { onCopyClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = SamsungIcons.Copy,
                    contentDescription = "Copiar",
                    tint = LionTheme.colors.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // More Button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(LionTheme.colors.Background)
                    .clickable { onMoreClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Más opciones",
                    tint = LionTheme.colors.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Preview
@Composable
private fun PreviewRoutineCard() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            RoutineCard(
                routine = Routine(
                    id = "1",
                    name = "Nombre de Rutina",
                    description = "Músculos\nDificultad",
                    imageUrl = "",
                    exercisesCount = 6,
                    estimatedMinutes = 30,
                    accentColor = Color.Blue
                )
            )
        }
    }
}
