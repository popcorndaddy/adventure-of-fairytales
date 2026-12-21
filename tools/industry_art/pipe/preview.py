"""Previews of the pipe, belt, post and wheel on its trestle:  python3 preview.py <assets folder> <vanilla textures> <out folder>
The scenes use vanilla stone, barrels and water, so the pictures go outside the repo."""
import math, os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview')
from zview import *
A, V, OUT = sys.argv[1:4]; R = {'aof_industry': A + '/textures', 'minecraft': V}; M = A + '/models'
def rot_x(deg, cy=8, cz=8):
    a = math.radians(deg)
    return lambda p: (p[0], cy + (p[1] - cy) * math.cos(a) - (p[2] - cz) * math.sin(a), cz + (p[1] - cy) * math.sin(a) + (p[2] - cz) * math.cos(a))
SIDE = {'north': lambda p: p, 'east': rot_y(90), 'south': rot_y(180), 'west': rot_y(270), 'up': rot_x(90), 'down': rot_x(-90)}
def at(x, y, z): return shift(16 * x, 16 * y, 16 * z)
def block(s, name, pos, pre=lambda p: p): s.model(f'{M}/block/{name}.json', M, chain(pre, at(*pos)))
def cube(s, tex, lo, hi, top=None):
    for f in ('up', 'north', 'east'):
        a = [v % 16 for v in lo]; s.face(corners(f, lo, hi), s.tex(top if f == 'up' and top else tex) if isinstance(tex, str) else tex, default_uv(f, a, [a[i] + hi[i] - lo[i] for i in range(3)]), 0, SHADE[f])
def solid(s, pos, tex, top=None): x, y, z = pos; cube(s, tex, (16 * x, 16 * y, 16 * z), (16 * x + 16, 16 * y + 16, 16 * z + 16), top)
def pipe(s, pos, glass=False, **links):
    """The rails and ends; call again with glass=True once the items inside are drawn."""
    if not glass: block(s, 'item_pipe_core', pos)
    for d, f in SIDE.items():
        k = links.get(d)
        if glass and k in (None, 'pipe'): block(s, 'item_pipe_shut' if k is None else 'item_pipe_glass', pos, f)
        if not glass and k: block(s, 'item_pipe_' + {'pipe': 'arm'}.get(k, k), pos, f)
def item(s, tex, p, spin, k=6.7):
    t = s.tex(tex); a = math.radians(spin); c, n = math.cos(a) * k / 2, math.sin(a) * k / 2; x, y, z = p; h = k / 2
    for q in (((x - c, y + h, z - n), (x + c, y + h, z + n), (x - c, y - h, z - n)), ((x + c, y + h, z + n), (x - c, y + h, z - n), (x + c, y - h, z + n))): s.face(q, t, (0, 0, 16, 16), 0, .9)
V3 = np.array
def belt(s, a, c, ang, tick, speed):
    """client/BeltRenderer.leather, in pixels."""
    a, c = V3(a, float), V3(c, float); run = c - a; L = np.linalg.norm(run); u = run / L; ax = V3([-run[2], 0, run[0]]); ax = ax / np.linalg.norm(ax)
    n = np.cross(ax, u); up = n[1] >= 0; B = L / 16; go = min(1, abs(speed) / 4); hang = min(.45, .03 * B + .006 * B * B) * 16; way = 1 if ax[2] <= 0 else -1
    k = max(2, math.ceil(B * 2)) * 3; pts, outs = [], []
    for side in (0, 1):
        o, d, w = (a, u, n) if side == 0 else (c, -u, -n); low = (not up) if side == 0 else up
        for i in range(k + 1):
            t = i / k; b = 4 * t * (1 - t)
            y = -hang * b * (1 + go * .18 * math.sin(tick * .35)) + go * .19 * b * math.sin(tick * .9 - t * 11) if low else -hang * b * (.45 - .25 * go) + go * .13 * b * math.sin(tick * 1.3 + t * 9)
            pts.append(o + d * L * t + w * 3 + [0, y, 0]); outs.append(w)
        for i in range(1, 6):
            q = math.pi * i / 6; r = w * math.cos(q) + d * math.sin(q); pts.append((c if side == 0 else a) + r * 3); outs.append(r)
    pts.append(pts[0]); outs.append(outs[0])
    T = np.asarray(Image.open(A + '/textures/entity/drive_belt.png').convert('RGBA'), np.float32); T = np.vstack([T[:3]] * 5 + [T[3:4]])
    x = -(math.radians(ang * 3 * way) * 3) % 16
    for i in range(1, len(pts)):
        p, q = pts[i - 1], pts[i]; st = np.linalg.norm(q - p); t = np.roll(T, -int(x), axis=1); po, qo = p + outs[i - 1] * .5, q + outs[i] * .5; w = ax
        sh = .5 + .5 * max(0, outs[i][1]) ; uv = (0, 0, min(16, st), 15)
        for f in ((po - w, qo - w, po + w), (qo - w, po - w, qo + w), (p - w, q - w, p + w), (q - w, p - w, q + w)): s.face(f, t, uv, 0, max(.55, sh))
        for sg in (1, -1):
            for f in ((po + sg * w, qo + sg * w, p + sg * w), (qo + sg * w, po + sg * w, q + sg * w)): s.face(f, t, (0, 15, min(16, st), 16), 0, .7)
        x += st
    for c0, e in ((a, 0), (c, 1)):
        yaw = math.degrees(math.atan2(ax[0], -ax[2]))
        s.model(M + '/block/belt_pulley.json', M, chain(rot_z(ang * 3), shift(-8, -8, -8), lambda p: p, rot_y(yaw, 0, 0), shift(*c0)))
