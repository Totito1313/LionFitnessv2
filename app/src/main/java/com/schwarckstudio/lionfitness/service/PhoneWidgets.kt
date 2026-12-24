package com.schwarckstudio.lionfitness.service

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Un widget de la pantalla de inicio del teléfono. Lo que enseña lo pinta [PhoneSurfaces]; aquí solo se le avisa de que hace falta. */
abstract class PhoneWidget : AppWidgetProvider() {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Needs {
        fun surfaces(): PhoneSurfaces
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEW_DAY) refresh(context)
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = refresh(context)

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) = refresh(context)

    private fun refresh(context: Context) {
        val surfaces = EntryPointAccessors.fromApplication(context.applicationContext, Needs::class.java).surfaces()
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                surfaces.refresh()
            } finally {
                pending?.finish()
            }
        }
    }

    companion object {
        /** Pasó la medianoche: «mañana» ya es «hoy». */
        const val ACTION_NEW_DAY = "com.schwarckstudio.lionfitness.NEW_DAY"
    }
}

/** «Lo que toca». El teléfono guarda el nombre de la clase de cada widget puesto: no se cambia. */
class NextWorkoutWidget : PhoneWidget()

/** «Tu semana». El nombre tampoco se cambia. */
class TrainingWeekWidget : PhoneWidget()
