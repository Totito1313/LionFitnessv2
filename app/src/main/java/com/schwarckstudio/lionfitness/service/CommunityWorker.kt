package com.schwarckstudio.lionfitness.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.schwarckstudio.lionfitness.MainActivity
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.repository.CommunityException
import com.schwarckstudio.lionfitness.data.repository.CommunityRepository
import com.schwarckstudio.lionfitness.domain.manager.ChallengeTeller
import com.schwarckstudio.lionfitness.domain.model.CommunityNews
import com.schwarckstudio.lionfitness.domain.model.NewsKind
import com.schwarckstudio.lionfitness.util.AppLanguage
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

/** Cada tres horas pregunta si alguien ha contestado o rugido a lo de uno. A quien no está en Comunidad, o lo apagó, no le corre nada. */
class CommunityWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Needs {
        fun community(): CommunityRepository
        fun challenges(): ChallengeTeller
    }

    override suspend fun doWork(): Result {
        val needs = EntryPointAccessors.fromApplication<Needs>(applicationContext)
        val community = needs.community()
        val state = community.state.first()
        try {
            if (state.me != null) needs.challenges().tell()
            if (state.me == null || !state.alerts) {
                WorkManager.getInstance(applicationContext).cancelUniqueWork(NAME)
                return Result.success()
            }
            val news = community.news().take(MOST)
            news.forEach { show(applicationContext, it, state.me.name) }
            if (news.size > 1) gather(applicationContext)
        } catch (e: CommunityException) {
            // Lo que no se pudo preguntar sigue ahí para la próxima
        }
        return Result.success()
    }

    companion object {
        private const val NAME = "community"
        private const val CHANNEL = "community_news"
        /** Más de esto de golpe es ruido: lo demás se ve al entrar. */
        private const val MOST = 4
        private const val LOOK_AGAIN = 60 * 60_000L
        private var lastLook = 0L

        fun follow(context: Context) = WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            NAME, ExistingPeriodicWorkPolicy.KEEP, PeriodicWorkRequestBuilder<CommunityWorker>(3, TimeUnit.HOURS).setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED, requiresBatteryNotLow = true)).build()
        )

        /** Al abrir la app, como mucho una vez cada hora. */
        fun look(context: Context) {
            val now = SystemClock.elapsedRealtime()
            if (lastLook != 0L && now - lastLook < LOOK_AGAIN) return
            lastLook = now
            WorkManager.getInstance(context).enqueueUniqueWork("$NAME-now", ExistingWorkPolicy.KEEP, OneTimeWorkRequestBuilder<CommunityWorker>().setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED)).build())
        }

        private fun show(context: Context, news: CommunityNews, me: String) {
            val words = AppLanguage.wrap(context)
            val (title, text) = when (news.type) {
                NewsKind.Comment -> words.getString(R.string.news_comment, news.who) to news.text.orEmpty()
                NewsKind.Roar -> (if (news.many > 1) words.resources.getQuantityString(R.plurals.news_roars, news.many - 1, news.who, news.many - 1) else words.getString(R.string.news_roar, news.who)) to news.title.orEmpty()
                NewsKind.Friend -> words.getString(R.string.friends_added, news.who) to words.getString(R.string.news_friend_text)
                NewsKind.Joined -> (if (news.many > 1) words.resources.getQuantityString(R.plurals.news_joined, news.many - 1, news.who, news.many - 1) else words.getString(R.string.news_joined_one, news.who)) to news.title.orEmpty()
                NewsKind.Over -> words.getString(R.string.news_over, news.title.orEmpty()) to (if (news.who.isEmpty()) words.getString(R.string.news_over_text) else if (news.many > 1) words.getString(R.string.challenge_tied, news.who) else if (news.who == me) words.getString(R.string.challenge_won_me) else words.getString(R.string.challenge_won, news.who))
                null -> return
            }
            // Los rugidos de una misma publicación se juntan en un solo aviso
            val id = (news.kind + news.post.orEmpty() + if (news.type == NewsKind.Roar) "" else news.at).hashCode()
            post(context, id) { setContentTitle(title).setContentText(text).setStyle(Notification.BigTextStyle().bigText(text)) }
        }

        /** Varios juntos llevan también a Comunidad: si los agrupa Android por su cuenta, tocarlos abre Inicio. */
        private fun gather(context: Context) = post(context, 0) { setContentTitle(AppLanguage.wrap(context).getString(R.string.nav_community)).setGroupSummary(true).setGroupAlertBehavior(Notification.GROUP_ALERT_CHILDREN) }

        private fun post(context: Context, id: Int, say: Notification.Builder.() -> Unit) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel(CHANNEL, AppLanguage.wrap(context).getString(R.string.nav_community), NotificationManager.IMPORTANCE_DEFAULT))
            val open = Intent(Intent.ACTION_VIEW, Uri.parse(COMMUNITY_LINK), context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            manager.notify(
                NAME, id, Notification.Builder(context, CHANNEL).setSmallIcon(R.drawable.ic_stat_lion).setColor(context.getColor(R.color.notification_accent)).setCategory(Notification.CATEGORY_SOCIAL).setGroup(NAME)
                    .setContentIntent(PendingIntent.getActivity(context, id, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)).setAutoCancel(true).apply(say).build()
            )
        }
    }
}

/** Abre Comunidad: lo que lleva un aviso. */
const val COMMUNITY_LINK = "lionfitness://community/"
