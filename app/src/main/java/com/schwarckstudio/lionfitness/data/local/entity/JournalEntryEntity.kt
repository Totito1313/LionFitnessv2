package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.PainArea

/**
 * Lo que la persona apunta de cómo le fue: de un entrenamiento, de un ejercicio dentro de él, de un músculo o de un día
 * cualquiera. Todo lo que se puede contar va en número, para compararlo con lo que se levantó.
 */
@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey val id: String,
    /** Días desde 1970, como las medidas. */
    val day: Long,
    val updatedAt: Long,
    val sessionId: String? = null,
    val exerciseId: String? = null,
    /** El músculo del que se habla al decir cómo se ve. */
    val muscle: Muscle? = null,
    /** Del 1 al 5. */
    val feeling: Int? = null,
    /** Del 1 al 5. */
    val energy: Int? = null,
    /** Del 0, ninguna, al 4, tuve que parar. */
    val pain: Int? = null,
    val painArea: PainArea? = null,
    /** Cómo se ve, del 1 al 5. */
    val look: Int? = null,
    val note: String? = null
)
