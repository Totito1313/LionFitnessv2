package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.screens.training.components.color
import com.schwarckstudio.lionfitness.ui.screens.training.components.effortText
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.setText

/** Una serie planificada: a qué se apunta. Qué cifras cuentan depende de en qué se mida el ejercicio. */
data class PlannedSet(
    val number: Int,
    val type: SetType = SetType.NORMAL,
    val weight: Double? = null,
    val repsMin: Int? = null,
    /** Con un máximo mayor que el mínimo es un rango ("8-12"); sin él, un número fijo. */
    val repsMax: Int? = null,
    val rpe: Float? = null,
    /** El tiempo a aguantar o, si es de distancia, en el que hacerla. */
    val durationSeconds: Int? = null,
    /** En metros. */
    val distance: Double? = null,
    // No se edita aquí, pero no se puede perder al guardar
    val restSeconds: Int? = null,
    /** El peso como parte del máximo de entrenamiento. 0: se va a decir así, pero aún no se ha escrito cuánto. */
    val percent: Int? = null
) {
    val repsType: RepsTargetType get() = if (repsRange != null) RepsTargetType.RANGE else RepsTargetType.FIXED
    private val repsRange: Int? get() = repsMax?.takeIf { it > (repsMin ?: 0) }
    val repsText: String? get() = when {
        repsMin == null || repsMin == 0 -> repsRange?.toString()
        repsRange != null -> "$repsMin-$repsRange"
        else -> repsMin.toString()
    }

    /** De menos a más: «50 a 12» es que se escribieron al revés. */
    val ordered: PlannedSet get() = if (repsMin != null && repsMax != null && repsMax in 1 until repsMin) copy(repsMin = repsMax, repsMax = repsMin) else this
}

/** Lo que se planificó en una serie, para enseñarlo o editarlo. */
internal fun RoutineSetEntity.toPlannedSet(number: Int) = PlannedSet(
    number = number,
    type = type,
    weight = targetWeight?.takeIf { it > 0 },
    percent = percent,
    repsMin = repsMin.takeIf { it > 0 },
    repsMax = repsMax,
    rpe = targetRpe,
    durationSeconds = timeDuration,
    distance = distance
)

@Composable
internal fun ReadOnlySets(sets: List<PlannedSet>) {
    sets.forEach { set ->
        Row(Modifier.fillMaxWidth().heightIn(min = 38.dp), verticalAlignment = Alignment.CenterVertically) {
            SetNumber(set, Modifier.width(52.dp))
            Spacer(Modifier.width(LionSpace.x12))
            Text(
                text = setText(appLocale, set.weight, set.repsText, set.durationSeconds, set.distance).ifEmpty { "—" },
                style = LionType.number,
                color = LionTheme.colors.TextPrimary,
                modifier = Modifier.weight(1f)
            )
            if (set.type != SetType.NORMAL) LionTag(set.type.toDisplayName(), color = set.type.color())
            if (set.rpe != null) {
                Text(
                    effortText(set.rpe),
                    style = LionType.caption,
                    color = LionTheme.colors.TextSecondary,
                    modifier = Modifier.padding(start = LionSpace.x8)
                )
            }
            Spacer(Modifier.width(LionSpace.x4))
        }
    }
}

@Composable
internal fun SetNumber(set: PlannedSet, modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(Modifier.size(LionSize.Dot).background(set.type.color().copy(alpha = LionVeil.Soft), CircleShape), contentAlignment = Alignment.Center) {
            Text(
                text = set.number.toString(),
                style = LionType.caption.copy(fontWeight = FontWeight.SemiBold),
                color = set.type.color()
            )
        }
    }
}
