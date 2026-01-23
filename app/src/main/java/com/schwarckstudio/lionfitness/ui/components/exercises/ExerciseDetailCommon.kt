package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.imageLoader
import coil.compose.AsyncImage
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons

/**
 * Exercise Media Header
 * Displays the exercise GIF/Image with a play button overlay.
 */
@Composable
fun ExerciseMediaHeader(
    modifier: Modifier = Modifier,
    imageUrl: String?,
    contentDescription: String?
) {
    var isPlaying by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    // GIF ImageLoader (created once and remembered)
    val gifImageLoader = remember {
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
    
    // Static LOADER (default) - Use context.imageLoader to avoid deprecation warning
    val staticImageLoader = context.imageLoader

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f) // Square 1:1
            .clip(RoundedCornerShape(30.dp))
            .background(LionTheme.colors.CardBackground)
            .clickable { isPlaying = !isPlaying }, // Toggle play state
        contentAlignment = Alignment.Center
    ) {
        if (!imageUrl.isNullOrEmpty()) {
            
            // 1. Static Image (Base Layer - Always Visible)
            // Use context.imageLoader to avoid deprecation warnings
            val staticModel = coil.request.ImageRequest.Builder(context)
                .data(imageUrl)
                .crossfade(true)
                .build()

            AsyncImage(
                model = staticModel,
                imageLoader = staticImageLoader,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit 
            )

            // 2. GIF Image (Overlay - Visible only when playing)
            if (isPlaying) {
                // Key fix: Different parameter to force non-static decoding logic if needed by cache
                // But mainly, the distinct Loader handles it.
                val gifModel = coil.request.ImageRequest.Builder(context)
                    .data(imageUrl)
                    .crossfade(false) // No crossfade to avoid "blink" from transparent
                    .setParameter("playing", "true") 
                    .build()

                AsyncImage(
                    model = gifModel,
                    imageLoader = gifImageLoader,
                    contentDescription = null, // Decorative overlay
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit 
                )
            }

        } else {
            // Placeholder
            Box(Modifier.fillMaxSize().background(Color.LightGray))
        }

        // Play Button Overlay (Visible when NOT playing)
        if (!isPlaying) {
             Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(LionTheme.colors.GlassBackground.copy(alpha=0.5f), CircleShape)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = SamsungIcons.Play, // Using SamsungIcons
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Preview
@Composable
fun PreviewExerciseMediaHeader() {
    LionFitnessTheme {
        ExerciseMediaHeader(
            imageUrl = null,
            contentDescription = "Squat"
        )
    }
}


/**
 * Exercise Tabs (Pill Style)
 * Switches between "Información" and "Registro"
 */
@Composable
fun ExerciseTabs(
    modifier: Modifier = Modifier,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    val options = listOf("Información", "Registro")

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp) // Slightly taller for better touch target
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(28.dp)) // Theme background Wrapper
            .padding(4.dp)
    ) {
        val maxWidth = maxWidth
        val tabWidth = maxWidth / 2
        
        // Animated Offset for the indicator
        val indicatorOffset by animateDpAsState(
            targetValue = if (selectedTabIndex == 0) 0.dp else tabWidth,
            animationSpec = tween(durationMillis = 300),
            label = "TabIndicatorOffset"
        )
        
        // 1. Sliding Indicator (Theme Primary or Inverse Surface)
        // In this specific design, it's a "pill" that usually is black in light mode.
        // We can use TextPrimary for the pill background to invert against the card background.
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp))
                .background(LionTheme.colors.TextPrimary) 
        )

        // 2. Tab Text Items (Clickable Layer)
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, title ->
                val isSelected = selectedTabIndex == index
                
                // Animate text color
                // If selected, it sits on TextPrimary(Black/White) -> needs to be CardBackground(White/Black)
                // If unselected, it sits on CardBackground -> needs to be TextSecondary
                
                val selectedTextColor = LionTheme.colors.CardBackground 
                val unselectedTextColor = LionTheme.colors.TextSecondary
                
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) selectedTextColor else unselectedTextColor,
                    animationSpec = tween(durationMillis = 300),
                    label = "TabTextColor"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onTabSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = LionTypography.bodyMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = textColor,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewExerciseTabs() {
    val (selected, setSelected) = remember { mutableIntStateOf(0) }
    LionFitnessTheme {
        Box(Modifier.padding(16.dp)) {
            ExerciseTabs(selectedTabIndex = selected, onTabSelected = setSelected)
        }
    }
}
