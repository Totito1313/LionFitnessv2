package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.WatchReps
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseFigureIcon
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseThumb
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.frostFill
import com.schwarckstudio.lionfitness.ui.components.kit.rememberStagger
import com.schwarckstudio.lionfitness.ui.components.kit.rememberTopList
import com.schwarckstudio.lionfitness.ui.components.kit.staggerIn
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TravelKey
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.isRootSection
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberPinnedHeader
import com.schwarckstudio.lionfitness.ui.components.navigation.travelsPart
import com.schwarckstudio.lionfitness.ui.components.routines.detail.BottomAction
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalHasWatch
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.equipmentLabel
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter

/**
 * El catálogo de ejercicios. En [isSelectionMode] se marcan varios y se devuelven a quien los
 * pidió. Si es para cambiar uno ([replacing]), basta con tocar el nuevo, y se empieza por los del mismo músculo.
 */
@Composable
fun ExercisesScreen(isSelectionMode: Boolean = false, replacing: String? = null, exclude: List<String> = emptyList(), viewModel: ExercisesViewModel = hiltViewModel()) {
    val catalog by viewModel.uiState.collectAsStateWithLifecycle()
    val state = remember(catalog, exclude) { if (exclude.isEmpty()) catalog else catalog.copy(exercises = catalog.exercises.filter { it.id !in exclude }) }
    val query by viewModel.query.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val selected by viewModel.selectedIds.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val focus = LocalFocusManager.current
    // Al cambiar de idioma cambian de nombre y de orden: quien estaba arriba sigue arriba
    val list = rememberTopList(state.exercises.firstOrNull()?.id)
    val leave: () -> Unit = { viewModel.reset(); navigator.back() }

    androidx.activity.compose.BackHandler(enabled = !isRootSection(), onBack = leave)
    // Al bajar, el buscador se recoge en la línea del título; al escribir en él se vuelve a abrir, aunque la lista vaya por la mitad
    var isTyping by remember { mutableStateOf(false) }
    val reach = with(LocalDensity.current) { SearchHeight.toPx() }
    val opened = animateFloatAsState(if (isTyping) 1f else 0f, tween(LionTheme.tokens.motion.medium, easing = LionEasing), label = "search")
    val fold = remember(list, reach) { { (if (list.firstVisibleItemIndex > 0) 1f else (list.firstVisibleItemScrollOffset / reach).coerceAtMost(1f)) * (1f - opened.value) } }
    LaunchedEffect(list, reach) {
        // A medias no se queda: o abierto o recogido
        snapshotFlow { list.isScrollInProgress }.filter { !it }.collect {
            val at = list.firstVisibleItemScrollOffset
            if (list.firstVisibleItemIndex == 0 && at > 0 && at < reach) list.animateScrollBy(if (at < reach / 2) -at.toFloat() else reach - at)
        }
    }
    val title = stringResource(if (replacing != null) R.string.exercises_replace_title else if (isSelectionMode) R.string.exercises_pick_title else R.string.exercises_title)
    val search = rememberPinnedHeader(estimate = SearchHeight, folded = fold) { SearchHeader(query, viewModel::setQuery, state.filters, filter, viewModel::setFilter, title, fold) { isTyping = it } }
    ConfigureTopBar(
        pinned = search,
        title = title,
        onBackClick = leave,
        closes = isSelectionMode,
        actions = listOf(TopBarAction(stringResource(R.string.exercises_create_custom), UiIcons.Plus) { navigator.navigate(Screen.CreateCustomExercise) })
    )
    // Lo nuevo que se filtra se ve desde arriba, y al recorrer la lista el teclado estorba
    val shownFor by rememberUpdatedState(catalog.shownFor)
    LaunchedEffect(Unit) { snapshotFlow { shownFor }.drop(1).collect { list.scrollToItem(0) } }
    var suggested by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(replacing) {
        if (replacing != null && !suggested) viewModel.suggestInsteadOf(replacing)
        suggested = true
    }
    LaunchedEffect(list) { snapshotFlow { list.isScrollInProgress }.filter { it }.collect { focus.clearFocus() } }

    val cascade = rememberStagger(catalog.shownFor)
    Box(Modifier.fillMaxSize()) {
        val hasSelection = isSelectionMode && selected.isNotEmpty()
        val bars = barsPadding(if (hasSelection) BottomBar.Island else BottomBar.None, pinned = search)
        when {
            state.isLoading -> Unit
            state.exercises.isEmpty() -> NoExercises(state, filter, Modifier.padding(bars), viewModel::sync) { navigator.navigate(Screen.CreateCustomExercise) }
            else -> LazyColumn(Modifier.fillMaxSize(), state = list, contentPadding = bars, verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                items(state.exercises, key = { it.id }) { item ->
                    ExerciseRow(item, isSelected = (item.id in selected).takeIf { isSelectionMode && replacing == null }, Modifier.staggerIn(cascade)) {
                        if (replacing != null) {
                            viewModel.pick(item.id)
                            leave()
                        } else if (isSelectionMode) viewModel.toggleSelection(item.id) else navigator.navigate(Screen.ExerciseDetail(item.id))
                    }
                }
            }
        }
        AnimatedVisibility(
            hasSelection, Modifier.align(Alignment.BottomCenter), enter = fadeIn() + slideInVertically { it }, exit = fadeOut() + slideOutVertically { it }
        ) {
            BottomAction {
                LionButton(
                    pluralStringResource(R.plurals.exercises_add_count, selected.size.coerceAtLeast(1), selected.size.coerceAtLeast(1)),
                    { viewModel.confirmSelection(); leave() }, Modifier.fillMaxWidth(), haptic = { confirm() }
                )
            }
        }
    }
}

