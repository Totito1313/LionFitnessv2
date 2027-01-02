package com.schwarckstudio.lionfitness.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import com.schwarckstudio.lionfitness.MainActivity
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.dao.SupplementDao
import com.schwarckstudio.lionfitness.data.local.entity.SupplementIntakeEntity
import com.schwarckstudio.lionfitness.data.local.entity.SupplementPlanEntity
import com.schwarckstudio.lionfitness.domain.logic.dueSince
import com.schwarckstudio.lionfitness.domain.logic.nextReminder
import com.schwarckstudio.lionfitness.domain.model.DoseUnit
import com.schwarckstudio.lionfitness.util.AppLanguage
import com.schwarckstudio.lionfitness.util.toLocalText
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * El aviso de lo que se toma, siempre el de la próxima toma; al sonar avisa de todas las de ese rato y pone el siguiente.
 * Son dos alarmas a la misma hora porque ninguna basta: una llega en diez minutos pero espera si el teléfono duerme, y la otra lo despierta pero puede tardar una hora. La que suena antes mueve las dos.
 *
 * Se guarda para qué hora están puestas. Quien llegue primero pasada esa hora, sea la alarma, otro recordatorio o abrir la app, avisa; si no, al poner la siguiente se perdería la que venía con retraso.
 */
@Singleton
class SupplementReminder @Inject constructor(@ApplicationContext private val context: Context, private val dao: SupplementDao) {
    private val alarms = context.getSystemService(AlarmManager::class.java)
    private val saved = context.getSharedPreferences("supplement_reminder", Context.MODE_PRIVATE)
    private val oneAtATime = Mutex()

    suspend fun schedule() = oneAtATime.withLock {
        val now = LocalDateTime.now()
        saved.getString(SET_FOR, null)?.let(LocalDateTime::parse)?.takeIf { it <= now }?.let { remind(it, now) }
        val next = nextReminder(now, dao.getPlans().first(), taken(now.toLocalDate()))
        saved.edit { putString(SET_FOR, next?.toString()) }
        if (next == null) return@withLock listOf(ID, ID_IDLE).forEach { alarms.cancel(ring(it)) }
        val at = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        alarms.setWindow(AlarmManager.RTC_WAKEUP, at, TEN_MINUTES, ring(ID))
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, ring(ID_IDLE))
    }

    private suspend fun remind(since: LocalDateTime, now: LocalDateTime) {
        val due = dueSince(since, now, dao.getPlans().first(), taken(now.toLocalDate().minusDays(1)))
        if (due.isEmpty()) return
        val words = AppLanguage.wrap(context)
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL, words.getString(R.string.supp_channel), NotificationManager.IMPORTANCE_DEFAULT))
        val texts = due.map { words.getString(R.string.supp_dose, it.plan.name, it.plan.amountText(words)) }
        val open = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val done = Intent(context, ReminderReceiver::class.java).setAction(ACTION_TAKEN).putExtra(DOSES, due.map { "${it.day.toEpochDay()} ${it.minute} ${it.plan.id}" }.toTypedArray())
        manager.notify(
            ID, Notification.Builder(context, CHANNEL).setSmallIcon(R.drawable.ic_stat_lion).setColor(context.getColor(R.color.notification_accent)).setCategory(Notification.CATEGORY_REMINDER)
                .setContentTitle(texts.singleOrNull() ?: words.resources.getQuantityString(R.plurals.supp_due, due.size, due.size)).apply { if (texts.size > 1) setContentText(texts.joinToString()) }
                .setStyle(if (texts.size > 1) Notification.BigTextStyle().bigText(texts.joinToString("\n")) else null)
                // Lo que alguien toma es cosa suya: con el teléfono bloqueado solo se ve que toca algo
                .setVisibility(Notification.VISIBILITY_PRIVATE)
                .setContentIntent(PendingIntent.getActivity(context, ID, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)).setAutoCancel(true)
                .addAction(Notification.Action.Builder(null, words.getString(R.string.supp_taken), PendingIntent.getBroadcast(context, ID, done, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)).build())
                .build()
        )
    }

    /** El botón del aviso: apunta lo que decía, aunque se pulse más tarde. */
    suspend fun take(intent: Intent) {
        val plans = dao.getPlans().first().associateBy { it.id }
        intent.getStringArrayExtra(DOSES).orEmpty().forEach { dose ->
            val (day, minute, id) = dose.split(' ', limit = 3)
            plans[id]?.let { dao.save(it.taken(day.toLong(), minute.toInt())) }
        }
        context.getSystemService(NotificationManager::class.java).cancel(ID)
    }

    private suspend fun taken(from: LocalDate) = dao.getIntakes(from.toEpochDay()).first()

    private fun ring(id: Int): PendingIntent =
        PendingIntent.getBroadcast(context, id, Intent(context, ReminderReceiver::class.java).setAction(ACTION_RING), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    companion object {
        const val ACTION_RING = "com.schwarckstudio.lionfitness.SUPPLEMENT"
        const val ACTION_TAKEN = "com.schwarckstudio.lionfitness.SUPPLEMENT_TAKEN"
        private const val CHANNEL = "supplements"
        private const val SET_FOR = "set_for"
        private const val DOSES = "doses"
        private const val ID = 9
        private const val ID_IDLE = 10
        private const val TEN_MINUTES = 10 * 60_000L
    }
}

/** Una toma de este plan. El mismo plan, el mismo día y la misma hora es siempre la misma toma: pulsar dos veces no la apunta dos. */
fun SupplementPlanEntity.taken(day: Long, minute: Int): SupplementIntakeEntity =
    SupplementIntakeEntity("$id $day $minute", id, substanceId, name, amount, unit, day, minute, System.currentTimeMillis())

/** «5 g», «2 cápsulas». */
fun SupplementPlanEntity.amountText(words: Context): String = amountText(words, amount, DoseUnit.of(unit) ?: DoseUnit.Pill)

fun amountText(words: Context, amount: Double, unit: DoseUnit): String {
    val number = amount.toLocalText(words.resources.configuration.locales[0], grouping = true)
    val many = if (amount == 1.0) 1 else 2
    return when (unit) {
        DoseUnit.Pill -> words.resources.getQuantityString(R.plurals.supp_pills, many, number)
        DoseUnit.Scoop -> words.resources.getQuantityString(R.plurals.supp_scoops, many, number)
        DoseUnit.International -> words.getString(R.string.supp_iu, number)
        DoseUnit.Gram, DoseUnit.Milligram, DoseUnit.Microgram, DoseUnit.Milliliter -> "$number ${unit.key}"
    }
}
