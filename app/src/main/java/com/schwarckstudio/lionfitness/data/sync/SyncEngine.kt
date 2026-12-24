package com.schwarckstudio.lionfitness.data.sync

import androidx.room.withTransaction
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.entity.SyncStateEntity
import com.schwarckstudio.lionfitness.domain.logic.canJoin
import com.schwarckstudio.lionfitness.domain.logic.inBatches
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Una página de lo que ha cambiado en la nube desde [until] atrás. */
class CloudPage(val docs: List<SyncDoc>, val until: Long, val more: Boolean)

/** Lo que contesta la nube al subir: por dónde iba antes de esto y por dónde va ahora. */
class CloudReceipt(val before: Long, val until: Long)

/** La nube, vista desde el teléfono. Cada cosa guardada lleva un número que solo sube. */
interface CloudStore {
    suspend fun pull(after: Long): CloudPage
    suspend fun push(docs: List<SyncDoc>): CloudReceipt
}

sealed interface SyncResult {
    data class Done(val received: Int, val sent: Int) : SyncResult

    /** En el teléfono hay lo de otra cuenta. No se junta sin que la persona lo decida. */
    data object BelongsToAnother : SyncResult
}

/**
 * Pone de acuerdo el teléfono y la nube: primero baja, luego sube. La pantalla no lo espera nunca, porque lo que enseña sale siempre de la
 * base de datos. Si se corta a medias, la próxima vez sigue por donde iba: lo subido se tacha solo cuando la nube lo confirma.
 */
class SyncEngine(private val db: LionDatabase, private val docs: SyncDocs, private val cloud: CloudStore) {
    private val lock = Mutex()

    suspend fun sync(account: String): SyncResult = lock.withLock {
        val state = db.syncDao()
        if (!canJoin(state.getState(OWNER), account)) return SyncResult.BelongsToAnother
        state.setState(SyncStateEntity(OWNER, account))
        var received = receive(account)
        var sent = 0
        while (true) {
            val changes = state.getChanges(BATCH_ITEMS)
            if (changes.isEmpty()) break
            val waiting = changes.map { change -> change to SyncKind.of(change.kind)?.let { docs.read(it, change.itemId, change.changedAt, account) } }
            inBatches(waiting, BATCH_ITEMS, BATCH_LETTERS) { it.second?.data?.toString()?.length ?: 0 }.forEach { batch ->
                val receipt = cloud.push(batch.mapNotNull { it.second })
                state.forget(batch.map { it.first.seq })
                sent += batch.size
                // Si nadie más escribió entre medias, lo de esta tanda ya está aquí: no hace falta volver a bajarlo
                if (receipt.before == cursor()) state.setState(SyncStateEntity(CURSOR, receipt.until.toString())) else received += receive(account)
            }
        }
        SyncResult.Done(received, sent)
    }

    /** Lo que hay deja de ser de una cuenta: se subirá entero a la siguiente con la que se entre. */
    suspend fun release() = lock.withLock {
        db.withTransaction {
            db.syncDao().clearState(OWNER)
            db.syncDao().clearState(CURSOR)
            ChangeTracking.noteEverything(db.openHelper.writableDatabase)
        }
    }

    private suspend fun cursor() = db.syncDao().getState(CURSOR)?.toLong() ?: 0

    private suspend fun receive(account: String): Int {
        val pages = mutableListOf<SyncDoc>()
        var until = cursor()
        do {
            val page = cloud.pull(until)
            pages += page.docs
            until = page.until
        } while (page.more)
        // Todo junto: una semana puede llegar en una página y sus rutinas en la siguiente
        val taken = if (pages.isEmpty()) 0 else docs.apply(pages, account)
        db.syncDao().setState(SyncStateEntity(CURSOR, until.toString()))
        return taken
    }

    private companion object {
        const val OWNER = "owner"
        const val CURSOR = "cursor"
        const val BATCH_ITEMS = 100
        const val BATCH_LETTERS = 500_000
    }
}
