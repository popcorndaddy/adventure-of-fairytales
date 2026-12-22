"""Preview worn armour on a player: renders Minecraft armour layer textures (64x32 or 128x64) on the humanoid boxes."""
import math
from PIL import Image

SHADE = {'up': 1.0, 'down': 0.5, 'north': 0.8, 'south': 0.8, 'east': 0.6, 'west': 0.6}

def box_faces(u, v, w, h, d, k, mirror=False):
    R = lambda x, y, ww, hh: (x * k, y * k, (x + ww) * k, (y + hh) * k, False)
    f = {'west': R(u, v + d, d, h), 'south': R(u + d, v + d, w, h), 'east': R(u + d + w, v + d, d, h),
         'north': R(u + 2 * d + w, v + d, w, h), 'up': R(u + d, v, w, d), 'down': R(u + d + w, v, w, d)}
    if mirror:
        f['west'], f['east'] = f['east'], f['west']
        f = {n: (a, b, c, e, True) for n, (a, b, c, e, _) in f.items()}
    return f

def quads(lo, hi):
    (x0, y0, z0), (x1, y1, z1) = lo, hi
    return {'north': ((x1, y1, z0), (x0, y1, z0), (x1, y0, z0)), 'south': ((x0, y1, z1), (x1, y1, z1), (x0, y0, z1)),
            'west': ((x0, y1, z0), (x0, y1, z1), (x0, y0, z0)), 'east': ((x1, y1, z1), (x1, y1, z0), (x1, y0, z1)),
            'up': ((x0, y1, z0), (x1, y1, z0), (x0, y1, z1)), 'down': ((x0, y0, z1), (x1, y0, z1), (x0, y0, z0))}

class Scene:
    def __init__(self, size=400, scale=10, yaw=0.0, pitch=0.15, centre=(0, 16, 0), bg=(139, 139, 139, 255)):
        self.img = Image.new('RGBA', (size, size), bg); self.px = self.img.load(); self.size = size
        self.zb = [[-1e9] * size for _ in range(size)]
        self.s, self.c = scale, centre
        self.cy, self.sy, self.cp, self.sp = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch)
    def view(self, p):
        x, y, z = p[0] - self.c[0], p[1] - self.c[1], p[2] - self.c[2]
        x, z = x * self.cy + z * self.sy, -x * self.sy + z * self.cy
        y, z = y * self.cp - z * self.sp, y * self.sp + z * self.cp
        return (self.size / 2 + x * self.s, self.size / 2 - y * self.s, z)
    def box(self, lo, hi, faces, tex, glow=False, xf=None):
        tx = tex.load(); size = self.size
        for name, (o, ue, ve) in quads(lo, hi).items():
            if name not in faces: continue
            if xf: o, ue, ve = xf(o), xf(ue), xf(ve)
            O, U, V = self.view(o), self.view(ue), self.view(ve)
            ux, uy, uz = U[0] - O[0], U[1] - O[1], U[2] - O[2]
            vx, vy, vz = V[0] - O[0], V[1] - O[1], V[2] - O[2]
            det = ux * vy - uy * vx
            if abs(det) < 1e-6 or det < 0: continue
            rx0, ry0, rx1, ry1, mir = faces[name]
            xs = [O[0], U[0], V[0], U[0] + vx]; ys = [O[1], U[1], V[1], U[1] + vy]
            for yy in range(max(0, int(min(ys))), min(size, int(max(ys)) + 1)):
                for xx in range(max(0, int(min(xs))), min(size, int(max(xs)) + 1)):
                    dx, dy = xx + .5 - O[0], yy + .5 - O[1]
                    a = (dx * vy - dy * vx) / det; b = (ux * dy - uy * dx) / det
                    if not (0 <= a < 1 and 0 <= b < 1): continue
                    z = O[2] + a * uz + b * vz
                    if z <= self.zb[yy][xx] - (0.01 if glow else 0): continue
                    if mir: a = 1 - a - 1e-9
                    c = tx[rx0 + min(int(a * (rx1 - rx0)), rx1 - rx0 - 1), ry0 + min(int(b * (ry1 - ry0)), ry1 - ry0 - 1)]
                    if c[3] < 128: continue
                    sh = 1.0 if glow else SHADE[name]
                    self.zb[yy][xx] = z; self.px[xx, yy] = (int(c[0] * sh), int(c[1] * sh), int(c[2] * sh), 255)

def grow(lo, hi, g):
    return tuple(a - g for a in lo), tuple(b + g for b in hi)

# body parts in a y-up frame, player facing +z: (name, lo, hi, texOffs, size w h d, mirror)
PARTS = {
    'head': ((-4, 24, -4), (4, 32, 4), (0, 0), (8, 8, 8), False),
    'body': ((-4, 12, -2), (4, 24, 2), (16, 16), (8, 12, 4), False),
    'right_arm': ((-8, 12, -2), (-4, 24, 2), (40, 16), (4, 12, 4), False),
    'left_arm': ((4, 12, -2), (8, 24, 2), (40, 16), (4, 12, 4), True),
    'right_leg': ((-4, 0, -2), (0, 12, 2), (0, 16), (4, 12, 4), False),
    'left_leg': ((0, 0, -2), (4, 12, 2), (0, 16), (4, 12, 4), True),
}
SLOTS = {'helmet': (['head'], 1.0, 1), 'chestplate': (['body', 'right_arm', 'left_arm'], 1.0, 1),
         'leggings': (['body', 'right_leg', 'left_leg'], 0.5, 2), 'boots': (['right_leg', 'left_leg'], 1.0, 1)}

def skin_body(sc, skin_col=(110, 120, 140, 255)):
    t = Image.new('RGBA', (64, 64), skin_col)
    for n, (lo, hi, (u, v), (w, h, d), m) in PARTS.items():
        sc.box(lo, hi, box_faces(u, v, w, h, d, 1, False), t)

def wear(sc, layer1, layer2, glow1=None, glow2=None, slots=('helmet', 'chestplate', 'leggings', 'boots')):
    for slot in slots:
        parts, g, li = SLOTS[slot]
        tex = layer1 if li == 1 else layer2; gl = glow1 if li == 1 else glow2
        k = tex.size[0] // 64
        for n in parts:
            lo, hi, (u, v), (w, h, d), m = PARTS[n]
            lo, hi = grow(lo, hi, g)
            sc.box(lo, hi, box_faces(u, v, w, h, d, k, m), tex)
            if gl is not None:
                sc.box(lo, hi, box_faces(u, v, w, h, d, k, m), gl, glow=True)
