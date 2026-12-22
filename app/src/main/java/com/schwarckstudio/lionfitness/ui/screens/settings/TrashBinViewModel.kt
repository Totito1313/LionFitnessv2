package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class TrashKind { ROUTINE, WEEKLY, PROGRAM }

data class TrashItem(val id: String, val kind: TrashKind, val name: String, val deletedAt: Long?)

@HiltViewModel
class TrashBinViewModel @Inject constructor(private val repository: RoutinesRepository) : ViewModel() {

    /** Lo último que se borró, primero. Null mientras se lee. */
    val items: StateFlow<List<TrashItem>?> = combine(
        repository.getDeletedRoutines(), repository.getDeletedWeeklyRoutines(), repository.getDeletedPrograms()
    ) { routines, weekly, programs ->
        (routines.map { TrashItem(it.id, TrashKind.ROUTINE, it.name, it.deletedAt) } +
            weekly.map { TrashItem(it.id, TrashKind.WEEKLY, it.name, it.deletedAt) } +
            programs.map { TrashItem(it.id, TrashKind.PROGRAM, it.name, it.deletedAt) }).sortedByDescending { it.deletedAt ?: 0L }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun restore(item: TrashItem) {
        viewModelScope.launch {
            when (item.kind) {
                TrashKind.ROUTINE -> repository.restoreRoutine(item.id)
                TrashKind.WEEKLY -> repository.restoreWeeklyRoutine(item.id)
                TrashKind.PROGRAM -> repository.restoreProgram(item.id)
            }
        }
    }

    fun delete(items: List<TrashItem>) {
        viewModelScope.launch {
            items.forEach { item ->
                when (item.kind) {
                    TrashKind.ROUTINE -> repository.permanentlyDeleteRoutine(item.id)
                    TrashKind.WEEKLY -> repository.permanentlyDeleteWeeklyRoutine(item.id)
                    TrashKind.PROGRAM -> repository.permanentlyDeleteProgram(item.id)
                }
            }
        }
    }
}
