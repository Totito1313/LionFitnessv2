package com.schwarckstudio.lionfitness.ui.screens.share

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.ShareData
import com.schwarckstudio.lionfitness.domain.logic.ShareLook
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.monthsTrained
import com.schwarckstudio.lionfitness.domain.logic.shareDataOf
import com.schwarckstudio.lionfitness.domain.usecase.GetBodyUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** De qué va la tarjeta: el tema y, si hace falta, cuál. */
data class ShareSubject(val topic: ShareTopic, val id: String? = null)

data class ShareUiState(
    val subject: ShareSubject? = null,
    /** Null si no hay nada que enseñar. */
    val data: ShareData? = null,
    val look: ShareLook = ShareLook(),
    val months: List<YearMonth> = emptyList(),
    /** Cómo se llama quien comparte; null si no lo ha dicho. */
    val person: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ShareViewModel @Inject constructor(
    getReports: GetWorkoutReportsUseCase, getBody: GetBodyUseCase, users: UserRepository, private val settings: SettingsRepository
) : ViewModel() {
    private val subject = MutableStateFlow<ShareSubject?>(null)

    // El dibujo no espera al perfil, que puede tener que buscar la cuenta
    private val person = users.profile.map<_, String?> { user -> user.displayName?.trim()?.ifEmpty { null } }.onStart { emit(null) }

    val uiState: StateFlow<ShareUiState> = subject.filterNotNull().flatMapLatest { subject ->
        val told = combine(getReports(), getBody()) { reports, body ->
            shareDataOf(subject.topic, subject.id, reports, body, LocalDate.now()) to monthsTrained(reports)
        }.flowOn(Dispatchers.Default)
        combine(told, settings.shareLook(subject.topic), person) { (data, months), look, person -> ShareUiState(subject, data, ShareLook.read(look), months, person) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShareUiState())

    fun show(subject: ShareSubject) {
        this.subject.value = subject
    }

    /** Cada tema recuerda cómo se quieren sus tarjetas. Null vuelve a las de fábrica. */
    fun setLook(topic: ShareTopic, look: ShareLook?) {
        viewModelScope.launch { settings.setShareLook(topic, look?.write()) }
    }
}
