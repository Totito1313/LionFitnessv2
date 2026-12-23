package com.schwarckstudio.lionfitness.data.local

import com.schwarckstudio.lionfitness.data.mapper.howMeasured
import com.schwarckstudio.lionfitness.data.model.Measure
import org.junit.Assert.assertNull
import org.json.JSONObject
import org.json.JSONArray
import java.io.File
import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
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
        .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS).allowMainThreadQueries().build()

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

    private companion object {
        const val NAME = "migration-test"
    }
}
