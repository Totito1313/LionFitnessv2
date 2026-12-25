package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.util.forSearch

/** Reconoce un ejercicio por cómo se llama en otra app: «Bench Press (Barbell)» es el press de banca con barra. */
class ExerciseMatcher(exercises: List<Exercise>) {
    private class Entry(val exercise: Exercise, val words: Set<String>, val gear: String?)

    private val byId = exercises.associateBy { it.id }
    private val entries = exercises.filter { it.sameAs == null }.map { exercise -> wordsOf("${exercise.name} ${exercise.id.removePrefix("lf_").replace('_', ' ')}").let { Entry(exercise, it.first, gearOf(exercise.equipment) ?: it.second) } }
    private val exact = exercises.filter { it.sameAs == null }.associateBy { it.name.forSearch().trim() }

    /** Null si no hay ninguno que se le parezca bastante: mejor preguntar que cambiarle el ejercicio a alguien. */
    fun find(name: String): Exercise? {
        val plain = name.forSearch().trim()
        exact[plain]?.let { return it }
        Known[plain]?.let { byId["lf_$it"] }?.let { return it }
        val (words, gear) = wordsOf(name)
        if (words.isEmpty()) return null
        return entries.filter { it.gear == null || gear == null || it.gear == gear }.map { it.exercise to likeness(words, it.words) + (if (gear != null && it.gear == gear) 0.05 else 0.0) }
            .filter { it.second >= AlikeEnough }.maxWithOrNull(compareBy({ it.second }, { it.first.isStaple }))?.first
    }

    /** Los que más se le parecen, para elegir a mano. */
    fun near(name: String, count: Int = 4): List<Exercise> {
        val (words, gear) = wordsOf(name)
        if (words.isEmpty()) return emptyList()
        return entries.map { it.exercise to likeness(words, it.words) + (if (gear != null && it.gear == gear) 0.2 else 0.0) }.filter { it.second >= Hint }.sortedWith(compareByDescending<Pair<Exercise, Double>> { it.second }.thenByDescending { it.first.isStaple }).take(count).map { it.first }
    }

    /** De cada dos palabras de una, cuántas están en la otra; las que le sobran a la del catálogo pesan menos: lleva el nombre en dos idiomas. */
    private fun likeness(asked: Set<String>, known: Set<String>): Double = asked.count { it in known } / asked.size.toDouble() * 0.9 + asked.count { it in known } / known.size.toDouble() * 0.1

