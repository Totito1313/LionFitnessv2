package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.Spacing

@Composable
fun LicenseScreen() {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
            .verticalScroll(scrollState)
            .padding(horizontal = Spacing.screenHorizontal),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // TopBar Spacing (Status Bar + TopBar Height + Extra Padding)
        Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
        Spacer(modifier = Modifier.height(64.dp))
        Spacer(modifier = Modifier.height(Spacing.md))

        // App Logo
        Box(
            modifier = Modifier
                .size(400.dp)
                .clip(CircleShape)
                .background(LionTheme.colors.Surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = "LionFitness Logo",
                modifier = Modifier.size(400.dp),
                tint = LionTheme.colors.Primary
            )
        }
        
        Spacer(modifier = Modifier.height(Spacing.lg))
        
        Text(
            text = "LionFitness",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = LionTheme.colors.TextPrimary
        )
        
        Text(
            text = "Version 0.0.1",
            style = MaterialTheme.typography.bodyMedium,
            color = LionTheme.colors.TextSecondary
        )
        
        Spacer(modifier = Modifier.height(Spacing.xl))

        // Developer Info Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = LionTheme.colors.Surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Desarrollado por",
                    style = MaterialTheme.typography.labelMedium,
                    color = LionTheme.colors.TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Schwarck Studio",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = LionTheme.colors.Primary
                )
                 Text(
                    text = "Alan Schwarck",
                    style = MaterialTheme.typography.bodyLarge,
                    color = LionTheme.colors.TextPrimary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "© 2024 - 2025 Todos los derechos reservados",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = LionTheme.colors.TextSecondary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(Spacing.lg))

        // Contact Buttons
        val context = androidx.compose.ui.platform.LocalContext.current
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Email Button
            OutlinedButton(
                onClick = {
                    val intent = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
                        data = android.net.Uri.parse("mailto:alanleones2013@gmail.com")
                        putExtra(android.content.Intent.EXTRA_SUBJECT, "Contacto desde LionFitness Android")
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(context, "No se encontró aplicación de correo", android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LionTheme.colors.Primary),
                border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.Primary)
            ) {
                Text("Correo", textAlign = TextAlign.Center)
            }

            // Telegram Button
            Button(
                onClick = {
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://t.me/+gEx5B3jPHu4zM2Ux"))
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(context, "No se pudo abrir el enlace", android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = LionTheme.colors.Primary, contentColor = LionTheme.colors.OnPrimary)
            ) {
                Text("Telegram", textAlign = TextAlign.Center)
            }
        }
        
        Spacer(modifier = Modifier.height(Spacing.lg))
        
        // Libraries / Open Source
        Text(
            text = "Esta aplicación utiliza librerías de código abierto.",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = LionTheme.colors.TextSecondary,
            modifier = Modifier.padding(horizontal = 32.dp, vertical = Spacing.md)
        )
        
        // Extra bottom padding for scrolling
        Spacer(modifier = Modifier.height(Spacing.xxl))
    }
}
