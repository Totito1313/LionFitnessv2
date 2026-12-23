package com.schwarckstudio.lionfitness.ui.screens.photos

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgressPhotoEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.PhotoPose
import com.schwarckstudio.lionfitness.data.repository.ProgressPhotos
import com.schwarckstudio.lionfitness.domain.logic.PhotoGroup
import com.schwarckstudio.lionfitness.domain.logic.groupsOf
import com.schwarckstudio.lionfitness.domain.usecase.GetBodyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PhotosUiState(
    val isLoading: Boolean = true,
    /** Las que se pueden comparar entre sí, juntas; las de más recorrido, primero. */
    val groups: List<PhotoGroup> = emptyList(),
    val series: Map<BodyMetric, List<BodyMeasurementEntity>> = emptyMap()
)

@HiltViewModel
class PhotosViewModel @Inject constructor(private val photos: ProgressPhotos, getBody: GetBodyUseCase) : ViewModel() {
    val uiState: StateFlow<PhotosUiState> = combine(photos.all, getBody()) { all, body -> PhotosUiState(false, groupsOf(all), body.series) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PhotosUiState())

    fun fileOf(photo: ProgressPhotoEntity): File = photos.fileOf(photo)

    fun forCamera(): Uri = photos.forCamera()

    fun add(from: Uri, day: LocalDate, pose: PhotoPose, muscle: Muscle?, note: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch { onDone(photos.add(from, day, pose, muscle, note)) }
    }

    fun remove(photo: ProgressPhotoEntity) { viewModelScope.launch { photos.remove(photo) } }
}
