package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.Exercise

/**
 * Los ejercicios de toda la vida, por su id del catálogo incluido: los que cualquiera sabe hacer o encuentra quien se los enseñe. Son
 * los primeros que se proponen a quien no ha probado otros; del resto, solo cuando la persona ya los hace o lo pide. Los que dan
 * rango lo son todos.
 */
val Staples: Set<String> = Ranks.standards.keys + setOf(
    "lf_cable_crossover", "lf_butterfly", "lf_dumbbell_flyes", "lf_leverage_chest_press", "lf_smith_machine_bench_press", "lf_pushups", "lf_incline_push_up",
    "lf_face_pull", "lf_reverse_machine_flyes", "lf_reverse_flyes", "lf_cable_seated_lateral_raise", "lf_machine_shoulder_military_press", "lf_arnold_dumbbell_press", "lf_two_arm_kettlebell_military_press", "lf_shoulder_press_with_bands", "lf_lateral_raise_with_bands", "lf_band_pull_apart",
    "lf_t_bar_row_with_handle", "lf_lying_t_bar_row", "lf_leverage_iso_row", "lf_inverted_row", "lf_bent_over_two_dumbbell_row", "lf_dumbbell_incline_row", "lf_one_arm_kettlebell_row", "lf_v_bar_pulldown", "lf_straight_arm_pulldown", "lf_band_assisted_pull_up", "lf_dumbbell_shrug",
    "lf_preacher_curl", "lf_machine_preacher_curls", "lf_incline_dumbbell_curl", "lf_standing_biceps_cable_curl", "lf_cable_rope_overhead_triceps_extension", "lf_standing_dumbbell_triceps_extension", "lf_lying_dumbbell_tricep_extension", "lf_bench_dips", "lf_push_ups_close_triceps_position", "lf_palms_up_barbell_wrist_curl_over_a_bench",
    "lf_goblet_squat", "lf_dumbbell_squat", "lf_bodyweight_squat", "lf_hack_squat", "lf_smith_machine_squat", "lf_dumbbell_lunges", "lf_barbell_lunge", "lf_bodyweight_walking_lunge", "lf_split_squat_with_dumbbells", "lf_dumbbell_step_ups", "lf_front_squats_with_two_kettlebells",
    "lf_stiff_legged_dumbbell_deadlift", "lf_ball_leg_curl", "lf_seated_band_hamstring_curl", "lf_trap_bar_deadlift", "lf_barbell_glute_bridge", "lf_butt_lift_bridge", "lf_single_leg_glute_bridge", "lf_one_legged_cable_kickback", "lf_one_arm_kettlebell_swings", "lf_hip_extension_with_bands", "lf_thigh_abductor", "lf_thigh_adductor",
    "lf_hyperextensions_back_extensions", "lf_standing_dumbbell_calf_raise", "lf_calf_press_on_the_leg_press_machine",
    "lf_crunches", "lf_cable_crunch", "lf_hanging_leg_raise", "lf_reverse_crunch", "lf_plank", "lf_ab_roller", "lf_dead_bug", "lf_side_bridge", "lf_russian_twist", "lf_pallof_press"
)

val Exercise.isStaple: Boolean get() = id in Staples
