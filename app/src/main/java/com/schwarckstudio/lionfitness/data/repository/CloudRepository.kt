package com.schwarckstudio.lionfitness.data.repository

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.sync.DocFromNewerApp
import com.schwarckstudio.lionfitness.data.sync.SyncEngine
import com.schwarckstudio.lionfitness.data.sync.SyncResult
import com.schwarckstudio.lionfitness.domain.logic.CloudPlan
import com.schwarckstudio.lionfitness.service.CloudWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import java.time.Instant
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Cómo acabó la última vez. */
enum class CloudOutcome { Done, NoPlan, Offline, AppIsOld, OtherPerson, Failed }

/** Lo que se cuenta de la nube a la persona. */
data class CloudStatus(val hasAccount: Boolean = false, val plan: CloudPlan? = null, val pending: Int = 0, val lastSync: Long? = null, val isWorking: Boolean = false, val outcome: CloudOutcome? = null) {
    val isActive: Boolean get() = hasAccount && plan?.isActive(System.currentTimeMillis()) == true
}

/**
 * La copia en la nube: quién la tiene, cuándo se hace y cómo va. Nada de lo que se ve en la app depende de esto: si falla, se queda para la próxima vez.
 */
@Singleton
class CloudRepository @Inject constructor(
    @param:ApplicationContext private val context: Context, private val engine: SyncEngine, private val postgrest: Postgrest, private val auth: Auth, private val accounts: AuthRepository, private val settings: SettingsRepository, private val db: LionDatabase
) {
    private val running = MutableStateFlow(false)
    private val last = MutableStateFlow<CloudOutcome?>(null)
    val outcome: StateFlow<CloudOutcome?> = last.asStateFlow()

    val status: Flow<CloudStatus> = combine(accounts.currentUser, settings.cloudPlan, db.syncDao().countChanges(), settings.lastSync, combine(running, last, ::Pair)) { user, plan, pending, at, (isWorking, outcome) ->
        CloudStatus(user != null, plan, pending, at, isWorking, outcome)
    }.distinctUntilChanged()

    /** Mientras la app esté abierta, sube lo que se vaya haciendo, un rato después de dejar de tocarlo. */
    @OptIn(FlowPreview::class)
    suspend fun follow() {
        // Al abrir se mira también si otro teléfono hizo algo
        if (accounts.currentUser.first() != null) request(delaySeconds = 2)
        combine(accounts.currentUser, db.syncDao().countChanges()) { user, pending -> user != null && pending > 0 }.debounce(QUIET_MILLIS).collect { if (it) request() }
    }

    /** Lo deja en manos de Android: espera a que haya red y sigue aunque se cierre la app. */
    fun request(delaySeconds: Long = 0) {
        WorkManager.getInstance(context).enqueueUniqueWork(
            "cloud", ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<CloudWorker>().setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setInitialDelay(delaySeconds, TimeUnit.SECONDS).setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES).build()
        )
    }

    /** Una vuelta entera: qué plan tiene, bajar y subir. */
    suspend fun sync(): CloudOutcome {
        auth.awaitInitialization()
        val account = auth.currentUserOrNull()?.id ?: return if (auth.isSignedOut) CloudOutcome.NoPlan.also { last.value = null } else CloudOutcome.Offline.also { last.value = it }
        running.value = true
        val outcome = try {
            val plan = postgrest.from("entitlements").select().decodeSingleOrNull<Entitlement>()?.toPlan()
            settings.setCloudPlan(plan)
            // Sin la nube activa se puede bajar lo que hubiera, pero no subir: la app lo dice y no insiste
            if (plan?.isActive(System.currentTimeMillis()) != true) CloudOutcome.NoPlan
            else when (engine.sync(account)) {
                is SyncResult.Done -> CloudOutcome.Done.also { settings.setLastSync(System.currentTimeMillis()) }
                SyncResult.BelongsToAnother -> CloudOutcome.OtherPerson
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: DocFromNewerApp) {
            CloudOutcome.AppIsOld
        } catch (e: io.github.jan.supabase.exceptions.HttpRequestException) {
            CloudOutcome.Offline
        } catch (e: Exception) {
            // Sin el mensaje: puede llevar datos de la persona
            Log.w("Cloud", "No se pudo sincronizar: ${e.javaClass.simpleName}")
            CloudOutcome.Failed
        } finally {
            running.value = false
        }
        last.value = outcome
        return outcome
    }

    /** Lo del teléfono pasa a ser de la cuenta de ahora, y se sube entero. Es lo que se hace cuando la persona dice que lo suyo es esto. */
    suspend fun adoptPhone() {
        db.withTransaction { engine.release() }
        request()
    }

    /** Borra la cuenta y todo lo que hay en el servidor. Lo del teléfono se queda. */
    suspend fun deleteAccount() {
        postgrest.rpc("delete_account")
        engine.release()
        settings.setCloudPlan(null)
        accounts.signOut()
    }

    @Serializable
    private data class Entitlement(val product: String, val status: String, @SerialName("expires_at") val expiresAt: String? = null) {
        fun toPlan() = CloudPlan(product, status, expiresAt?.let { Instant.parse(it.replace("+00:00", "Z")).toEpochMilli() })
    }

    private companion object {
        /** Lo que se espera sin cambios antes de subir: guardar un entreno escribe varias veces seguidas. */
        const val QUIET_MILLIS = 8_000L
    }
}
