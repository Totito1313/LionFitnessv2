import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/**
 * Dibuja las figuras de los ejercicios a partir de posturas escritas en figuras.txt: un esqueleto articulado, siempre con cabeza, y el material.
 *
 *     java scripts/figuras/Figuras.java                             rehace los dibujos y la lista de Kotlin
 *     java scripts/figuras/Figuras.java hoja X.html [filtro] [columnas]   una lámina para mirarlas
 *
 * Medidas sobre una rejilla de 24, con el suelo en 23. Los ángulos, en grados: 0 a la derecha, 90 hacia arriba. Cada pieza es un campo de distancias, así
 * que unir y recortar es quedarse con el menor o el mayor, y todas las esquinas salen redondas.
 */
public class Figuras {
    static final double HEAD = 2.0, NECK = 0.5, TORSO = 5.3, SIDE = 3.7, UPPER = 3.9, FORE = 3.6, ARM = 1.95, HAND = 1.75, THIGH = 4.8, SHIN = 4.7, LEG = 2.9, CALF = 2.45, FOOT = 2.05;
    static final double GAP = 0.42, THIN = 0.7, BAR = 0.8;

    record P(double x, double y) {
        P to(double angle, double length) { double a = Math.toRadians(angle); return new P(x + Math.cos(a) * length, y - Math.sin(a) * length); }
        P mix(P o, double t) { return new P(x + (o.x - x) * t, y + (o.y - y) * t); }
        double far(P o) { return Math.hypot(o.x - x, o.y - y); }
        double angle(P o) { return Math.toDegrees(Math.atan2(y - o.y, o.x - x)); }
        P mirror(double c) { return new P(2 * c - x, y); }
    }

    // ── Campos de distancia ─────────────────────────────────────────────────
    static final double LEFT = -9, TOP = -9, STEP = 0.07; static final int N = 600;
    interface F { double at(double x, double y); }

    /** Lo que mide cada punto de la rejilla hasta el borde: negativo, dentro. */
    static class Shape {
        final float[] d; Shape(float[] d) { this.d = d; }
        static Shape of(F f) { float[] d = new float[N * N]; for (int j = 0, k = 0; j < N; j++) for (int i = 0; i < N; i++, k++) d[k] = (float) f.at(LEFT + i * STEP, TOP + j * STEP); return new Shape(d); }
        static Shape none() { float[] d = new float[N * N]; Arrays.fill(d, 1e3f); return new Shape(d); }
        Shape plus(Shape o) { float[] r = new float[d.length]; for (int i = 0; i < r.length; i++) r[i] = Math.min(d[i], o.d[i]); return new Shape(r); }
        /** Unidas en curva: [k] es lo que abarca el rincón. */
        Shape soft(Shape o, double k) { float[] r = new float[d.length]; for (int i = 0; i < r.length; i++) r[i] = (float) smin(d[i], o.d[i], k); return new Shape(r); }
        /** Sin [o] ni el aire que lleva alrededor. */
        Shape minus(Shape o, double gap) { float[] r = new float[d.length]; for (int i = 0; i < r.length; i++) r[i] = (float) Math.max(d[i], gap - o.d[i]); return new Shape(r); }
        Shape grown(double by) { float[] r = new float[d.length]; for (int i = 0; i < r.length; i++) r[i] = (float) (d[i] - by); return new Shape(r); }
        /** Las distancias de verdad cerca del borde: después de recortar ya no lo son. */
        Shape true_() {
            float far = 0.8f; float[] r = new float[d.length]; for (int i = 0; i < r.length; i++) r[i] = d[i] < 0 ? -far : far; int reach = (int) Math.ceil(far / STEP) + 1;
            for (List<P> loop : outline(this)) for (int i = 0; i < loop.size(); i++) {
                P a = loop.get(i), b = loop.get((i + 1) % loop.size()); double ex = b.x - a.x, ey = b.y - a.y, len = ex * ex + ey * ey; int ci = (int) ((a.x - LEFT) / STEP), cj = (int) ((a.y - TOP) / STEP);
                for (int j = Math.max(0, cj - reach); j <= Math.min(N - 1, cj + reach); j++) for (int q = Math.max(0, ci - reach); q <= Math.min(N - 1, ci + reach); q++) {
                    double wx = LEFT + q * STEP - a.x, wy = TOP + j * STEP - a.y, t = len < 1e-12 ? 0 : Math.max(0, Math.min(1, (wx * ex + wy * ey) / len)); float v = (float) Math.hypot(wx - ex * t, wy - ey * t); int k = j * N + q; if (v < Math.abs(r[k])) r[k] = d[k] < 0 ? -v : v;
                }
            }
            return new Shape(r);
        }
        /** Redondea lo que haya quedado en punta, por fuera y por dentro. */
        Shape rounded(double out, double in) { return true_().grown(-out).true_().grown(out + in).true_().grown(-in); }
        boolean isEmpty() { for (float v : d) if (v < 0) return false; return true; }
    }
    static double smin(double a, double b, double k) { double h = Math.max(k - Math.abs(a - b), 0) / k; return Math.min(a, b) - h * h * k / 4; }

    static Shape plus(Shape... all) { Shape out = Shape.none(); for (Shape s : all) if (s != null) out = out.plus(s); return out; }
    static Shape disc(P c, double r) { return Shape.of((x, y) -> Math.hypot(x - c.x, y - c.y) - r); }
    static Shape hoop(P c, double r, double wide) { return Shape.of((x, y) -> Math.abs(Math.hypot(x - c.x, y - c.y) - r + wide / 2) - wide / 2); }

