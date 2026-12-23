#!/usr/bin/env python3
"""Genera app/src/main/assets/server_exercises.json: qué trabaja de verdad cada ejercicio del catálogo del servidor.

    python3 scripts/build_server_exercises.py CARPETA

CARPETA trae el catálogo en inglés tal como está en el servidor (en-*.json). No va en el repo: es de su autor. De él solo se
leen el id, el nombre, el equipo y el músculo, para reconocer el movimiento. Lo que sale es propio: el nombre en español, los
músculos con sus partes, si es compuesto y cuál de nuestros ejercicios es el mismo.
"""
import json
import re
import sys
from pathlib import Path

from build_exercise_catalog import (ALIASES, CALF, CRUNCH, CURL, DECLINE, FLAT, FRONT, HAMMER, INCLINE, LEG_RAISE, MUSCLE_OF_PART, OVERHEAD, PRESS,
                                    PRESSDOWN, PULLDOWN, RAISE, REAR, ROOT, ROW, SHORT_CURL, SQUAT, expand)

# Los músculos que acompañan, ya como partes
TRI = "~TRICEPS_LATERAL ~TRICEPS_LONG ~TRICEPS_MEDIAL"
BI = "~BICEPS_LONG ~BICEPS_SHORT ~BRACHIALIS"
SHOULDER = "~DELT_FRONT"
HAMS = "BICEPS_FEMORIS SEMITENDINOSUS SEMIMEMBRANOSUS"
HAMS_HELP = "~BICEPS_FEMORIS ~SEMITENDINOSUS ~SEMIMEMBRANOSUS"
QUADS_HELP = "~VASTUS_LATERALIS ~VASTUS_MEDIALIS"
GRIP = "~WRIST_FLEXORS"
ABS_HELP = "~ABS_UPPER ~ABS_LOWER"
CORE = "ABS_UPPER ABS_LOWER"
TRAPS_HELP = "~TRAPS_UPPER ~TRAPS_MIDDLE"
LEGS = f"{SQUAT} ~GLUTE_MAX {HAMS_HELP}"
HINGE = f"GLUTE_MAX {HAMS_HELP} ~ERECTORS"
RDL = f"{HAMS} ~GLUTE_MAX ~ERECTORS"
PULL_UP = f"LATISSIMUS {PULLDOWN} {BI} {GRIP}"
ROWING = f"{ROW} ~LATISSIMUS {BI}"
BENCH = f"{FLAT} {SHOULDER} {TRI}"
CLEAN = f"GLUTE_MAX {QUADS_HELP} {HAMS_HELP} ~ERECTORS {TRAPS_HELP} ~DELT_FRONT ~DELT_SIDE"
OBLIQUES = f"EXTERNAL_OBLIQUE {ABS_HELP}"
SKULL = "TRICEPS_LONG TRICEPS_LATERAL ~TRICEPS_MEDIAL"
KICKBACK = "TRICEPS_LATERAL TRICEPS_LONG ~TRICEPS_MEDIAL"
CARDIO = f"~RECTUS_FEMORIS {QUADS_HELP} ~GLUTE_MAX {HAMS_HELP} ~CALF_INNER ~CALF_OUTER ~SOLEUS"
JUMP = f"{LEGS} ~CALF_INNER ~CALF_OUTER ~SOLEUS"

