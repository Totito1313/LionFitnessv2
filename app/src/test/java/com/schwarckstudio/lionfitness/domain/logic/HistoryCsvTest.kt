package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset
import java.util.Locale

class HistoryCsvTest {

    private val workout = WorkoutReport(
        WorkoutSessionEntity(id = "w", routineId = null, name = "Empuje; pesado", startTime = 0, durationSeconds = 3300, note = "Dormí \"mal\""),
        listOf(
            exercise("Press de banca", WorkoutSetEntity(sessionId = "w", exerciseId = "a", setNumber = 1, weight = 62.5, reps = 9, rpe = 8.5f, isPersonalRecord = true)),
            exercise("=HYPERLINK(1)", WorkoutSetEntity(sessionId = "w", exerciseId = "b", setNumber = 1, weight = 0.0, reps = 0, timeDuration = 1690, distance = 5200.0))
        )
    )

    @Test
    fun whereDecimalsUseACommaColumnsUseASemicolon() {
        val lines = HistoryCsv.of(listOf(workout), Locale("es", "ES"), ZoneOffset.UTC).trim().lines()
        assertEquals(3, lines.size)
        assertEquals(13, lines.first().split(";").size)
        assertTrue(lines[1], lines[1].startsWith("1970-01-01 00:00;\"Empuje; pesado\";55;Press de banca;1;Normal;62,5;9;;;8,5;"))
        assertTrue("quotes are doubled", lines[1].endsWith("\"Dormí \"\"mal\"\"\""))
    }

    @Test
    fun elsewhereItIsAPlainCommaFile() {
        val line = HistoryCsv.of(listOf(workout), Locale.US, ZoneOffset.UTC).trim().lines()[1]
        assertTrue(line, line.startsWith("1970-01-01 00:00,Empuje; pesado,55,Press de banca,1,Normal,62.5,9,,,8.5,"))
    }

    @Test
    fun aNameIsNeverAFormula() {
        val line = HistoryCsv.of(listOf(workout), Locale.US, ZoneOffset.UTC).trim().lines()[2]
        assertTrue(line, "'=HYPERLINK(1),1,Normal,,,1690,5.2," in line)
    }

    private fun exercise(name: String, set: WorkoutSetEntity) =
        ExerciseReport(set.exerciseId, name, MuscleGroup.CHEST, BodyWork(), null, null, null, listOf(set))
}
