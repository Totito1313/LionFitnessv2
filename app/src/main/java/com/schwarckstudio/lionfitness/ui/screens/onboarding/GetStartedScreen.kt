package com.schwarckstudio.lionfitness.ui.screens.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Get Started Screen
 * Implements Figma Design Node 3:721
 */
@Composable
fun GetStartedScreen(
    onGetStarted: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background) // Dynamic background
    ) {
        // --- 1. Background Gradients (Hero de colores simulation) ---
        // Using blurred boxes to create the soft gradient effect behind the text
        Box(
            modifier = Modifier
                .offset(x = (-80).dp, y = 200.dp)
                .size(350.dp)
                .background(Color(0xFF4ADE80).copy(alpha = 0.4f), CircleShape) // Greenish/Cyan
                .blur(100.dp)
        )
        
        Box(
            modifier = Modifier
                .offset(x = 100.dp, y = 300.dp)
                .size(300.dp)
                .background(Color(0xFF3B82F6).copy(alpha = 0.4f), CircleShape) // Blue
                .blur(100.dp)
        )
        
        Box(
            modifier = Modifier
                .offset(x = (-50).dp, y = 400.dp)
                .size(250.dp)
                .background(Color(0xFF06B6D4).copy(alpha = 0.4f), CircleShape) // Cyan
                .blur(80.dp)
        )

        // --- 2. Content Layer ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .padding(top = 40.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Row (Logos)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Logo (Placeholder Loop)
                LogoIcon()
                
                // Right Logo (LionFitness Text/Logo)
                Text(
                    text = "LionFitness",
                    style = LionTypography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    color = LionTheme.colors.TextPrimary
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Main Headline Text
            Text(
                text = "Entrena,\nregistra tu\nprogreso\ny supera\ntus límites\ncon\nnosotros.",
                style = LionTypography.displayLarge.copy(
                    fontSize = 52.sp,
                    lineHeight = 56.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1.5).sp
                ),
                color = LionTheme.colors.TextPrimary,
                modifier = Modifier.padding(bottom = 40.dp)
            )
            
            Spacer(modifier = Modifier.weight(0.5f))
            
            // CTA Button
            Button(
                onClick = onGetStarted,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LionTheme.colors.TextPrimary, // Inverted for contrast
                    contentColor = LionTheme.colors.Background
                ),
                shape = RoundedCornerShape(100.dp), // Pill shape
                contentPadding = PaddingValues(
                    horizontal = 32.dp,
                    vertical = 20.dp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "¡Empieza ahora tu cambio!",
                        style = LionTypography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    )
                    
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Empezar",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun LogoIcon() {
    // Simple shape mimicking the loop logo in top left
    val logoColor = LionTheme.colors.TextPrimary
    Canvas(modifier = Modifier.size(40.dp)) {
        val stroke = Stroke(width = 2.dp.toPx())
        drawCircle(
            color = logoColor,
            style = stroke,
            radius = size.minDimension / 2.5f
        )
        drawCircle(
            color = logoColor,
            style = stroke,
            radius = size.minDimension / 4f
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewGetStartedScreen() {
    LionFitnessTheme {
        GetStartedScreen()
    }
}