# Cómo se reconoce cada movimiento: (en el nombre inglés, nombre en español, lo que ya va dicho, partes, C si es compuesto).
# Gana el primero que encaje. Las partes sin ~ son las que manda el ejercicio.
MOVES = [
    # --- los que otra regla confundiría
    (r"curl-up", "Crunch con una rodilla doblada", "", CRUNCH, ""),
    (r"inverse leg curl|glute-ham", "Curl femoral invertido", "", f"{HAMS} ~GLUTE_MAX ~CALF_INNER ~CALF_OUTER", ""),
    (r"calf press", "Gemelos en prensa", "machine", CALF, ""),
    (r"reverse hyper", "Hiperextensión inversa", "reverse", f"GLUTE_MAX {HAMS_HELP} ~ERECTORS", ""),
    (r"curl to shoulder press|hammer curl and press", "Curl y press de hombros", "", f"{CURL} DELT_FRONT ~DELT_SIDE {TRI}", "C"),
    (r"french press", "Extensión de tríceps sobre la cabeza", "behind", OVERHEAD, ""),
    (r"front raise and pullover", "Elevación frontal con pullover", "", "CHEST_MIDDLE LATISSIMUS ~DELT_FRONT ~TRICEPS_LONG", "C"),
    (r"pullover to press", "Pullover con press", "", f"{BENCH} LATISSIMUS", "C"),
    (r"pullover hip extension", "Pullover con extensión de cadera", "", "LATISSIMUS CHEST_LOWER ~TRICEPS_LONG ~GLUTE_MAX", "C"),
    (r"chest dip|straight bar dip|korean dips", "Fondos para pecho", "on", f"{DECLINE} {SHOULDER} {TRI}", "C"),
    (r"side split squat|cossack|lateral lunge", "Sentadilla lateral", "", f"{LEGS} ~ADDUCTOR_GROUP", "C"),
    (r"side (plank|bridge) hip|side plank hip", "Plancha lateral con abducción", "", "GLUTE_MED ~EXTERNAL_OBLIQUE", ""),
    (r"side bridge", "Plancha lateral", "", OBLIQUES, ""),
    (r"hanging.*(oblique|twist)", "Elevación de piernas colgado con giro", "twist", f"EXTERNAL_OBLIQUE ~ABS_LOWER ~HIP_FLEXORS {GRIP}", ""),
    (r"twisted leg raise", "Elevación de piernas con giro", "twist", f"EXTERNAL_OBLIQUE ~ABS_LOWER ~HIP_FLEXORS", ""),
    (r"front plank with twist", "Plancha con giro", "twist", OBLIQUES, ""),
    (r"cross-over lateral pulldown", "Jalón cruzado en poleas", "cable lateral", PULL_UP, "C"),
    # --- pecho
    (r"push and pull bodyweight", "Flexión y remo en el suelo", "", f"{BENCH} ~RHOMBOIDS", "C"),
    (r"shoulder tap push-up|chest tap push-up", "Flexiones con toque", "", f"{BENCH} {ABS_HELP}", "C"),
    (r"handstand push-up", "Flexiones haciendo el pino", "", f"{PRESS} {TRI}", "C"),
    (r"handstand", "Pino", "", f"{PRESS} {TRI}", "C"),
    (r"pike push up|pike-to-cobra push-up|hindu push-up", "Flexiones en pica", "", f"{PRESS} {TRI} ~CHEST_UPPER", "C"),
    (r"push-?\s?up to side plank", "Flexión a plancha lateral", "", f"{BENCH} ~EXTERNAL_OBLIQUE", "C"),
    (r"scapula push-up|scapula push up|push-up plus", "Flexiones escapulares", "incline", "SERRATUS ~CHEST_MIDDLE", ""),
    (r"planche push-up", "Flexiones en plancha completa", "", f"{PRESS} {TRI} {ABS_HELP}", "C"),
    (r"(close[- ]grip|diamond|narrow).*push[- ]?up|push-up close|push-up on lower arms|modified push up to lower arms", "Flexiones cerradas", "close lower", f"{PRESSDOWN} ~CHEST_MIDDLE ~CHEST_LOWER {SHOULDER}", "C"),
    (r"reverse push-up|elbow lift", "Flexión inversa", "", f"{ROWING}", "C"),
    (r"decline push-up|exercise ball.*push|push-up \(on stability ball\)", "Flexiones con pies elevados", "decline", f"{INCLINE} {SHOULDER} {TRI} ~SERRATUS", "C"),
    (r"incline.*push-?\s?up|push-up \(wall\)", "Flexiones con manos elevadas", "incline", f"{DECLINE} {SHOULDER} {TRI} ~SERRATUS", "C"),
    (r"(clap|plyo|drop|depth jump).*push[- ]?up", "Flexiones explosivas", "", f"{BENCH} ~SERRATUS", "C"),
    (r"push[- ]?up", "Flexiones", "", f"{BENCH} ~SERRATUS", "C"),
    (r"medicine ball.*(chest p|supine chest)", "Pase de pecho", "", BENCH, "C"),
    (r"incline.*(fl(y|yes)|breeding)|cable (low fly|upper chest)", "Aperturas inclinadas", "incline", f"{INCLINE} {SHOULDER}", ""),
    (r"decline.*fl(y|yes)", "Aperturas declinadas", "decline", f"{DECLINE} {SHOULDER}", ""),
    (r"(reverse|rear) fl(y|yes)|rear delt fly|cross-over high reverse fly", "Pájaros", "reverse rear", REAR, ""),
    (r"cross-?over (variation|lateral pulldown)|crossovers?$|middle fly|standing fly", "Cruce de poleas", "standing cable", "CHEST_LOWER CHEST_MIDDLE ~DELT_FRONT", ""),
    (r"(hyght|floor|chest|bench|lying|dumbbell|one arm|one leg|seated).* fly|dumbbell fly|inner chest press", "Aperturas", "", f"CHEST_MIDDLE CHEST_LOWER ~CHEST_UPPER {SHOULDER}", ""),
    (r"around pullover|pullover", "Pullover", "lying straight bent", "LATISSIMUS CHEST_LOWER ~SERRATUS ~TRICEPS_LONG", ""),
    (r"svend press|isometric chest squeeze", "Press Svend", "", f"CHEST_MIDDLE ~CHEST_UPPER ~CHEST_LOWER {SHOULDER}", ""),
    (r"isometric wipers", "Limpiaparabrisas en flexión", "", BENCH, "C"),
    (r"(close[- ]grip|palms in|neutral grip|hammer|narrow).*(bench press|lying.*press|incline.*press|floor press)|dumbbell (close|lying elbow|neutral).*press|close-grip press|dumbbell decline one arm hammer|jm bench|pin press", "Press cerrado", "close neutral lying", f"{PRESSDOWN} ~CHEST_MIDDLE ~CHEST_LOWER {SHOULDER}", "C"),
    (r"incline.*(bench press|chest press|press on exercise ball|hammer press|twisted|palm-in press|alternate press|reverse-grip press|one arm press)|cable incline bench press", "Press inclinado", "incline", f"{INCLINE} {SHOULDER} {TRI}", "C"),
    (r"decline.*(bench press|chest press|press$|hammer press|reverse-grip press)|decline one arm press", "Press declinado", "decline", f"{DECLINE} {SHOULDER} {TRI}", "C"),
    (r"guillotine", "Press de banca al cuello", "", f"CHEST_UPPER CHEST_MIDDLE {SHOULDER} {TRI}", "C"),
    (r"floor press|press on floor", "Press en el suelo", "floor", f"{PRESSDOWN} ~CHEST_MIDDLE ~CHEST_LOWER {SHOULDER}", "C"),
    (r"bench press|smith reverse-grip press|dumbbell lying (one arm|hammer) press|one arm reverse grip press|twisting bench", "Press de banca", "lying", BENCH, "C"),
    (r"chest press|press on exercise ball|standing up straight", "Press de pecho", "", BENCH, "C"),
    # --- hombros
    (r"barbell press sit-up", "Abdominales con press", "", f"{CORE} ~HIP_FLEXORS ~DELT_FRONT", "C"),
    (r"thruster", "Thruster", "", f"{LEGS} DELT_FRONT ~DELT_SIDE {TRI}", "C"),
    (r"arnold press|scott press|cuban press|w-press", None, "", f"{PRESS} {TRI}", "C"),
    (r"push press|squat jerk|double jerk|one arm jerk", "Press con impulso", "", f"{PRESS} {TRI} {QUADS_HELP} ~GLUTE_MAX", "C"),
    (r"clean and jerk|clean and press", "Cargada y envión", "", f"{CLEAN} {TRI}", "C"),
    (r"snatch pull", "Tirón de arrancada", "", CLEAN, "C"),
    (r"snatch", "Arrancada", "", f"{CLEAN} {TRI}", "C"),
    (r"bradford", "Press Bradford", "", f"DELT_FRONT DELT_SIDE {TRI}", "C"),
    (r"behind (the )?(head|neck).*(military|shoulder)? ?press|behind neck press", "Press tras nuca", "behind", f"DELT_FRONT DELT_SIDE {TRI}", "C"),
    (r"bent press", "Bent press", "", f"EXTERNAL_OBLIQUE ~DELT_FRONT ~DELT_SIDE {TRI}", "C"),
    (r"anti gravity press", "Press boca abajo en banco inclinado", "", REAR, ""),
    (r"military press|shoulder press|overhead press|seesaw press|alternat\w+ (side )?press|seated press|kettlebell alternating press|palms? in press|alternate shoulder|bench seated press|twisting overhead press", "Press de hombros", "", f"{PRESS} {TRI}", "C"),
    (r"upright row", "Remo al mentón", "", f"{RAISE} ~TRAPS_UPPER ~BICEPS_LONG", "C"),
    (r"rear delt|rear lateral|deltoid rear|rear raise|t-raise|lying one arm deltoid|reverse fly|band standing rear", "Pájaros", "rear reverse", REAR, ""),
    (r"external (shoulder )?rotation|shoulder external", "Rotación externa", "", "DELT_REAR ~INFRASPINATUS", ""),
    (r"internal rotation$|shoulder internal", "Rotación interna", "", "DELT_FRONT ~CHEST_LOWER", ""),
    (r"lateral to front raise|front lateral raise|around world|round arm|iron cross$", "Elevación lateral y frontal", "", "DELT_SIDE DELT_FRONT ~TRAPS_UPPER", ""),
    (r"front (shoulder )?raise|forward raise|front raise over|barbell skier", "Elevación frontal", "", FRONT, ""),
    (r"incline shoulder raises?", "Elevación de escápulas en banco inclinado", "incline", "SERRATUS ~CHEST_UPPER ~DELT_FRONT", ""),
    (r"y-raise", "Elevación en Y", "", "TRAPS_LOWER DELT_SIDE ~DELT_REAR", ""),
    (r"lateral raise|full can|dumbbell raise|dumbbell incline raise|alternate raise|one hand raise|bent arm lateral", "Elevación lateral", "", f"{RAISE} ~TRAPS_UPPER", ""),
    (r"battling ropes", "Cuerdas de batalla", "rope", f"DELT_FRONT ~DELT_SIDE {GRIP} {ABS_HELP}", "C"),
    (r"left hook", "Gancho de izquierda", "", f"DELT_FRONT ~CHEST_MIDDLE ~EXTERNAL_OBLIQUE", "C"),
    (r"overhead carry", "Caminata con peso arriba", "", f"DELT_SIDE ~DELT_FRONT ~TRAPS_UPPER ~EXTERNAL_OBLIQUE", "C"),
    (r"pirate supper|kneeling step with swing", "Balanceo de lado a lado", "", f"DELT_FRONT ~DELT_SIDE ~EXTERNAL_OBLIQUE", "C"),
    # --- espalda
    (r"muscle[- ]up", "Muscle-up", "", f"{PULL_UP} ~CHEST_LOWER {TRI}", "C"),
    (r"front lever reps|front lever$|back lever|skin the cat|elevator$", None, "", f"LATISSIMUS ~TERES_MAJOR ~RHOMBOIDS {ABS_HELP}", "C"),
    (r"scapular pull-up|scapula dips", None, "", "TRAPS_LOWER ~TRAPS_MIDDLE ~RHOMBOIDS", ""),
    (r"gorilla chin", "Dominadas con rodillas al pecho", "", f"LATISSIMUS ABS_LOWER {PULLDOWN} {BI} ~HIP_FLEXORS", "C"),
    (r"(biceps|narrow).*pull-ups?", "Dominadas para bíceps", "close", f"BICEPS_LONG BICEPS_SHORT ~BRACHIALIS ~LATISSIMUS ~TERES_MAJOR", "C"),
    (r"chin-?up|chin$", "Dominadas supinas", "supine", PULL_UP, "C"),
    (r"pull-?\s?ups?( |$)(?!pulldown)|rope climb|pull up \(neutral", None, "", PULL_UP, "C"),
    (r"straight arm|pushdown \(straight|incline pushdown|extension pullover", "Jalón con brazos rectos", "straight", "LATISSIMUS ~TERES_MAJOR ~TRICEPS_LONG ~CHEST_LOWER", ""),
    (r"pulldown bicep curl", "Curl en polea alta", "", SHORT_CURL, ""),
    (r"triceps pushdown|tricep pushdown|cable pushdown|reverse-grip pushdown|cable rear drive|cable alternate triceps", "Extensión de tríceps en polea alta", "cable", PRESSDOWN, ""),
    (r"pull-?down|full range of motion", "Jalón al pecho", "lateral", PULL_UP, "C"),
    (r"kayak row|twisting pull|swimmer", "Tirón en polea", "cable", f"LATISSIMUS {PULLDOWN} {BI}", "C"),
    (r"squat(ting)? row", "Sentadilla con remo", "", f"{ROWING} {QUADS_HELP} ~GLUTE_MAX", "C"),
    (r"renegade row", "Remo renegado", "", f"{ROWING} {ABS_HELP}", "C"),
    (r"inverted row", "Remo invertido", "", ROWING, "C"),
    (r"pendlay", "Remo Pendlay", "", f"{ROWING} ~ERECTORS", "C"),
    (r"t[- ]bar", "Remo en barra T", "", f"{ROWING} ~ERECTORS", "C"),
    (r"(bent[- ]over|one arm row|alternating row|two arm row).*", "Remo inclinado", "bent", f"{ROWING} ~ERECTORS", "C"),
    (r"incline (bench )?.*row|row on|lying row|side plank with rear", "Remo apoyado en banco", "incline lying", ROWING, "C"),
    (r"high row", "Remo alto", "", f"LATISSIMUS {ROWING.replace('~LATISSIMUS ', '')}", "C"),
    (r"\brow\b|archer$|london bridge", "Remo", "", ROWING, "C"),
    (r"shrug", "Encogimientos", "", f"TRAPS_UPPER ~TRAPS_MIDDLE {GRIP}", ""),
    (r"sumo high pull", "Tirón alto sumo", "", f"TRAPS_UPPER {TRAPS_HELP} ~GLUTE_MAX {QUADS_HELP} ~DELT_SIDE", "C"),
    (r"(back |hyper|weighted hyper)extension|exercise ball (hug|prone leg)|lower back curl", "Extensiones de espalda", "", f"ERECTORS ~GLUTE_MAX {HAMS_HELP}", ""),
    (r"(medicine ball )?overhead slam|slam|sledge hammer|overhead throw", "Golpe al suelo", "", f"{CORE} ~LATISSIMUS ~DELT_FRONT", "C"),
    # --- piernas
    (r"squat to overhead reach|posterior step", "Sentadilla con brazos arriba", "", LEGS, "C"),
    (r"turkish get up", "Levantamiento turco", "", f"DELT_FRONT ~DELT_SIDE ~GLUTE_MAX {QUADS_HELP} {ABS_HELP} ~EXTERNAL_OBLIQUE", "C"),
    (r"biceps curl squat|curl squat|bicep curl lunge|lunge with bicep curl|step up single leg balance", "Curl con sentadilla o zancada", "", f"{CURL} {QUADS_HELP} ~GLUTE_MAX", "C"),
    (r"forward lunge triceps", "Zancada con extensión de tríceps", "", f"{OVERHEAD} {QUADS_HELP} ~GLUTE_MAX", "C"),
    (r"romanian|stiff[- ]leg(ged)? deadlift|straight (leg|back).*deadlift", "Peso muerto rumano", "straight", RDL, "C"),
    (r"single leg deadlift", "Peso muerto a una pierna", "oneleg", f"{RDL} ~GLUTE_MED", "C"),
    (r"sumo deadlift", "Peso muerto sumo", "", f"{HINGE} {QUADS_HELP} ~ADDUCTOR_GROUP {TRAPS_HELP} {GRIP}", "C"),
    (r"rack pull", "Peso muerto parcial en rack", "", f"{HINGE} ~LATISSIMUS {TRAPS_HELP} {GRIP}", "C"),
    (r"deadlift", "Peso muerto", "", f"{HINGE} {QUADS_HELP} ~LATISSIMUS {TRAPS_HELP} {GRIP}", "C"),
    (r"good morning", "Buenos días", "", RDL, "C"),
    (r"pull[- ]through", "Tirón entre las piernas", "", HINGE, "C"),
    (r"swing", "Balanceo", "", f"{HINGE} ~DELT_FRONT", "C"),
    (r"clean", "Cargada", "", f"{CLEAN} {GRIP}", "C"),
    (r"sissy squat", "Sentadilla sissy", "", "RECTUS_FEMORIS VASTUS_LATERALIS VASTUS_MEDIALIS", ""),
    (r"pistol|single leg squat|one leg squat", "Sentadilla a una pierna", "oneleg", LEGS, "C"),
    (r"split squat|bulgarian", "Sentadilla dividida", "", LEGS, "C"),
    (r"jump squat|squat jump|plyo squat|kneeling jump|lunge with jump|semi squat jump|drop jump|jump.*lunge", "Sentadilla con salto", "", JUMP, "C"),
    (r"box jump|backward jump|forward jump|jump down", "Saltos", "jump", JUMP, "C"),
    (r"overhead squat", "Sentadilla con barra arriba", "behind", f"{LEGS} ~DELT_FRONT ~ERECTORS {ABS_HELP}", "C"),
    (r"front (chest )?squat|front squat", "Sentadilla frontal", "", f"{LEGS} {ABS_HELP}", "C"),
    (r"hack squat", "Sentadilla hack", "", LEGS, "C"),
    (r"zercher", "Sentadilla Zercher", "", f"{LEGS} {ABS_HELP} ~ERECTORS", "C"),
    (r"goblet", "Sentadilla goblet", "", f"{LEGS} {ABS_HELP}", "C"),
    (r"(sumo|wide|jefferson|potty) squat", "Sentadilla abierta", "wide", f"{LEGS} ~ADDUCTOR_GROUP", "C"),
    (r"squat", "Sentadilla", "", LEGS, "C"),
    (r"leg press|leg wide press", "Prensa de piernas", "", LEGS, "C"),
    (r"seated.*calf raise|calf raise.*seated|seated calf", "Gemelos sentado", "seated", "SOLEUS ~CALF_INNER ~CALF_OUTER", ""),
    (r"reverse calf|toe raise", "Elevación de puntas", "reverse", "", ""),
    (r"calf raise|rotary calf|standing calves$|calf raises", "Elevación de gemelos", "", CALF, ""),
    (r"leg extension", "Extensión de cuádriceps", "", "RECTUS_FEMORIS VASTUS_LATERALIS VASTUS_MEDIALIS", ""),
    (r"step[- ]up", "Subidas al cajón", "", LEGS, "C"),
    (r"lunge", "Zancadas", "", LEGS, "C"),
    (r"leg curl|femoral|glute-ham|hamstring curl|single leg curl|platform slide|prone hamstring", "Curl femoral", "", f"{HAMS} ~CALF_INNER ~CALF_OUTER", ""),
    (r"hip thrust", "Empuje de cadera", "", f"GLUTE_MAX {HAMS_HELP}", ""),
    (r"bridge with|glute bridge|low glute|hip lift|pelvic tilt into|rear decline bridge|side bridge hip|bridge$", "Puente de glúteos", "", f"GLUTE_MAX {HAMS_HELP}", ""),
    (r"hip extension|reverse hyper|leg kick|donkey kick", "Extensión de cadera", "", f"GLUTE_MAX {HAMS_HELP}", ""),
    (r"flutter kicks", "Patadas de aleteo", "", f"GLUTE_MAX {HAMS_HELP}", ""),
    (r"hip adduction", "Aducción de cadera", "", "ADDUCTOR_GROUP", ""),
    (r"hip abduction|hip abductor|monster walk|hip internal rotation", "Abducción de cadera", "", "GLUTE_MED TENSOR_FASCIAE", ""),
    (r"tire flip", "Voltear la rueda", "", f"{HINGE} {QUADS_HELP} {TRAPS_HELP} ~CHEST_MIDDLE {TRI} {GRIP}", "C"),
    (r"farmers walk", "Paseo del granjero", "", f"WRIST_FLEXORS {TRAPS_HELP} {ABS_HELP} ~GLUTE_MAX {QUADS_HELP}", "C"),
    (r"march sit", "Marcha en sentadilla contra la pared", "", LEGS, "C"),
    # --- brazos
    (r"reverse wrist curl|back wrist curl|palms down wrist", None, "", "WRIST_EXTENSORS", ""),
    (r"wrist curl|finger curl", "Curl de muñeca", "over", "WRIST_FLEXORS", ""),
    (r"pronation|supination|one arm rotate|wrist circles", "Giro de antebrazo", "lying", "WRIST_FLEXORS WRIST_EXTENSORS", ""),
    (r"hand squeeze|gripper", "Apretón de mano", "", "WRIST_FLEXORS", ""),
    (r"wrist roller", "Rodillo de muñeca", "", "WRIST_FLEXORS WRIST_EXTENSORS ~BRACHIORADIALIS", ""),
    (r"zottman", "Curl Zottman", "", "BICEPS_LONG BICEPS_SHORT ~BRACHIALIS ~BRACHIORADIALIS ~WRIST_EXTENSORS", ""),
    (r"reverse.*(curl|preacher)|curl reverse|reverse grip (biceps )?curl", "Curl inverso", "reverse", "BRACHIALIS ~BICEPS_LONG ~BICEPS_SHORT ~BRACHIORADIALIS ~WRIST_EXTENSORS", ""),
    (r"hammer.*preacher|preacher hammer|hammer grip preacher", "Curl martillo en banco predicador", "neutral", "BRACHIALIS BICEPS_SHORT ~BICEPS_LONG ~BRACHIORADIALIS", ""),
    (r"hammer curl", "Curl martillo", "", HAMMER, ""),
    (r"preacher", "Curl predicador", "", SHORT_CURL, ""),
    (r"concentration (extension|curl)", "Curl concentrado", "", SHORT_CURL, ""),
    (r"spider|prone incline|one arm prone|high curl", "Curl araña", "incline prone", SHORT_CURL, ""),
    (r"drag curl", "Curl arrastrado", "", "BICEPS_LONG ~BICEPS_SHORT ~BRACHIALIS", ""),
    (r"overhead (biceps )?curl", "Curl con brazos arriba", "behind", SHORT_CURL, ""),
    (r"incline.*curl", "Curl inclinado", "incline", "BICEPS_LONG ~BICEPS_SHORT ~BRACHIALIS", ""),
    (r"\bcurls?\b|arm blaster", "Curl de bíceps", "", CURL, ""),
    (r"kickback", "Patada de tríceps", "bent", "TRICEPS_LATERAL TRICEPS_LONG ~TRICEPS_MEDIAL", ""),
    (r"skull|lying.*(extension|press)|incline.*extension|decline.*extension|decline close grip face|supine triceps|back of the head|floor tricep|bench extension", "Press francés", "lying", SKULL, ""),
    (r"(overhead|seated|standing|french|behind neck|one arm|high pulley|kneeling|incline).*(tricep|extension|french press)|french press", "Extensión de tríceps sobre la cabeza", "behind", OVERHEAD, ""),
    (r"dips? |dips?$|body-up|stalder", "Fondos", "", f"{PRESSDOWN} ~CHEST_LOWER {SHOULDER}", "C"),
    (r"tate press", "Press Tate", "", "TRICEPS_MEDIAL TRICEPS_LATERAL ~TRICEPS_LONG", ""),
    (r"triceps|tricep", "Extensión de tríceps", "", PRESSDOWN, ""),
    # --- abdomen
    (r"pallof", "Press Pallof", "", OBLIQUES, ""),
    (r"side (plank|bridge)|flag$", "Plancha lateral", "", OBLIQUES, ""),
    (r"side bend", "Flexión lateral", "", OBLIQUES, ""),
    (r"windmill", "Molino", "", f"{OBLIQUES} ~DELT_SIDE ~GLUTE_MAX", "C"),
    (r"russian twist|twist|landmine 180|judo flip|spell caster|figure 8|cable twist", "Giro de torso", "twist", OBLIQUES, ""),
    (r"oblique|side crunch|heel touch|cross body crunch|elbow[- ]to[- ]knee|knee touch|bicycle|air bike|side hip", "Crunch oblicuo", "", OBLIQUES, ""),
    (r"standing lift|toe touch", "Toque cruzado", "", OBLIQUES, ""),
    (r"roll(er)?-?out|wheel|fallout|body saw", "Rueda abdominal", "", f"{CORE} ~LATISSIMUS ~DELT_FRONT", ""),
    (r"mountain climber", "Escaladores", "", f"{CORE} ~HIP_FLEXORS {QUADS_HELP}", "C"),
    (r"plank|planche|maltese|dead bug|front lever|l-sit|v-sit|spider crawl|inchworm|shoulder tap", "Plancha", "", f"{CORE} ~EXTERNAL_OBLIQUE", ""),
    (r"hanging|captains chair|vertical leg raise|arm slingers", "Elevación de piernas colgado", "", f"{LEG_RAISE} ~EXTERNAL_OBLIQUE", ""),
    (r"leg raise|leg-hip|leg hip|leg pull|pull-in|bottoms-up|butt-ups|hip raise|cocoons|throw down|kick out sit", "Elevación de piernas", "lying", LEG_RAISE, ""),
    (r"reverse crunch|tuck crunch|pelvic tilt", "Crunch inverso", "reverse", "ABS_LOWER ~ABS_UPPER ~HIP_FLEXORS", ""),
    (r"v-up|jack ?knife|otis|sit-?up|sit up|wind sprints", "Abdominales completos", "", f"{CRUNCH} ~HIP_FLEXORS", ""),
    (r"crunch|curl-up", "Crunch", "", CRUNCH, ""),
    # --- cardio
    (r"burpee", "Burpees", "", f"{CARDIO} ~CHEST_MIDDLE ~DELT_FRONT {ABS_HELP}", "C"),
    (r"ski ergometer", "Remo de esquí", "", f"LATISSIMUS TRICEPS_LONG ~DELT_REAR {ABS_HELP}", "C"),
]
# Los que no se reconocen por el nombre, o salen mal: id → (nombre en español, partes, C si es compuesto)
OWN = {
    "3213": ("Toque de puntas de lado a lado", OBLIQUES, ""), "3645": ("Puente de glúteos con una pierna estirada", f"GLUTE_MAX {HAMS_HELP}", ""),
    "3642": ("Zancada con estiramiento con peso", LEGS, "C"), "1468": ("Cangrejo tocando el pie", f"{CORE} ~GLUTE_MAX {TRI}", "C"),
    "1364": ("Báscula de cadera de pie", "ABS_LOWER ~ABS_UPPER", ""),
    "0020": ("Equilibrio en tabla", "SOLEUS ~CALF_INNER ~CALF_OUTER", ""), "0058": ("Empuje de cadera acostado con barra", f"GLUTE_MAX {HAMS_HELP}", ""),
    "0096": ("Flexión lateral con barra a un lado", OBLIQUES, ""), "0684": ("Correr en cinta", CARDIO, ""), "0685": ("Correr", CARDIO, ""),
    "0798": ("Bicicleta estática", CARDIO, ""), "1265": ("Press inclinado a una mano en polea", f"{INCLINE} {SHOULDER} {TRI}", "C"),
    "1332": ("Elevación alterna de brazos sobre pelota", "ERECTORS ~TRAPS_LOWER ~DELT_REAR", ""), "1416": ("Giro de cadera boca abajo en pelota", "GLUTE_MAX ~EXTERNAL_OBLIQUE", ""),
    "2138": ("Bicicleta estática a ritmo alto", CARDIO, ""), "2139": ("Bicicleta de brazos", f"~DELT_FRONT ~CHEST_MIDDLE ~LATISSIMUS {BI} {TRI}", ""),
    "2141": ("Elíptica", CARDIO, ""), "2311": ("Escaladora", CARDIO, ""), "2331": ("Elíptica sentado", CARDIO, ""), "2612": ("Saltar la cuerda", CARDIO, ""),
    "3219": ("Saltos de tijera", CARDIO, ""), "3220": ("Saltos abriendo y cerrando", CARDIO, ""), "3221": ("Medias sentadillas rápidas", CARDIO, ""),
    "3223": ("Saltos en estrella", CARDIO, ""), "3224": ("Jumping jacks", f"{CARDIO} ~DELT_SIDE", ""), "3360": ("Caminata del oso", f"{CARDIO} ~DELT_FRONT {ABS_HELP}", "C"),
    "3361": ("Saltos de patinador", f"{CARDIO} ~GLUTE_MED", ""), "3552": ("Pies rápidos", CARDIO, ""), "3636": ("Rodillas arriba contra la pared", f"{CARDIO} ~HIP_FLEXORS", ""),
    "3637": ("Carrera con manos en ruedas", f"{CARDIO} {ABS_HELP}", "C"), "3638": ("Flexión y carrera", f"{CARDIO} ~CHEST_MIDDLE {TRI}", "C"), "3656": ("Carrera de paso corto", CARDIO, ""),
    "3666": ("Caminar en cinta inclinada", CARDIO, ""), "3671": ("Paso de esquí", CARDIO, ""), "3672": ("Paso adelante y atrás", CARDIO, ""),
    "0029": ("Sentadilla frontal con agarre de cargada", f"{LEGS} {ABS_HELP}", "C"), "0709": ("Elevación lateral de cadera en paralelas", OBLIQUES, ""),
    "3664": ("Plancha lateral con pájaro", f"EXTERNAL_OBLIQUE DELT_REAR ~RHOMBOIDS {ABS_HELP}", "C"), "3433": ("Patadas de nadador", f"GLUTE_MAX ~ERECTORS {HAMS_HELP}", ""),
    "0152": ("Extensión de tríceps concentrada en polea", PRESSDOWN, ""), "0191": ("Cruce a una mano inclinado en polea", "CHEST_LOWER CHEST_MIDDLE ~DELT_FRONT", ""),
    "3769": ("Zancada cruzada", f"{LEGS} ~GLUTE_MED", "C"), "2466": ("Escaladores cruzados", f"{OBLIQUES} ~HIP_FLEXORS", "C"), "0555": ("Patada al frente desde el suelo", "ABS_LOWER ~ABS_UPPER ~HIP_FLEXORS", ""),
    "3655": ("Zancadas con rodilla arriba", LEGS, "C"), "3582": ("Zancadas con salto", JUMP, "C"), "1472": ("Salto adelante", JUMP, "C"), "1473": ("Salto atrás", JUMP, "C"),
    "0232": ("Curl en polea alta de pie con cuerda", SHORT_CURL, ""), "1644": ("Curl en cuclillas en polea", CURL, ""), "1385": ("Gemelos en prensa sentado", CALF, ""),
    "0984": ("Rotación interna de cadera acostado con banda", "GLUTE_MED TENSOR_FASCIAE", ""), "0996": ("Rotación interna de cadera sentado con banda", "GLUTE_MED TENSOR_FASCIAE", ""),
    "0980": ("Extensión de cadera inclinado con banda", f"GLUTE_MAX {HAMS_HELP}", ""), "1775": ("Plancha lateral con aducción", "ADDUCTOR_GROUP ~EXTERNAL_OBLIQUE", ""),
    "0035": ("Press francés declinado con barra", SKULL, ""), "0448": ("Press francés declinado con barra Z", SKULL, ""),
    "1730": ("Patada de tríceps alternando sentado con mancuernas", KICKBACK, ""), "1737": ("Patada de tríceps sentado con mancuernas", KICKBACK, ""),
    "1740": ("Patada de tríceps a una mano de pie con mancuerna", KICKBACK, ""), "1741": ("Patada de tríceps de pie con mancuernas", KICKBACK, ""),
    "0457": ("Abdominales con piernas rectas arriba", f"{CRUNCH} ~HIP_FLEXORS", ""), "3639": ("Giro de cadera acostado", OBLIQUES, ""),
    "0276": ("Bicho muerto", f"{CORE}", ""), "0678": ("Dominadas alternando pecho y nuca", PULL_UP, "C"),
}
# Los que por las reglas se llamarían igual que otro sin ser lo mismo. Los que sigan chocando después son el mismo ejercicio
NAMES = {
    "0422": "Curl a una mano sobre banco inclinado con mancuerna", "1680": "Curl a una mano sobre banco inclinado con mancuerna", "0680": "Subir la cuerda",
    "0001": "Abdominales a tres cuartos", "0456": "Abdominales con piernas dobladas arriba", "0507": "Navaja abdominal", "0508": "Abdominales Janda",
    "0858": "Abdominales con rodillas alternas", "3201": "Abdominales a un cuarto", "3202": "Medios abdominales", "3203": "Medios abdominales con manos tras la nuca", "3204": "Abdominales con brazos arriba",
    "3679": "Abdominales con brazos en el pecho", "0981": "Navaja abdominal con banda", "0992": "Abdominales empujando la banda", "1014": "Abdominales en V con banda", "0628": "Caminata lateral con banda",
    "0179": "Cruce de poleas desde abajo", "1270": "Cruce de poleas para pecho superior", "0115": "Buenos días con piernas rectas con barra", "0501": "Burpees con salto de tijera", "0648": "Cargada de potencia con barra",
    "0525": "Cargada con kettlebell boca abajo", "0552": "Cargada con dos kettlebells", "0526": "Cargada alternando con dos kettlebells", "0188": "Cruce de poleas a media altura", "1269": "Cruce de poleas con el torso recto",
    "0267": "Crunch con brazos arriba", "0469": "Crunch con pies juntos", "0634": "Crunch negativo", "2429": "Crunch de rana", "0272": "Crunch en pelota con brazos estirados", "0871": "Crunch con rodillas al pecho",
    "3147": "Báscula de cadera en el suelo", "0003": "Bicicleta abdominal", "0262": "Crunch cruzado", "0443": "Codo a la rodilla", "3640": "Crunch tocando las rodillas", "2294": "Curl Zottman en banco predicador con mancuernas",
    "1664": "Curl de bíceps con codos altos con mancuernas", "1651": "Zancada con curl y balanceo con mancuernas", "1655": "Sentadilla con curl con mancuernas", "1658": "Zancada con curl con mancuernas",
    "5201": "Curl de camarero con mancuerna", "2321": "Curl de bíceps hacia adentro de pie con mancuernas", "0393": "Curl de bíceps hacia adentro sentado con mancuernas", "0367": "Curl de muñeca a una mano sobre un banco",
    "0455": "Curl de dedos con barra", "1437": "Curl de dedos con mancuernas", "0369": "Curl de muñeca sobre un banco con mancuernas", "3193": "Elevación de glúteo e isquios", "0322": "Curl inclinado hacia adentro con mancuernas",
    "1414": "Curl predicador inverso a una mano con mancuerna", "1667": "Curl araña inverso a una mano con mancuerna", "1635": "Curl predicador inverso a una mano en polea", "0452": "Curl predicador inverso con barra Z",
    "0081": "Curl predicador inverso con barra", "0384": "Curl predicador inverso con mancuernas", "1675": "Curl araña inverso con mancuernas", "0209": "Curl predicador inverso en polea", "0298": "Curl martillo cruzado con mancuernas",
    "0466": "Dominadas al esternón", "0720": "Dominadas de lado a lado", "0284": "Gemelos de burro", "1253": "Gemelos de burro en máquina", "2315": "Gemelos en máquina giratoria", "3240": "Gemelos contra la pared con pelota entre rodillas",
    "3241": "Gemelos contra la pared con pelota entre tobillos", "1382": "Gemelos contra la pared con pelota", "1490": "Gemelos en un escalón", "1373": "Gemelos de pie sin peso", "0111": "Gemelos con balanceo con barra",
    "0742": "Gemelos en prensa inclinada de frente", "1383": "Gemelos en máquina hack", "0138": "Elevación de cadera con piernas arriba", "0260": "Crunch de capullo", "0484": "Elevación de cadera con rodillas dobladas",
    "0865": "Elevación de piernas y cadera", "0870": "Elevación de glúteos en plancha", "0473": "Elevación de piernas rectas a la barra", "0474": "Elevación de cadera con piernas rectas colgado", "0475": "Elevación de piernas rectas colgado",
    "0826": "Elevación de rodillas en paralelas", "1764": "Elevación de cadera colgado", "2333": "Elevación de piernas rectas en correas", "2355": "Elevación de rodillas en correas", "2963": "Elevación de piernas rectas en silla romana",
    "0010": "Elevación de rodillas colgado con empujón", "0011": "Elevación de rodillas colgado con ayuda", "0012": "Elevación de piernas con empujón a los lados", "0013": "Elevación de piernas con empujón", "0570": "Rodillas al pecho en banco",
    "0600": "Crunch con elevación de piernas en máquina", "1396": "Elevación de puntas en multipower de pie", "0100": "Elevación frontal de esquiador con barra", "0356": "Elevación lateral a una mano con apoyo", "0311": "Elevación en el plano de la escápula con mancuernas",
    "2317": "Elevación lateral con codos doblados sentado", "0332": "Cruz de hierro con mancuernas", "0580": "Encogimientos sin agarre en máquina", "0746": "Encogimientos tras la espalda en multipower", "1352": "Curl de espalda baja",
    "1333": "Extensiones de espalda en pelota con brazos estirados", "1335": "Extensiones de espalda en pelota sin rodillas", "1336": "Extensiones de espalda en pelota con giro", "0258": "Flexiones en reloj", "0642": "Flexiones con patada afuera",
    "0661": "Flexiones con patada adentro", "0717": "Flexiones de lado", "0778": "Flexiones de araña", "0803": "Flexiones de Superman", "3294": "Flexiones de arquero", "1274": "Flexiones profundas", "0666": "Flexiones levantando un brazo",
    "0283": "Flexiones en diamante", "1421": "Flexiones bajando a los antebrazos", "1467": "Flexiones sobre los antebrazos", "0658": "Flexiones contra la pared", "0659": "Flexiones contra la pared", "3785": "Flexiones con manos en un cajón",
    "3216": "Flexiones tocando el pecho", "0699": "Flexiones tocando el hombro", "3662": "Flexiones de pica a cobra", "3217": "Flexiones hindúes", "3145": "Flexiones plus", "1273": "Flexiones con palmada", "1275": "Flexiones con caída",
    "0129": "Fondos en banco con rodillas dobladas", "0137": "Fondos en el suelo con antebrazos", "0591": "Fondos agarre prono en máquina", "0672": "Fondos inversos", "0677": "Fondos en anillas", "1753": "Fondos entre tres bancos",
    "3287": "Fondos de codos", "3289": "Fondos imposibles", "3291": "Press Stalder", "0830": "Fondos en banco con lastre", "1754": "Fondos entre tres bancos con lastre", "0813": "Fondos entre dos bancos", "0349": "Giro de antebrazo hacia arriba con mancuernas",
    "0845": "Giro ruso con piernas arriba con peso", "0846": "Giro ruso con peso", "0687": "Giro ruso", "2371": "Giro ruso con peso", "0862": "Leñador en polea", "1353": "Lanzamiento por encima de la cabeza con balón", "3117": "Jalón cerrado con banda fija atrás",
    "3116": "Jalón supino con banda fija atrás", "2330": "Jalón al pecho con recorrido completo en polea", "0517": "Molino avanzado con kettlebell", "0530": "Molino con dos kettlebells", "0558": "Muscle-up con impulso", "1401": "Muscle-up en barra vertical",
    "1303": "Pase de pecho desde tres apoyos", "1304": "Pases de pecho seguidos", "1312": "Pase de pecho con carrera", "2805": "Peso muerto a una pierna con apoyo", "0116": "Peso muerto con piernas rígidas con barra",
    "0432": "Peso muerto con piernas rígidas con mancuernas", "1471": "Gusano", "3298": "Plancha completa con piernas abiertas", "3299": "Plancha completa en el aire", "3300": "Plancha inclinada al frente", "3301": "Plancha de rana", "3314": "Maltesa con piernas abiertas",
    "3315": "Maltesa", "3663": "Plancha inversa con pierna arriba", "3665": "Plancha señalando al frente", "3699": "Plancha tocando los hombros", "3419": "L-sit en el suelo", "3420": "V-sit en el suelo", "1015": "Press Pallof vertical con banda",
    "0052": "Press JM con barra", "0450": "Press JM con barra Z", "1751": "Press desde los topes con barra", "2187": "Press cerrado agarre supino con barra", "0352": "Press de banca agarre neutro con mancuernas", "0338": "Press de codos acostado con mancuernas",
    "1626": "Press cerrado declinado supino en multipower", "0538": "Envión a una mano con kettlebell", "0527": "Envión con dos kettlebells", "0340": "Press martillo acostado con mancuernas", "1624": "Press de banca agarre supino con mancuernas",
    "0587": "Press militar en máquina", "0547": "Press en balancín con kettlebell", "0303": "Press martillo declinado con mancuernas", "0531": "Press en el suelo con recorrido largo con kettlebell", "0060": "Rompecráneos con barra",
    "1720": "Press francés detrás de la cabeza con barra", "0337": "Press francés cruzando la cara con mancuernas", "0321": "Press martillo inclinado con mancuernas", "1619": "Press martillo inclinado a una mano con mancuerna",
    "1621": "Press martillo a una mano en pelota", "1620": "Press martillo inclinado a una mano en pelota", "1618": "Press martillo inclinado en pelota", "1422": "Báscula de cadera a puente", "3561": "Puente de glúteos marchando",
    "0288": "Pullover en círculo con mancuernas", "0433": "Pullover con brazos rectos con mancuerna", "1316": "Pullover con codos doblados con barra", "0076": "Remo para deltoides posterior con barra", "0377": "Remo para deltoides posterior con mancuernas",
    "0202": "Remo para deltoides posterior en polea", "1328": "Remo para deltoides posterior acostado", "0379": "Pájaros con la cabeza apoyada con mancuernas", "0386": "Pájaros con giro con mancuernas", "3542": "Elevación en T en banco inclinado con mancuernas",
    "0248": "Remo acostado con barra curva", "3669": "Arquero de pie", "1349": "Remo en barra T agarre inverso", "1319": "Remo con giro de palma en polea", "1324": "Remo a la parte alta en polea", "0589": "Remo inclinado a una mano en máquina",
    "0574": "Remo inclinado en máquina", "1329": "Remo inclinado con giro de palma con mancuernas", "2300": "Remo invertido con rodillas dobladas", "0239": "Remo sentado con espalda recta en polea", "1320": "Remo sentado cruzado con cuerda",
    "1321": "Remo sentado con polea alta con cuerda", "1545": "Sentadilla Zercher completa con barra", "1759": "Sentadilla pistola", "3132": "Sentadilla profunda con apoyo", "3119": "Sentadilla profunda", "0051": "Sentadilla Jefferson con barra",
    "0101": "Sentadilla rápida con barra", "1435": "Sentadilla barra baja", "1436": "Sentadilla barra alta", "3194": "Sentadilla Frankenstein con barra", "1687": "Paso atrás con brazos arriba", "2803": "Sentadilla con apoyo con mancuernas",
    "3222": "Media sentadilla con salto", "3543": "Sentadilla con caída y salto", "0750": "Sentadilla en silla en multipower", "1434": "Sentadilla barra baja en multipower", "0039": "Sentadilla frontal al pecho con barra", "2796": "Subida al cajón con zancada con mancuernas",
    "2464": "Remo de kayak en polea", "3470": "Zancada al frente", "1460": "Zancadas caminando", "3635": "Zancada con peso contrario con mancuerna", "0816": "Extensión de tríceps con el propio peso",
}
# De qué va cada estiramiento
STRETCH = r"exercise ball back stretch|stretch|ball hug|pose|sphinx|upward facing|hug knees|circles knee|ankle circles|world greatest|roller (hip|back|side|seated)|spine twist|basic toe|toe touch$|dynamic chest|back pec|one arm against wall|standing pelvic tilt|exercise ball lat"
# id → (nombre, músculo que se estira si el servidor lo dice mal)
STRETCHES = {
    "0257": ("Círculos de rodillas", ""), "0613": ("Estiramiento de cuádriceps de lado", ""), "0643": ("Estiramiento de tríceps sobre la cabeza", ""),
    "0669": ("Estiramiento de deltoides posterior", ""), "0690": ("Estiramiento de espalda baja sentado", "Spine"), "0716": ("Estiramiento de cuello empujando de lado", ""),
    "0721": ("Estiramiento de muñeca de lado", ""), "0794": ("Estiramiento lateral de pie", ""), "0817": ("Estiramiento de tríceps", ""),
    "1167": ("Estiramiento dinámico de pecho", ""), "1259": ("Estiramiento de pecho con manos tras la cabeza", ""), "1271": ("Estiramiento de pecho y hombro", ""),
    "1272": ("Estiramiento de pecho en pelota", ""), "1338": ("Abrazo a la pelota", ""), "1339": ("Estiramiento de dorsales con pelota", ""),
    "1341": ("Estiramiento de espalda baja en pelota", "Spine"), "1342": ("Estiramiento de dorsales de lado en pelota", ""), "1346": ("Estiramiento de dorsales de rodillas", ""),
    "1355": ("Estiramiento de dorsales contra la pared", ""), "1358": ("Estiramiento de costado en el suelo", ""), "1362": ("Esfinge", ""), "1363": ("Estiramiento de columna", ""),
    "1365": ("Estiramiento de espalda alta", ""), "1366": ("Perro boca arriba", ""), "1368": ("Círculos de tobillo", ""), "1377": ("Estiramiento de gemelos contra la pared", ""),
    "1378": ("Estiramiento de gemelos con cuerda", ""), "1388": ("Estiramiento de peroneos", ""), "1389": ("Estiramiento de tibial posterior", ""), "1390": ("Estiramiento de gemelos sentado", ""),
    "1398": ("Estiramiento de gemelos de pie", ""), "1403": ("Estiramiento de cuello de lado", ""), "1405": ("Estiramiento de espalda y pecho", ""),
    "1407": ("Estiramiento de gemelos empujando la pared", ""), "1418": ("Rodillas al pecho", ""), "1419": ("Estiramiento en cruz", ""), "1424": ("Estiramiento de glúteos sentado", ""),
    "1494": ("Mariposa", ""), "1511": ("Estiramiento de isquios", ""), "1512": ("Estiramiento de cuádriceps a cuatro patas", ""), "1548": ("Estiramiento de pierna en silla", "Hamstrings"),
    "1559": ("Estiramiento de flexores de cadera en pelota", "Quads"), "1560": ("Estiramiento de isquios sentado en pelota", ""), "1564": ("Estiramiento de flexores de cadera y cuádriceps", ""),
    "1576": ("Estiramiento de isquios con pierna arriba", ""), "1582": ("Estiramiento de isquios con cuerda", ""), "1585": ("Estiramiento del corredor", ""),
    "1587": ("Piernas abiertas sentado", "Adductors"), "1599": ("Estiramiento de isquios y gemelos con correa", ""), "1604": ("El mejor estiramiento del mundo", ""),
    "1708": ("Estiramiento de gemelos con ayuda", ""), "1709": ("Estiramiento de glúteos con ayuda", ""), "1710": ("Estiramiento de glúteos y piriforme con ayuda", ""),
    "1712": ("Estiramiento de aductores con ayuda", ""), "1713": ("Estiramiento de cuádriceps con ayuda", ""), "1714": ("Estiramiento de recto femoral con ayuda", "Quads"),
    "1716": ("Estiramiento de pecho con ayuda en pelota", ""), "1745": ("Estiramiento de tríceps en pelota", ""), "2202": ("Rodillo en la cadera", ""),
    "2203": ("Rodillo en el pecho y el hombro", ""), "2205": ("Rodillo en la cadera y el dorsal", ""), "2207": ("Rodillo en los dorsales", ""), "2208": ("Rodillo en la espalda", ""),
    "2209": ("Rodillo en el pecho y el hombro a una pierna", ""), "2329": ("Giro de columna", ""), "2567": ("Estiramiento de piriforme sentado", ""),
    "2571": ("Rana balanceándose", "Adductors"), "3212": ("Tocar las puntas de los pies", "Hamstrings"), "3214": ("Tocar las puntas en círculo con brazos abiertos", "Hamstrings"),
    "3215": ("Tocar las puntas en círculo con manos cruzadas", "Hamstrings"), "3218": ("Tocar las puntas en círculo con manos juntas", "Hamstrings"), "3231": ("Tocar las dos puntas", "Hamstrings"),
}

