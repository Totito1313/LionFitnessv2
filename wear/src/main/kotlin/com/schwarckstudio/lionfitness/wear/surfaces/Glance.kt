package com.schwarckstudio.lionfitness.wear.surfaces

import android.content.Context
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.WatchWorkout
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.ui.Weigh
import com.schwarckstudio.lionfitness.wear.ui.asWeight
import com.schwarckstudio.lionfitness.wear.ui.hourIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Lo que se cuenta fuera de la app, en un vistazo: lo que toca o, entrenando, por dónde se va. Lo mismo en los widgets y en las complicaciones. */
class AtAGlance(val label: String, val title: String, val detail: String, val color: Int, val parts: Map<String, Float>, val isWoman: Boolean, val isBack: Boolean, val restUntil: Long? = null, val isTraining: Boolean = false,
    /** Entrenando, la serie por la que se va: «2/4». */
    val mark: String = ""
)

/** Null: no hay ninguna rutina que contar. */
fun glanceOf(context: Context, plan: WatchPlan?, workout: WatchWorkout?): AtAGlance? {
    val at = workout?.now
    val exercise = workout?.exercise
    if (workout != null) {
        val rest = workout.restUntil?.takeIf { !workout.isPaused && it > System.currentTimeMillis() }
        val set = workout.set
        val detail = when {
            workout.isPaused -> context.getString(R.string.paused)
            // La hora no caduca: una cuenta atrás escrita se quedaría vieja al momento
            rest != null -> context.getString(R.string.rest_ends, hourIn(context, rest))
            set == null -> ""
            set.weight > 0 -> "${set.weight.asWeight()} ${context.getString(Weigh.unit)} × ${set.asked ?: set.reps}"
            else -> set.asked ?: ""
        }
        return AtAGlance(
            exercise?.name ?: workout.name, if (at != null) context.getString(R.string.set_of, at.set + 1, workout.exercises[at.exercise].sets.size) else context.getString(R.string.all_done), detail, workout.color,
            exercise?.parts.orEmpty(), plan?.routines?.firstOrNull()?.isWoman == true, exercise?.isBack == true, rest, true, at?.let { "${it.set + 1}/${workout.exercises[it.exercise].sets.size}" }.orEmpty()
        )
    }
    if (plan == null) return null
    val routine = plan.today ?: plan.routines.firstOrNull() ?: return null
    val isToday = plan.todayId == routine.id && Instant.ofEpochMilli(plan.sentAt).atZone(ZoneId.systemDefault()).toLocalDate() == LocalDate.now()
    val sets = context.resources.getQuantityString(R.plurals.sets, routine.sets, routine.sets)
    return AtAGlance(
        context.getString(if (isToday) R.string.today_is else R.string.up_next_short), routine.name, if (routine.minutes > 0) "$sets, ${context.getString(R.string.minutes, routine.minutes)}" else sets, routine.color, routine.parts, routine.isWoman, routine.isBack
    )
}
