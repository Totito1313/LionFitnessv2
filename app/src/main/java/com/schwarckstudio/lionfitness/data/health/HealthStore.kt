package com.schwarckstudio.lionfitness.data.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.BasalMetabolicRateRecord
import androidx.health.connect.client.records.BodyFatRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.OxygenSaturationRecord
import androidx.health.connect.client.records.Record
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.Vo2MaxRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Mass
import androidx.health.connect.client.units.Percentage
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Vital
import com.schwarckstudio.lionfitness.domain.logic.HealthMeasure
import com.schwarckstudio.lionfitness.domain.logic.HealthPart
import com.schwarckstudio.lionfitness.domain.logic.HealthReading
import com.schwarckstudio.lionfitness.domain.logic.HealthSleep
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt
import kotlin.reflect.KClass

/** Si este teléfono tiene Health Connect. Desde Android 14 viene puesto; antes es una app que se instala. */
enum class HealthStatus { Ready, Missing, Unsupported }

data class Pulse(val average: Int, val highest: Int)

/** El almacén de salud de Android. Aparte, para poder probar lo que se decide sin él. */
interface HealthStore {
    val status: HealthStatus
    fun permissionsFor(part: HealthPart): Set<String>
    suspend fun allows(part: HealthPart): Boolean

    /** Mandar lo mismo dos veces lo corrige, no lo repite. */
    suspend fun send(sessions: List<WorkoutSessionEntity>)
    suspend fun removeWorkouts(ids: Set<String>)
    suspend fun sendMeasures(measures: List<BodyMeasurementEntity>)

    /** Lo que apuntaron otras apps desde [from]. */
    suspend fun measures(from: Instant): List<HealthMeasure>

    /** Lo dormido desde [from], de lo que haya permiso. */
    suspend fun sleeps(from: Instant): List<HealthSleep>

    /** Oxígeno, VO₂ y lo que gasta el cuerpo parado, desde [from], de lo que haya permiso. */
    suspend fun readings(from: Instant): List<HealthReading>

    /** Null si nada midió el pulso en ese rato, o no hay permiso para saberlo. */
    suspend fun pulse(from: Instant, to: Instant): Pulse?

    /** Cada lectura del pulso de ese rato, con su hora. Vacío si no hay ninguna o no hay permiso. */
    suspend fun beats(from: Instant, to: Instant): List<Pair<Long, Int>>
}

@Singleton
class HealthConnectStore @Inject constructor(@ApplicationContext private val context: Context) : HealthStore {
    private val client by lazy { HealthConnectClient.getOrCreate(context) }

    override val status: HealthStatus
        get() = when (HealthConnectClient.getSdkStatus(context)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthStatus.Ready
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthStatus.Missing
            else -> HealthStatus.Unsupported
        }

    override fun permissionsFor(part: HealthPart): Set<String> = when (part) {
        HealthPart.Workouts -> setOf(HealthPermission.getWritePermission(ExerciseSessionRecord::class))
        HealthPart.Body -> listOf(WeightRecord::class, BodyFatRecord::class).flatMap { listOf(HealthPermission.getReadPermission(it), HealthPermission.getWritePermission(it)) }.toSet()
        HealthPart.Pulse -> setOf(HealthPermission.getReadPermission(HeartRateRecord::class))
        HealthPart.Rest -> Vitals.map { HealthPermission.getReadPermission(it) }.toSet()
    }

    override suspend fun allows(part: HealthPart): Boolean {
        if (status != HealthStatus.Ready) return false
        val given = client.permissionController.getGrantedPermissions()
        // De lo del descanso se puede dar solo una parte: se enseña lo que se dé
        return if (part == HealthPart.Rest) permissionsFor(part).any { it in given && it != HealthPermission.getReadPermission(HeartRateRecord::class) } else given.containsAll(permissionsFor(part))
    }

    private suspend fun canRead(type: KClass<out Record>) = HealthPermission.getReadPermission(type) in client.permissionController.getGrantedPermissions()

    override suspend fun send(sessions: List<WorkoutSessionEntity>) = insert(sessions.map { session ->
        val start = Instant.ofEpochMilli(session.startTime)
        val end = Instant.ofEpochMilli(session.endTime ?: session.startTime)
        ExerciseSessionRecord(
            startTime = start, startZoneOffset = offsetAt(start), endTime = end, endZoneOffset = offsetAt(end), exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING, title = session.name,
            metadata = Metadata.activelyRecorded(Phone, workoutId(session.id), session.updatedAt)
        )
    })

    override suspend fun removeWorkouts(ids: Set<String>) {
        ids.chunked(MOST_AT_ONCE).forEach { client.deleteRecords(ExerciseSessionRecord::class, emptyList(), it.map(::workoutId)) }
    }

    /** Una medida es de un día: se cuenta a mediodía, para que ningún cambio de hora la mueva a otro. */
    override suspend fun sendMeasures(measures: List<BodyMeasurementEntity>) = insert(measures.mapNotNull { measure ->
        val time = LocalDate.ofEpochDay(measure.day).atTime(LocalTime.NOON).atZone(ZoneId.systemDefault()).toInstant().coerceAtMost(Instant.now())
        val metadata = Metadata.manualEntry("${measure.metric}:${measure.day}", System.currentTimeMillis(), Phone)
        when (measure.metric) {
            BodyMetric.WEIGHT -> WeightRecord(time = time, zoneOffset = offsetAt(time), weight = Mass.kilograms(measure.value), metadata = metadata)
            BodyMetric.FAT -> BodyFatRecord(time = time, zoneOffset = offsetAt(time), percentage = Percentage(measure.value), metadata = metadata)
            else -> null
        }
    })

