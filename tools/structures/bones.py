"""Remains of the old world: a dragon skeleton half sunk into a meadow, ribs arching out of the grass,
one wing still raised. The skull holds the remnant of its hoard; under the ribs lies what killed it."""
import numpy as np, math, random
from blocks import ID
from feywood2 import World

def v(*a): return np.array(a, float)
def catmull(pts, n=24):
    """Smooth curve through control points (sampled densely)."""
    P = [pts[0]] + pts + [pts[-1]]; out = []
    for i in range(1, len(P) - 2):
        p0, p1, p2, p3 = map(np.asarray, P[i - 1:i + 3])
        for k in range(n):
            t = k / n
            out.append(.5 * ((2 * p1) + (-p0 + p2) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t * t + (-p0 + 3 * p1 - 3 * p2 + p3) * t ** 3))
    out.append(np.asarray(pts[-1], float)); return out

class Bones(World):
    def bone(s, p, r, d=None):
        """Stamp a ball of bone at p; grain follows the bone's direction; weathered blocks mixed in."""
        x0, y0, z0 = p; R = int(math.ceil(r))
        axis = 'bone'
        if d is not None:
            a = np.abs(d); axis = ['bone_x', 'bone', 'bone_z'][int(a.argmax())]
        for dx in range(-R, R + 1):
            for dy in range(-R, R + 1):
                for dz in range(-R, R + 1):
                    if dx * dx + dy * dy + dz * dz <= r * r + .3:
                        y = y0 + dy
                        if y < s.ground(x0 + dx, z0 + dz) - .5: continue     # sunk into the earth
                        q = s.rnd.random()
                        s.put(x0 + dx, y, z0 + dz, axis if q < .9 else 'calcite' if q < .97 else 'diorite')
    def tube(s, pts, r0, r1, step=.5):
        """A bone along a polyline, tapering from r0 to r1."""
        L = sum(np.linalg.norm(np.subtract(pts[i + 1], pts[i])) for i in range(len(pts) - 1)); acc = 0
        for i in range(len(pts) - 1):
            a, b = np.asarray(pts[i], float), np.asarray(pts[i + 1], float); d = b - a; l = np.linalg.norm(d)
            for k in range(max(1, int(l / step))):
                t = (acc + k * step) / max(L, 1e-6)
                s.bone(a + d * k * step / max(l, 1e-6), r0 + (r1 - r0) * t, d)
            acc += l
    def ground(s, x, z):
        return s.gh.get((int(round(x)), int(round(z))), s.GY)

