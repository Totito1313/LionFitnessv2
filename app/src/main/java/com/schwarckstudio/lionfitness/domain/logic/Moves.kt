package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.Exercise

/**
 * Los movimientos con los que se arma un día, cada uno con sus ejercicios de mejor a peor. Se elige el primero que se pueda hacer: con lo que
 * se tiene, con lo que se sabe y sin cargar lo que se cuida. Son ids del catálogo incluido, sin el `lf_`. [easy]: los que van delante para quien empieza.
 */
enum class Move(best: String, easy: String = "") {
    PressFlat("barbell_bench_press_medium_grip dumbbell_bench_press leverage_chest_press smith_machine_bench_press cable_chest_press floor_press pushups suspended_push_up incline_push_up", "leverage_chest_press dumbbell_bench_press incline_push_up"),
    PressIncline("incline_dumbbell_press barbell_incline_bench_press_medium_grip leverage_incline_chest_press smith_machine_incline_bench_press incline_cable_chest_press push_up_wide decline_push_up", "leverage_incline_chest_press incline_dumbbell_press"),
    PressUp("dumbbell_shoulder_press standing_military_press seated_barbell_military_press machine_shoulder_military_press two_arm_kettlebell_military_press shoulder_press_with_bands landmine_180s decline_push_up", "machine_shoulder_military_press dumbbell_shoulder_press"),
    PressUpBar("standing_military_press seated_barbell_military_press dumbbell_shoulder_press machine_shoulder_military_press two_arm_kettlebell_military_press shoulder_press_with_bands decline_push_up", "dumbbell_shoulder_press machine_shoulder_military_press"),
    ChestFly("butterfly cable_crossover dumbbell_flyes flat_bench_cable_flyes push_up_wide"),
    SideDelt("side_lateral_raise cable_seated_lateral_raise one_arm_side_laterals lateral_raise_with_bands"),
    RearDelt("face_pull reverse_machine_flyes reverse_flyes cable_rear_delt_fly band_pull_apart scapular_pull_up"),
    Triceps("triceps_pushdown_rope_attachment triceps_pushdown standing_dumbbell_triceps_extension machine_triceps_extension push_ups_close_triceps_position bench_dips"),
    TricepsLong("cable_rope_overhead_triceps_extension standing_dumbbell_triceps_extension lying_dumbbell_tricep_extension triceps_pushdown_v_bar_attachment tricep_dumbbell_kickback bench_dips push_ups_close_triceps_position"),
    PullDown("wide_grip_lat_pulldown pullups one_arm_lat_pulldown band_assisted_pull_up suspended_row inverted_row", "wide_grip_lat_pulldown band_assisted_pull_up inverted_row"),
    PullDownClose("close_grip_front_lat_pulldown v_bar_pulldown chin_up v_bar_pullup underhand_cable_pulldowns rope_straight_arm_pulldown band_assisted_pull_up straight_arm_dumbbell_pullover inverted_row", "close_grip_front_lat_pulldown v_bar_pulldown inverted_row"),
    Row("bent_over_barbell_row seated_cable_rows one_arm_dumbbell_row leverage_iso_row one_arm_kettlebell_row suspended_row inverted_row", "seated_cable_rows leverage_iso_row one_arm_dumbbell_row"),
    RowSupported("lying_t_bar_row dumbbell_incline_row seated_cable_rows leverage_iso_row one_arm_dumbbell_row two_arm_kettlebell_row suspended_row inverted_row_with_straps inverted_row", "leverage_iso_row dumbbell_incline_row"),
    Biceps("dumbbell_alternate_bicep_curl ez_bar_curl standing_biceps_cable_curl machine_bicep_curl dumbbell_bicep_curl"),
    BicepsAlt("incline_dumbbell_curl hammer_curls cable_hammer_curls_rope_attachment machine_preacher_curls ez_bar_curl"),
    Squat("barbell_squat hack_squat leg_press goblet_squat dumbbell_squat smith_machine_squat front_squats_with_two_kettlebells bodyweight_squat", "goblet_squat leg_press dumbbell_squat"),
    SquatEasy("leg_press hack_squat smith_machine_squat goblet_squat dumbbell_squat box_squat bodyweight_squat"),
    Quads("leg_extensions split_squat_with_dumbbells single_leg_leg_extension suspended_split_squat bodyweight_walking_lunge"),
    Lunge("split_squat_with_dumbbells dumbbell_lunges barbell_lunge smith_single_leg_split_squat dumbbell_step_ups suspended_split_squat bodyweight_walking_lunge"),
    Hinge("romanian_deadlift stiff_legged_dumbbell_deadlift pull_through one_arm_kettlebell_swings hyperextensions_back_extensions band_good_morning single_leg_glute_bridge", "stiff_legged_dumbbell_deadlift pull_through hyperextensions_back_extensions"),
    HingeHeavy("barbell_deadlift trap_bar_deadlift romanian_deadlift stiff_legged_dumbbell_deadlift kettlebell_one_legged_deadlift hyperextensions_back_extensions band_good_morning single_leg_glute_bridge", "stiff_legged_dumbbell_deadlift hyperextensions_back_extensions"),
    Hamstrings("lying_leg_curls seated_leg_curl standing_leg_curl ball_leg_curl seated_band_hamstring_curl natural_glute_ham_raise"),
    HamstringsAlt("seated_leg_curl standing_leg_curl lying_leg_curls ball_leg_curl seated_band_hamstring_curl"),
    Glutes("barbell_hip_thrust barbell_glute_bridge pull_through one_legged_cable_kickback hip_extension_with_bands butt_lift_bridge single_leg_glute_bridge glute_kickback", "barbell_glute_bridge butt_lift_bridge"),
    Abductors("thigh_abductor monster_walk hip_extension_with_bands glute_kickback"),
    Calves("standing_calf_raises standing_dumbbell_calf_raise smith_machine_calf_raise standing_barbell_calf_raise calf_press_on_the_leg_press_machine"),
    CalvesAlt("seated_calf_raise calf_press_on_the_leg_press_machine dumbbell_seated_one_leg_calf_raise barbell_seated_calf_raise standing_calf_raises"),
    Abs("cable_crunch ab_crunch_machine reverse_crunch crunches dead_bug", "ab_crunch_machine crunches"),
    AbsAlt("hanging_leg_raise plank dead_bug reverse_crunch crunches", "plank dead_bug"),
    Obliques("pallof_press side_bridge russian_twist cross_body_crunch");

