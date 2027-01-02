package com.schwarckstudio.lionfitness.data

import com.schwarckstudio.lionfitness.data.repository.isSignedOut
import io.github.jan.supabase.auth.status.SessionStatus
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountTest {
    @Test
    fun `only leaving the account leaves the phone without one`() {
        assertTrue(SessionStatus.NotAuthenticated(isSignOut = true).isSignedOut)
        assertTrue(SessionStatus.NotAuthenticated(isSignOut = false).isSignedOut)
        assertFalse("still asking, with no signal", SessionStatus.Initializing.isSignedOut)
    }
}
