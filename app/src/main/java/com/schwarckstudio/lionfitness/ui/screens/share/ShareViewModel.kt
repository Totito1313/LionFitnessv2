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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** De qué va lo que se comparte: el tema y, si hace falta, cuál. */
data class ShareSubject(val topic: ShareTopic, val id: String? = null)

data class ShareUiState(
    val subject: ShareSubject? = null,
    /** Null si no hay nada que enseñar. */
    val data: ShareData? = null,
    val look: ShareLook = ShareLook(),
    val canUndo: Boolean = false,
    val months: List<YearMonth> = emptyList(),
    /** Cómo se llama quien comparte; null si no lo ha dicho. */
    val person: String? = null
)

/** El lienzo que se está armando y lo que había antes de cada cambio. */
private data class Draft(val look: ShareLook, val past: List<ShareLook> = emptyList())

private const val MostSteps = 40

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ShareViewModel @Inject constructor(
    getReports: GetWorkoutReportsUseCase, getBody: GetBodyUseCase, users: UserRepository, private val settings: SettingsRepository
) : ViewModel() {
    private val subject = MutableStateFlow<ShareSubject?>(null)
    private val draft = MutableStateFlow<Draft?>(null)

    // El dibujo no espera al perfil, que puede tener que buscar la cuenta
    private val person = users.profile.map<_, String?> { user -> user.displayName?.trim()?.ifEmpty { null } }.onStart { emit(null) }

    val uiState: StateFlow<ShareUiState> = subject.filterNotNull().flatMapLatest { subject ->
        val told = combine(getReports(), getBody()) { reports, body ->
            shareDataOf(subject.topic, subject.id, reports, body, LocalDate.now()) to monthsTrained(reports)
        }.flowOn(Dispatchers.Default)
        combine(told, draft.filterNotNull(), person) { (data, months), draft, person -> ShareUiState(subject, data, draft.look, draft.past.isNotEmpty(), months, person) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShareUiState())

    fun show(subject: ShareSubject) {
        // Lo que se escribe en un entreno no se queda para el siguiente; pasar de un mes a otro sí conserva lo puesto
        val isOther = this.subject.value.let { it?.topic != subject.topic || (subject.topic != ShareTopic.Month && it.id != subject.id) }
        if (isOther) draft.value = null
        this.subject.value = subject
        // Cada tema recuerda cómo se quiere; a partir de ahí, lo que se cambia vive aquí
        if (isOther) viewModelScope.launch { ShareLook.read(settings.shareLook(subject.topic).first()).let { saved -> draft.update { it ?: Draft(saved) } } }
    }

    /** Un cambio que se puede deshacer. */
    fun change(look: ShareLook) {
        mark()
        draft.update { it?.copy(look = look) }
        keep()
    }

    /** Antes de mover algo con el dedo: todo el gesto se deshace de una vez. */
    fun mark() = draft.update { it?.copy(past = (it.past + it.look).takeLast(MostSteps)) }

    /** Lo que va cambiando mientras se mueve. No se guarda hasta [keep]. */
    fun drag(look: ShareLook) = draft.update { it?.copy(look = look) }

    fun undo() {
        draft.update { if (it == null || it.past.isEmpty()) it else Draft(it.past.last(), it.past.dropLast(1)) }
        keep()
    }

    /** Lo guarda para la próxima vez. */
    fun keep() {
        val topic = subject.value?.topic ?: return
        val look = draft.value?.look?.kept() ?: return
        viewModelScope.launch { settings.setShareLook(topic, look.takeIf { it != ShareLook() }?.write()) }
    }
}
