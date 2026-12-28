"""A depth-correct preview renderer for Minecraft block models (study and previews only).

Reads the real model JSON (elements, face uvs, uv rotation, texture references), lights faces the way Minecraft does
(top 1.0, north/south 0.8, east/west 0.6, bottom 0.5) and keeps a depth value for every pixel, so posts, beams and
moving parts overlap exactly as they do in game. Views from the north-east, above: the north (front) and east faces
and the top show. Parts can be moved with a function on their corner points (a platen lowering, an arm turning).
"""
import math
import json, math, os
import numpy as np
from PIL import Image

SHADE = {'up': 1.0, 'down': 0.5, 'north': 0.8, 'south': 0.8, 'east': 0.6, 'west': 0.6}

def load_model(path, models_root):
    d = json.load(open(path)); tex = {}; els = None
    while True:
        for k, v in d.get('textures', {}).items(): tex.setdefault(k, v)
        if els is None and 'elements' in d: els = d['elements']
        p = d.get('parent', '')
        if ':' not in p or p.startswith('minecraft:'): break
        d = json.load(open(os.path.join(models_root, p.split(':')[1] + '.json')))
    def resolve(ref):
        for _ in range(8):
            if not ref.startswith('#'): break
            ref = tex.get(ref[1:], '')
        return ref
    return els or [], resolve

def corners(face, lo, hi):
    """Top-left, top-right, bottom-left of the face as seen from outside it (Minecraft's uv orientation)."""
    (x0, y0, z0), (x1, y1, z1) = lo, hi
    return {'north': ((x1, y1, z0), (x0, y1, z0), (x1, y0, z0)),
            'south': ((x0, y1, z1), (x1, y1, z1), (x0, y0, z1)),
            'east': ((x1, y1, z1), (x1, y1, z0), (x1, y0, z1)),
            'west': ((x0, y1, z0), (x0, y1, z1), (x0, y0, z0)),
            'up': ((x0, y1, z0), (x1, y1, z0), (x0, y1, z1)),
            'down': ((x0, y0, z1), (x1, y0, z1), (x0, y0, z0))}[face]

def default_uv(face, lo, hi):
    (x0, y0, z0), (x1, y1, z1) = lo, hi
    return {'north': (16 - x1, 16 - y1, 16 - x0, 16 - y0), 'south': (x0, 16 - y1, x1, 16 - y0),
            'east': (16 - z1, 16 - y1, 16 - z0, 16 - y0), 'west': (z0, 16 - y1, z1, 16 - y0),
            'up': (x0, z0, x1, z1), 'down': (x0, 16 - z1, x1, 16 - z0)}[face]

