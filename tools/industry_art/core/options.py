"""Three Rune Core designs to choose from (owner, 22 Dec: "it needs to look spectacular and beautiful ... when you get close it
points towards you like an enchantment table does"; "go make a couple new options to look at and we can decide together").
All three share the 5x5 banded floor, the lit circle and the four corner pylons, whose crystals send beams into the centre.
  A  Armillary      a great crystal inside three rings; when you come close the rings swing round to face you, nested like an
                    eye, and the crystal points at you
  B  Blooming Heart a crystal heart in a brass cage of eight petals; it lifts, and the petals open toward you like a flower
  C  Spire          a tall floating obelisk with twelve rune tablets spiralling round it; they fan out toward you like the pages
                    of a book, and the obelisk leans to you
Rendered from the real model files with zview, by day and at night (unlit parts dimmed; glowing parts stay bright with the soft
halos the renderer draws round them).
    python3 options.py <assets dir written by models.py> <out dir>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); sys.path.insert(0, H)
import zview as Z
A = sys.argv[1]; OUT = sys.argv[2]; MB = A + '/models/block'
ROOTS = {'aof_industry': A + '/textures', 'minecraft': '/tmp/vanilla/tex'}
from preview import floor_tex

# ---- rotations as quaternions (w, x, y, z) -------------------------------------------------------------------------------------
def q_axis(ax, deg):
    a = math.radians(deg) / 2; v = np.asarray(ax, float); v = v / np.linalg.norm(v)
    return np.array([math.cos(a), *(v * math.sin(a))])
def q_mul(a, b):
    w1, x1, y1, z1 = a; w2, x2, y2, z2 = b
    return np.array([w1*w2 - x1*x2 - y1*y2 - z1*z2, w1*x2 + x1*w2 + y1*z2 - z1*y2, w1*y2 - x1*z2 + y1*w2 + z1*x2, w1*z2 + x1*y2 - y1*x2 + z1*w2])
def q_rot(q, v):
    p = np.array([0, *v]); c = q * np.array([1, -1, -1, -1]); return q_mul(q_mul(q, p), c)[1:]
def q_align(u, v):
    u = np.asarray(u, float) / np.linalg.norm(u); v = np.asarray(v, float) / np.linalg.norm(v); c = u @ v
    if c > 1 - 1e-9: return np.array([1., 0, 0, 0])
    ax = np.cross(u, v); n = np.linalg.norm(ax)
    if n < 1e-9: return q_axis((1, 0, 0), 180)
    return q_axis(ax, math.degrees(math.acos(max(-1, min(1, c)))))
def slerp(a, b, t):
    d = a @ b
    if d < 0: b, d = -b, -d
    if d > .9995: r = a + t * (b - a); return r / np.linalg.norm(r)
    th = math.acos(d); return (math.sin((1 - t) * th) * a + math.sin(t * th) * b) / math.sin(th)

def place(q, at, pivot=(8, 8, 8), k=1.0):
    """A move for zview: turn the model's points by q about pivot (scaled by k), then put the pivot at world point 'at'."""
    pv, at = np.asarray(pivot, float), np.asarray(at, float)
    return lambda p: tuple(q_rot(q, (np.asarray(p, float) - pv) * k) + at)

# ---- easing (docs/animation-directive.md: nothing linear, a small overshoot where something arrives) ----------------------------
def clamp(k): return max(0.0, min(1.0, k))
def smoother(k): k = clamp(k); return k * k * k * (k * (k * 6 - 15) + 10)
def back_out(k, s=1.4): k = clamp(k) - 1; return 1 + k * k * ((s + 1) * k + s)
def attention(t):
    """The clip: idle 0-12, you step close at 12, it turns to you by 32 (a small overshoot), holds, you step away at 64 and it eases
    back by 92."""
    if t < 12: return 0.0
    if t < 64: return back_out((t - 12) / 20, 1.2)
    return 1 - smoother((t - 64) / 28)