    val best: List<String> = best.split(' ').map { "lf_$it" }

    /** De los que mueven mucho: pocas repeticiones y descanso largo. Un remo a la cara mueve dos articulaciones y no es de estos. */
    val isBig: Boolean get() = this in setOf(PressFlat, PressIncline, PressUp, PressUpBar, PullDown, PullDownClose, Row, RowSupported, Squat, SquatEasy, Lunge, Hinge, HingeHeavy, Glutes)

    /** Lo más parecido, para cuando no se puede hacer nada de esto. */
    val instead: Move?
        get() = when (this) {
            PressFlat -> PressIncline
            PressIncline, ChestFly -> PressFlat
            PressUp, PressUpBar -> SideDelt
            PullDown -> PullDownClose
            PullDownClose, RowSupported -> Row
            Row -> RowSupported
            Squat, Lunge, Quads -> SquatEasy
            SquatEasy -> Quads
            Hinge, HingeHeavy -> Hamstrings
            Hamstrings, HamstringsAlt -> Glutes
            Glutes -> Hamstrings
            Triceps -> TricepsLong
            TricepsLong -> Triceps
            Biceps -> BicepsAlt
            BicepsAlt -> Biceps
            Calves -> CalvesAlt
            CalvesAlt -> Calves
            Abs, Obliques -> AbsAlt
            AbsAlt -> Abs
            SideDelt, RearDelt, Abductors -> null
        }

    /** En qué orden se prueban con quien empieza: sin los que piden una fuerza que aún no se tiene. */
    val easy: List<String> = (easy.split(' ').filter { it.isNotEmpty() }.map { "lf_$it" } + this.best).distinct() - Tough
}

/** Hay que poder con todo el peso de uno, o casi. */
private val Tough = setOf("lf_pullups", "lf_chin_up", "lf_v_bar_pullup", "lf_scapular_pull_up", "lf_natural_glute_ham_raise", "lf_hanging_leg_raise", "lf_decline_push_up", "lf_ab_roller")

/** Con el peso del cuerpo, pero colgándose o apoyándose en algo que no hay en cualquier sitio. */
private val NeedsBar = Regex("pullup|pull_up|chin|inverted_row|hanging|hyperextension|dips_|dip_machine|ring_|parallel_bars|muscle_up|rope_climb|glute_ham|sissy|donkey")