# Lo que se añade al nombre, en este orden: (clave, en el nombre inglés, en español)
DETAILS = [
    ("supine", r"underhand|reverse[- ]grip|supinated|palms? up", "agarre supino"),
    ("neutral", r"neutral|palms?[- ]in|parallel grip|narrow parallel|hammer grip", "agarre neutro"),
    ("close", r"close[- ]grip|narrow|closer", "agarre cerrado"), ("wide", r"wide[- ]grip|wide", "agarre ancho"), ("mixed", r"mixed grip", "agarre mixto"),
    ("onearm", r"one[- ]arm|single[- ]arm|one hand|unilateral", "a una mano"), ("oneleg", r"one[- ]leg|single[- ]leg|one legged|one leg", "a una pierna"),
    ("alternate", r"alternat|seesaw", "alternando"), ("rear", r"\brear\b", "hacia atrás"),
    ("seated", r"seated|sitted", "sentado"), ("standing", r"standing", "de pie"), ("kneeling", r"kneeling|on knees", "de rodillas"),
    ("prone", r"prone", "boca abajo"), ("lying", r"lying|supine", "acostado"), ("incline", r"incline", "en banco inclinado"), ("decline", r"decline", "en banco declinado"),
    ("behind", r"behind", "por detrás"), ("over", r"over (a )?bench|over incline bench", "sobre un banco"), ("floor", r"floor", "en el suelo"),
    ("bench", r"\bon bench|from bench|with bench|\bbench (front |)squat|flat bench|bench leg|between benches", "en banco"),
    ("ball", r"exercise ball|stability ball", "en pelota"), ("bosu", r"bosu", "en bosu"), ("suspended", r"suspended|with straps", "en suspensión"),
    ("rope", r"\brope\b", "con cuerda"), ("vbar", r"v-bar", "con barra en V"), ("towel", r"towel", "con toalla"), ("blaster", r"arm blaster", "con soporte de brazos"),
    ("twist", r"twist", "con giro"), ("legup", r"leg raised", "con una pierna arriba"), ("stork", r"stork", "sobre un pie"), ("jump", r"jump", "con salto"),
    ("weighted", r"^weighted", "con lastre"), ("assisted", r"^assisted|self assisted|band assisted|lever assisted", "con ayuda"),
]
EQUIPMENT = {
    "barbell": "con barra", "olympic barbell": "con barra olímpica", "ez barbell": "con barra Z", "trap bar": "con barra hexagonal", "dumbbell": "con mancuernas",
    "kettlebell": "con kettlebell", "cable": "en polea", "leverage machine": "en máquina", "machine": "en máquina", "sled machine": "en máquina inclinada", "smith machine": "en multipower",
    "band": "con banda", "resistance band": "con banda", "medicine ball": "con balón medicinal", "weighted": "con peso", "roller": "con rodillo",
}
# El movimiento con nombre propio según lo que diga el inglés: los que en MOVES van sin nombre
NAMED = [
    (r"arnold", "Press Arnold"), (r"scott press", "Press Scott"), (r"cuban", "Press cubano"), (r"w-press", "Press en W"), (r"skin the cat", "Vuelta en anillas"),
    (r"back lever", "Plancha dorsal"), (r"front lever reps", "Front lever con repeticiones"), (r"front lever", "Front lever"), (r"elevator", "Ascensor en barra"),
    (r"scapular pull-up", "Dominadas escapulares"), (r"scapula dips", "Fondos escapulares"), (r"rope climb", "Subir la cuerda"), (r"archer", "Dominadas de arquero"),
    (r"l-pull", "Dominadas en L"), (r"bench pull-ups", "Dominadas con pies en banco"), (r"wide grip|shoulder grip", "Dominadas"), (r"pull", "Dominadas"),
    (r"wrist", "Curl inverso de muñeca"),
]
VARIANT = re.compile(r"\s*(\(?(fe)?male\)?|v\.? ?\d+|\((back|side) pov\)|\(version[^)]*\))", re.I)


