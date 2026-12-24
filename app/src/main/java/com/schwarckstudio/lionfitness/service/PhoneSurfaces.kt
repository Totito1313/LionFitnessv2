package com.schwarckstudio.lionfitness.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.content.res.Configuration
import android.graphics.drawable.Icon
import android.os.Build
import android.util.Log
import android.util.SizeF
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.MainActivity
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.PhoneGlance
import com.schwarckstudio.lionfitness.domain.logic.glanceOf
import com.schwarckstudio.lionfitness.domain.usecase.GetPlansUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.ui.components.exercises.loadBody
import com.schwarckstudio.lionfitness.ui.components.phone.PhoneArt
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.appearance
import com.schwarckstudio.lionfitness.ui.theme.design
import com.schwarckstudio.lionfitness.ui.theme.lionColors
import com.schwarckstudio.lionfitness.util.AppLanguage
import com.schwarckstudio.lionfitness.util.weekDayName
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

/** Por dónde se entra a la app desde fuera: los widgets del teléfono y los accesos de su ícono. */
enum class Door {
    /** Empezar la rutina que toca. */
    Train,

    /** Un entreno libre. */
    Free,
    Weight,
    Routine,
    Week,
    Progress,
    Muscles;

    val action: String get() = "$PREFIX$name"

    /** Lleva a entrenar, y no a mirar o apuntar algo. */
    val trains: Boolean get() = this == Train || this == Free

    companion object {
        const val ROUTINE = "routine"
        private const val PREFIX = "com.schwarckstudio.lionfitness.door."

        fun of(action: String?): Door? = entries.find { it.action == action }
    }
}

/** Una puerta que se ha tocado, y de qué rutina. */
data class Knock(val door: Door, val routineId: String? = null)

/**
 * Lo que la app enseña fuera de ella: los widgets del teléfono y lo que sale al mantener pulsado su ícono. Con la app abierta cambia a la
 * vez que ella; cerrada, a medianoche o cuando el teléfono lo pide.
 */
