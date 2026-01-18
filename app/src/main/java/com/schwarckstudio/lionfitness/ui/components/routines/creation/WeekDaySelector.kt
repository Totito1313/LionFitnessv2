package com.schwarckstudio.lionfitness.ui.components.routines.creation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.components.routines.Routine

@Composable
fun WeekDaySelector(
    dayName: String,
    assignedRoutine: Routine?,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(LionTheme.colors.CardBackground)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = dayName,
                style = LionTypography.titleMedium,
                color = LionTheme.colors.TextPrimary
            )
            
                if (assignedRoutine != null) {
                    Text(
                        text = assignedRoutine.name,
                        style = LionTypography.bodyMedium,
                        color = LionTheme.colors.AccentUser
                    )
                } else {
                    Text(
                        text = androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.weekly_routine_rest_day),
                        style = LionTypography.bodyMedium,
                        color = LionTheme.colors.TextSecondary.copy(alpha = 0.7f)
                    )
                }
            }

            if (assignedRoutine != null) {
                IconButton(
                    onClick = onRemoveClick,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(LionTheme.colors.Background)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.content_desc_remove_routine),
                        tint = LionTheme.colors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(LionTheme.colors.AccentUser.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.content_desc_add_routine),
                        tint = LionTheme.colors.AccentUser,
                        modifier = Modifier.size(16.dp)
                    )
                }
        }
    }
}

@Preview
@Composable
fun PreviewWeekDaySelector() {
    Column(
        modifier = Modifier
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        WeekDaySelector(
            dayName = "Lunes",
            assignedRoutine = null,
            onClick = {},
            onRemoveClick = {}
        )
        WeekDaySelector(
            dayName = "Martes",
            assignedRoutine = Routine(
                id = "1",
                name = "Full Body Force",
                description = "",
                imageUrl = "",
                exercisesCount = 5,
                estimatedMinutes = 45,
                accentColor = Color.Blue
            ),
            onClick = {},
            onRemoveClick = {}
        )
    }
}
