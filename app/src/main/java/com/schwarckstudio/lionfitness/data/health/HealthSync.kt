package com.schwarckstudio.lionfitness.data.health

import android.util.Log
import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.dao.VitalDao
import com.schwarckstudio.lionfitness.data.local.dao.WorkoutDao
import com.schwarckstudio.lionfitness.data.model.Vital
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.HealthPart
import com.schwarckstudio.lionfitness.domain.logic.HealthReading
import com.schwarckstudio.lionfitness.domain.logic.heard
import com.schwarckstudio.lionfitness.domain.logic.measuresToBring
import com.schwarckstudio.lionfitness.domain.logic.measuresToSend
import com.schwarckstudio.lionfitness.domain.logic.nightsOf
import com.schwarckstudio.lionfitness.domain.logic.vitalsByDay
import com.schwarckstudio.lionfitness.domain.logic.withoutPulse
import com.schwarckstudio.lionfitness.domain.logic.withoutPulseLine
import com.schwarckstudio.lionfitness.domain.logic.workoutsToSend
import com.schwarckstudio.lionfitness.watch.PulseZone
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Lo que se cruzó la última vez. [since]: hasta cuándo se miró. [sent]: los entrenos que ya están allí. [measures]: la huella de las medidas mandadas. [lines]: ya se buscó la curva de los entrenos de antes. */
@kotlinx.serialization.Serializable
data class HealthMark(val since: Long = 0, val sent: Set<String> = emptySet(), val measures: Int = 0, val lines: Boolean = false)

/** Cruza con Health Connect lo que la persona haya encendido, y solo eso. Room sigue mandando: lo de fuera nunca pisa lo escrito aquí. */
@Singleton
class HealthSync @Inject constructor(
    private val store: HealthStore, private val workouts: WorkoutDao, private val body: BodyDao, private val vitals: VitalDao, private val settings: SettingsRepository,
    private val users: UserRepository
) {
    private val lock = Mutex()

    suspend fun sync(now: Instant = Instant.now()) = lock.withLock {
        try {
            val parts = settings.healthParts.first().filter { store.allows(it) }
            if (parts.isEmpty()) return@withLock
            var mark = settings.healthMark.first()
            if (HealthPart.Workouts in parts) mark = mark.copy(sent = sendWorkouts(mark))
            if (HealthPart.Body in parts) mark = mark.copy(measures = crossMeasures(mark, now))
            if (HealthPart.Pulse in parts) {
                bringPulse(now)
                bringPulseLines(mark, now)
                mark = mark.copy(lines = true)
            }
            if (HealthPart.Rest in parts) bringVitals(mark, now)
            settings.setHealthMark(mark.copy(since = now.toEpochMilli()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Se vuelve a intentar la próxima vez que se abra la app: no se dio por hecho nada
            Log.w("Health", "No se pudo cruzar con Health Connect: ${e.javaClass.simpleName}")
        }
    }

    private suspend fun sendWorkouts(mark: HealthMark): Set<String> {
        val (news, gone) = workoutsToSend(workouts.getAllSessions().first(), mark.sent, mark.since)
        if (news.isNotEmpty()) store.send(news)
        if (gone.isNotEmpty()) store.removeWorkouts(gone)
        return mark.sent - gone + news.map { it.id }
    }

    private suspend fun crossMeasures(mark: HealthMark, now: Instant): Int {
        // Un reloj o una báscula pueden tardar en pasar lo suyo: se mira también un poco antes
        val from = maxOf(Instant.ofEpochMilli(mark.since).minus(LATE), now.minus(HISTORY))
        val news = measuresToBring(body.getAll().first(), store.measures(from), from.toEpochMilli())
        if (news.isNotEmpty()) body.save(news)
        val mine = measuresToSend(body.getAll().first())
        if (mine.isNotEmpty() && mine.hashCode() != mark.measures) store.sendMeasures(mine)
        return mine.hashCode()
    }

    private suspend fun bringPulse(now: Instant) = withoutPulse(workouts.getAllSessions().first(), now.toEpochMilli()).forEach { session ->
        val pulse = store.pulse(Instant.ofEpochMilli(session.startTime), Instant.ofEpochMilli(session.endTime ?: return@forEach)) ?: return@forEach
        workouts.updateSession(session.copy(avgHeartRate = pulse.average, maxHeartRate = pulse.highest))
    }

    /** La curva de los entrenos en que no la midió nuestro reloj. La primera vez, la de todos los que Health Connect deja ver. */
    private suspend fun bringPulseLines(mark: HealthMark, now: Instant) {
        val since = if (mark.lines) maxOf(Instant.ofEpochMilli(mark.since).minus(LATE), now.minus(HISTORY)) else now.minus(HISTORY)
        val most = PulseZone.topFor(users.profile.first().age)
        withoutPulseLine(workouts.getAllSessions().first(), since.toEpochMilli()).forEach { session ->
            session.heard(store.beats(Instant.ofEpochMilli(session.startTime), Instant.ofEpochMilli(session.endTime ?: return@forEach)), most)?.let { workouts.updateSession(it) }
        }
    }

    /** Lo dormido y lo demás que mide el reloj. Se miran días enteros: con medio, la media de un día saldría de la mitad de sus lecturas. */
    private suspend fun bringVitals(mark: HealthMark, now: Instant) {
        val since = if (vitals.getAll().first().isEmpty()) now.minus(HISTORY) else maxOf(Instant.ofEpochMilli(mark.since).minus(LATE), now.minus(HISTORY))
        val zone = ZoneId.systemDefault()
        val from = since.atZone(zone).toLocalDate().atStartOfDay(zone).toInstant()
        val sleeps = store.sleeps(from)
        val pulses = nightsOf(sleeps).mapNotNull { night ->
            store.pulse(Instant.ofEpochMilli(night.from), Instant.ofEpochMilli(night.to))?.let { HealthReading(Vital.PULSE, night.to, it.average.toDouble(), night.source) }
        }
        val news = vitalsByDay(sleeps, store.readings(from) + pulses)
        if (news.isNotEmpty()) vitals.save(news)
    }

    private companion object {
        val LATE: Duration = Duration.ofDays(1)

        /** Sin otro permiso más, Health Connect no enseña lo de antes. */
        val HISTORY: Duration = Duration.ofDays(30)
    }
}
