package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.domain.model.FeedItem
import com.schwarckstudio.lionfitness.domain.model.PostKind
import com.schwarckstudio.lionfitness.domain.model.PostGym
import com.schwarckstudio.lionfitness.domain.model.PostedBadge
import com.schwarckstudio.lionfitness.domain.model.PostedWork
import com.schwarckstudio.lionfitness.domain.model.PostedWorkout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CommunityRulesTest {
    private fun item(id: String, kind: String = "text", roars: Int = 0, roared: Boolean = false) = FeedItem(id, "person", "2026-12-25T02:30:34.685505+00:00", kind, roars = roars, roared = roared)

    @Test
    fun `a body drawn on one phone is the same on another`() {
        val work = BodyWork(mapOf(Muscle.CHEST to 3f, Muscle.TRICEPS to 1.5f), mapOf(MusclePart.CHEST_MIDDLE to 3f), mapOf(Muscle.TRICEPS to 1.5f))
        assertEquals(work, PostedWork.of(work).toWork())
        val newer = PostedWork(mapOf("A_NEW_PART" to 1f, "CHEST_MIDDLE" to 9_999f), mapOf("CHEST" to 2f, "TAIL" to 1f)).toWork()
        assertEquals("what is not known is left out, and nonsense is capped", mapOf(MusclePart.CHEST_MIDDLE to 100f) to setOf(Muscle.CHEST), newer.parts to newer.muscles.keys)
    }

    @Test
    fun `a post from a newer app does not break the feed`() {
        val good = Json.encodeToJsonElement(PostedWorkout.serializer(), PostedWorkout("Pecho", 52, 14, 8_295)).jsonObject
        assertEquals("Pecho", item("a", "workout").copy(data = JsonObject(good + ("later" to JsonPrimitive(1)))).workout?.name)
        assertNull(item("a", "workout").copy(data = JsonObject(mapOf("name" to JsonPrimitive(3)))).workout)
        assertNull("a text is not a workout", item("a").copy(data = good).workout)
        assertEquals(PostKind.Text, item("a", "poll").type)
    }

    @Test
    fun `a roar counts once and never below zero`() {
        val feed = listOf(item("a", roars = 2), item("b"))
        assertEquals(3, feed.roared("a", true).first().roars)
        assertEquals(3, feed.roared("a", true).roared("a", true).first().roars)
        assertEquals(feed, feed.roared("a", true).roared("a", false))
        assertEquals(0, listOf(item("a", roars = 0, roared = true)).roared("a", false).first().roars)
    }

    @Test
    fun `going to an event counts once and can be undone`() {
        val feed = listOf(item("a", "event").copy(going = 3))
        assertEquals(4 to true, feed.goesTo("a", true).goesTo("a", true).first().let { it.going to it.goes })
        assertEquals(feed, feed.goesTo("a", true).goesTo("a", false))
    }

    @Test
    fun `the feed can be looked at from one side`() {
        val gym = PostGym("g", "Gym")
        val feed = listOf(item("friend"), item("mate").copy(gym = gym), item("news", "news").copy(from = "gym", gym = gym))
        assertEquals(listOf("friend"), feed.from(FeedFilter.Friends).map { it.id })
        assertEquals(listOf("mate", "news"), feed.from(FeedFilter.Gym).map { it.id })
        assertEquals(feed, feed.from(FeedFilter.All))
    }

    @Test
    fun `a badge travels by its name`() {
        val post = PostedBadge("Tonnes", 3, 72)
        assertEquals(post, item("a", "badge").copy(data = Json.encodeToJsonElement(PostedBadge.serializer(), post).jsonObject).badge)
    }

    @Test
    fun `older posts go behind without repeating`() {
        assertEquals(listOf("a", "b", "c"), listOf(item("a"), item("b")).withOlder(listOf(item("b"), item("c"))).map { it.id })
    }
}
