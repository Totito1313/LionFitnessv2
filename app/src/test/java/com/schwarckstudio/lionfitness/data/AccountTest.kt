package com.schwarckstudio.lionfitness.data

import com.schwarckstudio.lionfitness.data.repository.isSignedOut
import com.schwarckstudio.lionfitness.data.repository.savedUser
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.auth.user.UserSession
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountTest {
    @Test
    fun `only leaving the account leaves the phone without one`() {
        assertTrue(SessionStatus.NotAuthenticated(isSignOut = true).isSignedOut)
        assertTrue(SessionStatus.NotAuthenticated(isSignOut = false).isSignedOut)
        assertFalse("still asking, with no signal", SessionStatus.Initializing.isSignedOut)
    }

    private class Saved(private val session: UserSession?) : SessionManager {
        override suspend fun saveSession(session: UserSession) = Unit
        override suspend fun loadSession(): UserSession = session ?: throw IllegalStateException("No session found in storage")
        override suspend fun deleteSession() = Unit
    }

    @Test
    fun `a phone just installed has nobody and does not fail`() = runBlocking { assertNull(Saved(null).savedUser()) }

    @Test
    fun `a session that ran out still says whose phone it is`() = runBlocking {
        val user = UserInfo(aud = "authenticated", id = "ana")
        assertEquals("ana", Saved(UserSession(accessToken = "old", refreshToken = "r", expiresIn = 0, tokenType = "bearer", user = user)).savedUser()?.id)
    }
}
