package com.schwarckstudio.lionfitness.ui.screens.community

import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.mapper.ExportMapper
import com.schwarckstudio.lionfitness.data.repository.CommunityException
import com.schwarckstudio.lionfitness.data.repository.CommunityProblem
import com.schwarckstudio.lionfitness.data.repository.CommunityRepository
import com.schwarckstudio.lionfitness.data.repository.CommunityState
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.data.repository.isSignedOut
import com.schwarckstudio.lionfitness.domain.logic.Pack
import com.schwarckstudio.lionfitness.domain.logic.postOf
import com.schwarckstudio.lionfitness.domain.logic.recordsOf
import com.schwarckstudio.lionfitness.domain.logic.toldExercises
import com.schwarckstudio.lionfitness.domain.manager.ChallengeTeller
import com.schwarckstudio.lionfitness.domain.model.GroupMetric
import com.schwarckstudio.lionfitness.domain.model.PostComment
import com.schwarckstudio.lionfitness.domain.model.PostKind
import com.schwarckstudio.lionfitness.domain.model.PostedBadge
import com.schwarckstudio.lionfitness.domain.model.PostedRecord
import com.schwarckstudio.lionfitness.domain.model.PostedRoutine
import com.schwarckstudio.lionfitness.domain.model.PostedWork
import com.schwarckstudio.lionfitness.domain.model.PostedWorkout
import com.schwarckstudio.lionfitness.domain.model.ReportReason
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.usecase.GetRoutineLooksUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.domain.usecase.sharing.SaveSharedRoutineUseCase
import com.schwarckstudio.lionfitness.util.QrCodeGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.auth.Auth
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

/** Lo que se puede poner en una publicación. */
sealed interface Attachment {
    data class Workout(val post: PostedWorkout) : Attachment
    data class Record(val post: PostedRecord) : Attachment
    data class Routine(val post: PostedRoutine) : Attachment
    data class Badge(val post: PostedBadge) : Attachment
}

/** Lo que hay a mano para contar: el último entreno, sus récords y las rutinas propias, por su id y su nombre. */
data class ToTell(val workout: PostedWorkout? = null, val records: List<PostedRecord> = emptyList(), val routines: List<Pair<String, String>> = emptyList())

