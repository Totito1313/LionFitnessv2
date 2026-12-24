#!/usr/bin/env python3
"""Hace una copia de seguridad con seis meses de una persona inventada, para probar la app llena.

    python3 scripts/datos_prueba.py                      # deja LionFitness-6-meses.zip en build/
    python3 scripts/datos_prueba.py --salida otra.zip --semillas 3

Se recupera en la app desde Ajustes › Tus datos › Recuperar una copia. Las fechas terminan ayer: conviene rehacerla el día que se use.
Nada de esto es de nadie: ni el nombre, ni las cifras, ni las fotos, que son siluetas dibujadas aquí.

Lo que pasa en esos seis meses, para que cada pantalla tenga algo que contar: empieza con cuerpo entero tres días, pasa a torso y
pierna, se va una semana de vacaciones, enferma otra, descarga una y acaba con empuje, tirón y pierna dentro de un programa. La banca se
estanca, la sentadilla sube, un hombro molesta un tiempo, baja de peso y hay días que falta, que cambia o que entrena de más.
"""
import argparse
import json
import math
import pathlib
import random
import sqlite3
import struct
import tempfile
import zipfile
import zlib
from datetime import date, datetime, time, timedelta

RAIZ = pathlib.Path(__file__).resolve().parent.parent
SEMANAS = 26
DIAS = "LMXJVSD"

# Ejercicio: (máximo estimado al empezar, lo que sube cada semana, salto de peso, series, repeticiones, descanso)
EJERCICIOS = {
    "barbell_bench_press_medium_grip": (72, 0.85, 2.5, 4, (6, 8), 150),
    "incline_dumbbell_press": (26, 0.42, 2, 3, (8, 12), 105),
    "standing_military_press": (44, 0.42, 2.5, 3, (6, 8), 120),
    "side_lateral_raise": (11, 0.16, 1, 3, (12, 15), 60),
    "cable_crossover": (18, 0.3, 2.5, 3, (12, 15), 60),
    "triceps_pushdown_rope_attachment": (26, 0.45, 2.5, 3, (10, 12), 60),
    "ez_bar_skullcrusher": (28, 0.35, 2.5, 3, (8, 12), 75),
    "wide_grip_lat_pulldown": (62, 0.75, 2.5, 3, (8, 12), 105),
    "bent_over_barbell_row": (64, 0.8, 2.5, 4, (6, 10), 120),
    "seated_cable_rows": (58, 0.6, 2.5, 3, (8, 12), 90),
    "face_pull": (20, 0.3, 2.5, 3, (12, 15), 60),
    "barbell_curl": (34, 0.35, 2.5, 3, (8, 10), 75),
    "hammer_curls": (15, 0.2, 1, 3, (10, 12), 60),
    "barbell_squat": (88, 1.5, 2.5, 4, (5, 8), 180),
    "romanian_deadlift": (84, 1.3, 2.5, 3, (8, 10), 150),
    "leg_press": (150, 3.2, 5, 3, (10, 12), 120),
    "leg_extensions": (46, 0.8, 2.5, 3, (12, 15), 75),
    "lying_leg_curls": (38, 0.6, 2.5, 3, (10, 12), 75),
    "standing_calf_raises": (80, 1.2, 5, 4, (12, 15), 60),
    "barbell_hip_thrust": (96, 1.8, 5, 3, (8, 10), 120),
    "barbell_deadlift": (112, 1.7, 5, 3, (4, 6), 180),
    "cable_crunch": (38, 0.7, 2.5, 3, (12, 15), 60),
}
CON_CUERPO = {"pullups": (6, 0.22, 3, 120), "dips_chest_version": (9, 0.25, 3, 105), "hanging_leg_raise": (9, 0.2, 3, 60), "pushups": (16, 0.4, 3, 60)}
PESADOS = {"barbell_bench_press_medium_grip", "barbell_squat", "barbell_deadlift", "standing_military_press", "romanian_deadlift", "bent_over_barbell_row"}
PROPIO = "custom_6m_polea_banco"

