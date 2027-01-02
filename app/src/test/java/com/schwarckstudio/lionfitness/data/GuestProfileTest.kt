package com.schwarckstudio.lionfitness.data

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity
import com.schwarckstudio.lionfitness.data.remote.SupabaseSource
import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import com.schwarckstudio.lionfitness.data.repository.AvatarStore
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Usar la app sin cuenta, y lo que pasa con el perfil al crear una. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class GuestProfileTest {

    private val account = MutableStateFlow<UserInfo?>(null)
    private lateinit var db: LionDatabase
    private lateinit var users: UserRepository

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), LionDatabase::class.java).allowMainThreadQueries().build()
        // No hay nadie escuchando ahí: todo lo que vaya al servidor falla, como sin conexión
        val offline = createSupabaseClient("http://localhost:1", "test") { install(Postgrest) }
        users = UserRepository(db.userDao(), SupabaseSource(offline), FakeAuth(account), AvatarStore(ApplicationProvider.getApplicationContext()))
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun aGuestHasAProfileThatStaysOnThePhone() = runBlocking {
        assertFalse(users.profile.first().isOnboarded)
        users.updateProfile { copy(displayName = "Ana", height = 170.0, isOnboarded = true) }
        assertEquals("Ana", users.profile.first().displayName)
        assertTrue(users.profile.first().isOnboarded)
    }

    @Test
    fun aNewAccountKeepsWhatTheGuestHadFilledIn() = runBlocking {
        users.updateProfile { copy(displayName = "Ana", height = 170.0, goal = "MUSCLE", isOnboarded = true) }
        signIn(UserEntity("u1", "ana@example.com", null, null))
        users.adoptGuestProfile("u1")
        val profile = users.profile.first()
        assertEquals("u1", profile.id)
        assertEquals("Ana", profile.displayName)
        assertEquals(170.0, profile.height)
        assertTrue(profile.isOnboarded)
    }

    @Test
    fun anAccountWithItsOwnProfileIsNotOverwritten() = runBlocking {
        users.updateProfile { copy(displayName = "Ana", isOnboarded = true) }
        signIn(UserEntity("u1", "luis@example.com", "Luis", null, isOnboarded = true))
        users.adoptGuestProfile("u1")
        assertEquals("Luis", users.profile.first().displayName)
    }

    @Test
    fun ifTheAccountProfileCouldNotBeReadNothingIsCopied() = runBlocking {
        users.updateProfile { copy(displayName = "Ana", isOnboarded = true) }
        signIn(null)
        users.adoptGuestProfile("u1")
        assertNull(db.userDao().getUserSync("u1"))
    }

    private suspend fun signIn(profile: UserEntity?) {
        profile?.let { db.userDao().insertUser(it) }
        account.value = UserInfo(id = "u1", aud = "")
    }

    internal class FakeAuth(private val account: MutableStateFlow<UserInfo?>) : AuthRepository {
        override val isRecovering = MutableStateFlow(false)
        override suspend fun sendRecovery(email: String) = Unit
        override val badLinks = MutableStateFlow(0)
        override fun rejectLink() = Unit
        override fun beginRecovery() = Unit
        override fun endRecovery() = Unit
        override suspend fun changePassword(password: String) = Unit
        override val currentUser: Flow<UserInfo?> = account
        override val sessionStatus: Flow<Boolean> = account.map { it != null }
        override val hasAccount: Flow<Boolean> = account.map { it != null }
        override val initialSessionStatus: Flow<SessionStatus> = emptyFlow()
        override suspend fun signUp(email: String, password: String, fullName: String) = Result.success(Unit)
        override suspend fun signIn(email: String, password: String) = Result.success(Unit)
        override suspend fun signOut() { account.value = null }
        override suspend fun loginWithGoogle() = Unit
        override suspend fun getCurrentUser(): UserInfo? = account.value
    }
}
