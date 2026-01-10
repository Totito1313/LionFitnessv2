package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseItem
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant
import com.schwarckstudio.lionfitness.ui.theme.Spacing
// Add this import explicitly to fix delegation error
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisesScreen(
    navController: NavController,
    viewModel: ExercisesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    
    var isSearchActive by remember { mutableStateOf(false) }

    // Configure Global TopBar
    val topBarState = LocalTopBarState.current
    var showFilters by remember { mutableStateOf(false) }

    // Filter options mapping Display Name -> Target API Value based on Language
    val language = uiState.language
    val filterOptions = if (language == "es") {
        listOf(
            "Todos" to null,
            "Pecho" to "pectorales",
            "Espalda" to "dorsales",
            "Piernas" to "cuádriceps", // Broad approximation
            "Brazos" to "bíceps",     // Broad approximation
            "Hombros" to "deltoides",
            "Abdomen" to "abdominales",
            "Cardio" to "cardiovascular"
        )
    } else {
        listOf(
            "All" to null,
            "Chest" to "pectorals",
            "Back" to "lats",
            "Legs" to "quads",
            "Arms" to "biceps",
            "Shoulders" to "delts",
            "Abs" to "abs",
            "Cardio" to "cardiovascular"
        )
    }

    LaunchedEffect(isSearchActive, showFilters) {
        topBarState.update(
            variant = TopBarVariant.Standard,
            title = "Ejercicios",
            isVisible = true,
            onBackClick = { navController.popBackStack() },
            
            // Search Logic
            onSearchClick = if (!isSearchActive) { { isSearchActive = true } } else null,
            
            // Action Logic (Filter)
            rightIcon = com.schwarckstudio.lionfitness.R.drawable.ic_samsung_filter,
            onActionClick = { showFilters = !showFilters }
        )
    }

    // Scroll state for TopBar animation
    val listState = rememberLazyListState()
    
    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) {
        // If first item is not 0, we are scrolled past the initial view, so we send a large offset
        // Otherwise we send the exact offset
        val offset = if (listState.firstVisibleItemIndex > 0) 1000f else listState.firstVisibleItemScrollOffset.toFloat()
        topBarState.scrollOffset = offset
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 120.dp, bottom = 80.dp)
        ) {
            // Search Bar Area
            item {
                AnimatedVisibility(
                    visible = isSearchActive,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = viewModel::onSearchQueryChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        placeholder = { Text("Buscar ejercicios...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = {
                                viewModel.onSearchQueryChanged("")
                                isSearchActive = false
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Cerrar búsqueda")
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium
                    )
                }
            }

            // Filters
            item {
                AnimatedVisibility(
                    visible = showFilters,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filterOptions) { (label, value) ->
                            val isSelected = selectedFilter == value
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    val newValue = if (isSelected) null else value
                                    viewModel.onFilterSelected(newValue)
                                },
                                label = { Text(label) },
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                                } else null
                            )
                        }
                    }
                }
            }

            // Exercise List
            if (uiState.isLoading) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                items(uiState.exercises) { exercise ->
                    ExerciseItem(
                        exercise = exercise,
                        onClick = { navController.navigate("exercise_detail/${exercise.id}") }
                    )
                }
            }
        }
    }
}
