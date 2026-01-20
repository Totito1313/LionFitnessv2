package com.schwarckstudio.lionfitness.ui.components.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.ProgramExecutionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineExecutionEntity
import com.schwarckstudio.lionfitness.data.model.ExecutionStatus
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Radius
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild

@Composable
fun ExecutionDetailDialog(
    execution: ProgramExecutionEntity,
    onDismiss: () -> Unit,
    hazeState: HazeState? = null
) {
    ExecutionDetailDialogInternal(
        status = execution.status,
        startDate = execution.startDate,
        endDate = execution.endDate,
        cancellationReason = execution.cancellationReason,
        endWeek = execution.endWeek,
        endDay = execution.endDay,
        onDismiss = onDismiss,
        hazeState = hazeState
    )
}

@Composable
fun ExecutionDetailDialog(
    execution: WeeklyRoutineExecutionEntity,
    onDismiss: () -> Unit,
    hazeState: HazeState? = null
) {
    ExecutionDetailDialogInternal(
        status = execution.status,
        startDate = execution.startDate,
        endDate = execution.endDate,
        cancellationReason = execution.cancellationReason,
        endWeek = null,
        endDay = null,
        onDismiss = onDismiss,
        hazeState = hazeState
    )
}

@Composable
private fun ExecutionDetailDialogInternal(
    status: ExecutionStatus,
    startDate: Long,
    endDate: Long?,
    cancellationReason: String?,
    endWeek: Int?,
    endDay: Int?,
    onDismiss: () -> Unit,
    hazeState: HazeState?
) {
    Dialog(onDismissRequest = onDismiss) {
        val shape = RoundedCornerShape(Radius.cornerMenu)
        val isBlurEnabled = LionTheme.blurEnabled
        val bgAlpha = if (isBlurEnabled) 0.5f else 1f

        val dateFormat = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())

        Box(
            modifier = Modifier
                .width(320.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = shape,
                    spotColor = LionTheme.colors.ShadowColor,
                    ambientColor = LionTheme.colors.ShadowColor
                )
                .clip(shape)
                .then(
                    if (isBlurEnabled && hazeState != null) {
                        Modifier.hazeChild(
                            state = hazeState,
                            style = dev.chrisbanes.haze.HazeStyle(
                                backgroundColor = LionTheme.colors.fondoMenus,
                                blurRadius = 50.dp,
                                tints = emptyList()
                            )
                        )
                    } else Modifier
                )
                .background(LionTheme.colors.fondoMenus.copy(alpha = bgAlpha))
                .border(1.dp, LionTheme.colors.CardBorder.copy(alpha = 0.1f), shape)
                .padding(Spacing.lg)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Text(
                    text = "Detalle del Historial",
                    style = LionTypography.headlineSmall,
                    color = LionTheme.colors.TextPrimary,
                    textAlign = TextAlign.Center
                )

                // Info Rows
                Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DetailRow("Estado:", status.name)
                    DetailRow("Inicio:", dateFormat.format(java.util.Date(startDate)))
                    DetailRow("Fin:", endDate?.let { dateFormat.format(java.util.Date(it)) } ?: "En curso")
                    
                    if (status == ExecutionStatus.CANCELLED) {
                        endWeek?.let { week ->
                            DetailRow("Progreso:", "Semana $week, Día ${endDay ?: "?"}")
                        }
                        cancellationReason?.let { reason ->
                            Spacer(modifier = Modifier.height(Spacing.xs))
                            Text(
                                text = "Motivo de cancelación:",
                                style = LionTypography.labelMedium,
                                color = LionTheme.colors.TextSecondary
                            )
                            Text(
                                text = reason,
                                style = LionTypography.bodyMedium,
                                color = LionTheme.colors.TextPrimary,
                                modifier = Modifier.padding(start = Spacing.sm)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.xs))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LionTheme.colors.Primary,
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "Cerrar", style = LionTypography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = LionTypography.bodyMedium,
            color = LionTheme.colors.TextSecondary
        )
        Text(
            text = value,
            style = LionTypography.bodyMedium,
            color = LionTheme.colors.TextPrimary,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
        )
    }
}
