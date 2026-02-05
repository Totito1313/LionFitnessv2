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
import androidx.compose.foundation.clickable
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import java.util.Calendar

@Composable
fun WeeklyRoutineDetailScreen(
    weeklyRoutineId: String,
    isActive: Boolean = true,
    viewModel: WeeklyRoutineDetailViewModel = hiltViewModel()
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
        subtitle = "Rutina Semanal",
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
                onClick = { viewModel.shareWeeklyRoutine(weeklyRoutineId) },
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
    
    LaunchedEffect(weeklyRoutineId) {
        viewModel.loadWeeklyRoutine(weeklyRoutineId)
    }
    
    // Get current day of week (0 = Monday in our system)
    val todayIndex = remember {
        val calendar = Calendar.getInstance()
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        // Convert Sunday=1...Saturday=7 to Monday=0...Sunday=6
        when (dayOfWeek) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }
    
    // Tab State
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(stringResource(R.string.weekly_routine_calendar_tab), stringResource(R.string.program_progress_tab))
    
    val hazeState = remember { HazeState() }
    var showExecutionDetailDialog by remember { mutableStateOf<com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineExecutionEntity?>(null) }

    Scaffold(
        containerColor = LionTheme.colors.Background
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = LionTheme.colors.Primary)
            }
        } else if (uiState.error != null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = uiState.error ?: stringResource(R.string.common_error),
                    style = LionTypography.bodyLarge,
                    color = LionTheme.colors.Error
                )
            }
        } else {
            uiState.weeklyRoutine?.let { weeklyRoutine ->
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
                            if (weeklyRoutine.isAiCreated) add(DetailTag.AI_CREATED)
                            if (weeklyRoutine.isImported) add(DetailTag.IMPORTED)
                            if (weeklyRoutine.isActive) add(DetailTag.IN_USE)
                        }
                        
                        DetailHeroSection(
                            title = weeklyRoutine.name,
                            subtitle = "${uiState.daysWithRoutines.count { it.routines.isNotEmpty() }} días • ${uiState.totalRoutines} rutinas",
                            difficulty = weeklyRoutine.difficulty,
                            tags = tags,
                            imageUrl = weeklyRoutine.imageUrl,
                            accentColor = LionTheme.colors.AccentBlue
                        )



                        if (!weeklyRoutine.description.isNullOrBlank()) {
                            ExpandableText(
                                text = weeklyRoutine.description,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        
                        // Stats Row (expanded)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DetailStatCard(
                                label = "Días",
                                value = "${uiState.daysWithRoutines.count { it.routines.isNotEmpty() }}/7",
                                icon = SamsungIcons.TimeOutline,
                                modifier = Modifier.weight(1f)
                            )
                            DetailStatCard(
                                label = "Tiempo",
                                value = "${uiState.totalTime / 60000} min",
                                icon = SamsungIcons.Workout,
                                modifier = Modifier.weight(1f)
                            )
                            DetailStatCard(
                                label = "Balance",
                                value = "${(uiState.compositionQuality * 100).toInt()}%",
                                icon = SamsungIcons.EnergyScore,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        
                        // Muscle Focus Radar Chart
                        if (uiState.muscleFocus.isNotEmpty()) {
                            MuscleFocusRadarCard(
                                muscleFocus = uiState.muscleFocus,
                                title = stringResource(R.string.routine_muscle_focus_title)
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
                                        // Calendar/Schedule
                                        DetailSectionHeader(title = stringResource(R.string.weekly_routine_calendar_section))
                                        
                                        uiState.daysWithRoutines.forEach { dayWithRoutines ->
                                            DayScheduleItem(
                                                dayName = dayWithRoutines.dayName,
                                                routineName = if (dayWithRoutines.routines.isNotEmpty()) dayWithRoutines.routines.joinToString(" + ") { it.name } else null,
                                                isToday = dayWithRoutines.dayIndex == todayIndex,
                                                onClick = {
                                                    dayWithRoutines.routines.firstOrNull()?.let { routine ->
                                                        navigator.navigate(Screen.RoutineDetail(routine.id))
                                                    }
                                                }
                                            )
                                        }
                                    }
                                    1 -> {
                                        // History (formerly Stats)
                                        DetailSectionHeader(title = stringResource(R.string.program_progress_section))
                                        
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
                        val todaysRoutine = uiState.daysWithRoutines.find { it.dayIndex == todayIndex }?.routines?.firstOrNull()
                        
                        StartWorkoutButton(
                            text = if (todaysRoutine != null) "Iniciar Entrenamiento" else "Día de Descanso",
                            onClick = { 
                                todaysRoutine?.let { routine ->
                                    navigator.navigate(Screen.ActiveWorkout(routine.id))
                                }
                            },
                            enabled = todaysRoutine != null,
                            modifier = Modifier.shadow(16.dp, RoundedCornerShape(28.dp))
                        )
                    }

                    // Dialog
                    if (showExecutionDetailDialog != null) {
                        com.schwarckstudio.lionfitness.ui.components.dialogs.ExecutionDetailDialog(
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
