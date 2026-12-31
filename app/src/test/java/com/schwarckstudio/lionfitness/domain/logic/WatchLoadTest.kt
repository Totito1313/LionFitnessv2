package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.watch.WatchExercise
import org.junit.Assert.assertEquals
import org.junit.Test

/** El teléfono y el reloj tienen que decir los mismos kilos: la regla la pone el teléfono y el reloj solo echa la cuenta. */
class WatchLoadTest {
    private fun onWatch(rule: LoadRule, bodyKg: Double?, weight: Double, reps: Int): Double {
        val (times, extra) = rule.forWatch(bodyKg)
        return WatchExercise("x", "x", "x", times = times, extra = extra).moved(weight, reps)
    }

    @Test
    fun `both say the same kilos for every rule, with and without a body weight`() {
        val rules = listOf(
            LoadRule(), LoadRule(times = 2), LoadRule(isSided = true), LoadRule(times = 2, isSided = true), LoadRule(body = 1f), LoadRule(body = 0.64f), LoadRule(body = 0.7f, isSided = true), LoadRule(body = 1f, isHelp = true),
            LoadRule(body = 1f, isHelp = true, isSided = true)
        )
        for (rule in rules) for (body in listOf(null, 62.0, 90.5)) for (weight in listOf(0.0, 9.0, 24.0, 100.0)) for (reps in listOf(0, 1, 11)) {
            assertEquals("$rule, body $body, $weight x $reps", rule.volume(Mark(weight, reps), body), onWatch(rule, body, weight, reps), 1e-6)
        }
    }

    @Test
    fun `nine kilos in each hand are eighteen`() = assertEquals(198.0, onWatch(LoadRule(times = 2), null, 9.0, 11), 0.0)
}
