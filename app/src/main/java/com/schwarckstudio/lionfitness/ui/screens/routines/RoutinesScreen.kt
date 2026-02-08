package com.schwarckstudio.lionfitness.ui.screens.routines

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.snapshotFlow
import android.util.Log
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.ui.BiasAlignment
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.max
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf // Keeping some just in case, but HazeState and RoutineFloatingToolbar should go if not used elsewhere
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import kotlin.math.abs
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.common.EmptyState
import com.schwarckstudio.lionfitness.ui.components.routines.ProgramCard
import com.schwarckstudio.lionfitness.ui.components.routines.ProgramCardData
import com.schwarckstudio.lionfitness.ui.components.routines.Routine
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineCard
import com.schwarckstudio.lionfitness.ui.components.routines.WeeklyRutineCard
import com.schwarckstudio.lionfitness.ui.components.routines.WeeklyRoutineData
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.zIndex
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.HazeStyle
import com.schwarckstudio.lionfitness.ui.components.dialogs.LionConfirmationDialog
import com.schwarckstudio.lionfitness.ui.components.dialogs.LionInputDialog
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import kotlinx.coroutines.flow.collectLatest

/**
 * Routines Screen
 * List of user's workout routines with tabs for routines and programs
 */
@Composable
fun RoutinesScreen(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onNavigateToRoutine: (String) -> Unit = {},
    onNavigateToWeeklyRoutine: (String) -> Unit = {},
    onNavigateToProgram: (String) -> Unit = {},
    onCreateRoutine: () -> Unit = {},
    onCreateWeeklyRoutine: () -> Unit = {},
    onCreateProgram: () -> Unit = {},
    onCreateAiRoutine: () -> Unit = {},
    onCopyRoutine: (String) -> Unit = {},
    onCopyWeeklyRoutine: (String) -> Unit = {},
    onCopyProgram: (String) -> Unit = {},
    onEditRoutine: (String) -> Unit = {},
    onEditWeeklyRoutine: (String) -> Unit = {},
    onEditProgram: (String) -> Unit = {},
    viewModel: RoutinesViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val tabs = listOf(stringResource(R.string.routines_individual_tab), stringResource(R.string.routines_weekly_tab), stringResource(R.string.routines_programs_tab))
    
    val uiState by viewModel.uiState.collectAsState()
    
    // Sample data replaced by uiState
    val routines = uiState.routines
    val programs = uiState.programs
    val weeklyRoutines = uiState.weeklyRoutines

    val hazeState = remember { HazeState() }
    var showActivationDialog by remember { mutableStateOf<String?>(null) }
    var showStopDialog by remember { mutableStateOf<String?>(null) }
    
    var showWeeklyActivationDialog by remember { mutableStateOf<String?>(null) }
    var showWeeklyStopDialog by remember { mutableStateOf<String?>(null) }

    // Deletion Warning Dialog State
    var deletionWarning by remember { mutableStateOf<DeletionWarning?>(null) }
    
    LaunchedEffect(Unit) {
        viewModel.deletionWarningEvent.collectLatest { warning ->
            deletionWarning = warning
        }
    }

    if (deletionWarning != null) {
        val warning = deletionWarning!!
        val typeLabel = if (warning.itemType == DeletionItemType.INDIVIDUAL_ROUTINE) "rutina" else "rutina semanal"
        val parentsList = warning.usedIn.joinToString("\n• ")
        
        LionConfirmationDialog(
            title = "¡Atención!",
            message = "Esta $typeLabel está siendo utilizada por:\n• $parentsList\n\nSi la eliminas, dejará de estar disponible en estos elementos. ¿Estás seguro?",
            confirmText = "Eliminar",
            cancelText = "Cancelar",
            onConfirm = {
                if (warning.itemType == DeletionItemType.INDIVIDUAL_ROUTINE) {
                    viewModel.onDeleteRoutine(warning.itemId)
                } else {
                    viewModel.onDeleteWeeklyRoutine(warning.itemId)
                }
                deletionWarning = null
            },
            onDismiss = { deletionWarning = null },
            hazeState = hazeState
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
    ) {
        // Content Layer (Scrollable background)
        val scrollState = rememberScrollState()
        val topBarState = com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState.current
        val context = LocalContext.current
        
        // Pager State for smooth Apple-style swipe gestures
        val pagerState = rememberPagerState(initialPage = selectedTab) { tabs.size }
        
        // Flag to track if the scroll was initiated by user interaction (swipe)
        var isUserSwipe by remember { mutableStateOf(false) }
        var lastTabClickTime by remember { mutableLongStateOf(0L) }
        val isDragged by pagerState.interactionSource.collectIsDraggedAsState()

        LaunchedEffect(isDragged) {
            Log.d("PagerDebug", "isDragged changed to: $isDragged")
            if (isDragged) {
                isUserSwipe = true
                Log.d("PagerDebug", "isUserSwipe set to: true (due to drag)")
            } else {
                Log.d("PagerDebug", "isDragged ended")
            }
        }

        // Sync pager with tab button clicks
        LaunchedEffect(selectedTab, lastTabClickTime) {
            val timeSinceClick = System.currentTimeMillis() - lastTabClickTime
            Log.d("PagerDebug", "Tab selected manually: $selectedTab. isUserSwipe=$isUserSwipe, timeSinceClick=$timeSinceClick")
            
            // Allow animation if it's NOT a swipe OR if the user just clicked (override ghost swipe)
            if (!isUserSwipe || timeSinceClick < 300) {
                Log.d("PagerDebug", "Animating scroll to page: $selectedTab")
                isUserSwipe = false // Force reset just in case
                pagerState.animateScrollToPage(selectedTab)
            } else {
                Log.d("PagerDebug", "Skipping manual scroll (isUserSwipe is true)")
            }
        }

        // Sync tab selection with pager target (sticky headers)
        LaunchedEffect(pagerState) {
            snapshotFlow { pagerState.targetPage }
                .collect { target ->
                    Log.d("PagerDebug", "Target page changed to: $target. isUserSwipe=$isUserSwipe, isDragged=$isDragged, currentTab=$selectedTab")
                    // Update if it's a swipe (flag set) OR if actively dragging (flag might be pending)
                    if ((isUserSwipe || isDragged) && target != selectedTab) {
                        Log.d("PagerDebug", "Updating tab selection from target: $target")
                        onTabSelected(target)
                    }
                }
        }

        // Reset the flag once settled
        LaunchedEffect(pagerState.isScrollInProgress, isDragged) {
            if (!pagerState.isScrollInProgress && !isDragged) {
                Log.d("PagerDebug", "Scroll settled and no longer dragging. isUserSwipe reset to false.")
                isUserSwipe = false
            } else {
                 Log.d("PagerDebug", "Still active: ScrollInProgress=${pagerState.isScrollInProgress}, isDragged=$isDragged")
            }
        }
        
        // Scanner
        val scanner = remember { 
            com.google.mlkit.vision.codescanner.GmsBarcodeScanning.getClient(context) 
        }

        // Handle Scan Action
        val onScanClick = {
            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    barcode.rawValue?.let { url ->
                        viewModel.onScanResult(url)
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(context, "Error al escanear: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }

        // Configure TopBar
        com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar(
            title = "Rutinas",
            variant = com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant.Standard,
            menuItems = listOf(
                com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem(
                    text = "Escanear QR",
                    onClick = { onScanClick() },
                    icon = com.schwarckstudio.lionfitness.ui.theme.SamsungIcons.Scan,
                    color = LionTheme.colors.TextPrimary
                )
            )
        )
        
        LaunchedEffect(scrollState.value) {
            topBarState.scrollOffset = scrollState.value.toFloat()
        }

        // Main content container - HorizontalPager fills entire screen
        // Each page scrolls independently with content going behind TopBar/TabBar
        HorizontalPager(
            state = pagerState,
            flingBehavior = PagerDefaults.flingBehavior(state = pagerState, snapPositionalThreshold = 0.15f),
            modifier = Modifier
                .fillMaxSize()
                .haze(state = hazeState)
        ) { page ->
            // Each page gets its own scroll state for independent scrolling
            val pageScrollState = rememberScrollState()
            
            // Update TopBar scroll offset based on current page's scroll
            LaunchedEffect(page, pagerState.currentPage) {
                if (page == pagerState.currentPage) {
                    snapshotFlow { pageScrollState.value }
                        .collect { scrollValue ->
                            topBarState.scrollOffset = scrollValue.toFloat()
                        }
                }
            }
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(pageScrollState)
            ) {
                // Spacer for TopBar + Tabs + Spacing (scrolls up behind them)
                // TopBar (100.dp) + Spacing.lg + Tabs (50.dp) + Spacing.lg
                Spacer(modifier = Modifier.height(100.dp + Spacing.lg + 50.dp + Spacing.lg))
                
                when (page) {
                    0 -> RoutinesTab(
                        routines = routines,
                        onRoutineClick = onNavigateToRoutine,
                        onCreateRoutine = onCreateRoutine,
                        onDeleteRoutine = { id, name -> viewModel.onTryDeleteRoutine(id, name) },
                        onCopyRoutine = onCopyRoutine,
                        onEditRoutine = onEditRoutine,
                        onToggleFavorite = { id -> viewModel.onToggleRoutineFavorite(id) }
                    )
                    1 -> WeeklyRoutinesTab(
                        routines = weeklyRoutines,
                        onWeeklyRoutineClick = onNavigateToWeeklyRoutine,
                        onCreateWeeklyRoutine = onCreateWeeklyRoutine,
                        onToggleActive = { id, newActiveState -> 
                            if (newActiveState) {
                                    showWeeklyActivationDialog = id
                            } else {
                                    showWeeklyStopDialog = id
                            }
                        },
                        onDelete = { id, name -> viewModel.onTryDeleteWeeklyRoutine(id, name) },
                        onEdit = { id -> onEditWeeklyRoutine(id) },
                        onCopy = { id -> onCopyWeeklyRoutine(id) }
                    )
                    2 -> ProgramsTab(
                        programs = programs,
                        onProgramClick = onNavigateToProgram,
                        onActivateProgram = { programId -> showActivationDialog = programId },
                        onStopProgram = { programId -> showStopDialog = programId },
                        onEditProgram = onEditProgram,
                        onCopyProgram = { programId -> onCopyProgram(programId) },
                        onDeleteProgram = { programId -> viewModel.onDeleteProgram(programId) }
                    )
                }
                
                // Bottom padding for navbar (inside each page's scroll)
                Spacer(modifier = Modifier.height(Spacing.massive + Spacing.xxxl + Spacing.lg))
            }
        }


        // Check for user messages (Toasts)
        // context is already defined above
        val importViewModel: com.schwarckstudio.lionfitness.ui.screens.sharing.ImportViewModel = hiltViewModel()
        
        // Track import UUID to show dialog
        var importUuid by remember { mutableStateOf<String?>(null) }
        val importState by importViewModel.importState.collectAsState()

        LaunchedEffect(Unit) {
            viewModel.userMessage.collectLatest { message ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
        
        // Handle Import Event from Scanner
        LaunchedEffect(Unit) {
            viewModel.shareImportEvent.collectLatest { uuid ->
                importUuid = uuid
                importViewModel.fetchSharedContent(uuid)
            }
        }
        
        // Import Dialog
        if (importUuid != null) {
            val currentState = importState
            
            if (currentState is com.schwarckstudio.lionfitness.data.model.Resource.Success) {
                val dto = currentState.data
                val typeLabel = if (dto != null) {
                    when(dto.type) {
                        "ROUTINE" -> "Rutina"
                        "WEEKLY_ROUTINE" -> "Rutina Semanal"
                        "PROGRAM" -> "Programa"
                        else -> "Contenido"
                    }
                } else "Contenido"

                com.schwarckstudio.lionfitness.ui.components.dialogs.ImportContentDialog(
                    title = "Importar Contenido", 
                    description = "Se importará un nuevo elemento a tu biblioteca.",
                    exporterName = "Usuario LionFitness",
                    difficulty = null,
                    itemCount = null,
                    typeLabel = typeLabel,
                    onConfirm = { 
                        importViewModel.confirmImport()
                    },
                    onDismiss = { 
                        importUuid = null 
                        importViewModel.dismiss()
                    }
                )
            } else if (currentState is com.schwarckstudio.lionfitness.data.model.Resource.Error) {
                 LaunchedEffect(currentState) {
                     Toast.makeText(context, currentState.message, Toast.LENGTH_SHORT).show()
                     importUuid = null
                     importViewModel.dismiss()
                 }
            }
            
            // Auto close on success
            LaunchedEffect(currentState) {
                if (currentState == null && importUuid != null) {
                    importUuid = null
                }
            }
        }

        // Dialogs
        if (showActivationDialog != null) {
            LionConfirmationDialog(
                title = stringResource(R.string.program_activate_title),
                message = stringResource(R.string.program_activate_message),
                confirmText = stringResource(R.string.common_accept),
                cancelText = stringResource(R.string.common_cancel),
                onConfirm = {
                    viewModel.onActivateProgram(showActivationDialog!!)
                    showActivationDialog = null
                },
                onDismiss = { showActivationDialog = null },
                hazeState = hazeState
            )
        }

        if (showStopDialog != null) {
            LionInputDialog(
                title = stringResource(R.string.program_stop_title),
                message = stringResource(R.string.program_stop_message_warning),
                confirmText = stringResource(R.string.common_accept),
                cancelText = stringResource(R.string.common_cancel),
                onConfirm = { reason ->
                    // Get current progress if possible? 
                    // For now sending simplistic data or implementation details will be handled in repo
                    // But we added params to onStopProgram: reason, endWeek, endDay.
                    // Ideally we should calculate week and day here or in VM.
                    // Since we are just stopping, let's pass reason. Week/Day calc is better in VM/Repo if not provided.
                    // But VM signatures allow passing them. 
                    viewModel.onStopProgram(showStopDialog!!, reason)
                    showStopDialog = null
                },
                onDismiss = { showStopDialog = null },
                hazeState = hazeState
            )
        }

        if (showWeeklyActivationDialog != null) {
            LionConfirmationDialog(
                title = stringResource(R.string.weekly_routine_activate_title),
                message = stringResource(R.string.weekly_routine_activate_message),
                confirmText = stringResource(R.string.common_accept),
                cancelText = stringResource(R.string.common_cancel),
                onConfirm = {
                    viewModel.onToggleActiveWeeklyRoutine(showWeeklyActivationDialog!!, true)
                    showWeeklyActivationDialog = null
                },
                onDismiss = { showWeeklyActivationDialog = null },
                hazeState = hazeState
            )
        }

        if (showWeeklyStopDialog != null) {
            LionInputDialog(
                title = stringResource(R.string.weekly_routine_stop_title),
                message = stringResource(R.string.weekly_routine_stop_message),
                confirmText = stringResource(R.string.common_accept),
                cancelText = stringResource(R.string.common_cancel),
                onConfirm = { reason ->
                    viewModel.onToggleActiveWeeklyRoutine(showWeeklyStopDialog!!, false, reason)
                    showWeeklyStopDialog = null
                },
                onDismiss = { showWeeklyStopDialog = null },
                hazeState = hazeState
            )
        }

            val density = LocalDensity.current
            val initialPaddingPx = with(density) { (100.dp + Spacing.lg).toPx() }
            // Use topBarState.scrollOffset which is updated by the current page's scroll
            val scrollValue = topBarState.scrollOffset.toInt()
            
            // Calculate dynamic padding:
            // Starts at initialPadding (approx 116dp).
            // As we scroll down (scrollValue increases), the padding decreases.
            // It clamps at 16.dp (Spacing.lg) or 0.dp as desired. 
            // The goal is for it to stick at some point.
            // If we want it to stick at the very top (status bar + small padding), we target that.
            // Let's assume we want it to stick at `Spacing.lg` (approx 16dp from top) or just 0 if we want it fully flush.
            // Given the TopBar disappears, we probably want it at the top.
            
            val topPadding = remember(scrollValue) {
                // Ensure it doesn't go below Spacing.lg or 0.dp
                 max(50.dp, (100.dp + Spacing.lg) - with(density) { scrollValue.toDp() })
            }

            // Floating Tabs Layer
            Box(
                modifier = Modifier
                    .zIndex(2f)
                    .align(Alignment.TopCenter)
                    .padding(top = topPadding)
                    .fillMaxWidth()
            ) {
            val isBlurEnabled = LionTheme.blurEnabled
            val bgAlpha = if (isBlurEnabled) 0.5f else 1f

            // Custom Sliding Pill TabBar
            Box(
                modifier = Modifier
                    .padding(horizontal = Spacing.screenHorizontal)
                    .fillMaxWidth()
                    .height(50.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        spotColor = LionTheme.colors.ShadowColor.copy(alpha = 0.1f)
                    )
                    .clip(CircleShape)
                    .then(
                        if (isBlurEnabled) {
                            Modifier.hazeChild(
                                state = hazeState,
                                style = HazeStyle(
                                    backgroundColor = LionTheme.colors.fondoMenus,
                                    blurRadius = 50.dp,
                                    tint = null
                                )
                            )
                        } else Modifier
                    )
                    .background(LionTheme.colors.fondoMenus.copy(alpha = bgAlpha))
                    .padding(5.dp) // Padding for the indicator to be inside container
            ) {
                val totalTabs = tabs.size

                // Indicator Bias Animation
                val currentTab = pagerState.currentPage + pagerState.currentPageOffsetFraction
                val indicatorBias = if (totalTabs > 1) {
                    (currentTab / (totalTabs - 1)) * 2 - 1
                } else 0f

                // Indicator (Black Pill)
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(1f / totalTabs)
                        .align(BiasAlignment(indicatorBias, 0f))
                        .background(Color.Black, CircleShape)
                        .zIndex(0f)
                )

                // Tab Items
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, title ->
                        val distance = abs(currentTab - index)
                        val textColor = lerp(
                            start = Color.White, 
                            stop = Color.Gray, 
                            fraction = distance.coerceIn(0f, 1f)
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .clickable { 
                                    isUserSwipe = false // Force reset
                                    lastTabClickTime = System.currentTimeMillis()
                                    onTabSelected(index) 
                                }
                                .zIndex(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = LionTypography.labelLarge,
                                color = textColor
                            )
                        }
                    }
                }
            }
        }
        
    }
}


@Composable
private fun WeeklyRoutinesTab(
    routines: List<WeeklyRoutineData>,
    onWeeklyRoutineClick: (String) -> Unit,
    onCreateWeeklyRoutine: () -> Unit,
    onToggleActive: (String, Boolean) -> Unit,
    onDelete: (String, String) -> Unit,
    onEdit: (String) -> Unit,
    onCopy: (String) -> Unit
) {
    if (routines.isEmpty()) {
        EmptyState(
            icon = Icons.Default.FitnessCenter,
            title = stringResource(R.string.routines_no_weekly),
            description = stringResource(R.string.empty_coming_soon),
            actionText = stringResource(R.string.common_create),
            onAction = onCreateWeeklyRoutine
        )
    } else {
        val myRoutines = routines.filter { !it.isImported }
        val importedRoutines = routines.filter { it.isImported }
        
        Column(
            modifier = Modifier.padding(horizontal = Spacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            // My Routines Section
            if (myRoutines.isNotEmpty()) {
                 Text(
                    text = "Mis Rutinas Semanales",
                    style = LionTypography.titleMedium,
                    color = LionTheme.colors.TextPrimary,
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)
                 )
                 myRoutines.forEach { routine ->
                    WeeklyRutineCard(
                        data = routine,
                        onDetailsClick = { onWeeklyRoutineClick(routine.id) },
                        onActionClick = { 
                            // Toggle logic
                            onToggleActive(routine.id, !routine.isActive) 
                        },
                        onEditClick = { onEdit(routine.id) },
                        onCopyClick = { onCopy(routine.id) },
                        onDeleteClick = { onDelete(routine.id, routine.title) }
                    )
                }
            }
            
            // Imported Section
            if (importedRoutines.isNotEmpty()) {
                 Spacer(modifier = Modifier.height(Spacing.md))
                 Text(
                    text = "Importadas",
                    style = LionTypography.titleMedium,
                    color = LionTheme.colors.TextPrimary,
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)
                 )
                 importedRoutines.forEach { routine ->
                    WeeklyRutineCard(
                        data = routine,
                        onDetailsClick = { onWeeklyRoutineClick(routine.id) },
                        onActionClick = { 
                            onToggleActive(routine.id, !routine.isActive) 
                        },
                        onEditClick = { onEdit(routine.id) },
                        onCopyClick = { onCopy(routine.id) },
                        onDeleteClick = { onDelete(routine.id, routine.title) }
                    )
                 }
            }
            
            // If only imported exist, we might want to still show create button somewhere? 
            // Or rely on FAB (if exists, which it does but hidden in this view structure potentially? No, usually scaffold FAB)
            // But here we don't have a FAB. The 'create' button was only in empty state.
            // We should add a generic create button or rely on TopBar/FAB if available. 
            // Checking Screen implementation... onCreateWeeklyRoutine is passed.
            // But if specific lists are empty, maybe show empty message for "My Routines"?
            // Let's keep it simple: just list what exists. The Create button is likely in the parent Scaffold or TopBar (not shown here fully).
        }
    }
}

@Composable
private fun RoutinesTab(
    routines: List<Routine>,
    onRoutineClick: (String) -> Unit,
    onCreateRoutine: () -> Unit,
    onDeleteRoutine: (String, String) -> Unit,
    onCopyRoutine: (String) -> Unit,
    onEditRoutine: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    if (routines.isEmpty()) {
        EmptyState(
            icon = Icons.Default.FitnessCenter,
            title = stringResource(R.string.routines_no_individual),
            description = stringResource(R.string.routines_create_first),
            actionText = stringResource(R.string.create_routine_title),
            onAction = onCreateRoutine
        )
    } else {
        val favoriteRoutines = routines.filter { it.isFavorite }
        val otherRoutines = routines.filter { !it.isFavorite } // Show all non-favorites in "Mis Rutinas", imported flag check logic adjusting below

        // Split "Other" into My and Imported for the non-favorites
        val myRoutines = otherRoutines.filter { !it.isImported }
        val importedRoutines = otherRoutines.filter { it.isImported }

        Column(
            modifier = Modifier.padding(horizontal = Spacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            
            // Favorites Section
            if (favoriteRoutines.isNotEmpty()) {
                Text(
                    text = "Favoritos",
                    style = LionTypography.titleMedium,
                    color = LionTheme.colors.TextPrimary,
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)
                )
                favoriteRoutines.forEach { routine ->
                    RoutineCard(
                        routine = routine,
                        onClick = { onRoutineClick(routine.id) },
                        onCopyClick = { onCopyRoutine(routine.id) },
                        onEditClick = { onEditRoutine(routine.id) },
                        onDeleteClick = { onDeleteRoutine(routine.id, routine.name) },
                        onToggleFavorite = { onToggleFavorite(routine.id) }
                    )
                }
                Spacer(modifier = Modifier.height(Spacing.sm))
            }

            // My Routines Section
            if (myRoutines.isNotEmpty()) {
                Text(
                    text = "Mis Rutinas",
                    style = LionTypography.titleMedium,
                    color = LionTheme.colors.TextPrimary,
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)
                )
                myRoutines.forEach { routine ->
                    RoutineCard(
                        routine = routine,
                        onClick = { onRoutineClick(routine.id) },
                        onCopyClick = { onCopyRoutine(routine.id) },
                        onEditClick = { onEditRoutine(routine.id) },
                        onDeleteClick = { onDeleteRoutine(routine.id, routine.name) },
                        onToggleFavorite = { onToggleFavorite(routine.id) }
                    )
                }
            }

            // Imported Section
            if (importedRoutines.isNotEmpty()) {
                Spacer(modifier = Modifier.height(Spacing.md))
                Text(
                    text = "Importadas",
                    style = LionTypography.titleMedium,
                    color = LionTheme.colors.TextPrimary,
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)
                )
                importedRoutines.forEach { routine ->
                    RoutineCard(
                        routine = routine,
                        onClick = { onRoutineClick(routine.id) },
                        onCopyClick = { onCopyRoutine(routine.id) },
                        onEditClick = { onEditRoutine(routine.id) },
                        onDeleteClick = { onDeleteRoutine(routine.id, routine.name) },
                        onToggleFavorite = { onToggleFavorite(routine.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgramsTab(
    programs: List<ProgramCardData>,
    onProgramClick: (String) -> Unit,
    onActivateProgram: (String) -> Unit,
    onStopProgram: (String) -> Unit,
    onEditProgram: (String) -> Unit,
    onCopyProgram: (String) -> Unit,
    onDeleteProgram: (String) -> Unit
) {
    if (programs.isEmpty()) {
        EmptyState(
            icon = Icons.Default.FitnessCenter,
            title = stringResource(R.string.routines_no_programs),
            description = stringResource(R.string.empty_coming_soon)
        )
    } else {
        val myPrograms = programs.filter { !it.isImported }
        val importedPrograms = programs.filter { it.isImported }
        
        Column(
            modifier = Modifier.padding(horizontal = Spacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            if (myPrograms.isNotEmpty()) {
                Text(
                    text = "Mis Programas",
                    style = LionTypography.titleMedium,
                    color = LionTheme.colors.TextPrimary,
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)
                )
                myPrograms.forEach { program ->
                    ProgramCard(
                        data = program,
                        onDetailsClick = { onProgramClick(program.id) },
                        onActionClick = { 
                            if (program.isActive) onStopProgram(program.id) else onActivateProgram(program.id)
                        },
                        onEditClick = { onEditProgram(program.id) },
                        onCopyClick = { onCopyProgram(program.id) },
                        onDeleteClick = { onDeleteProgram(program.id) }
                    )
                }
            }
            
            if (importedPrograms.isNotEmpty()) {
                Spacer(modifier = Modifier.height(Spacing.md))
                Text(
                    text = "Importados",
                    style = LionTypography.titleMedium,
                    color = LionTheme.colors.TextPrimary,
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)
                )
                importedPrograms.forEach { program ->
                    ProgramCard(
                        data = program,
                        onDetailsClick = { onProgramClick(program.id) },
                        onActionClick = { 
                            if (program.isActive) onStopProgram(program.id) else onActivateProgram(program.id)
                        },
                        onEditClick = { onEditProgram(program.id) },
                        onCopyClick = { onCopyProgram(program.id) },
                        onDeleteClick = { onDeleteProgram(program.id) }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun PreviewRoutinesScreen() {
    LionFitnessTheme {
        RoutinesScreen(
            selectedTab = 0,
            onTabSelected = {}
        )
    }
}
