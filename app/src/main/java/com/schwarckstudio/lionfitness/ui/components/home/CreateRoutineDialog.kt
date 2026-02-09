package com.schwarckstudio.lionfitness.ui.components.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

@Composable
fun CreateRoutineSelectionDialog(
    onDismissRequest: () -> Unit,
    onCreateRoutine: () -> Unit,
    onCreateWeeklyRoutine: () -> Unit,
    onCreateProgram: () -> Unit,
    onCreateAIRoutine: () -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LionTheme.colors.CardBackground, RoundedCornerShape(24.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Crear nueva...",
                style = MaterialTheme.typography.headlineSmall,
                color = LionTheme.colors.TextPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Traditional Options
            DialogButton(
                text = "Rutina individual",
                onClick = onCreateRoutine,
                color = LionTheme.colors.Surface
            )
            
            DialogButton(
                text = "Rutina semanal",
                onClick = onCreateWeeklyRoutine,
                color = LionTheme.colors.Surface
            )
            
            DialogButton(
                text = "Programa",
                onClick = onCreateProgram,
                color = LionTheme.colors.Surface
            )

            // Divider / Spacing for AI
            Spacer(modifier = Modifier.height(16.dp))
            
            // AI Option (Highlighted)
            DialogButton(
                text = "Rutina con IA ✨",
                onClick = onCreateAIRoutine,
                color = LionTheme.colors.AccentUser.copy(alpha = 0.15f),
                textColor = LionTheme.colors.AccentUser
            )
        }
    }
}

@Composable
private fun DialogButton(
    text: String,
    onClick: () -> Unit,
    color: Color,
    textColor: Color = LionTheme.colors.TextPrimary
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(color)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}
