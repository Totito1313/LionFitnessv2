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
        BlockPage.Muscles -> R.string.blocks_customize_muscles
    }

@get:StringRes
val Block.title: Int
    get() = when (this) {
        Block.HomeToday -> R.string.block_today
        Block.HomeYear -> R.string.block_year
        Block.HomeRecap -> R.string.block_recap
        Block.HomeStart -> R.string.block_start
        Block.HomeActions -> R.string.block_actions
        Block.HomeVolume -> R.string.report_volume
        Block.HomeWeight -> R.string.body_weight
        Block.HomeStreak -> R.string.widget_your_week
        Block.HomeRun, Block.ProgressRun -> R.string.block_streak
        Block.HomeNear, Block.ProgressNear -> R.string.widget_near
        Block.HomeTime, Block.ProgressTime -> R.string.widget_time_block
        Block.HomeRest, Block.ProgressRest -> R.string.widget_rest
        Block.HomeMonth, Block.ProgressMonth -> R.string.widget_month_block
        Block.HomeEffort, Block.ProgressEffort -> R.string.widget_effort
        Block.HomeBalance -> R.string.widget_balance
        Block.HomeRecords -> R.string.stats_records
        Block.HomeMuscles -> R.string.block_muscles
        Block.HomeChallenges, Block.ProgressChallenges -> R.string.challenges_month
        Block.HomeRoutines -> R.string.home_your_routines
        Block.HomeRecent -> R.string.home_recent
        Block.HomeActivity -> R.string.home_activity
        Block.HomeStrength, Block.ProgressStrength -> R.string.stats_strength
        Block.ProgressLifts -> R.string.block_strength
        Block.ProgressVolume -> R.string.report_volume
        Block.ProgressWorkouts -> R.string.nav_workouts_short
        Block.ProgressHeavy -> R.string.block_heavy
        Block.ProgressHighlights -> R.string.block_highlights
        Block.ProgressConsistency -> R.string.block_consistency
        Block.ProgressSummary -> R.string.block_summary
        Block.ProgressMuscles -> R.string.stats_muscles
        Block.ProgressRecords -> R.string.stats_records
        Block.BodyWeight -> R.string.body_weight
        Block.BodyGoal -> R.string.block_weight_goal
        Block.BodyChange -> R.string.block_change
        Block.BodyFat -> R.string.body_metric_fat
        Block.BodyWaist -> R.string.block_waist
        Block.BodyBmi -> R.string.body_bmi_label
        Block.BodyMuscle -> R.string.body_metric_muscle
        Block.BodyWater -> R.string.body_metric_water
        Block.BodyTape -> R.string.block_tape
        Block.BodySides -> R.string.side_title
        Block.BodyRatios -> R.string.ratios_title
        Block.BodyRest -> R.string.vitals_title
        Block.HomeHeavy -> R.string.block_heavy
        Block.HomeCoach, Block.ProgressCoach, Block.BodyCoach, Block.MusclesCoach -> R.string.coach_block
        Block.HomeSets -> R.string.block_sets
        Block.ProgressZones -> R.string.block_zones
        Block.HomeBar -> R.string.block_bar
        Block.HomeVersus, Block.ProgressVersus -> R.string.block_versus
        Block.HomeSince -> R.string.block_since
        Block.HomeProgram -> R.string.block_program
        Block.HomeHour, Block.ProgressHour -> R.string.block_hour
        Block.HomeRound, Block.ProgressRound -> R.string.block_round
        Block.HomeThen, Block.ProgressThen -> R.string.block_then
        Block.HomeRanks, Block.ProgressRanks -> R.string.block_ranks
        Block.HomeTape -> R.string.block_measures
        Block.HomeMood -> R.string.block_mood
        Block.MusclesShare -> R.string.block_share
        Block.BodyPhotos -> R.string.photos_title
        Block.BodyPerimeters -> R.string.nav_body_metrics
        Block.MusclesMap -> R.string.block_map
        Block.MusclesWeek -> R.string.muscles_week_title
        Block.MusclesRanking -> R.string.block_ranking
        Block.MusclesBalance -> R.string.block_balance
        Block.MusclesCompare -> R.string.compare_title
        Block.MusclesGoals -> R.string.muscles_goals_title
    }

