package com.schwarckstudio.lionfitness.data.sync

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.MemoryCodeVerifierCache
import io.github.jan.supabase.auth.MemorySessionManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Against the real server, with an account made for it and deleted at the end. It only runs when asked: `LION_CLOUD_EMAIL` and `LION_CLOUD_PASSWORD`, of an account
 * with the cloud on.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = android.app.Application::class, sdk = [35])
class CloudServerTest {

    private val email = System.getenv("LION_CLOUD_EMAIL")
    private val password = System.getenv("LION_CLOUD_PASSWORD")

    private inner class Phone {
        val client = createSupabaseClient(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_KEY) {
            install(Auth) {
                sessionManager = MemorySessionManager()
                codeVerifierCache = MemoryCodeVerifierCache()
                autoLoadFromStorage = false
                enableLifecycleCallbacks = false
            }
            install(Postgrest)
        }
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), LionDatabase::class.java).addCallback(ChangeTracking).allowMainThreadQueries().build()
        val engine = SyncEngine(db, SyncDocs(db), SupabaseCloud(client.postgrest))

        suspend fun enter(): String {
            client.auth.signInWith(Email) { email = this@CloudServerTest.email!!; password = this@CloudServerTest.password!! }
            return client.auth.currentUserOrNull()!!.id
        }
    }

    @Test
    fun `two phones and the real server end up the same, and deleting the account leaves nothing`() = runBlocking {
        assumeTrue(email != null && password != null)
        val one = Phone()
        val two = Phone()
        assertThrows(RestException::class.java) { runBlocking { one.engine.sync("nadie") } }
        one.engine.release()

        val account = one.enter()
        one.db.bodyDao().save((0L until 250L).map { BodyMeasurementEntity(BodyMetric.WEIGHT, 20_000 + it, 80 - it / 50.0) })
        one.db.journalDao().saveEntries(listOf(JournalEntryEntity("n1", day = 20_001, updatedAt = 1, feeling = 4, note = "Con ñ, «comillas» y 💪")))
        assertEquals(SyncResult.Done(received = 0, sent = 251), one.engine.sync(account))

        two.enter()
        assertEquals(SyncResult.Done(received = 251, sent = 0), two.engine.sync(account))
        assertEquals(one.db.bodyDao().getAll().first(), two.db.bodyDao().getAll().first())
        assertEquals("Con ñ, «comillas» y 💪", two.db.journalDao().getEntries().first().single().note)

        two.db.journalDao().deleteEntries(listOf("n1"))
        two.engine.sync(account)
        one.engine.sync(account)
        assertEquals(0, one.db.journalDao().getEntries().first().size)
        assertEquals("nothing left to do", SyncResult.Done(received = 0, sent = 0), one.engine.sync(account))

        one.client.postgrest.rpc("delete_account")
        assertThrows(Exception::class.java) { runBlocking { two.client.auth.signInWith(Email) { email = this@CloudServerTest.email!!; password = this@CloudServerTest.password!! } } }
        listOf(one, two).forEach { it.db.close() }
    }
}