    companion object {
        private const val AlikeEnough = 0.86
        private const val Hint = 0.4

        private val Filler = setOf("de", "con", "en", "la", "el", "los", "las", "a", "al", "the", "with", "on", "of", "and", "y", "version", "variation", "medium", "grip")

        /** Con qué se hace, en las palabras de cada app. */
        private val Gears = mapOf(
            "barbell" to "barbell", "barra" to "barbell", "dumbbell" to "dumbbell", "dumbbells" to "dumbbell", "mancuerna" to "dumbbell", "mancuernas" to "dumbbell", "cable" to "cable", "polea" to "cable",
            "machine" to "machine", "maquina" to "machine", "leverage" to "machine", "smith" to "smith", "multipower" to "smith", "kettlebell" to "kettlebell", "band" to "band", "banda" to "band", "bodyweight" to "body"
        )

        private fun gearOf(equipment: String): String? = when {
            "smith" in equipment -> "smith"
            "machine" in equipment -> "machine"
            "body" in equipment -> "body"
            else -> Gears[equipment.substringBefore(' ')]
        }

        private fun wordsOf(name: String): Pair<Set<String>, String?> {
            val words = Regex("[a-z0-9]+").findAll(name.forSearch()).map { it.value }.toList()
            val gear = if ("smith" in words) "smith" else words.firstNotNullOfOrNull(Gears::get)
            return words.filter { it !in Filler && it !in Gears }.map { it.removeSuffix("s") }.toSet() to gear
        }

        /** Los de siempre, como los llaman Strong y Hevy, que no se parecen a como se llaman aquí. */
        private val Known: Map<String, String> = """
            bench press (barbell)=barbell_bench_press_medium_grip; bench press (dumbbell)=dumbbell_bench_press; bench press (smith machine)=smith_machine_bench_press; bench press - close grip (barbell)=close_grip_barbell_bench_press
            incline bench press (barbell)=barbell_incline_bench_press_medium_grip; incline bench press (dumbbell)=incline_dumbbell_press; incline bench press (smith machine)=smith_machine_incline_bench_press; decline bench press (barbell)=decline_barbell_bench_press; decline bench press (dumbbell)=decline_dumbbell_bench_press
            chest press (machine)=leverage_chest_press; seated chest press (machine)=leverage_chest_press; incline chest press (machine)=leverage_incline_chest_press; decline chest press (machine)=leverage_decline_chest_press; iso-lateral chest press (machine)=leverage_chest_press
            chest fly (dumbbell)=dumbbell_flyes; chest fly=butterfly; chest fly (machine)=butterfly; pec deck (machine)=butterfly; butterfly (pec deck)=butterfly; incline chest fly (dumbbell)=incline_dumbbell_flyes; cable crossover=cable_crossover; cable fly crossovers=cable_crossover; low cable fly crossovers=low_cable_crossover
            chest dip=dips_chest_version; chest dip (weighted)=dips_chest_version; triceps dip=dips_triceps_version; triceps dip (weighted)=dips_triceps_version; bench dip=bench_dips; push up=pushups; pull up=pullups; pull up (weighted)=pullups; pull up (band)=band_assisted_pull_up; chin up=chin_up; chin up (weighted)=chin_up; muscle up=muscle_up
            lat pulldown (cable)=wide_grip_lat_pulldown; lat pulldown (machine)=wide_grip_lat_pulldown; lat pulldown=wide_grip_lat_pulldown; lat pulldown - wide grip (cable)=wide_grip_lat_pulldown; lat pulldown - close grip (cable)=close_grip_front_lat_pulldown; straight arm lat pulldown (cable)=straight_arm_pulldown; rope straight arm pulldown=rope_straight_arm_pulldown; single arm lat pulldown=one_arm_lat_pulldown
            bent over row (barbell)=bent_over_barbell_row; bent over row (dumbbell)=bent_over_two_dumbbell_row; dumbbell row=one_arm_dumbbell_row; bent over one arm row (dumbbell)=one_arm_dumbbell_row; pendlay row (barbell)=bent_over_barbell_row; seated row (cable)=seated_cable_rows; seated cable row - v grip (cable)=seated_cable_rows; seated cable row - bar grip=seated_cable_rows; seated row (machine)=leverage_iso_row; iso-lateral row (machine)=leverage_iso_row; t bar row=lying_t_bar_row; inverted row=inverted_row; chest supported incline row (dumbbell)=dumbbell_incline_row
            deadlift (barbell)=barbell_deadlift; deadlift=barbell_deadlift; sumo deadlift (barbell)=sumo_deadlift; sumo deadlift=sumo_deadlift; romanian deadlift (barbell)=romanian_deadlift; romanian deadlift (dumbbell)=stiff_legged_dumbbell_deadlift; stiff leg deadlift (barbell)=stiff_legged_barbell_deadlift; straight leg deadlift=stiff_legged_barbell_deadlift; rack pull (barbell)=rack_pulls; rack pull=rack_pulls; good morning (barbell)=good_morning; back extension=hyperextensions_back_extensions; back extension (hyperextension)=hyperextensions_back_extensions; back extension (weighted hyperextension)=hyperextensions_back_extensions
            squat (barbell)=barbell_squat; squat (dumbbell)=dumbbell_squat; squat (smith machine)=smith_machine_squat; squat (bodyweight)=bodyweight_squat; front squat (barbell)=front_barbell_squat; front squat=front_barbell_squat; hack squat (machine)=hack_squat; hack squat=hack_squat; goblet squat (kettlebell)=goblet_squat; goblet squat=goblet_squat; box squat (barbell)=box_squat; bulgarian split squat=split_squat_with_dumbbells; bulgarian split squat (dumbbell)=split_squat_with_dumbbells
            leg press=leg_press; leg press (machine)=leg_press; leg press horizontal (machine)=leg_press; leg extension (machine)=leg_extensions; lying leg curl (machine)=lying_leg_curls; seated leg curl (machine)=seated_leg_curl; leg curl (machine)=lying_leg_curls; nordic hamstrings curls=natural_glute_ham_raise; lunge (barbell)=barbell_lunge; lunge (dumbbell)=dumbbell_lunges; lunge (bodyweight)=bodyweight_walking_lunge; walking lunge (dumbbell)=dumbbell_lunges; reverse lunge (dumbbell)=dumbbell_rear_lunge
            hip thrust (barbell)=barbell_hip_thrust; hip thrust=barbell_hip_thrust; glute bridge=butt_lift_bridge; glute kickback (machine)=glute_kickback; hip abduction (machine)=thigh_abductor; hip abductor (machine)=thigh_abductor; hip adduction (machine)=thigh_adductor; hip adductor (machine)=thigh_adductor; cable pull through=pull_through
            standing calf raise (machine)=standing_calf_raises; standing calf raise=standing_calf_raises; standing calf raise (dumbbell)=standing_dumbbell_calf_raise; standing calf raise (barbell)=standing_barbell_calf_raise; seated calf raise (machine)=seated_calf_raise; seated calf raise=seated_calf_raise; seated calf raise (plate loaded)=seated_calf_raise; calf press (machine)=calf_press_on_the_leg_press_machine; calf press on seated leg press=calf_press_on_the_leg_press_machine
            overhead press (barbell)=standing_military_press; strict military press (barbell)=standing_military_press; overhead press (dumbbell)=dumbbell_shoulder_press; shoulder press (dumbbell)=dumbbell_shoulder_press; seated overhead press (barbell)=seated_barbell_military_press; seated overhead press (dumbbell)=dumbbell_shoulder_press; shoulder press (machine)=machine_shoulder_military_press; seated shoulder press (machine)=machine_shoulder_military_press; overhead press (smith machine)=smith_machine_overhead_shoulder_press; arnold press (dumbbell)=arnold_dumbbell_press; push press=push_press
            lateral raise (dumbbell)=side_lateral_raise; lateral raise (cable)=standing_low_pulley_deltoid_raise; lateral raise (machine)=side_lateral_raise; front raise (dumbbell)=front_dumbbell_raise; front raise (cable)=front_cable_raise; front raise (plate)=front_plate_raise; reverse fly (dumbbell)=reverse_flyes; rear delt reverse fly (dumbbell)=reverse_flyes; reverse fly (machine)=reverse_machine_flyes; rear delt reverse fly (machine)=reverse_machine_flyes; reverse fly (cable)=cable_rear_delt_fly; rear delt reverse fly (cable)=cable_rear_delt_fly; face pull (cable)=face_pull; face pull=face_pull; shrug (barbell)=barbell_shrug; shrug (dumbbell)=dumbbell_shrug; shrug (machine)=leverage_shrug; upright row (dumbbell)=standing_dumbbell_upright_row
            bicep curl (barbell)=barbell_curl; bicep curl (dumbbell)=dumbbell_bicep_curl; bicep curl (cable)=standing_biceps_cable_curl; bicep curl (machine)=machine_bicep_curl; ez bar biceps curl=ez_bar_curl; ez bar curl=ez_bar_curl; hammer curl (dumbbell)=hammer_curls; hammer curl (cable)=cable_hammer_curls_rope_attachment; preacher curl (barbell)=preacher_curl; preacher curl (machine)=machine_preacher_curls; preacher curl (dumbbell)=one_arm_dumbbell_preacher_curl; incline curl (dumbbell)=incline_dumbbell_curl; seated incline curl (dumbbell)=incline_dumbbell_curl; concentration curl (dumbbell)=concentration_curls; concentration curl=concentration_curls; reverse curl (barbell)=reverse_barbell_curl; spider curl (dumbbell)=spider_curl
            triceps pushdown (cable - straight bar)=triceps_pushdown; triceps pushdown=triceps_pushdown; triceps rope pushdown=triceps_pushdown_rope_attachment; triceps extension (cable)=cable_rope_overhead_triceps_extension; overhead triceps extension (cable)=cable_rope_overhead_triceps_extension; triceps extension (dumbbell)=standing_dumbbell_triceps_extension; triceps extension (machine)=machine_triceps_extension; triceps extension (barbell)=ez_bar_skullcrusher; skullcrusher (barbell)=ez_bar_skullcrusher; skullcrusher (dumbbell)=lying_dumbbell_tricep_extension
            crunch=crunches; crunch (machine)=ab_crunch_machine; cable crunch=cable_crunch; hanging leg raise=hanging_leg_raise; hanging knee raise=hanging_leg_raise; knee raise (captain's chair)=knee_hip_raise_on_parallel_bars; knee raise parallel bars=knee_hip_raise_on_parallel_bars; plank=plank; side plank=side_bridge; russian twist=russian_twist; russian twist (weighted)=russian_twist; ab wheel=ab_roller; sit up=sit_up; bicycle crunch=air_bike; mountain climber=mountain_climbers; decline crunch=decline_crunch
            clean (barbell)=power_clean; power clean=power_clean; clean and jerk (barbell)=clean_and_jerk; snatch (barbell)=snatch; kettlebell swing=one_arm_kettlebell_swings; burpee=burpees; box jump=front_box_jump; farmers walk=farmers_walk; pullover (dumbbell)=straight_arm_dumbbell_pullover
            running (treadmill)=running_treadmill; treadmill=running_treadmill; running=running_outdoor; cycling (indoor)=bicycling_stationary; cycling=bicycling_stationary; rowing (machine)=rowing_stationary; rowing machine=rowing_stationary; elliptical machine=elliptical_trainer; elliptical trainer=elliptical_trainer; stair machine=stairmaster; jump rope=rope_jumping
        """.trimIndent().replace("\n", "; ").split(";").map { it.trim() }.filter { '=' in it }.associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }

        internal val knownIds: Collection<String> get() = Known.values
    }
}
