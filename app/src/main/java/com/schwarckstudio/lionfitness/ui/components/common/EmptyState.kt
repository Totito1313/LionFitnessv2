package com.schwarckstudio.lionfitness.ui.components.common

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Radius
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Empty State Component
 * Displays when there's no content to show
 */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        // Icon with subtle background
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(
                    color = LionTheme.colors.Primary.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(Radius.xxl)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = LionTheme.colors.TextSecondary,
                modifier = Modifier.size(40.dp)
            )
        }
        
        // Text content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                text = title,
                style = LionTypography.titleLarge,
                color = LionTheme.colors.TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = description,
                style = LionTypography.bodyMedium,
                color = LionTheme.colors.TextSecondary,
                textAlign = TextAlign.Center
            )
        }
        
        // Action button
        if (actionText != null && onAction != null) {
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LionTheme.colors.Primary,
                    contentColor = LionTheme.colors.OnPrimary
                ),
                shape = RoundedCornerShape(Radius.button),
                contentPadding = PaddingValues(
                    horizontal = Spacing.xxl,
                    vertical = Spacing.md
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(Spacing.sm))
                Text(
                    text = actionText,
                    style = LionTypography.labelLarge
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewEmptyStateRoutines() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LionTheme.colors.Background)
        ) {
            EmptyState(
                icon = Icons.Default.FitnessCenter,
                title = "No tienes rutinas",
                description = "Crea tu primera rutina de entrenamiento para comenzar a registrar tu progreso",
                actionText = "Crear Rutina",
                onAction = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewEmptyStateNoAction() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LionTheme.colors.Background)
        ) {
            EmptyState(
                icon = Icons.Default.FitnessCenter,
                title = "Sin entrenamientos",
                description = "Aún no has registrado ningún entrenamiento esta semana"
            )
        }
    }
}
