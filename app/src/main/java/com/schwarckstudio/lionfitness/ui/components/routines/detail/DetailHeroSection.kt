package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography

/**
 * Tags que se pueden mostrar en el Hero Section
 */
enum class DetailTag(val label: String, val color: @Composable () -> Color) {
    AI_CREATED("IA", { LionTheme.colors.AccentBlue }),
    IMPORTED("Importado", { LionTheme.colors.AccentOrange }),
    FAVORITE("Favorito", { LionTheme.colors.AccentRed }),
    IN_USE("En Uso", { LionTheme.colors.AccentGreen })
}

/**
 * Hero Section para pantallas de detalle.
 * Muestra imagen personalizable o gradiente por defecto con título, subtítulo y tags.
 */
@Composable
fun DetailHeroSection(
    title: String,
    subtitle: String?,
    difficulty: Difficulty,
    tags: List<DetailTag> = emptyList(),
    imageUrl: String? = null,
    accentColor: Color = LionTheme.colors.Primary,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        // Background: Image or Gradient
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Overlay gradient for readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
            )
        } else {
            // Default gradient background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.3f),
                                LionTheme.colors.CardBackground,
                                LionTheme.colors.Background
                            )
                        )
                    )
            )
        }
        
        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top: Tags
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tags.forEach { tag ->
                    TagChip(
                        text = tag.label,
                        color = tag.color()
                    )
                }
            }
            
            // Bottom: Title and Difficulty
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = LionTypography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = if (imageUrl != null) Color.White else LionTheme.colors.TextPrimary
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Difficulty Badge
                    DifficultyBadge(difficulty = difficulty)
                    
                    subtitle?.let {
                        Text(
                            text = "•",
                            style = LionTypography.bodyMedium,
                            color = if (imageUrl != null) Color.White.copy(alpha = 0.7f) 
                                    else LionTheme.colors.TextSecondary
                        )
                        Text(
                            text = it,
                            style = LionTypography.bodyMedium,
                            color = if (imageUrl != null) Color.White.copy(alpha = 0.7f) 
                                    else LionTheme.colors.TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TagChip(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = LionTypography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color
        )
    }
}

@Composable
private fun DifficultyBadge(
    difficulty: Difficulty,
    modifier: Modifier = Modifier
) {
    val color = when (difficulty) {
        Difficulty.BEGINNER -> LionTheme.colors.AccentGreen
        Difficulty.INTERMEDIATE -> LionTheme.colors.AccentOrange
        Difficulty.ADVANCED -> LionTheme.colors.Error
    }
    
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Dot indicator
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = difficulty.label,
            style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = color
        )
    }
}
