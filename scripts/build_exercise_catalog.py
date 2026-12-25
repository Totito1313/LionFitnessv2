#!/usr/bin/env python3
"""Genera app/src/main/assets/exercises.json, el catálogo que viene con la app.

    python3 scripts/build_exercise_catalog.py [exercises.json]

Los nombres e indicaciones en español son propios (scripts/catalogo_ejercicios.txt). El músculo, el equipo,
el nivel y las indicaciones en inglés salen de free-exercise-db, cuyos datos son de dominio público
(https://github.com/yuhonas/free-exercise-db). Sus fotos NO lo son: no se usan ni se enlazan.
Sin argumento, lo descarga.
"""
import json
import re
import sys
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SOURCE = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/dist/exercises.json"

# Los músculos, con los nombres que ya usa el resto de la app: (parte del cuerpo, músculo)
MUSCLES = {
    "abdominals": ("waist", "abs"), "abductors": ("upper legs", "abductors"), "adductors": ("upper legs", "adductors"),
    "biceps": ("upper arms", "biceps"), "calves": ("lower legs", "calves"), "chest": ("chest", "pectorals"),
    "forearms": ("lower arms", "forearms"), "glutes": ("upper legs", "glutes"), "hamstrings": ("upper legs", "hamstrings"),
    "lats": ("back", "lats"), "lower back": ("back", "spine"), "middle back": ("back", "upper back"),
    "neck": ("neck", "levator scapulae"), "quadriceps": ("upper legs", "quads"), "shoulders": ("shoulders", "delts"),
    "traps": ("back", "traps"), "triceps": ("upper arms", "triceps"), "obliques": ("waist", "obliques"),
}
# De los que más se notan a los que menos: así se listan los músculos que acompañan
BY_IMPORTANCE = [
    "glutes", "quadriceps", "hamstrings", "chest", "lats", "middle back", "shoulders", "triceps", "biceps", "traps", "lower back",
    "abdominals", "obliques", "adductors", "abductors", "forearms", "neck", "calves",
]
# El original no distingue los oblicuos y en varios ejercicios olvida o exagera músculos: (principal, los que acompañan)
MUSCLES_OF = {
    "Barbell_Deadlift": ("glutes", "hamstrings lower_back quadriceps lats traps forearms"), "Sumo_Deadlift": ("glutes", "quadriceps adductors hamstrings lower_back traps forearms"),
    "Good_Morning": ("hamstrings", "glutes lower_back"), "Romanian_Deadlift": ("hamstrings", "glutes lower_back"),
    "Dumbbell_Flyes": ("chest", "shoulders"), "Flat_Bench_Cable_Flyes": ("chest", "shoulders"), "Butterfly": ("chest", "shoulders"),
    "Band_Assisted_Pull-Up": ("lats", "biceps middle_back forearms"), "Barbell_Shrug": ("traps", "forearms"), "Dumbbell_Shrug": ("traps", "forearms"),
    "Upright_Cable_Row": ("shoulders", "traps"), "Face_Pull": ("shoulders", "middle_back traps"), "Reverse_Flyes": ("shoulders", "middle_back traps"),
    "Reverse_Machine_Flyes": ("shoulders", "middle_back traps"), "Cable_Rear_Delt_Fly": ("shoulders", "middle_back traps"),
    "Side_Lateral_Raise": ("shoulders", "traps"), "Cable_Seated_Lateral_Raise": ("shoulders", "traps"), "Front_Dumbbell_Raise": ("shoulders", "chest"),
    "Front_Plate_Raise": ("shoulders", "chest"), "Svend_Press": ("chest", "shoulders triceps"), "Hammer_Curls": ("biceps", "forearms"),
    "Cable_Hammer_Curls_-_Rope_Attachment": ("biceps", "forearms"), "EZ-Bar_Curl": ("biceps", "forearms"), "Standing_Biceps_Cable_Curl": ("biceps", "forearms"),
    "EZ-Bar_Skullcrusher": ("triceps", ""), "Barbell_Hip_Thrust": ("glutes", "hamstrings quadriceps"), "Barbell_Glute_Bridge": ("glutes", "hamstrings"),
    "Thigh_Adductor": ("adductors", ""), "Monster_Walk": ("abductors", "glutes"), "Weighted_Sissy_Squat": ("quadriceps", ""),
    "Overhead_Squat": ("quadriceps", "glutes shoulders hamstrings lower_back abdominals"), "Goblet_Squat": ("quadriceps", "glutes hamstrings abdominals"),
    "Kettlebell_Pistol_Squat": ("quadriceps", "glutes hamstrings"), "Reverse_Hyperextension": ("glutes", "hamstrings lower_back"),
    "Side_Bridge": ("obliques", "abdominals shoulders"), "Russian_Twist": ("obliques", "abdominals"), "Dumbbell_Side_Bend": ("obliques", "abdominals"),
    "Standing_Cable_Wood_Chop": ("obliques", "abdominals shoulders"), "Pallof_Press": ("obliques", "abdominals"), "Air_Bike": ("abdominals", "obliques"),
    "Plank": ("abdominals", "obliques shoulders"), "Hanging_Leg_Raise": ("abdominals", "obliques forearms"), "Ab_Roller": ("abdominals", "lats shoulders"),
    "One-Arm_Kettlebell_Swings": ("glutes", "hamstrings lower_back shoulders"), "Battling_Ropes": ("shoulders", "forearms abdominals"),
    "Fan_Bike": ("quadriceps", "glutes hamstrings shoulders calves"), "Rowing_Stationary": ("quadriceps", "middle_back lats glutes hamstrings biceps"),
}
# En un remo el trapecio medio junta los omóplatos: el original no lo dice
ROWS = {
    "Bent_Over_Barbell_Row", "Reverse_Grip_Bent-Over_Rows", "T-Bar_Row_with_Handle", "Lying_T-Bar_Row", "One-Arm_Dumbbell_Row", "Dumbbell_Incline_Row",
    "Bent_Over_Two-Dumbbell_Row", "Seated_Cable_Rows", "Smith_Machine_Bent_Over_Row", "Inverted_Row", "Suspended_Row", "One-Arm_Kettlebell_Row",
    "Alternating_Renegade_Row", "Leverage_Iso_Row",
}
# El original exagera las pantorrillas en sentadillas, zancadas y puentes: contarían como media serie en cada una
NO_CALVES = ("Squat", "Lunge", "Leg_Press", "Step_Up", "Bridge", "Swing", "Leg_Curl", "Glute_Ham")
LEVEL_OF = {
    "Pullups": "intermediate", "Chin-Up": "intermediate", "V-Bar_Pullup": "intermediate", "Dips_-_Triceps_Version": "intermediate", "Barbell_Squat": "intermediate",
    "Front_Barbell_Squat": "intermediate", "Zercher_Squats": "intermediate", "Push_Press": "intermediate", "Hanging_Leg_Raise": "intermediate",
    "Weighted_Pull_Ups": "advanced", "Snatch": "expert", "Alternating_Renegade_Row": "intermediate", "Seated_Barbell_Military_Press": "beginner",
}
EQUIPMENT = {
    "barbell": "barbell", "dumbbell": "dumbbell", "cable": "cable", "machine": "leverage machine", "body only": "body weight",
    "kettlebells": "kettlebell", "bands": "band", "e-z curl bar": "ez barbell", "exercise ball": "stability ball",
}
# Lo que el original llama "other", o llama máquina a secas
EQUIPMENT_OF = {
    "Dips_-_Chest_Version": "body weight", "Svend_Press": "plate", "Front_Plate_Raise": "plate", "Trap_Bar_Deadlift": "trap bar",
    "Hyperextensions_Back_Extensions": "body weight", "Weighted_Pull_Ups": "weighted", "Band_Assisted_Pull-Up": "band",
    "Inverted_Row": "body weight", "Suspended_Row": "suspension", "Donkey_Calf_Raises": "leverage machine",
    "Knee_Hip_Raise_On_Parallel_Bars": "body weight", "Ab_Roller": "wheel roller", "Battling_Ropes": "rope", "Rope_Jumping": "rope",
    "Leg_Press": "sled machine", "Calf_Press_On_The_Leg_Press_Machine": "sled machine", "Running_Treadmill": "treadmill",
    "Walking_Treadmill": "treadmill", "Bicycling_Stationary": "stationary bike", "Fan_Bike": "stationary bike",
    "Elliptical_Trainer": "elliptical machine", "Rowing_Stationary": "rowing machine", "Stairmaster": "stepmill machine",
    "Suspended_Push-Up": "suspension", "Inverted_Row_with_Straps": "suspension", "Suspended_Split_Squat": "suspension", "Suspended_Fallout": "suspension",
    "Ring_Dips": "suspension", "Muscle_Up": "body weight", "Gironda_Sternum_Chins": "body weight", "Side_To_Side_Chins": "body weight", "Mixed_Grip_Chin": "body weight",
    "Rope_Climb": "rope", "Weighted_Bench_Dip": "weighted", "Farmers_Walk": "dumbbell", "Wrist_Roller": "plate", "Plate_Pinch": "plate", "Front_Box_Jump": "body weight",
    "Sled_Push": "sled machine", "Tire_Flip": "tire", "Seated_Band_Hamstring_Curl": "band", "Skating": "body weight", "Recumbent_Bike": "stationary bike",
    "Leverage_Shrug": "leverage machine", "Weighted_Ball_Hyperextension": "weighted", "Weighted_Crunches": "weighted", "Barbell_Ab_Rollout": "barbell",
    "Hip_Extension_with_Bands": "band", "Band_Good_Morning": "band", "External_Rotation_with_Band": "band", "Freehand_Jump_Squat": "body weight",
    "Dumbbell_Seated_One-Leg_Calf_Raise": "dumbbell", "One-Arm_Medicine_Ball_Slam": "medicine ball", "Physioball_Hip_Bridge": "stability ball",
}
CARDIO = {
    "Battling_Ropes", "Burpees", "High_Knees", "Jumping_Jacks", "Rope_Jumping", "Running_Outdoor", "Running_Treadmill", "Walking_Treadmill",
    "Bicycling_Stationary", "Elliptical_Trainer", "Rowing_Stationary", "Stairmaster", "Fan_Bike", "Mountain_Climbers", "Shadow_Boxing", "Walking_Outdoor", "Sprints",
    "Recumbent_Bike", "Skating",
}

