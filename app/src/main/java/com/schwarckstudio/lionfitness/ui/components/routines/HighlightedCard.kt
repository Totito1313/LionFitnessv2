package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart

data class HighlightedCardData(
    val id: String,
    val name: String, // e.g. "Running Intervalos"
    val duration: String, // e.g. "30 min"
    val level: String, // e.g. "Media"
    val badge: String? = null, // e.g. "POPULAR"
    val imageRes: Int? = null,
    val accentColor: Color = Color.White
)

@Composable
fun HighlightedCard(
    data: HighlightedCardData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp) // Fixed height often looks better for featured cards
            .shadow(
                elevation = LionTheme.elevation.card,
                shape = RoundedCornerShape(28.dp),
                spotColor = LionTheme.colors.ShadowColor.copy(alpha = 0.2f)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(LionTheme.colors.Surface) // Solid back
            .clickable { onClick() }
    ) {
        // 1. Background Image
        if (data.imageRes != null) {
            Image(
                painter = painterResource(id = data.imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Fallback gradient
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                LionTheme.colors.Background,
                                LionTheme.colors.AccentBlue
                            )
                        )
                    )
            )
        }

        // 2. Dark Overlay (Gradient from bottom)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.3f), // Mid
                            Color.Black.copy(alpha = 0.9f)  // Bottom
                        ),
                        startY = 100f // Start slightly lower to keep top clean
                    )
                )
        )

        // 3. Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(Spacing.lg)
        ) {
            // BADGE (Top Left)
            if (data.badge != null) {
                Surface(
                    color = Color.White.copy(alpha = 0.25f), // Translucent capsule
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = data.badge.uppercase(),
                        style = LionTypography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                    )
                }
            }

            // TEXT CONTENT (Bottom Start)
            Column(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                // Title
                Text(
                    text = data.name,
                    style = LionTypography.displayMedium, // Large, bold
                    color = Color.White
                )

                // Metadata Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    // Duration
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = SamsungIcons.TimeOutline,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = data.duration,
                            style = LionTypography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    // Level (using BarChart as proxy for signal bars)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BarChart, // Material Icon closest to "signal" bars
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = data.level,
                            style = LionTypography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun PreviewHighlightedCard() {
    LionTheme.colors.run { // Ensure context
        HighlightedCard(
            data = HighlightedCardData(
                id = "1",
                name = "Running Intervalos",
                duration = "30 min",
                level = "Media",
                badge = "POPULAR",
                imageRes = null // Preview gradient
            ),
            onClick = {}
        )
    }
}