    /** Un palo de puntas redondas que puede ir de más a menos. */
    static F stickAt(P a, P b, double wide, double end) {
        double h = a.far(b), r1 = wide / 2, r2 = end / 2; if (h < 1e-6) return (x, y) -> Math.hypot(x - a.x, y - a.y) - r1;
        double ux = (b.x - a.x) / h, uy = (b.y - a.y) / h, s = (r1 - r2) / h, c = Math.sqrt(1 - s * s);
        return (x, y) -> { double dx = x - a.x, dy = y - a.y, py = dx * ux + dy * uy, px = Math.abs(-dx * uy + dy * ux), k = -s * px + c * py; return k < 0 ? Math.hypot(px, py) - r1 : k > c * h ? Math.hypot(px, py - h) - r2 : px * c + py * s - r1; };
    }
    static Shape stick(P a, P b, double wide, double end) { return Shape.of(stickAt(a, b, wide, end)); }
    static Shape line(double wide, P... p) { F[] all = new F[p.length - 1]; for (int i = 0; i < all.length; i++) all[i] = stickAt(p[i], p[i + 1], wide, wide); return Shape.of((x, y) -> { double d = 1e9; for (F f : all) d = Math.min(d, f.at(x, y)); return d; }); }

    /** Una caja de esquinas redondas, girada [angle] alrededor de su centro o de [about]. */
    static Shape box(P c, double w, double h, double r, double angle, P about) {
        double a = Math.toRadians(angle), cos = Math.cos(a), sin = Math.sin(a), hw = w / 2 - r, hh = h / 2 - r;
        return Shape.of((x, y) -> { double dx = x - about.x, dy = y - about.y, qx = dx * cos - dy * sin + about.x - c.x, qy = dx * sin + dy * cos + about.y - c.y, ax = Math.abs(qx) - hw, ay = Math.abs(qy) - hh; return Math.hypot(Math.max(ax, 0), Math.max(ay, 0)) + Math.min(Math.max(ax, ay), 0) - r; });
    }
    static Shape rect(double x, double y, double w, double h, double r) { P c = new P(x + w / 2, y + h / 2); return box(c, w, h, Math.min(r, Math.min(w, h) / 2), 0, c); }

    static Shape polygon(double round, P... v) {
        return Shape.of((x, y) -> {
            double d = 1e9; boolean in = false;
            for (int i = 0, j = v.length - 1; i < v.length; j = i++) {
                double ex = v[j].x - v[i].x, ey = v[j].y - v[i].y, wx = x - v[i].x, wy = y - v[i].y, t = Math.max(0, Math.min(1, (wx * ex + wy * ey) / (ex * ex + ey * ey))); d = Math.min(d, Math.hypot(wx - ex * t, wy - ey * t));
                if ((v[i].y > y) != (v[j].y > y) && x < ex * (y - v[i].y) / ey + v[i].x) in = !in;
            }
            return (in ? -d : d) - round;
        });
    }

    static Shape arc(P c, double r, double from, double sweep, double wide) {
        int n = Math.max(6, (int) (Math.abs(sweep) / 9)); P[] p = new P[n + 1]; for (int i = 0; i <= n; i++) p[i] = c.to(from + sweep * i / n, r); return line(wide, p);
    }

    // ── El cuerpo ───────────────────────────────────────────────────────────
    static P bend(P from, P to, double a, double b, int side) {
        double d = Math.max(Math.min(from.far(to), a + b - 0.01), Math.abs(a - b) + 0.01); return from.to(from.angle(to) + side * Math.toDegrees(Math.acos((a * a + d * d - b * b) / (2 * a * d))), a);
    }
    static double[] numbers(String text) { return Arrays.stream(text.split(",")).mapToDouble(Double::parseDouble).toArray(); }

    static P[] limb(P joint, String value, boolean target, double a, double b) {
        double[] n = numbers(value);
        if (target) { P end = new P(n[0], n[1]); if (joint.far(end) > a + b) { double t = joint.angle(end); return new P[]{joint, joint.to(t, a), joint.to(t, a + b)}; } return new P[]{joint, bend(joint, end, a, b, n.length > 2 && n[2] < 0 ? -1 : 1), end}; }
        P mid = joint.to(n[0], a * (n.length > 2 ? n[2] : 1)); return new P[]{joint, mid, mid.to(n[1], b * (n.length > 3 ? n[3] : 1))};
    }
    static P[] mirrored(P[] l, double c) { return l == null ? null : new P[]{l[0].mirror(c), l[1].mirror(c), l[2].mirror(c)}; }

    /** Cuanto más doblada, más curva lleva por dentro: estirada no abulta. */
    static double turn(P[] l, double most) { return Math.max(0.02, most * Math.abs(Math.sin(Math.toRadians(l[0].angle(l[1]) - l[1].angle(l[2]))))); }
    static Shape arm(P[] l) { return l == null ? Shape.none() : stick(l[0], l[1], ARM + 0.25, ARM).soft(stick(l[1], l[2], ARM, HAND), turn(l, 0.6)); }
    static Shape leg(P[] l) { return l == null ? Shape.none() : stick(l[0], l[1], LEG, CALF).soft(stick(l[1], l[2], CALF, FOOT), turn(l, 0.9)); }
    /** Lo que se recorta alrededor de un brazo: desde un poco más abajo del hombro, que queda unido al cuerpo. */
    static Shape slit(P[] l) { return l == null ? Shape.none() : plus(stick(l[0].mix(l[1], 0.42), l[1], ARM, ARM), stick(l[1], l[2], ARM, HAND)); }