@Singleton
class PhoneSurfaces @Inject constructor(
    @ApplicationContext private val context: Context, getPlans: GetPlansUseCase, getReports: GetWorkoutReportsUseCase, settings: SettingsRepository, users: UserRepository
) {
    private data class Face(val glance: PhoneGlance, val look: Appearance, val tokens: DesignTokens, val form: BodyForm, val language: String)

    // Se espera a que todo se asiente: al abrir la app los datos llegan de uno en uno, y pintar cada paso sería pintar a medias
    @OptIn(FlowPreview::class)
    private val face: Flow<Face> = combine(
        combine(getPlans(), getReports()) { plans, reports -> glanceOf(plans, reports, LocalDate.now()) }, settings.appearance, settings.design,
        combine(settings.bodyForm, users.profile) { chosen, profile -> BodyForm.of(chosen, profile.gender) }, settings.language, ::Face
    ).debounce(SETTLES).distinctUntilChanged().flowOn(Dispatchers.Default)

    suspend fun follow() = face.collectLatest(::show)

    suspend fun refresh() = show(face.first())

    private suspend fun show(face: Face) = withContext(Dispatchers.Default) {
        loadBody(face.form)
        val words = AppLanguage.wrap(context)
        fun art(dark: Boolean) = PhoneArt(words, lionColors(dark, face.look, face.tokens.colors), face.look, face.tokens, face.form)
        val light = art(dark = false)
        try {
            shortcuts(words, face.glance, light)
            widgets(words, face.glance, light, art(dark = true))
        } catch (stopped: CancellationException) {
            throw stopped
        } catch (problem: Exception) {
            // Cada marca de teléfono pone sus límites: lo de fuera puede quedarse viejo, pero la app no se cae por ello
            Log.w("PhoneSurfaces", "No se pudo actualizar lo de fuera de la app: ${problem.javaClass.simpleName}")
        }
    }

    private fun shortcuts(words: Context, glance: PhoneGlance, art: PhoneArt) {
        val manager = context.getSystemService(ShortcutManager::class.java) ?: return
        fun shortcut(id: String, short: String, long: String, icon: ImageBitmap, intent: Intent) =
            ShortcutInfo.Builder(context, id).setShortLabel(short).setLongLabel(long).setIcon(Icon.createWithAdaptiveBitmap(icon.asAndroidBitmap())).setIntent(intent)
        val all = listOfNotNull(
            glance.next?.what?.takeIf { it.name.isNotBlank() }?.let { shortcut("next", it.name, words.getString(R.string.phone_start, it.name), art.shortcut(it), intent(Door.Train, it.id)) },
            shortcut("free", words.getString(R.string.train_empty_title), words.getString(R.string.train_empty_title), art.shortcut(UiIcons.Barbell), intent(Door.Free)),
            shortcut("weight", words.getString(R.string.home_action_weight), words.getString(R.string.home_action_weight), art.shortcut(UiIcons.Scale), intent(Door.Weight))
        )
        try {
            manager.dynamicShortcuts = all.mapIndexed { rank, shortcut -> shortcut.setRank(rank).build() }
        } catch (_: IllegalStateException) {
            // El teléfono aún no se ha desbloqueado desde que se encendió: se pondrán al abrir la app
        }
    }

    private fun widgets(words: Context, glance: PhoneGlance, light: PhoneArt, dark: PhoneArt) {
        val manager = AppWidgetManager.getInstance(context) ?: return
        val next = manager.getAppWidgetIds(ComponentName(context, NextWorkoutWidget::class.java))
        next.forEach { id -> manager.put(id) { nextViews(words, glance, light, it) } }
        val others = PhonePiece.entries.associateWith { manager.getAppWidgetIds(ComponentName(context, it.widget)) }
        others.forEach { (piece, ids) -> ids.forEach { id -> manager.put(id) { pieceViews(piece, words, glance, light, dark, it) } } }
        if (next.isNotEmpty() || others.values.any { it.isNotEmpty() }) wakeAtMidnight()
    }

    private fun nextViews(words: Context, glance: PhoneGlance, art: PhoneArt, size: DpSize): RemoteViews {
        val routine = glance.next?.what
        val starts = glance.next == null || glance.next.daysAhead == 0
        val door = if (routine == null) open(Door.Free) else open(Door.Train, routine.id)
        return RemoteViews(context.packageName, R.layout.widget_next).apply {
            setImageViewBitmap(R.id.widget_picture, art.next(glance, size).asAndroidBitmap())
            val days = glance.next?.daysAhead
            val day = when (days) { null -> null; 0 -> words.getString(R.string.home_today); 1 -> words.getString(R.string.plans_tomorrow); else -> weekDayName((glance.today + days) % 7) }
            setContentDescription(R.id.widget_picture, if (routine == null) words.getString(R.string.phone_no_plan) else "$day, ${routine.name}")
            setContentDescription(R.id.widget_start, if (routine == null) words.getString(R.string.train_empty_title) else words.getString(R.string.phone_start, routine.name))
            setViewVisibility(R.id.widget_start, if (starts) View.VISIBLE else View.GONE)
            setOnClickPendingIntent(R.id.widget_picture, if (routine == null) open(Door.Free) else open(Door.Routine, routine.id))
            setOnClickPendingIntent(R.id.widget_start, door)
        }
    }

    private fun pieceViews(piece: PhonePiece, words: Context, glance: PhoneGlance, light: PhoneArt, dark: PhoneArt, size: DpSize) = RemoteViews(context.packageName, R.layout.widget_week).apply {
        fun painted(art: PhoneArt) = piece.paint(art, glance, size).asAndroidBitmap()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Con las dos, el teléfono cambia de una a otra con su tema sin avisar a la app
            setIcon(R.id.widget_picture, "setImageIcon", Icon.createWithBitmap(painted(light)), Icon.createWithBitmap(painted(dark)))
        } else {
            val isDark = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
            setImageViewBitmap(R.id.widget_picture, painted(if (isDark) dark else light))
        }
        setContentDescription(R.id.widget_picture, light.said(piece, glance))
        setOnClickPendingIntent(R.id.widget_picture, open(piece.door))
    }

    /** Desde Android 12 el teléfono dice en qué tamaños puede enseñarlo y se queda con uno por cada uno; antes, solo el de ahora. */
    private fun AppWidgetManager.put(id: Int, views: (DpSize) -> RemoteViews) {
        val options = getAppWidgetOptions(id)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            @Suppress("DEPRECATION")
            val sizes = options.getParcelableArrayList<SizeF>(AppWidgetManager.OPTION_APPWIDGET_SIZES).orEmpty().distinct().take(MOST_SIZES)
            try {
                if (sizes.isNotEmpty()) return updateAppWidget(id, RemoteViews(sizes.associateWith { views(DpSize(it.width.dp, it.height.dp)) }))
            } catch (_: IllegalArgumentException) {
                // Todas las imágenes juntas pesan más de lo que admite: con la de ahora basta
            }
        }
        val width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH).takeIf { it > 0 } ?: 320
        val height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT).takeIf { it > 0 } ?: 160
        updateAppWidget(id, views(DpSize(width.dp, height.dp)))
    }

    private fun intent(door: Door, routineId: String? = null) =
        Intent(context, MainActivity::class.java).setAction(door.action).apply { if (routineId != null) putExtra(Door.ROUTINE, routineId) }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)

    private fun open(door: Door, routineId: String? = null): PendingIntent =
        PendingIntent.getActivity(context, FIRST_DOOR + door.ordinal, intent(door, routineId), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun wakeAtMidnight() {
        val alarm = PendingIntent.getBroadcast(context, 0, Intent(context, NextWorkoutWidget::class.java).setAction(PhoneWidget.ACTION_NEW_DAY), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val at = LocalDate.now().plusDays(1).atTime(0, 1).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        // Sin despertar al teléfono: si está apagado, basta con que esté al día cuando se encienda
        context.getSystemService(AlarmManager::class.java).set(AlarmManager.RTC, at, alarm)
    }

    companion object {
        private const val SETTLES = 600L
        private const val MOST_SIZES = 4
        private const val FIRST_DOOR = 40

        /** Si el teléfono deja poner un widget desde la app. */
        fun canPlace(context: Context): Boolean = AppWidgetManager.getInstance(context)?.isRequestPinAppWidgetSupported == true

        /** El teléfono pregunta dónde ponerlo. */
        fun place(context: Context, widget: Class<out PhoneWidget>): Boolean = AppWidgetManager.getInstance(context).requestPinAppWidget(ComponentName(context, widget), null, null)
    }
}
