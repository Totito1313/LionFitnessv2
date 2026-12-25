#!/usr/bin/env python3
"""Hace app/src/main/assets/competitors.json: qué levantan quienes compiten, por sexo y peso.

Sale de los datos de OpenPowerlifting (https://www.openpowerlifting.org), que son de dominio público. Se le pasa el ZIP que publican:

    python3 scripts/build_competitors.py openpowerlifting-latest.zip

De cada persona cuenta su mejor marca en cada levantamiento, sin equipación (Raw), en competiciones de los tres levantamientos. No se guarda el
nombre de nadie: solo los puntos en los que se parte cada grupo.
"""
import csv, io, json, sys, zipfile

CLASSES = {"M": [59, 66, 74, 83, 93, 105, 120], "F": [47, 52, 57, 63, 69, 76, 84]}
LIFTS = {"squat": "Best3SquatKg", "bench": "Best3BenchKg", "deadlift": "Best3DeadliftKg"}
SHARES = [1] + list(range(5, 100, 5)) + [99]
LEAST = 500


def main(path):
    best = {}
    newest = ""
    with zipfile.ZipFile(path) as z:
        name = next(n for n in z.namelist() if n.endswith(".csv"))
        with z.open(name) as raw:
            rows = csv.reader(io.TextIOWrapper(raw, encoding="utf-8"))
            at = {c: i for i, c in enumerate(next(rows))}
            who, sex, event, gear, kilos, date = (at[c] for c in ("Name", "Sex", "Event", "Equipment", "BodyweightKg", "Date"))
            lifts = [(k, at[c]) for k, c in LIFTS.items()]
            for r in rows:
                if r[event] != "SBD" or r[gear] != "Raw" or r[sex] not in CLASSES or not r[kilos]:
                    continue
                body = float(r[kilos])
                if body < 35:
                    continue
                newest = max(newest, r[date])
                group = next((i for i, top in enumerate(CLASSES[r[sex]]) if body <= top), len(CLASSES[r[sex]]))
                for lift, i in lifts:
                    if r[i] and float(r[i]) > 0:
                        key = (r[sex], group, lift, r[who])
                        if float(r[i]) > best.get(key, 0):
                            best[key] = float(r[i])
    groups = {}
    for (s, group, lift, _), value in best.items():
        groups.setdefault((s, group, lift), []).append(value)
    out = {"until": newest, "shares": SHARES, "classes": CLASSES, "lifts": {}}
    for (s, group, lift), values in sorted(groups.items()):
        values.sort()
        assert len(values) >= LEAST, (s, group, lift, len(values))
        points = [round(values[min(len(values) - 1, int(len(values) * share / 100))] * 2) / 2 for share in SHARES]
        out["lifts"].setdefault(s, {}).setdefault(lift, []).append({"people": len(values), "kilos": points})
    with open("app/src/main/assets/competitors.json", "w", encoding="utf-8", newline="\n") as f:
        json.dump(out, f, ensure_ascii=False, separators=(",", ":"))
    for s in CLASSES:
        for lift in LIFTS:
            print(s, lift, [(g["people"], g["kilos"][10]) for g in out["lifts"][s][lift]])


main(sys.argv[1])