    override suspend fun measures(from: Instant): List<HealthMeasure> =
        read(WeightRecord::class, from).map { HealthMeasure(BodyMetric.WEIGHT, it.time.toEpochMilli(), (it.weight.inKilograms * 100).roundToInt() / 100.0, it.metadata.dataOrigin.packageName.appName) } +
            read(BodyFatRecord::class, from).map { HealthMeasure(BodyMetric.FAT, it.time.toEpochMilli(), (it.percentage.value * 10).roundToInt() / 10.0, it.metadata.dataOrigin.packageName.appName) }

    override suspend fun sleeps(from: Instant): List<HealthSleep> = if (!canRead(SleepSessionRecord::class)) emptyList() else read(SleepSessionRecord::class, from).map { night ->
        val awake = night.stages.filter { it.stage in Awake }.sumOf { it.endTime.toEpochMilli() - it.startTime.toEpochMilli() }
        HealthSleep(night.startTime.toEpochMilli(), night.endTime.toEpochMilli(), awake, night.metadata.dataOrigin.packageName.appName)
    }

    override suspend fun readings(from: Instant): List<HealthReading> = buildList {
        if (canRead(OxygenSaturationRecord::class)) addAll(read(OxygenSaturationRecord::class, from).map { HealthReading(Vital.OXYGEN, it.time.toEpochMilli(), it.percentage.value, it.metadata.dataOrigin.packageName.appName) })
        if (canRead(Vo2MaxRecord::class)) addAll(read(Vo2MaxRecord::class, from).map { HealthReading(Vital.VO2, it.time.toEpochMilli(), it.vo2MillilitersPerMinuteKilogram, it.metadata.dataOrigin.packageName.appName) })
        if (canRead(BasalMetabolicRateRecord::class)) addAll(read(BasalMetabolicRateRecord::class, from).map { HealthReading(Vital.BASAL, it.time.toEpochMilli(), it.basalMetabolicRate.inKilocaloriesPerDay, it.metadata.dataOrigin.packageName.appName) })
    }

    override suspend fun pulse(from: Instant, to: Instant): Pulse? {
        if (!canRead(HeartRateRecord::class)) return null
        val beats = client.aggregate(AggregateRequest(setOf(HeartRateRecord.BPM_AVG, HeartRateRecord.BPM_MAX), TimeRangeFilter.between(from, to)))
        return Pulse((beats[HeartRateRecord.BPM_AVG] ?: return null).toInt(), (beats[HeartRateRecord.BPM_MAX] ?: return null).toInt())
    }

    override suspend fun beats(from: Instant, to: Instant): List<Pair<Long, Int>> {
        if (!canRead(HeartRateRecord::class)) return emptyList()
        return read(HeartRateRecord::class, TimeRangeFilter.between(from, to)).flatMap { it.samples }.map { it.time.toEpochMilli() to it.beatsPerMinute.toInt() }
    }

    private suspend fun insert(records: List<Record>) = records.chunked(MOST_AT_ONCE).forEach { client.insertRecords(it) }

    /** Todo lo que no escribió esta app. */
    private suspend fun <T : Record> read(type: KClass<T>, from: Instant): List<T> = read(type, TimeRangeFilter.after(from))

    private suspend fun <T : Record> read(type: KClass<T>, time: TimeRangeFilter): List<T> = buildList {
        var page: String? = null
        do {
            val answer = client.readRecords(ReadRecordsRequest(type, time, pageToken = page))
            addAll(answer.records.filter { it.metadata.dataOrigin.packageName != context.packageName })
            page = answer.pageToken
        } while (page != null)
    }

    private fun offsetAt(time: Instant) = ZoneId.systemDefault().rules.getOffset(time)

    private companion object {
        /** Lo que Health Connect acepta de una vez. */
        const val MOST_AT_ONCE = 500
        val Phone = Device(type = Device.TYPE_PHONE)
        val Vitals = listOf(SleepSessionRecord::class, OxygenSaturationRecord::class, HeartRateRecord::class, Vo2MaxRecord::class, BasalMetabolicRateRecord::class)
        val Awake = setOf(SleepSessionRecord.STAGE_TYPE_AWAKE, SleepSessionRecord.STAGE_TYPE_AWAKE_IN_BED, SleepSessionRecord.STAGE_TYPE_OUT_OF_BED)
        fun workoutId(id: String) = "workout:$id"

        /** El nombre con que se conoce a quien lo apuntó. */
        val String.appName: String
            get() = when {
                startsWith("com.sec.android.app.shealth") -> "Samsung Health"
                startsWith("com.google.android.apps.fitness") -> "Google Fit"
                startsWith("com.fitbit") -> "Fitbit"
                startsWith("com.garmin") -> "Garmin"
                startsWith("com.withings") -> "Withings"
                else -> "Health Connect"
            }
    }
}
