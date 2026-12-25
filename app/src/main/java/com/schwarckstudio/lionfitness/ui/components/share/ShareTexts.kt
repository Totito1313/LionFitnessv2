package com.schwarckstudio.lionfitness.ui.components.share

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.domain.logic.ShareData
import com.schwarckstudio.lionfitness.domain.logic.ShareLine
import com.schwarckstudio.lionfitness.domain.logic.ShareLook
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.figure
import com.schwarckstudio.lionfitness.util.percent
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.weightNumber
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** Una cifra de la tarjeta, con su unidad y qué cuenta. */
internal data class ShareFigure(val value: String, val unit: String?, val label: String)

/** Lo que dice una tarjeta, en palabras. Lo usan el dibujo, el texto que se comparte y lo que lee TalkBack. */
internal class ShareWords(private val data: ShareData, private val resources: Resources, private val locale: Locale) {
    private fun of(id: Int, vararg args: Any) = resources.getString(id, *args)

    val title: String
        get() = when (data.topic) {
            ShareTopic.Workout, ShareTopic.Exercise -> data.name ?: of(R.string.report_unknown_exercise)
            ShareTopic.Month -> monthText(data.month, locale)
            ShareTopic.Progress -> of(R.string.share_title_progress)
            ShareTopic.Muscles -> of(R.string.share_title_muscles)
            ShareTopic.Ranks -> of(R.string.share_title_ranks)
            ShareTopic.Gym -> of(R.string.share_title_gym)
        }

    val moment: String
        get() = when (data.topic) {
            ShareTopic.Workout, ShareTopic.Ranks -> data.to.text("EEEEdMMMM", locale)
            ShareTopic.Exercise, ShareTopic.Gym -> of(R.string.share_since, data.from.text("MMMy", locale))
            ShareTopic.Month -> of(R.string.share_topic_month)
            ShareTopic.Progress, ShareTopic.Muscles -> "${day(data.from)} – ${day(data.to)}"
        }

    val figures: List<ShareFigure>
        get() = listOfNotNull(
            if (data.topic == ShareTopic.Ranks) data.board?.overall?.let { ShareFigure(it.rank.label, null, of(R.string.share_figure_rank)) } else null,
            if (data.topic == ShareTopic.Exercise) data.lift?.figure(locale, 1)?.let { (number, unit) -> ShareFigure(number, unit, of(R.string.share_figure_max)) } else null,
            if (data.topic != ShareTopic.Workout) ShareFigure(data.workouts.toString(), null, of(R.string.share_figure_workouts)) else null,
            if (data.volumeKg > 0) ShareFigure(kilos(data.volumeKg, 0), KG, of(R.string.share_figure_volume)) else null,
            if (data.topic != ShareTopic.Exercise && data.topic != ShareTopic.Ranks) ShareFigure(durationText(data.seconds), null, of(R.string.share_figure_time)) else null,
            ShareFigure(number(data.sets.toDouble(), 0), null, of(R.string.share_figure_sets)),
            if (data.topic == ShareTopic.Workout && data.records.isNotEmpty()) ShareFigure(data.records.size.toString(), null, of(R.string.share_figure_records)) else null
        )

    /** La cifra que más dice y qué es; null si no hay ninguna que valga la pena en grande. */
    fun total(): Pair<String, String>? = when {
        data.topic == ShareTopic.Ranks -> data.board?.overall?.let { it.rank.label to of(R.string.share_total_rank) }
        data.topic == ShareTopic.Exercise && data.lift != null -> data.lift.figure(locale, 1).let { (number, unit) -> number to "$unit ${of(if (data.lift.reps == null) R.string.share_total_max else R.string.lift_reps_note)}" }
        data.volumeKg > 0 -> kilos(data.volumeKg, 0) to
            if (data.topic == ShareTopic.Workout) of(R.string.share_total_minutes, durationText(data.seconds), word) else resources.getQuantityString(R.plurals.share_total_workouts, data.workouts, data.workouts, word)
        else -> durationText(data.seconds) to of(R.string.share_figure_time)
    }

    fun name(line: ShareLine): String = line.exercise.name ?: of(R.string.report_unknown_exercise)

    fun value(line: ShareLine): String = line.mark?.text(locale) ?: (line.reps?.let { "$it reps" } ?: line.max?.let { "${kilos(it, 1)} $KG" }).orEmpty()

    /** «kilos» o «libras». */
    private val word: String get() = of(if (Units.isImperial) R.string.unit_pounds else R.string.unit_kilos)

    fun kilos(value: Double, decimals: Int): String = value.weightNumber(locale, decimals, grouping = true)

    fun number(value: Double, decimals: Int): String = value.toLocalText(locale, decimals, grouping = true)

    /** El total en kilos y con qué se compara: lo elegido si sigue cabiendo o, si no, lo que mejor lo diga. */
    fun volume(look: ShareLook): Pair<HeavyThing, Int>? =
        data.kilosIn(look.span).let { kilos -> look.thing?.let { it to it.countIn(kilos) }?.takeIf { it.second > 0 } ?: HeavyThing.of(kilos) }

    private fun day(day: LocalDate) = day.text("dMMM", locale)

    /** Lo mismo que se ve, para un chat donde no cabe una imagen. */
    fun plain(): String = buildList {
        add("$title · LionFitness")
        add(moment.replaceFirstChar { it.uppercase() })
        add(figures.joinToString(" · ") { listOfNotNull(it.value, it.unit).joinToString(" ") + " (${it.label.lowercase()})" })
        if (data.topic == ShareTopic.Ranks) data.board?.muscles.orEmpty().forEach { add("• ${it.muscle.label}: ${it.score.rank.label}") }
        else data.lines.take(PlainLines).forEach { add("• ${name(it)}: ${value(it)}" + if (it.isRecord) " (${of(R.string.report_record)})" else "") }
    }.joinToString("\n")

    companion object {
        val KG: String get() = Units.weight
        private const val PlainLines = 20
    }
}

@Composable
internal fun shareWords(data: ShareData): ShareWords = ShareWords(data, LocalResources.current, appLocale)

/** «Diciembre 2026». */
internal fun monthText(month: YearMonth, locale: Locale): String = month.atDay(1).let { "${it.text("LLLL", locale)} ${it.year}" }.replaceFirstChar { it.uppercase() }

/** «+6 %»; null si no llegó a cambiar. */
internal fun changeText(percent: Double?): String? =
    percent?.roundToInt()?.takeIf { it != 0 }?.let { "${if (it > 0) "+" else "−"}${abs(it)}".percent() }