    // ── El material ─────────────────────────────────────────────────────────
    static Shape dumbbell(P o, double angle, double k) {
        double g = 1.55 * k; return plus(line(0.85 * k, o.to(angle, -g), o.to(angle, g)), box(new P(o.x - g - 0.1 * k, o.y), 1.3 * k, 2.9 * k, 0.5 * k, angle, o), box(new P(o.x + g + 0.1 * k, o.y), 1.3 * k, 2.9 * k, 0.5 * k, angle, o));
    }
    static Shape plate(P at, double r) { return hoop(at, r, r * 0.6).plus(disc(at, r * 0.17)); }
    static Shape kettlebell(P hand, double angle, double k) { return plus(hoop(hand.to(angle, 0.85 * k), 1.4 * k, 0.68 * k), disc(hand.to(angle, 3.15 * k), 1.9 * k)); }

    /** La barra de frente, con sus discos a los lados. */
    static Shape barbell(P l, P r, double out, double k) {
        P c = l.mix(r, 0.5); double angle = l.angle(r); Shape a = line(BAR, c.to(angle, -out - 2.1 * k), c.to(angle, out + 2.1 * k));
        for (int s = -1; s <= 1; s += 2) a = plus(a, box(new P(c.x + s * out, c.y), 1.15 * k, 4.8 * k, 0.5 * k, angle, c), box(new P(c.x + s * (out + 1.35 * k), c.y), 1.0 * k, 3.0 * k, 0.45 * k, angle, c));
        return a;
    }
    static Shape bench(P a, P b, double floor) {
        P l = a.x < b.x ? a : b, r = a.x < b.x ? b : a; double lean = Math.min(1.2, (r.x - l.x) * 0.08), tilt = Math.abs(l.y - r.y); P one = l.mix(r, 0.17), two = l.mix(r, 0.83);
        return plus(line(1.35, a, b), line(BAR, one, new P(one.x - lean, floor)), line(BAR, two, new P(two.x + lean, floor)), tilt > 2 ? line(BAR, new P(one.x - lean, floor), new P(two.x + lean, floor)) : null);
    }
    static Shape head(P tip, double angle) { return line(0.75, tip.to(angle + 140, 1.4), tip, tip.to(angle - 140, 1.4)); }
    static Shape arrow(P at, double angle, double length) { return line(0.75, at, at.to(angle, length)).plus(head(at.to(angle, length), angle)); }
    static Shape turn(P c, double r, double from, double sweep) { return arc(c, r, from, sweep, 0.75).plus(head(c.to(from + sweep, r), from + sweep + (sweep > 0 ? 78 : -78))); }
    static Shape swiss(P c, double r) { return r < 2.4 ? disc(c, r).minus(arc(c.to(150, r * 1.25), r * 1.05, -70, 80, 0.02), 0.24).minus(arc(c.to(-30, r * 1.25), r * 1.05, 110, 80, 0.02), 0.24) : disc(c, r).minus(arc(c, r * 0.62, 105, 60, 0.02), 0.32); }
    static Shape pulley(P c) { return hoop(c, 1.15, 0.7); }