val Block.icon: ImageVector
    get() = when (this) {
        Block.HomeToday -> UiIcons.Play
        Block.HomeYear -> UiIcons.Trophy
        Block.HomeRecap -> UiIcons.Calendar
        Block.HomeStart -> UiIcons.Sparkle
        Block.HomeActions -> UiIcons.Plus
        Block.HomeVolume -> UiIcons.Barbell
        Block.HomeWeight -> UiIcons.Scale
        Block.HomeStreak -> UiIcons.Calendar
        Block.HomeRun, Block.ProgressRun -> UiIcons.Flame
        Block.HomeNear, Block.ProgressNear -> UiIcons.Trophy
        Block.HomeTime, Block.ProgressTime -> UiIcons.Clock
        Block.HomeRest, Block.ProgressRest -> UiIcons.User
        Block.HomeMonth, Block.ProgressMonth -> UiIcons.Calendar
        Block.HomeEffort, Block.ProgressEffort -> UiIcons.Level
        Block.HomeBalance -> UiIcons.Target
        Block.HomeRecords -> UiIcons.Trophy
        Block.HomeMuscles -> UiIcons.Target
        Block.HomeChallenges, Block.ProgressChallenges -> UiIcons.Trophy
        Block.HomeRoutines -> UiIcons.Layers
        Block.HomeRecent -> UiIcons.History
        Block.HomeActivity -> UiIcons.Trend
        Block.HomeStrength, Block.ProgressStrength, Block.ProgressLifts -> UiIcons.Trend
        Block.ProgressVolume, Block.ProgressHeavy -> UiIcons.Weight
        Block.ProgressWorkouts -> UiIcons.Barbell
        Block.ProgressHighlights -> UiIcons.Sparkle
        Block.ProgressConsistency -> UiIcons.Flame
        Block.ProgressSummary -> UiIcons.Trend
        Block.ProgressMuscles -> UiIcons.Target
        Block.ProgressRecords -> UiIcons.Trophy
        Block.BodyWeight -> UiIcons.Scale
        Block.BodyGoal -> UiIcons.Target
        Block.BodyChange -> UiIcons.Trend
        Block.BodyFat -> UiIcons.Flame
        Block.BodyWaist -> UiIcons.Ruler
        Block.BodyBmi -> UiIcons.Ruler
        Block.BodyMuscle -> UiIcons.Barbell
        Block.BodyWater -> UiIcons.Drop
        Block.BodyTape -> UiIcons.Ruler
        Block.BodySides, Block.BodyRatios -> UiIcons.Scale
        Block.BodyRest -> UiIcons.HeartFilled
        Block.HomeHeavy -> UiIcons.Weight
        Block.HomeCoach, Block.ProgressCoach, Block.BodyCoach, Block.MusclesCoach -> UiIcons.Sparkle
        Block.HomeSets, Block.ProgressZones, Block.MusclesShare -> UiIcons.Target
        Block.BodyPhotos -> UiIcons.Camera
        Block.HomeBar -> UiIcons.Barbell
        Block.HomeVersus, Block.ProgressVersus -> UiIcons.Repeat
        Block.HomeSince -> UiIcons.User
        Block.HomeProgram -> UiIcons.Layers
        Block.HomeHour, Block.ProgressHour -> UiIcons.Clock
        Block.HomeRound, Block.ProgressRound -> UiIcons.Target
        Block.HomeThen, Block.ProgressThen -> UiIcons.Trend
        Block.HomeRanks, Block.ProgressRanks -> UiIcons.Trophy
        Block.HomeTape -> UiIcons.Ruler
        Block.HomeMood -> UiIcons.Note
        Block.BodyPerimeters -> UiIcons.Ruler
        Block.MusclesMap -> UiIcons.User
        Block.MusclesWeek -> UiIcons.Calendar
        Block.MusclesRanking -> UiIcons.Trophy
        Block.MusclesBalance -> UiIcons.Scale
        Block.MusclesCompare -> UiIcons.Repeat
        Block.MusclesGoals -> UiIcons.Target
    }

/** Sin nada que mostrar no salen en su pantalla: hay que decirlo donde se ponen y se quitan. */
val Block.waitsForData: Boolean
    get() = when (this) {
        Block.HomeYear, Block.HomeRecap, Block.HomeVolume, Block.HomeStreak, Block.HomeRecords, Block.HomeMuscles,
        Block.HomeRoutines, Block.HomeRecent, Block.HomeActivity, Block.ProgressHighlights, Block.ProgressMuscles,
        Block.ProgressCoach, Block.BodyCoach, Block.MusclesCoach,
        Block.HomeHeavy, Block.HomeSets, Block.HomeRun, Block.HomeNear, Block.HomeTime, Block.HomeRest, Block.HomeMonth, Block.HomeEffort, Block.HomeBalance, Block.ProgressZones, Block.MusclesBalance, Block.MusclesCompare,
        Block.HomeBar, Block.HomeVersus, Block.ProgressVersus, Block.HomeSince, Block.HomeProgram, Block.HomeHour, Block.ProgressHour, Block.HomeRound, Block.ProgressRound,
        Block.HomeThen, Block.ProgressThen, Block.HomeRanks, Block.ProgressRanks, Block.HomeTape, Block.HomeMood,
        Block.BodyGoal, Block.BodyChange, Block.BodySides, Block.BodyRatios -> true
        else -> false
    }
