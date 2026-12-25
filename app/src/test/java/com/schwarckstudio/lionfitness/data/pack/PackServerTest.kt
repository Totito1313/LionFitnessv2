package com.schwarckstudio.lionfitness.data.pack

import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.domain.logic.Pack
import com.schwarckstudio.lionfitness.domain.logic.PackMood
import com.schwarckstudio.lionfitness.domain.logic.PackStatus
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.realtime.Realtime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Against the real server, with nobody signed in. It stores nothing. It only runs when asked: `LION_PACK=1`. */
@RunWith(RobolectricTestRunner::class)
@Config(application = android.app.Application::class, sdk = [35])
class PackServerTest {
    private fun phone(room: String) = SupabasePackChannels(createSupabaseClient(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_KEY) { install(Realtime) }).room(room)

    @Test
    fun `what one phone says is heard by the other in the room and by nobody outside`() = runBlocking(Dispatchers.Default) {
        assumeTrue(System.getenv("LION_PACK") == "1")
        val room = Pack.newRoom()
        val leo = phone(room)
        val ana = phone(room)
        val stranger = phone(Pack.newRoom())
        val all = listOf(leo, ana, stranger)
        all.forEach { it.open() }
        withTimeout(20_000) { all.forEach { phone -> phone.isOpen.first { it } } }

        val heard = async { withTimeout(10_000) { ana.messages.first() } }
        val outside = async { withTimeoutOrNull(5_000) { stranger.messages.first() } }
        kotlinx.coroutines.delay(500)
        val status = PackStatus("leo", "Leo, ñ y 💪", PackMood.Rest, "bench", "Press de banca", 2, 4, 5, 12, restLeft = 75, seq = 3)
        leo.say(PackMessage.Status(status))
        assertEquals(PackMessage.Status(status), heard.await())
        assertNull(outside.await())
        all.forEach { it.close() }
    }
}
