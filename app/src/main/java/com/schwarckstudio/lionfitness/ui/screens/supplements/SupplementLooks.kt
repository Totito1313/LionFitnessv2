package com.schwarckstudio.lionfitness.ui.screens.supplements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.model.Approval
import com.schwarckstudio.lionfitness.domain.model.Doping
import com.schwarckstudio.lionfitness.domain.model.DoseUnit
import com.schwarckstudio.lionfitness.domain.model.Evidence
import com.schwarckstudio.lionfitness.domain.model.SubstanceGroup
import com.schwarckstudio.lionfitness.service.amountText
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Cada apartado del catálogo, con su color de las rutinas y su ícono. */
internal val SubstanceGroup.icon: ImageVector
    get() = when (this) {
        SubstanceGroup.Protein -> UiIcons.Shaker
        SubstanceGroup.Performance -> UiIcons.Bolt
        SubstanceGroup.Energy -> UiIcons.Flame
        SubstanceGroup.Health -> UiIcons.Heart
        SubstanceGroup.Plants -> UiIcons.Leaf
        SubstanceGroup.Fat -> UiIcons.Scale
        SubstanceGroup.WeightLoss -> UiIcons.Scale
        SubstanceGroup.Peptides, SubstanceGroup.Hormones, SubstanceGroup.Sarms, SubstanceGroup.Steroids, SubstanceGroup.Others -> UiIcons.Capsule
    }

internal val SubstanceGroup.color: Color
    @Composable get() = LionTheme.colors.let {
        when (this) {
            SubstanceGroup.Protein -> it.RoutinePush
            SubstanceGroup.Performance -> it.RoutinePull
            SubstanceGroup.Energy -> it.RoutineLegs
            SubstanceGroup.Health -> it.RoutineFull
            SubstanceGroup.Plants -> it.RoutineCore
            SubstanceGroup.Fat -> it.RoutineOchre
            else -> it.RoutineGraphite
        }
    }

internal val SubstanceGroup.label: Int
    get() = when (this) {
        SubstanceGroup.Protein -> R.string.supp_group_protein
        SubstanceGroup.Performance -> R.string.supp_group_performance
        SubstanceGroup.Energy -> R.string.supp_group_energy
        SubstanceGroup.Health -> R.string.supp_group_health
        SubstanceGroup.Plants -> R.string.supp_group_plants
        SubstanceGroup.Fat -> R.string.supp_group_fat
        SubstanceGroup.Peptides -> R.string.supp_group_peptides
        SubstanceGroup.WeightLoss -> R.string.supp_group_weight_loss
        SubstanceGroup.Hormones -> R.string.supp_group_hormones
        SubstanceGroup.Sarms -> R.string.supp_group_sarms
        SubstanceGroup.Steroids -> R.string.supp_group_steroids
        SubstanceGroup.Others -> R.string.supp_group_others
    }

internal val Evidence.label: Int
    get() = when (this) {
        Evidence.Strong -> R.string.supp_evidence_strong
        Evidence.Fair -> R.string.supp_evidence_fair
        Evidence.Weak -> R.string.supp_evidence_weak
        Evidence.None -> R.string.supp_evidence_none
    }

internal val Approval.label: Int
    get() = when (this) {
        Approval.Medicine -> R.string.supp_approval_medicine
        Approval.Trials -> R.string.supp_approval_trials
        Approval.Animals -> R.string.supp_approval_animals
    }

internal val Doping.label: Int
    get() = when (this) {
        Doping.Allowed -> R.string.supp_doping_allowed
        Doping.MayBeTainted -> R.string.supp_doping_tainted
        Doping.Banned -> R.string.supp_doping_banned
        Doping.Ask -> R.string.supp_doping_ask
    }

@Composable
internal fun GroupCircle(group: SubstanceGroup?) = IconCircle(
    group?.icon ?: UiIcons.Capsule, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = group?.color ?: LionTheme.colors.RoutineOther
)

/** Cuánto respaldo tiene, en cuatro barras. El texto lo dice también: el color solo acompaña. */
@Composable
internal fun EvidenceMeter(evidence: Evidence, modifier: Modifier = Modifier, hasText: Boolean = true) {
    val colors = LionTheme.colors
    val color = when (evidence) {
        Evidence.Strong -> colors.PositiveText
        Evidence.Fair -> colors.InfoText
        Evidence.Weak -> colors.WarningText
        Evidence.None -> colors.NegativeText
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x2), verticalAlignment = Alignment.Bottom) {
            repeat(Evidence.entries.size) { at ->
                Box(Modifier.width(LionSpace.x6).height(LionSpace.x6 + LionSpace.x4 * at).clip(LionShapes.Pill).background(if (at < evidence.level) color else colors.Track))
            }
        }
        if (hasText) Text(stringResource(evidence.label), style = LionType.control, color = color, maxLines = 1)
    }
}

@Composable
internal fun amountText(amount: Double, unit: DoseUnit): String = amountText(LocalContext.current, amount, unit)

@Composable
internal fun unitText(unit: DoseUnit): String = when (unit) {
    DoseUnit.Pill -> stringResource(R.string.supp_unit_pill)
    DoseUnit.Scoop -> stringResource(R.string.supp_unit_scoop)
    DoseUnit.International -> stringResource(R.string.supp_unit_iu)
    DoseUnit.Gram, DoseUnit.Milligram, DoseUnit.Microgram, DoseUnit.Milliliter -> unit.key
}
