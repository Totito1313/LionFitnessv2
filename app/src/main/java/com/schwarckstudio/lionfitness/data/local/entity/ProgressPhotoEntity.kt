package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.PhotoPose

/** Una foto de progreso. El archivo está en la carpeta privada de la app: ni la galería ni ningún servidor la ven. */
@Entity(tableName = "progress_photos")
data class ProgressPhotoEntity(
    @PrimaryKey val id: String,
    /** Días desde 1970, como las medidas. */
    val day: Long,
    val pose: PhotoPose,
    /** El músculo que se quiso enseñar, si la foto es de uno. */
    val muscle: Muscle? = null,
    val fileName: String,
    val note: String? = null
)
