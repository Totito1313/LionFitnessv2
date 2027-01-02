package com.schwarckstudio.lionfitness.data.local

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.model.Vital
import com.schwarckstudio.lionfitness.data.local.entity.SupplementIntakeEntity
import com.schwarckstudio.lionfitness.data.local.entity.SupplementPlanEntity
import com.schwarckstudio.lionfitness.data.local.entity.VitalEntity
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.GymVisitEntity
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgressPhotoEntity
import com.schwarckstudio.lionfitness.data.mapper.howMeasured
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.PainArea
import com.schwarckstudio.lionfitness.data.model.PhotoPose
import com.schwarckstudio.lionfitness.data.sync.ChangeTracking
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Actualizar la app no puede borrar nada de lo que ya estaba guardado. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class MigrationTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    // Sin destrucción de respaldo: si el esquema migrado no es el esperado, abrirla falla
    private fun open() = Room.databaseBuilder(context, LionDatabase::class.java, NAME)
        .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS).addCallback(ChangeTracking).allowMainThreadQueries().build()

    @After
    fun tearDown() {
        context.deleteDatabase(NAME)
    }

    /** La base de datos tal como la dejaba esa versión, según el esquema que se guardó de ella. */
    private fun create(version: Int, fill: SQLiteDatabase.() -> Unit) {
        val schema = JSONObject(File("schemas/${LionDatabase::class.java.name}/$version.json").readText()).getJSONObject("database")
        val file = context.getDatabasePath(NAME).apply { parentFile?.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            val entities = schema.getJSONArray("entities")
            for (i in 0 until entities.length()) {
                val entity = entities.getJSONObject(i)
                val indices = entity.optJSONArray("indices") ?: JSONArray()
                (listOf(entity) + List(indices.length()) { indices.getJSONObject(it) }).forEach {
                    db.execSQL(it.getString("createSql").replace("\${TABLE_NAME}", entity.getString("tableName")))
                }
            }
            val setup = schema.getJSONArray("setupQueries")
            for (i in 0 until setup.length()) db.execSQL(setup.getString(i))
            db.fill()
            db.version = version
        }
    }

    @Test
    fun version22GetsTheMeasurementsTableAndKeepsItsData() = runBlocking {
        create(23) {
            execSQL("INSERT INTO users (id, email, displayName, tier, isOnboarded) VALUES ('u1', 'ana@example.com', 'Ana', 'FREE', 1)")
            // La 22 era igual, pero sin la tabla de medidas
            execSQL("DROP TABLE body_measurements")
        }
        SQLiteDatabase.openDatabase(context.getDatabasePath(NAME).path, null, SQLiteDatabase.OPEN_READWRITE).use { it.version = 22 }

        val db = open()
        db.bodyDao().save(listOf(BodyMeasurementEntity(BodyMetric.WEIGHT, 20_000, 79.3)))
        assertEquals("Ana", db.userDao().getUserSync("u1")?.displayName)
        assertEquals(79.3, db.bodyDao().getAll().first().single().value, 0.0)
        db.close()
    }

    @Test
    fun version23LearnsHowItsExercisesAreMeasured() = runBlocking {
        create(23) {
            execSQL(
                "INSERT INTO exercises (id, name, bodyPart, equipment, target, secondaryMuscles, instructions, category, difficulty, language, isCustom) " +
                    "VALUES ('0001', 'Dominadas', 'back', 'body weight', 'lats', '[]', '[]', 'strength', '', 'es', 0)"
            )
        }

        val db = open()
        val exercise = db.exerciseDao().getExerciseById("0001").first()!!
        assertEquals("Dominadas", exercise.name)
        assertNull(exercise.measure)
        assertEquals(Measure.BODYWEIGHT, exercise.howMeasured)
        db.close()
    }

    @Test
    fun version24KeepsItsExercisesAndCanLearnTheirParts() = runBlocking {
        create(24) {
            execSQL(
                "INSERT INTO exercises (id, name, bodyPart, equipment, target, secondaryMuscles, instructions, category, difficulty, language, isCustom, user_notes) " +
                    "VALUES ('mio', 'Press raro', 'chest', 'other', 'chest', '[]', '[]', 'custom', '', 'es', 1, 'Despacio')"
            )
        }

        val db = open()
        val exercise = db.exerciseDao().getExerciseById("mio").first()!!
        assertEquals("Press raro" to "Despacio", exercise.name to exercise.userNotes)
        assertNull(exercise.parts)
        db.exerciseDao().upsertExercise(exercise.copy(parts = "CHEST_UPPER"))
        assertEquals("CHEST_UPPER", db.exerciseDao().getExerciseById("mio").first()!!.parts)
        db.close()
    }

    @Test
    fun version25KeepsEverythingAndCanStartItsJournal() = runBlocking {
        create(25) {
            execSQL(
                "INSERT INTO exercises (id, name, bodyPart, equipment, target, secondaryMuscles, instructions, category, difficulty, language, isCustom, user_notes) " +
                    "VALUES ('mio', 'Press raro', 'chest', 'other', 'chest', '[]', '[]', 'custom', '', 'es', 1, 'Despacio')"
            )
            execSQL("INSERT INTO body_measurements (metric, day, value) VALUES ('WEIGHT', 20000, 79.3)")
        }

        val db = open()
        val exercise = db.exerciseDao().getExerciseById("mio").first()!!
        assertEquals("Press raro" to "Despacio", exercise.name to exercise.userNotes)
        assertEquals(listOf(null, null, false), listOf(exercise.compound, exercise.sameAs, exercise.isFavorite))
        assertEquals(BodyMeasurementEntity(BodyMetric.WEIGHT, 20_000, 79.3), db.bodyDao().getAll().first().single())

        db.journalDao().saveEntries(listOf(JournalEntryEntity("n", day = 20_001, updatedAt = 1, feeling = 4, painArea = PainArea.Knee, pain = 1)))
        db.journalDao().savePhoto(ProgressPhotoEntity("f", day = 20_001, pose = PhotoPose.FRONT, fileName = "f"))
        assertEquals(PainArea.Knee, db.journalDao().getEntries().first().single().painArea)
        assertEquals(PhotoPose.FRONT, db.journalDao().getPhotos().first().single().pose)
        db.close()
    }

    @Test
    fun version26KeepsItsRoutinesAndLetsThemHaveAColour() = runBlocking {
        create(26) {
            execSQL(
                "INSERT INTO routines (id, name, isAiCreated, isSynced, isImported, executionCount, userNotes, muscleGroups, equipmentUsed, difficulty, recordsInRoutine, weightVolume, setVolume, achievedRecords, " +
                    "caloriesBurned, userBpm, avgRir, activeDuration, userDuration, suggestedDuration, iconKey, isFavorite, isDeleted) " +
                    "VALUES ('r', 'Empuje', 0, 0, 0, 3, 'Con calma', '[]', '[]', 'INTERMEDIATE', '[]', 0, 12, '[]', 0, 0, 0, 0, 0, 3300000, 'ICON_909', 1, 0)"
            )
        }

        val db = open()
        val routine = db.routineDao().getRoutineById("r").first()!!.routine
        assertEquals(listOf("Empuje", "Con calma", "ICON_909", true, null), listOf(routine.name, routine.userNotes, routine.iconKey, routine.isFavorite, routine.color))
        db.routineDao().setRoutineColor("r", "0C816B")
        assertEquals("0C816B", db.routineDao().getRoutineColors().first().single().color)
        db.routineDao().setRoutineColor("r", null)
        assertEquals(emptyList<Any>(), db.routineDao().getRoutineColors().first())
        db.close()
    }

    @Test
    fun version27KeepsItsDataAndNotesItAsNotYetInTheCloud() = runBlocking {
        create(27) {
            execSQL("INSERT INTO workout_sessions (id, name, startTime, endTime, source, totalCalories, avgHeartRate, maxHeartRate, totalVolumeKg, durationSeconds, isSynced, updatedAt) VALUES ('w', 'Empuje', 1, 2, 'PHONE', 0, 0, 0, 900, 3600, 0, 1)")
            execSQL("INSERT INTO body_measurements (metric, day, value) VALUES ('WEIGHT', 20000, 79.3)")
            execSQL(
                "INSERT INTO exercises (id, name, bodyPart, equipment, target, secondaryMuscles, instructions, category, difficulty, language, isCustom, isFavorite) " +
                    "VALUES ('lf_a', 'Press', 'chest', 'barbell', 'chest', '[]', '[]', 'strength', '', 'es', 0, 0), ('lf_b', 'Remo', 'back', 'barbell', 'lats', '[]', '[]', 'strength', '', 'es', 0, 1)"
            )
        }

        fun LionDatabase.pending() = runBlocking { syncDao().getChanges(100).map { "${it.kind} ${it.itemId}" }.sorted() }
        val db = open()
        assertEquals("Empuje", db.workoutDao().getAllSessions().first().single().name)
        assertEquals(listOf("mark lf_b", "measure WEIGHT:20000", "workout w"), db.pending())
        db.syncDao().forget(db.syncDao().getChanges(100).map { it.seq })
        db.close()

        // Al abrirla otra vez no se vuelve a apuntar lo que ya se subió
        val again = open()
        assertEquals(emptyList<String>(), again.pending())
        again.bodyDao().save(listOf(BodyMeasurementEntity(BodyMetric.WEIGHT, 20_001, 79.0)))
        assertEquals(listOf("measure WEIGHT:20001"), again.pending())
        again.close()
    }

    @Test
    fun version28KeepsItsSetsAndLearnsHowEachExerciseCounts() = runBlocking {
        create(28) {
            execSQL("INSERT INTO workout_sessions (id, name, startTime, endTime, source, totalCalories, avgHeartRate, maxHeartRate, totalVolumeKg, durationSeconds, isSynced, updatedAt) VALUES ('w', 'Empuje', 1, 2, 'PHONE', 0, 0, 0, 900, 3600, 0, 1)")
            execSQL(
                "INSERT INTO exercises (id, name, bodyPart, equipment, target, secondaryMuscles, instructions, category, difficulty, language, isCustom, isFavorite) " +
                    "VALUES ('lf_a', 'Press', 'chest', 'dumbbell', 'chest', '[]', '[]', 'strength', '', 'es', 0, 0)"
            )
            execSQL("INSERT INTO workout_sets (id, sessionId, exerciseId, setNumber, type, weight, reps, completedAt, isPersonalRecord) VALUES (1, 'w', 'lf_a', 1, 'NORMAL', 20, 10, 1, 0)")
        }

        val db = open()
        val set = db.workoutDao().getAllSessionsWithSets().first().single().sets.single()
        assertEquals(listOf(20.0, 10, null), listOf(set.weight, set.reps, set.supersetId))
        db.syncDao().forget(db.syncDao().getChanges(100).map { it.seq })
        db.exerciseDao().setLoadRule("lf_a", "1l")
        assertEquals("1l", db.exerciseDao().getExerciseById("lf_a").first()!!.loadRule)
        assertEquals("changing how it counts goes up with the rest", listOf("mark lf_a"), db.syncDao().getChanges(100).map { "${it.kind} ${it.itemId}" })
        db.close()
    }

    @Test
    fun version30KeepsItsJournalAndLearnsTheDoor() = runBlocking {
        create(30) { execSQL("INSERT INTO journal_entries (id, day, updatedAt, note) VALUES ('n', 20000, 1, 'Bien')") }

        val db = open()
        assertEquals("Bien", db.journalDao().getEntries().first().single().note)
        db.syncDao().forget(db.syncDao().getChanges(100).map { it.seq })
        db.gymVisitDao().save(GymVisitEntity(arrivedAt = 5))
        db.gymVisitDao().save(GymVisitEntity(arrivedAt = 5, leftAt = 9))
        assertEquals(listOf("visit 5"), db.syncDao().getChanges(100).map { "${it.kind} ${it.itemId}" })
        db.gymVisitDao().replace(GymVisitEntity(5, 9), GymVisitEntity(6, 9))
        assertEquals(listOf(GymVisitEntity(6, 9)), db.gymVisitDao().getAll().first())
        db.close()
    }

    @Test
    fun version31KeepsItsSetsAndNoneWasCountedByAWatch() = runBlocking {
        create(31) {
            execSQL("INSERT INTO workout_sessions (id, name, startTime, endTime, source, totalCalories, avgHeartRate, maxHeartRate, totalVolumeKg, durationSeconds, isSynced, updatedAt) VALUES ('w', 'Empuje', 1, 2, 'PHONE', 0, 0, 0, 0, 0, 0, 0)")
            execSQL(
                "INSERT INTO exercises (id, name, bodyPart, equipment, target, secondaryMuscles, instructions, category, difficulty, language, isCustom, isFavorite) " +
                    "VALUES ('lf_a', 'Press', 'chest', 'barbell', 'chest', '[]', '[]', 'strength', '', 'es', 0, 0)"
            )
            execSQL("INSERT INTO workout_sets (id, sessionId, exerciseId, setNumber, type, weight, reps, completedAt, isPersonalRecord) VALUES (1, 'w', 'lf_a', 1, 'NORMAL', 60, 8, 1, 0)")
        }

        val db = open()
        val session = db.workoutDao().getAllSessionsWithSets().first().single()
        assertEquals(listOf(60.0, 8, false), session.sets.single().let { listOf(it.weight, it.reps, it.countedByWatch) })
        db.workoutDao().saveWorkout(session.session.copy(id = "v"), listOf(session.sets.single().copy(id = 0, sessionId = "v", countedByWatch = true)))
        assertEquals(listOf(true), db.workoutDao().getAllSessionsWithSets().first().first { it.session.id == "v" }.sets.map { it.countedByWatch })
        db.close()
    }

    @Test
    fun version32KeepsItsWorkoutsAndTheirPulseHasNoZonesYet() = runBlocking {
        create(32) {
            execSQL("INSERT INTO workout_sessions (id, name, startTime, endTime, source, totalCalories, avgHeartRate, maxHeartRate, totalVolumeKg, durationSeconds, isSynced, updatedAt) VALUES ('w', 'Empuje', 1, 2, 'PHONE', 0, 121, 158, 0, 0, 0, 0)")
        }

        val db = open()
        assertEquals(listOf(121, 158, null), db.workoutDao().getAllSessions().first().single().let { listOf(it.avgHeartRate, it.maxHeartRate, it.pulseZones) })
        db.workoutDao().keepPulse("w", 125, 160, "0,60,120,30,0", null)
        assertEquals(listOf(125, 160, "0,60,120,30,0"), db.workoutDao().getAllSessions().first().single().let { listOf(it.avgHeartRate, it.maxHeartRate, it.pulseZones) })
        db.close()
    }

    @Test
    fun version34KeepsItsWorkoutsAndTheirPulseHasNoLineYet() = runBlocking {
        create(34) {
            execSQL("INSERT INTO workout_sessions (id, name, startTime, endTime, source, totalCalories, avgHeartRate, maxHeartRate, totalVolumeKg, durationSeconds, pulseZones, isSynced, updatedAt) VALUES ('w', 'Empuje', 1, 2, 'PHONE', 0, 121, 158, 0, 0, '0,60,0,0,0', 0, 0)")
        }

        val db = open()
        suspend fun kept() = db.workoutDao().getAllSessions().first().single().let { listOf(it.avgHeartRate, it.pulseZones, it.pulseLine) }
        assertEquals(listOf(121, "0,60,0,0,0", null), kept())
        db.workoutDao().keepPulse("w", 125, 160, "0,60,0,0,0", "0;5;110,130")
        db.workoutDao().keepPulse("w", 126, 160, "0,70,0,0,0", null)
        assertEquals("what does not bring a line does not erase it", listOf(126, "0,70,0,0,0", "0;5;110,130"), kept())
        db.close()
    }

    @Test
    fun version33KeepsItsMeasurementsAndCanKeepWhatTheWatchMeasures() = runBlocking {
        create(33) { execSQL("INSERT INTO body_measurements (metric, day, value, source) VALUES ('WEIGHT', 20000, 80.5, 'Samsung Health')") }

        val db = open()
        assertEquals(listOf(80.5), db.bodyDao().getAll().first().map { it.value })
        assertEquals(emptyList<Any>(), db.vitalDao().getAll().first())
        val night = VitalEntity(Vital.SLEEP, 20_000, 7.5, "Samsung Health")
        db.vitalDao().save(listOf(night, night.copy(day = 19_999)))
        db.vitalDao().save(listOf(night.copy(value = 7.8)))
        assertEquals(listOf(7.5, 7.8), db.vitalDao().getAll().first().map { it.value })
        assertEquals("it stays on the phone", emptyList<Any>(), db.syncDao().getChanges(100).filter { it.kind == "vital" })
        db.close()
    }

    @Test
    fun version35KeepsItsMeasurementsAndCanKeepWhatIsTaken() = runBlocking {
        create(35) { execSQL("INSERT INTO body_measurements (metric, day, value, source) VALUES ('WEIGHT', 20000, 80.5, 'Samsung Health')") }

        val db = open()
        assertEquals(listOf(80.5), db.bodyDao().getAll().first().map { it.value })
        val plan = SupplementPlanEntity("p", "creatina", "Creatina", 5.0, "g", "540", 127, true, 20_000)
        db.supplementDao().save(plan)
        db.supplementDao().save(SupplementIntakeEntity("p 20001 540", "p", "creatina", "Creatina", 5.0, "g", 20_001, 540, 1))
        db.supplementDao().deletePlan("p")
        assertEquals(emptyList<Any>(), db.supplementDao().getPlans().first())
        assertEquals("what was taken stays", listOf(5.0), db.supplementDao().getIntakes(20_000).first().map { it.amount })
        assertEquals("it stays on the phone", emptyList<Any>(), db.syncDao().getChanges(100).filter { "supplement" in it.kind })
        db.close()
    }

    private companion object {
        const val NAME = "migration-test"
    }
}
