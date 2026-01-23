package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography

/**
 * Exercise Stat Card
 * Visual display for Target Muscle or Difficulty
 */
@Composable
fun ExerciseStatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {
    // Extract color to local variable to ensure safe Composable access
    val labelColor = LionTheme.colors.TextSecondary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = LionTypography.labelMedium,
            color = labelColor
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = LionTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = LionTheme.colors.TextPrimary 
        )
    }
}

@Preview
@Composable
fun PreviewExerciseStatCard() {
    LionFitnessTheme {
        Row(Modifier.padding(16.dp).background(LionTheme.colors.Background)) {
            ExerciseStatCard(
                modifier = Modifier.weight(1f),
                label = "Grupo Muscular",
                value = "Piernas"
            )
            Spacer(Modifier.width(10.dp))
            ExerciseStatCard(
                modifier = Modifier.weight(1f),
                label = "Dificultad",
                value = "Avanzado"
            )
        }
    }
}

/**
 * Exercise Instruction Item
 * Numbered step for instructions
 */
@Composable
fun ExerciseInstructionItem(
    stepNumber: Int,
    instruction: String
) {
    val textColor = LionTheme.colors.TextSecondary

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top // Fixed: crossAxisAlignment -> verticalAlignment for Row? No, Row has `verticalAlignment`. 
        // Wait, CrossAxisAlignment is mainly for Column horizontal or Row vertical.
        // If I want them to align at the top, I use verticalAlignment = Alignment.Top
    ) {
        // Number Bubble
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(LionTheme.colors.TextPrimary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber.toString(),
                style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = LionTheme.colors.CardBackground
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Text
        Text(
            text = instruction,
            style = LionTypography.bodyMedium,
            color = textColor,
            modifier = Modifier.padding(top = 2.dp) // Optical alignment
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewInstructionItem() {
    LionFitnessTheme {
        Column(Modifier.padding(16.dp)) {
            ExerciseInstructionItem(1, "Acuéstate en el banco manteniendo los pies firmes en el suelo.")
            ExerciseInstructionItem(2, "Sujeta las mancuernas con un agarre neutro.")
        }
    }
}