/** Lo que miden abiertos el buscador y los filtros. */
private val SearchHeight = 106.dp

/** Lo menos que se queda el campo al recogerse: una lupa. */
private val LeastField = 46.dp

/**
 * El buscador y los filtros, fijos bajo la barra. Según [fold] (0, abierto; 1, recogido) el campo sube a la línea del [title] y se arrima a la
 * derecha, y los filtros se juntan en un botón a su lado.
 */
@Composable
private fun SearchHeader(
    query: String, onQuery: (String) -> Unit, filters: List<ExerciseFilter>, selected: ExerciseFilter, onFilter: (ExerciseFilter) -> Unit, title: String, fold: () -> Float, onTyping: (Boolean) -> Unit
) {
    val focus = LocalFocusManager.current
    val bar = LionTheme.tokens.topBar
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    // El título no crece con la letra del teléfono: así lo mide también la barra
    val titleStyle = LionType.display(bar.titleSize.sp)
    val titleWidth = remember(title, titleStyle, density) { with(density) { measurer.measure(title, titleStyle, density = Density(density.density, 1f)).size.width.toDp() } }
    val isFolded by remember { derivedStateOf { fold() > 0.5f } }
    val row = rememberLazyListState()
    val peek = with(density) { 72.dp.roundToPx() }
    // El filtro elegido se ve entero, con el anterior asomando
    LaunchedEffect(selected, filters) { filters.indexOf(selected).takeIf { it >= 0 }?.let { row.animateScrollToItem(it, -peek) } }
    Layout(
        {
            LionTextField(
                value = query, onValueChange = onQuery, modifier = Modifier.onFocusChanged { onTyping(it.isFocused) },
                placeholder = stringResource(if (isFolded) R.string.home_quick_search else R.string.exercises_search_hint), icon = UiIcons.Search, shape = LionShapes.Pill,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions { focus.clearFocus() },
                trailing = if (query.isEmpty()) null else {
                    { LionIconButton(UiIcons.Close, stringResource(R.string.exercises_clear_search), { onQuery("") }, size = LionSize.Small) }
                }
            )
            LazyRow(Modifier.graphicsLayer { alpha = (1f - fold() * 1.8f).coerceAtLeast(0f) }.fadingEdges(row, vertical = false), row, contentPadding = PaddingValues(horizontal = LionSpace.x16), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), userScrollEnabled = !isFolded) {
                items(filters) { LionChip(it.label(), it == selected, { onFilter(it) }) }
            }
            if (isFolded) FilterButton(filters, selected, onFilter, Modifier.graphicsLayer { alpha = ((fold() - 0.5f) * 2f).coerceIn(0f, 1f) })
        }, Modifier.fillMaxWidth()
    ) { measurables, constraints ->
        val at = fold()
        val side = bar.side.dp.roundToPx()
        val gap = LionSpaceGap.roundToPx()
        val button = bar.buttonSize.dp.roundToPx()
        val wide = constraints.maxWidth - side * 2
        val taken = side + button + gap + titleWidth.roundToPx() + gap * 2 + button + gap
        val narrow = (constraints.maxWidth - taken - side).coerceAtLeast(LeastField.roundToPx())
        val field = measurables[0].measure(Constraints.fixedWidth(lerp(wide, narrow, at)))
        val chips = measurables[1].measure(constraints.copy(minHeight = 0))
        val filter = measurables.getOrNull(2)?.measure(Constraints())
        val top = 4.dp.roundToPx()
        // De donde está, bajo la barra, al centro de la línea del título
        val up = -(bar.height.dp.roundToPx() + field.height) / 2
        layout(constraints.maxWidth, SearchHeight.roundToPx()) {
            val y = lerp(top, up, at)
            field.place(constraints.maxWidth - side - field.width, y)
            chips.place(0, top + field.height + gap - (gap * 2 * at).roundToInt())
            filter?.place(constraints.maxWidth - side - field.width - gap - filter.width, y + (field.height - filter.height) / 2)
        }
    }
}

private val LionSpaceGap = 8.dp