RUTINAS = {
    "6m_a": ("Cuerpo entero A", ["barbell_squat", "barbell_bench_press_medium_grip", "wide_grip_lat_pulldown", "side_lateral_raise", "plank"], None, "Sentadilla y banca, y lo demás acompaña."),
    "6m_b": ("Cuerpo entero B", ["barbell_deadlift", "standing_military_press", "seated_cable_rows", "leg_press", "hanging_leg_raise"], None, "Peso muerto y press militar."),
    "6m_ta": ("Torso A", ["barbell_bench_press_medium_grip", "bent_over_barbell_row", "standing_military_press", "wide_grip_lat_pulldown", "barbell_curl", "triceps_pushdown_rope_attachment"], (4, 5), ""),
    "6m_pa": ("Pierna A", ["barbell_squat", "romanian_deadlift", "leg_extensions", "standing_calf_raises", "cable_crunch"], None, "La pesada de la semana."),
    "6m_tb": ("Torso B", ["incline_dumbbell_press", "pullups", "cable_crossover", "seated_cable_rows", "side_lateral_raise", "face_pull"], (4, 5), ""),
    "6m_pb": ("Pierna B", ["barbell_deadlift", "leg_press", "lying_leg_curls", "standing_calf_raises", "hanging_leg_raise"], None, ""),
    "6m_e": ("Empuje", ["barbell_bench_press_medium_grip", "incline_dumbbell_press", "standing_military_press", "side_lateral_raise", "triceps_pushdown_rope_attachment"], (3, 4), "Pecho y hombro, con el tríceps en superserie."),
    "6m_t": ("Tirón", ["pullups", "bent_over_barbell_row", "wide_grip_lat_pulldown", "face_pull", "barbell_curl", "hammer_curls"], (4, 5), "Espalda ancha y bíceps al final."),
    "6m_p": ("Pierna", ["barbell_squat", "romanian_deadlift", "leg_press", "leg_extensions", "lying_leg_curls", "standing_calf_raises"], None, "Sentadilla pesada y cinco accesorios."),
    "6m_g": ("Glúteo y core", ["barbell_hip_thrust", "leg_press", "cable_crunch", "hanging_leg_raise", "plank"], None, ""),
    "6m_c": ("Carrera", ["running_outdoor", "side_bridge"], None, "Suave, que se pueda hablar."),
    "6m_x": ("Rutina vieja", ["pushups", "barbell_curl"], None, ""),
}
FAVORITAS = {"6m_e", "6m_p"}
COLORES = {"6m_c": "#0E8F7E"}
PLANES = {
    "6m_w1": ("Cuerpo entero, 3 días", {"L": "6m_a", "X": "6m_b", "V": "6m_a"}),
    "6m_w2": ("Torso y pierna", {"L": "6m_ta", "M": "6m_pa", "J": "6m_tb", "V": "6m_pb"}),
    "6m_w3": ("Empuje, tirón y pierna", {"L": "6m_e", "M": "6m_t", "X": "6m_p", "V": "6m_e", "S": "6m_c"}),
    "6m_w4": ("Empuje, tirón y pierna, fuerte", {"L": "6m_e", "M": "6m_t", "X": "6m_p", "J": "6m_g", "V": "6m_e", "S": "6m_t"}),
}
NOTAS = ["Dormí poco, pero salió.", "La mejor en semanas.", "Gimnasio lleno, tuve que esperar el rack.", "Bajé el ritmo entre series.", "Con calor.", "Grabé la sentadilla: baja bien.", "Sin prisa.", "Probé los straps en el peso muerto.", "Mañana agujetas seguro."]


def semilla(n: int) -> random.Random:
    return random.Random(n)


def al_paso(kilos: float, paso: float) -> float:
    return max(paso, round(kilos / paso) * paso)


class Persona:
    """Lo que puede levantar cada semana: sube, se estanca, pierde un poco al parar y lo recupera."""

    def __init__(self, azar: random.Random):
        self.azar = azar

    def forma(self, ejercicio: str, semana: int) -> float:
        base, sube, *_ = EJERCICIOS[ejercicio]
        ganado = 0.0
        for s in range(semana):
            paso = sube * (1.25 if s < 8 else 0.9 if s < 18 else 0.65)
            if ejercicio == "barbell_bench_press_medium_grip" and 15 <= s <= 21:
                paso = 0.0
            if ejercicio == "standing_military_press" and 12 <= s <= 17:
                paso = -0.15
            if s in (VACACIONES, ENFERMO):
                paso = -sube * 0.8
            ganado += paso
        return base + ganado


VACACIONES, ENFERMO, DESCARGA = 11, 17, 21


def plan_de(semana: int) -> str:
    return "6m_w1" if semana < 6 else "6m_w2" if semana < 14 else "6m_w3" if semana < 23 else "6m_w4"


