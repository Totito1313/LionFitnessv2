package com.schwarckstudio.lionfitness.ui.components.routines.creation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.BarChart

@Composable
fun RoutineNameInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "Ej: Pierna Hipertrofia",
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "NOMBRE DE RUTINA",
            style = MaterialTheme.typography.labelSmall,
            color = LionTheme.colors.TextSecondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { 
                Text(
                    text = placeholder, 
                    style = MaterialTheme.typography.headlineMedium.copy(color = LionTheme.colors.TextSecondary.copy(alpha = 0.5f))
                ) 
            },
            textStyle = MaterialTheme.typography.headlineMedium.copy(color = LionTheme.colors.TextPrimary),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = LionTheme.colors.Primary
            ),
            modifier = Modifier.fillMaxWidth().padding(0.dp)
        )
    }
}

@Composable
fun RoutineMetricsSelectors(
    duration: String,
    level: String,
    onDurationClick: () -> Unit,
    onLevelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RoutinePropCard(
            icon = Icons.Outlined.Timer, // Or custom icon R.drawable.ic_samsung_timer if available
            label = "DURACIÓN",
            value = duration,
            onClick = onDurationClick,
            modifier = Modifier.weight(1f)
        )
        
        RoutinePropCard(
            icon = Icons.Outlined.BarChart, // Or custom icon
            label = "NIVEL",
            value = level,
            onClick = onLevelClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun RoutinePropCard(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .height(80.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = LionTheme.colors.CardBackground
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.CardBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = LionTheme.colors.TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Text(
                text = if (value.isNotEmpty()) value else label,
                style = MaterialTheme.typography.bodyMedium.copy(
                     fontWeight = if(value.isNotEmpty()) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = if (value.isNotEmpty()) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary
            )
        }
    }
}