    static Shape draw(String spec) {
        boolean front = false; Map<String, String> pose = new HashMap<>(); List<String[]> gear = new ArrayList<>(); Set<String> flags = new HashSet<>();
        for (String token : spec.trim().split("\\s+")) {
            int cut = token.indexOf('='); String key = cut < 0 ? token : token.substring(0, cut), value = cut < 0 ? "" : token.substring(cut + 1);
            if (key.equals("F")) front = true; else if (key.length() == 1 && "pthabABlmLM".contains(key)) pose.put(key, value); else if (List.of("over", "smooth", "joined", "behind", "cross").contains(key)) flags.add(key); else gear.add(new String[]{key, value});
        }
        P pelvis = new P(12, 12.8); if (pose.containsKey("p")) { double[] n = numbers(pose.get("p")); pelvis = new P(n[0], n[1]); }
        double torso = pose.containsKey("t") ? Double.parseDouble(pose.get("t")) : 90, nod = pose.containsKey("h") ? Double.parseDouble(pose.get("h")) : torso, across = torso - 90, c = pelvis.x;
        P chest = pelvis.to(torso, TORSO), skull = front ? chest.to(torso, 0.3).to(nod, 1.05 + NECK + HEAD) : chest.to(nod, SIDE / 2 + NECK + HEAD - 0.05);
        P sr = front ? chest.to(across, 2.7).to(torso, 0.2) : chest, sl = front ? chest.to(across + 180, 2.7).to(torso, 0.2) : chest, hr = front ? pelvis.to(across, 1.35) : pelvis, hl = front ? pelvis.to(across + 180, 1.35) : pelvis;
        P[] near = pose.containsKey("a") ? limb(sr, pose.get("a"), false, UPPER, FORE) : pose.containsKey("A") ? limb(sr, pose.get("A"), true, UPPER, FORE) : null;
        P[] leg = pose.containsKey("l") ? limb(hr, pose.get("l"), false, THIGH, SHIN) : pose.containsKey("L") ? limb(hr, pose.get("L"), true, THIGH, SHIN) : limb(hr, front ? "-87,-87" : "-90,-90", false, THIGH, SHIN);
        P[] far = pose.containsKey("b") ? limb(sl, pose.get("b"), false, UPPER, FORE) : pose.containsKey("B") ? limb(sl, pose.get("B"), true, UPPER, FORE) : front ? mirrored(near, c) : null;
        P[] other = pose.containsKey("m") ? limb(hl, pose.get("m"), false, THIGH, SHIN) : pose.containsKey("M") ? limb(hl, pose.get("M"), true, THIGH, SHIN) : front ? mirrored(leg, c) : null;

        Shape face = disc(skull, HEAD), nearArm = arm(near), farArm = arm(far), nearLeg = leg(leg), farLeg = leg(other), core;
        if (front) {
            P h1 = pelvis.to(across, 1.45), h2 = pelvis.to(across + 180, 1.45); Shape trunk = polygon(1.05, sl, sr, h1.mix(sr, 0.35).to(across + 180, 0.2), h1, h2, h2.mix(sl, 0.35).to(across, 0.2));
            core = flags.contains("cross") ? trunk.soft(nearLeg, 0.5) : trunk.soft(nearLeg.soft(farLeg, 0.25), 0.5);
            if (flags.contains("cross")) core = core.plus(farLeg.minus(nearLeg, GAP)).soft(trunk, 0.4);
            Shape arms = nearArm.plus(farArm);
            if (flags.contains("over")) core = core.minus(arms, GAP).plus(arms.minus(face, GAP));
            else if (flags.contains("behind")) core = core.plus(arms.minus(core.plus(face), GAP));
            else { Shape cut = slit(near).plus(slit(far)); core = core.minus(cut, GAP).soft(arms.minus(face, GAP), 0.3); }
        } else {
            core = stick(chest, pelvis, SIDE, SIDE - 0.35).soft(nearLeg, Math.max(0.05, 1.1 * Math.abs(Math.sin(Math.toRadians(torso + 180 - leg[0].angle(leg[1]))))));
            Shape back = farLeg.minus(core, GAP), behind = farArm.minus(core.plus(face), GAP);
            core = flags.contains("joined") ? core.soft(farLeg, 0.6) : core.plus(back); core = core.plus(behind);
            if (near != null) { if (flags.contains("smooth")) core = core.soft(nearArm, 0.6); else { Shape cut = slit(near); core = core.minus(cut, GAP).soft(nearArm.minus(face, GAP), 0.3); } }
        }
        // La cabeza, siempre entera y por delante
        Shape body = core.minus(face, 0.52).plus(face), under = Shape.none(), over = Shape.none(); boolean isTwo = pose.containsKey("b") || pose.containsKey("B");
        P hand = near == null ? chest : near[2], hand2 = far == null ? hand : far[2]; double floor = 23;
        for (String[] g : gear) {
            double[] n = g[1].isEmpty() ? new double[0] : numbers(g[1]); double one = n.length > 0 ? n[0] : Double.NaN, k = n.length > 1 ? n[1] : 1;
            switch (g[0]) {
                case "bb" -> over = over.plus(front ? barbell(hand2, hand, n.length > 0 ? one : 7.2, k) : plate(hand, n.length > 0 ? one : 2.7));
                case "bbk" -> under = under.plus(barbell(hand2, hand, n.length > 0 ? one : 7.2, k));
                // Vista de lado, la barra en la espalda o por delante de los hombros
                case "bbback" -> over = over.plus(plate(chest.to(torso + 90, 1.7).to(torso, -0.1), n.length > 0 ? one : 2.3));
                case "bbfront" -> over = over.plus(plate(chest.to(torso - 90, 1.9).to(torso, 0.1), n.length > 0 ? one : 2.3));
                case "bbat" -> over = over.plus(plate(new P(n[0], n[1]), n.length > 2 ? n[2] : 2.7));
                case "bar" -> { double r = n.length > 0 ? one : 4.5; if (front) { P m = hand.mix(hand2, 0.5); double t = hand2.angle(hand); over = over.plus(line(1.0, m.to(t, -r), m.to(t, r))); } else over = over.plus(line(1.0, hand.to(n.length > 1 ? n[1] : 0, -r / 2), hand.to(n.length > 1 ? n[1] : 0, r / 2))); }
                case "db" -> { double at = n.length > 0 ? one : 0; over = over.plus(dumbbell(hand, at, k)); if (n.length > 2) over = over.plus(dumbbell(hand2, n[2], k)); else if (front && !isTwo) over = over.plus(dumbbell(hand2, 180 - at, k)); }
                case "dbf" -> over = over.plus(dumbbell(hand2, n.length > 0 ? one : 0, k));
                case "dbat" -> over = over.plus(dumbbell(new P(n[0], n[1]), n[2], n.length > 3 ? n[3] : 1));
                case "kb" -> { double at = n.length > 0 ? one : -90; over = over.plus(kettlebell(hand, at, k)); if (n.length > 2) over = over.plus(kettlebell(hand2, n[2], k)); else if (front && !isTwo) over = over.plus(kettlebell(hand2, 180 - at, k)); }
                case "kbf" -> over = over.plus(kettlebell(hand2, n.length > 0 ? one : -90, k));
                case "disc" -> over = over.plus(plate(n.length > 2 ? new P(n[1], n[2]) : hand, n.length > 0 ? one : 2));
                case "med" -> over = over.plus(swiss(n.length > 2 ? new P(n[1], n[2]) : hand, n.length > 0 ? one : 2));
                case "ring" -> over = plus(over, hoop(hand, 1.6, 0.7), hoop(hand2, 1.6, 0.7));
                case "cable", "band", "rope", "cablef", "bandf" -> { P to = new P(n[0], n[1]), from = n.length > 3 ? new P(n[2], n[3]) : g[0].endsWith("f") ? hand2 : hand; Shape l = line(g[0].equals("rope") ? 0.8 : THIN, from, to); under = under.plus(g[0].startsWith("cable") ? l.minus(disc(to, 1.0), 0).plus(pulley(to)) : g[0].startsWith("band") ? l.plus(disc(to, 0.65)) : l); }
                case "tower" -> { double x = n[0], top = n.length > 1 ? n[1] : 1.2; under = plus(under, line(BAR, new P(x, top), new P(x, floor)), line(BAR, new P(x + 3.2, top), new P(x + 3.2, floor)), line(BAR, new P(x, top), new P(x + 3.2, top)), line(BAR, new P(x - 0.9, floor), new P(x + 4.1, floor)), rect(x + 0.95, floor - 7.4, 1.3, 5.8, 0.4)); }
                case "bench" -> under = under.plus(bench(new P(n[0], n[1]), new P(n[2], n[3]), n.length > 4 ? n[4] : floor));
                // El respaldo, pegado a la espalda (o al pecho, con -1), de tanto a tanto desde la cadera; y el asiento
                case "pad" -> { double off = 3.0 * (n.length > 2 ? n[2] : 1); P q = pelvis.to(torso + 90, off); P a = q.to(torso, n[0]), b = q.to(torso, n[1]); if (a.y > 1 && Math.abs(Math.sin(Math.toRadians(torso))) > 0.95) under = under.plus(line(1.35, a, b)).plus(line(BAR, a, new P(a.x, floor))); else under = under.plus(bench(a, b, floor)); }
                case "hip" -> under = under.plus(line(1.35, new P(pelvis.x + (n.length > 1 ? n[1] : -1.2), pelvis.y + 2.75), new P(pelvis.x + n[0], pelvis.y + 2.75)));
                case "post" -> under = plus(under, line(1.0, new P(n[0], n[1]), new P(n[0], floor)), line(BAR, new P(n[0] - 1.6, floor), new P(n[0] + 1.6, floor)));
                case "seat" -> { double w = n.length > 2 ? n[2] : 5; under = plus(under, line(1.35, new P(n[0] - w / 2, n[1]), new P(n[0] + w / 2, n[1])), line(1.0, new P(n[0], n[1]), new P(n[0], floor)), line(BAR, new P(n[0] - 1.6, floor), new P(n[0] + 1.6, floor))); }
                case "floor" -> { double y = n.length > 2 ? n[2] : floor + 0.4; under = under.plus(line(BAR, new P(n[0], y), new P(n[1], y))); }
                case "box" -> under = under.plus(rect(n[0], n[1], n[2], n[3], 0.7));
                case "ball" -> under = under.plus(swiss(new P(n[0], n[1]), n[2]));
                case "bosu" -> { double y0 = n[1], r = n[2]; P o = new P(n[0], y0); under = plus(under, Shape.of((x, y) -> -smin(-(Math.hypot(x - o.x, y - y0) - r), -(y - y0), 0.5)), line(1.0, new P(o.x - r - 0.3, y0 + 1.0), new P(o.x + r + 0.3, y0 + 1.0))); }
                case "line", "top" -> { P[] q = new P[(n.length - 1) / 2]; for (int i = 0; i < q.length; i++) q[i] = new P(n[1 + 2 * i], n[2 + 2 * i]); Shape l = line(n[0], q); if (g[0].equals("top")) over = over.plus(l); else under = under.plus(l); }
                case "circ" -> under = under.plus(disc(new P(n[0], n[1]), n[2]));
                case "hoop" -> under = under.plus(hoop(new P(n[0], n[1]), n[2], n[3]));
                case "arrow" -> under = under.plus(arrow(new P(n[0], n[1]), n[2], n[3]));
                case "turn" -> under = under.plus(turn(new P(n[0], n[1]), n[2], n[3], n[4]));
                case "rail" -> under = plus(under, line(BAR, new P(n[0], n.length > 1 ? n[1] : 0.8), new P(n[0], floor)), line(BAR, new P(n[0] - 1.4, floor), new P(n[0] + 1.4, floor)));
                case "rails" -> { for (int i = 0; i < 2; i++) under = under.plus(line(BAR, new P(n[i], 1), new P(n[i], floor))); if (n.length > 2) under = under.plus(line(BAR, new P(n[0], 1), new P(n[1], 1))); }
                default -> throw new IllegalArgumentException("no sé qué es «" + g[0] + "»");
            }
        }
        // Lo de delante se recorta con su aire del cuerpo, y el cuerpo, de lo de detrás. De frente, las manos agarran por encima
        if (!over.isEmpty()) { over = over.minus(face, GAP); body = body.minus(over, GAP).plus(over).plus(face); }
        if (front && !over.isEmpty() && near != null && gear.stream().noneMatch(g -> g[0].equals("ring"))) body = body.plus(plus(disc(hand, HAND / 2 + 0.05), disc(hand2, HAND / 2 + 0.05)).minus(face, GAP));
        return body.plus(under.minus(body, GAP));
    }

