package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseItem
import com.schwarckstudio.lionfitness.ui.components.navigation.ContextualNavBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ContextualOption
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.components.navigation.advancedShadow
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

object SamsungIcons {
    const val List = "M19.875 17.6933C20.289 17.6933 20.625 18.0294 20.625 18.4433C20.625 18.8584 20.289 19.1933 19.875 19.1933H10.125C9.711 19.1933 9.375 18.8584 9.375 18.4433C9.375 18.0294 9.711 17.6933 10.125 17.6933H19.875ZM6.125 17.6933C6.539 17.6933 6.875 18.0294 6.875 18.4433C6.875 18.8584 6.539 19.1933 6.125 19.1933H4.125C3.711 19.1933 3.375 18.8584 3.375 18.4433C3.375 18.0294 3.711 17.6933 4.125 17.6933H6.125ZM19.875 11.25C20.289 11.25 20.625 11.5861 20.625 12C20.625 12.415 20.289 12.75 19.875 12.75H10.125C9.711 12.75 9.375 12.415 9.375 12C9.375 11.5861 9.711 11.25 10.125 11.25H19.875ZM6.125 11.25C6.539 11.25 6.875 11.5861 6.875 12C6.875 12.415 6.539 12.75 6.125 12.75H4.125C3.711 12.75 3.375 12.415 3.375 12C3.375 11.5861 3.711 11.25 4.125 11.25H6.125ZM19.875 4.8067C20.289 4.8067 20.625 5.1427 20.625 5.5567C20.625 5.9707 20.289 6.3067 19.875 6.3067H10.125C9.711 6.3067 9.375 5.9707 9.375 5.5567C9.375 5.1427 9.711 4.8067 10.125 4.8067H19.875ZM6.125 4.8067C6.539 4.8067 6.875 5.1427 6.875 5.5567C6.875 5.9707 6.539 6.3067 6.125 6.3067H4.125C3.711 6.3067 3.375 5.9707 3.375 5.5567C3.375 5.1427 3.711 4.8067 4.125 4.8067H6.125Z"
    const val Profile = "M12 10.362C13.86 10.362 15.369 8.854 15.369 6.994C15.369 5.133 13.86 3.625 12 3.625C10.14 3.625 8.63102 5.133 8.63102 6.994C8.63102 8.854 10.14 10.362 12 10.362ZM12 12.359C8.76702 12.359 6.14502 14.795 6.14502 17.42V18.627C7.82902 19.73 9.84002 20.375 12 20.375C14.16 20.375 16.171 19.73 17.855 18.627V17.42C17.855 14.795 15.233 12.359 12 12.359Z"
}

