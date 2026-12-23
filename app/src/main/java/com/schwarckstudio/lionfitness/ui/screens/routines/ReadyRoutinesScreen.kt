package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.ReadyFilter
import com.schwarckstudio.lionfitness.domain.logic.ReadyRoutine
import com.schwarckstudio.lionfitness.domain.model.ReadyItem
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.rememberStagger
import com.schwarckstudio.lionfitness.ui.components.kit.staggerIn
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberPinnedHeader
import com.schwarckstudio.lionfitness.ui.components.routines.ExerciseLines
import com.schwarckstudio.lionfitness.ui.components.routines.PlanButtons
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineStrip
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Las rutinas que vienen con la app: se abren para ver qué llevan y se guardan como una de la persona. [opened] entra abierta. */
@Composable
fun ReadyRoutinesScreen(opened: ReadyRoutine?, viewModel: ReadyRoutinesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val toasts = LocalToasts.current
    val saved = stringResource(R.string.ready_saved)
    var open by rememberSaveable { mutableStateOf(opened) }
    val list = rememberLazyListState()
    val chips = rememberPinnedHeader(estimate = 48.dp) {
        val row = rememberLazyListState()
        LazyRow(Modifier.fadingEdges(row, vertical = false), row, PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x4), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            items(ReadyFilter.entries) { LionChip(it.label, it == state.filter, { viewModel.show(it) }) }
        }
    }
    ConfigureTopBar(stringResource(R.string.ready_title), onBackClick = { navigator.back() }, pinned = chips)
    if (state.isLoading) return
    // La que se tocó en el carrusel puede quedar abajo del todo
    LaunchedEffect(Unit) { state.items.indexOfFirst { it.routine == opened }.takeIf { it > 1 }?.let { list.scrollToItem(it) } }
    val cascade = rememberStagger()
    LazyColumn(Modifier.fillMaxSize(), list, barsPadding(pinned = chips), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        if (state.items.isEmpty()) item { LionEmpty(UiIcons.Search, stringResource(R.string.ready_title), stringResource(R.string.ready_none)) }
        items(state.items, key = { it.routine.name }) { item ->
            ReadyCard(
                item, open == item.routine, { open = if (open == item.routine) null else item.routine },
                onSave = { viewModel.save(item) { id -> if (item.savedAs == null) toasts.show(saved, LionTone.Success); navigator.navigate(Screen.RoutineDetail(id)) } },
                onEdit = { viewModel.save(item) { navigator.navigate(Screen.CreateRoutine(it, isEditMode = true)) } },
                onStart = { viewModel.save(item) { navigator.navigate(Screen.ActiveWorkout(it)) } }, Modifier.staggerIn(cascade)
            )
        }
    }
}

@Composable
private fun ReadyCard(item: ReadyItem, open: Boolean, onToggle: () -> Unit, onSave: () -> Unit, onEdit: () -> Unit, onStart: () -> Unit, modifier: Modifier) {
    val look = item.look
    val count = pluralStringResource(R.plurals.detail_exercises, look.exercises.size, look.exercises.size)
    val yours = stringResource(R.string.ready_yours_note).takeIf { item.savedAs != null }
    LionPill(
        open, onToggle, modifier,
        cover = { RoutineStrip(look, item.routine.note, tag = listOfNotNull("${look.minutes} min", count, yours).joinToString(" · ")) },
        header = { PillHeader(look.name, item.routine.note, "${look.minutes} min", yours ?: count, if (yours != null) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary) { RoutineMedal(look) } }
    ) {
        ExerciseLines(look)
        Spacer(Modifier.height(LionSpace.x12))
        if (item.savedAs != null) LionButton(stringResource(R.string.ready_yours), onSave, Modifier.fillMaxWidth(), tone = look.color)
        else PlanButtons(
            main = {
                LionSplitButton(stringResource(R.string.ready_save), onSave, stringResource(R.string.program_more), it, UiIcons.Plus, fill = true, tone = look.color) { close ->
                    LionDropdownMenuItem(stringResource(R.string.ready_save_edit), { close(); onEdit() }, icon = UiIcons.Edit)
                }
            },
            openLabel = stringResource(R.string.ready_start), onOpen = onStart, icon = UiIcons.Play
        )
    }
}
