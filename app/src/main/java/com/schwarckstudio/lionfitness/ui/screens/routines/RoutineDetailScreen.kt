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

@Composable
fun RoutineDetailScreen(
    routineId: String,
    isActive: Boolean = true,
    viewModel: RoutineDetailViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val uiState by viewModel.uiState.collectAsState()
    
    val shareState by viewModel.shareState.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    // Handle Share State with Toast for errors
    LaunchedEffect(shareState) {
        when (shareState) {
            is com.schwarckstudio.lionfitness.data.model.Resource.Error -> {
                val errorMessage = (shareState as com.schwarckstudio.lionfitness.data.model.Resource.Error).message
                android.widget.Toast.makeText(context, "Error: $errorMessage", android.widget.Toast.LENGTH_LONG).show()
                viewModel.clearShareState()
            }
            else -> { /* Handled below in UI */ }
        }
    }

    // QR Dialog - shown when shareState is Success
    if (shareState is com.schwarckstudio.lionfitness.data.model.Resource.Success) {
        val qrBitmap = (shareState as com.schwarckstudio.lionfitness.data.model.Resource.Success).data
        com.schwarckstudio.lionfitness.ui.components.dialogs.QrCodeDialog(
            qrBitmap = qrBitmap,
            onDismiss = { viewModel.clearShareState() }
        )
    }
    
    // Loading overlay
    if (shareState is com.schwarckstudio.lionfitness.data.model.Resource.Loading) {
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
        subtitle = "Rutina Individual",
        onBackClick = { navigator.back() },
        onMenuClick = { }, // Activates the menu button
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
                onClick = { viewModel.shareRoutine(routineId) },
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
                        
                        // Hero Section with gradient and tags
                        val tags = buildList {
                            if (routine.isAiCreated) add(DetailTag.AI_CREATED)
                            if (routine.isImported) add(DetailTag.IMPORTED)
                        }
                        
                        DetailHeroSection(
                            title = routine.name,
                            subtitle = "${routine.suggestedDuration / 60000} min • ${uiState.exercises.size} ejercicios",
                            difficulty = routine.difficulty,
                            tags = tags,
                            imageUrl = routine.imageUrl,
                            accentColor = LionTheme.colors.Primary
                        )



                        if (!routine.description.isNullOrBlank()) {
                            ExpandableText(
                                text = routine.description,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        
                        // Stats Row (expanded with more stats)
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
                                label = "Series",
                                value = "${uiState.totalSets}",
                                icon = SamsungIcons.Workout,
                                modifier = Modifier.weight(1f)
                            )
                            DetailStatCard(
                                label = "Calorías",
                                value = "~${uiState.estimatedCalories}",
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
                                        // Exercises list
                                        DetailSectionHeader(title = stringResource(R.string.routine_exercises_section, uiState.exercises.size))
                                        
                                        uiState.exercises.forEach { detailUiModel ->
                                            RoutineDetailExerciseCard(
                                                uiModel = detailUiModel,
                                                onClick = { 
                                                    navigator.navigate(Screen.ExerciseDetail(detailUiModel.exercise.id))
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

                                        // Used In Section
                                        if (uiState.usedIn.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(16.dp))
                                            DetailSectionHeader(title = "Usado En (Rutinas Semanales)")
                                            
                                            uiState.usedIn.forEach { parent ->
                                                Card(
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                                    colors = CardDefaults.cardColors(containerColor = LionTheme.colors.SurfaceVariant),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(16.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = SamsungIcons.Calendar, // Or appropriate icon
                                                            contentDescription = null,
                                                            tint = LionTheme.colors.Primary,
                                                            modifier = Modifier.size(24.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(12.dp))
                                                        Text(
                                                            text = parent.name,
                                                            style = LionTypography.bodyLarge,
                                                            color = LionTheme.colors.TextPrimary
                                                        )
                                                    }
                                                }
                                            }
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
