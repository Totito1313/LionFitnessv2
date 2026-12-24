package com.schwarckstudio.lionfitness.service

import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.provider.Settings
import com.schwarckstudio.lionfitness.domain.logic.LiveDoor
import com.schwarckstudio.lionfitness.domain.logic.liveDoor

/** Lo que este teléfono pide ahora para sacarla arriba. Se pregunta cada vez: se cambia desde sus ajustes, con la app abierta. */
internal fun Context.liveDoor(): LiveDoor {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.BAKLAVA) return LiveDoor.Open
    return liveDoor(
        // No está documentado: si no existe, no es un Samsung o ya no se llama así, y manda el permiso de Android
        forAllApps = runCatching { Settings.Secure.getInt(contentResolver, "enable_notification_nowbar_test") }.getOrNull(),
        hasDeveloperOptions = Settings.Global.getInt(contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1,
        canPromote = getSystemService(NotificationManager::class.java).canPostPromotedNotifications()
    )
}
