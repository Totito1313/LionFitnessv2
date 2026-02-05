package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme

// --- COLORES DEL DISEÑO REACT ---
private val GradientStart = Color(0xFF66A1F3) // #66a1f3
private val GradientEnd = Color(0xFF22C9A6)   // #22c9a6
private val GlassBg = Color(0xD1FFFFFF)       // rgba(255,255,255,0.82) -> ~82% alpha
private val CancelBg = Color(0xFFFF0000)      // rgba(255,0,0,0.7) -> ~70% alpha red
private val HeartRed = Color(0xFFF41E1E)      // #F41E1E
private val TimerBlue = Color(0xFF4C6EF5)     // #4C6EF5

// Removed private hardcoded vars that should be from theme
// // TextBlack removed, using Color.Black directly for contrast on gradient
 // Removed, use LionTheme.colors.TextPrimary or specific based on background

@Composable
fun TrainingActivePill(
    duration: String,
    heartRate: String,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    // --- Animación de Ola (Wave Gradient) ---
    val infiniteTransition = rememberInfiniteTransition(label = "WaveAnimation")

    // Animamos el offset del gradiente para crear movimiento
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f, // Valor arbitrario alto para desplazamiento continuo
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing), // 3 segundos por ciclo, movimiento lineal suave
            repeatMode = RepeatMode.Restart
        ),
        label = "GradientOffset"
    )

    val animatedBrush = Brush.linearGradient(
        colors = listOf(GradientStart, GradientEnd, GradientStart), // Start -> End -> Start para bucle suave
        start = Offset(offset, 0f),
        end = Offset(offset + 500f, 500f), // Diagonal leve para efecto más dinámico
        tileMode = TileMode.Mirror // Clave para el efecto de ola continua sin cortes
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 0.dp)
            .wrapContentSize()
    ) {
        // --- 1. CHIP PRINCIPAL (EntrenamientoChip) ---
        Row(
            modifier = Modifier
                .height(36.dp)
                .shadow(
                    elevation = 5.dp,
                    shape = RoundedCornerShape(43.dp),
                    spotColor = LionTheme.colors.ShadowColor
                )
                .clip(RoundedCornerShape(43.dp))
                .background(brush = animatedBrush)
                .clickable { onClick() }
                .padding(start = 16.dp, end = 5.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Texto "Entrenando"
            Text(
                text = stringResource(R.string.training_status_active),
                color = LionTheme.colors.TextPrimary, // High contrast with gradient?
                // The pill has a gradient background (Blue->Green). 
                // Color.Black was original. TextPrimary is Black in Light, White in Dark.
                // If it switches to White in Dark Mode, White on Green/Blue is acceptable.
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier.padding(end = 8.dp)
            )

            // Container2 (Datos)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Cápsula de Tiempo
                GlassCapsule {
                    Icon(
                        painter = painterResource(id = com.schwarckstudio.lionfitness.R.drawable.ic_samsung_timer),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = duration,
                        color = Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Cápsula de Ritmo Cardíaco
                GlassCapsule {
                    Icon(
                        painter = painterResource(id = com.schwarckstudio.lionfitness.R.drawable.ic_samsung_heart),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "$heartRate bpm",
                        color = HeartRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        // --- 2. BOTÓN CANCELAR ---
        Box(
            modifier = Modifier
                .size(32.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = CircleShape,
                    spotColor = LionTheme.colors.ShadowColor
                )
                .clip(CircleShape)
                .background(CancelBg)
                .clickable { onDismiss() }
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = com.schwarckstudio.lionfitness.R.drawable.ic_samsung_close),
                contentDescription = stringResource(R.string.common_cancel),
                tint = Color.White,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun GlassCapsule(
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .height(25.dp)
            .wrapContentWidth()
            .clip(RoundedCornerShape(42.dp))
            .background(GlassBg)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        content()
    }
}

// --- ICONOS VECTORIALES PERSONALIZADOS ---

@Composable
fun rememberTimerIcon(): ImageVector {
    return remember {
        ImageVector.Builder(
            name = "TimerIcon",
            defaultWidth = 12.dp,
            defaultHeight = 12.dp,
            viewportWidth = 12f,
            viewportHeight = 12f
        ).apply {
            // Path 1
            path(
                stroke = SolidColor(TimerBlue),
                strokeLineWidth = 0.975f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.85f, 2.92f)
                lineTo(5.85f, 5.85f)
                lineTo(7.80f, 6.82f)
            }
            // Path 2 (curveTo instead of cubicTo)
            path(
                stroke = SolidColor(TimerBlue),
                strokeLineWidth = 0.975f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.85f, 10.72f)
                curveTo(8.54f, 10.72f, 10.72f, 8.54f, 10.72f, 5.85f)
                curveTo(10.72f, 3.15f, 8.54f, 0.97f, 5.85f, 0.97f)
                curveTo(3.15f, 0.97f, 0.97f, 3.15f, 0.97f, 5.85f)
                curveTo(0.97f, 8.54f, 3.15f, 10.72f, 5.85f, 10.72f)
                close()
            }
        }.build()
    }
}

@Composable
fun rememberHeartIcon(): ImageVector {
    return remember {
        ImageVector.Builder(
            name = "HeartIcon",
            defaultWidth = 12.dp,
            defaultHeight = 12.dp,
            viewportWidth = 12f,
            viewportHeight = 12f
        ).apply {
            path(
                fill = SolidColor(HeartRed),
                stroke = SolidColor(HeartRed),
                strokeLineWidth = 0.975f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(0.97f, 4.63f)
                curveTo(0.97f, 4.08f, 1.14f, 3.56f, 1.44f, 3.11f)
                curveTo(1.75f, 2.66f, 2.19f, 2.32f, 2.69f, 2.12f)
                curveTo(3.20f, 1.93f, 3.75f, 1.89f, 4.28f, 2.02f)
                curveTo(4.81f, 2.15f, 5.28f, 2.43f, 5.65f, 2.84f)
                curveTo(5.67f, 2.86f, 5.70f, 2.88f, 5.74f, 2.90f)
                curveTo(5.77f, 2.91f, 5.81f, 2.92f, 5.85f, 2.92f)
                curveTo(5.88f, 2.92f, 5.92f, 2.91f, 5.96f, 2.90f)
                curveTo(5.99f, 2.88f, 6.02f, 2.86f, 6.05f, 2.84f)
                curveTo(6.41f, 2.43f, 6.88f, 2.14f, 7.41f, 2.01f)
                curveTo(7.94f, 1.89f, 8.50f, 1.92f, 9.00f, 2.12f)
                curveTo(9.51f, 2.31f, 9.95f, 2.66f, 10.26f, 3.10f)
                curveTo(10.56f, 3.55f, 10.72f, 4.08f, 10.72f, 4.63f)
                curveTo(10.72f, 5.74f, 9.99f, 6.58f, 9.26f, 7.31f)
                lineTo(6.58f, 9.90f)
                curveTo(6.49f, 10.00f, 6.38f, 10.09f, 6.25f, 10.15f)
                curveTo(6.13f, 10.20f, 5.99f, 10.23f, 5.85f, 10.23f)
                curveTo(5.71f, 10.23f, 5.58f, 10.21f, 5.45f, 10.15f)
                curveTo(5.32f, 10.09f, 5.21f, 10.01f, 5.12f, 9.91f)
                lineTo(2.43f, 7.31f)
                curveTo(1.70f, 6.58f, 0.97f, 5.75f, 0.97f, 4.63f)
                close()
            }
        }.build()
    }
}

@Composable
fun rememberCloseIcon(): ImageVector {
    return remember {
        ImageVector.Builder(
            name = "CloseIcon",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White)
            ) {
                moveTo(13.06f, 11.99f)
                lineTo(19.03f, 6.03f)
                curveTo(19.32f, 5.73f, 19.32f, 5.26f, 19.03f, 4.97f)
                curveTo(18.73f, 4.67f, 18.26f, 4.67f, 17.97f, 4.97f)
                lineTo(11.99f, 10.93f)
                lineTo(6.03f, 4.97f)
                curveTo(5.73f, 4.67f, 5.26f, 4.67f, 4.97f, 4.97f)
                curveTo(4.67f, 5.26f, 4.67f, 5.73f, 4.97f, 6.03f)
                lineTo(10.94f, 11.99f)
                lineTo(4.97f, 17.97f)
                curveTo(4.67f, 18.26f, 4.67f, 18.73f, 4.97f, 19.03f)
                curveTo(5.11f, 19.17f, 5.30f, 19.25f, 5.50f, 19.25f)
                curveTo(5.69f, 19.25f, 5.88f, 19.17f, 6.03f, 19.03f)
                lineTo(12.00f, 13.06f)
                lineTo(17.97f, 19.03f)
                curveTo(18.11f, 19.17f, 18.30f, 19.25f, 18.50f, 19.25f)
                curveTo(18.69f, 19.25f, 18.88f, 19.17f, 19.03f, 19.03f)
                curveTo(19.32f, 18.73f, 19.32f, 18.26f, 19.03f, 17.97f)
                lineTo(13.06f, 11.99f)
                close()
            }
        }.build()
    }
}

@Preview(showBackground = true)
@Composable
fun TrainingActivePillPreview() {
    LionFitnessTheme {
        TrainingActivePill(
            duration = "12:30",
            heartRate = "145",
            onClick = {},
            onDismiss = {}
        )
    }
}
