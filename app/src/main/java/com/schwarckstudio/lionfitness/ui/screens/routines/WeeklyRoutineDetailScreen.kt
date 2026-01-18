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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.routines.detail.*
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import java.util.Calendar

@Composable
fun WeeklyRoutineDetailScreen(
    weeklyRoutineId: String,
    viewModel: WeeklyRoutineDetailViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val uiState by viewModel.uiState.collectAsState()

    // Configure TopBar
    com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar(
        variant = com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant.Detail,
        title = stringResource(R.string.weekly_routine_detail_title),
        onBackClick = { navigator.back() },
        onMenuClick = { },
        menuItems = listOf(
            com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem(
                text = stringResource(R.string.common_delete),
                onClick = { /* TODO: Implement Delete */ },
                icon = SamsungIcons.DeleteOutline,
                color = LionTheme.colors.Error
            ),
            com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem(
                text = stringResource(R.string.common_share),
                onClick = { /* TODO: Implement Share */ },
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
    val tabs = listOf(stringResource(R.string.weekly_routine_calendar_tab), stringResource(R.string.weekly_routine_stats_tab))
    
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
            uiState.weeklyRoutine?.let { weeklyRoutine ->
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(70.dp)) // Safe area for TopBar
                        
                        // Weekly Routine Name
                        Text(
                            text = weeklyRoutine.name,
                            style = LionTypography.displaySmall,
                            color = LionTheme.colors.TextPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        
                        // Stats Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DetailStatCard(
                                label = stringResource(R.string.program_difficulty_label),
                                value = weeklyRoutine.difficulty.label,
                                icon = SamsungIcons.EnergyScore,
                                modifier = Modifier.weight(1f)
                            )
                            DetailStatCard(
                                label = stringResource(R.string.weekly_routine_days_label),
                                value = "${uiState.daysWithRoutines.count { it.routines.isNotEmpty() }}/7",
                                icon = SamsungIcons.TimeOutline,
                                modifier = Modifier.weight(1f)
                            )
                            DetailStatCard(
                                label = stringResource(R.string.weekly_routine_executions_label),
                                value = "${weeklyRoutine.executionCount}",
                                icon = SamsungIcons.Workout,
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
                                        // Statistics
                                        DetailSectionHeader(title = stringResource(R.string.weekly_routine_stats_section))
                                        
                                        // TODO: Add real statistics
                                        Text(
                                            text = stringResource(R.string.weekly_routine_stats_coming_soon),
                                            style = LionTypography.bodyMedium,
                                            color = LionTheme.colors.TextSecondary,
                                            modifier = Modifier.padding(16.dp)
                                        )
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
                        if (weeklyRoutine.isActive) {
                            StartWorkoutButton(
                                text = stringResource(R.string.weekly_routine_continue_button),
                                onClick = { 
                                    // TODO: Navigate to today's routine
                                },
                                modifier = Modifier.shadow(16.dp, RoundedCornerShape(28.dp))
                            )
                        } else {
                            StartWorkoutButton(
                                text = stringResource(R.string.weekly_routine_activate_button),
                                onClick = { 
                                    // TODO: Activate weekly routine
                                },
                                modifier = Modifier.shadow(16.dp, RoundedCornerShape(28.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}