    // ── Del campo a las curvas ──────────────────────────────────────────────
    /** El borde de la figura, en vueltas cerradas. */
    static List<List<P>> outline(Shape s) {
        float[] d = s.d; Map<Long, P> points = new HashMap<>(); Map<Long, Long> next = new HashMap<>();
        for (int j = 0; j < N - 1; j++) for (int i = 0; i < N - 1; i++) {
            float a = d[j * N + i], b = d[j * N + i + 1], c = d[(j + 1) * N + i + 1], e = d[(j + 1) * N + i]; int kind = (a < 0 ? 1 : 0) | (b < 0 ? 2 : 0) | (c < 0 ? 4 : 0) | (e < 0 ? 8 : 0); if (kind == 0 || kind == 15) continue;
            long up = key(i, j, 0), right = key(i + 1, j, 1), down = key(i, j + 1, 0), left = key(i, j, 1);
            if (a < 0 != b < 0) points.computeIfAbsent(up, z -> at(z, d)); if (b < 0 != c < 0) points.computeIfAbsent(right, z -> at(z, d)); if (c < 0 != e < 0) points.computeIfAbsent(down, z -> at(z, d)); if (e < 0 != a < 0) points.computeIfAbsent(left, z -> at(z, d));
            switch (kind) {
                case 1 -> next.put(left, up); case 2 -> next.put(up, right); case 3 -> next.put(left, right); case 4 -> next.put(right, down); case 6 -> next.put(up, down); case 7 -> next.put(left, down); case 8 -> next.put(down, left);
                case 9 -> next.put(down, up); case 11 -> next.put(down, right); case 12 -> next.put(right, left); case 13 -> next.put(right, up); case 14 -> next.put(up, left);
                case 5 -> { next.put(left, up); next.put(right, down); } case 10 -> { next.put(up, right); next.put(down, left); }
            }
        }
        List<List<P>> loops = new ArrayList<>();
        while (!next.isEmpty()) { long start = Collections.min(next.keySet()); List<P> loop = new ArrayList<>(); Long k = start; while (k != null && next.containsKey(k)) { loop.add(points.get(k)); k = next.remove(k); } if (loop.size() > 8 && area(loop) > 0.12) loops.add(loop); }
        return loops;
    }
    static long key(int i, int j, int side) { return ((long) j * N + i) * 2 + side; }
    static P at(long key, float[] d) { int side = (int) (key % 2), k = (int) (key / 2), i = k % N, j = k / N; float a = d[k], b = side == 0 ? d[k + 1] : d[k + N]; double t = a / (a - b); return new P(LEFT + (i + (side == 0 ? t : 0)) * STEP, TOP + (j + (side == 1 ? t : 0)) * STEP); }
    /** Hacia dónde gira la vuelta: el borde de una pieza y el de un hueco van al revés. */
    static double turning(List<P> l) { double s = 0; for (int i = 0; i < l.size(); i++) { P a = l.get(i), b = l.get((i + 1) % l.size()); s += a.x * b.y - b.x * a.y; } return s; }
    static double area(List<P> l) { double s = 0; for (int i = 0; i < l.size(); i++) { P a = l.get(i), b = l.get((i + 1) % l.size()); s += a.x * b.y - b.x * a.y; } return Math.abs(s) / 2; }

