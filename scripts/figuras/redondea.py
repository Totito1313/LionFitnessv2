#!/usr/bin/env python3
"""Quita las puntas de un trazo SVG: donde dos tramos se cruzan en ángulo, los une en curva.

    from redondea import soften
    soften("M9 5l6 7-6 7", 1.2)      # 1.2: cuánto se come de cada lado de la esquina, en las unidades del dibujo

Los tramos que ya se siguen en curva no se tocan, así que un icono que ya era redondo sale igual.
"""
import math
import re

NUMBER = re.compile(r"[-+]?(?:\d+\.?\d*|\.\d+)(?:[eE][-+]?\d+)?")


def _numbers(command, text):
    """Los números de una orden. En los arcos, las dos banderas pueden ir pegadas."""
    if command not in "aA":
        return [float(n) for n in NUMBER.findall(text)]
    out, i = [], 0
    while True:
        while i < len(text) and text[i] in " ,\t\n":
            i += 1
        if i >= len(text):
            return out
        if len(out) % 7 in (3, 4):
            out.append(float(text[i])); i += 1
        else:
            m = NUMBER.match(text, i); out.append(float(m[0])); i = m.end()


def _arc(p, rx, ry, turn, large, sweep, q):
    if p == q or rx == 0 or ry == 0:
        return [(p, p, q, q)]
    phi = math.radians(turn); c, s = math.cos(phi), math.sin(phi); dx, dy = (p[0] - q[0]) / 2, (p[1] - q[1]) / 2
    x, y = c * dx + s * dy, -s * dx + c * dy; rx, ry = abs(rx), abs(ry); k = x * x / rx / rx + y * y / ry / ry
    if k > 1:
        rx, ry = rx * math.sqrt(k), ry * math.sqrt(k)
    down = rx * rx * y * y + ry * ry * x * x; up = max(0, rx * rx * ry * ry - down); f = (-1 if large == sweep else 1) * math.sqrt(up / down)
    cx, cy = f * rx * y / ry, -f * ry * x / rx; ox, oy = c * cx - s * cy + (p[0] + q[0]) / 2, s * cx + c * cy + (p[1] + q[1]) / 2
    a = math.atan2((y - cy) / ry, (x - cx) / rx); b = math.atan2((-y - cy) / ry, (-x - cx) / rx); d = b - a
    if sweep and d < 0:
        d += 2 * math.pi
    if not sweep and d > 0:
        d -= 2 * math.pi
    n = max(1, math.ceil(abs(d) / (math.pi / 2) - 1e-6)); step = d / n; t = 4 / 3 * math.tan(step / 4); out = []
    at = lambda u, v: (ox + c * rx * u - s * ry * v, oy + s * rx * u + c * ry * v)
    for i in range(n):
        u, v = a + i * step, a + (i + 1) * step
        out.append((at(math.cos(u), math.sin(u)), at(math.cos(u) - t * math.sin(u), math.sin(u) + t * math.cos(u)), at(math.cos(v) + t * math.sin(v), math.sin(v) - t * math.cos(v)), at(math.cos(v), math.sin(v))))
    return out


def parse(d):
    """El trazo en vueltas: cada una, sus tramos en Bézier (una recta es (a, None, None, b)) y si se cierra."""
    loops, now, p, start, last, before = [], [], (0, 0), (0, 0), None, ""
    for command, text in re.findall(r"([MmLlHhVvCcSsQqTtAaZz])([^MmLlHhVvCcSsQqTtAaZz]*)", d):
        n = _numbers(command, text); up, rel = command.upper(), command.islower()
        if up == "Z":
            if math.dist(p, start) > 1e-3:
                now.append((p, None, None, start))
            if now:
                loops.append((now, True))
            now, p, last, before = [], start, None, "Z"; continue
        size = {"M": 2, "L": 2, "H": 1, "V": 1, "C": 6, "S": 4, "Q": 4, "T": 2, "A": 7}[up]
        for i in range(0, len(n), size):
            v = n[i:i + size]; o = p if rel else (0, 0)
            if up == "M" and i == 0:
                if now:
                    loops.append((now, False))
                now, p = [], (v[0] + o[0], v[1] + o[1]); start = p
            elif up in "ML":
                q = (v[0] + o[0], v[1] + o[1]); now.append((p, None, None, q)); p = q
            elif up == "H":
                q = (v[0] + o[0], p[1]); now.append((p, None, None, q)); p = q
            elif up == "V":
                q = (p[0], v[0] + o[1]); now.append((p, None, None, q)); p = q
            elif up in "CS":
                w = [(v[k] + o[0], v[k + 1] + o[1]) for k in range(0, len(v), 2)]
                if up == "S":
                    w.insert(0, (2 * p[0] - last[0], 2 * p[1] - last[1]) if before in ("C", "S") else p)
                now.append((p, *w)); last, p = w[1], w[2]
            elif up in "QT":
                w = [(v[k] + o[0], v[k + 1] + o[1]) for k in range(0, len(v), 2)]
                c = w[0] if up == "Q" else ((2 * p[0] - last[0], 2 * p[1] - last[1]) if before in ("Q", "T") else p); q = w[-1]
                now.append((p, tuple(p[k] + 2 / 3 * (c[k] - p[k]) for k in (0, 1)), tuple(q[k] + 2 / 3 * (c[k] - q[k]) for k in (0, 1)), q)); last, p = c, q
            else:
                q = (v[5] + o[0], v[6] + o[1]); now += _arc(p, v[0], v[1], v[2], int(v[3]), int(v[4]), q); p = q
            before = up
    if now:
        loops.append((now, False))
    return [([s for s in loop if math.dist(s[0], s[3]) > 1e-3 or s[1] and math.dist(s[0], s[1]) > 1e-3], shut) for loop, shut in loops]


