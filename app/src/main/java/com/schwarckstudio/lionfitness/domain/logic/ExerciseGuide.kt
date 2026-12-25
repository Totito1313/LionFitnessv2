package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.util.inLanguage

/** Una frase en los dos idiomas. */
data class Said(private val es: String, private val en: String) {
    val text: String get() = inLanguage(es, en)
}

/**
 * Lo que hay que saber de un gesto además de los pasos: cómo prepararse, lo que más se hace mal y cuándo respirar. Va por gestos y no por ejercicios porque el fallo de un press
 * de banca es el mismo con barra que con mancuernas.
 */
enum class ExerciseGuide(val setup: Said, val mistakes: List<Said>, val breath: Said) {
    Press(
        Said("Junta los omóplatos contra el banco y deja los pies firmes: de ahí sale la fuerza.", "Pin your shoulder blades to the bench and plant your feet: that is where the power comes from."),
        listOf(
            Said("Abrir los codos en cruz: llévalos a unos 45 grados del cuerpo.", "Flaring your elbows straight out: keep them about 45 degrees from your body."),
            Said("Rebotar en el pecho para subir más peso.", "Bouncing off your chest to lift more."),
            Said("Despegar la cadera o los hombros al empujar.", "Letting your hips or shoulders come up as you press.")
        ), Breath.Push
    ),
    PushUp(
        Said("Aprieta el abdomen y los glúteos antes de bajar: el cuerpo se mueve de una pieza.", "Brace your abs and glutes before you go down: your body moves as one piece."),
        listOf(
            Said("Dejar caer la cadera o subirla de más.", "Letting your hips sag or pike up."),
            Said("Bajar solo a medias. Si no llegas abajo, apoya las manos más altas.", "Going only halfway. If you cannot reach the bottom, put your hands on something higher."),
            Said("Adelantar la cabeza en vez del pecho.", "Leading with your head instead of your chest.")
        ), Breath.Push
    ),
    Dip(
        Said("Empieza con los brazos estirados y los hombros lejos de las orejas.", "Start with straight arms and your shoulders away from your ears."),
        listOf(
            Said("Bajar más de lo que tu hombro aguanta: con el codo a 90 grados basta.", "Going deeper than your shoulders can take: elbows at 90 degrees is enough."),
            Said("Encoger los hombros abajo.", "Shrugging at the bottom."),
            Said("Balancearte para salir del fondo.", "Swinging to get out of the bottom.")
        ), Breath.Push
    ),
    Fly(
        Said("Dobla un poco los codos y no cambies ese ángulo en toda la serie.", "Bend your elbows slightly and keep that angle for the whole set."),
        listOf(
            Said("Convertirlo en un press doblando los codos al cerrar.", "Turning it into a press by bending your elbows as you close."),
            Said("Usar tanto peso que solo te muevas a medias.", "Going so heavy that you only move halfway."),
            Said("Abrir de golpe: la parte lenta es la que más trabaja el pecho.", "Dropping open: the slow part is what works your chest the most.")
        ), Said("Toma aire al abrir y suéltalo al cerrar.", "Breathe in as you open and out as you close.")
    ),
    Overhead(
        Said("Aprieta glúteos y abdomen para que la espalda no se arquee.", "Squeeze your glutes and abs so your back does not arch."),
        listOf(
            Said("Echar el tronco atrás para ayudarte con el pecho.", "Leaning back so your chest helps."),
            Said("Subir la barra por delante de la cara en vez de recto.", "Pressing around your face instead of straight up."),
            Said("Quedarte a medias arriba: acaba con los brazos junto a las orejas.", "Stopping short: finish with your arms by your ears.")
        ), Breath.Push
    ),
    Raise(
        Said("Elige menos peso del que crees: el hombro solo trabaja si no lo ayudas.", "Pick less weight than you think: your shoulder only works if you do not help it."),
        listOf(
            Said("Balancear el cuerpo para arrancar.", "Swinging your body to get started."),
            Said("Subir por encima del hombro encogiendo el cuello.", "Going above shoulder height by shrugging."),
            Said("Dejar caer el peso al bajar.", "Letting the weight drop on the way down.")
        ), Said("Suelta el aire al subir y tómalo al bajar.", "Breathe out as you lift and in as you lower.")
    ),
    RearDelt(
        Said("Piensa en llevar los codos hacia fuera, no las manos hacia atrás.", "Think of moving your elbows out, not your hands back."),
        listOf(
            Said("Juntar mucho los omóplatos: entonces trabaja la espalda.", "Squeezing your shoulder blades hard: then your back does the work."),
            Said("Tirar con el impulso del tronco.", "Using your torso for momentum."),
            Said("Cargar tanto que se acorte el recorrido.", "Loading so much that the range gets short.")
        ), Breath.Pull
    ),
    VerticalPull(
        Said("Antes de jalar, baja los hombros: el tirón empieza en la espalda.", "Before you pull, drop your shoulders: it starts in your back."),
        listOf(
            Said("Tirar solo con los brazos. Lleva los codos a las costillas.", "Pulling only with your arms. Drive your elbows to your ribs."),
            Said("Balancearte o echarte muy atrás.", "Swinging or leaning far back."),
            Said("No estirar los brazos del todo al volver.", "Not straightening your arms fully on the way back.")
        ), Breath.Pull
    ),
    Row(
        Said("Espalda larga y pecho arriba, y no los pierdas mientras jalas.", "Long back and chest up, and keep them while you pull."),
        listOf(
            Said("Redondear la espalda para alcanzar el peso.", "Rounding your back to reach the weight."),
            Said("Levantar el tronco en cada tirón.", "Heaving your torso up on every pull."),
            Said("Encoger los hombros hacia las orejas.", "Shrugging towards your ears.")
        ), Breath.Pull
    ),
    StraightArm(
        Said("Codos casi estirados y quietos: solo se mueve el hombro.", "Elbows almost straight and still: only your shoulders move."),
        listOf(
            Said("Doblar los codos: pasa a trabajar el tríceps.", "Bending your elbows: your triceps take over."),
            Said("Ayudarte bajando el tronco.", "Helping yourself by dropping your torso."),
            Said("Soltar el peso arriba sin frenarlo.", "Letting the weight fly up.")
        ), Breath.Pull
    ),
    Shrug(
        Said("Brazos sueltos: son solo un gancho.", "Loose arms: they are just hooks."),
        listOf(
            Said("Girar los hombros. Van recto, arriba y abajo.", "Rolling your shoulders. They go straight up and down."),
            Said("Doblar los codos para ayudarte.", "Bending your elbows to help."),
            Said("No parar arriba ni un segundo.", "Not pausing at the top at all.")
        ), Said("Suelta el aire al subir y tómalo al bajar.", "Breathe out as you lift and in as you lower.")
    ),
    Squat(
        Said("Pies al ancho de los hombros, puntas un poco afuera, y toma aire antes de bajar.", "Feet shoulder-width apart, toes slightly out, and take a breath before you go down."),
        listOf(
            Said("Que las rodillas se vayan hacia dentro al subir.", "Letting your knees cave in on the way up."),
            Said("Levantar los talones.", "Lifting your heels."),
            Said("Subir primero la cadera y dejar el pecho atrás.", "Letting your hips shoot up before your chest.")
        ), Breath.Brace
    ),
    LegPress(
        Said("Espalda y cadera pegadas al respaldo durante toda la serie.", "Keep your back and hips against the pad for the whole set."),
        listOf(
            Said("Bajar tanto que la cadera se despegue.", "Going so deep that your hips lift off."),
            Said("Bloquear las rodillas de golpe arriba.", "Snapping your knees locked at the top."),
            Said("Empujar solo con la punta del pie.", "Pushing only with your toes.")
        ), Breath.Push
    ),
    Lunge(
        Said("Da el paso lo bastante largo para que la rodilla de delante quede sobre el pie.", "Step far enough that your front knee stays over your foot."),
        listOf(
            Said("Que la rodilla de delante se vaya hacia dentro.", "Letting your front knee cave in."),
            Said("Empujar con la pierna de atrás.", "Pushing with your back leg."),
            Said("Golpear el suelo con la rodilla.", "Banging your knee on the floor.")
        ), Said("Toma aire al bajar y suéltalo al subir.", "Breathe in as you go down and out as you come up.")
    ),
    Hinge(
        Said("Barra pegada a las piernas, espalda recta y aire dentro antes de despegar.", "Bar against your legs, flat back, and a full breath before it leaves the floor."),
        listOf(
            Said("Redondear la espalda al empezar.", "Rounding your back at the start."),
            Said("Dejar que la barra se aleje de las piernas.", "Letting the bar drift away from your legs."),
            Said("Echarte hacia atrás al terminar: basta con quedar de pie.", "Leaning back at the top: just stand tall.")
        ), Breath.Brace
    ),
    HipThrust(
        Said("Apoya el borde de los omóplatos y deja las espinillas rectas arriba.", "Rest the edge of your shoulder blades and have your shins vertical at the top."),
        listOf(
            Said("Arquear la espalda en vez de apretar el glúteo.", "Arching your back instead of squeezing your glutes."),
            Said("Mirar al techo todo el rato: mete la barbilla.", "Staring at the ceiling: tuck your chin."),
            Said("No llegar arriba del todo.", "Not reaching full height.")
        ), Said("Suelta el aire al subir y tómalo al bajar.", "Breathe out as you lift and in as you lower.")
    ),
    LegExtension(
        Said("Ajusta el respaldo para que la rodilla quede en línea con el eje de la máquina.", "Set the back pad so your knee lines up with the machine's pivot."),
        listOf(
            Said("Dar una patada para arrancar.", "Kicking to get started."),
            Said("Despegar la cadera del asiento.", "Lifting your hips off the seat."),
            Said("Dejar caer el peso al volver.", "Letting the weight drop back.")
        ), Breath.Push
    ),
    LegCurl(
        Said("La rodilla, en línea con el eje, y el rodillo justo encima del talón.", "Knee in line with the pivot, pad just above your heel."),
        listOf(
            Said("Levantar la cadera para acabar.", "Lifting your hips to finish."),
            Said("Subir de golpe y bajar sin frenar.", "Jerking up and dropping down."),
            Said("Quedarte a medio recorrido.", "Stopping halfway.")
        ), Breath.Pull
    ),
    Calf(
        Said("Apoya solo la parte de delante del pie, con el talón libre para bajar.", "Rest only the front of your foot, with your heel free to drop."),
        listOf(
            Said("Rebotar abajo.", "Bouncing at the bottom."),
            Said("No bajar el talón del todo: ahí es donde más crece.", "Not dropping your heel all the way: that is where it grows the most."),
            Said("Doblar las rodillas para ayudarte.", "Bending your knees to help.")
        ), Said("Suelta el aire al subir y tómalo al bajar.", "Breathe out as you lift and in as you lower.")
    ),
    HipSide(
        Said("Tronco quieto y cadera al frente: se mueve solo la pierna.", "Still torso, hips facing forward: only your leg moves."),
        listOf(
            Said("Inclinar el cuerpo para llegar más lejos.", "Leaning to reach further."),
            Said("Girar la punta del pie hacia arriba.", "Turning your toes up."),
            Said("Soltar el peso sin frenarlo.", "Letting the weight snap back.")
        ), Said("Suelta el aire al hacer fuerza y tómalo al volver.", "Breathe out as you work and in as you come back.")
    ),
    Curl(
        Said("Pega los codos a los costados y déjalos ahí.", "Pin your elbows to your sides and leave them there."),
        listOf(
            Said("Adelantar los codos al subir.", "Letting your elbows drift forward."),
            Said("Balancear la espalda.", "Swinging your back."),
            Said("No estirar el brazo abajo.", "Not straightening your arm at the bottom.")
        ), Breath.Pull
    ),
    Triceps(
        Said("El brazo de arriba no se mueve: solo se dobla el codo.", "Your upper arm stays still: only your elbow bends."),
        listOf(
            Said("Abrir los codos hacia los lados.", "Letting your elbows flare out."),
            Said("Ayudarte con los hombros o el tronco.", "Helping with your shoulders or torso."),
            Said("No llegar a estirar del todo.", "Not reaching full extension.")
        ), Breath.Push
    ),
    Forearm(
        Said("Apoya el antebrazo: solo se mueve la muñeca.", "Rest your forearm: only your wrist moves."),
        listOf(
            Said("Usar demasiado peso y mover el brazo entero.", "Going too heavy and moving your whole arm."),
            Said("Hacerlo deprisa.", "Rushing it."),
            Said("Recorrer solo la mitad.", "Working only half the range.")
        ), Breath.Free
    ),
    Crunch(
        Said("Acerca las costillas a la cadera: la espalda se enrolla, no se levanta recta.", "Bring your ribs to your hips: your back curls, it does not come up flat."),
        listOf(
            Said("Tirar de la cabeza con las manos.", "Pulling on your head."),
            Said("Subir con impulso.", "Using momentum."),
            Said("Aguantar la respiración toda la serie.", "Holding your breath for the whole set.")
        ), Said("Suelta todo el aire al encogerte: el abdomen aprieta más.", "Blow all your air out as you curl: your abs squeeze harder.")
    ),
    LegRaise(
        Said("Mete la cadera hacia arriba al final: ahí entra el abdomen.", "Tuck your hips up at the end: that is where your abs come in."),
        listOf(
            Said("Balancearte.", "Swinging."),
            Said("Despegar la zona lumbar al bajar.", "Letting your lower back lift as you go down."),
            Said("Dejar caer las piernas.", "Dropping your legs.")
        ), Said("Suelta el aire al subir y tómalo al bajar.", "Breathe out as you lift and in as you lower.")
    ),
    Brace(
        Said("Aprieta abdomen y glúteos como si fueran a empujarte.", "Brace your abs and glutes as if someone were about to push you."),
        listOf(
            Said("Dejar caer la cadera.", "Letting your hips sag."),
            Said("Hundir la cabeza entre los hombros.", "Sinking your head between your shoulders."),
            Said("Aguantar mucho tiempo mal en vez de poco tiempo bien.", "Holding long and badly instead of short and well.")
        ), Said("No dejes de respirar: aire corto y constante, sin soltar el abdomen.", "Do not stop breathing: short, steady breaths without losing your brace.")
    ),
    Rotation(
        Said("Gira el tronco entero, con la cadera firme.", "Turn your whole torso, with steady hips."),
        listOf(
            Said("Mover solo los brazos.", "Moving only your arms."),
            Said("Girar deprisa y sin freno.", "Twisting fast and loose."),
            Said("Redondear la espalda.", "Rounding your back.")
        ), Said("Suelta el aire al girar.", "Breathe out as you turn.")
    ),
    BackExtension(
        Said("Dobla por la cadera, no por la espalda.", "Bend at your hips, not your back."),
        listOf(
            Said("Subir de más y arquear la espalda.", "Going too high and arching your back."),
            Said("Hacerlo con impulso.", "Using momentum."),
            Said("Encoger el cuello.", "Craning your neck.")
        ), Said("Toma aire al bajar y suéltalo al subir.", "Breathe in as you go down and out as you come up.")
    ),
    Carry(
        Said("Hombros atrás y abajo, y pasos cortos.", "Shoulders back and down, and short steps."),
        listOf(
            Said("Inclinarte hacia el peso.", "Leaning into the weight."),
            Said("Correr para acabar antes.", "Rushing to finish."),
            Said("Dejar que el peso choque con las piernas.", "Letting the weight bang into your legs.")
        ), Breath.Free
    ),
    Olympic(
        Said("Aprende el gesto sin peso: aquí manda la velocidad, no la fuerza.", "Learn the movement with no weight: speed rules here, not strength."),
        listOf(
            Said("Tirar con los brazos antes de estirar la cadera.", "Pulling with your arms before your hips extend."),
            Said("Dejar que la barra se aleje del cuerpo.", "Letting the bar drift away from you."),
            Said("Seguir cuando ya vas lento: la serie se acabó.", "Carrying on once you slow down: the set is over.")
        ), Breath.Brace
    ),
    Jump(
        Said("Cae suave, con las rodillas dobladas y en línea con los pies.", "Land softly, knees bent and in line with your feet."),
        listOf(
            Said("Caer con las piernas rígidas.", "Landing with stiff legs."),
            Said("Que las rodillas se junten al caer.", "Letting your knees come together as you land."),
            Said("Seguir cuando ya no saltas igual.", "Carrying on once your jumps get worse.")
        ), Breath.Free
    ),
    Cardio(
        Said("Empieza cinco minutos suave antes de apretar.", "Go easy for five minutes before you push."),
        listOf(
            Said("Salir demasiado rápido y no poder acabar.", "Starting too fast and not finishing."),
            Said("Agarrarte fuerte a las barandas.", "Hanging on to the handrails."),
            Said("Hacerlo siempre al mismo ritmo.", "Always going at the same pace.")
        ), Said("Si puedes hablar a frases cortas, vas a un ritmo que aguantarás.", "If you can speak in short sentences, you are at a pace you can hold.")
    ),
    Stretch(
        Said("Hazlo con el cuerpo caliente: después de entrenar es el mejor momento.", "Do it warm: right after training is the best time."),
        listOf(
            Said("Rebotar para llegar más lejos.", "Bouncing to get further."),
            Said("Estirar hasta que duela: tiene que tirar, no doler.", "Stretching until it hurts: it should pull, not hurt."),
            Said("Soltarlo a los diez segundos: dale al menos veinte o treinta.", "Letting go after ten seconds: give it at least twenty or thirty.")
        ), Said("Respira lento y afloja un poco más cada vez que sueltas el aire.", "Breathe slowly and ease in a little more each time you exhale.")
    );

