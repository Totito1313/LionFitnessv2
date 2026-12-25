package com.schwarckstudio.lionfitness.ui.screens.bring

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.ExerciseMatcher
import com.schwarckstudio.lionfitness.domain.logic.HistoryImport
import com.schwarckstudio.lionfitness.domain.logic.ImportedHistory
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.usecase.ImportHistoryUseCase
import com.schwarckstudio.lionfitness.domain.usecase.ImportResult
import com.schwarckstudio.lionfitness.util.Units
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Un nombre del archivo y con cuál de aquí se queda: null, uno nuevo. [near], otros que podrían ser. */
data class BroughtExercise(val name: String, val match: Exercise?, val near: List<Exercise> = emptyList())

/** Lo que se va a traer, para verlo antes. */
data class BringOffer(val history: ImportedHistory, val exercises: List<BroughtExercise>, val inPounds: Boolean)

enum class BringProblem { Unreadable, Failed }

data class BringState(val isWorking: Boolean = false, val offer: BringOffer? = null, val result: ImportResult? = null, val problem: BringProblem? = null)

@HiltViewModel
class BringViewModel @Inject constructor(
    @ApplicationContext private val context: Context, private val exercises: ExerciseRepository, private val settings: SettingsRepository, private val importHistory: ImportHistoryUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(BringState())
    val state: StateFlow<BringState> = _state.asStateFlow()

    fun open(file: Uri) = work {
        val text = withContext(Dispatchers.IO) { context.contentResolver.openInputStream(file)?.use { it.readBytes() } }?.takeIf { it.size <= LargestFile }?.decodeToString()
        val history = withContext(Dispatchers.Default) { text?.let(HistoryImport::read) } ?: return@work BringState(problem = BringProblem.Unreadable)
        val language = settings.language.first()
        val catalog = exercises.getAllExercises().first().filter { it.isCustom || it.language == language || it.id.startsWith("lf_") }
        val found = withContext(Dispatchers.Default) { ExerciseMatcher(catalog).let { matcher -> history.names.map { name -> BroughtExercise(name, matcher.find(name), matcher.near(name)) } } }
        BringState(offer = BringOffer(history, found, history.inPounds ?: Units.isImperial))
    }

    /** Null, que se cree uno nuevo con ese nombre. */
    fun choose(name: String, exercise: Exercise?) = editOffer { offer -> offer.copy(exercises = offer.exercises.map { if (it.name == name) it.copy(match = exercise) else it }) }

    fun setPounds(on: Boolean) = editOffer { it.copy(inPounds = on) }

    fun bring() {
        val offer = _state.value.offer ?: return
        work { BringState(result = importHistory(offer.history, offer.exercises.mapNotNull { one -> one.match?.let { one.name to it.id } }.toMap(), offer.inPounds)) }
    }

    fun close() = _state.update { if (it.isWorking) it else BringState() }

    private fun editOffer(change: (BringOffer) -> BringOffer) = _state.update { state -> state.copy(offer = state.offer?.let(change)) }

    private fun work(action: suspend () -> BringState) {
        if (_state.value.isWorking) return
        _state.update { it.copy(isWorking = true, problem = null) }
        viewModelScope.launch {
            _state.value = try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Bring", "No se pudo traer el historial", e)
                BringState(problem = if (e is IOException || e is SecurityException) BringProblem.Unreadable else BringProblem.Failed)
            }
        }
    }

    private companion object {
        /** Diez años de entrenos caben en dos megas: uno mucho mayor no es esto. */
        const val LargestFile = 30 * 1024 * 1024
    }
}
