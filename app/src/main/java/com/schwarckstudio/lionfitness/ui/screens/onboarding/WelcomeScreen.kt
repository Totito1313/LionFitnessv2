package com.schwarckstudio.lionfitness.ui.screens.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.zIndex
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun WelcomeScreen(
    isNewUser: Boolean,
    onNavigateToHome: () -> Unit,
    viewModel: WelcomeViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState(initial = WelcomeUiState())
    val userName = uiState.userName
    val photoUrl = uiState.photoUrl

    val scale = remember { Animatable(0.8f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Animate in
        launch {
            scale.animateTo(1f, animationSpec = tween(1000))
        }
        launch {
            alpha.animateTo(1f, animationSpec = tween(1000))
        }
        
        // Wait 6 seconds (exact requirement for both)
        delay(6000)
        
        // Navigate
        onNavigateToHome()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        // Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value)
                .padding(Spacing.lg)
                .zIndex(1f) // Ensure text is above confetti if we want, or below? Usually confetti overlays.
        ) {
            
            if (isNewUser) {
                // New User: Success Icon
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = stringResource(R.string.common_success),
                    tint = MaterialTheme.colorScheme.primary, 
                    modifier = Modifier.size(100.dp)
                )
            } else {
                // ... (Existing Image logic) ..
                // Returning User: Profile Photo
                val painter = rememberAsyncImagePainter(
                    model = photoUrl,
                    // placeholder/error logic if needed
                )
                
                Image(
                    painter = painter,
                    contentDescription = stringResource(R.string.profile_photo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(Spacing.xl))

            // Main Title
            Text(
                text = if (isNewUser) stringResource(R.string.welcome_all_set) else stringResource(R.string.welcome_back_user_format, userName ?: ""),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = if (isNewUser) 32.sp else 28.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(Spacing.md))
            
            // Subtitle
            Text(
                text = if (isNewUser) 
                    stringResource(R.string.welcome_new_user_subtitle)
                else 
                    stringResource(R.string.welcome_returning_user_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            // No button for interaction, strictly auto-navigation as requested.
        }
        
        // Confetti Overlay (Rendered on top)
        // Only trigger if we are showing the screen (which is always true here)
        // Optionally, could condition on isNewUser? User asked for apple style animation, presumably for both or success.
        // Let's add it for both for that premium feel, or maybe just New User?
        // "Haz que en esa misma pantalla haya una animacion de confeti premium estilo apple" implies the screen in general.
        com.schwarckstudio.lionfitness.ui.components.ConfettiEffect(
             modifier = Modifier.zIndex(2f) // Overlay on top
        )
    }
}