def _full(s):
    return s if s[1] else (s[0], tuple(s[0][k] + (s[3][k] - s[0][k]) / 3 for k in (0, 1)), tuple(s[0][k] + (s[3][k] - s[0][k]) * 2 / 3 for k in (0, 1)), s[3])


def _split(s, t):
    a, b, c, d = _full(s); m = lambda p, q: (p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t); ab, bc, cd = m(a, b), m(b, c), m(c, d); x, y = m(ab, bc), m(bc, cd); z = m(x, y)
    return ((a, None, None, z), (z, None, None, d)) if not s[1] else ((a, ab, x, z), (z, y, cd, d))


def _length(s, n=24):
    if not s[1]:
        return math.dist(s[0], s[3])
    p = [_split(s, i / n)[0][3] for i in range(1, n)]; p = [s[0], *p, s[3]]; return sum(math.dist(p[i], p[i + 1]) for i in range(n))


def _cut(s, length):
    """Dónde cae [length] desde el principio del tramo."""
    if not s[1]:
        return length / math.dist(s[0], s[3])
    a, b = 0.0, 1.0
    for _ in range(18):
        m = (a + b) / 2
        if _length(_split(s, m)[0], 12) < length:
            a = m
        else:
            b = m
    return (a + b) / 2


def _way(s, end):
    f = _full(s); order = (f[3], f[2], f[1], f[0]) if end else f
    for q in order[1:]:
        if math.dist(order[0], q) > 1e-4:
            v = (q[0] - order[0][0], q[1] - order[0][1]); n = math.hypot(*v); return ((-v[0] / n, -v[1] / n) if end else (v[0] / n, v[1] / n))
    return (1, 0)


def soften(d, reach, sharp=28, only=None):
    """[sharp]: a partir de cuántos grados es una punta. [only]: si se da, solo las esquinas que cumplan eso, por su sitio."""
    out, moved, loops = [], [], parse(d)
    for loop, shut in loops:
        n = len(loop); sizes = [_length(s) for s in loop]; corner = {}
        for i in range(n if shut else n - 1):
            a, b = loop[i], loop[(i + 1) % n]; u, v = _way(a, True), _way(b, False); turn = math.degrees(math.acos(max(-1, min(1, u[0] * v[0] + u[1] * v[1]))))
            if turn > sharp and n > 1 and (only is None or only(a[3])):
                r = reach(a[3], turn) if callable(reach) else reach; corner[i] = min(r, sizes[i] * 0.48, sizes[(i + 1) % n] * 0.48)
        done = []
        for i, s in enumerate(loop):
            head, tail = corner.get((i - 1) % n if shut or i else -1, 0), corner.get(i, 0); size = sizes[i]
            if tail:
                s = _split(s, _cut(s, size - tail))[0]
            if head:
                s = _split(s, _cut(s, head))[1]
            done.append(s)
            if tail:
                v = loop[i][3]; q = loop[(i + 1) % n]; e = _split(q, _cut(q, tail))[0][3]; p = s[3]; m = tuple((p[k] + e[k]) / 2 for k in (0, 1)); moved.append((v, tuple(v[k] + (m[k] - v[k]) * 0.565 for k in (0, 1)))); done.append((p, tuple(p[k] + (v[k] - p[k]) * 0.58 for k in (0, 1)), tuple(e[k] + (v[k] - e[k]) * 0.58 for k in (0, 1)), e))
        out.append((done, shut))
    # El astil de una flecha acababa en la punta: ahora, donde ha quedado la curva
    where = lambda q: next((b for a, b in moved if math.dist(a, q) < 0.06), q); lines, out = out, []
    for done, shut in lines:
        if not shut:
            done[0] = (where(done[0][0]), *done[0][1:]); done[-1] = (*done[-1][:3], where(done[-1][3]))
        f = lambda *v: " ".join(f"{x:.2f}".rstrip("0").rstrip(".") for x in v); text = "M" + f(*done[0][0])
        for k, s in enumerate(done):
            if not s[1]:
                if not (shut and k == len(done) - 1):
                    text += "L" + f(*s[3])
            else:
                text += "C" + f(*s[1], *s[2], *s[3])
        out.append(text + ("Z" if shut else ""))
    return "".join(out)