// Removed navController param
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisesScreen(
    navController: Nothing? = null, // Deprecated param kept for ABI if needed, but unused. Ideally removed.
    // Actually we should remove it to prevent misuse.
    // If I remove it, calls in NavHost (which I already updated) are fine.
    isSelectionMode: Boolean = false,
    isActive: Boolean = true, // Flag to control TopBar updates during AnimatedContent transitions
    viewModel: ExercisesViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val uiState by viewModel.uiState.collectAsState()
    
    // Tab State: 0 = Global Exercises, 1 = User Exercises
    var currentTab by remember { mutableIntStateOf(0) }
    val hazeState = remember { HazeState() }
    
    // FAB State
    val userExercisesListState = rememberLazyListState()
    val isScrollingUp by userExercisesListState.isScrollingUp()
    val isFabVisible = currentTab == 1 && isScrollingUp

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize().haze(state = hazeState)) {
        // Content Switching
        when (currentTab) {
            0 -> GlobalExercisesList(
                viewModel = viewModel,
                uiState = uiState,
                isSelectionMode = isSelectionMode,
                isActive = isActive
            )
            1 -> UserExercisesScreen(
                uiState = uiState,
                listState = userExercisesListState
            )
        }
        
        // Animated Floating Action Button
        val fabAlpha by animateFloatAsState(targetValue = if (isFabVisible) 1f else 0f, label = "fabAlpha")
        val fabOffsetY by animateDpAsState(targetValue = if (isFabVisible) 0.dp else 50.dp, label = "fabOffsetY")

        if (isFabVisible || fabAlpha > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 84.dp, end = 10.dp)
                    .offset(y = fabOffsetY)
                    .alpha(fabAlpha)
            ) {
                Box(modifier = Modifier.padding(6.dp)) {
                    FloatingActionButton(
                        onClick = { navigator.navigate(Screen.CreateCustomExercise) },
                        containerColor = LionTheme.colors.Primary,
                        contentColor = LionTheme.colors.OnPrimary,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.exercises_create_custom))
                    }
                }
            }
        }

        }

        // Contextual Navigation Bar (Pinned to bottom)
        ContextualNavBar(
            hazeState = hazeState,
            currentOption = currentTab,
            options = listOf(
                ContextualOption(iconPath = SamsungIcons.List, label = stringResource(R.string.exercises_all_filter)),
                ContextualOption(iconPath = SamsungIcons.Profile, label = stringResource(R.string.exercises_custom_title))
            ),
            onOptionSelected = { currentTab = it },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp, end = 16.dp)
                // Offset to compensate for the 20.dp internal shadow padding (layout inflation)
                .offset(x = 20.dp, y = 20.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GlobalExercisesList(
    viewModel: ExercisesViewModel,
    uiState: ExercisesUiState,
    isSelectionMode: Boolean,
    isActive: Boolean = true
) {
    val navigator = LocalNavigator.current
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    
    // Persistent State from ViewModel
    val isSearchActive by viewModel.isSearchActive.collectAsState()
    val showFilters by viewModel.showFilters.collectAsState()
    
    // Smart Persistence Cleanup
    DisposableEffect(Unit) {
        onDispose {
            // We can't access navigator.currentScreen directly here easily for checking NEXT screen in onDispose in strict Compose way
            // But we know 'onDispose' runs when this composable leaves the composition.
            // CAUTION: Compose navigation logic usually keeps the screen in stack. 
            // If we want to clear ONLY when leaving the logical flow, we need to know where we are going.
            // However, the requirement is "only remember when going to Detail and back".
            // Since we persist in ViewModel (which is scoped to Graph/Activity usually), the state stays.
            // We need to clear if we are NOT going to detail.
            // Ideally, we clear when `ExercisesScreen` is popped from backstack, NOT when pushed to background.
            // But checking that is tricky without lifecycle observer.
            // ALTERNATIVE: Clear state when entering from a "non-detail" screen? No, ViewModel is reused.
            // SIMPLEST: Let the NavHost handle the reset or check the destination? 
            // LETS TRY: Checking if we are navigating forward to Detail or Back.
            // Actually, simply clearing in 'LaunchedEffect' of the ENTRY might be easier if we know where we came from.
            // But standard pattern: We keep state active. When User hits "Back" from Exercises List (to Home), we allow it to die.
            // ViewModel scopes normally handle this if scoped to the Screen destination. But Hilt VM is usually scoped to NavGraph.
            // Assuming Hilt VM is scoped to the @HiltViewModel which is usually Fragment/Activity or NavGraph.
            // If scoped to the destination, it dies automatically. If scoped to Activity, it lives.
            // Let's assume it lives. We will implement manual reset on "Back" click in TopBar? 
            // The user said: "reset... when I exit the exercises list screen".
            // So onBackClick -> resetPersistence() then navigator.back().
        }
    }
    
    // Reset persistence if we navigate BACK (handled in TopBar mainly) or if we switch tabs? 
    // The user "me salgo de la pantalla" implies leaving the screen.
    
    val language = uiState.language
    val topBarState = LocalTopBarState.current

    val distinctTargets by viewModel.distinctTargets.collectAsState()
    val allLabel = if (language == "es") "Todos" else "All"
    
    val filterOptions = remember(distinctTargets, language) {
        val options = mutableListOf<Pair<String, String?>>()
        options.add(allLabel to null)
        distinctTargets.forEach { target ->
            val displayName = target.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            options.add(displayName to target)
        }
        options.toList()
    }
    
    // Selection State
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    
    // Playback State (Only one playing at a time)
    var playingExerciseId by remember { mutableStateOf<String?>(null) }
    
    // Title resolved here (Composable context)
    val addLabel = stringResource(R.string.common_add)
    val exercisesTitle = stringResource(R.string.exercises_title)
    
    // Handle Done Action
    val onDoneClick = {
        val selectedExercises = uiState.exercises.filter { it.id in selectedIds }
        com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager.setResult(selectedExercises)
        navigator.back()
    }

    // Only update TopBar when this screen is the active target (prevents race conditions during AnimatedContent transitions)
    SideEffect {
        if (isActive) {
            topBarState.update(
                variant = TopBarVariant.Standard,
                title = if (isSelectionMode) "$addLabel (${selectedIds.size})" else exercisesTitle,
                isVisible = true,
                // Custom Back Handler to Reset State
                onBackClick = { 
                    viewModel.resetPersistence()
                    navigator.back() 
                },
                
                // Search Logic
                onSearchClick = if (!isSearchActive) { { viewModel.setSearchActive(true) } } else null,
                
                // Action Logic (Filter or Done)
                rightIcon = if (isSelectionMode) com.schwarckstudio.lionfitness.R.drawable.ic_samsung_save else com.schwarckstudio.lionfitness.R.drawable.ic_samsung_filter,
                rightIconVector = if (isSelectionMode) androidx.compose.material.icons.Icons.Default.Check else null,
                onActionClick = if (isSelectionMode) onDoneClick else { { viewModel.setShowFilters(!showFilters) } },
                onFilterClick = if (isSelectionMode) { { viewModel.setShowFilters(!showFilters) } } else null
            )
        }
    }

    // LIST State Persistence
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = viewModel.scrollIndex,
        initialFirstVisibleItemScrollOffset = viewModel.scrollOffset
    )
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (index, offset) ->
                viewModel.updateScrollState(index, offset)
                val scrollOffset = if (index > 0) 1000f else offset.toFloat()
                topBarState.scrollOffset = scrollOffset
            }
    }
    
    // CHIP State Persistence
    val chipsState = rememberLazyListState(
        initialFirstVisibleItemIndex = viewModel.chipScrollIndex,
        initialFirstVisibleItemScrollOffset = viewModel.chipScrollOffset
    )
    LaunchedEffect(chipsState) {
        snapshotFlow { chipsState.firstVisibleItemIndex to chipsState.firstVisibleItemScrollOffset }
            .collect { (idx, off) -> viewModel.updateChipScrollState(idx, off) }
    }

    // Dynamic Content Padding for Apple-Style Expansion
    val targetPadding = 120.dp
    
    val animatedPadding by animateDpAsState(
        targetValue = targetPadding,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow), // Smooth spring
        label = "ListPaddingAnimation"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = animatedPadding, bottom = 100.dp)
        ) {
            // Exercise List Header
            item {
                 if (!uiState.isLoading) {
                     Text(
                         text = if (isSearchActive || selectedFilter != null) "${uiState.exercises.size} Resultados" else if (language == "es") "Todos los ejercicios" else "All Exercises",
                         style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                         color = LionTheme.colors.TextSecondary,
                         modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp, top = 8.dp)
                     )
                 }
            }
            
            if (uiState.isLoading) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                items(
                    items = uiState.exercises,
                    key = { it.id },
                    contentType = { "exercise" }
                ) { exercise ->
                    val isSelected = exercise.id in selectedIds
                    ExerciseItem(
                        exercise = exercise,
                        isSelectionMode = isSelectionMode,
                        isSelected = isSelected,
                        isPlaying = exercise.id == playingExerciseId,
                        onPlayToggle = { shouldPlay ->
                             playingExerciseId = if (shouldPlay) exercise.id else null
                        },
                        onClick = { 
                            if (isSelectionMode) {
                                selectedIds = if (isSelected) selectedIds - exercise.id else selectedIds + exercise.id
                            } else {
                                navigator.navigate(Screen.ExerciseDetail(exercise.id)) 
                            }
                        },
                        onActionClick = {
                            if (isSelectionMode) {
                                selectedIds = if (isSelected) selectedIds - exercise.id else selectedIds + exercise.id
                            } else {
                                navigator.navigate(Screen.ExerciseDetail(exercise.id))
                            }
                        }
                    )
                }
            }
        }
        
        // Floating Header Area (Search + Filters)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 110.dp) // Offset to sit below standard header
                .fillMaxWidth()
                .zIndex(1f) // Ensure it floats ON TOP
        ) {
            // Search Bar Area
            // Search Bar Area (Expanding Space + Fade In)
            val searchBarHeight by animateDpAsState(
                targetValue = if (isSearchActive) 100.dp else 0.dp, // Adjust based on actual height needed (input + padding)
                animationSpec = tween(300)
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(searchBarHeight)
                        .graphicsLayer { clip = true } // Clip the space so chips slide smoothly
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isSearchActive,
                        enter = fadeIn(tween(300)),
                        exit = fadeOut(tween(300))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                // Increasing vertical padding to prevent top/bottom shadow clipping
                                .padding(horizontal = 16.dp, vertical = 24.dp)
                                .advancedShadow(
                                    color = LionTheme.colors.ShadowColor,
                                    alpha = 0.2f,
                                    cornersRadius = 50.dp,
                                    shadowBlurRadius = 15.dp,
                                    offsetY = 4.dp
                                )
                                .background(LionTheme.colors.CardBackground, CircleShape)
                                .clip(CircleShape)
                        ) {
                            TextField(
                                value = searchQuery,
                                onValueChange = viewModel::onSearchQueryChanged,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { 
                                    Text(
                                        stringResource(R.string.exercises_search_hint), 
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = LionTheme.colors.TextSecondary
                                    ) 
                                },
                                leadingIcon = { 
                                    Icon(
                                        Icons.Default.Search, 
                                        contentDescription = null, 
                                        tint = LionTheme.colors.TextSecondary
                                    ) 
                                },
                                trailingIcon = {
                                    IconButton(onClick = {
                                        viewModel.onSearchQueryChanged("")
                                        viewModel.setSearchActive(false)
                                    }) {
                                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.common_close), tint = LionTheme.colors.TextSecondary)
                                    }
                                },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    cursorColor = LionTheme.colors.Primary,
                                    focusedTextColor = LionTheme.colors.TextPrimary,
                                    unfocusedTextColor = LionTheme.colors.TextPrimary
                                )
                            )
                        }
                    }
                }
            }

            // Filters
            AnimatedVisibility(
                visible = showFilters,
                enter = fadeIn(animationSpec = tween(300)),
                exit = fadeOut(animationSpec = tween(300)),
                modifier = Modifier.graphicsLayer(clip = false)
            ) {
                LazyRow(
                    state = chipsState, // Apply Persistent State
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.graphicsLayer(clip = false)
                ) {
                    items(filterOptions) { (label, value) ->
                        val isSelected = selectedFilter == value
                        
                        val bgColor by animateColorAsState(
                            targetValue = if (isSelected) LionTheme.colors.Primary else LionTheme.colors.CardBackground, 
                            animationSpec = tween(durationMillis = 300),
                            label = "chipBg"
                        )
                        val contentColor by animateColorAsState(
                            targetValue = if (isSelected) LionTheme.colors.OnPrimary else LionTheme.colors.TextSecondary, 
                            animationSpec = tween(durationMillis = 300),
                            label = "chipContent"
                        )
                        
                        val shadowBlur = if (isSelected) 15.dp else 8.dp
                        val shadowAlpha = if (isSelected) 0.25f else 0.15f

                        Box(
                            modifier = Modifier
                                .advancedShadow(
                                    color = LionTheme.colors.ShadowColor,
                                    alpha = shadowAlpha,
                                    cornersRadius = 50.dp,
                                    shadowBlurRadius = shadowBlur,
                                    offsetY = 4.dp
                                )
                                .background(bgColor, CircleShape)
                                .clip(CircleShape)
                                .clickable {
                                    val newValue = if (isSelected) null else value
                                    viewModel.onFilterSelected(newValue)
                                }
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label, 
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), 
                                color = contentColor
                            )
                        }
                    }
                }
            }
        }
    }
}