    /** Curvas de Bézier por los puntos (Schneider): pocas, y sin picos entre una y otra. */
    static void fit(P[] p, int a, int b, P t1, P t2, double error, List<P[]> out) {
        if (b - a == 1) { double d = p[a].far(p[b]) / 3; out.add(new P[]{p[a], new P(p[a].x + t1.x * d, p[a].y + t1.y * d), new P(p[b].x + t2.x * d, p[b].y + t2.y * d), p[b]}); return; }
        double[] u = new double[b - a + 1]; for (int i = 1; i < u.length; i++) u[i] = u[i - 1] + p[a + i].far(p[a + i - 1]); for (int i = 1; i < u.length; i++) u[i] /= u[u.length - 1];
        P[] c = null; int worst = (a + b) / 2; double most = 0;
        for (int round = 0; round < 6; round++) {
            c = bezier(p, a, b, u, t1, t2); most = 0; for (int i = a + 1; i < b; i++) { P q = on(c, u[i - a]); double d = q.far(p[i]); if (d > most) { most = d; worst = i; } }
            if (most < error) { out.add(c); return; } if (most > error * 6) break;
            for (int i = 1; i < u.length - 1; i++) u[i] = closer(c, p[a + i], u[i]);
        }
        P v = tangent(p, worst); fit(p, a, worst, t1, new P(-v.x, -v.y), error, out); fit(p, worst, b, v, t2, error, out);
    }
    static P tangent(P[] p, int i) { int n = p.length - 1; P a = p[((i - 2) % n + n) % n], b = p[(i + 2) % n]; double d = a.far(b); return new P((b.x - a.x) / d, (b.y - a.y) / d); }
    static P on(P[] c, double t) { double s = 1 - t, a = s * s * s, b = 3 * s * s * t, d = 3 * s * t * t, e = t * t * t; return new P(a * c[0].x + b * c[1].x + d * c[2].x + e * c[3].x, a * c[0].y + b * c[1].y + d * c[2].y + e * c[3].y); }
    static double closer(P[] c, P p, double t) {
        double s = 1 - t, dx = 3 * (s * s * (c[1].x - c[0].x) + 2 * s * t * (c[2].x - c[1].x) + t * t * (c[3].x - c[2].x)), dy = 3 * (s * s * (c[1].y - c[0].y) + 2 * s * t * (c[2].y - c[1].y) + t * t * (c[3].y - c[2].y));
        double ex = 6 * (s * (c[2].x - 2 * c[1].x + c[0].x) + t * (c[3].x - 2 * c[2].x + c[1].x)), ey = 6 * (s * (c[2].y - 2 * c[1].y + c[0].y) + t * (c[3].y - 2 * c[2].y + c[1].y)); P q = on(c, t); double up = (q.x - p.x) * dx + (q.y - p.y) * dy, down = dx * dx + dy * dy + (q.x - p.x) * ex + (q.y - p.y) * ey;
        return Math.abs(down) < 1e-9 ? t : Math.max(0, Math.min(1, t - up / down));
    }
    static P[] bezier(P[] p, int a, int b, double[] u, P t1, P t2) {
        double c00 = 0, c01 = 0, c11 = 0, x0 = 0, x1 = 0; P s = p[a], e = p[b];
        for (int i = 0; i < u.length; i++) { double t = u[i], r = 1 - t, b0 = r * r * r, b1 = 3 * r * r * t, b2 = 3 * r * t * t, b3 = t * t * t, ax = t1.x * b1, ay = t1.y * b1, bx = t2.x * b2, by = t2.y * b2, qx = p[a + i].x - (s.x * (b0 + b1) + e.x * (b2 + b3)), qy = p[a + i].y - (s.y * (b0 + b1) + e.y * (b2 + b3)); c00 += ax * ax + ay * ay; c01 += ax * bx + ay * by; c11 += bx * bx + by * by; x0 += ax * qx + ay * qy; x1 += bx * qx + by * qy; }
        double det = c00 * c11 - c01 * c01, d = s.far(e), l = Math.abs(det) < 1e-12 ? 0 : (x0 * c11 - x1 * c01) / det, r = Math.abs(det) < 1e-12 ? 0 : (c00 * x1 - c01 * x0) / det; if (l < d * 1e-3 || r < d * 1e-3) l = r = d / 3;
        return new P[]{s, new P(s.x + t1.x * l, s.y + t1.y * l), new P(e.x + t2.x * r, e.y + t2.y * r), e};
    }

