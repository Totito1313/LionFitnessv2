package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

@get:StringRes
val BlockPage.customizeTitle: Int
    get() = when (this) {
        BlockPage.Home -> R.string.blocks_customize_home
        BlockPage.Progress -> R.string.blocks_customize_progress
        BlockPage.Body -> R.string.blocks_customize_body
    }

@get:StringRes
val Block.title: Int
    get() = when (this) {
        Block.HomeToday -> R.string.block_today
        Block.HomeStart -> R.string.block_start
        Block.HomeActions -> R.string.block_actions
        Block.HomeVolume -> R.string.report_volume
        Block.HomeWeight -> R.string.body_weight
        Block.HomeStreak -> R.string.block_streak
        Block.HomeRecords -> R.string.stats_records
        Block.HomeMuscles -> R.string.block_muscles
        Block.HomeWeek -> R.string.block_week
        Block.HomeRoutines -> R.string.home_your_routines
        Block.HomeRecent -> R.string.home_recent
        Block.HomeActivity -> R.string.home_activity
        Block.ProgressSummary -> R.string.block_summary
        Block.ProgressMuscles -> R.string.stats_muscles
        Block.ProgressRecords -> R.string.stats_records
        Block.BodyWeight -> R.string.body_weight
        Block.BodyFat -> R.string.body_metric_fat
        Block.BodyMuscle -> R.string.body_metric_muscle
        Block.BodyWater -> R.string.body_metric_water
        Block.BodyBmi -> R.string.body_bmi_label
        Block.BodyPerimeters -> R.string.nav_body_metrics
    }

val Block.icon: ImageVector
    get() = when (this) {
        Block.HomeToday -> UiIcons.Play
        Block.HomeStart -> UiIcons.Sparkle
        Block.HomeActions -> UiIcons.Plus
        Block.HomeVolume -> UiIcons.Barbell
        Block.HomeWeight -> UiIcons.Scale
        Block.HomeStreak -> UiIcons.Flame
        Block.HomeRecords -> UiIcons.Trophy
        Block.HomeMuscles -> UiIcons.Target
        Block.HomeWeek -> UiIcons.Calendar
        Block.HomeRoutines -> UiIcons.Layers
        Block.HomeRecent -> UiIcons.History
        Block.HomeActivity -> UiIcons.Trend
        Block.ProgressSummary -> UiIcons.Trend
        Block.ProgressMuscles -> UiIcons.Target
        Block.ProgressRecords -> UiIcons.Trophy
        Block.BodyWeight -> UiIcons.Scale
        Block.BodyFat -> UiIcons.Flame
        Block.BodyMuscle -> UiIcons.Barbell
        Block.BodyWater -> UiIcons.Drop
        Block.BodyBmi -> UiIcons.Ruler
        Block.BodyPerimeters -> UiIcons.Ruler
    }

/** Sin nada que mostrar no salen en su pantalla: hay que decirlo donde se ponen y se quitan. */
val Block.waitsForData: Boolean
    get() = when (this) {
        Block.HomeVolume, Block.HomeStreak, Block.HomeRecords, Block.HomeMuscles,
        Block.HomeRoutines, Block.HomeRecent, Block.HomeActivity, Block.ProgressMuscles -> true
        else -> false
    }
