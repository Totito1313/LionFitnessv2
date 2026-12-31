package com.schwarckstudio.lionfitness.service

import android.content.Context
import android.util.Log
import androidx.compose.ui.graphics.toArgb
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.WatchFacts
import com.schwarckstudio.lionfitness.domain.logic.forWatch
import com.schwarckstudio.lionfitness.domain.logic.loadStep
import com.schwarckstudio.lionfitness.domain.logic.shortNames
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.Plans
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.domain.usecase.GetPlansUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyShapes
import com.schwarckstudio.lionfitness.ui.components.exercises.bestSide
import com.schwarckstudio.lionfitness.ui.components.exercises.colorIn
import com.schwarckstudio.lionfitness.ui.components.exercises.exerciseFigure
import com.schwarckstudio.lionfitness.ui.components.exercises.focusFor
import com.schwarckstudio.lionfitness.ui.components.exercises.main
import com.schwarckstudio.lionfitness.ui.theme.appearance
import com.schwarckstudio.lionfitness.ui.theme.design
import com.schwarckstudio.lionfitness.ui.theme.lionColors
import com.schwarckstudio.lionfitness.util.weekStart
import com.schwarckstudio.lionfitness.watch.WatchJson
import com.schwarckstudio.lionfitness.watch.WatchPaths
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.packed
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/** Le cuenta al reloj qué toca, qué rutinas hay y con qué pesos. Solo si hay un reloj con la app, y solo cuando algo cambia. */
@Singleton
class WatchSync @Inject constructor(
    @ApplicationContext private val context: Context, private val getPlans: GetPlansUseCase, private val getReports: GetWorkoutReportsUseCase, private val exercises: ExerciseRepository,
    private val workouts: WorkoutRepository, private val settings: SettingsRepository, private val users: UserRepository
) {
    private val data = Wearable.getDataClient(context)
    private var sent: WatchPlan? = null

    @OptIn(FlowPreview::class)
    suspend fun follow() = settings.hasWatch.distinctUntilChanged().collectLatest { has ->
        if (has) told().debounce(SETTLES).collectLatest { tell(it) }
    }

    /** Una sola vez y ya, sin que la app esté abierta. */
    suspend fun tellNow() = tell(told().first())

    private fun told() = combine(getPlans(), getReports(), exercises.getAllExercises(), settings.appearance, settings.design) { plans, reports, catalog, look, design ->
        val monday = LocalDate.now().weekStart()
        val days = reports.map { Instant.ofEpochMilli(it.session.startTime).atZone(ZoneId.systemDefault()).toLocalDate() }.toSet()
        Told(plans, catalog, (0L..6L).map { monday.plusDays(it) in days }, monday, look, design)
    }

    private class Told(
        val plans: Plans, val catalog: List<Exercise>, val trained: List<Boolean>, val monday: LocalDate,
        val look: com.schwarckstudio.lionfitness.ui.theme.Appearance, val design: com.schwarckstudio.lionfitness.ui.theme.DesignTokens
    )

    private suspend fun tell(told: Told) = withContext(Dispatchers.Default) {
        val plan = planFor(told)
        if (plan.copy(sentAt = 0) == sent) return@withContext
        try {
            data.putDataItem(PutDataRequest.create(WatchPaths.PLAN).setData(packed(WatchJson.encodeToString(WatchPlan.serializer(), plan))).setUrgent()).await()
            sent = plan.copy(sentAt = 0)
        } catch (problem: ApiException) {
            Log.i("WatchSync", "El reloj se queda con lo de antes: ${problem.statusCode}")
        }
    }

    private suspend fun planFor(told: Told): WatchPlan {
        val colors = lionColors(true, told.look, told.design.colors)
        val form = BodyForm.of(settings.bodyForm.first(), users.profile.first().gender)
        val plates = settings.availablePlates.first()
        val bar = settings.barWeight.first()
        val catalog = told.catalog.associateBy { it.id }
        // Las más nuevas y las del plan primero: si alguien tiene cientos, al reloj van las que usa
        val routines = (listOfNotNull(told.plans.next?.what) + told.plans.routines.map { it.look }.sortedByDescending { it.last?.day }).distinctBy { it.id }.filter { look -> look.exercises.any { it.sets.isNotEmpty() } }.take(MOST)
        val short = shortNames(routines.flatMap { look -> look.exercises.map { it.name } })
        val facts = routines.flatMap { it.exercises }.distinctBy { it.exerciseId }.associate { line ->
            val id = line.exerciseId
            val exercise = catalog[id]
            val equipment = exercise?.equipment.orEmpty()
            id to WatchFacts(
                exercise, exerciseFigure(exercise?.name.orEmpty())?.name ?: ANY_FIGURE, workouts.getLastSessionForExercise(id)?.sets?.filter { it.exerciseId == id }.orEmpty(),
                loadStep(equipment, plates), bar.takeIf { BARBELL in equipment.lowercase() && exercise?.measure == Measure.WEIGHT },
                isBack = bestSide(form, line.work.main()) === BodyShapes.back(form)
            )
        }
        fun figureOf(look: RoutineLook) = look.exercises.firstOrNull { line -> line.sets.any { it.type != SetType.WARMUP } }?.let { facts[it.exerciseId]?.figure } ?: ANY_FIGURE
        return WatchPlan(
            sentAt = System.currentTimeMillis(), todayId = told.plans.next?.takeIf { it.daysAhead == 0 }?.what?.id, trained = told.trained, monday = told.monday.toEpochDay(),
            planned = told.plans.weekly.firstOrNull { it.isActive }?.week?.days?.count { it != null }?.takeIf { it > 0 }, restSeconds = settings.restTimerDuration.first(), plates = plates.sortedDescending(),
            routines = routines.map { look -> look.forWatch(look.colorIn(colors).toArgb(), figureOf(look), form == BodyForm.Female, bestSide(form, look.shape.focusFor(look.kind)) === BodyShapes.back(form), short) { facts.getValue(it) } }
        )
    }

    private companion object {
        const val SETTLES = 1_500L
        const val BARBELL = "barbell"
        const val ANY_FIGURE = "PressFlatBb"
        /** Lo que cabe de sobra en un envío: el sistema corta a los 100 KB. */
        const val MOST = 24
    }
}
