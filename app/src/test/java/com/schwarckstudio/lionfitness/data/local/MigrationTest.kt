package com.schwarckstudio.lionfitness.data.local

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity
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

    @Test
    fun version22GetsTheMeasurementsTableAndKeepsItsData() = runBlocking {
        open().apply { userDao().insertUser(UserEntity("u1", "ana@example.com", "Ana", null)); close() }
        // La 22 era igual, pero sin la tabla de medidas
        SQLiteDatabase.openDatabase(context.getDatabasePath(NAME).path, null, SQLiteDatabase.OPEN_READWRITE).use {
            it.execSQL("DROP TABLE body_measurements")
            it.version = 22
        }

        val db = open()
        db.bodyDao().save(listOf(BodyMeasurementEntity(BodyMetric.WEIGHT, 20_000, 79.3)))
        assertEquals("Ana", db.userDao().getUserSync("u1")?.displayName)
        assertEquals(79.3, db.bodyDao().getAll().first().single().value, 0.0)
        db.close()
    }

    private companion object {
        const val NAME = "migration-test"
    }
}