    /** Una curva que es una recta se escribe como recta. */
    static boolean flat(P[] c) { double d = c[0].far(c[3]); return d < 0.05 || Math.max(off(c[0], c[3], c[1], d), off(c[0], c[3], c[2], d)) < 0.02; }
    static double off(P a, P b, P p, double d) { return Math.abs((b.x - a.x) * (p.y - a.y) - (b.y - a.y) * (p.x - a.x)) / d; }

    static String num(double v) { String s = String.format(Locale.ROOT, "%.2f", v).replaceAll("0+$", "").replaceAll("\\.$", ""); return s.equals("-0") || s.isEmpty() ? "0" : s.replaceFirst("^(-?)0\\.", "$1."); }
    static double cent(double v) { return Math.round(v * 100) / 100.0; }

    /** La figura, centrada y del mismo tamaño que las demás: solo se encoge lo que no cabe. */
    static String path(String spec) {
        List<List<P>> loops = outline(draw(spec).rounded(0.22, 0.14)); double l = 1e9, t = 1e9, r = -1e9, b = -1e9; for (var o : loops) for (P p : o) { l = Math.min(l, p.x); r = Math.max(r, p.x); t = Math.min(t, p.y); b = Math.max(b, p.y); }
        double k = Math.min(1.08, Math.min(23 / (r - l), 23 / (b - t))), cx = (l + r) / 2, cy = (t + b) / 2; StringBuilder out = new StringBuilder();
        for (var o : loops) {
            P[] p = new P[o.size() + 1]; for (int i = 0; i < p.length; i++) { P q = o.get(i % o.size()); p[i] = new P(12 + (q.x - cx) * k, 12 + (q.y - cy) * k); }
            List<P[]> curves = new ArrayList<>(); int half = p.length / 2; P a = tangent(p, 0), m = tangent(p, half); fit(p, 0, half, a, new P(-m.x, -m.y), 0.016, curves); fit(p, half, p.length - 1, m, new P(-a.x, -a.y), 0.016, curves);
            double x = cent(p[0].x), y = cent(p[0].y); out.append('M').append(num(x)).append(',').append(num(y));
            for (P[] c : curves) { if (flat(c)) { String u = num(c[3].x - x), v = num(c[3].y - y); out.append('l').append(u).append(v.startsWith("-") ? "" : ",").append(v); x = cent(x + cent(c[3].x - x)); y = cent(y + cent(c[3].y - y)); continue; } out.append('c'); for (int i = 1; i < 4; i++) { String u = num(c[i].x - x), v = num(c[i].y - y); out.append(i > 1 && !u.startsWith("-") ? "," : "").append(u).append(v.startsWith("-") ? "" : ",").append(v); } x = cent(x + cent(c[3].x - x)); y = cent(y + cent(c[3].y - y)); }
            out.append('z');
        }
        return out.toString();
    }

