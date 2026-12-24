package com.schwarckstudio.lionfitness.service

import android.app.NotificationManager
import android.content.Context
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.LiveLook
import com.schwarckstudio.lionfitness.domain.logic.LiveMoment
import com.schwarckstudio.lionfitness.domain.logic.LivePlan
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.LiveWorkoutStats
import com.schwarckstudio.lionfitness.ui.components.exercises.loadBody
import com.schwarckstudio.lionfitness.util.AppLanguage
import com.schwarckstudio.lionfitness.util.inLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/** Una notificación en vivo de mentira para verla en este teléfono antes de elegirla, y cómo pasa de un momento al otro. Sus botones no tocan nada. */
class LiveDemo @Inject constructor(@ApplicationContext context: Context, private val settings: SettingsRepository, private val users: UserRepository) {
    private val words = AppLanguage.wrap(context)
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val notification = WorkoutNotification(words, isDemo = true)

    /** Empieza por el momento que se está eligiendo y le da el tiempo largo; el otro se ve de paso. Si se cancela, se quita. */
    suspend fun play(plan: LivePlan, first: LiveMoment) {
        try {
            if (notification.pictures == null) {
                val form = BodyForm.of(settings.bodyForm.first(), users.profile.first().gender)
                withContext(Dispatchers.Default) { loadBody(form) }
                notification.pictures = LivePictures(words, form)
            }
            if (first == LiveMoment.Working) {
                show(sample(done = 4), plan)
                delay(LONG_SECONDS * 1000L)
            }
            rest(plan, if (first == LiveMoment.Resting) LONG_SECONDS else SHORT_SECONDS)
            show(sample(done = 5), plan)
            delay(SHORT_SECONDS * 1000L)
        } finally {
            manager.cancel(ID)
        }
    }

    private suspend fun rest(plan: LivePlan, seconds: Int) {
        val end = System.currentTimeMillis() + seconds * 1000L
        while (System.currentTimeMillis() < end) {
            show(sample(done = 5).copy(isRestTimerRunning = true, restEndsAt = end, restTimeTotal = seconds, restTimeRemaining = ((end - System.currentTimeMillis()) / 1000).toInt()), plan)
            delay(if (plan.resting == LiveLook.Filling) FILL_EVERY else end - System.currentTimeMillis())
        }
    }

    private fun show(state: ActiveWorkoutState, plan: LivePlan) = notification.show(state, plan, id = ID)

    /** Un día de empuje por la mitad. */
    private fun sample(done: Int): ActiveWorkoutState {
        var left = done
        fun exercise(id: String, es: String, en: String, kilos: Double, sets: Int, target: String) = ActiveWorkoutExercise(
            id, inLanguage(es, en), target = target, sets = List(sets) { ActiveWorkoutSet(exerciseId = id, setNumber = it + 1, type = SetType.NORMAL, weight = kilos, reps = 8, targetReps = "8-10", isCompleted = left-- > 0) }
        )
        return ActiveWorkoutState(
            isActive = true, sessionId = "demo", routineName = inLanguage("Empuje", "Push"), liveStats = LiveWorkoutStats(durationSeconds = 754),
            exercises = listOf(
                exercise("demo1", "Press de banca", "Bench press", 80.0, 4, "pectorals"), exercise("demo2", "Press militar", "Overhead press", 47.5, 4, "delts"),
                exercise("demo3", "Extensión de tríceps", "Triceps extension", 30.0, 3, "triceps"), exercise("demo4", "Elevaciones laterales", "Lateral raises", 12.0, 3, "delts")
            )
        )
    }

    private companion object {
        const val ID = 102
        const val LONG_SECONDS = 30
        const val SHORT_SECONDS = 12
        const val FILL_EVERY = 2_000L
    }
}