def tidy(name):
    return re.sub(r"\s+", " ", name.lower().replace("\ufffd", "°").replace("yoga", "")).strip()


def name_of(base, said, name, equipment):
    """«Curl de bíceps a una mano, sentado, con mancuerna»: el movimiento y lo que lo distingue."""
    words = []
    for key, pattern, text in DETAILS:
        if key not in said.split() and re.search(pattern, name) and text not in base:
            words.append(text)
    tool = EQUIPMENT.get(equipment, "")
    if tool == "con mancuernas" and "a una mano" in words:
        tool = "con mancuerna"
    if equipment == "medicine ball" and "ball" in name and "medicine" not in name:  # el servidor llama así a la pelota grande
        tool = ""
    if "goblet" in base.lower() and equipment == "dumbbell":
        tool = "con mancuerna"
    holds = [word for word in words if word.startswith("con ") or word in ("en suspensión", "en pelota", "en bosu")]
    others = [word for word in words if word not in holds]
    if tool and "cable" not in said.split() and "machine" not in said.split() and tool.split()[-1] not in base and not (tool == "con peso" and "con lastre" in holds):
        others.append(tool)
    return " ".join([base, *others, *holds])


def classify(it):
    """(nombre en español, músculo que manda, partes, si es compuesto, si es un estiramiento)"""
    name = VARIANT.sub("", tidy(it["name"])).strip()
    if it["id"] in OWN:
        spanish, parts, compound = OWN[it["id"]]
        return spanish, it["target"], expand(parts), bool(compound), False
    if re.search(STRETCH, name):
        spanish, target = STRETCHES[it["id"]]
        return spanish, target or it["target"], "", False, True
    for pattern, spanish, said, parts, compound in MOVES:
        if re.search(pattern, name):
            base = spanish or next(text for key, text in NAMED if re.search(key, name))
            return NAMES.get(it["id"]) or name_of(base, said, name, it["equipment"].lower()), it["target"], expand(parts), bool(compound), False
    return None