# Qué se apunta en cada serie, si no son kilos y repeticiones. Los nombres son los de Measure en la app
TIMED = {"Plank", "Side_Bridge", "Battling_Ropes", "High_Knees", "Jumping_Jacks", "Rope_Jumping", "Stairmaster", "Mountain_Climbers", "Shadow_Boxing", "Plate_Pinch"}
NO_LOAD = {"body weight", "weighted", "band", "suspension", "stability ball", "wheel roller", "rope"}


# ---------- partes de cada músculo ----------
# Los nombres son los de MusclePart en la app. Con ~ delante, la parte solo acompaña y cuenta media serie.
PARTS = {
    "pectorals": "CHEST_UPPER CHEST_MIDDLE CHEST_LOWER SERRATUS", "traps": "TRAPS_UPPER TRAPS_MIDDLE TRAPS_LOWER",
    "upper back": "RHOMBOIDS INFRASPINATUS TERES_MAJOR", "lats": "LATISSIMUS", "spine": "ERECTORS", "delts": "DELT_FRONT DELT_SIDE DELT_REAR",
    "biceps": "BICEPS_LONG BICEPS_SHORT BRACHIALIS", "triceps": "TRICEPS_LATERAL TRICEPS_LONG TRICEPS_MEDIAL",
    "forearms": "BRACHIORADIALIS WRIST_FLEXORS WRIST_EXTENSORS", "abs": "ABS_UPPER ABS_LOWER HIP_FLEXORS", "obliques": "EXTERNAL_OBLIQUE",
    "glutes": "GLUTE_MAX", "quads": "RECTUS_FEMORIS VASTUS_LATERALIS VASTUS_MEDIALIS", "hamstrings": "BICEPS_FEMORIS SEMITENDINOSUS SEMIMEMBRANOSUS",
    "adductors": "ADDUCTOR_GROUP", "abductors": "GLUTE_MED TENSOR_FASCIAE", "calves": "CALF_INNER CALF_OUTER SOLEUS",
}
# De un músculo que acompaña, lo que trabaja casi siempre. Lo que no esté aquí trabaja entero
HELPING = {
    "pectorals": "CHEST_MIDDLE CHEST_LOWER", "traps": "TRAPS_UPPER", "delts": "DELT_FRONT", "forearms": "WRIST_FLEXORS", "abs": "ABS_UPPER ABS_LOWER",
    "quads": "VASTUS_LATERALIS VASTUS_MEDIALIS",
}
FLAT, INCLINE, DECLINE = "CHEST_MIDDLE CHEST_LOWER ~CHEST_UPPER", "CHEST_UPPER ~CHEST_MIDDLE", "CHEST_LOWER ~CHEST_MIDDLE"
PRESSDOWN, OVERHEAD = "TRICEPS_LATERAL TRICEPS_MEDIAL ~TRICEPS_LONG", "TRICEPS_LONG ~TRICEPS_LATERAL ~TRICEPS_MEDIAL"
# En lo que dobla cadera y rodilla a la vez el recto femoral apenas se estira: acompaña
SQUAT = "VASTUS_LATERALIS VASTUS_MEDIALIS ~RECTUS_FEMORIS"
PULLDOWN = "~TERES_MAJOR ~RHOMBOIDS ~DELT_REAR"
ROW = "RHOMBOIDS TERES_MAJOR ~INFRASPINATUS ~DELT_REAR ~TRAPS_MIDDLE ~TRAPS_LOWER"
PRESS, RAISE, FRONT = "DELT_FRONT ~DELT_SIDE", "DELT_SIDE ~DELT_FRONT", "DELT_FRONT ~DELT_SIDE ~CHEST_UPPER"
REAR = "DELT_REAR ~RHOMBOIDS ~INFRASPINATUS ~TRAPS_MIDDLE ~TRAPS_LOWER"
CURL, SHORT_CURL = "BICEPS_LONG BICEPS_SHORT ~BRACHIALIS ~BRACHIORADIALIS ~WRIST_FLEXORS", "BICEPS_SHORT ~BICEPS_LONG ~BRACHIALIS"
HAMMER = "BRACHIALIS BICEPS_LONG ~BICEPS_SHORT ~BRACHIORADIALIS"
CRUNCH, LEG_RAISE = "ABS_UPPER ~ABS_LOWER", "ABS_LOWER HIP_FLEXORS ~ABS_UPPER"
CALF = "CALF_INNER CALF_OUTER ~SOLEUS"
LIFT = "~TRAPS_UPPER ~TRAPS_MIDDLE"
WHOLE_LEG = "~RECTUS_FEMORIS ~VASTUS_LATERALIS ~VASTUS_MEDIALIS"
# Los que se pueden nombrar en el catálogo
ALIASES = {
    "FLAT": FLAT, "INCLINE": INCLINE, "DECLINE": DECLINE, "PRESSDOWN": PRESSDOWN, "OVERHEAD": OVERHEAD, "SQUAT": SQUAT, "PULLDOWN": PULLDOWN, "ROW": ROW,
    "PRESS": PRESS, "RAISE": RAISE, "FRONT": FRONT, "REAR": REAR, "CURL": CURL, "SHORT": SHORT_CURL, "HAMMER": HAMMER, "CRUNCH": CRUNCH, "LEG_RAISE": LEG_RAISE, "CALF": CALF,
}