/** Si se puede hacer sin nada más que el suelo y una silla. */
val Exercise.needsNothing: Boolean get() = !NeedsBar.containsMatchIn(id)

/** De qué se compone cada día, por orden de importancia: con poco tiempo se queda lo primero. */
val SessionKind.moves: List<Move>
    get() = when (this) {
        SessionKind.FullA -> listOf(Move.Squat, Move.PressFlat, Move.Row, Move.Hamstrings, Move.SideDelt, Move.Abs, Move.Biceps)
        SessionKind.FullB -> listOf(Move.PullDown, Move.Hinge, Move.PressIncline, Move.Lunge, Move.Calves, Move.Triceps, Move.AbsAlt)
        SessionKind.FullC -> listOf(Move.Glutes, Move.PressUp, Move.RowSupported, Move.SquatEasy, Move.RearDelt, Move.BicepsAlt, Move.Obliques)
        SessionKind.UpperA -> listOf(Move.PressFlat, Move.PullDown, Move.PressUp, Move.RowSupported, Move.SideDelt, Move.Triceps, Move.Biceps)
        SessionKind.UpperB -> listOf(Move.Row, Move.PressIncline, Move.PullDownClose, Move.ChestFly, Move.RearDelt, Move.BicepsAlt, Move.TricepsLong)
        SessionKind.LowerA, SessionKind.LegsA -> listOf(Move.Squat, Move.Hinge, Move.Quads, Move.Hamstrings, Move.Calves, Move.Abs)
        SessionKind.LowerB, SessionKind.LegsB -> listOf(Move.Glutes, Move.SquatEasy, Move.HamstringsAlt, Move.Lunge, Move.Abductors, Move.CalvesAlt, Move.AbsAlt)
        SessionKind.PushA -> listOf(Move.PressFlat, Move.PressUp, Move.PressIncline, Move.SideDelt, Move.Triceps, Move.TricepsLong)
        SessionKind.PushB -> listOf(Move.PressUpBar, Move.PressIncline, Move.ChestFly, Move.SideDelt, Move.TricepsLong)
        SessionKind.PullA -> listOf(Move.PullDown, Move.Row, Move.RearDelt, Move.Biceps, Move.PullDownClose, Move.BicepsAlt)
        SessionKind.PullB -> listOf(Move.RowSupported, Move.PullDownClose, Move.RearDelt, Move.BicepsAlt, Move.Obliques)
    }

/** Lo que se añade cuando lo del día no da para tres ejercicios, porque falta con qué hacerlo o hay algo que cuidar. */
val SessionKind.spare: List<Move>
    get() = when {
        muscles == SessionKind.PushA.muscles -> listOf(Move.Triceps, Move.SideDelt, Move.ChestFly, Move.PressFlat, Move.PressIncline, Move.TricepsLong, Move.Abs, Move.AbsAlt, Move.Obliques)
        muscles == SessionKind.PullA.muscles -> listOf(Move.Biceps, Move.RearDelt, Move.PullDownClose, Move.RowSupported, Move.Row, Move.Abs, Move.AbsAlt, Move.Obliques)
        muscles == SessionKind.LegsA.muscles -> listOf(Move.Glutes, Move.Hamstrings, Move.Abductors, Move.Calves, Move.Squat, Move.Hinge, Move.Lunge, Move.Abs, Move.AbsAlt, Move.Obliques)
        muscles == SessionKind.UpperA.muscles -> listOf(Move.PressFlat, Move.PressIncline, Move.Row, Move.PullDown, Move.Triceps, Move.Biceps, Move.RearDelt, Move.Abs, Move.AbsAlt, Move.Obliques)
        else -> listOf(Move.Squat, Move.PressFlat, Move.Row, Move.Glutes, Move.Abs, Move.AbsAlt, Move.Obliques)
    }

/**
 * El mejor ejercicio para un movimiento, entre los que [fits]. Antes uno que no esté en [used], lo del resto de la semana; si no lo hay, se repite. Nunca uno que ya
 * esté hoy ([today]).
 */
fun Move.pick(all: Map<String, Exercise>, isNew: Boolean, used: Set<String>, today: Set<String>, fits: (Exercise) -> Boolean): Exercise? {
    val order = (if (isNew) easy else best).mapNotNull(all::get).filter { it.id !in today && fits(it) }
    return order.firstOrNull { it.id !in used } ?: order.firstOrNull()
}