def crear(destino: pathlib.Path, numero: int, hoy: date) -> dict:
    azar = semilla(numero)
    persona = Persona(azar)
    esquema = json.loads(sorted((RAIZ / "app/schemas").rglob("*.json"), key=lambda f: int(f.stem) if f.stem.isdigit() else 0)[-1].read_text(encoding="utf-8"))["database"]
    db = sqlite3.connect(destino)
    for tabla in esquema["entities"]:
        db.execute(tabla["createSql"].replace("${TABLE_NAME}", tabla["tableName"]))
        for indice in tabla.get("indices", []):
            db.execute(indice["createSql"].replace("${TABLE_NAME}", tabla["tableName"]))
    for orden in esquema.get("setupQueries", []):
        db.execute(orden)
    db.execute(f"PRAGMA user_version = {esquema['version']}")
    columnas = {t["tableName"]: {c["columnName"]: c for c in t["fields"]} for t in esquema["entities"]}

    def meter(tabla: str, **valores):
        """Lo que no se diga y sea obligatorio va vacío, como lo dejaría la app."""
        fila = {}
        for nombre, columna in columnas[tabla].items():
            if nombre in valores:
                fila[nombre] = valores[nombre]
            elif columna.get("notNull") and nombre != "id":
                fila[nombre] = {"INTEGER": 0, "REAL": 0.0}.get(columna["affinity"], "")
        db.execute(f"INSERT INTO {tabla} ({','.join(fila)}) VALUES ({','.join('?' * len(fila))})", list(fila.values()))

    def ms(dia: date, hora: float = 0.0) -> int:
        return int((datetime.combine(dia, time()) + timedelta(hours=hora)).timestamp() * 1000)

    lunes = hoy - timedelta(days=hoy.weekday())
    primero = lunes - timedelta(weeks=SEMANAS - 1)

    meter("users", id="guest", email="", displayName="Leo", tier="FREE", isOnboarded=1, gender="Hombre", age=29, weight=78.6, height=178.0, goal="Ganar Músculo")
    catalogo = json.loads((RAIZ / "app/src/main/assets/exercises.json").read_text(encoding="utf-8"))
    favoritos = {"lf_barbell_squat", "lf_pullups", "lf_barbell_bench_press_medium_grip"}
    for uno in catalogo:
        meter(
            "exercises", id=uno["id"], name=uno["es"], bodyPart=uno["bodyPart"], equipment=uno["equipment"], target=uno["target"], secondaryMuscles=json.dumps(uno["secondary"]), instructions=json.dumps(uno["stepsEs"], ensure_ascii=False),
            category=uno["category"], difficulty=uno["difficulty"], language="es", measure=uno["measure"], parts=uno["parts"] or None, compound=int(uno["compound"]), isFavorite=int(uno["id"] in favoritos),
            user_notes="Pies un poco abiertos y mirada al frente." if uno["id"] == "lf_barbell_squat" else None
        )
    meter(
        "exercises", id=PROPIO, name="Remo en la polea del banco azul", bodyPart="back", equipment="cable", target="lats", secondaryMuscles='["biceps"]', instructions='["La polea del fondo, la que no chirría."]', category="strength", difficulty="beginner",
        language="es", isCustom=1, userId="guest", measure="WEIGHT", parts="LATISSIMUS RHOMBOIDS ~BICEPS_LONG", compound=1
    )

    # Rutinas y planes
    for clave, (nombre, lista, pareja, texto) in RUTINAS.items():
        meter(
            "routines", id=clave, name=nombre, description=texto or None, difficulty=2, isFavorite=int(clave in FAVORITAS), color=COLORES.get(clave), isDeleted=int(clave == "6m_x"), deletedAt=ms(hoy - timedelta(days=4)) if clave == "6m_x" else None,
            recordsInRoutine="[]", achievedRecords="[]", muscleGroups="", equipmentUsed="[]", suggestedDuration=3_600_000
        )
        for orden, corto in enumerate(lista):
            unido = f"{clave}_ss" if pareja and orden in pareja else None
            series, reps, descanso = receta(corto)
            meter("routine_exercise_cross_ref", routineId=clave, exerciseId="lf_" + corto, orderIndex=orden, sets=series, reps="-".join(map(str, reps)) if reps else "", supersetGroupId=unido)
            for n in range(series):
                comun = dict(routineId=clave, exerciseId="lf_" + corto, setNumber=n + 1, type="NORMAL", restTimeSeconds=descanso)
                if corto == "running_outdoor":
                    meter("routine_sets", **comun, repsType="FIXED", repsMin=0, timeDuration=1800, distance=5000.0)
                elif corto in ("plank", "side_bridge"):
                    meter("routine_sets", **comun, repsType="FIXED", repsMin=0, timeDuration=60)
                elif corto in CON_CUERPO:
                    meter("routine_sets", **comun, repsType="RANGE", repsMin=reps[0], repsMax=reps[1])
                else:
                    kilos = al_paso(persona.forma(corto, SEMANAS - 1) / (1 + (sum(reps) / 2 + 1.5) / 30), EJERCICIOS[corto][2])
                    meter("routine_sets", **comun, repsType="RANGE", repsMin=reps[0], repsMax=reps[1], targetWeight=kilos)
    activo = plan_de(SEMANAS - 1)
    for clave, (nombre, dias) in PLANES.items():
        meter(
            "weekly_routines", id=clave, name=nombre, isIndividualExecution=1, isActive=int(clave == activo), startDate=ms(primero), endDate=ms(hoy + timedelta(weeks=8)), difficulty=2, daysPerWeek=len(dias), isFavorite=int(clave == "6m_w3"),
            recordsInRoutine="[]", muscleFocusStats="{}", dailyCalories="{}", weeklyBpm="{}"
        )
        for dia, rutina in dias.items():
            meter("weekly_routine_routine_cross_ref", weeklyRoutineId=clave, routineId=rutina, dayOfWeek=dia, orderInDay=0)
        semanas = [s for s in range(SEMANAS) if plan_de(s) == clave]
        if semanas:
            sigue = clave == activo
            meter("weekly_routine_executions", executionId=f"we_{clave}", weeklyRoutineId=clave, startDate=ms(primero + timedelta(weeks=semanas[0])), endDate=None if sigue else ms(primero + timedelta(weeks=semanas[-1], days=6)), status="ACTIVE" if sigue else "COMPLETED")

    # Programas: uno en marcha, uno terminado y otro que se dejó a medias
    empieza = lunes - timedelta(weeks=2)
    programas = [
        ("6m_p1", "Fuerza en 6 semanas", empieza, 6, "6m_w4", [("Base", "Hipertrofia", 3), ("Fuerza", "Fuerza", 3)], "ACTIVE", None, 1),
        ("6m_p2", "Los primeros tres meses", primero, 6, "6m_w1", [("Aprender", "Técnica", 3), ("Subir", "Hipertrofia", 3)], "COMPLETED", primero + timedelta(weeks=6, days=-1), 0),
        ("6m_p3", "Dominadas desde cero", primero + timedelta(weeks=15), 5, "6m_w3", [("Volumen", "Hipertrofia", 5)], "PAUSED", primero + timedelta(weeks=17), 0),
    ]
    for clave, nombre, desde, semanas, plan, fases, estado, hasta, en_uso in programas:
        meter(
            "programs", id=clave, name=nombre, executionCount=1, isActive=en_uso, startDate=ms(desde), endDate=ms(desde + timedelta(weeks=semanas)), difficulty=2, recordsInProgram="[]", weeklyCalories="{}", programBpm="{}",
            description="Tres semanas para acumular y tres para apretar." if en_uso else None
        )
        n = 0
        for numero_fase, (fase, foco, cuantas) in enumerate(fases, 1):
            for _ in range(cuantas):
                n += 1
                meter("program_weekly_routine_cross_ref", programId=clave, weeklyRoutineId=plan, weekNumber=n, phaseNumber=numero_fase, phaseName=fase, phaseFocus=foco)
        meter("program_executions", executionId=f"pe_{clave}", programId=clave, startDate=ms(desde), endDate=ms(hasta) if hasta else None, status=estado, currentWeek=3 if en_uso else 1, endWeek=None if en_uso else semanas if estado == "COMPLETED" else 2)

    # Los entrenos
    mejores: dict[str, tuple] = {}
    cuenta = {"entrenos": 0, "series": 0, "records": 0}

    def entreno(dia: date, clave, nombre: str, lista: list, semana: int, hora: float, freno: float = 1.0):
        sesion = f"6m_s{cuenta['entrenos'] + 1}"
        ahora = ms(dia, hora) // 1000
        inicio, volumen, series = ahora, 0.0, []
        for corto in lista:
            quien = corto if corto == PROPIO else "lf_" + corto
            numero_serie = 0

            def serie(**datos):
                nonlocal numero_serie, ahora, volumen
                numero_serie += 1
                marca = (datos.get("weight", 0.0), datos.get("reps", 0)) if "timeDuration" not in datos else (datos.get("distance", 0.0), datos["timeDuration"])
                record = 0
                if datos.get("type", "NORMAL") != "WARMUP":
                    volumen += datos.get("weight", 0.0) * datos.get("reps", 0)
                    if quien in mejores and marca > mejores[quien]:
                        record = 1
                        cuenta["records"] += 1
                    mejores[quien] = max(mejores.get(quien, marca), marca)
                datos.setdefault("type", "NORMAL")
                series.append(dict(sessionId=sesion, exerciseId=quien, setNumber=numero_serie, completedAt=ahora * 1000, isPersonalRecord=record, **{"weight": 0.0, "reps": 0, **datos}))

            if corto == "running_outdoor":
                metros = round(3200 + 95 * semana + azar.uniform(-250, 350), -1)
                segundos = int(metros / 1000 * (372 - 2.4 * semana + azar.uniform(-8, 10)))
                ahora += segundos
                serie(timeDuration=segundos, distance=float(metros), rpe=6.0)
            elif corto in ("plank", "side_bridge"):
                largo = 42 + 2.2 * semana if corto == "plank" else 30 + 1.4 * semana
                for n in range(3):
                    ahora += 110
                    serie(timeDuration=int(largo * (1 - 0.08 * n) + azar.uniform(-3, 3)))
            elif corto in CON_CUERPO:
                base, sube, cuantas, descanso = CON_CUERPO[corto]
                for n in range(cuantas):
                    ahora += descanso + 40
                    serie(reps=max(3, int(round((base + sube * semana) * freno - 1.1 * n + azar.uniform(-0.8, 0.8)))), rpe=azar.choice([8.0, 8.5, 9.0]))
            else:
                if corto == PROPIO:
                    maximo, paso, cuantas, reps, descanso = 48 + 0.5 * semana, 2.5, 3, (8, 12), 90
                else:
                    _, _, paso, cuantas, reps, descanso = EJERCICIOS[corto]
                    maximo = persona.forma(corto, semana)
                maximo *= freno * azar.uniform(0.985, 1.02)
                objetivo = azar.randint(*reps)
                kilos = al_paso(maximo / (1 + (objetivo + 1.5) / 30), paso)
                if corto in PESADOS and semana > 2:
                    for parte, veces in ((0.5, 8), (0.75, 4)):
                        ahora += 75
                        serie(weight=al_paso(kilos * parte, paso), reps=veces, type="WARMUP")
                for n in range(cuantas):
                    ahora += descanso + 45
                    # Las que darían hasta el fallo con ese peso, menos lo que cansan las de antes
                    fallo = max(1.0, (maximo / kilos - 1) * 30 - 0.9 * n)
                    hechas = max(1, min(reps[1], int(round(min(fallo, objetivo + azar.choice([0, 0, 0, 1]))))))
                    ultima = n == cuantas - 1 and azar.random() < 0.08
                    esfuerzo = min(10.0, max(6.0, round((10 - (fallo - hechas)) * 2) / 2))
                    serie(weight=float(kilos), reps=hechas, rpe=esfuerzo if azar.random() < 0.9 else None, type="FAILURE" if ultima and esfuerzo >= 9.5 else "NORMAL")
        duracion = ahora - inicio + azar.randint(120, 420)
        meter(
            "workout_sessions", id=sesion, routineId=clave, name=nombre, startTime=inicio * 1000, endTime=(inicio + duracion) * 1000, source="PHONE", totalVolumeKg=volumen, durationSeconds=duracion, updatedAt=(inicio + duracion) * 1000,
            totalCalories=int(duracion / 60 * 6.2), note=azar.choice(NOTAS) if azar.random() < 0.18 else None
        )
        for una in series:
            meter("workout_sets", **una)
        cuenta["entrenos"] += 1
        cuenta["series"] += len(series)
        diario(sesion, dia, inicio * 1000, semana, lista)

    def diario(sesion: str, dia: date, cuando: int, semana: int, lista: list):
        comun = dict(day=dia.toordinal() - date(1970, 1, 1).toordinal(), updatedAt=cuando, sessionId=sesion)
        hombro = 12 <= semana <= 16 and any(x in lista for x in ("standing_military_press", "barbell_bench_press_medium_grip"))
        if azar.random() < 0.8:
            meter("journal_entries", id=f"n_{sesion}", **comun, feeling=azar.choices([1, 2, 3, 4, 5], [1, 3, 9, 14, 8])[0], energy=azar.choice([2, 3, 3, 4, 4, 5]), pain=2 if hombro else None, painArea="Shoulder" if hombro else None)
        if hombro and azar.random() < 0.7:
            meter("journal_entries", id=f"nx_{sesion}", **comun, exerciseId="lf_standing_military_press", pain=azar.choice([1, 2]), painArea="Shoulder", note="Pincha al bajar.")

    for semana in range(SEMANAS):
        desde = primero + timedelta(weeks=semana)
        if semana == VACACIONES:
            continue
        freno = 0.72 if semana == DESCARGA else 1.0
        for indice, letra in enumerate(DIAS):
            clave = PLANES[plan_de(semana)][1].get(letra)
            dia = desde + timedelta(days=indice)
            if clave is None or dia >= hoy:
                continue
            esta = semana == SEMANAS - 1
            if semana == ENFERMO and indice > 1 or (not esta and azar.random() < 0.09):
                continue
            # A veces se hace al día siguiente
            if not esta and indice < 5 and azar.random() < 0.07 and DIAS[indice + 1] not in PLANES[plan_de(semana)][1]:
                dia += timedelta(days=1)
            nombre, lista, *_ = RUTINAS[clave]
            hora = (9.5 if letra in "SD" else azar.choice([7.0, 18.2, 18.5, 19.0])) + azar.uniform(0, 0.6)
            hechos = [x for x in lista if azar.random() > 0.04] or lista[:1]
            if clave == "6m_t" and azar.random() < 0.3:
                hechos.append(PROPIO)
            entreno(dia, clave, nombre, hechos, semana, hora, freno)
        if semana in (4, 9, 16, 22):
            entreno(desde + timedelta(days=6), None, "Entreno libre", ["pushups", "pullups", "running_outdoor"], semana, 11.0)

    # El cuerpo
    def medir(metrica: str, dia: date, valor: float):
        db.execute("INSERT OR REPLACE INTO body_measurements (metric, day, value) VALUES (?, ?, ?)", (metrica, dia.toordinal() - date(1970, 1, 1).toordinal(), round(valor, 1)))

    dias = (hoy - primero).days
    for n in range(0, dias, 3):
        avance = n / dias
        medir("WEIGHT", primero + timedelta(days=n), 83.4 - 4.8 * avance ** 0.85 + (1.1 if abs(n / 7 - VACACIONES - 1) < 0.8 else 0) + azar.uniform(-0.35, 0.35))
    medir("WEIGHT", hoy - timedelta(days=1), 78.6)
    meses = {
        "FAT": (22.8, 17.9), "MUSCLE": (36.4, 38.1), "WATER": (54.2, 57.0), "WAIST": (91.0, 83.5), "CHEST": (99.0, 104.0), "SHOULDERS": (117.0, 121.5), "HIPS": (101.0, 98.0), "NECK": (38.5, 38.0),
        "ARM_LEFT": (34.4, 36.9), "ARM_RIGHT": (35.0, 37.6), "THIGH_LEFT": (56.0, 58.6), "THIGH_RIGHT": (56.4, 58.9), "CALF_LEFT": (37.0, 37.9), "CALF_RIGHT": (37.1, 38.1)
    }
    for metrica, (antes, ahora_mide) in meses.items():
        for n in range(7):
            medir(metrica, min(hoy - timedelta(days=1), primero + timedelta(days=int(dias * n / 6))), antes + (ahora_mide - antes) * n / 6 + azar.uniform(-0.2, 0.2))
    for n, (musculo, mirada) in enumerate((("CHEST", 2), ("CHEST", 3), ("CHEST", 4), ("LATS", 3), ("BICEPS", 4))):
        cuando = primero + timedelta(days=int(dias * (n + 1) / 6))
        meter("journal_entries", id=f"look_{n}", day=cuando.toordinal() - date(1970, 1, 1).toordinal(), updatedAt=ms(cuando), muscle=musculo, look=mirada)

    fotos = {}
    for n in range(5):
        dia = min(hoy - timedelta(days=2), primero + timedelta(days=int(dias * n / 4)))
        for pose in ("FRONT", "SIDE", "BACK"):
            archivo = f"6m-{pose.lower()}-{n}.jpg"
            fotos[archivo] = silueta(pose, n / 4)
            meter("progress_photos", id=f"6m_{pose}_{n}", day=dia.toordinal() - date(1970, 1, 1).toordinal(), pose=pose, fileName=archivo, note={0: "El primer día", 4: "Seis meses después"}.get(n) if pose == "FRONT" else None)
    db.commit()
    db.close()
    return {**cuenta, "version": esquema["version"], "fotos": fotos}