    /** Los que se repiten en muchos gestos. */
    private object Breath {
        val Push = Said("Toma aire al bajar y suéltalo al empujar.", "Breathe in on the way down and out as you push.")
        val Pull = Said("Suelta el aire al jalar y tómalo al volver.", "Breathe out as you pull and in as you come back.")
        val Brace = Said("Toma aire y aprieta el abdomen antes de cada repetición; suéltalo al terminarla.", "Take a breath and brace before every rep; let it go once you finish.")
        val Free = Said("Respira seguido, sin aguantar el aire.", "Keep breathing, do not hold your breath.")
    }

    companion object {
        /** Lo que se busca en el id, que está en inglés y no cambia, y si no, en el nombre. Manda la primera que cuadra. */
        private val ByName: List<Pair<Regex, ExerciseGuide>> = listOf(
            "farmer|carry|plate_pinch|dead_hang" to Carry,
            "handstand" to Overhead,
            "push_?up(?!.*press)|flexiones" to PushUp,
            "overhead_cable_curl|preacher|hammer_curl" to Curl,
            "stairmaster" to Cardio,
            "rope_climb" to VerticalPull,
            "pallof|plank|bridge_hold|side_bridge|bird_dog|dead_bug|hollow|l_sit|wall_sit|fallout|rollout|ab_roller|renegade" to Brace,
            "clean|snatch|jerk|swing|thruster|high_pull(_|$)|turkish|windmill|slam|tire" to Olympic,
            "burpee|jump|jumping_jack|high_knees|skating|mountain_climb|battling|shadow" to Jump,
            "twist|wood_chop|landmine_180|cross_body_crunch" to Rotation,
            "thigh_a|hip_a(b|d)duct|monster|side_lying|clamshell" to HipSide,
            "leg_raise|hip_raise|pike|reverse_crunch|flutter|pull_in|jackknife" to LegRaise,
            "crunch|sit_up|air_bike|heel_touch|side_bend" to Crunch,
            "hyperext|back_extension|reverse_hyper" to BackExtension,
            "calf|toe_raise|gemel" to Calf,
            "leg_curl|hamstring_curl|glute_ham|nordic" to LegCurl,
            "leg_extension|sissy" to LegExtension,
            "tricep.*kickback" to Triceps,
            "thrust|glute_bridge|lift_bridge|hip_bridge|kickback|pull_through|hip_extension" to HipThrust,
            "lunge|split_squat|step_up|bulgar" to Lunge,
            "leg_press" to LegPress,
            "deadlift|good_morning|rack_pull" to Hinge,
            "squat" to Squat,
            "wrist|forearm" to Forearm,
            "shrug" to Shrug,
            "upright|lateral|scaption|front_.*raise|laterals|deltoid_raise|cuban" to Raise,
            "rear_delt|reverse_fl|reverse_machine_fl|face_pull|pull_apart|external_rotation" to RearDelt,
            "straight_arm|pullover" to StraightArm,
            "pulldown|pull_?up|chins?(_|$| )|dominada|jalon" to VerticalPull,
            "(^|_)rows?(_|$)|bench_pull|remo" to Row,
            "dips?(_|$)|fondos|muscle_up" to Dip,
            "tricep|pushdown|skullcrusher|jm_press|tate|frances" to Triceps,
            "fly|flye|crossover|butterfly|pec_deck|apertura" to Fly,
            "shoulder|military|overhead|arnold|push_press|behind_neck|standing_.*press|jammer|kettlebell_.*press" to Overhead,
            "press" to Press,
            "curl" to Curl
        ).map { (words, guide) -> Regex(words) to guide }

        /** Null si no se sabe de qué gesto es: no se da un consejo que no toca. */
        fun of(exercise: Exercise): ExerciseGuide? = when {
            exercise.isStretch -> Stretch
            exercise.measure == Measure.DISTANCE -> Cardio
            else -> {
                val words = if (exercise.isCustom) exercise.name.lowercase().replace(' ', '_') else "${exercise.id.removePrefix("lf_")} ${exercise.name.lowercase().replace(Regex("[ -]"), "_")}"
                ByName.firstOrNull { (regex) -> regex.containsMatchIn(words) }?.second
            }
        }
    }
}
