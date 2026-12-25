"""Draws a small world of real Minecraft blocks from their own blockstates and models (study and previews only), for the
ready-made Blueprints (docs/superpowers/specs/2026-12-24-industry-blueprints.md).

Blocks are given as states, like "minecraft:oak_stairs[facing=east,half=bottom]". Each is looked up the way the game does it:
blockstate variant or multipart, the model and its parents, the element boxes, x/y turns; foliage and grass get a green tint.
Faces hidden behind a full opaque neighbour are skipped. Uses zview's depth-correct face drawing.

    VANILLA=<minecraft-assets checkout>/assets/minecraft   (blockstates, models/block, textures/block)
"""
import json, math, os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview')
import numpy as np
from zview import Scene, corners, default_uv, SHADE

V = os.environ.get('VANILLA', '/tmp/mca/assets/minecraft')
GRASS, FOLIAGE = (0.57, 0.74, 0.35), (0.47, 0.67, 0.27)
WATER = (0.25, 0.46, 0.89)

def parse(state):
    name, props = state, {}
    if '[' in state:
        name, rest = state[:-1].split('[', 1)
        for kv in rest.split(','):
            if kv: k, v = kv.split('='); props[k] = v
    if ':' not in name: name = 'minecraft:' + name
    return name, props

_models, _bs = {}, {}
def model(ref):
    """(elements, resolve) of a model, following its parents."""
    ref = ref.split(':')[-1]
    if ref in _models: return _models[ref]
    tex, els, r = {}, None, ref
    while r:
        f = os.path.join(V, 'models', r + '.json')
        if not os.path.exists(f): break
        d = json.load(open(f))
        for k, v in d.get('textures', {}).items(): tex.setdefault(k, v)
        if els is None and 'elements' in d: els = d['elements']
        r = d.get('parent', '').split(':')[-1]
        if r.startswith('builtin'): break
    def resolve(x):
        for _ in range(10):
            if not x.startswith('#'): break
            x = tex.get(x[1:], '')
        return x
    _models[ref] = (els or [], resolve)
    return _models[ref]

def blockstate(name):
    p = name.split(':')[1]
    if p not in _bs:
        f = os.path.join(V, 'blockstates', p + '.json')
        _bs[p] = json.load(open(f)) if os.path.exists(f) else None
    return _bs[p]

def matches(cond, props):
    if 'OR' in cond: return any(matches(c, props) for c in cond['OR'])
    if 'AND' in cond: return all(matches(c, props) for c in cond['AND'])
    return all(props.get(k, 'false' if v in ('true', 'false') else '') in str(v).split('|') for k, v in cond.items())

def models_for(state):
    """[(model ref, x, y)] for a state."""
    name, props = parse(state)
    bs = blockstate(name)
    if bs is None: return []
    out = []
    if 'variants' in bs:
        best = None
        for key, v in bs['variants'].items():
            want = dict(kv.split('=') for kv in key.split(',') if kv)
            if all(props.get(k) == val for k, val in want.items()):
                if best is None or len(want) > best[0]: best = (len(want), v)
        if best is None: best = (0, next(iter(bs['variants'].values())))
        v = best[1]; v = v[0] if isinstance(v, list) else v
        out.append((v['model'], v.get('x', 0), v.get('y', 0), v.get('uvlock', False)))
    else:
        for part in bs['multipart']:
            if 'when' not in part or matches(part['when'], props):
                for v in (part['apply'] if isinstance(part['apply'], list) else [part['apply']]):
                    out.append((v['model'], v.get('x', 0), v.get('y', 0), v.get('uvlock', False)))
    return out

_full = {}
def full(state):
    """Whether a state is a whole opaque cube (it hides its neighbours' faces)."""
    if state in _full: return _full[state]
    ms = models_for(state); ok = False
    if len(ms) == 1:
        els, res = model(ms[0][0])
        if len(els) == 1 and els[0]['from'] == [0, 0, 0] and els[0]['to'] == [16, 16, 16]:
            t = res(next(iter(els[0]['faces'].values()))['texture'])
            ok = not any(w in t for w in ('glass', 'leaves', 'ice', 'slime', 'honey', 'spawner', 'scaffold'))
    _full[state] = ok
    return ok