/** Los filtros, en un botón: con uno puesto lleva un punto. */
@Composable
private fun FilterButton(filters: List<ExerciseFilter>, selected: ExerciseFilter, onFilter: (ExerciseFilter) -> Unit, modifier: Modifier) {
    var open by remember { mutableStateOf(false) }
    val isOn = selected != ExerciseFilter.All
    Box(modifier) {
        LionIconButton(
            UiIcons.Filter, stringResource(R.string.exercises_filter) + if (isOn) ", ${selected.label()}" else "", { open = true }, size = LionTheme.tokens.topBar.buttonSize.dp,
            background = if (isOn) LionTheme.colors.Primary else frostFill(), tint = if (isOn) LionTheme.colors.OnPrimary else LionTheme.colors.TextPrimary
        )
        LionDropDownMenu(open, { open = false }) { filters.forEach { one -> LionDropdownMenuItem(one.label(), { onFilter(one); open = false }, selected = one == selected) } }
    }
}

@Composable
private fun ExerciseFilter.label(): String = when (this) {
    ExerciseFilter.All -> stringResource(R.string.exercises_all_filter)
    ExerciseFilter.Favorites -> stringResource(R.string.exercises_favorites)
    ExerciseFilter.Mine -> stringResource(R.string.exercises_mine)
    ExerciseFilter.Recent -> stringResource(R.string.exercises_recent)
    is ExerciseFilter.Group -> group.label
}

/** [isSelected] es null cuando no se está eligiendo: entonces la fila abre el ejercicio. */
@Composable
private fun ExerciseRow(item: ExerciseItem, isSelected: Boolean?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    LionCard(
        modifier.fillMaxWidth().then(
            if (isSelected == null) Modifier else Modifier.semantics { toggleableState = if (isSelected) ToggleableState.On else ToggleableState.Off }
        ),
        contentPadding = PaddingValues(LionSpace.x12), onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ExerciseThumb(item.exercise.gifUrl, item.exercise.localMediaPath, item.exercise.target, size = LionSize.Tile, work = item.work)
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12), verticalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
                Text(
                    item.exercise.name.replaceFirstChar { it.uppercase() }, Modifier.travelsPart(TravelKey.exercise(item.id), turns = true), style = LionType.title, color = LionTheme.colors.TextPrimary,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                    Text(
                        listOf(item.muscle.label, equipmentLabel(item.exercise.equipment)).filter { it.isNotBlank() }.joinToString("  ·  "), Modifier.weight(1f, fill = false),
                        style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    if (LocalHasWatch.current && remember(item.exercise) { WatchReps.canCount(item.exercise) }) Icon(
                        UiIcons.Watch, stringResource(R.string.exercise_watch_counts), Modifier.size(LionIcon.Small), LionTheme.colors.AccentText
                    )
                }
            }
            ExerciseFigureIcon(item.exercise.name, Modifier.padding(end = LionSpace.x4).travelsPart(TravelKey.mark(item.id)).size(LionSize.Medium))
            if (isSelected != null) CheckMark(isSelected)
        }
    }
}

@Composable
private fun CheckMark(isChecked: Boolean) {
    Box(
        Modifier.padding(end = LionSpace.x4).size(LionSize.Dot).background(
            if (isChecked) LionTheme.colors.Primary else LionTheme.colors.Neutral, androidx.compose.foundation.shape.CircleShape
        ),
        contentAlignment = Alignment.Center
    ) {
        Icon(if (isChecked) UiIcons.Check else UiIcons.Plus, null, tint = if (isChecked) LionTheme.colors.OnPrimary else LionTheme.colors.TextSecondary, modifier = Modifier.size(LionIcon.Small))
    }
}

/** Una lista vacía puede ser por tres cosas distintas, y cada una se arregla de una forma. */
@Composable
private fun NoExercises(state: ExercisesUiState, filter: ExerciseFilter, modifier: Modifier, onRetry: () -> Unit, onCreate: () -> Unit) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            state.catalogSize == 0 && state.isSyncing -> LionEmpty(
                UiIcons.Barbell, stringResource(R.string.exercises_loading_title), stringResource(R.string.exercises_loading_message), hero = true
            )
            state.catalogSize == 0 -> LionEmpty(
                UiIcons.Barbell, stringResource(R.string.exercises_offline_title), stringResource(R.string.exercises_offline_message), hero = true
            ) { LionButton(stringResource(R.string.exercises_retry), onRetry, icon = UiIcons.Repeat) }
            filter == ExerciseFilter.Favorites -> LionEmpty(
                UiIcons.Heart, stringResource(R.string.exercises_favorites_empty_title), stringResource(R.string.exercises_favorites_empty_message)
            )
            else -> LionEmpty(
                if (filter == ExerciseFilter.Mine) UiIcons.User else UiIcons.Search,
                stringResource(if (filter == ExerciseFilter.Mine) R.string.exercises_mine_empty_title else R.string.exercises_no_results_title),
                stringResource(if (filter == ExerciseFilter.Mine) R.string.exercises_mine_empty_message else R.string.exercises_no_results_message)
            ) { LionButton(stringResource(R.string.exercises_create_custom), onCreate, icon = UiIcons.Plus) }
        }
    }
}
