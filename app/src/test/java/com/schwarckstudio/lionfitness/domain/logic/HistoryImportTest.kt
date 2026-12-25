package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HistoryImportTest {
    @Test
    fun `a Strong file becomes workouts with their sets in order`() {
        val history = HistoryImport.read(
            """
            Date,Workout Name,Duration,Exercise Name,Set Order,Weight,Reps,Distance,Seconds,Notes,Workout Notes,RPE
            2024-03-04 18:05:11,"Push, day A",1h 2m,"Bench Press (Barbell)",W,20.0,10,0,0,"","Felt ~great~",
            2024-03-04 18:05:11,"Push, day A",1h 2m,"Bench Press (Barbell)",1,60.0,8,0,0,"","Felt ~great~",8
            2024-03-04 18:05:11,"Push, day A",1h 2m,"Bench Press (Barbell)",Rest Timer,0,0,0,90,"","",
            2024-03-04 18:05:11,"Push, day A",1h 2m,"Running",1,0,0,5.2,1690,"","",
            2024-03-01 07:00:00,"Legs",45m,"Plank",1,0,0,0,60,"","",
            """.trimIndent().replace("~", "\"\"")
        )!!
        assertEquals(HistorySource.Strong, history.source)
        assertNull("this file never says the unit", history.inPounds)
        assertEquals("oldest first", listOf("Legs", "Push, day A"), history.workouts.map { it.name })
        val push = history.workouts.last()
        assertEquals(LocalDateTime.of(2024, 3, 4, 18, 5, 11), push.start)
        assertEquals(3720L, push.seconds)
        assertEquals("Felt \"great\"", push.note)
        assertEquals(listOf(SetType.WARMUP to 20.0, SetType.NORMAL to 60.0), push.exercises.first().sets.map { it.type to it.weight })
        assertEquals(8f, push.exercises.first().sets.last().rpe)
        assertEquals(5200.0, push.exercises.last().sets.single().meters!!, 0.001)
        assertEquals(listOf(Measure.WEIGHT, Measure.DISTANCE, Measure.TIME), listOf("Bench Press (Barbell)", "Running", "Plank").map(history::measureOf))
    }

    @Test
    fun `the older Strong file says its units and splits with semicolons`() {
        val history = HistoryImport.read(
            "Date;Workout Name;Exercise Name;Set Order;Weight;Weight Unit;Reps;RPE;Distance;Distance Unit;Seconds;Notes;Workout Notes;Workout Duration\r\n" +
                "2020-01-02 10:00:00;Pull;Deadlift (Barbell);1;225,0;lbs;5;;;;0;;;55min\r\n2020-01-02 10:00:00;Pull;Running;1;;;;;1;mi;600;;;55min\r\n"
        )!!
        assertEquals(true, history.inPounds)
        val (deadlift, running) = history.workouts.single().exercises
        assertEquals(225.0, deadlift.sets.single().weight, 0.0)
        assertEquals(1609.344, running.sets.single().meters!!, 0.001)
        assertEquals(3300L, history.workouts.single().seconds)
    }

    @Test
    fun `a Hevy file keeps its supersets and says its unit in the header`() {
        val history = HistoryImport.read(
            """
            "title","start_time","end_time","description","exercise_title","superset_id","exercise_notes","set_index","set_type","weight_kg","reps","distance_km","duration_seconds","rpe"
            "Torso","28 mar 2025, 17:29","28 mar 2025, 18:31","","Pull Up","0","",0,"normal",,8,,,
            "Torso","28 mar 2025, 17:29","28 mar 2025, 18:31","","Lateral Raise (Dumbbell)","0","",0,"dropset",10,15,,,9.5
            """.trimIndent()
        )!!
        assertEquals(HistorySource.Hevy to false, history.source to history.inPounds)
        val torso = history.workouts.single()
        assertEquals(LocalDateTime.of(2025, 3, 28, 17, 29), torso.start)
        assertEquals(3720L, torso.seconds)
        assertEquals(listOf("0", "0"), torso.exercises.map { it.superset })
        assertEquals(SetType.DROP_SET, torso.exercises.last().sets.single().type)
        assertEquals(Measure.BODYWEIGHT, history.measureOf("Pull Up"))
        assertEquals(true, HistoryImport.read("title,start_time,exercise_title,set_type,weight_lbs,reps\nA,\"1 Jan 2025, 10:00\",Squat (Barbell),normal,225,5")!!.inPounds)
    }

    @Test
    fun `dates are understood in several languages`() {
        val expected = LocalDateTime.of(2025, 8, 5, 9, 7)
        listOf("5 Aug 2025, 09:07", "5 ago 2025, 9:07", "5 de agosto de 2025, 09:07", "5 août 2025, 09:07", "2025-08-05 09:07", "Aug 5, 2025, 9:07 AM").forEach { assertEquals(it, expected, HistoryImport.dateOf(it)) }
        assertEquals(LocalDateTime.of(2025, 7, 1, 21, 30), HistoryImport.dateOf("Jul 1, 2025, 9:30 PM"))
        assertEquals(6 to 7, HistoryImport.dateOf("3 juin 2025, 10:00")!!.monthValue to HistoryImport.dateOf("3 juil. 2025, 10:00")!!.monthValue)
        listOf("", "ayer", "31 feb 2025, 10:00").forEach { assertNull(it, HistoryImport.dateOf(it)) }
    }

    @Test
    fun `any other file is not a history`() {
        listOf("", "hola", "a,b,c\n1,2,3", "Date,Workout Name,Exercise Name,Set Order,Weight,Reps\n").forEach { assertNull(HistoryImport.read(it)) }
    }
}
