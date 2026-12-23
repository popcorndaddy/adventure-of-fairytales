"""Shared scene helpers for the Rune Core's previews (awaken.py): quaternions, placing a model, easing curves, and Shot, which
renders the real model files with zview by day or at night (unlit parts dimmed; glowing parts stay bright with soft halos).
Split out of the old three-option preview after the Armillary was chosen (22 Dec)."""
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
GLOW = {'core_crystal', 'core_crystal_small', 'core_shard', 'core_ring_0_lit', 'core_ring_1_lit', 'core_ring_2_lit', 'wisp'}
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