class Scene:
    def __init__(self, textures_root, scale=16, size=(560, 560), centre=(8, 8, 8), yaw=45, pitch=30):
        self.root = textures_root; self.s = scale; self.W, self.H = size
        self.c = np.array(centre, float); self.cache = {}
        a, b = math.radians(yaw), math.radians(pitch)
        # the viewer stands to the north-east, above: looking along d
        d = np.array([-math.sin(a) * math.cos(b), -math.sin(b), math.cos(a) * math.cos(b)])
        up = np.array([0, 1.0, 0]); r = np.cross(d, up); r /= np.linalg.norm(r); u = np.cross(r, d)
        self.d, self.r, self.u = d, r, u
        self.bg = np.array([139, 139, 139], np.float32)
        self.img = np.zeros((self.H, self.W, 4), np.float32)
        self.z = np.full((self.H, self.W), -1e9, np.float32)

    def tex(self, ref):
        if ref not in self.cache:
            ns, p = ref.split(':') if ':' in ref else ('minecraft', ref)
            f = os.path.join(self.root.get(ns, self.root['minecraft']) if isinstance(self.root, dict) else self.root, p + '.png')
            im = Image.open(f).convert('RGBA')
            if im.height > im.width: im = im.crop((0, 0, im.width, im.width))
            self.cache[ref] = np.asarray(im, np.float32)
        return self.cache[ref]

    def proj(self, p):
        q = np.asarray(p, float) - self.c
        return (self.W / 2 + q @ self.r * self.s, self.H * 0.55 - q @ self.u * self.s, -(q @ self.d))

    def face(self, cs, tex, uv, rot, shade, tri=False, cull=True):
        """A parallelogram from corner A along AB and AC (tri: only the triangle ABC; cull False: seen from both sides)."""
        A, B, C = [np.asarray(c, float) for c in cs]
        n = np.cross(B - A, C - A)
        if cull and n @ self.d <= 0: return             # facing away (n points inwards for these corner orders)
        pa, pb, pc = self.proj(A), self.proj(B), self.proj(C)
        P = np.array([pa, pb, pc, (pb[0] + pc[0] - pa[0], pb[1] + pc[1] - pa[1], 0)])
        x0, x1 = int(max(0, math.floor(P[:, 0].min()))), int(min(self.W - 1, math.ceil(P[:, 0].max())))
        y0, y1 = int(max(0, math.floor(P[:, 1].min()))), int(min(self.H - 1, math.ceil(P[:, 1].max())))
        if x1 < x0 or y1 < y0: return
        ex, ey = pb[0] - pa[0], pb[1] - pa[1]; fx, fy = pc[0] - pa[0], pc[1] - pa[1]
        det = ex * fy - ey * fx
        if abs(det) < 1e-9: return
        X, Y = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
        dx, dy = X - pa[0], Y - pa[1]
        s = (dx * fy - dy * fx) / det; t = (ex * dy - ey * dx) / det
        inside = (s >= 0) & (s < 1) & (t >= 0) & (t < 1)
        if tri: inside &= (s + t) < 1
        if not inside.any(): return
        depth = pa[2] + s * (pb[2] - pa[2]) + t * (pc[2] - pa[2])
        ss, tt = {0: (s, t), 90: (t, 1 - s), 180: (1 - s, 1 - t), 270: (1 - t, s)}[rot]
        u0, v0, u1, v1 = uv
        T = tex; th, tw = T.shape[:2]; k = tw / 16
        tu = np.clip(np.floor((u0 + ss * (u1 - u0)) * k - 1e-4 * np.sign(u1 - u0)).astype(int), 0, tw - 1)
        tv = np.clip(np.floor((v0 + tt * (v1 - v0)) * k - 1e-4 * np.sign(v1 - v0)).astype(int), 0, th - 1)
        col = T[tv, tu]
        ok = inside & (col[..., 3] > 8) & (depth > self.z[y0:y1 + 1, x0:x1 + 1])
        zz = self.z[y0:y1 + 1, x0:x1 + 1]; im = self.img[y0:y1 + 1, x0:x1 + 1]
        c = col.copy(); c[..., :3] *= shade
        if (col[ok][:, 3] < 250).any():                 # tinted glass: draw it after everything behind it
            k = (c[..., 3:4] / 255)[ok]; back = np.where(im[ok][:, 3:4] > 0, im[ok][:, :3], self.bg)
            im[ok] = np.concatenate([back * (1 - k) + c[ok][:, :3] * k, np.full((int(ok.sum()), 1), 255)], axis=1)
            return
        zz[ok] = depth[ok]; c[..., 3] = 255
        im[ok] = c[ok]

    def model(self, path, models_root, move=None, textures=None):
        """Draw a model; move(point) -> point transforms every corner (block rotation, a lowered head, a turning arm)."""
        els, resolve = load_model(path, models_root)
        for e in els:
            lo, hi = e['from'], e['to']
            er = e.get('rotation')
            turn = None
            if er:                                        # an element turned about its own origin
                o = er['origin']; a = math.radians(er['angle']); c, sn = math.cos(a), math.sin(a)
                if er['axis'] == 'z': turn = rot_z(er['angle'], o[0], o[1])
                elif er['axis'] == 'y': turn = lambda p, o=o, c=c, sn=sn: (o[0] + (p[0] - o[0]) * c + (p[2] - o[2]) * sn, p[1], o[2] - (p[0] - o[0]) * sn + (p[2] - o[2]) * c)
                else: turn = lambda p, o=o, c=c, sn=sn: (p[0], o[1] + (p[1] - o[1]) * c - (p[2] - o[2]) * sn, o[2] + (p[1] - o[1]) * sn + (p[2] - o[2]) * c)
            for name, f in e['faces'].items():
                ref = resolve(f['texture'])
                if textures and ref in textures: ref = textures[ref]
                cs = corners(name, lo, hi)
                if turn: cs = [turn(c) for c in cs]
                if move: cs = [move(c) for c in cs]
                self.face(cs, self.tex(ref), f.get('uv', default_uv(name, lo, hi)), f.get('rotation', 0), SHADE[name])

    def image(self, bg=(139, 139, 139)):
        out = np.zeros((self.H, self.W, 3), np.float32); out[:] = bg
        m = self.img[..., 3] > 0
        out[m] = self.img[..., :3][m]
        return Image.fromarray(np.clip(out, 0, 255).astype(np.uint8))

# point helpers
def rot_y(deg, cx=8, cz=8):
    a = math.radians(deg)
    return lambda p: (cx + (p[0] - cx) * math.cos(a) - (p[2] - cz) * math.sin(a), p[1], cz + (p[0] - cx) * math.sin(a) + (p[2] - cz) * math.cos(a))
def rot_z(deg, cx=8, cy=8):
    a = math.radians(deg)
    return lambda p: (cx + (p[0] - cx) * math.cos(a) - (p[1] - cy) * math.sin(a), cy + (p[0] - cx) * math.sin(a) + (p[1] - cy) * math.cos(a), p[2])
def shift(dx=0, dy=0, dz=0): return lambda p: (p[0] + dx, p[1] + dy, p[2] + dz)
def chain(*fs):
    def g(p):
        for f in fs: p = f(p)
        return p
    return g
def blockstate_y(deg):
    """Minecraft's blockstate y rotation (clockwise seen from above, about the block centre)."""
    return rot_y(deg)