def receta(corto: str):
    if corto == "running_outdoor":
        return 1, None, 0
    if corto in ("plank", "side_bridge"):
        return 3, None, 60
    if corto in CON_CUERPO:
        base, _, series, descanso = CON_CUERPO[corto]
        return series, (base, base + 4), descanso
    _, _, _, series, reps, descanso = EJERCICIOS[corto]
    return series, reps, descanso


def silueta(pose: str, avance: float, ancho: int = 270, alto: int = 360) -> bytes:
    """Una figura lisa que se afina de cintura y ensancha de hombros. Es un PNG: el teléfono mira lo que es, no cómo se llama."""
    fondo, piel, ropa = (214, 218, 224), (206, 158, 128), (43, 52, 64)
    hombro, cintura = (0.150 + 0.018 * avance, 0.112 - 0.02 * avance) if pose != "SIDE" else (0.075, 0.082 - 0.022 * avance)

    def color(x: float, y: float):
        dx = abs(x - 0.5)
        if math.hypot((x - 0.5) * 0.75, y - 0.13) < 0.052:
            return piel
        if 0.17 < y < 0.225 and dx < 0.034:
            return piel
        if 0.215 < y < 0.52:
            t = (y - 0.215) / 0.305
            medio = hombro + (cintura - hombro) * math.sin(min(1.0, t * 1.15) * math.pi / 2)
            if dx < medio:
                return piel
            if pose != "SIDE" and t < 0.98 and medio + 0.012 < dx < medio + 0.062 + 0.008 * avance:
                return piel
        if 0.52 <= y < 0.93:
            t = (y - 0.52) / 0.41
            if (0.012 if pose != "SIDE" else 0) <= dx < 0.118 - 0.05 * t:
                return ropa if y < 0.72 else piel
        return fondo

    filas = b"".join(b"\0" + bytes(v for x in range(ancho) for v in color((x + 0.5) / ancho, (y + 0.5) / alto)) for y in range(alto))

    def trozo(tipo: bytes, datos: bytes) -> bytes:
        return struct.pack(">I", len(datos)) + tipo + datos + struct.pack(">I", zlib.crc32(tipo + datos))

    return b"\x89PNG\r\n\x1a\n" + trozo(b"IHDR", struct.pack(">IIBBBBB", ancho, alto, 8, 2, 0, 0, 0)) + trozo(b"IDAT", zlib.compress(filas, 9)) + trozo(b"IEND", b"")