def expand(parts):
    """Cambia cada alias por sus partes; si una sale dos veces, manda la que trabaja a fondo."""
    found = {}
    for part in " ".join(ALIASES.get(word, word) for word in parts.split()).split():
        name = part.lstrip("~")
        found[name] = found.get(name, True) and part.startswith("~")
    return " ".join(("~" if helps else "") + name for name, helps in found.items())


# Por id, sin «lf_»: solo los músculos en los que no vale lo de siempre
PARTS_OF = {
    **dict.fromkeys(["barbell_bench_press_medium_grip", "dumbbell_bench_press", "dumbbell_bench_press_with_neutral_grip", "leverage_chest_press",
                     "smith_machine_bench_press", "dumbbell_flyes", "flat_bench_cable_flyes"], FLAT),
    **dict.fromkeys(["barbell_incline_bench_press_medium_grip", "incline_dumbbell_press", "incline_dumbbell_flyes", "low_cable_crossover",
                     "leverage_incline_chest_press", "smith_machine_incline_bench_press"], INCLINE),
    **dict.fromkeys(["decline_barbell_bench_press", "decline_dumbbell_bench_press", "dips_chest_version"], DECLINE),
    "cable_crossover": "CHEST_LOWER CHEST_MIDDLE", "butterfly": "CHEST_MIDDLE ~CHEST_UPPER ~CHEST_LOWER", "svend_press": "CHEST_MIDDLE ~CHEST_UPPER ~CHEST_LOWER",
    "pushups": f"{FLAT} ~SERRATUS", "incline_push_up": f"{DECLINE} ~SERRATUS", "decline_push_up": f"{INCLINE} ~SERRATUS",
    "straight_arm_dumbbell_pullover": "CHEST_LOWER CHEST_MIDDLE ~SERRATUS ~DELT_REAR ~TRICEPS_LONG",
    **dict.fromkeys(["close_grip_barbell_bench_press", "push_ups_close_triceps_position", "triceps_pushdown", "triceps_pushdown_rope_attachment",
                     "cable_one_arm_tricep_extension", "jm_press", "floor_press"], PRESSDOWN),
    **dict.fromkeys(["dips_triceps_version", "bench_dips", "dip_machine"], f"{PRESSDOWN} ~CHEST_LOWER"),
    **dict.fromkeys(["cable_rope_overhead_triceps_extension", "standing_dumbbell_triceps_extension"], OVERHEAD),
    "ez_bar_skullcrusher": "TRICEPS_LONG TRICEPS_LATERAL ~TRICEPS_MEDIAL", "tricep_dumbbell_kickback": "TRICEPS_LATERAL TRICEPS_LONG ~TRICEPS_MEDIAL",
    **dict.fromkeys(["barbell_deadlift", "sumo_deadlift", "deficit_deadlift", "rack_pulls", "power_clean", "power_snatch", "hang_clean", "snatch"], LIFT),
    "clean_and_jerk": f"{PRESS} {LIFT}", "one_arm_kettlebell_snatch": f"{PRESS} {LIFT}",
    **dict.fromkeys(["leg_extensions", "weighted_sissy_squat"], "RECTUS_FEMORIS VASTUS_LATERALIS VASTUS_MEDIALIS"),
    **dict.fromkeys(["bent_over_barbell_row", "reverse_grip_bent_over_rows", "t_bar_row_with_handle", "lying_t_bar_row", "one_arm_dumbbell_row", "dumbbell_incline_row",
                     "bent_over_two_dumbbell_row", "seated_cable_rows", "smith_machine_bent_over_row", "inverted_row", "suspended_row", "one_arm_kettlebell_row",
                     "alternating_renegade_row"], ROW),
    "leverage_iso_row": "~RHOMBOIDS ~TERES_MAJOR ~INFRASPINATUS ~TRAPS_MIDDLE ~TRAPS_LOWER",
    "scapular_pull_up": "TRAPS_LOWER ~TRAPS_MIDDLE ~RHOMBOIDS", "barbell_shrug": "TRAPS_UPPER ~TRAPS_MIDDLE", "dumbbell_shrug": "TRAPS_UPPER ~TRAPS_MIDDLE",
    **dict.fromkeys(["upright_barbell_row", "upright_cable_row", "side_lateral_raise", "cable_seated_lateral_raise"], RAISE),
    **dict.fromkeys(["standing_military_press", "seated_barbell_military_press", "push_press", "dumbbell_shoulder_press", "arnold_dumbbell_press",
                     "machine_shoulder_military_press", "smith_machine_overhead_shoulder_press", "handstand_push_ups", "kettlebell_thruster"], PRESS),
    **dict.fromkeys(["front_dumbbell_raise", "front_plate_raise"], FRONT),
    **dict.fromkeys(["face_pull", "reverse_flyes", "reverse_machine_flyes", "cable_rear_delt_fly", "band_pull_apart"], REAR),
    "external_rotation_with_cable": "DELT_REAR ~INFRASPINATUS", "kettlebell_turkish_get_up_lunge_style": "DELT_FRONT ~DELT_SIDE ~DELT_REAR",
    **dict.fromkeys(["barbell_curl", "ez_bar_curl", "dumbbell_bicep_curl", "dumbbell_alternate_bicep_curl", "standing_biceps_cable_curl"], CURL),
    **dict.fromkeys(["preacher_curl", "machine_preacher_curls", "concentration_curls", "spider_curl"], SHORT_CURL),
    **dict.fromkeys(["hammer_curls", "cable_hammer_curls_rope_attachment"], HAMMER),
    "incline_dumbbell_curl": "BICEPS_LONG ~BICEPS_SHORT ~BRACHIALIS", "reverse_barbell_curl": "BRACHIALIS ~BICEPS_LONG ~BICEPS_SHORT ~BRACHIORADIALIS ~WRIST_EXTENSORS",
    "zottman_curl": "BICEPS_LONG BICEPS_SHORT ~BRACHIALIS ~BRACHIORADIALIS ~WRIST_EXTENSORS",
    "palms_up_barbell_wrist_curl_over_a_bench": "WRIST_FLEXORS", "palms_down_wrist_curl_over_a_bench": "WRIST_EXTENSORS",
    "thigh_abductor": "GLUTE_MED TENSOR_FASCIAE", "monster_walk": "GLUTE_MED ~TENSOR_FASCIAE",
    **dict.fromkeys(["standing_calf_raises", "calf_press_on_the_leg_press_machine", "standing_dumbbell_calf_raise", "donkey_calf_raises"], CALF),
    "seated_calf_raise": "SOLEUS ~CALF_INNER ~CALF_OUTER",
    **dict.fromkeys(["crunches", "cable_crunch", "ab_crunch_machine"], CRUNCH), **dict.fromkeys(["sit_up", "decline_crunch"], f"{CRUNCH} ~HIP_FLEXORS"),
    "reverse_crunch": "ABS_LOWER ~ABS_UPPER", **dict.fromkeys(["hanging_leg_raise", "knee_hip_raise_on_parallel_bars", "flat_bench_lying_leg_raise"], LEG_RAISE),
    **dict.fromkeys(["ab_roller", "plank", "dead_bug"], "ABS_UPPER ABS_LOWER"), "air_bike": "ABS_UPPER ABS_LOWER ~HIP_FLEXORS",
    "side_bridge": "~DELT_SIDE", "battling_ropes": "~DELT_FRONT ~DELT_SIDE", "jumping_jacks": f"~DELT_SIDE {WHOLE_LEG}",
    "high_knees": f"~HIP_FLEXORS ~ABS_LOWER {WHOLE_LEG}",
    **dict.fromkeys(["burpees", "rope_jumping", "running_outdoor", "running_treadmill", "walking_treadmill", "bicycling_stationary", "elliptical_trainer",
                     "rowing_stationary", "stairmaster", "fan_bike"], WHOLE_LEG),
}
# El cuello no tiene partes propias: se cuenta en el trapecio, como hace la app
PART_MUSCLE = {"levator scapulae": "traps"}
MUSCLE_OF_PART = {part: muscle for muscle, parts in PARTS.items() for part in parts.split()}


