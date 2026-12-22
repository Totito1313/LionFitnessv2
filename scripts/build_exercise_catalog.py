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
}
CARDIO = {
    "Battling_Ropes", "Burpees", "High_Knees", "Jumping_Jacks", "Rope_Jumping", "Running_Outdoor", "Running_Treadmill", "Walking_Treadmill",
    "Bicycling_Stationary", "Elliptical_Trainer", "Rowing_Stationary", "Stairmaster", "Fan_Bike",
}

# Qué se apunta en cada serie, si no son kilos y repeticiones. Los nombres son los de Measure en la app
TIMED = {"Plank", "Side_Bridge", "Battling_Ropes", "High_Knees", "Jumping_Jacks", "Rope_Jumping", "Stairmaster"}
NO_LOAD = {"body weight", "weighted", "band", "suspension", "stability ball", "wheel roller"}


def measure(key, equipment):
    if key in TIMED:
        return "TIME"
    if key in CARDIO and key != "Burpees":
        return "DISTANCE"
    return "BODYWEIGHT" if equipment in NO_LOAD else "WEIGHT"


def main():
    if len(sys.argv) > 1:
        source = json.loads(Path(sys.argv[1]).read_text())
    else:
        with urllib.request.urlopen(SOURCE, timeout=60) as response:
            source = json.load(response)
    originals = {it["id"]: it for it in source}
    catalog = []
    for line in (ROOT / "scripts/catalogo_ejercicios.txt").read_text().splitlines():
        if not line.strip() or line.startswith("#"):
            continue
        key, name, steps, *english = line.split("|")
        it = originals[key]
        main, helpers = it["primaryMuscles"][0], it["secondaryMuscles"]
        if key in MUSCLES_OF:
            main, helpers = MUSCLES_OF[key][0], [muscle.replace("_", " ") for muscle in MUSCLES_OF[key][1].split()]
        elif any(word in key for word in NO_CALVES):
            helpers = [muscle for muscle in helpers if muscle != "calves"]
        if key in CARDIO:  # el principal es el corazón: todos los músculos acompañan
            helpers = [main, *helpers]
        body_part, target = ("cardio", "cardiovascular system") if key in CARDIO else MUSCLES[main]
        equipment = EQUIPMENT_OF.get(key) or ("smith machine" if key.startswith("Smith_") else EQUIPMENT[it["equipment"]])
        catalog.append({
            "id": "lf_" + re.sub(r"[^a-z0-9]+", "_", key.lower()).strip("_"),
            "es": name,
            "en": english[0] if english else it["name"],
            "bodyPart": body_part,
            "target": target,
            "equipment": equipment,
            "secondary": [MUSCLES[m][1] for m in sorted(set(helpers), key=BY_IMPORTANCE.index)],
            "difficulty": LEVEL_OF.get(key, it["level"]),
            "category": "cardio" if key in CARDIO else "strength",
            "measure": measure(key, equipment),
            "stepsEs": [step.strip() for step in steps.split(" / ")],
            "stepsEn": [step.strip() for step in it["instructions"] if step.strip()],
        })
    assert len({it["id"] for it in catalog}) == len(catalog), "ids repetidos"
    out = ROOT / "app/src/main/assets/exercises.json"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text("[\n" + ",\n".join(json.dumps(it, ensure_ascii=False, separators=(",", ":")) for it in catalog) + "\n]\n")
    print(f"{len(catalog)} ejercicios, {out.stat().st_size // 1024} KB")


if __name__ == "__main__":
    main()
