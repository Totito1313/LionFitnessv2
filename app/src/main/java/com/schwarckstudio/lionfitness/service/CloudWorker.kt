package com.schwarckstudio.lionfitness.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.schwarckstudio.lionfitness.data.repository.CloudOutcome
import com.schwarckstudio.lionfitness.data.repository.CloudRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/** Una vuelta de la nube en segundo plano. Lo que falla por la red o por el servidor se vuelve a intentar, cada vez más espaciado. */
class CloudWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Needs {
        fun cloud(): CloudRepository
    }

    override suspend fun doWork(): Result = when (EntryPointAccessors.fromApplication<Needs>(applicationContext).cloud().sync()) {
        CloudOutcome.Offline, CloudOutcome.Failed -> if (runAttemptCount < MOST_TRIES) Result.retry() else Result.failure()
        else -> Result.success()
    }

    private companion object {
        const val MOST_TRIES = 6
    }
}
