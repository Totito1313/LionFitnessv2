package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.ui.zIndex
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.routines.detail.*
import com.schwarckstudio.lionfitness.ui.components.common.ExpandableText
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.components.dialogs.ExecutionDetailDialog
import com.schwarckstudio.lionfitness.data.local.entity.ProgramExecutionEntity
import androidx.compose.foundation.clickable
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.HazeStyle

@Composable
fun ProgramDetailScreen(
    programId: String,
    isActive: Boolean = true,
    viewModel: ProgramDetailViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val uiState by viewModel.uiState.collectAsState()

    val shareState by viewModel.shareState.collectAsState()

    if (shareState is com.schwarckstudio.lionfitness.data.model.Resource.Success) {
        val qrBitmap = (shareState as com.schwarckstudio.lionfitness.data.model.Resource.Success).data
        com.schwarckstudio.lionfitness.ui.components.dialogs.QrCodeDialog(
            qrBitmap = qrBitmap,
            onDismiss = { viewModel.clearShareState() }
        )
    } else if (shareState is com.schwarckstudio.lionfitness.data.model.Resource.Loading) {
         Box(
             modifier = Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha=0.3f)).zIndex(10f),
             contentAlignment = Alignment.Center
        ) {
             CircularProgressIndicator(color = LionTheme.colors.Primary)
        }
    }

    // Configure TopBar - Only when active (prevents race conditions during navigation transitions)
    com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar(
        variant = com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant.Detail,
        title = "Detalles",
        subtitle = "Programa",
        onBackClick = { navigator.back() },
        onMenuClick = { },
        enabled = isActive,
        menuItems = listOf(
            com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem(
                text = stringResource(R.string.common_delete),
                onClick = { /* TODO: Implement Delete */ },
                icon = SamsungIcons.DeleteOutline,
                color = LionTheme.colors.Error
            ),
            com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem(
                text = stringResource(R.string.common_share),
                onClick = { viewModel.shareProgram(programId) },
                icon = SamsungIcons.ShareOutline
            ),
            com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem(
                text = stringResource(R.string.common_edit),
                onClick = { /* TODO: Implement Edit */ },
                icon = SamsungIcons.EditOutline
            ),
             com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem(
                text = stringResource(R.string.common_favorites),
                onClick = { /* TODO: Implement Favorites */ },
                icon = SamsungIcons.StarOutline
            )
        )
    )
    
    LaunchedEffect(programId) {
        viewModel.loadProgram(programId)
    }
    
    // Tab State
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(stringResource(R.string.program_phases_tab), stringResource(R.string.program_progress_tab))
    val hazeState = remember { HazeState() }
    var showExecutionDetailDialog by remember { mutableStateOf<ProgramExecutionEntity?>(null) }
    
    Scaffold(
        containerColor = LionTheme.colors.Background
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = LionTheme.colors.Primary)
            }
        } else if (uiState.error != null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.error ?: stringResource(R.string.common_error),
                    style = LionTypography.bodyLarge,
                    color = LionTheme.colors.Error
                )
            }
        } else {
            uiState.program?.let { program ->
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .haze(state = hazeState)
                            .padding(paddingValues)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(70.dp)) // Safe area for TopBar
                        
                        // Hero Section with gradient and tags
                        val tags = buildList {
                            if (program.isAiCreated) add(DetailTag.AI_CREATED)
                            if (program.isImported) add(DetailTag.IMPORTED)
                            if (program.isActive) add(DetailTag.IN_USE)
                        }
                        
                        DetailHeroSection(
                            title = program.name,
                            subtitle = "${uiState.totalWeeks} semanas • ${uiState.phases.size} fases",
                            difficulty = program.difficulty,
                            tags = tags,
                            imageUrl = program.imageUrl,
                            accentColor = LionTheme.colors.AccentGreen
                        )



                        if (!program.description.isNullOrBlank()) {
                            ExpandableText(
                                text = program.description,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        
                        // Progress Bar
                        val currentWeek = if (program.isActive && program.startDate > 0) {
                            ((System.currentTimeMillis() - program.startDate) / (7L * 24 * 60 * 60 * 1000)).toInt().coerceIn(1, uiState.totalWeeks)
                        } else {
                            0
                        }
                        val progress = if (uiState.totalWeeks > 0) currentWeek.toFloat() / uiState.totalWeeks.toFloat() else 0f
                        
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (program.isActive) "Semana $currentWeek de ${uiState.totalWeeks}" else "No iniciado",
                                    style = LionTypography.labelMedium,
                                    color = LionTheme.colors.TextSecondary
                                )
                                Text(
                                    text = "${(progress * 100).toInt()}%",
                                    style = LionTypography.labelMedium,
                                    color = if (program.isActive) LionTheme.colors.AccentGreen else LionTheme.colors.TextSecondary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .background(LionTheme.colors.SurfaceVariant, RoundedCornerShape(4.dp)),
                                color = if (program.isActive) LionTheme.colors.AccentGreen else LionTheme.colors.TextSecondary,
                                trackColor = LionTheme.colors.SurfaceVariant
                            )
                        }
                        
                        // Stats Row (expanded)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DetailStatCard(
                                label = "Duración",
                                value = "${uiState.totalWeeks} sem",
                                icon = SamsungIcons.TimeOutline,
                                modifier = Modifier.weight(1f)
                            )
                            DetailStatCard(
                                label = "Fases",
                                value = "${uiState.phases.size}",
                                icon = SamsungIcons.Workout,
                                modifier = Modifier.weight(1f)
                            )
                            DetailStatCard(
                                label = "Ejecuciones",
                                value = "${program.executionCount}",
                                icon = SamsungIcons.EnergyScore,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        
                        // Tabs
                        val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
                        
                        LaunchedEffect(selectedTab) {
                            pagerState.animateScrollToPage(selectedTab)
                        }
                        LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
                            if (!pagerState.isScrollInProgress) {
                                selectedTab = pagerState.currentPage
                            }
                        }
                        
                        DetailTabs(
                            tabs = tabs,
                            selectedTabIndex = pagerState.currentPage,
                            onTabSelected = { selectedTab = it }
                        )
                        
                        // Tab Content
                        HorizontalPager(
                            state = pagerState,
                            pageSpacing = 16.dp,
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.fillMaxWidth()
                        ) { pageIndex ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                when (pageIndex) {
                                    0 -> {
                                        // Phases list with weekly routines
                                        DetailSectionHeader(title = stringResource(R.string.program_phases_section))
                                        
                                        if (uiState.phases.isEmpty()) {
                                            // Show all weekly routines directly if no phases structure
                                            DetailSectionHeader(title = stringResource(R.string.program_weekly_routines_section))
                                            uiState.program?.let { prog ->
                                                // Use weeklyRoutines from relation directly
                                            }
                                            Text(
                                                text = stringResource(R.string.program_no_phases),
                                                style = LionTypography.bodyMedium,
                                                color = LionTheme.colors.TextSecondary,
                                                modifier = Modifier.padding(16.dp)
                                            )
                                        } else {
                                            uiState.phases.forEach { phase ->
                                                PhaseDetailCard(
                                                    phaseNumber = phase.number,
                                                    phaseName = phase.name,
                                                    weekRange = phase.weekRange,
                                                    focus = phase.focus,
                                                    weeklyRoutinesCount = phase.weeklyRoutines.size,
                                                    
                                                    description = phase.description,
                                                    calories = phase.calories,
                                                    dietType = phase.dietType,
                                                    supplements = phase.supplements,
                                                    
                                                    onClick = {
                                                        // TODO: Navigate to phase detail or expand
                                                    }
                                                )
                                                
                                                // Group consecutive identical routines and show count
                                                val groupedRoutines = mutableListOf<Pair<com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity, Int>>()
                                                phase.weeklyRoutines.forEach { routine ->
                                                    val last = groupedRoutines.lastOrNull()
                                                    if (last != null && last.first.id == routine.id) {
                                                        groupedRoutines[groupedRoutines.size - 1] = last.first to (last.second + 1)
                                                    } else {
                                                        groupedRoutines.add(routine to 1)
                                                    }
                                                }
                                                
                                                // Show weekly routines with repetition count
                                                groupedRoutines.forEach { (weeklyRoutine, count) ->
                                                    val countText = if (count > 1) " (x$count)" else ""
                                                    RoutineListItem(
                                                        name = weeklyRoutine.name + countText,
                                                        subtitle = weeklyRoutine.difficulty.label,
                                                        onClick = {
                                                            navigator.navigate(Screen.WeeklyRoutineDetail(weeklyRoutine.id))
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    1 -> {
                                        // Progress
                                        DetailSectionHeader(title = stringResource(R.string.program_progress_section))
                                        
                                        // Program History
                                        if (uiState.executions.isEmpty()) {
                                            Text(
                                                text = stringResource(R.string.routine_no_history),
                                                style = LionTypography.bodyMedium,
                                                color = LionTheme.colors.TextSecondary,
                                                modifier = Modifier.padding(16.dp)
                                            )
                                        } else {
                                            uiState.executions.forEach { execution ->
                                                val statusColor = when (execution.status) {
                                                    com.schwarckstudio.lionfitness.data.model.ExecutionStatus.ACTIVE -> LionTheme.colors.AccentGreen
                                                    com.schwarckstudio.lionfitness.data.model.ExecutionStatus.COMPLETED -> LionTheme.colors.Primary
                                                    com.schwarckstudio.lionfitness.data.model.ExecutionStatus.CANCELLED -> LionTheme.colors.Error
                                                }
                                                
                                                val dateFormat = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                                                val startDateStr = dateFormat.format(java.util.Date(execution.startDate))
                                                val endDateStr = execution.endDate?.let { dateFormat.format(java.util.Date(it)) } ?: "En curso"

                                                Card(
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = LionTheme.colors.CardBackground
                                                    ),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { showExecutionDetailDialog = execution }
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(16.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column {
                                                            Text(
                                                                text = startDateStr,
                                                                style = LionTypography.bodyLarge,
                                                                color = LionTheme.colors.TextPrimary
                                                            )
                                                            Text(
                                                                text = endDateStr,
                                                                style = LionTypography.bodyMedium,
                                                                color = LionTheme.colors.TextSecondary
                                                            )
                                                        }
                                                        
                                                        Text(
                                                            text = execution.status.name,
                                                            style = LionTypography.labelMedium,
                                                            color = statusColor
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(100.dp)) // Bottom padding
                    }
                    
                    // Floating Action Button
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 32.dp, start = 16.dp, end = 16.dp)
                    ) {
                        if (program.isActive) {
                            StartWorkoutButton(
                                text = stringResource(R.string.program_continue_button),
                                onClick = { 
                                    // Navigate to current week's weekly routine
                                    // Get current week from active execution or default to 1
                                    val activeExecution = uiState.executions.find { it.status == com.schwarckstudio.lionfitness.data.model.ExecutionStatus.ACTIVE }
                                    val currentWeekNum = activeExecution?.currentWeek ?: 1
                                    val phaseIndex = if (uiState.phases.isNotEmpty() && uiState.totalWeeks > 0) {
                                        val weeksPerPhase = (uiState.totalWeeks / uiState.phases.size.coerceAtLeast(1))
                                        ((currentWeekNum - 1) / weeksPerPhase.coerceAtLeast(1)).coerceIn(0, uiState.phases.size - 1)
                                    } else 0
                                    val currentPhase = uiState.phases.getOrNull(phaseIndex)
                                    val currentRoutine = currentPhase?.weeklyRoutines?.firstOrNull()
                                    currentRoutine?.let {
                                        navigator.navigate(Screen.WeeklyRoutineDetail(it.id))
                                    }
                                },
                                modifier = Modifier.shadow(16.dp, RoundedCornerShape(28.dp))
                            )
                        } else {
                            StartWorkoutButton(
                                text = stringResource(R.string.program_start_button),
                                onClick = { 
                                    viewModel.activateProgram(programId)
                                },
                                modifier = Modifier.shadow(16.dp, RoundedCornerShape(28.dp))
                            )
                        }
                    }

                    // Dialog
                    if (showExecutionDetailDialog != null) {
                        ExecutionDetailDialog(
                            execution = showExecutionDetailDialog!!,
                            onDismiss = { showExecutionDetailDialog = null },
                            hazeState = hazeState
                        )
                    }
                }
            }
        }
    }
}