    // ── Las posturas ────────────────────────────────────────────────────────
    static Map<String, String> read(Path file) throws IOException {
        Map<String, String> base = new HashMap<>(), all = new LinkedHashMap<>();
        for (String raw : Files.readAllLines(file)) {
            String l = raw.replaceFirst("#.*$", "").trim(); if (l.isEmpty()) continue;
            int cut = l.indexOf(':'); String name = l.substring(0, cut).trim(); StringBuilder full = new StringBuilder();
            for (String t : l.substring(cut + 1).trim().split("\\s+")) { if (t.startsWith("@")) { String b = base.getOrDefault(t.substring(1), all.get(t.substring(1))); if (b == null) throw new IllegalArgumentException(name + ": no hay " + t); full.append(' ').append(b); } else full.append(' ').append(t); }
            // Lo último que se dice de una parte del cuerpo manda; con «-x» se quita lo que venía de la que se copia
            LinkedHashMap<String, String> last = new LinkedHashMap<>(); int k = 0;
            for (String t : full.toString().trim().split("\\s+")) {
                String key = t.contains("=") ? t.substring(0, t.indexOf('=')) : t;
                if (key.startsWith("-")) { String gone = key.substring(1); last.keySet().removeIf(x -> x.equals(gone) || x.startsWith(gone + "#")); continue; }
                if (key.length() == 1 && "pthabABlmLM".contains(key)) { if ("ablmABLM".contains(key)) last.remove(Character.isUpperCase(key.charAt(0)) ? key.toLowerCase() : key.toUpperCase()); last.put(key, t); } else last.put(t.contains("=") ? key + "#" + k++ : key, t);
            }
            String done = String.join(" ", last.values()); if (name.startsWith("_")) base.put(name, done); else if (all.put(name, done) != null) throw new IllegalArgumentException("repetida: " + name);
        }
        return all;
    }

    public static void main(String[] args) throws Exception {
        Map<String, String> all = read(Path.of("scripts/figuras/figuras.txt")); boolean sheet = args.length > 1 && args[0].equals("hoja"); String filter = sheet && args.length > 2 ? args[2] : "";
        Map<String, String> drawn = new java.util.concurrent.ConcurrentHashMap<>(); all.entrySet().parallelStream().filter(e -> !sheet || e.getKey().matches(".*(" + filter + ").*")).forEach(e -> { try { drawn.put(e.getKey(), path(e.getValue())); } catch (Exception x) { throw new IllegalArgumentException(e.getKey() + ": " + x.getMessage(), x); } });
        if (args.length > 0 && args[0].equals("migas")) {   // trocitos sueltos que deja un recorte: casi siempre, una pieza mal puesta
            all.entrySet().parallelStream().map(e -> e.getKey() + ": " + outline(draw(e.getValue()).rounded(0.22, 0.14)).stream().filter(l -> turning(l) < 0).mapToDouble(Figuras::area).filter(a -> a < 0.75).sorted().mapToObj(a -> num(a)).collect(Collectors.joining(" "))).filter(l -> !l.endsWith(": ")).sorted().forEach(System.out::println); return;
        }
        if (sheet) {
            StringBuilder h = new StringBuilder("<meta charset=utf-8><style>body{margin:8px;background:#111;color:#fff;font:11px sans-serif}.g{display:grid;grid-template-columns:repeat(" + (args.length > 3 ? args[3] : "12") + ",1fr);gap:8px}.g div{text-align:center;overflow:hidden}svg{width:100%;background:#1d1d1f;border-radius:10px}</style><div class=g>");
            for (String name : all.keySet()) if (drawn.containsKey(name)) h.append("<div><svg viewBox='0 0 24 24' fill='#fff'><path d='").append(drawn.get(name)).append("'/></svg>").append(name).append("</div>"); Files.writeString(Path.of(args[1]), h + "</div>"); System.out.println(drawn.size()); return;
        }
        Path res = Path.of("app/src/main/res/drawable"); try (var old = Files.newDirectoryStream(res, "fig_*.xml")) { for (Path p : old) Files.delete(p); }
        StringBuilder names = new StringBuilder(); long bytes = 0; int n = 0;
        for (String name : all.keySet()) {
            String file = "fig_" + name.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT), xml = "<vector xmlns:android=\"http://schemas.android.com/apk/res/android\" android:width=\"24dp\" android:height=\"24dp\" android:viewportWidth=\"24\" android:viewportHeight=\"24\">\n    <path android:fillColor=\"#000\" android:pathData=\"" + drawn.get(name) + "\"/>\n</vector>\n";
            Files.writeString(res.resolve(file + ".xml"), xml); bytes += xml.length(); names.append(n == 0 ? "" : n % 4 == 0 ? ",\n    " : ", ").append(name).append("(R.drawable.").append(file).append(")"); n++;
        }
        Files.writeString(Path.of("app/src/main/java/com/schwarckstudio/lionfitness/ui/components/exercises/ExerciseFigure.kt"), "package com.schwarckstudio.lionfitness.ui.components.exercises\n\nimport androidx.annotation.DrawableRes\nimport com.schwarckstudio.lionfitness.R\n\n/** Alguien haciendo cada ejercicio, en una sola tinta. Lo escribe scripts/figuras/Figuras.java: las posturas están en figuras.txt. */\nenum class ExerciseFigure(@DrawableRes val drawable: Int) {\n    " + names + "\n}\n");
        System.out.println(n + " figuras, " + bytes / 1024 + " KB");
    }
}
