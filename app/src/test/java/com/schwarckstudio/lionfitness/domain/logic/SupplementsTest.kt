package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.SupplementIntakeEntity
import com.schwarckstudio.lionfitness.data.local.entity.SupplementPlanEntity
import com.schwarckstudio.lionfitness.domain.model.Amount
import com.schwarckstudio.lionfitness.domain.model.DoseUnit
import com.schwarckstudio.lionfitness.domain.model.Substance
import com.schwarckstudio.lionfitness.domain.model.SubstanceFile
import java.io.File
import java.time.LocalDate
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SupplementsTest {
    // Un jueves
    private val today = LocalDate.of(2026, 12, 31)
    private val creatine = plan("creatine", 5.0, "g", "540")
    private val coffee = plan("coffee", 200.0, "mg", "480,960", substance = "cafeina")

    private fun plan(id: String, amount: Double, unit: String, times: String, days: Int = EVERY_DAY, remind: Boolean = true, from: LocalDate = today.minusDays(30), substance: String? = null) =
        SupplementPlanEntity(id, substance, id, amount, unit, times, days, remind, from.toEpochDay())

    private fun SupplementPlanEntity.took(day: LocalDate, minute: Int) = SupplementIntakeEntity("$id ${day.toEpochDay()} $minute", id, substanceId, name, amount, unit, day.toEpochDay(), minute, 1)

    @Test
    fun `a day has one dose for each time, in order, and knows which are taken`() {
        val doses = dosesOn(today, listOf(creatine, coffee), listOf(coffee.took(today, 480), coffee.took(today.minusDays(1), 960)))
        assertEquals(listOf("coffee 480 true", "creatine 540 false", "coffee 960 false"), doses.map { "${it.plan.id} ${it.minute} ${it.isTaken}" })
    }

    @Test
    fun `a plan only counts on its days and from the day it began`() {
        val mondays = plan("iron", 1.0, "u", "600", days = 1)
        assertEquals(emptyList<Dose>(), dosesOn(today, listOf(mondays), emptyList()))
        assertEquals(1, dosesOn(today.plusDays(4), listOf(mondays), emptyList()).size)
        assertEquals(emptyList<Dose>(), dosesOn(today, listOf(plan("new", 1.0, "u", "600", from = today.plusDays(1))), emptyList()))
    }

    @Test
    fun `broken or repeated times are ignored`() = assertEquals(listOf(0, 540), plan("x", 1.0, "g", "540, 0,540,abc,5000,").minutes)

    @Test
    fun `the next reminder skips what is taken, what is silent and what has passed`() {
        val silent = plan("silent", 1.0, "g", "500", remind = false)
        val plans = listOf(creatine, coffee, silent)
        assertEquals(today.atTime(9, 0), nextReminder(today.atTime(8, 0), plans, emptyList()))
        assertEquals(today.atTime(16, 0), nextReminder(today.atTime(8, 0), plans, listOf(creatine.took(today, 540))))
        assertEquals(today.plusDays(1).atTime(8, 0), nextReminder(today.atTime(20, 0), plans, emptyList()))
        assertNull(nextReminder(today.atTime(8, 0), listOf(silent), emptyList()))
    }

    @Test
    fun `when it rings it tells what was due since the time it was set for`() {
        val plans = listOf(creatine, coffee, plan("silent", 1.0, "g", "540", remind = false))
        fun due(hour: Int, minute: Int, intakes: List<SupplementIntakeEntity> = emptyList()) = dueSince(today.atTime(9, 0), today.atTime(hour, minute), plans, intakes).map { it.plan.id }
        assertEquals(listOf("creatine"), due(9, 4))
        assertEquals("an hour late it still tells", listOf("creatine"), due(10, 0))
        assertEquals("already taken", emptyList<String>(), due(9, 4, listOf(creatine.took(today, 540))))
        assertEquals("the phone was off all day", listOf("coffee"), due(23, 0))
    }

    @Test
    fun `a dose before midnight is told when the alarm arrives the next day`() {
        val night = plan("magnesium", 200.0, "mg", "1430")
        val due = dueSince(today.atTime(23, 50), today.plusDays(1).atTime(0, 20), listOf(night), emptyList())
        assertEquals("the dose belongs to the day it was due", listOf(today to 1430), due.map { it.day to it.minute })
        assertEquals(emptyList<Dose>(), dueSince(today.atTime(23, 50), today.plusDays(1).atTime(0, 20), listOf(night), listOf(night.took(today, 1430))))
    }

    @Test
    fun `the week counts what was due so far`() {
        val taken = (1L..6L).map { creatine.took(today.minusDays(it), 540) }
        assertEquals("today's has not come yet", 6 to 6, keptUp(today.atTime(8, 0), listOf(creatine), taken))
        assertEquals(6 to 7, keptUp(today.atTime(10, 0), listOf(creatine), taken))
        val new = plan("new", 1.0, "g", "540", from = today.minusDays(1))
        assertEquals("the day it was written down it may have been late already", 0 to 1, keptUp(today.atTime(10, 0), listOf(new), emptyList()))
    }

    @Test
    fun `what is no longer planned still shows the day it was taken`() {
        val gone = creatine.took(today, 540)
        assertEquals(listOf(gone), looseOn(today, listOf(coffee), listOf(gone)))
        assertEquals(emptyList<SupplementIntakeEntity>(), looseOn(today, listOf(creatine), listOf(gone)))
    }

    @Test
    fun `weights turn into each other, and volumes do not`() {
        assertEquals(5000.0, Amount(5.0, DoseUnit.Gram).inUnit(DoseUnit.Milligram)!!.value, 1e-9)
        assertEquals(0.1, Amount(100.0, DoseUnit.Microgram).inUnit(DoseUnit.Milligram)!!.value, 1e-9)
        assertNull(Amount(5.0, DoseUnit.Milliliter).inUnit(DoseUnit.Gram))
    }

    @Test
    fun `going over the daily limit is told, whatever the unit`() {
        val caffeine = spanish.single { it.id == "cafeina" }
        val doses = { plans: List<SupplementPlanEntity> -> dosesOn(today, plans, emptyList()) }
        assertNull("400 mg is the limit, not over it", overLimit(caffeine, doses(listOf(coffee))))
        val gum = plan("gum", 0.1, "g", "700", substance = "cafeina")
        assertEquals(500.0, overLimit(caffeine, doses(listOf(coffee, gum)))!!.value, 1e-9)
    }

    @Test
    fun `it is found by any of its names, in either language and without accents`() {
        assertEquals("cafeina", spanish.matching("CAFEINA").first().id)
        assertEquals(listOf("creatina"), spanish.matching("creatine mono").map { it.id })
        assertEquals(listOf("semaglutida"), spanish.matching("ozempic").map { it.id })
        assertEquals(emptyList<Substance>(), spanish.matching("zzz"))
    }

    // El catálogo

    @Test
    fun `every entry is complete in both languages and says where it comes from`() {
        assertEquals(spanish.map { it.id }, english.map { it.id })
        assertEquals(spanish.size, spanish.map { it.id }.toSet().size)
        (spanish + english).forEach { item ->
            assertTrue(item.id, item.sources.isNotEmpty() && item.sources.all { it.url.startsWith("https://") && it.title.isNotBlank() })
            assertTrue(item.id, item.words.name.isNotBlank() && item.words.what.isNotBlank() && item.words.science.isNotBlank() && item.words.effects.isNotBlank())
            if (item.group.isSupplement) assertTrue(item.id, item.evidence != null && item.words.amount != null && item.words.timing != null && item.words.careful != null)
            else assertTrue(item.id, item.approval != null && item.words.legal != null && item.family != null)
        }
    }

    @Test
    fun `what is not a supplement never carries an amount nor when to take it`() {
        val amounts = Regex("""\d\s*(mg|mcg|µg|ml|g|UI|IU)\b""")
        (spanish + english).filterNot { it.group.isSupplement }.forEach { item ->
            assertNull(item.id, item.words.amount)
            assertNull(item.id, item.words.timing)
            assertNull(item.id, item.limit)
            val text = listOfNotNull(item.words.what, item.words.science, item.words.effects, item.words.legal, item.family?.effects, item.family?.careful).joinToString(" ")
            assertEquals(item.id, null, amounts.find(text)?.value)
        }
    }

    @Test
    fun `only supplements and real medicines can be planned`() {
        assertTrue(spanish.filter { it.group.isSupplement }.all { it.canBePlanned })
        assertEquals(emptyList<String>(), listOf("bpc157", "ostarina", "trembolona", "dnp", "cardarina").filter { id -> spanish.single { it.id == id }.canBePlanned })
        assertTrue(spanish.single { it.id == "semaglutida" }.canBePlanned)
    }

    @Test
    fun `what has not been reviewed never goes to Google Play`() {
        assertEquals(emptyList<String>(), listOf("supplements.json", "substances.json").filter { File("src/main/assets/$it").exists() })
        assertTrue("medicines stay in their own file", catalogOf(read("review/assets/supplements.json"), false).all { it.group.isSupplement })
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
        fun read(path: String) = json.decodeFromString<SubstanceFile>(File("src/$path").readText())
        val files = listOf(read("review/assets/supplements.json"), read("review/assets/substances.json"))
        val spanish = files.flatMap { catalogOf(it, false) }
        val english = files.flatMap { catalogOf(it, true) }
    }
}
