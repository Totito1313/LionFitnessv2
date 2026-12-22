package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockLayout
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.PlacedBlock
import com.schwarckstudio.lionfitness.util.Edited
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Los bloques de Inicio, Progreso y Cuerpo: cada cambio se ve al momento y se guarda solo. */
@HiltViewModel
class BlocksViewModel @Inject constructor(private val settings: SettingsRepository) : ViewModel() {
    private val edited = BlockPage.entries.associateWith { page -> Edited(settings.blocks(page).map { BlockLayout.read(page, it) }) }
    private val placed = edited.mapValues { (_, edited) -> edited.flow.stateIn(viewModelScope, SharingStarted.Eagerly, null) }

    /** Null hasta leer lo guardado. */
    fun placed(page: BlockPage): StateFlow<List<PlacedBlock>?> = placed.getValue(page)

    fun remove(block: Block) {
        val now = placed(block.page).value ?: return
        set(block.page, BlockLayout.remove(now, block))
    }

    fun set(page: BlockPage, blocks: List<PlacedBlock>) {
        edited.getValue(page).set(blocks)
        viewModelScope.launch { settings.setBlocks(page, BlockLayout.write(page, blocks)) }
    }
}