# Lo que el servidor llama de otra forma que la app
TARGETS = {"pectorals": "pectorals", "serratus anterior": "pectorals", "levator scapulae": "traps", "cardio": "cardiovascular system", "cardiovascular system": "cardiovascular system"}
# Si un ejercicio de aquí sale en el catálogo propio, manda el propio: este no se lista dos veces
SAME = "scripts/catalogo_gif.txt"


def ours():
    """id del GIF → id de nuestro ejercicio, si enseña ese mismo"""
    lines = [line.split() for line in (ROOT / SAME).read_text(encoding="utf-8").splitlines() if line and line[0] != "#"]
    return {line[1]: "lf_" + re.sub(r"[^a-z0-9]+", "_", line[0].lower()).strip("_") for line in lines if len(line) == 2}


def main():
    folder = Path(sys.argv[1])
    source = [it for path in sorted(folder.glob("en-*.json")) for it in json.loads(path.read_text(encoding="utf-8"))]
    same_as, first, rows, unknown = ours(), {}, [], []
    for it in sorted(source, key=lambda it: it["id"]):
        found = classify(it)
        if not found:
            unknown.append(f"{it['id']} {tidy(it['name'])}")
            continue
        spanish, target, parts, compound, stretch = found
        lead = [part for part in parts.split() if not part.startswith("~")]
        if lead:
            target = MUSCLE_OF_PART[lead[0]]
        elif parts:  # todas las partes acompañan: el que manda es el corazón
            target = "cardiovascular system"
        else:
            target = TARGETS.get(target.lower(), target.lower())
        if parts and lead:  # de otros músculos que no son el principal, todo acompaña
            parts = " ".join(part if part.startswith("~") or MUSCLE_OF_PART[part] == target else "~" + part for part in parts.split())
        row = {"id": it["id"], "es": spanish, "target": target, "parts": parts}
        if compound:
            row["compound"] = True
        if stretch:
            row["stretch"] = True
        twin = same_as.get(it["id"]) or first.get(spanish)
        if twin:
            row["same"] = twin
        else:
            first[spanish] = it["id"]
        rows.append(row)
    if "--ver" in sys.argv:
        names = {it["id"]: tidy(it["name"]) for it in source}
        for row in rows:
            print(row["id"], names[row["id"]], "=>", row["es"], "|", row["target"], "|", row["parts"])
    out = ROOT / "app/src/main/assets/server_exercises.json"
    out.write_text("[\n" + ",\n".join(json.dumps(row, ensure_ascii=False, separators=(",", ":")) for row in rows) + "\n]\n", encoding="utf-8", newline="\n")
    print(f"{len(rows)} reconocidos, {sum('same' in row for row in rows)} repetidos, {len(unknown)} sin reconocer: {'; '.join(unknown)}; {out.stat().st_size // 1024} KB")


if __name__ == "__main__":
    main()
