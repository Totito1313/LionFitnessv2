package com.schwarckstudio.lionfitness.data.sync

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgressPhotoEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.model.PhotoPose
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Two phones and one cloud: nothing is forgotten, nothing is mixed up and both end up the same. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class SyncTest {

    private val cloud = FakeCloud()
    private val phones = mutableListOf<Phone>()
    private val phone = Phone()
    private val other = Phone()

    @After
    fun tearDown() = phones.forEach { it.db.close() }

    /** What comes with the app is on every phone, unless its version is older. */
    private inner class Phone(bundled: Boolean = true) {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), LionDatabase::class.java)
            .addCallback(ChangeTracking).allowMainThreadQueries().build()
        val docs = SyncDocs(db)
        val engine = SyncEngine(db, docs, cloud)

        init {
            phones += this
            if (bundled) runBlocking { db.exerciseDao().upsertExercise(exercise("lf_squat")) }
        }

        fun sync(account: String = "ana") = runBlocking { engine.sync(account) }
        fun pending() = runBlocking { db.syncDao().getChanges(1000).map { "${it.kind} ${it.itemId}" }.sorted() }
        suspend fun fill() {
            db.exerciseDao().upsertExercises(listOf(exercise("lf_squat"), exercise("0025", "Press del servidor"), exercise("mine", "Press raro", own = true)))
            db.routineDao().saveRoutine(routine("r"), listOf(line("r", "lf_squat", 0), line("r", "0025", 1), line("r", "mine", 2)), listOf(plan("r", "lf_squat", 1), plan("r", "lf_squat", 2)))
            db.workoutDao().saveWorkout(session("w"), listOf(set("w", "lf_squat", 1, 80.0), set("w", "0025", 1, 62.5)))
        }

        suspend fun workout(id: String) = db.workoutDao().getSessionWithSets(id).first()
        suspend fun routine() = db.routineDao().getRoutineById("r").first()?.routine
    }

    /** What the server does: it keeps the latest of each thing and numbers every change. */
    private class FakeCloud : CloudStore {
        val rows = linkedMapOf<Pair<String, String>, Pair<Long, SyncDoc>>()
        var rev = 0L
        var fails = false
        var pageSize = 2
        var pulled = 0

        override suspend fun pull(after: Long): CloudPage {
            val next = rows.values.filter { it.first > after }.sortedBy { it.first }
            val page = next.take(pageSize)
            pulled += page.size
            return CloudPage(page.map { it.second }, page.lastOrNull()?.first ?: after, next.size > page.size)
        }

        override suspend fun push(docs: List<SyncDoc>): CloudReceipt {
            if (fails) throw java.io.IOException("Sin conexión")
            val before = rev
            docs.forEach { doc -> if ((rows[doc.kind to doc.id]?.second?.changedAt ?: 0) <= doc.changedAt) rows[doc.kind to doc.id] = ++rev to doc }
            return CloudReceipt(before, rev)
        }
    }

    @Test
    fun theDatabaseItselfNotesEveryChangeOnce() = runBlocking {
        phone.fill()
        assertEquals(listOf("exercise mine", "routine r", "workout w"), phone.pending())

        // Room corrige con «UPDATE OR ABORT», y esa regla manda también dentro de los disparadores
        val saved = phone.workout("w")!!
        repeat(2) { phone.db.workoutDao().updateSession(saved.session.copy(note = "Nota $it")) }
        phone.db.workoutDao().updateWorkout(saved.session, saved.sets.take(1), saved.sets.drop(1))
        assertEquals(listOf("exercise mine", "routine r", "workout w"), phone.pending())

        phone.db.bodyDao().save(listOf(BodyMeasurementEntity(BodyMetric.WEIGHT, 20_000, 79.3)))
        phone.db.bodyDao().save(listOf(BodyMeasurementEntity(BodyMetric.WEIGHT, 20_000, 79.1)))
        phone.db.journalDao().saveEntries(listOf(JournalEntryEntity("n", day = 20_000, updatedAt = 1, feeling = 4)))
        phone.db.exerciseDao().setFavorite("lf_squat", true)
        phone.db.userDao().insertUser(UserEntity("guest", "", "Ana", null, isOnboarded = true))
        assertEquals(listOf("exercise mine", "journal n", "mark lf_squat", "measure WEIGHT:20000", "profile me", "routine r", "workout w"), phone.pending())
    }

    @Test
    fun savingTheSameAgainIsNotAChange() = runBlocking {
        phone.fill()
        phone.db.routineDao().insertWeeklyRoutine(week("a"))
        phone.sync()
        assertEquals(emptyList<String>(), phone.pending())

        phone.db.routineDao().deactivateAllWeeklyRoutines()
        phone.db.routineDao().insertRoutine(phone.routine()!!)
        phone.db.exerciseDao().refreshCatalog(listOf(exercise("lf_squat", "Sentadilla con otro nombre")))
        assertEquals(emptyList<String>(), phone.pending())
    }

    @Test
    fun aChangeInAnyPartCountsAsAChangeOfTheWhole() = runBlocking {
        phone.fill()
        phone.sync()
        phone.db.routineDao().deleteSetsOf("r", "lf_squat")
        val saved = phone.workout("w")!!.sets
        phone.db.workoutDao().updateSets(listOf(saved.first().copy(reps = 9)))
        assertEquals(listOf("routine r", "workout w"), phone.pending())
    }

    @Test
    fun aWorkoutAndARoutineTravelWithTheNamesOfTheirExercises() = runBlocking {
        phone.fill()
        val docs = SyncDocs(phone.db)
        listOf(SyncKind.WORKOUT to "w", SyncKind.ROUTINE to "r").forEach { (kind, id) ->
            val data = docs.read(kind, id, 1, "me").data!!
            val used = data.values.flatMap { it.jsonArray }.mapNotNull { it.jsonObject["exerciseId"]?.jsonPrimitive?.content }.toSet()
            val names = data.getValue("names").jsonArray.map { it.jsonObject }
            assertEquals(used, names.map { it.getValue("id").jsonPrimitive.content }.toSet())
            assertTrue(names.all { it.getValue("name").jsonPrimitive.content.isNotBlank() })
        }
    }

    @Test
    fun progressPhotosNeverLeaveThePhone() = runBlocking {
        phone.db.journalDao().savePhoto(ProgressPhotoEntity("f", 20_000, PhotoPose.FRONT, fileName = "f"))
        assertEquals(emptyList<String>(), phone.pending())
    }

    @Test
    fun aNewPhoneGetsEverythingEvenWithoutTheServerCatalogue() = runBlocking {
        phone.fill()
        phone.db.exerciseDao().upsertExercise(exercise("0025", "Press del servidor").copy(localMediaPath = "/solo/aqui"))
        phone.db.routineDao().insertWeeklyRoutine(week("a"))
        phone.db.routineDao().insertWeeklyRoutineRoutineCrossRef(WeeklyRoutineRoutineCrossRef("a", "r", "L"))
        phone.db.userDao().insertUser(UserEntity("ana", "ana@example.com", "Ana", null, "PRO", isOnboarded = true, weight = 61.0))
        phone.sync()
        assertFalse(cloud.rows.values.any { "example.com" in it.second.toString() || "PRO" in it.second.toString() || "/solo/aqui" in it.second.toString() })

        // The other phone only has what comes with the app
        assertEquals(SyncResult.Done(received = 5, sent = 0), other.sync())
        assertEquals(phone.workout("w")!!.sets.map { listOf(it.exerciseId, it.weight, it.reps, it.completedAt) }, other.workout("w")!!.sets.map { listOf(it.exerciseId, it.weight, it.reps, it.completedAt) })
        assertEquals(phone.routine(), other.routine())
        assertEquals(listOf("lf_squat", "0025", "mine"), other.db.routineDao().getRoutineExercisesDetails("r").first().map { it.exercise.id })
        assertEquals("Press del servidor", other.db.exerciseDao().getExerciseById("0025").first()!!.name)
        assertEquals("L", other.db.routineDao().getWeeklyRoutineCrossRefs("a").first().single().dayOfWeek)
        assertEquals(listOf("Ana", 61.0, "FREE", ""), other.db.userDao().getUserSync("ana")!!.let { listOf(it.displayName, it.weight, it.tier, it.email) })
        assertEquals(emptyList<String>(), other.pending())
    }

    @Test
    fun aFavouriteAndItsNoteReachAPhoneThatDidNotHaveThatExercise() = runBlocking {
        phone.fill()
        phone.db.exerciseDao().upsertExercise(exercise("0025", "Press del servidor").copy(isFavorite = true, userNotes = "Codos cerrados"))
        phone.sync()
        other.sync()
        val there = other.db.exerciseDao().getExerciseById("0025").first()!!
        assertEquals(listOf("Press del servidor", true, "Codos cerrados"), listOf(there.name, there.isFavorite, there.userNotes))

        other.db.exerciseDao().upsertExercise(there.copy(isFavorite = false, userNotes = null))
        other.sync()
        phone.sync()
        assertFalse(phone.db.exerciseDao().getExerciseById("0025").first()!!.isFavorite)
    }

    @Test
    fun aWorkoutWithAnExerciseThisVersionDoesNotBringWaitsInsteadOfLosingItsSets() = runBlocking {
        phone.fill()
        phone.sync()
        val older = Phone(bundled = false)
        assertThrows(DocFromNewerApp::class.java) { older.sync() }
        assertNull(older.workout("w"))
        older.db.exerciseDao().upsertExercise(exercise("lf_squat"))
        older.sync()
        assertEquals(2, older.workout("w")!!.sets.size)
    }

    @Test
    fun whatIsDeletedOnOnePhoneGoesFromTheOther() = runBlocking {
        phone.fill()
        phone.sync()
        other.sync()
        phone.db.workoutDao().deleteSession("w")
        phone.db.routineDao().deleteRoutineById("r")
        phone.sync()
        other.sync()
        assertNull(other.workout("w"))
        assertNull(other.routine())
        assertEquals(emptyList<String>(), other.pending())
    }

    @Test
    fun theLatestEditWinsOnBothPhones() = runBlocking {
        phone.fill()
        phone.sync()
        other.sync()
        phone.db.routineDao().setRoutineColor("r", "0C816B")
        Thread.sleep(5)
        other.db.routineDao().setRoutineColor("r", "2468F2")
        other.sync()
        phone.sync()
        other.sync()
        assertEquals("2468F2", phone.routine()!!.color)
        assertEquals("2468F2", other.routine()!!.color)
    }

    @Test
    fun anOlderEditArrivingLateDoesNotUndoANewerOne() = runBlocking {
        phone.fill()
        phone.sync()
        other.sync()
        phone.db.routineDao().setRoutineColor("r", "0C816B")
        Thread.sleep(5)
        other.db.routineDao().setRoutineColor("r", "2468F2")
        phone.sync()
        other.sync()
        phone.sync()
        assertEquals("2468F2", phone.routine()!!.color)
    }

    @Test
    fun withoutConnectionEverythingStaysPendingAndTheNextTimeItGoes() = runBlocking {
        phone.fill()
        cloud.fails = true
        assertThrows(java.io.IOException::class.java) { phone.sync() }
        assertEquals(3, phone.pending().size)
        assertTrue(phone.workout("w") != null)
        cloud.fails = false
        assertEquals(SyncResult.Done(received = 0, sent = 3), phone.sync())
        assertEquals(emptyList<String>(), phone.pending())
    }

    @Test
    fun whatThePhoneJustSentIsNotDownloadedAgain() = runBlocking {
        phone.fill()
        phone.sync()
        phone.sync()
        assertEquals(0, cloud.pulled)
    }

    @Test
    fun anotherPersonsAccountTouchesNothing() = runBlocking {
        phone.fill()
        phone.sync("ana")
        phone.db.routineDao().setRoutineColor("r", "0C816B")
        assertEquals(SyncResult.BelongsToAnother, phone.sync("leo"))
        assertEquals(listOf("routine r"), phone.pending())
    }

    @Test
    fun somethingWrittenByANewerAppIsNotSavedHalfway() = runBlocking {
        phone.fill()
        phone.sync()
        cloud.rows.replaceAll { _, (rev, doc) -> rev to doc.copy(schema = 999) }
        assertThrows(DocFromNewerApp::class.java) { other.sync() }
        assertNull(other.workout("w"))
        assertNull(other.db.syncDao().getState("cursor"))
    }

    @Test
    fun aFailureWhileSavingLeavesTheTrackingOn() = runBlocking {
        val broken = SyncDoc("routine", "r", 1, 28, kotlinx.serialization.json.JsonObject(emptyMap()))
        assertThrows(NoSuchElementException::class.java) { runBlocking { phone.docs.apply(listOf(broken), "ana") } }
        phone.fill()
        assertEquals(3, phone.pending().size)
    }

    @Test
    fun aWorkoutTakesLittleRoomInTheCloud() = runBlocking {
        phone.fill()
        phone.db.workoutDao().saveWorkout(session("full"), (1..24).map { set("full", "lf_squat", it, 80.0) })
        phone.sync()
        val letters = cloud.rows.getValue("workout" to "full").second.data.toString().length
        println("Un entreno de 24 series: $letters letras")
        assertTrue("$letters", letters < 6_000)
    }

    private companion object {
        fun exercise(id: String, name: String = id, own: Boolean = false) = ExerciseEntity(id, name, "chest", "barbell", "pectorals", null, emptyList(), emptyList(), "strength", null, "", "es", isCustom = own)
        fun line(routine: String, exercise: String, order: Int) = RoutineExerciseCrossRef(routine, exercise, order, 3, "8-10")
        fun plan(routine: String, exercise: String, number: Int) = RoutineSetEntity(routineId = routine, exerciseId = exercise, setNumber = number, repsMin = 8)
        fun session(id: String) = WorkoutSessionEntity(id, "r", "Empuje", 1_700_000_000_000, 1_700_000_360_000, totalVolumeKg = 1200.0, durationSeconds = 3600)
        fun set(session: String, exercise: String, number: Int, weight: Double) =
            WorkoutSetEntity(sessionId = session, exerciseId = exercise, setNumber = number, weight = weight, reps = 8, rpe = 8f, completedAt = 1_700_000_000_000 + number)
        fun routine(id: String) = RoutineEntity(
            id, "Empuje", false, false, false, 0, "Con calma", null, null, emptyList(), emptyList(), null, Difficulty.INTERMEDIATE, emptyList(), 0.0, 0, emptyList(), 0, 0, 0f, 0, 0, 3_300_000
        )
        fun week(id: String) = WeeklyRoutineEntity(
            id = id, name = "Semana", isProgramExecution = false, isIndividualExecution = true, isSynced = false, isAiCreated = false, aiAnalysis = "", executionCount = 0, userNotes = "", description = null,
            isActive = false, startDate = 0, endDate = 0, lastPerformed = null, difficulty = Difficulty.INTERMEDIATE, recordsInRoutine = emptyList(), muscleFocusStats = emptyMap(), compositionQuality = 0f,
            weightVolume = 0.0, totalTime = 0, setVolume = 0, dailyCalories = emptyMap(), weeklyBpm = emptyMap(), avgRir = 0f
        )
    }
}