# ---- shared scene: floor, circle, pylons, their crystals and beams, halos --------------------------------------------------------
GLOW = {'core_crystal', 'core_crystal_small', 'core_shard', 'core_obelisk', 'core_tablet', 'core_ring_0_lit', 'core_ring_1_lit', 'core_ring_2_lit', 'wisp'}
class Shot:
    def __init__(self, night, size=(720, 720), scale=6.0, centre=(40, 46, 40)):
        self.S = Z.Scene(ROOTS, scale=scale, size=size, centre=centre, yaw=35, pitch=24); self.night = night; self.late = []
        self.cam = -self.S.d                                                        # toward the viewer: "you"
        if night: self.S.bg = np.array([22, 24, 34], np.float32)
    def model(self, name, move=None):
        self.S.model(f'{MB}/{name}.json', MB, move=move)
    def nightfall(self):
        """Night: everything dims to about a quarter except what glows in game (lit glyphs, crystals, the lit circle, the wisp)."""
        img = self.S.img; m = img[..., 3] > 0; px = img[..., :3]
        keep = np.zeros(m.shape, bool)
        for hexc in ('9A72E0', 'E2D0FF', '6A4AA8', '4B2F86', '7A52C8', 'B08CF0', 'E9DCFF', 'FFFFFF', 'C8A8FF', 'F4ECFF'):
            c = np.array([int(hexc[i:i + 2], 16) for i in (0, 2, 4)], np.float32)
            for sh in (1.0, .8, .6, .5):
                keep |= np.all(np.abs(px - c * sh) < 4, axis=-1)
        for c in ((154, 114, 224), (226, 208, 255)): keep |= np.all(np.abs(px - np.array(c)) < 4, axis=-1)
        dim = m & ~keep; img[..., :3][dim] *= 0.27
    def lit_model(self, name, move=None):                                           # lit glyphs on stone: the stone dims, the glyphs don't
        self.model(name, move)
    def glow_tex(self, rgb, peak):
        n = 32; yy, xx = np.mgrid[0:n, 0:n]; d = np.hypot(xx - n / 2 + .5, yy - n / 2 + .5) / (n / 2)
        T = np.zeros((n, n, 4), np.float32); T[..., :3] = rgb; T[..., 3] = np.clip(np.clip(1 - d, 0, 1) ** 2 * peak, 0, 245); return T
    def halo(self, c, r, rgb=(200, 170, 255), peak=None):
        self.late.append(('halo', c, r, rgb, peak if peak is not None else (170 if self.night else 90)))
    def beam(self, p0, p1, w, rgb=(196, 160, 255), peak=None):
        self.late.append(('beam', p0, p1, w, rgb, peak if peak is not None else (220 if self.night else 150)))
    def finish(self):
        if self.night: self.nightfall()
        for it in self.late:
            if it[0] == 'halo':
                _, c, r, rgb, pk = it; c = np.asarray(c, float); R, U = self.S.r * r, self.S.u * r
                self.S.face((tuple(c - R + U), tuple(c + R + U), tuple(c - R - U)), self.glow_tex(rgb, pk), (0, 0, 16, 16), 0, 1.0)
            else:
                _, p0, p1, w, rgb, pk = it; p0, p1 = np.asarray(p0, float), np.asarray(p1, float)
                side = np.cross(p1 - p0, self.S.d); side = side / np.linalg.norm(side) * w
                n = 16; T = np.zeros((n, n, 4), np.float32); T[..., :3] = rgb
                k = np.abs(np.arange(n) - n / 2 + .5) / (n / 2); T[..., 3] = (np.clip(1 - k, 0, 1) ** 1.5 * pk)[None, :]
                core = k < .25; T[:, core, :3] = 255
                for a, b in (((p0 - side), (p0 + side)), ):
                    pass
                cs = (tuple(p1 - side), tuple(p1 + side), tuple(p0 - side))
                if np.cross(np.asarray(cs[1]) - cs[0], np.asarray(cs[2]) - cs[0]) @ self.S.d <= 0: cs = (tuple(p1 + side), tuple(p1 - side), tuple(p0 + side))
                self.S.face(cs, T, (0, 0, 16, 16), 0, 1.0)
        im = self.S.image((22, 24, 34) if self.night else (139, 139, 139)); return im

def base(sh, t, a):
    for bx in range(5):
        for bz in range(5): sh.model('core_flagstone', Z.shift(bx * 16, 0, bz * 16))
    ft = floor_tex(True)
    if sh.night:
        keep = dict(Z.SHADE); sh.S.face(((0, 16.03, 0), (80, 16.03, 0), (0, 16.03, 80)), ft, (0, 0, 16, 16), 0, 1.0)
    else: sh.S.face(((0, 16.03, 0), (80, 16.03, 0), (0, 16.03, 80)), ft, (0, 0, 16, 16), 0, 1.0)
    tops = []
    for i, (bx, bz) in enumerate(((0, 0), (4, 0), (0, 4), (4, 4))):
        sh.model('core_pylon_lit', Z.shift(bx * 16, 16, bz * 16))
        y = 16 + 22 + 1.0 * math.sin(t * 0.09 + i * 1.7)
        c = (bx * 16 + 8, y, bz * 16 + 8)
        sh.model('core_crystal_small', place(q_axis((0, 1, 0), t * 2.5 + i * 40), c)); sh.halo(c, 5 + 1.5 * a); tops.append(c)
    return tops

