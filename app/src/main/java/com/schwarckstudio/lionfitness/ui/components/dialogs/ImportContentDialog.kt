package com.schwarckstudio.lionfitness.ui.components.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography

// Placeholder strings until we add them to strings.xml
// "Import Content?", "Import", "Cancel", "Created by: "

@Composable
fun ImportContentDialog(
    title: String,
    description: String?,
    exporterName: String?,
    difficulty: String?,
    itemCount: Int?, // e.g. "5 Exercises"
    typeLabel: String, // "Routine", "Program"
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = LionTheme.colors.SurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Text(
                    text = "Import $typeLabel", // Hardcoded for now, should be res
                    style = LionTypography.headlineSmall,
                    color = LionTheme.colors.TextPrimary
                )

                // Content Info Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = LionTheme.colors.Surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = title,
                            style = LionTypography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = LionTheme.colors.TextPrimary
                        )
                        
                        if (difficulty != null) {
                            Text(
                                text = difficulty, // e.g. "Advanced"
                                style = LionTypography.labelMedium,
                                color = LionTheme.colors.Primary
                            )
                        }

                        if (description != null) {
                            Text(
                                text = description,
                                style = LionTypography.bodySmall,
                                color = LionTheme.colors.TextSecondary,
                                maxLines = 3
                            )
                        }
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = LionTheme.colors.CardBorder.copy(alpha = 0.5f)
                        )
                        
                        if (exporterName != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Shared by ",
                                    style = LionTypography.labelSmall,
                                    color = LionTheme.colors.TextSecondary
                                )
                                Text(
                                    text = exporterName,
                                    style = LionTypography.labelSmall,
                                    color = LionTheme.colors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = stringResource(R.string.common_cancel),
                            color = LionTheme.colors.TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = LionTheme.colors.Primary)
                    ) {
                        Text(
                            text = "Import", // Hardcoded
                            color = LionTheme.colors.OnPrimary
                        )
                    }
                }
            }
        }
    }
}
