package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TrashBinScreen(
    viewModel: TrashBinViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LionTheme.colors
    val spacing = Spacing

    LaunchedEffect(Unit) {
        viewModel.loadDeletedItems()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.Background)
            .padding(horizontal = spacing.screenHorizontal)
            .padding(top = 90.dp) // TopBar offset
    ) {
        // Header Stats
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${uiState.totalItems} elementos eliminados",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.TextSecondary
            )
            
            if (uiState.totalItems > 0) {
                TextButton(
                    onClick = { viewModel.emptyTrash() }
                ) {
                    Text(
                        text = "Vaciar papelera",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.AccentRed
                    )
                }
            }
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.Primary)
            }
        } else if (uiState.totalItems == 0) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "🗑️",
                        fontSize = 48.sp
                    )
                    Spacer(modifier = Modifier.height(spacing.md))
                    Text(
                        text = "La papelera está vacía",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.TextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                // Routines Section
                if (uiState.deletedRoutines.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Rutinas (${uiState.deletedRoutines.size})")
                    }
                    items(uiState.deletedRoutines, key = { it.id }) { routine ->
                        DeletedItemCard(
                            name = routine.name,
                            deletedAt = routine.deletedAt,
                            onRestore = { viewModel.restoreRoutine(routine.id) },
                            onPermanentDelete = { viewModel.permanentlyDeleteRoutine(routine.id) }
                        )
                    }
                }
                
                // Weekly Routines Section
                if (uiState.deletedWeeklyRoutines.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Rutinas Semanales (${uiState.deletedWeeklyRoutines.size})")
                    }
                    items(uiState.deletedWeeklyRoutines, key = { it.id }) { weeklyRoutine ->
                        DeletedItemCard(
                            name = weeklyRoutine.name,
                            deletedAt = weeklyRoutine.deletedAt,
                            onRestore = { viewModel.restoreWeeklyRoutine(weeklyRoutine.id) },
                            onPermanentDelete = { viewModel.permanentlyDeleteWeeklyRoutine(weeklyRoutine.id) }
                        )
                    }
                }
                
                // Programs Section
                if (uiState.deletedPrograms.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Programas (${uiState.deletedPrograms.size})")
                    }
                    items(uiState.deletedPrograms, key = { it.id }) { program ->
                        DeletedItemCard(
                            name = program.name,
                            deletedAt = program.deletedAt,
                            onRestore = { viewModel.restoreProgram(program.id) },
                            onPermanentDelete = { viewModel.permanentlyDeleteProgram(program.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val colors = LionTheme.colors
    
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = colors.TextSecondary,
        modifier = Modifier.padding(vertical = Spacing.sm)
    )
}

@Composable
private fun DeletedItemCard(
    name: String,
    deletedAt: Long?,
    onRestore: () -> Unit,
    onPermanentDelete: () -> Unit
) {
    val colors = LionTheme.colors
    
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val formattedDate = deletedAt?.let { dateFormat.format(Date(it)) } ?: "Fecha desconocida"
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = colors.CardBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Eliminado: $formattedDate",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.TextSecondary
                )
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                TextButton(onClick = onRestore) {
                    Text(
                        text = "Restaurar",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.Primary
                    )
                }
                TextButton(onClick = onPermanentDelete) {
                    Text(
                        text = "Eliminar",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.AccentRed
                    )
                }
            }
        }
    }
}

