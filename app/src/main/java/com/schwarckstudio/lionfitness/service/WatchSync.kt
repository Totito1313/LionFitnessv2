package com.schwarckstudio.lionfitness.service

import android.content.Context
import android.util.Log
import androidx.compose.ui.graphics.toArgb
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.HeatBy
import com.schwarckstudio.lionfitness.domain.logic.dayHeat
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.ExerciseGoal
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.domain.logic.WatchFacts
import com.schwarckstudio.lionfitness.domain.logic.forWatch
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.domain.logic.loadStep
import com.schwarckstudio.lionfitness.domain.logic.shortNames
import com.schwarckstudio.lionfitness.domain.logic.strongest
import com.schwarckstudio.lionfitness.domain.logic.totalWork
import com.schwarckstudio.lionfitness.domain.logic.weekStreak
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.Plans
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.domain.model.readyItems
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.domain.usecase.GetCoachFactsUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetPlansUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyShapes
import com.schwarckstudio.lionfitness.ui.components.exercises.bestSide
import com.schwarckstudio.lionfitness.ui.components.exercises.colorIn
import com.schwarckstudio.lionfitness.ui.components.exercises.exerciseFigure
import com.schwarckstudio.lionfitness.ui.components.exercises.focusFor
import com.schwarckstudio.lionfitness.ui.components.exercises.main
import com.schwarckstudio.lionfitness.ui.components.exercises.toneIn
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.appearance
import com.schwarckstudio.lionfitness.ui.theme.design
import com.schwarckstudio.lionfitness.ui.theme.lionColors
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import com.schwarckstudio.lionfitness.watch.PulseZone
import com.schwarckstudio.lionfitness.watch.WatchDay
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchJson
import com.schwarckstudio.lionfitness.watch.WatchPast
import com.schwarckstudio.lionfitness.watch.WatchPastLine
import com.schwarckstudio.lionfitness.watch.WatchPaths
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.WatchRecord
import com.schwarckstudio.lionfitness.watch.WatchStats
import com.schwarckstudio.lionfitness.watch.WatchWeek
import com.schwarckstudio.lionfitness.watch.packed
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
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
    private val workouts: WorkoutRepository, private val settings: SettingsRepository, private val users: UserRepository, private val getFacts: GetCoachFactsUseCase,
    private val body: BodyDao
) {
    private val data = Wearable.getDataClient(context)
    private var sent: WatchPlan? = null

    @OptIn(FlowPreview::class)
    suspend fun follow() = combine(settings.hasWatch, settings.modulesOff) { has, off -> has && Module.Watch !in off }.distinctUntilChanged().collectLatest { has ->
        if (has) told().debounce(SETTLES).collectLatest { tell(it) }
    }

    /** Una sola vez y ya, sin que la app esté abierta. */
    suspend fun tellNow() = tell(told().first())

    private fun told() = combine(getPlans(), getReports(), exercises.getAllExercises(), settings.appearance, settings.design) { plans, reports, catalog, look, design ->
        val monday = LocalDate.now().weekStart()
        val days = reports.map { Instant.ofEpochMilli(it.session.startTime).atZone(ZoneId.systemDefault()).toLocalDate() }.toSet()
        Told(plans, catalog, reports, (0L..6L).map { monday.plusDays(it) in days }, monday, look, design)
    }.combine(combine(settings.exerciseGoals, settings.unitSystem, ::Pair)) { told, _ -> told }

    private class Told(
        val plans: Plans, val catalog: List<Exercise>, val reports: List<WorkoutReport>, val trained: List<Boolean>, val monday: LocalDate,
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

    /** Cómo se dibuja un entreno en el reloj: su color y en qué cuerpo. */
    class Style(val color: Int, val isWoman: Boolean)

    suspend fun styleOf(routineId: String?): Style {
        val colors = lionColors(true, settings.appearance.first(), settings.design.first().colors)
        val look = routineId?.let { id -> getPlans().first().routines.map { it.look }.find { it.id == id } }
        return Style((look?.colorIn(colors) ?: colors.RoutineFull).toArgb(), form() == BodyForm.Female)
    }

    /** Lo que el reloj necesita de cada ejercicio de un entreno en marcha, sin sus series. */
    suspend fun shapesOf(doing: List<ActiveWorkoutExercise>): Map<String, WatchExercise> = withContext(Dispatchers.Default) {
        val short = shortNames(doing.map { it.exerciseName })
        val kit = kit()
        doing.associate { line ->
            val exercise = exercises.getExerciseById(line.exerciseId).first()
            val facts = factsOf(line.exerciseId, exercise, line.work, emptyList(), kit)
            line.exerciseId to facts.about(line.exerciseId, short[line.exerciseName] ?: line.exerciseName, line.measure, line.work)
        }
    }

    private suspend fun form() = BodyForm.of(settings.bodyForm.first(), users.profile.first().gender)

    private class Kit(val form: BodyForm, val plates: Set<Double>, val bar: Double, val bodyKg: Double?, val goals: Map<String, ExerciseGoal>)

    private suspend fun kit() = Kit(
        form(), settings.availablePlates.first(), settings.barWeight.first(),
        body.getAll().first().filter { it.metric == BodyMetric.WEIGHT }.maxByOrNull { it.day }?.value ?: users.profile.first().weight,
        settings.exerciseGoals.first()
    )

    private fun factsOf(id: String, exercise: Exercise?, work: BodyWork, last: List<WorkoutSetEntity>, kit: Kit): WatchFacts {
        val equipment = exercise?.equipment.orEmpty()
        return WatchFacts(
            exercise, exerciseFigure(exercise?.name.orEmpty())?.name ?: ANY_FIGURE, last, loadStep(equipment, kit.plates), kit.bar.takeIf { BARBELL in equipment.lowercase() && exercise?.measure == Measure.WEIGHT },
            isBack = bestSide(kit.form, work.main()) === BodyShapes.back(kit.form), bodyKg = kit.bodyKg, goal = kit.goals[id]
        )
    }

    /** Los últimos entrenos, para verlos en el reloj sin sacar el teléfono. */
    private fun past(told: Told, colors: LionColors): List<WatchPast> = told.reports.take(PAST).map { report ->
        val short = shortNames(report.exercises.mapNotNull { it.name })
        val lines = report.exercises.map { done ->
            val best = done.best
            WatchPastLine(
                short[done.name] ?: done.name.orEmpty(), exerciseFigure(done.name.orEmpty())?.name ?: ANY_FIGURE, done.workingSets.size, best?.weight ?: 0.0, best?.reps ?: 0, best?.timeDuration, done.record != null,
                done.sets.any { it.countedByWatch }
            )
        }
        WatchPast(
            report.id, report.name, (toneIn(colors, report.ownColor) ?: kindOf(report.exercises.map { it.work to it.workingSets.size }).colorIn(colors)).toArgb(), lines.firstOrNull()?.figure ?: ANY_FIGURE, report.startTime,
            (report.seconds / 60).toInt(), report.volumeKg, report.workingSets, report.records.size, lines
        )
    }

    /** La semana de lunes a domingo: lo hecho, con lo que se trabajó, y lo que falta de la rutina semanal que se sigue. */
    private fun weekOf(told: Told, colors: LionColors, form: BodyForm): WatchWeek {
        val active = told.plans.weekly.firstOrNull { it.isActive }
        val done = told.reports.groupBy { it.startTime.toLocalDate() }
        val days = (0..6).map { index ->
            val made = done[told.monday.plusDays(index.toLong())]?.maxByOrNull { it.workingSets }
            val planned = active?.week?.days?.getOrNull(index)
            if (made != null) {
                val kind = kindOf(made.exercises.map { it.work to it.workingSets.size })
                val shape = made.exercises.map { it.work }.strongest()
                WatchDay(made.name, (toneIn(colors, made.ownColor) ?: kind.colorIn(colors)).toArgb(), shape.forWatch(), bestSide(form, shape.focusFor(kind)) === BodyShapes.back(form), made.exercises.size, (made.seconds / 60).toInt(), true, made.volumeKg)
            } else planned?.let { look -> WatchDay(look.name, look.colorIn(colors).toArgb(), look.shape.forWatch(), bestSide(form, look.shape.focusFor(look.kind)) === BodyShapes.back(form), look.exercises.size, look.minutes, kilos = look.last?.kilos ?: look.plannedKilos) }
        }
        val week = (0L..6L).flatMap { done[told.monday.plusDays(it)].orEmpty() }
        return WatchWeek(days, active?.name, active?.lead?.name, active?.lead?.week ?: 0, active?.lead?.weeks ?: 0, week.sumOf { it.volumeKg }, week.sumOf { it.workingSets }, week.sumOf { (it.seconds / 60).toInt() })
    }

    /** Lo que enseñan los widgets del reloj, además de lo de hoy y la semana. */
    private fun statsOf(told: Told, colors: LionColors, form: BodyForm): WatchStats {
        val byWeek = told.reports.groupBy { it.startTime.toLocalDate().weekStart() }
        val thisWeek = byWeek[told.monday].orEmpty()
        val work = thisWeek.flatMap { report -> report.exercises.map { it.work to it.workingSets.size } }.totalWork()
        val shades = MusclePart.entries.associate { it.name to work.shade(it) }
        val most = shades.values.max()
        val broken = told.reports.firstOrNull { it.records.isNotEmpty() }
        return WatchStats(
            weekStreak(told.reports.map { it.startTime.toLocalDate() }.toSet(), LocalDate.now()), (WEEKS - 1 downTo 0).map { ago -> byWeek[told.monday.minusWeeks(ago.toLong())].orEmpty().sumOf { it.volumeKg } },
            if (most > 0) shades.filterValues { it > 0 }.mapValues { it.value / most } else emptyMap(),
            broken?.records?.first()?.let { made ->
                val best = made.record?.mark ?: return@let null
                WatchRecord(
                    made.name.orEmpty(), best.weight, best.reps, best.seconds, broken.startTime.toLocalDate().toEpochDay(), made.work.forWatch(), bestSide(form, made.work.main()) === BodyShapes.back(form),
                    (toneIn(colors, broken.ownColor) ?: kindOf(broken.exercises.map { it.work to it.workingSets.size }).colorIn(colors)).toArgb()
                )
            },
            sets = (WEEKS - 1 downTo 0).map { ago -> byWeek[told.monday.minusWeeks(ago.toLong())].orEmpty().sumOf { it.workingSets } },
            heat = LocalDate.now().let { today ->
                val heat = dayHeat(told.reports.groupBy { it.startTime.toLocalDate() }.filterKeys { YearMonth.from(it) == YearMonth.from(today) }, HeatBy.Volume)
                (1..today.lengthOfMonth()).map { heat[today.withDayOfMonth(it)] ?: 0 }
            },
            heatMonth = LocalDate.now().let { it.year * 12 + it.monthValue }
        )
    }

    private suspend fun planFor(told: Told): WatchPlan {
        val colors = lionColors(true, told.look, told.design.colors)
        val kit = kit()
        val form = kit.form
        val plates = kit.plates
        val catalog = told.catalog.associateBy { it.id }
        // Las más nuevas y las del plan primero: si alguien tiene cientos, al reloj van las que usa
        val routines = (listOfNotNull(told.plans.next?.what) + told.plans.routines.map { it.look }.sortedByDescending { it.last?.day }).distinctBy { it.id }.filter { look -> look.exercises.any { it.sets.isNotEmpty() } }.take(MOST)
        // Las prearmadas, para quien no tiene rutinas o quiere otra cosa ese día; las que ya guardó están entre las suyas
        val ready = getFacts().first().let { context -> readyItems(context.facts, context.rules, told.plans.routines.map { it.look }) }.filter { it.savedAs == null }.map { it.look }
        val short = shortNames((routines + ready).flatMap { look -> look.exercises.map { it.name } })
        val facts = (routines + ready).flatMap { it.exercises }.distinctBy { it.exerciseId }.associate { line ->
            val id = line.exerciseId
            id to factsOf(id, catalog[id], line.work, workouts.getLastSessionForExercise(id)?.sets?.filter { it.exerciseId == id }.orEmpty(), kit)
        }
        fun figureOf(look: RoutineLook) = look.exercises.firstOrNull { line -> line.sets.any { it.type != SetType.WARMUP } }?.let { facts[it.exerciseId]?.figure } ?: ANY_FIGURE
        return WatchPlan(
            sentAt = System.currentTimeMillis(), todayId = told.plans.next?.takeIf { it.daysAhead == 0 }?.what?.id, trained = told.trained, monday = told.monday.toEpochDay(),
            planned = told.plans.weekly.firstOrNull { it.isActive }?.week?.days?.count { it != null }?.takeIf { it > 0 }, restSeconds = settings.restTimerDuration.first(), plates = plates.sortedDescending(), recent = past(told, colors),
            week = weekOf(told, colors, form), stats = statsOf(told, colors, form), isPounds = settings.unitSystem.first() == Units.IMPERIAL, topPulse = PulseZone.topFor(users.profile.first().age),
            recentExercises = lately(told, catalog, kit), freeColor = colors.RoutineFull.toArgb(),
            routines = routines.map { it to false }.plus(ready.map { it to true }).map { (look, isReady) ->
                look.forWatch(look.colorIn(colors).toArgb(), figureOf(look), form == BodyForm.Female, bestSide(form, look.shape.focusFor(look.kind)) === BodyShapes.back(form), short, isReady) { facts.getValue(it) }
            }
        )
    }

    /** Lo último que se hizo, un ejercicio detrás de otro, para poder entrenar sin rutina desde el reloj. */
    private fun lately(told: Told, catalog: Map<String, Exercise>, kit: Kit): List<WatchExercise> {
        val done = told.reports.flatMap { it.exercises }.distinctBy { it.exerciseId }.filter { it.exerciseId in catalog && it.workingSets.isNotEmpty() }.take(LATELY)
        val short = shortNames(done.mapNotNull { it.name })
        return done.map { one -> factsOf(one.exerciseId, catalog[one.exerciseId], one.work, one.sets, kit).alone(one.exerciseId, short[one.name] ?: one.name.orEmpty(), one.measure, one.work) }
    }

    private companion object {
        const val SETTLES = 1_500L
        const val BARBELL = "barbell"
        const val ANY_FIGURE = "PressFlatBb"
        /** Lo que cabe de sobra en un envío: el sistema corta a los 100 KB. */
        const val MOST = 24
        const val PAST = 5
        /** Los ejercicios sueltos que se llevan, además de los de las rutinas. */
        const val LATELY = 20
        /** Las semanas de la gráfica de kilos. */
        const val WEEKS = 8
    }
}