def main() -> None:
    opciones = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    opciones.add_argument("--salida", default=str(RAIZ / "build/LionFitness-6-meses.zip"))
    opciones.add_argument("--semillas", type=int, default=7, help="otro número, otra persona")
    opciones.add_argument("--hoy", type=date.fromisoformat, default=date.today(), help="AAAA-MM-DD: el día en que se va a usar")
    args = opciones.parse_args()
    salida = pathlib.Path(args.salida)
    salida.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory() as carpeta:
        base = pathlib.Path(carpeta) / "data.db"
        hecho = crear(base, args.semillas, args.hoy)
        with zipfile.ZipFile(salida, "w", zipfile.ZIP_DEFLATED) as zip_:
            zip_.writestr("backup.json", json.dumps({"createdAt": int(datetime.now().timestamp() * 1000), "database": hecho["version"], "app": "1.0"}))
            zip_.writestr("settings.json", json.dumps({"doubles": {"weight_goal": 76.0}, "strings": {"heat_by": "Volume"}}))
            zip_.write(base, "data.db")
            for nombre, foto in hecho["fotos"].items():
                zip_.writestr(f"progress/{nombre}", foto)
    print(f"{salida}: {hecho['entrenos']} entrenos, {hecho['series']} series, {hecho['records']} récords, {len(hecho['fotos'])} fotos")


if __name__ == "__main__":
    main()
