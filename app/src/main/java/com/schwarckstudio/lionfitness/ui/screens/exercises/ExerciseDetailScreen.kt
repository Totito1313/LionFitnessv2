package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.ui.components.exercises.*
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

@Composable
fun ExerciseDetailScreen(
    navController: Nothing? = null,
    exerciseId: String,
    isActive: Boolean = true, // Flag to control TopBar updates during AnimatedContent transitions
    viewModel: ExerciseDetailViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val exercise by viewModel.exercise.collectAsState()
    
    LaunchedEffect(exerciseId) {
        viewModel.setExerciseId(exerciseId)
    }
    
    // Tab State
    var selectedTab by remember { mutableIntStateOf(0) }

    // Configure TopBar - Only when this screen is the active target (enabled = isActive prevents race conditions)
    com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar(
        variant = com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant.Detail,
        title = "Detalles",
        subtitle = exercise?.name,
        onBackClick = { navigator.back() },
        enabled = isActive
    )

    Scaffold(
        containerColor = LionTheme.colors.Background,
        // TopBar is handled by NavHost, but we might want to ensure it's configured.
        // For now, we assume NavHost sets the Standard/Detail variant.
    ) { paddingValues ->
        exercise?.let { ex ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp), // Global horizontal padding
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(70.dp)) // Safe area for TopBar

                // 1. Media Header (Image/GIF)
                ExerciseMediaHeader(
                    imageUrl = ex.gifUrl,
                    contentDescription = ex.name
                )
                
                // Exercise Name
                Text(
                    text = ex.name,
                    style = LionTypography.displaySmall, // Bold and prominent
                    color = LionTheme.colors.TextPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 }) // Explicit initial page to clear cache
                
                LaunchedEffect(selectedTab) {
                    pagerState.animateScrollToPage(selectedTab)
                }
                LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
                    if (!pagerState.isScrollInProgress) {
                        selectedTab = pagerState.currentPage
                    }
                }

                // 2. Tabs (Info / Registro)
                ExerciseTabs(
                    selectedTabIndex = pagerState.currentPage, // Use pager state for UI feedback immediately
                    onTabSelected = { index ->
                        selectedTab = index // Trigger LaunchedEffect to scroll
                    }
                )

                // 3. Tab Content (Swipeable)
                HorizontalPager(
                    state = pagerState,
                    pageSpacing = 16.dp, // Add spacing between pages
                    verticalAlignment = Alignment.Top, // Ensure content aligns to top
                    modifier = Modifier.fillMaxWidth() // Allow Pager to size height dynamically based on content (wrapped in Column verticalScroll)
                ) { pageIndex ->
                    // Wrap content in a Box/Column to ensure it has height
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp) // Add padding here since we removed parent spacing for Pager
                    ) {
                        when (pageIndex) {
                            0 -> { // Información Tab
                                // Stats Cards Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ExerciseStatCard(
                                        modifier = Modifier.weight(1f),
                                        label = stringResource(R.string.program_difficulty_label),
                                        value = stringResource(R.string.difficulty_intermediate) // Dynamic data pending
                                    )
                                    ExerciseStatCard(
                                        modifier = Modifier.weight(1f),
                                        label = stringResource(R.string.exercise_equipment),
                                        value = ex.equipment.capitalize()
                                    )
                                }
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ExerciseStatCard(
                                        modifier = Modifier.weight(1f),
                                        label = stringResource(R.string.exercise_target_muscle),
                                        value = ex.target.capitalize()
                                    )
                                    ExerciseStatCard(
                                        modifier = Modifier.weight(1f),
                                        label = stringResource(R.string.exercise_secondary_muscles),
                                        value = if (ex.secondaryMuscles.isNotEmpty()) ex.secondaryMuscles.first().capitalize() else "-"
                                    )
                                }
                                
                                // Instructions Section
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(LionTheme.colors.CardBackground, androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
                                        .padding(24.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.exercise_instructions),
                                        style = LionTypography.titleLarge,
                                        color = LionTheme.colors.TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    
                                    ex.instructions.forEachIndexed { index, instruction ->
                                        ExerciseInstructionItem(
                                            stepNumber = index + 1,
                                            instruction = instruction
                                        )

                                    }
                                }
                                Spacer(modifier = Modifier.height(30.dp)) // Bottom padding
                            }
                            1 -> { // Registro Tab
                                // Summary Stats Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ExerciseSummaryStat(
                                        modifier = Modifier.weight(1f),
                                        icon = SamsungIcons.WeightScale,
                                        iconTint = Color(0xFFFBC02D),
                                        iconBg = Color(0xFFFFF9C4),
                                        value = "32 kg",
                                        label = stringResource(R.string.exercise_1rm_est)
                                    )
                                    ExerciseSummaryStat(
                                        modifier = Modifier.weight(1f),
                                        icon = SamsungIcons.TimeOutline,
                                        iconTint = Color(0xFF42A5F5),
                                        iconBg = Color(0xFFE3F2FD),
                                        value = "142",
                                        label = stringResource(R.string.exercise_total_sets)
                                    )
                                    ExerciseSummaryStat(
                                        modifier = Modifier.weight(1f),
                                        icon = SamsungIcons.EnergyScore,
                                        iconTint = Color(0xFF66BB6A), // Using Green for vol
                                        iconBg = Color(0xFFE8F5E9),
                                        value = "1,200 kg",
                                        label = stringResource(R.string.exercise_vol_max)
                                    )
                                }
                                
                                // Progress Chart
                                ExerciseProgressChart()
                                
                                // History List
                                Text(
                                    text = stringResource(R.string.routine_history_section),
                                    style = LionTypography.bodyLarge,
                                    color = LionTheme.colors.TextPrimary,
                                    modifier = Modifier.padding(start = 8.dp, top = 8.dp)
                                )
                                
                                // Mock History Items
                                ExerciseHistoryItem("05 Feb", "4 Series x 7 Reps", "35 kg")
                                ExerciseHistoryItem("02 Feb", "4 Series x 6 Reps", "35 kg")
                                ExerciseHistoryItem("26 Ene", "3 Series x 10 Reps", "30 kg")
                                ExerciseHistoryItem("22 Ene", "3 Series x 8 Reps", "30 kg")
                                
                                Spacer(modifier = Modifier.height(30.dp)) // Bottom padding
                            }
                        }
                    }
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            CircularProgressIndicator(color = LionTheme.colors.Primary)
        }
    }
}

// Helper extension for simple capitalization if needed
private fun String.capitalize(): String {
    return this.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}