def arm(s, c, out): s.model(M + '/block/belt_bracket.json', M, chain(SIDE[out], shift(-8, -8, -8), shift(*c)))
def forks(s, c, run, n=2):
    """client/BeltRenderer.forks for one fork of n pulleys."""
    ax = V3([-run[2], 0, run[0]]); ax = ax / np.linalg.norm(ax); yaw = math.degrees(math.atan2(ax[0], -ax[2]))
    def put(m, along, turned=False): s.model(f'{M}/block/{m}.json', M, chain(rot_y(180) if turned else (lambda p: p), shift(-8, -8, -8 + along), rot_y(yaw, 0, 0), shift(*c)))
    for k in range(n): put('belt_fork_bar', (k - (n - 1) / 2) * 5)
    for sd in (-1, 1): put('belt_fork_arm', sd * (n * 2.5 + .5), sd > 0)
def nxt(v, a, t):
    n = math.sin(math.radians(a * 8)); p = -.16 * n; return v + (t * 4.5 - v) * .07 + p
if __name__ == '__main__':
    # ---- pipes
    RUN = [((3, 0, 0), dict(east='output', west='pipe')), ((2, 0, 0), dict(east='pipe', west='pipe')), ((1, 0, 0), dict(east='pipe', west='import'))]
    s = Scene(R, 13, (1180, 640), (34, 8, 8), 28, 24)
    for x in range(0, 5):
        for z in (0, 1): solid(s, (x, -1, z), 'minecraft:block/stone')
    solid(s, (4, 0, 0), 'minecraft:block/barrel_side', 'minecraft:block/barrel_top'); solid(s, (0, 0, 0), 'minecraft:block/barrel_side', 'minecraft:block/barrel_top')
    for p, l in RUN: pipe(s, p, **l)
    for x, t, r in ((54, 'iron_ingot', 20), (40, 'gold_ingot', 60), (26, 'redstone', 100)): item(s, 'minecraft:item/' + t, (x, 8, 8), r)
    for p, l in RUN: pipe(s, p, True, **l)
    s.image().save(OUT + '/pipe_scene.png')
    W = Image.new('RGB', (1180, 520), (139, 139, 139))
    for i, k in enumerate(('output', 'import')):
        s = Scene(R, 24, (590, 520), (11, 8, 8), 48, 24); pipe(s, (0, 0, 0), east=k, west='pipe'); pipe(s, (0, 0, 0), True, east=k, west='pipe'); W.paste(s.image(), (590 * i, 0))
    W.save(OUT + '/pipe_ends.png')
    # ---- the belt, running
    frames = []; a = 0.0; v = 4.5
    for _ in range(80): v = nxt(v, a, 1); a += v
    water = Image.open(V + '/block/water_still.png').convert('RGBA'); n = water.height // 16
    bg = Scene(R, 8.2, (1000, 520), (-30, 4, 8), 22, 22)
    for x in range(-6, 2):
        for z in (0, 1):
            if x >= 0 or z == 1 or x < -1: solid(bg, (x, -1, z), 'minecraft:block/stone') if x < 0 else None
    for x in range(-6, 0): solid(bg, (x, -1, 0), 'minecraft:block/stone')
    for x in (-6,): block(bg, 'mechanical_press', (x, 0, 0)); block(bg, 'mechanical_press_head', (x, 0, 0))
    block(bg, 'belt_post', (-3, 0, 0)); block(bg, 'water_wheel_deep', (1, 0, 0))
    hub, pA, pB, mach = (24, 8, -4), (-40, 14, 8), (-40, 14, 8), (-88, 8, -4)
    forks(bg, (-40, 14, 8), pA and V3(mach) - V3(hub))
    arm(bg, hub, 'north'); arm(bg, mach, 'north')
    def wt(i):
        t = np.asarray(water.crop((0, 16 * (i // 2 % n), 16, 16 * (i // 2 % n) + 16)), np.float32).copy(); t[..., :3] *= V3([63, 118, 228]) / 255 * 1.15; t[..., 3] = 255
        return np.roll(t, i // 2 % 16, axis=1)
    one = int(sys.argv[4]) if len(sys.argv) > 4 else 80
    for i in range(0, 2 * one, 2):
        s = Scene(R, 8.2, (1000, 520), (-30, 4, 8), 22, 22); s.img = bg.img.copy(); s.z = bg.z.copy(); s.cache = bg.cache
        for x in (0, 1, 2): cube(s, wt(i), (16 * x, -16, 0), (16 * x + 16, -2, 16))
        s.model(M + '/block/water_wheel_wheel.json', M, chain(rot_z(a), at(1, 0, 0)))
        belt(s, hub, V3(pA) + [0, 0, -2.5], a, i, v); belt(s, V3(pB) + [0, 0, 2.5], mach, a, i, v)
        frames.append(s.image())
        for _ in range(2): v = nxt(v, a, 1); a += v
    frames[0].save(OUT + '/belt_still.png')
    if one > 1: q = [f.quantize(128) for f in frames]; q[0].save(OUT + '/belt_run.gif', save_all=True, append_images=q[1:], duration=100, loop=0)
