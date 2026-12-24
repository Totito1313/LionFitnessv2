package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Lo que ha cambiado en el teléfono y la nube aún no sabe. Lo apunta la propia base de datos (ver `ChangeTracking`): ninguna pantalla
 * tiene que acordarse. No dice qué cambió ni si se borró: eso se mira al subirlo, con lo que haya entonces.
 */
@Entity(tableName = "sync_changes", indices = [Index(value = ["kind", "itemId"], unique = true)])
data class SyncChangeEntity(
    /** Cambia cada vez que se vuelve a tocar lo mismo: así, lo que se edita mientras se sube sigue pendiente. */
    @PrimaryKey(autoGenerate = true) val seq: Long = 0,
    val kind: String,
    val itemId: String,
    val changedAt: Long
)

/** Cómo va la sincronización de este teléfono: hasta dónde ha leído y de quién es lo que hay. */
@Entity(tableName = "sync_state")
data class SyncStateEntity(@PrimaryKey val name: String, val value: String)