def parts_of(exercise_id, target, helpers):
    """Las partes que trabaja: lo escrito en PARTS_OF y, en los demás músculos, lo de siempre. Una parte nunca cuenta más que su músculo."""
    key = exercise_id.removeprefix("lf_")
    own = PARTS_OF.get(key, "").split()
    if not own and target == "lats":
        own = [part for part in PULLDOWN.split() if MUSCLE_OF_PART[part[1:]] in helpers]
    if target == "quads" and not any(MUSCLE_OF_PART[part.lstrip("~")] == "quads" for part in own):
        own += SQUAT.split()
    own = [part for part in own if MUSCLE_OF_PART[part.lstrip("~")] == target or MUSCLE_OF_PART[part.lstrip("~")] in helpers]
    parts = []
    for muscle in ([target] if target in PARTS else []) + helpers:
        named = [part for part in own if MUSCLE_OF_PART[part.lstrip("~")] == muscle]
        if muscle == target:
            whole = PARTS[muscle].split()
            assert named or len(whole) == 1 or muscle == "hamstrings", f"{exercise_id}: falta decir qué partes de {muscle} trabaja"
            named = named or whole
            assert any(not part.startswith("~") for part in named), f"{exercise_id}: ninguna parte de {muscle} a fondo"
        else:
            named = ["~" + part.lstrip("~") for part in named or HELPING.get(muscle, PARTS[muscle]).split()]
        parts += named
    return " ".join(parts)


