package com.schwarckstudio.lionfitness.ui.screens.routines

import android.graphics.Bitmap
import com.schwarckstudio.lionfitness.data.dto.export.ExportType
import com.schwarckstudio.lionfitness.data.model.Resource
import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import com.schwarckstudio.lionfitness.domain.usecase.sharing.ShareContentUseCase
import com.schwarckstudio.lionfitness.util.QrCodeGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** En qué va el código QR de un plan. */
sealed interface ShareState {
    data object Creating : ShareState
    data class Ready(val qr: Bitmap) : ShareState

    /** El plan se sube a la nube a nombre de alguien: sin cuenta no hay enlace. */
    data object NeedsAccount : ShareState
    data object Failed : ShareState
}

/** Crea el enlace de una rutina, plan semanal o programa y lo convierte en un código QR. */
class PlanSharing @Inject constructor(
    private val shareContent: ShareContentUseCase,
    private val qrCodeGenerator: QrCodeGenerator,
    private val authRepository: AuthRepository
) {
    private val _state = MutableStateFlow<ShareState?>(null)
    val state: StateFlow<ShareState?> = _state.asStateFlow()
    private var job: Job? = null

    fun share(scope: CoroutineScope, id: String, type: ExportType) {
        job?.cancel()
        _state.value = ShareState.Creating
        job = scope.launch {
            val result = if (authRepository.getCurrentUser() == null) ShareState.NeedsAccount
            else when (val link = shareContent(id, type)) {
                is Resource.Success -> link.data?.let { qrCodeGenerator.generateQrCode(it).data }?.let(ShareState::Ready) ?: ShareState.Failed
                else -> ShareState.Failed
            }
            ensureActive()
            _state.value = result
        }
    }

    /** Si se cierra la hoja mientras se creaba, el código no debe aparecer después. */
    fun dismiss() {
        job?.cancel()
        _state.value = null
    }
}
