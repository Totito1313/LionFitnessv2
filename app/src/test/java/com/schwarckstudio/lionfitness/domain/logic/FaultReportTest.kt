package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FaultReportTest {
    @Test
    fun `a report says where it failed and never what the person wrote`() {
        val report = FaultReport.of(IllegalStateException("Nota: me duele la rodilla", NumberFormatException("Mi rutina secreta")))
        assertTrue(report.startsWith("java.lang.IllegalStateException\n    at " + javaClass.name))
        assertTrue("java.lang.NumberFormatException" in report)
        assertFalse("rodilla" in report || "secreta" in report)
    }

    @Test
    fun `a fault that causes itself ends`() {
        val loop = object : RuntimeException() { override val cause: Throwable get() = this }
        assertEquals(1, FaultReport.of(loop).lines().count { !it.startsWith(" ") })
    }

    @Test
    fun `of a frozen app only the main thread is kept`() {
        val trace = """
            ----- pid 1 at 2026 -----
            Cmd line: x

            "Signal Catcher" daemon prio=10 tid=6 Runnable
              at nothing

            "main" prio=5 tid=1 Blocked
              | group="main" sCount=1
              at com.lion.Slow.work(SourceFile:12)
              at android.os.Looper.loop(Looper.java:1)

            "worker" prio=5
              at other
        """.trimIndent()
        assertEquals(listOf("\"main\" prio=5 tid=1 Blocked", "  at com.lion.Slow.work(SourceFile:12)", "  at android.os.Looper.loop(Looper.java:1)"), FaultReport.mainThread(trace).lines())
    }
}