# Los GIF del servidor que enseñan nuestros ejercicios: id del catálogo → id del GIF
def gifs():
    lines = (ROOT / "scripts/catalogo_gif.txt").read_text(encoding="utf-8").splitlines()
    return dict(line.split()[:2] for line in lines if line and line[0] != "#")


# El original los da por compuestos, pero solo mueven una articulación
COMPOUND_OF = {key: False for key in (
    "Incline_Dumbbell_Flyes", "Decline_Dumbbell_Flyes", "Straight-Arm_Dumbbell_Pullover", "Weighted_Ball_Hyperextension", "Drag_Curl",
    "Hip_Extension_with_Bands"
)}


def measure(key, equipment):
    if key in TIMED:
        return "TIME"
    if key in CARDIO and key != "Burpees":
        return "DISTANCE"
    return "BODYWEIGHT" if equipment in NO_LOAD else "WEIGHT"


def own():
    """Los que escribió la app: no están en free-exercise-db."""
    # Los que acompañan se escriben aquí por su nombre de destino («upper back» lleva un espacio)
    two_words = "upper back"
    for line in (ROOT / "scripts/catalogo_propios.txt").read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.startswith("#"):
            continue
        key, es, en, target, equipment, helpers, own_parts, level, category, how, compound, steps_es, steps_en = line.split("|")
        helpers = [name.replace("_", " ") for name in helpers.replace(two_words, "upper_back").split()]
        whole = " ".join(PARTS.get(target, "").split())
        PARTS_OF[key] = expand(own_parts) if own_parts else whole
        yield {
            "id": f"lf_{key}", "es": es, "en": en, "bodyPart": next(body for body, name in MUSCLES.values() if name == target), "target": target, "equipment": equipment, "secondary": helpers,
            "parts": parts_of(f"lf_{key}", target, helpers), "difficulty": level, "category": category, "measure": how, "compound": compound == "yes", "gif": None,
            "stepsEs": [step.strip() for step in steps_es.split(" / ")], "stepsEn": [step.strip() for step in steps_en.split(" / ")],
        }