data class CommunityUiState(
    val isLoading: Boolean = true, val hasAccount: Boolean = false, val community: CommunityState = CommunityState(), val isWorking: Boolean = false, val isRefreshing: Boolean = false, val isPulled: Boolean = false, @StringRes val problem: Int? = null,
    /** Los comentarios de la publicación abierta. Null mientras llegan. */
    val comments: List<PostComment>? = null,
    /** Cómo me llamo en mi perfil: lo que se propone al entrar. */
    val ownName: String = "",
    /** Cómo se llaman aquí los ejercicios de lo que otros cuentan, por su id. */
    val names: Map<String, String> = emptyMap()
) {
    val me get() = community.me
}

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val repository: CommunityRepository, private val getReports: GetWorkoutReportsUseCase, private val getLooks: GetRoutineLooksUseCase, private val routines: RoutinesRepository, private val saveRoutine: SaveSharedRoutineUseCase,
    private val challenges: ChallengeTeller, private val qr: QrCodeGenerator, auth: Auth, users: UserRepository, exercises: ExerciseRepository
) : ViewModel() {
    private data class Work(val isWorking: Boolean = false, val isRefreshing: Boolean = false, val isPulled: Boolean = false, val problem: Int? = null, val comments: List<PostComment>? = null)

    private val work = MutableStateFlow(Work())

    private val ownName = users.profile.map { it.displayName.orEmpty().trim().substringBefore(' ') }.distinctUntilChanged()

    private val names = exercises.namesOf(repository.state.map { it.feed.toldExercises() }).onStart { emit(emptyMap()) }

    val state: StateFlow<CommunityUiState> = combine(repository.state, auth.sessionStatus.map { !it.isSignedOut }.distinctUntilChanged(), work, ownName, names) { community, hasAccount, work, ownName, names ->
        CommunityUiState(false, hasAccount, community, work.isWorking, work.isRefreshing, work.isPulled, work.problem, work.comments, ownName, names)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CommunityUiState())

    val toTell: StateFlow<ToTell> = combine(getReports(), getLooks()) { reports, looks ->
        val last = reports.maxByOrNull { it.startTime }?.takeIf { System.currentTimeMillis() - it.startTime < RECENT }
        ToTell(last?.let(::postOf), last?.let(::recordsOf).orEmpty().take(3), looks.byId.values.filter { it.exercises.isNotEmpty() }.map { it.id to it.name }.take(MOST_ROUTINES))
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ToTell())

    /** Sin conexión no se dice nada, porque se ve lo que ya había; salvo a quien tiró de la lista para ponerla al día. */
    fun refresh(isPulled: Boolean = false): Job? {
        if (work.value.isRefreshing) return null
        work.update { it.copy(isRefreshing = true, isPulled = isPulled) }
        return viewModelScope.launch {
            try {
                repository.refresh()
                repository.seen()
                refreshedAt = SystemClock.elapsedRealtime()
                challenges.tell()
            } catch (e: CommunityException) {
                Log.i("Community", "Sin poner al día: ${e.problem}")
                if (isPulled) work.update { it.copy(problem = e.problem.text) }
            } finally {
                work.update { it.copy(isRefreshing = false, isPulled = false) }
            }
        }
    }

    private var refreshedAt = 0L

    /** Al volver a la pantalla: si hace poco que se preguntó, no se pregunta otra vez. */
    fun refreshIfOld() {
        if (refreshedAt != 0L && SystemClock.elapsedRealtime() - refreshedAt > FRESH) refresh()
    }

    fun more() {
        if (work.value.isRefreshing) return
        work.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            try {
                repository.more()
            } catch (e: CommunityException) {
                work.update { it.copy(problem = e.problem.text) }
            } finally {
                work.update { it.copy(isRefreshing = false) }
            }
        }
    }

    suspend fun isIn(): Boolean = repository.state.first().me != null

    /** Mientras se enseña el código, pregunta cada poco si alguien lo leyó, para decírselo a quien lo enseña. A los tres minutos lo deja: nadie espera tanto con el teléfono en la mano. */
    suspend fun watchFriends(onNew: (name: String) -> Unit) = repeat(WATCHES) {
        delay(WATCH_EVERY)
        if (work.value.isWorking) return@repeat
        try {
            repository.newFriends().forEach(onNew)
        } catch (e: CommunityException) {
            Log.i("Community", "Sin saber si lo leyeron: ${e.problem}")
        }
    }

    fun enter(name: String, color: String?, onDone: () -> Unit) = act { repository.enter(name, color); onDone() }
    fun leave(onDone: () -> Unit) = act { repository.leave(); onDone() }
    fun newCode(onDone: () -> Unit) = act { repository.newCode(); onDone() }
    fun addFriend(code: String, onAdded: (name: String) -> Unit) = act { onAdded(repository.addFriend(code)) }
    fun removeFriend(id: String, block: Boolean, onDone: () -> Unit = {}) = act { repository.removeFriend(id, block); onDone() }
    fun unblock(id: String) = act { repository.unblock(id) }

    fun createChallenge(title: String, metric: GroupMetric, goal: Int?, ends: LocalDate, gymId: String?, onDone: () -> Unit) = act {
        repository.createChallenge(title, metric, goal, LocalDate.now(), ends, gymId)
        onDone()
        challenges.tell()
    }

    /** Al apuntarse se cuenta ya lo que se llevaba desde que empezó. */
    fun joinChallenge(id: String, on: Boolean) = act { repository.joinChallenge(id, on); if (on) challenges.tell() }
    fun deleteChallenge(id: String, onDone: () -> Unit) = act { repository.deleteChallenge(id); onDone() }
    fun reportChallenge(id: String, reason: ReportReason, onDone: () -> Unit) = act { repository.reportChallenge(id, reason); onDone() }

    fun roar(id: String, on: Boolean) {
        viewModelScope.launch { try { repository.roar(id, on) } catch (e: CommunityException) { work.update { it.copy(problem = e.problem.text) } } }
    }

    fun go(id: String, on: Boolean) {
        viewModelScope.launch { try { repository.go(id, on) } catch (e: CommunityException) { work.update { it.copy(problem = e.problem.text) } } }
    }

    fun setAlerts(on: Boolean) {
        viewModelScope.launch { repository.setAlerts(on) }
    }

    fun delete(id: String, onDone: () -> Unit) = act { repository.delete(id); onDone() }
    fun report(postId: String, commentId: String?, reason: ReportReason, onDone: () -> Unit) = act { repository.report(postId, commentId, reason); onDone() }

    /** [gymId]: para la gente de ese gimnasio; sin él, para los amigos. */
    fun publish(text: String, attachment: Attachment?, gymId: String?, onDone: () -> Unit) = act {
        val (kind, data) = when (attachment) {
            null -> PostKind.Text to null
            is Attachment.Workout -> PostKind.Workout to Json.encodeToJsonElement(PostedWorkout.serializer(), attachment.post)
            is Attachment.Record -> PostKind.Record to Json.encodeToJsonElement(PostedRecord.serializer(), attachment.post)
            is Attachment.Routine -> PostKind.Routine to Json.encodeToJsonElement(PostedRoutine.serializer(), attachment.post)
            is Attachment.Badge -> PostKind.Badge to Json.encodeToJsonElement(PostedBadge.serializer(), attachment.post)
        }
        repository.publish(kind, text, data?.jsonObject, gymId)
        onDone()
    }

    /** Una rutina propia, lista para contarla: sin los pesos ni las notas de su dueño. */
    suspend fun routineToTell(id: String): Attachment.Routine? {
        val routine = routines.getRoutineWithExercises(id).first() ?: return null
        val plan = ExportMapper.mapToExportDto(routine, routines.getRoutineExercisesDetails(id).first(), routines.getRoutineSets(id).first())
        return Attachment.Routine(getLooks().first().byId[id]?.let { PostedRoutine(Pack.bare(plan), PostedWork.of(it.shape), it.kind.name) } ?: return null)
    }

    suspend fun workoutToTell(id: String): Attachment.Workout? = getReports().first().find { it.id == id }?.let { report: WorkoutReport -> Attachment.Workout(postOf(report)) }

    /** Guarda la rutina que alguien contó, si no estaba ya, y dice cuál es. */
    fun keepRoutine(post: PostedRoutine, onKept: (id: String) -> Unit) {
        viewModelScope.launch {
            val id = Pack.copyId(post.routine)
            if (routines.getRoutineWithExercises(id).first() == null) saveRoutine(post.routine, id)
            onKept(id)
        }
    }

    fun openComments(postId: String) {
        work.update { it.copy(comments = null) }
        act { val all = repository.comments(postId); work.update { it.copy(comments = all) } }
    }

    fun comment(postId: String, text: String, onDone: () -> Unit) = act { val all = repository.comment(postId, text); work.update { it.copy(comments = all) }; onDone() }
    fun deleteComment(postId: String, id: String) = act { val all = repository.deleteComment(postId, id); work.update { it.copy(comments = all) } }

    suspend fun qrOf(content: String): Bitmap? = qr.generateQrCode(content).data

    fun problemShown() = work.update { it.copy(problem = null) }

    private fun act(action: suspend () -> Unit) {
        if (work.value.isWorking) return
        work.update { it.copy(isWorking = true, problem = null) }
        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: CommunityException) {
                work.update { it.copy(problem = e.problem.text) }
            } finally {
                work.update { it.copy(isWorking = false) }
            }
        }
    }

    private companion object {
        /** De más atrás ya no es noticia. */
        const val RECENT = 3 * 24 * 60 * 60_000L
        const val MOST_ROUTINES = 12
        const val WATCH_EVERY = 4_000L
        const val FRESH = 60_000L
        const val WATCHES = 45
    }
}

@get:StringRes
private val CommunityProblem.text: Int
    get() = when (this) {
        CommunityProblem.Offline -> R.string.gym_problem_offline
        CommunityProblem.NoAccount -> R.string.gym_problem_account
        CommunityProblem.NotIn -> R.string.feed_problem_not_in
        CommunityProblem.UnknownCode -> R.string.feed_problem_code
        CommunityProblem.Yourself -> R.string.feed_problem_yourself
        CommunityProblem.TooMuchTalk -> R.string.feed_problem_much
        CommunityProblem.Failed -> R.string.gym_problem_failed
    }
