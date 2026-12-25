package com.schwarckstudio.lionfitness

import android.app.Application
import com.schwarckstudio.lionfitness.data.FaultStore
import com.schwarckstudio.lionfitness.util.Units
import dagger.hilt.android.HiltAndroidApp

/**
 * LionFitness Application
 * Entry point for Hilt dependency injection
 */
@HiltAndroidApp
class LionFitnessApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FaultStore.watch(this)
        Units.load(this)
    }
}