def write(catalog):
    assert len({it["id"] for it in catalog}) == len(catalog), "ids repetidos"
    out = ROOT / "app/src/main/assets/exercises.json"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text("[\n" + ",\n".join(json.dumps(it, ensure_ascii=False, separators=(",", ":")) for it in catalog) + "\n]\n", encoding="utf-8", newline="\n")
    print(f"{len(catalog)} ejercicios, {out.stat().st_size // 1024} KB")


def main():
    if sys.argv[1:] == ["--propios"]:  # sin conexión: cambia solo los de la app y deja los demás como están
        mine = list(own())
        ids = {it["id"] for it in mine}
        kept = json.loads((ROOT / "app/src/main/assets/exercises.json").read_text(encoding="utf-8"))
        return write([it for it in kept if it["id"] not in ids] + mine)
    if len(sys.argv) > 1:
        source = json.loads(Path(sys.argv[1]).read_text(encoding="utf-8"))
    else:
        with urllib.request.urlopen(SOURCE, timeout=60) as response:
            source = json.load(response)
    originals = {it["id"]: it for it in source}
    gif_of = gifs()
    catalog = []
    for line in (ROOT / "scripts/catalogo_ejercicios.txt").read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.startswith("#"):
            continue
        key, name, steps, english, works, own_parts = [*line.split("|"), "", "", ""][:6]
        it = originals[key]
        main, helpers = it["primaryMuscles"][0], it["secondaryMuscles"]
        if works:
            main, helpers = works.split(":")[0].replace("_", " "), [muscle.replace("_", " ") for muscle in works.split(":")[1].split()]
        elif key in MUSCLES_OF:
            main, helpers = MUSCLES_OF[key][0], [muscle.replace("_", " ") for muscle in MUSCLES_OF[key][1].split()]
        elif any(word in key for word in NO_CALVES):
            helpers = [muscle for muscle in helpers if muscle != "calves"]
        if key in ROWS:
            helpers = [*helpers, "traps"]
        if key == "External_Rotation_with_Cable":  # lo hace el infraespinoso
            helpers = [*helpers, "middle back"]
        if key in CARDIO:  # el principal es el corazón: todos los músculos acompañan
            helpers = [main, *helpers]
        body_part, target = ("cardio", "cardiovascular system") if key in CARDIO else MUSCLES[main]
        equipment = EQUIPMENT_OF.get(key) or ("smith machine" if key.startswith("Smith_") else EQUIPMENT[it["equipment"]])
        exercise_id = "lf_" + re.sub(r"[^a-z0-9]+", "_", key.lower()).strip("_")
        if own_parts:
            PARTS_OF[exercise_id.removeprefix("lf_")] = expand(own_parts)
        secondary = [MUSCLES[m][1] for m in sorted(set(helpers), key=BY_IMPORTANCE.index)]
        catalog.append({
            "id": exercise_id,
            "es": name,
            "en": english or it["name"],
            "bodyPart": body_part,
            "target": target,
            "equipment": equipment,
            "secondary": secondary,
            "parts": parts_of(exercise_id, target, [PART_MUSCLE.get(muscle, muscle) for muscle in secondary]),
            "difficulty": LEVEL_OF.get(key, it["level"]),
            "category": "cardio" if key in CARDIO else "strength",
            "measure": measure(key, equipment),
            "compound": COMPOUND_OF.get(key, it["mechanic"] == "compound"),
            "gif": gif_of.get(key),
            "stepsEs": [step.strip() for step in steps.split(" / ")],
            "stepsEn": [step.strip() for step in it["instructions"] if step.strip()],
        })
    write(catalog + list(own()))


if __name__ == "__main__":
    main()
