package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncRulesTest {

    @Test
    fun theLastThingThePersonDidWins() {
        assertEquals(SyncChoice.Take, chooseSide(changedHere = null, changedThere = 5))
        assertEquals(SyncChoice.Take, chooseSide(changedHere = 4, changedThere = 5))
        assertEquals(SyncChoice.Keep, chooseSide(changedHere = 6, changedThere = 5))
    }

    @Test
    fun aTieGoesToTheCloudSoEveryPhoneEndsUpTheSame() = assertEquals(SyncChoice.Take, chooseSide(changedHere = 5, changedThere = 5))

    @Test
    fun whatIsOnThePhoneIsNeverMixedWithAnotherPersonsAccount() {
        assertTrue(canJoin(owner = null, account = "ana"))
        assertTrue(canJoin(owner = "ana", account = "ana"))
        assertFalse(canJoin(owner = "ana", account = "leo"))
    }

    @Test
    fun batchesRespectBothLimitsAndLoseNothing() {
        val all = listOf(3, 3, 3, 9, 1, 1, 1, 1)
        val batches = inBatches(all, items = 3, weight = 6) { it }
        assertEquals(listOf(listOf(3, 3), listOf(3), listOf(9), listOf(1, 1, 1), listOf(1)), batches)
        assertEquals(all, batches.flatten())
        assertEquals(emptyList<List<Int>>(), inBatches(emptyList<Int>(), 3, 6) { it })
    }
}