def generate(seed=3):
    X, Y, Z = 108, 68, 104
    w = Bones(X, Y, Z, seed); r = w.rnd; GY = 6; w.GY = GY; w.gh = {}
    # ---------------- terrain: a gentle hollow where the body sank, scarred ground around it
    for x in range(X):
        for z in range(Z):
            d = math.hypot((x - 46) / 40, (z - 42) / 34)
            h = GY - (1.6 * max(0, 1 - d) ** 1.5) + .6 * math.sin(x * .21) * math.cos(z * .17)
            h = int(round(h)); w.gh[(x, z)] = h
            for y in range(0, h): w.put(x, y, z, 'dirt')
            q = r.random()
            top = 'grass' if d > .75 or q < .45 else 'podzol' if q < .62 else 'cdirt' if q < .74 else 'moss' if q < .9 else 'gravel'
            w.put(x, h, z, top)
            w.gh[(x, z)] = h + 1
    # ---------------- spine: tail curl -> hips -> back -> neck rising -> skull resting on the ground
    ctrl = [v(5, GY + 1, 20), v(9, GY + 1, 30), v(17, GY + 1, 40), v(27, GY + 3, 47), v(37, GY + 7, 50), v(47, GY + 10, 51),
            v(57, GY + 10, 50), v(66, GY + 10, 47), v(75, GY + 11, 45), v(83, GY + 10, 48), v(88, GY + 6, 55)]
    spine = catmull(ctrl, 20); N = len(spine)
    def radius(i):
        t = i / N
        return .7 + 1.0 * min(1, t * 2.2) if t < .55 else 1.7 - (t - .55) * 1.8
    verts = []
    for i in range(0, N, 3):
        t = i / N
        p = spine[i]; d = spine[min(i + 1, N - 1)] - spine[max(i - 1, 0)]
        seg = t < .3 or t > .72                                       # neck and tail: separate beads with gaps
        if seg and (i // 3) % 2: continue
        if t < .18 and r.random() < .15: continue                     # a few tail bones lost to time
        rr = radius(i) * (1.15 if seg else 1)
        w.tube([p - d * .5, p + d * .5], rr, rr * .9)
        if i % 6 == 0: verts.append((i, p, d))
        if .08 < t < .9 and i % 6 == 0:                               # spines all down the back, tallest at the shoulders
            h = 1.2 + 4.5 * math.sin(min(1, max(0, (t - .08) / .82)) * math.pi) ** 1.5
            w.tube([p + v(0, rr * .6, 0), p + v(0, rr * .6 + h, 0) - d * .6], .8, .35)
    tip = spine[0]; tdir = spine[0] - spine[6]; tdir /= np.linalg.norm(tdir); tside = np.cross(tdir, v(0, 1, 0))
    for k in np.arange(0, 4.5, .5):                                   # spade at the tail tip
        wd = (2.6 * (1 - abs(k - 1.5) / 3)) if k < 4.5 else 0
        w.tube([tip + tdir * k - tside * wd, tip + tdir * k + tside * wd], .5, .5)
    # ---------------- ribs: a barrel cage, each rib an ellipse from the spine down into the earth
    for j, (i, p, d) in enumerate(verts):
        t = i / N
        if not .4 < t < .66: continue
        p = p - v(0, .5, 0)
        dn = d / np.linalg.norm(d); side = np.cross(dn, v(0, 1, 0)); side /= np.linalg.norm(side)
        span = 6 + 4 * math.sin((t - .4) / .26 * math.pi)
        a_ = p[1] - GY + 2.5
        for sg in (-1, 1):
            if r.random() < .1: continue                            # a missing rib
            broken = r.random() < .18; pts = []
            for th in np.arange(0, 1.75, .06):
                if broken and th > .95: break
                q = p + side * sg * (span * math.sin(min(th, 1.5)) + .8 + max(0, th - 1.2) * 3) + v(0, (a_ * (math.cos(th) - 1)) * .95 + 2.2 * math.sin(th * 1.6), 0) - dn * th * 1.2
                pts.append(q)
                if q[1] < GY - .5: break
            w.tube(pts, .62, .5)
            if broken:                                               # its lower half lies in the grass
                e = pts[-1] + side * sg * 2.5; e[1] = GY + .3
                w.tube([e, e + side * sg * 3.5 - dn * 1.5], .6, .45)
    # ---------------- skull: shaped from a field: cranium, tapering snout, brow, sockets, open jaw
    head = spine[-1]; fwd = v(.3, 0, 1); fwd /= np.linalg.norm(fwd); right = np.cross(fwd, v(0, 1, 0)); right /= np.linalg.norm(right)
    up = v(0, 1, 0); hb = head.copy() + fwd * 2; hb[1] = GY + 5.6; SK = 1.0
    def H(f, u, s_): return hb + (fwd * f + up * u + right * s_) * SK
    def inside(f, u, s_, sh=0.0):
        if (f / (5.2 - sh)) ** 2 + ((u - .8) / (4.2 - sh)) ** 2 + (s_ / (4.8 - sh)) ** 2 < 1: return True      # cranium
        if 0 <= f <= 15 - sh:                                                                                     # snout
            hw = 4.0 - .17 * f - sh; top = 3.2 - .16 * f - sh; bot = -.6 + sh
            if abs(s_) < hw and bot < u < top - (abs(s_) / max(hw, .1)) ** 2 * 1.2: return True
        return False
    holes = [((3.2, 2.3, 3.0), 1.9), ((3.2, 2.3, -3.0), 1.9), ((-2.6, 1.6, 3.9), 1.6), ((-2.6, 1.6, -3.9), 1.6),
             ((14, 1.3, 1.2), .8), ((14, 1.3, -1.2), .8), ((8.5, .6, 3.2), 1.1), ((8.5, .6, -3.2), 1.1)]
    for f in np.arange(-6, 16, .36):
        for u in np.arange(-1, 6, .36):
            for s_ in np.arange(-6, 6.01, .36):
                if not inside(f, u, s_) or inside(f, u, s_, 1.3) and u > -.2: continue                 # a shell, open into the mouth
                if any((f - a_[0]) ** 2 + (u - a_[1]) ** 2 + (s_ - a_[2]) ** 2 < rr * rr for a_, rr in holes): continue
                w.bone(H(f, u, s_), .5)
    for sg in (-1, 1):
        w.tube([H(.5, 4.9, sg * 1.6), H(3.2, 5.0, sg * 3.0), H(5.6, 4.2, sg * 3.4)], .6, .5)                  # brow ridges
        w.tube(catmull([H(-1, 4.2, sg * 2.6), H(-5, 7.5, sg * 4.0), H(-10, 9.5, sg * 4.8), H(-15, 9.2, sg * 5.2), H(-18, 7, sg * 5.4)], 8), 1.9, .45)   # horns
        w.tube(catmull([H(-3, 3, sg * 4.4), H(-6.5, 4.2, sg * 6.2), H(-9, 3.2, sg * 7)], 5), 1.0, .3)
        w.tube(catmull([H(4, -.2, sg * 4.6), H(3, -1.5, sg * 6.4), H(1, -1.6, sg * 7.2)], 4), .8, .3)   # cheek spikes   # lesser horns
        # lower jaw: dropped open, resting on the ground
        w.tube([H(-1.5, -.8, sg * 4.2), H(4, -4.4, sg * 3.6), H(11, -4.8, sg * 2.2), H(14.5, -4.8, sg * .6)], 1.3, .9)
        for f in np.arange(1.5, 14, 1.6):
            hw = 4.0 - .17 * f - .4; base = H(f, -.6, sg * hw); w.tube([base, base - up * (2.0 - f * .08) * SK], .55, .35)     # upper teeth
            jw = 3.8 - .12 * f; base = H(f + .6, -4.2, sg * min(jw, 3.6)); w.tube([base, base + up * 1.5 * SK], .5, .3)  # lower teeth
    w.tube([H(-.5, 3.6, 0), H(-4, 5.6, 0), H(-7, 4.4, 0)], .8, .4)                                            # crest
    # inside the skull: what is left of the hoard
    hx, hy, hz = H(4, -3, 0); hy = w.ground(hx, hz)
    for _ in range(5):                                            # a few gold blocks still sunk in the dirt
        gx, gz = hx + r.gauss(0, 1.6), hz + r.gauss(0, 2.2)
        w.put(gx, w.ground(gx, gz) - 1, gz, 'gold')
    w.chest(hx, hy, hz, 'hoard'); q8 = H(8, 0, 1.2); w.chest(q8[0], w.ground(q8[0], q8[2]), q8[2], 'hoard')
    for q in (H(3, 0, -1.8), H(7, 0, -1.6)): w.put(q[0], w.ground(q[0], q[2]), q[2], 'candle')
    # ---------------- wings: one raised to the sky, one collapsed across the grass
    sh = spine[int(N * .64)]
    def wing(side_sg, raised):
        dn = (spine[int(N * .65)] - spine[int(N * .63)]); dn /= np.linalg.norm(dn)
        side = np.cross(dn, up) * side_sg; side /= np.linalg.norm(side)
        root = sh + side * 2 + up
        if raised:
            elbow = root + side * 4 + up * 9 - dn * 5; wrist = elbow + side * 3 + up * 8 + dn * 10
            e1 = up + side * .3; e2 = -dn + side * .3
        else:
            elbow = root + side * 12 - up * 7 + dn * 3; wrist = elbow + side * 7 + dn * 5
            elbow[1] = max(elbow[1], GY + 1); wrist[1] = GY + 1
            e1 = side; e2 = -dn
        e1 = e1 / np.linalg.norm(e1); e2 = e2 / np.linalg.norm(e2)
        w.tube([root, elbow], 2.4, 1.8); w.tube([elbow, wrist], 1.8, 1.3)
        tips = []
        for k, (th, L) in enumerate([(.45, 22), (1.05, 29), (1.65, 30), (2.2, 27)] if raised else [(.15, 20), (.65, 23), (1.15, 21), (1.6, 16)]):
            dirv = e1 * math.cos(th) + e2 * math.sin(th); tip = wrist + dirv * L
            if not raised: tip[1] = GY + .6
            tip[1] = max(tip[1], w.ground(tip[0], tip[2]) - .3)
            mid = (wrist + tip) / 2 + (np.cross(e1, e2) * side_sg * 1.2 if raised else up * .4)
            pts = catmull([wrist, mid, tip], 8); w.tube(pts, .85, .35); tips.append(pts)
        tips.insert(0, catmull([wrist, (wrist + elbow) / 2, elbow + (root - elbow) * .3], 6))    # leading edge to the arm
        if raised:                                                     # last panel: from the outer finger back to the flank
            flank = spine[int(N * .42)] + side * 2 + up * .5
            tips.append(catmull([wrist, (wrist + flank) / 2 + side * 2, flank], 8))
        # tattered membrane between the fingers: torn leather sheets, scalloped and full of holes
        for a_pts, b_pts in zip(tips, tips[1:]):
            na, nb = len(a_pts), len(b_pts)
            for u in np.arange(.05, 1, .025):
                pa = a_pts[min(na - 1, int(u * (na - 1)))]; pb = b_pts[min(nb - 1, int(u * (nb - 1)))]
                for q in np.arange(0, 1, 1 / max(2, np.linalg.norm(pb - pa) * 2)):
                    if u > 1 - .5 * math.sin(q * math.pi) ** .7: continue          # deep scallop between the tips
                    if r.random() < (.12 if raised else .4) + .25 * u: continue      # holes, more toward the edge
                    pt = pa + (pb - pa) * q
                    if pt[1] < w.ground(pt[0], pt[2]): continue
                    w.put(pt[0], pt[1], pt[2], 'hide' if r.random() < .7 else 'hide2', over=False)
        w.tube([wrist, wrist + up * (4 if raised else 1) + side * 1.5], .9, .3)          # the thumb claw
        if raised:
            for pts in tips[1:]:
                for q in pts[4::5]:
                    if r.random() < .35:
                        for dy in range(1, r.randint(2, 5)): w.put(q[0], q[1] - dy - .6, q[2], 'vine', over=False)
    wing(1, True); wing(-1, False)
    # ---------------- legs and claws
    for (fi, sg, reach) in [(int(N * .36), 1, 10), (int(N * .36), -1, 10), (int(N * .70), 1, 9), (int(N * .70), -1, 9)]:
        p = spine[fi]; dn = spine[fi + 1] - spine[fi - 1]; dn /= np.linalg.norm(dn); side = np.cross(dn, up) * sg; side /= np.linalg.norm(side)
        knee = p + side * reach * .6 - dn * 2; knee[1] = GY + 5
        foot = p + side * reach + dn * 3; foot[1] = GY + .5
        w.tube([p, knee], 2.4, 1.9); w.bone(knee, 2.3); w.tube([knee, foot], 1.8, 1.3)
        for a in (-.5, 0, .5):
            c = side * math.cos(a) + dn * math.sin(a); c /= np.linalg.norm(c)
            w.tube(catmull([foot, foot + c * 3.5 + up * 2.0, foot + c * 6.5 + up * .2], 4), 1.0, .4)
    # ---------------- life and story on the ground
    for _ in range(900):                                          # grass, ferns, flowers through the bones
        x, z = r.uniform(1, X - 2), r.uniform(1, Z - 2); y = w.ground(x, z)
        if w.get(x, y, z) == 0 and w.get(x, y - 1, z) in (ID['grass'], ID['moss'], ID['podzol']):
            w.put(x, y, z, r.choice(['tall_grass'] * 6 + ['fern'] * 3 + ['flower_y', 'flower_p', 'dead_bush']))
    xs, ys, zs = np.nonzero(np.isin(w.g, [ID['bone'], ID['bone_x'], ID['bone_z'], ID['calcite']]))
    for k in range(len(xs)):                                       # moss creeping up, lichen in the shade
        x, y, z = xs[k], ys[k], zs[k]
        if y < Y - 1 and w.g[x, y + 1, z] == 0:
            if y <= GY + 1 and r.random() < .4: w.put(x, y + 1, z, 'roof_moss')
            elif r.random() < .02: w.put(x, y + 1, z, 'roof_moss')
        if y > 0 and w.g[x, y - 1, z] == 0 and r.random() < .025:
            for dy in range(1, r.randint(2, 5)):
                if w.g[x, y - dy, z] == 0: w.put(x, y - dy, z, 'vine')
                else: break
    # the knight who brought it down, still lying where he fell beside the skull
    kx, kz = H(15, 0, -7)[0], H(15, 0, -7)[2]
    w.spawns.append((int(kx), int(w.ground(kx, kz)), int(kz), 'remains_stand'))
    w.put(kx + 1, w.ground(kx + 1, kz), kz, 'skull')
    # his old camp at the edge of the hollow, where the journal is
    cx, cz = 22, 18; gy = int(w.ground(cx, cz)) - 1
    w.put(cx, gy + 1, cz, 'campfire_off'); w.put(cx + 2, gy + 1, cz + 1, 'lectern'); w.chest(cx - 2, gy + 1, cz + 1, 'remains')
    for (ox, oz) in ((-1, -2), (2, -2)): w.put(cx + ox, gy + 1, cz + oz, 'log_hz')
    # the heart: under the ribs, a hollow in the earth where something still glows
    hp = spine[int(N * .53)]; ex, ez = hp[0], hp[2]
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            for dy in range(0, 3):
                w.put(ex + dx, GY - dy, ez + dz, 'airx' if abs(dx) < 2 and abs(dz) < 2 else 'tuff')
    w.put(ex, GY - 3, ez, 'amethyst'); w.chest(ex + 1, GY - 2, ez, 'heart')
    w.put(ex - 1, GY - 1, ez - 1, 'soul_lantern')
    for dx, dz in ((-1, 0), (0, 1)): w.put(ex + dx, GY, ez + dz, 'cdirt')
    return w

if __name__ == '__main__':
    import json
    w = generate(); np.save('dragon.npy', w.g)
    json.dump({'chests': w.chests, 'spawns': w.spawns}, open('dragon_meta.json', 'w'))
    print(w.g.shape, int((w.g > 0).sum()), w.chests, w.spawns)
