package com.schwarckstudio.lionfitness.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI
import kotlin.random.Random

@Composable
fun ConfettiEffect(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(
        Color(0xFFFF3B30), // Red
        Color(0xFFFF9500), // Orange
        Color(0xFFFFCC00), // Yellow
        Color(0xFF4CD964), // Green
        Color(0xFF5AC8FA), // Teal Blue
        Color(0xFF007AFF), // Blue
        Color(0xFF5856D6), // Purple
        Color(0xFFFF2D55)  // Pink
    )
) {
    val particles = remember { 
        List(150) { ConfettiParticle.random(colors) }
    }
    
    val time = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        val startTime = System.nanoTime()
        while (isActive) {
            val now = System.nanoTime()
            val dt = (now - startTime) / 1_000_000_000f // seconds elapsed
            time.snapTo(dt)
            kotlinx.coroutines.delay(16) // ~60 FPS
            
            // INCREASED DURATION to 6 seconds for floating effect
            if (dt > 6f) break
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val width = maxWidth.value
        val height = maxHeight.value
        // Use density to convert logic if needed, but relative Canvas size is easiest
        
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = time.value
            val canvasWidth = size.width
            val canvasHeight = size.height
            val centerX = canvasWidth / 2f
            
            particles.forEach { particle ->
                // Physics: Projectile motion
                
                val effectiveT = t - particle.delay
                
                if (effectiveT > 0) {
                    val startX = centerX 
                    val startY = -50f 

                    // DAMPING: Air resistance to simulate "paper" properties
                    // Velocity decays over time
                    val damping = Math.pow(0.92, effectiveT.toDouble()).toFloat() // Stronger damping

                    // Simple Gravity simulation
                    // REDUCED GRAVITY significantly for floaty paper effect
                    val gravity = 250f // Previous was 800f
                    
                    // Reduced initial burst velocity scale
                    val x = startX + (particle.velocityX * effectiveT * 150f * damping) 
                    val y = startY + (particle.velocityY * effectiveT * 150f * damping) + (0.5f * gravity * effectiveT * effectiveT)

                    // Slower Rotation
                    val rotation = particle.initialRotation + (particle.rotationSpeed * effectiveT * 180f * damping)

                    // Alpha fade out near end
                    // Fade out slower over longer duration
                    val alpha = (1f - (effectiveT / 5.5f)).coerceIn(0f, 1f)
                    
                    if (y < canvasHeight + 100f && alpha > 0f) {
                        withTransform({
                            translate(left = x, top = y)
                            rotate(rotation)
                        }) {
                            drawRect(
                                color = particle.color,
                                topLeft = Offset(-particle.size / 2, -particle.size / 2),
                                size = androidx.compose.ui.geometry.Size(particle.size, particle.size * 1.5f), 
                                alpha = alpha
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class ConfettiParticle(
    val velocityX: Float,
    val velocityY: Float,
    val color: Color,
    val size: Float,
    val initialRotation: Float,
    val rotationSpeed: Float,
    val delay: Float
) {
    companion object {
        fun random(colors: List<Color>): ConfettiParticle {
            val angle = Random.nextDouble(PI / 4, 3 * PI / 4) 
            // Widen cone for more spread
            val wideAngle = Random.nextDouble(PI / 6, 5 * PI / 6)
            
            // Reduced initial speed variance
            val speed = Random.nextDouble(2.0, 5.0) 
            
            return ConfettiParticle(
                velocityX = (cos(wideAngle) * speed).toFloat(), 
                velocityY = (sin(wideAngle) * speed).toFloat(), 
                color = colors.random(),
                size = Random.nextDouble(10.0, 18.0).toFloat(), // Slightly smaller average
                initialRotation = Random.nextFloat() * 360f,
                rotationSpeed = Random.nextFloat() * 1.5f - 0.75f, // Slower rotation
                delay = Random.nextFloat() * 0.8f // Longer burst window
            )
        }
    }
}