# ---- A: Armillary --------------------------------------------------------------------------------------------------------------
def armillary(sh, t, a):
    tops = base(sh, t, a)
    sh.model('rune_core_lit', Z.shift(32, 16, 32))
    C = np.array([40, 16 + 16 + 30 + 1.2 * math.sin(t * 0.06), 40])
    face = q_align((0, 1, 0), sh.cam)                                                # a ring's plane facing you
    for n, (ax, tilt, spd, ph) in enumerate((((1, 0, 0), 64, 2.2, 0), ((0, 0, 1), -48, -1.4, 30), ((1, 0, 0), 12, 0.6, 60))):
        idle = q_mul(q_axis(ax, tilt + 6 * math.sin(t * 0.03 + n * 2)), q_axis((0, 1, 0), ph + spd * t))
        look = q_mul(face, q_axis((0, 1, 0), ph + spd * t * 0.35))                   # facing you, still turning slowly in its plane
        sh.model(f'core_ring_{n}_lit', place(slerp(idle, look, clamp(a) * (1 - .06 * n) if a <= 1 else a), C))
    tip = q_align((0, 1, 0), (1 - a) * np.array([0, 1, 0]) + a * sh.cam + np.array([0, 1e-3, 0]))
    sh.model('core_crystal', place(q_mul(tip, q_axis((0, 1, 0), t * 1.5)), C)); sh.halo(C, 16 + 5 * a, peak=(200 if sh.night else 110))
    for k in range(4):                                                               # four shards circling the crystal
        ang = t * 3.2 + k * 90; r = 8.5 + 2 * a
        p = C + np.array([r * math.cos(math.radians(ang)), 3 * math.sin(math.radians(ang * 2 + k * 40)), r * math.sin(math.radians(ang))])
        sh.model('core_shard', place(q_axis((0, 1, 0), -ang), p)); sh.halo(p, 3)
    for c in tops: sh.beam(c, C, .9 + .5 * a)
    sh.beam((40, 16 + 16 + 18, 40), C - np.array([0, 10, 0]), 2.2 + a)              # the light rising from the crown

# ---- B: Blooming Heart -----------------------------------------------------------------------------------------------------------
def bloom(sh, t, a):
    tops = base(sh, t, a)
    sh.model('rune_core_lit', Z.shift(32, 16, 32))
    C = np.array([40, 16 + 16 + 30 + 1.0 * math.sin(t * 0.07), 40])
    K = 1.7                                                                          # the flower is big: the centrepiece
    toward = q_slerp_up(a, sh.cam, 0.6)                                              # the flower's axis leans toward you
    spin = q_axis((0, 1, 0), t * 0.8)
    breathe = 4 * math.sin(t * 0.05)
    # two whorls of eight petals, like a lotus: the outer opens wide, the inner stays cupped; for you, both open further
    for whorl, (n0, open_deg, curl, off, rad) in enumerate(((0, 70 + 14 * a, 16 + 8 * a, 0, 6.5), (1, 40 + 18 * a, 10 + 6 * a, 22.5, 4.0))):
        for k in range(8):
            about = q_mul(toward, q_mul(spin, q_axis((0, 1, 0), k * 45 + off)))
            q = q_mul(about, q_axis((1, 0, 0), -(open_deg + breathe)))               # the petal leans out from upright
            p = C + q_rot(about, np.array([0, -6.0 * K, rad * K]))
            sh.model('core_petal', place(q, p, k=K)); p = p + q_rot(q, np.array([0, 7.0 * K, 0]))
            q = q_mul(q, q_axis((1, 0, 0), curl)); sh.model('core_petal', place(q, p, k=K)); p = p + q_rot(q, np.array([0, 7.0 * K, 0]))
            q = q_mul(q, q_axis((1, 0, 0), -curl * 1.6)); sh.model('core_petal_tip', place(q, p, k=K))   # the tip curls back out
    pulse = 1 + 0.06 * math.sin(t * 0.25) + 0.1 * a
    for k, (ax, deg) in enumerate((((0, 1, 0), 0), ((0, 0, 1), 38), ((1, 0, 0), -38))):  # the heart: three crystals crossed
        q = q_mul(toward, q_mul(q_axis(ax, deg), q_axis((0, 1, 0), t * 1.2 + k * 30)))
        sh.model('core_crystal_small', lambda p, q=q: tuple(q_rot(q, (np.asarray(p, float) - 8) * 1.6 * pulse) + C + q_rot(toward, np.array([0, 5, 0]))))
    sh.halo(C + q_rot(toward, np.array([0, 5, 0])), 18 + 8 * a, peak=(210 if sh.night else 120))
    for k in range(12):                                                              # rune motes drifting up round it
        ang = k * 30 + t * 1.5; r = 20 + 3 * math.sin(t * 0.04 + k); h = ((t * 0.35 + k * 5) % 30) - 12
        p = C + np.array([r * math.cos(math.radians(ang)), h, r * math.sin(math.radians(ang))]); sh.halo(p, 2.2, peak=(200 if sh.night else 140))
    for c in tops: sh.beam(c, C, .9 + .5 * a)
