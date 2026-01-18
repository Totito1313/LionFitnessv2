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

@Composable
fun RoutineDetailScreen(
    routineId: String,
    viewModel: RoutineDetailViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val uiState by viewModel.uiState.collectAsState()
    
    // Configure TopBar
    com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar(
        variant = com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant.Detail,
        title = stringResource(R.string.routine_detail_title),
        onBackClick = { navigator.back() },
        onMenuClick = { }, // Activates the menu button
        menuItems = listOf(
            com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem(
                text = stringResource(R.string.common_delete),
                onClick = { /* TODO: Implement Delete */ },
                icon = SamsungIcons.DeleteOutline, // Previously DeleteOutline but using SamsungIcons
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
    
    LaunchedEffect(routineId) {
        viewModel.loadRoutine(routineId)
    }
    
    // Tab State
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(stringResource(R.string.routine_exercises_tab), stringResource(R.string.routine_history_tab))
    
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
            uiState.routine?.let { routine ->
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
                        
                        // Routine Name
                        Text(
                            text = routine.name,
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
                                label = stringResource(R.string.routine_duration_label),
                                value = "${routine.suggestedDuration / 60000} min",
                                icon = SamsungIcons.TimeOutline,
                                modifier = Modifier.weight(1f)
                            )
                            DetailStatCard(
                                label = stringResource(R.string.routine_level_label),
                                value = routine.difficulty.label,
                                icon = SamsungIcons.EnergyScore,
                                modifier = Modifier.weight(1f)
                            )
                            DetailStatCard(
                                label = stringResource(R.string.routine_exercises_label),
                                value = "${uiState.exercises.size}",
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
                                        // Exercises list
                                        DetailSectionHeader(title = stringResource(R.string.routine_exercises_section, uiState.exercises.size))
                                        
                                        uiState.exercises.forEach { detail ->
                                            ExercisePreviewItem(
                                                name = detail.exercise.name,
                                                sets = detail.sets,
                                                reps = detail.reps,
                                                onClick = { 
                                                    navigator.navigate(Screen.ExerciseDetail(detail.exercise.id))
                                                }
                                            )
                                        }
                                        
                                        if (uiState.exercises.isEmpty()) {
                                            Text(
                                                text = stringResource(R.string.routine_no_exercises),
                                                style = LionTypography.bodyMedium,
                                                color = LionTheme.colors.TextSecondary,
                                                modifier = Modifier.padding(16.dp)
                                            )
                                        }
                                    }
                                    1 -> {
                                        // History/Records
                                        DetailSectionHeader(title = stringResource(R.string.routine_history_section))
                                        
                                        // TODO: Load real history data
                                        Text(
                                            text = stringResource(R.string.routine_no_history),
                                            style = LionTypography.bodyMedium,
                                            color = LionTheme.colors.TextSecondary,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(100.dp)) // Bottom padding for FAB
                    }
                    
                    // Floating Start Workout Button
                    StartWorkoutButton(
                        onClick = { 
                            navigator.navigate(Screen.ActiveWorkout(routineId))
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 32.dp, start = 16.dp, end = 16.dp)
                            .shadow(16.dp, RoundedCornerShape(28.dp))
                    )
                }
            }
        }
    }
}
