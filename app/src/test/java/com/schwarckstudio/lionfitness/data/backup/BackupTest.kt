package com.schwarckstudio.lionfitness.data.backup

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgressPhotoEntity
import com.schwarckstudio.lionfitness.data.local.entity.SyncStateEntity
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.PhotoPose
import com.schwarckstudio.lionfitness.data.repository.SettingsRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.UserRepository.Companion.GUEST_ID
import com.schwarckstudio.lionfitness.data.sync.ChangeTracking
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A backup has to bring everything back, and a restore that goes wrong must not cost anything. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class BackupTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val settings = SettingsRepositoryImpl(context)
    private val db = Room.databaseBuilder(context, LionDatabase::class.java, "phone.db").addCallback(ChangeTracking).allowMainThreadQueries().build()
    private val backups = BackupManager(context, db, settings)
    private val photo = File(context.filesDir, "custom_exercises/mine")

    @After
    fun tearDown() {
        db.close()
        context.deleteDatabase("phone.db")
        context.filesDir.deleteRecursively()
    }

    @Test
    fun everythingComesBackOnAnotherPhone() = runBlocking {
        fill()
        val copy = backup()
        startOver()

        val opened = backups.open(copy.inputStream())
        assertEquals(1, opened.contents.workouts)
        assertEquals("opening it changes nothing", 0, backups.current().workouts)
        backups.restore(opened, GUEST_ID)

        val session = db.workoutDao().getAllSessionsWithSets().first().single()
        assertEquals("Empuje", session.session.name)
        assertEquals(listOf(62.5 to 9), session.sets.map { it.weight to it.reps })
        assertEquals(79.3, db.bodyDao().getAll().first().single().value, 0.0)
        assertEquals("Ana", db.userDao().getUserSync(GUEST_ID)?.displayName)
        assertEquals("the photo of the exercise is where this phone keeps them", photo.path, db.exerciseDao().getExerciseById("mine").first()?.localMediaPath)
        assertEquals("foto", photo.readText())
        assertEquals(120, settings.restTimerDuration.first())
        assertEquals(setOf(20.0, 10.0), settings.availablePlates.first())
        assertEquals("Pink", settings.accent.first())
        assertFalse(settings.frost.first())
        assertFalse("using the app without an account is a matter of each phone", settings.isGuest.first())
    }

    @Test
    fun progressPhotosTravelInTheBackupAndLeaveWithTheirOwner() = runBlocking {
        fill()
        val folder = File(context.filesDir, "progress_photos").apply { mkdirs() }
        val mine = File(folder, "one.jpg").apply { writeText("antes") }
        db.journalDao().savePhoto(ProgressPhotoEntity("one", 20_000, PhotoPose.FRONT, fileName = "one.jpg"))
        val copy = backup()
        startOver()
        mine.delete()
        val other = File(folder.apply { mkdirs() }, "other.jpg").apply { writeText("de otro") }
        db.journalDao().savePhoto(ProgressPhotoEntity("other", 20_001, PhotoPose.BACK, fileName = "other.jpg"))

        backups.restore(backups.open(copy.inputStream()), GUEST_ID)
        assertEquals("antes", mine.readText())
        assertFalse("a photo that is in no list would stay hidden forever", other.exists())

        backups.restore(backups.openPrevious(), GUEST_ID)
        assertEquals("de otro", other.readText())
    }

    @Test
    fun whatWasOnThePhoneCanBeBroughtBack() = runBlocking {
        fill()
        val copy = backup()
        startOver()
        addWorkout("w2", "Pierna")

        backups.restore(backups.open(copy.inputStream()), GUEST_ID)
        assertEquals(listOf("Empuje"), names())
        assertNotNull(backups.previousDate)

        backups.restore(backups.openPrevious(), GUEST_ID)
        assertEquals(listOf("Pierna"), names())
        backups.restore(backups.openPrevious(), GUEST_ID)
        assertEquals("undoing can be undone too", listOf("Empuje"), names())
    }

    @Test
    fun theCloudLearnsWhatARestoreBroughtAndWhatItTookAway() = runBlocking {
        fill()
        db.syncDao().setState(SyncStateEntity("cursor", "7"))
        val copy = backup()
        db.workoutDao().deleteSession("w1")
        addWorkout("w2", "Pierna")
        db.syncDao().forget(db.syncDao().getChanges(100).map { it.seq })
        db.syncDao().setState(SyncStateEntity("cursor", "31"))

        backups.restore(backups.open(copy.inputStream()), GUEST_ID)

        val pending = db.syncDao().getChanges(100).map { "${it.kind} ${it.itemId}" }
        assertTrue("$pending", pending.containsAll(listOf("workout w1", "workout w2", "exercise mine", "measure WEIGHT:20000", "profile me")))
        assertEquals("how far this phone has read is its own", "31", db.syncDao().getState("cursor"))
    }

    @Test
    fun screensThatAreOpenSeeTheRestoredData() = runBlocking {
        fill()
        val copy = backup()
        startOver()
        val sessions = db.workoutDao().getAllSessions()
        assertTrue(sessions.first().isEmpty())

        backups.restore(backups.open(copy.inputStream()), GUEST_ID)

        assertEquals("Empuje", sessions.first { it.isNotEmpty() }.single().name)
    }

    @Test
    fun theProfileFollowsThePersonToAnotherAccount() = runBlocking {
        fill()
        val copy = backup()
        startOver()
        db.userDao().insertUser(UserEntity("account", "ana@example.com", null, null))

        backups.restore(backups.open(copy.inputStream()), "account")

        val profile = db.userDao().getUserSync("account")!!
        assertEquals("Ana", profile.displayName)
        assertEquals("ana@example.com", profile.email)
        assertTrue(profile.isOnboarded)
    }

    @Test
    fun aBackupFromAnOlderVersionIsBroughtUpToDate() = runBlocking {
        fill()
        val old = edit(backup(), info = """{"createdAt":1,"database":23,"app":"1.0"}""") { data ->
            SQLiteDatabase.openDatabase(data.path, null, SQLiteDatabase.OPEN_READWRITE).use {
                // Aquella versión no apuntaba nada para la nube
                val triggers = it.rawQuery("SELECT name FROM sqlite_master WHERE type = 'trigger'", null).use { rows -> List(rows.count) { at -> rows.moveToPosition(at); rows.getString(0) } }
                triggers.forEach { name -> it.execSQL("DROP TRIGGER `$name`") }
                it.execSQL("DROP TABLE sync_changes")
                it.execSQL("DROP TABLE sync_state")
                it.execSQL("ALTER TABLE exercises DROP COLUMN measure")
                listOf("parts", "compound", "sameAs", "isFavorite", "loadRule", "trainingMax").forEach { column -> it.execSQL("ALTER TABLE exercises DROP COLUMN $column") }
                it.execSQL("ALTER TABLE body_measurements DROP COLUMN source")
                it.execSQL("ALTER TABLE routines DROP COLUMN color")
                it.execSQL("ALTER TABLE routines DROP COLUMN folder")
                it.execSQL("ALTER TABLE routine_sets DROP COLUMN percent")
                it.execSQL("ALTER TABLE routine_exercise_cross_ref DROP COLUMN timing")
                it.execSQL("ALTER TABLE workout_sets DROP COLUMN supersetId")
                it.execSQL("ALTER TABLE workout_sets DROP COLUMN countedByWatch")
                it.execSQL("ALTER TABLE workout_sessions DROP COLUMN pulseZones")
                it.execSQL("ALTER TABLE workout_sessions DROP COLUMN pulseLine")
                it.execSQL("DROP TABLE journal_entries")
                it.execSQL("DROP TABLE progress_photos")
                it.execSQL("DROP TABLE gym_visits")
                it.execSQL("DROP TABLE vitals")
                it.version = 23
            }
        }
        startOver()

        backups.restore(backups.open(old.inputStream()), GUEST_ID)
        assertEquals(listOf("Empuje"), names())
    }

    @Test
    fun aFileThatIsNotABackupChangesNothing() = runBlocking {
        fill()
        val good = backup()
        val broken = edit(good) { it.writeText("esto no es una base de datos") }
        val cut = edit(good) { data -> data.writeBytes(data.readBytes().let { it.copyOf(it.size / 2) }) }
        val newer = edit(good, info = """{"createdAt":1,"database":999,"app":"9.0"}""") {}

        assertThrows(UnreadableBackup::class.java) { runBlocking { backups.open("hola".byteInputStream()) } }
        assertThrows(UnreadableBackup::class.java) { runBlocking { backups.open(broken.inputStream()) } }
        assertThrows(UnreadableBackup::class.java) { runBlocking { backups.open(cut.inputStream()) } }
        assertThrows(BackupFromNewerApp::class.java) { runBlocking { backups.open(newer.inputStream()) } }
        assertEquals(listOf("Empuje"), names())
        assertNull(backups.previousDate)
    }

    private suspend fun fill() {
        photo.apply { parentFile!!.mkdirs() }.writeText("foto")
        db.userDao().insertUser(UserEntity(GUEST_ID, "", "Ana", null, isOnboarded = true, weight = 79.3))
        db.exerciseDao().upsertExercise(exercise("press"))
        db.exerciseDao().upsertExercise(exercise("mine").copy(isCustom = true, localMediaPath = "/data/user/0/otra.app/files/custom_exercises/mine"))
        db.bodyDao().save(listOf(BodyMeasurementEntity(BodyMetric.WEIGHT, 20_000, 79.3)))
        addWorkout("w1", "Empuje")
        settings.setRestTimerDuration(120)
        settings.setAvailablePlates(setOf(20.0, 10.0))
        settings.setAccent("Pink")
        settings.setFrost(false)
        settings.setGuest(true)
    }

    private suspend fun addWorkout(id: String, name: String) {
        db.exerciseDao().upsertExercise(exercise("press"))
        db.workoutDao().saveWorkout(
            WorkoutSessionEntity(id = id, routineId = null, name = name, startTime = 1, endTime = 2),
            listOf(WorkoutSetEntity(sessionId = id, exerciseId = "press", setNumber = 1, weight = 62.5, reps = 9))
        )
    }

    /** Another phone, or this one after installing the app again. */
    private suspend fun startOver() {
        db.clearAllTables()
        photo.delete()
        settings.setRestTimerDuration(60)
        settings.setAvailablePlates(setOf(5.0))
        settings.setAccent("Blue")
        settings.setFrost(true)
        settings.setGuest(false)
    }

    private suspend fun backup(): ByteArray = ByteArrayOutputStream().also { backups.write(it) }.toByteArray()

    private suspend fun names() = db.workoutDao().getAllSessions().first().map { it.name }

    /** The same backup with its database, or its description, changed. */
    private fun edit(backup: ByteArray, info: String? = null, change: (File) -> Unit): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { to ->
            ZipInputStream(ByteArrayInputStream(backup)).use { from ->
                generateSequence { from.nextEntry }.forEach { entry ->
                    val file = File.createTempFile("entry", null).apply { writeBytes(from.readBytes()) }
                    if (entry.name == "data.db") change(file)
                    if (entry.name == "backup.json" && info != null) file.writeText(info)
                    to.putNextEntry(ZipEntry(entry.name))
                    to.write(file.readBytes())
                }
            }
        }
        return out.toByteArray()
    }

    private fun exercise(id: String) = ExerciseEntity(
        id = id, name = id, bodyPart = "chest", equipment = "barbell", target = "pectorals", gifUrl = null, secondaryMuscles = listOf("triceps"),
        instructions = emptyList(), category = "strength", description = null, difficulty = "beginner", language = "es"
    )
}
