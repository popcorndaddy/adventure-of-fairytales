"""A fallen titan: a giant who died on its back. Skull turned toward you, half sunk (the low eye socket is the way into
a den inside), a cathedral of ribs, one hand still reaching for the sky, and its bronze sword driven into the earth."""
import numpy as np, math, random
from blocks import ID
from bones import Bones, catmull, v

def generate(seed=7):
    X, Y, Z = 112, 58, 104
    w = Bones(X, Y, Z, seed); r = w.rnd; GY = 6; w.GY = GY; w.gh = {}
    for x in range(X):
        for z in range(Z):
            d = math.hypot((x - 56) / 48, (z - 50) / 40)
            h = int(round(GY - 1.2 * max(0, 1 - d) ** 1.5 + .5 * math.sin(x * .19) * math.cos(z * .23)))
            for y in range(0, h): w.put(x, y, z, 'dirt')
            q = r.random()
            w.put(x, h, z, 'grass' if d > .8 or q < .5 else 'podzol' if q < .65 else 'moss' if q < .85 else 'cdirt' if q < .95 else 'gravel')
            w.gh[(x, z)] = h + 1
    up = v(0, 1, 0); CZ = 50
    # ---------------- skull: turned toward +z and the sky, sunk to the cheekbones
    C = v(92, GY + 8, CZ + 8); f = v(.35, 0, 1); f /= np.linalg.norm(f); top = v(0, 1, 0); right = np.cross(f, top)
    def S(a, b, c): return C + f * a + top * b + right * c
    def inside(a, b, c, sh=0.):
        if ((a + 2) / (8 - sh)) ** 2 + ((b - 2) / (8.5 - sh)) ** 2 + (c / (7.2 - sh)) ** 2 < 1: return True        # cranium
        if -2 < a < 7 - sh and -9 + sh < b < 3 and abs(c) < 6.2 - sh - max(0, -b - 4) * .55: return True     # face
        return False
    holes = [((5.6, .6, 2.9), 2.7), ((5.6, .6, -2.9), 2.7), ((6.8, -3.3, 0), 1.5), ((6.8, -4.4, 0), 1.0), ((3, -3, 6.2), 1.4), ((3, -3, -6.2), 1.4)]
    for a in np.arange(-11, 8, .5):
        for b in np.arange(-10, 11, .5):
            for c in np.arange(-8, 8.01, .5):
                if not inside(a, b, c) or inside(a, b, c, 1.4): continue
                if any((a - h[0][0]) ** 2 + (b - h[0][1]) ** 2 + (c - h[0][2]) ** 2 < h[1] ** 2 for h in holes): continue
                if a > 2 and b < -7.6: continue                                   # mouth line
                w.bone(S(a, b, c), .5)
    for c in np.arange(-4.5, 4.6, 1.0):                                           # square teeth, upper row; two missing make the door
        if abs(c) < 1: continue
        for a_ in (5.0, 5.6):
            for b_ in (-7, -8): w.bone(S(a_ - abs(c) * .25, b_, c), .5)
    for c in np.arange(-5, 5.1, .5):                                              # the jaw, dropped open
        cc = abs(c); a_ = 5 - cc ** 2 * .12
        for b_ in np.arange(-13.5, -11.4, .5): w.bone(S(a_, b_, c), .55)
        if cc > 3.5:
            for b_ in np.arange(-13, -9, .5): w.bone(S(a_ - 4.5, b_, c), .55)      # the jaw's back corners
    for c in np.arange(-4, 4.1, 1.0): w.bone(S(5 - c * c * .12, -11, c), .5)       # lower teeth
    # the den inside the skull: in through the low eye socket
    low = {}
    for a in np.arange(-10, 7, .5):
        for b in np.arange(-9, 10, .5):
            for c in np.arange(-7, 7.01, .5):
                if inside(a, b, c, 1.6):
                    p = S(a, b, c); k = (int(round(p[0])), int(round(p[2])))
                    low[k] = min(low.get(k, 99), int(round(p[1])))
    FY = GY + 1
    for (x, z), y in low.items():                                                  # level earth floor inside
        for yy in range(int(w.ground(x, z)) - 1, FY): w.put(x, yy, z, 'cdirt')
        for yy in range(FY, FY + 4):
            if w.get(x, yy, z) in (ID['bone'], ID['bone_x'], ID['bone_z'], ID['calcite'], ID['diorite']) and (x, z) in low and yy >= y: pass
    for a in np.arange(2, 9.5, .5):                                                # the doorway through the gap in its teeth
        for c in np.arange(-1.2, 1.21, .5):
            p = S(a, -7, c)
            for yy in range(FY, FY + 2): w.put(p[0], yy, p[2], None)
            w.put(p[0], FY - 1, p[2], 'cdirt')
    den = sorted([v(x, FY, z) for (x, z), y in low.items() if y <= FY + 1 and w.get(x, FY, z) == 0 and w.get(x, FY + 1, z) == 0], key=lambda p: p[0])
    print('den cells', len(den))
    w.chest(*den[0], 'titan'); w.chest(*den[-1], 'titan')
    sp = den[len(den) // 3]; w.spawns.append((int(round(sp[0])), int(round(sp[1])), int(round(sp[2])), 'minecraft:skeleton'))
    w.put(*sp, 'spawner')
    for p in r.sample(den, min(6, len(den))):
        if w.get(*p) == 0: w.put(*p, r.choice(['candle', 'cobweb', 'skull']))
    # ---------------- spine, ribs and pelvis: lying on its back
    for k, p in enumerate([v(80, GY + .5, CZ), v(83, GY + .5, CZ + 2), v(86, GY + .2, CZ + 3.5)]):   # neck bones trailing toward the rolled skull
        w.tube([p - v(.7, 0, 0), p + v(.7, 0, 0)], 1.5 - k * .1, 1.4)
    spine = catmull([v(76, GY - .5, CZ), v(64, GY - .5, CZ - 1), v(50, GY - .5, CZ), v(42, GY - .5, CZ + 1)], 10)
    for i, p in enumerate(spine[::3]): w.tube([p - v(.6, 0, 0), p + v(.6, 0, 0)], 1.8, 1.6)
    for k, x in enumerate(np.arange(73, 50, -3.3)):                                # ribs: arches over you, gap at the top where the sternum was
        t = k / 6; W = 11 + 3.5 * math.sin(min(1, t * 1.3) * math.pi * .75); H = 17 + 6 * math.sin(min(1, t * 1.2) * math.pi * .75)
        for sg in (-1, 1):
            if r.random() < .1: continue
            stop = .86 * math.pi - (r.random() < .2) * .8
            pts = [v(x - phi * 1.2, GY + H / 2 - H / 2 * math.cos(phi), CZ + sg * W * math.sin(phi)) for phi in np.arange(0, stop, .08)]
            w.tube(pts, 1.15, .75)
            if stop < 2: e = pts[-1].copy(); e[1] = GY + .4; w.tube([e + v(0, 0, sg * 2), e + v(-3, 0, sg * 5)], .7, .5)   # fallen piece
    for sg in (-1, 1):                                                              # collarbones
        w.tube(catmull([v(77, GY + 2, CZ + sg * 2), v(78, GY + 4, CZ + sg * 8), v(76, GY + 2, CZ + sg * 14)], 5), 1.0, .9)
        w.tube(catmull([v(44, GY, CZ + sg * 2), v(46, GY + 5, CZ + sg * 7), v(43, GY + 7, CZ + sg * 11), v(38, GY + 3, CZ + sg * 12)], 6), 1.6, 1.0)   # pelvis wings
    # ---------------- arms: one reaching for the sky, one flung out with the hand open beside its sword
    sh1 = v(76, GY + 1, CZ + 14); el1 = v(64, GY + 1.5, CZ + 24); wr1 = v(61, GY + 22, CZ + 27)
    w.tube([sh1, el1], 2.0, 1.6); w.tube([el1, wr1], 1.6, 1.2); w.bone(el1, 2.3)
    palm = wr1 + v(-.5, 6, .8)
    w.tube([wr1, palm], 2.4, 2.0); w.bone(palm, 2.6)
    for k, ang in enumerate((-1.1, -.4, .25, .9)):                                 # four fingers spread and curled toward the palm
        base = palm + v(math.sin(ang) * 3, .8, math.cos(ang) * 3)
        out = v(math.sin(ang) * .55, 1, math.cos(ang) * .55); out /= np.linalg.norm(out)
        curl = v(0, 0, -1) * .55
        L = [6.5, 7.5, 7, 5.5][k]
        p1 = base + out * L; p2 = p1 + (out * .6 + curl) * L * .6; p3 = p2 + (curl * .6 + up * .2) * L * .4
        w.tube([base, p1], 1.3, 1.1); w.bone(p1, 1.3); w.tube([p1, p2], 1.1, .9); w.tube([p2, p3], .9, .6)
    th = palm + v(2.5, -2, -2.5); w.tube([wr1 + v(.5, 2, -.5), th, th + v(3, 4, -2)], 1.4, .8)    # thumb
    for q in np.arange(.25, .95, .1):                                              # vines down the raised forearm
        p = el1 + (wr1 - el1) * q + v(r.uniform(-1, 1), 0, 1.6)
        for dy in range(r.randint(1, 4)): w.put(p[0], p[1] - dy, p[2], 'vine', over=False)
    sh2 = v(76, GY + .5, CZ - 14); el2 = v(70, GY + .5, CZ - 28); wr2 = v(80, GY + .5, CZ - 38)
    w.tube([sh2, el2], 2.0, 1.6); w.tube([el2, wr2], 1.6, 1.2)
    for k, ang in enumerate((-.5, -.15, .2, .55, 1.3)):                             # open hand lying flat
        d = v(math.cos(ang), 0, -math.sin(ang) - .3); d /= np.linalg.norm(d); L = 9 if k < 4 else 6
        w.tube(catmull([wr2, wr2 + d * L * .5 + v(0, 1.2, 0), wr2 + d * L], 4), 1.0, .6)
    # ---------------- legs: one knee raised, one stretched out half buried
    hip1 = v(41, GY + 1, CZ + 8); kn1 = v(27, GY + 15, CZ + 11); ft1 = v(13, GY + .5, CZ + 13)
    w.tube([hip1, kn1], 2.2, 1.8); w.bone(kn1, 2.6); w.tube([kn1, ft1], 1.8, 1.3)
    hip2 = v(41, GY, CZ - 8); ft2 = v(6, GY - .5, CZ - 12)
    w.tube([hip2, (hip2 + ft2) / 2 + v(0, -1.5, 0), ft2], 2.0, 1.4)
    for ft, dx in ((ft1, -1), (ft2, -1)):
        for s_ in (-2.4, -.8, .8, 2.4): w.tube([ft, ft + v(dx * 5, .5, s_)], .8, .6)
    # ---------------- the sword: bronze gone green, driven into the earth beside the open hand
    base = v(92, GY - 5, CZ - 32); tip_dir = v(.18, 1, -.12); tip_dir /= np.linalg.norm(tip_dir)
    side = np.cross(tip_dir, v(0, 0, 1)); side /= np.linalg.norm(side); fl_ = np.cross(tip_dir, side)
    for k in np.arange(0, 28, .5):                                                   # blade, tapering to the buried point
        wdt = 2.2 if k > 3 else .6 + k * .53
        for s_ in np.arange(-wdt, wdt + .01, .5):
            for t_ in (-.5, 0, .5):
                p = base + tip_dir * k + side * s_ + fl_ * t_
                if p[1] < w.ground(p[0], p[2]) - .5: continue
                q = r.random(); fuller = abs(s_) < .6 and t_ != 0
                w.put(p[0], p[1], p[2], 'cu_ob' if fuller else ('cu_o' if q < .55 else 'cu_w' if q < .9 else 'cu_e'))
    g0 = base + tip_dir * 28
    for s_ in np.arange(-7, 7.01, .5):                                               # crossguard, curving up at the ends
        for t_ in (-.5, 0, .5):
            p = g0 + side * s_ + tip_dir * (abs(s_) ** 2 * .04) + fl_ * t_
            w.put(*p, 'cu_o' if r.random() < .7 else 'cu_w')
            w.put(*(p + tip_dir), 'cu_o' if r.random() < .7 else 'cu_w')
    for k in np.arange(2, 9, .5): 
        for s_ in (-.5, 0, .5):
            for t_ in (-.5, 0, .5): w.put(*(g0 + tip_dir * k + side * s_ + fl_ * t_), 'grip')
    w.bone(g0 + tip_dir * 10, 0)
    pm = g0 + tip_dir * 10.5
    for dx in range(-1, 2):
        for dy in range(-1, 2):
            for dz in range(-1, 2):
                if abs(dx) + abs(dy) + abs(dz) < 3: w.put(pm[0] + dx, pm[1] + dy, pm[2] + dz, 'cu_ob' if r.random() < .6 else 'cu_o')
    for q in np.arange(.3, 1, .15):                                                  # vines and moss on the blade
        p = base + tip_dir * 28 * q + side * r.choice([-2.7, 2.7])
        for dy in range(r.randint(1, 4)): w.put(p[0], p[1] - dy, p[2], 'vine', over=False)
    # ---------------- life
    for _ in range(1100):
        x, z = r.uniform(1, X - 2), r.uniform(1, Z - 2); y = w.ground(x, z)
        if w.get(x, y, z) == 0 and w.get(x, y - 1, z) in (ID['grass'], ID['moss'], ID['podzol']):
            w.put(x, y, z, r.choice(['tall_grass'] * 6 + ['fern'] * 4 + ['flower_y', 'flower_p', 'shroom_brown']))
    xs, ys, zs = np.nonzero(np.isin(w.g, [ID['bone'], ID['bone_x'], ID['bone_z'], ID['calcite']]))
    for k in range(len(xs)):
        x, y, z = xs[k], ys[k], zs[k]
        if y < Y - 1 and w.g[x, y + 1, z] == 0:
            if y <= GY + 1 and r.random() < .45: w.put(x, y + 1, z, 'roof_moss')
            elif r.random() < .03: w.put(x, y + 1, z, 'roof_moss')
        if y > 0 and w.g[x, y - 1, z] == 0 and r.random() < .02:
            for dy in range(1, r.randint(2, 5)):
                if w.g[x, y - dy, z] == 0: w.put(x, y - dy, z, 'vine')
                else: break
    # a pilgrim's shrine at the foot of the sword: candles and an offering chest
    sx, sz = 96, CZ - 24
    gy = int(w.ground(sx, sz)) - 1
    for dx, dz in ((0, 0), (1, 0), (0, 1), (1, 1)): w.put(sx + dx, gy, sz + dz, 'stone_b')
    w.chest(sx, gy + 1, sz, 'offering'); w.put(sx + 1, gy + 1, sz, 'candle'); w.put(sx, gy + 1, sz + 1, 'candle'); w.put(sx + 1, gy + 1, sz + 1, 'lectern')
    return w

if __name__ == '__main__':
    import json
    w = generate(); np.save('titan.npy', w.g)
    json.dump({'chests': w.chests, 'spawns': w.spawns}, open('titan_meta.json', 'w'))
    print(w.g.shape, int((w.g > 0).sum()), w.chests, w.spawns)
