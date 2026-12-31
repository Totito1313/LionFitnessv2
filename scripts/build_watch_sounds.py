"""Los microsonidos del reloj, hechos con fórmulas: python3 scripts/build_watch_sounds.py"""
import math
import random
import struct
import wave
from pathlib import Path

RATE = 44_100
OUT = Path(__file__).resolve().parent.parent / "wear/src/main/res/raw"


def write(name, seconds, sound):
    count = int(RATE * seconds)
    # Los dos últimos milisegundos bajan a cero: sin eso, el corte suena a chasquido
    samples = [sound(i / RATE) * min(1.0, (count - i) / (RATE * 0.002)) for i in range(count)]
    with wave.open(str(OUT / f"{name}.wav"), "wb") as file:
        file.setnchannels(1)
        file.setsampwidth(2)
        file.setframerate(RATE)
        file.writeframes(b"".join(struct.pack("<h", int(max(-1.0, min(1.0, s)) * 32_000)) for s in samples))


def click(pitch, fade, noise, loud):
    """Una ruedecilla que encaja: un golpe seco que se apaga enseguida, con un poco de roce."""
    grain = random.Random(7)
    return lambda t: loud * math.exp(-t / fade) * (math.sin(2 * math.pi * pitch * t) * (1 - noise) + grain.uniform(-1, 1) * noise)


def note(pitch, start, length, loud):
    def at(t):
        t -= start
        if t < 0 or t > length:
            return 0.0
        swell = min(1.0, t / 0.004) * math.exp(-t / (length * 0.34))
        return loud * swell * (math.sin(2 * math.pi * pitch * t) + 0.25 * math.sin(4 * math.pi * pitch * t)) / 1.25
    return at


def together(*notes):
    return lambda t: sum(one(t) for one in notes)


write("tick", 0.014, click(3_100, 0.0022, 0.35, 0.55))
write("tap", 0.022, click(1_900, 0.0042, 0.2, 0.5))
write("limit", 0.045, click(420, 0.012, 0.12, 0.7))
write("done", 0.30, together(note(784, 0, 0.13, 0.5), note(1_175, 0.085, 0.21, 0.55)))
write("rest_over", 0.62, together(note(988, 0, 0.16, 0.6), note(988, 0.17, 0.16, 0.6), note(1_319, 0.34, 0.28, 0.7)))