def rot(p, x, y):
    """A point (pixels) turned by a variant's x then y, about the block's centre (as the game does)."""
    px, py, pz = p[0] - 8, p[1] - 8, p[2] - 8
    for _ in range(x // 90 % 4): py, pz = -pz, py
    for _ in range(y // 90 % 4): px, pz = -pz, px
    return (px + 8, py + 8, pz + 8)

FACE_DIR = {'north': (0, 0, -1), 'south': (0, 0, 1), 'east': (1, 0, 0), 'west': (-1, 0, 0), 'up': (0, 1, 0), 'down': (0, -1, 0)}
def turned_dir(face, x, y):
    d = np.array(FACE_DIR[face], float) * 8 + 8
    t = rot(tuple(d), x, y); t = tuple(int(round((c - 8) / 8)) for c in t)
    return t

class World:
    def __init__(self): self.b = {}
    def set(self, x, y, z, state): self.b[(x, y, z)] = state
    def get(self, x, y, z): return self.b.get((x, y, z))

    def render(self, scale=12, size=(900, 700), yaw=35, pitch=30, centre=None, bg=(139, 139, 139), textures=None):
        xs, ys, zs = zip(*self.b) if self.b else ((0,), (0,), (0,))
        c = centre or ((min(xs) + max(xs) + 1) / 2 * 16, (min(ys) + max(ys) + 1) / 2 * 16, (min(zs) + max(zs) + 1) / 2 * 16)
        s = Scene({'minecraft': textures or os.path.join(V, 'textures')}, scale / 16, size, c, yaw, pitch)
        later = []
        for (bx, by, bz), st in sorted(self.b.items()):
            if st is None or st.startswith('minecraft:air'): continue
            glassy = any(w in st for w in ('glass', 'water', 'ice', 'leaves'))
            (later if glassy else [None]).append((bx, by, bz, st)) if glassy else self._block(s, bx, by, bz, st)
        for bx, by, bz, st in later: self._block(s, bx, by, bz, st)
        s.bg = np.array(bg, np.float32)
        return s.image(bg)

    def _water(self, s, bx, by, bz, st):
        """Water, drawn the way the game shows it: a tinted surface a little below the top (lower for flowing water), and
        sides only where it meets air."""
        lvl = int(parse(st)[1].get('level', 0)); h = 14.2 - (lvl * 1.6 if lvl < 8 else 0)
        if (self.get(bx, by + 1, bz) or '').startswith('minecraft:water'): h = 16
        tex = s.tex('block/water_still').copy(); tex[..., :3] *= WATER; tex[..., 3] = np.maximum(tex[..., 3], 200)
        for name in ('up', 'north', 'south', 'east', 'west'):
            if name != 'up':
                dx, dy, dz = FACE_DIR[name]; n = self.get(bx + dx, by + dy, bz + dz)
                if n and not n.startswith('minecraft:air'): continue
            cs = [(p[0] + bx * 16, p[1] + by * 16, p[2] + bz * 16) for p in corners(name, [0, 0, 0], [16, h, 16])]
            shade = {'up': 1.0, 'north': 0.8, 'south': 0.8, 'east': 0.6, 'west': 0.6}[name]
            s.face(cs, tex, default_uv(name, [0, 0, 0], [16, h, 16]), 0, shade)

    def _block(self, s, bx, by, bz, st):
        if st.startswith('minecraft:water'): return self._water(s, bx, by, bz, st)
        for ref, rx, ry, lock in models_for(st):
            els, res = model(ref)
            for e in els:
                lo, hi = e['from'], e['to']
                er = e.get('rotation')
                for name, f in e['faces'].items():
                    cf = f.get('cullface')
                    if cf:
                        dx, dy, dz = turned_dir(cf, rx, ry)
                        n = self.get(bx + dx, by + dy, bz + dz)
                        if n and full(n): continue
                        if n and n == st and any(w in st for w in ('glass', 'water', 'leaves')): continue
                    t = res(f['texture'])
                    if not t: continue
                    uv = f.get('uv', default_uv(name, lo, hi)); uvrot = f.get('rotation', 0)
                    if lock and not er and (rx or ry):      # uvlock: the texture stays lined up with the world, as in game
                        pa, pb = rot(tuple(lo), rx, ry), rot(tuple(hi), rx, ry)
                        rlo = [min(a, b) for a, b in zip(pa, pb)]; rhi = [max(a, b) for a, b in zip(pa, pb)]
                        fname = {v: k for k, v in FACE_DIR.items()}[turned_dir(name, rx, ry)]
                        cs = [(p[0] + bx * 16, p[1] + by * 16, p[2] + bz * 16) for p in corners(fname, rlo, rhi)]
                        tex = s.tex(t.split(':')[-1] if ':' in t else t)
                        fd = FACE_DIR[fname]
                        shade = {(0, 1, 0): 1.0, (0, -1, 0): 0.5, (0, 0, -1): 0.8, (0, 0, 1): 0.8, (1, 0, 0): 0.6, (-1, 0, 0): 0.6}[fd]
                        s.face(cs, tex, default_uv(fname, rlo, rhi), 0, shade); continue
                    cs = corners(name, lo, hi)
                    if er:
                        o = er['origin']; a = math.radians(er['angle']); co, sn = math.cos(a), math.sin(a)
                        def tr(p):
                            q = [p[0] - o[0], p[1] - o[1], p[2] - o[2]]
                            if er['axis'] == 'y': q = [q[0] * co + q[2] * sn, q[1], -q[0] * sn + q[2] * co]
                            elif er['axis'] == 'x': q = [q[0], q[1] * co - q[2] * sn, q[1] * sn + q[2] * co]
                            else: q = [q[0] * co - q[1] * sn, q[0] * sn + q[1] * co, q[2]]
                            return (q[0] + o[0], q[1] + o[1], q[2] + o[2])
                        cs = [tr(p) for p in cs]
                    cs = [rot(p, rx, ry) for p in cs]
                    cs = [(p[0] + bx * 16, p[1] + by * 16, p[2] + bz * 16) for p in cs]
                    tex = s.tex(t.split(':')[-1] if ':' in t else t)
                    if 'tintindex' in f:
                        tint = GRASS if 'grass' in t else FOLIAGE
                        tex = tex.copy(); tex[..., :3] *= tint
                    fd = turned_dir(name, rx, ry)
                    shade = {(0, 1, 0): 1.0, (0, -1, 0): 0.5, (0, 0, -1): 0.8, (0, 0, 1): 0.8, (1, 0, 0): 0.6, (-1, 0, 0): 0.6}[fd]
                    s.face(cs, tex, uv, uvrot, shade)
