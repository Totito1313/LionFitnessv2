package com.schwarckstudio.lionfitness.util

import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.Mark
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class SetTextTest {

    private val spanish = Locale("es", "ES")

    @Test
    fun aSetReadsTheWayItIsMeasured() {
        assertEquals("62,5 kg × 9", Mark(62.5, 9).text(spanish))
        assertEquals("9 reps", Mark(0.0, 9).text(spanish))
        assertEquals("1:30", Mark(seconds = 90).text(spanish))
        assertEquals("10 kg × 0:45", Mark(10.0, seconds = 45).text(spanish))
        assertEquals("5,2 km · 28:10", Mark(seconds = 1690, meters = 5200.0).text(spanish))
        assertEquals("400 m", Mark(meters = 400.0).text(spanish))
    }

    @Test
    fun theKeyboardOfNumbersHasNoColon() {
        assertEquals(45, "45".toSecondsOrNull())
        assertEquals(90, "130".toSecondsOrNull())
        assertEquals(90, "1:30".toSecondsOrNull())
        assertEquals(3725, "10205".toSecondsOrNull())
        assertEquals(3725, "1:02:05".toSecondsOrNull())
        assertNull("".toSecondsOrNull())
        assertNull(":".toSecondsOrNull())
    }

    @Test
    fun inCardioAShortNumberIsMinutes() {
        assertEquals(1800, "30".toSecondsOrNull(inMinutes = true))
        assertEquals(7200, "120".toSecondsOrNull(inMinutes = true))
        assertEquals(1690, "2810".toSecondsOrNull(inMinutes = true))
        assertEquals(1690, "28:10".toSecondsOrNull(inMinutes = true))
    }

    @Test
    fun thePlanOfASetOnlySaysWhatIsKnown() {
        val set = ActiveWorkoutSet(exerciseId = "x", setNumber = 1, type = SetType.NORMAL, weight = null, reps = null)
        assertEquals("", set.planText(Measure.WEIGHT, spanish))
        assertEquals("60 kg × 8-12", set.copy(targetWeight = 60.0, targetReps = "8-12").planText(Measure.WEIGHT, spanish))
        assertEquals("0:45", set.copy(targetSeconds = 45, targetReps = "10").planText(Measure.TIME, spanish))
        assertEquals("5 km", set.copy(previousMeters = 5000.0).planText(Measure.DISTANCE, spanish))
    }
}