def q_slerp_up(a, cam, amount):
    return slerp(np.array([1., 0, 0, 0]), q_align((0, 1, 0), np.array([0, 1, 0]) * (1 - amount) + cam * amount), clamp(a))

# ---- C: Spire --------------------------------------------------------------------------------------------------------------------
def spire(sh, t, a):
    tops = base(sh, t, a)
    sh.model('rune_core_lit', Z.shift(32, 16, 32))
    C = np.array([40, 16 + 16 + 36 + 1.0 * math.sin(t * 0.05), 40])
    lean = q_slerp_up(a, sh.cam, 0.3)
    sh.model('core_obelisk', place(q_mul(lean, q_axis((0, 1, 0), t * 0.8)), C)); sh.halo(C, 18, peak=(150 if sh.night else 70))
    # twelve tablets: idle, a helix two turns tall round the obelisk; for you, a fan like an open book facing you
    cam_flat = np.array([sh.cam[0], 0, sh.cam[2]]); cam_flat /= np.linalg.norm(cam_flat); yaw_you = math.degrees(math.atan2(cam_flat[0], cam_flat[2]))
    for k in range(12):
        f = k / 11
        ang = k * 60 + t * 2.0; hy = -20 + 40 * f; r = 15
        p_idle = C + np.array([r * math.sin(math.radians(ang)), hy, r * math.cos(math.radians(ang))])
        q_idle = q_axis((0, 1, 0), ang)                                              # each faces out from the obelisk
        fan = (f - .5) * 120                                                        # -75 .. 75 degrees, a half circle in front of you
        p_fan = C + q_rot(q_axis((0, 1, 0), yaw_you + fan), np.array([0, (f - .5) * 4 - 4, 18]))
        q_fan = q_mul(q_axis((0, 1, 0), yaw_you + fan), q_axis((1, 0, 0), -12))
        k_a = clamp(a * 1.1 - abs(f - .5) * .1) if a <= 1 else a                    # the middle pages turn first
        p = p_idle + (p_fan - p_idle) * min(1.08, k_a); q = slerp(q_idle, q_fan, min(1, k_a))
        sh.model('core_tablet', place(q, p)); sh.halo(p, 4, peak=(110 if sh.night else 50))
    for c in tops: sh.beam(c, C + np.array([0, -14, 0]), .9 + .5 * a)

OPTIONS = (('A', 'Armillary', armillary), ('B', 'Blooming Heart', bloom), ('C', 'Spire', spire))
if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    cells = []
    for key, name, fn in OPTIONS:
        row = []
        for night in (False, True):
            for a in (0.0, 1.0):
                sh = Shot(night, size=(560, 600), scale=4.6, centre=(40, 50, 40)); fn(sh, 24, a); im = sh.finish()
                d = ImageDraw.Draw(im); d.text((10, 8), f"{key}  {name}  -  {'night' if night else 'day'}, {'turned to you' if a else 'idle'}",
                                                fill=(235, 235, 245) if night else (25, 25, 25))
                row.append(im)
        cells.append(row)
        frames = []
        for t in range(0, 96, 3):
            sh = Shot(True, size=(520, 560), scale=4.3, centre=(40, 50, 40)); fn(sh, t, attention(t)); frames.append(sh.finish())
        frames[0].save(f'{OUT}/ch12_core_{key}_{name.lower().replace(" ", "_")}.gif', save_all=True, append_images=frames[1:], duration=90, loop=0)
        print('option', key, 'done', flush=True)
    W, Hh = cells[0][0].size
    sheet = Image.new('RGB', (W * 4, Hh * 3), (90, 90, 90))
    for r, row in enumerate(cells):
        for c, im in enumerate(row): sheet.paste(im, (c * W, r * Hh))
    sheet.save(f'{OUT}/ch12_core_options.png'); print('sheet', sheet.size)
