package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.usecase.BodyFacts
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiPackageTest {
    private fun exercise(id: String, name: String, measure: Measure = Measure.WEIGHT, sameAs: String? = null) =
        Exercise(id, name, "chest", "barbell", "chest", null, emptyList(), emptyList(), "strength", null, "", "es", measure = measure, sameAs = sameAs)

    private val catalog = listOf(
        exercise("bench", "Press de banca con barra"), exercise("curl", "Curl de bíceps con barra"), exercise("plank", "Plancha", Measure.TIME),
        exercise("old_bench", "Press de banca con barra", sameAs = "bench")
    )
    private val facts = AiFacts(
        reports = listOf(
            workoutOn(TODAY.minusDays(3), lifted("bench", 80.0, 5, 3)), workoutOn(TODAY.minusDays(200), lifted("bench", 70.0, 5, 3))
        ),
        body = BodyFacts(mapOf(BodyMetric.WEIGHT to listOf(BodyMeasurementEntity(BodyMetric.WEIGHT, TODAY.minusDays(300).toEpochDay(), 80.0)))),
        journal = listOf(JournalEntryEntity("j", TODAY.toEpochDay(), 0, feeling = 4, note = "Bien")), catalog = catalog
    )

    private fun JsonObject.array(key: String): JsonArray = getValue(key).jsonArray

    @Test fun `only the chosen parts travel`() {
        val told = aiPackage(facts, setOf(AiPart.Training), AiSpan.All, TODAY)
        assertTrue("workouts" in told && "guide" in told)
        assertTrue(listOf("profile", "strength", "muscles", "ranks", "body", "routines", "journal", "exercise_catalog").none { it in told })
    }

    @Test fun `the period leaves older workouts out but keeps the last measurement`() {
        val told = aiPackage(facts, AiPart.entries.toSet(), AiSpan.Month, TODAY)
        assertEquals(1, told.array("workouts").size)
        assertEquals(1, told.getValue("body").jsonObject.array("weight_kg").size)
        assertEquals(2, aiPackage(facts, AiPart.entries.toSet(), AiSpan.All, TODAY).array("workouts").size)
    }

    @Test fun `what is unknown is not named and whole numbers carry no decimals`() {
        val set = aiPackage(facts, setOf(AiPart.Training), AiSpan.Month, TODAY).array("workouts")[0].jsonObject.array("exercises")[0].jsonObject.array("sets")[0].jsonObject
        assertEquals(JsonPrimitive(80), set["kg"])
        assertEquals(JsonPrimitive(5), set["reps"])
        assertFalse("rpe" in set)
        assertFalse("age" in aiPackage(facts, setOf(AiPart.Profile), AiSpan.All, TODAY).getValue("profile").jsonObject)
    }

    @Test fun `repeated exercises are not offered to the assistant`() {
        val names = aiPackage(facts, setOf(AiPart.Routines), AiSpan.All, TODAY).getValue("exercise_catalog").jsonObject.values.flatMap { group -> group.jsonArray.map { it.jsonObject.getValue("name").jsonPrimitive.content } }
        assertEquals(1, names.count { it == "Press de banca con barra" })
    }

    @Test fun `the format in the guide can be read back`() {
        val example = aiGuide(setOf(AiPart.Routines)).getValue("routine_format").toString().replace(Regex("\"exercise\":\"[^\"]*\""), "\"exercise\":\"Plancha\"")
        assertNotNull(readAiPlan(example, catalog))
    }

    @Test fun `a plan is found inside the whole answer`() {
        val plan = readAiPlan(
            """Aquí va {tu plan}: ```json
            {"routines":[{"name":"Empuje A","note":"Pecho","exercises":[
              {"exercise":"press de BANCA con barra","sets":4,"reps":"6-8","kg":"72,5","rir":2,"rest_seconds":150,"why":"Subes con {ganas}"},
              {"exercise":"Curl con barra de biceps","sets":3,"reps":12},
              {"exercise":"Plancha","sets":3,"seconds":45,"reps":"10"},
              {"exercise":"Sentadilla lunar","sets":3,"reps":10}]}]}
            ``` ¡Suerte!""", catalog
        )!!
        val (bench, curl, plank) = plan.routines.single().exercises
        assertEquals(listOf("bench", "curl", "plank"), listOf(bench, curl, plank).map { it.exercise.id })
        assertEquals(6..8, bench.reps)
        assertEquals(72.5, bench.kilos!!, 0.0)
        assertEquals(8f, bench.rpe)
        assertEquals(150, bench.restSeconds)
        assertEquals("Subes con {ganas}", bench.why)
        assertEquals(12..12, curl.reps)
        assertNull(plank.reps)
        assertEquals(45, plank.seconds)
        assertEquals(listOf("Sentadilla lunar"), plan.unknown)
    }

    @Test fun `absurd numbers are brought back to something that can be trained`() {
        val draft = readAiPlan("""{"name":"X","exercises":[{"name":"bench","sets":900,"reps":"0","kg":-5,"rpe":44,"rest_seconds":99999}]}""", catalog)!!.routines.single().exercises.single()
        assertEquals(DraftExercise.MOST_SETS, draft.sets)
        assertEquals(8..12, draft.reps)
        assertNull(draft.kilos)
        assertNull(draft.rpe)
        assertEquals(DraftExercise.USUAL_REST, draft.restSeconds)
    }

    @Test fun `text without a plan gives nothing`() {
        assertNull(readAiPlan("No tengo datos suficientes.", catalog))
        assertNull(readAiPlan("""{"routines":[{"name":"X","exercises":[{"exercise":"Nada"}]}]}""", catalog))
        assertNull(readAiPlan("""{"routines":[{"name":"X",""", catalog))
    }
}
