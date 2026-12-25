"""Tools for writing the ready-made Blueprints by hand (docs/superpowers/specs/2026-12-24-industry-blueprints.md): a grid of
block states with fills, mixes for textured walls, gable and hip roofs from stairs, and the finishing pass the game does on its
own (fences, panes, walls and bars join their neighbours; stairs form corners). Each building is a function in buildings.py.
"""
import random
from world import World, parse, full

CONNECT = ('_fence', '_pane', 'iron_bars', '_wall')
SIDES = {'north': (0, 0, -1), 'south': (0, 0, 1), 'east': (1, 0, 0), 'west': (-1, 0, 0)}
OPP = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east'}
LEFT = {'north': 'west', 'west': 'south', 'south': 'east', 'east': 'north'}

def st(name, **p):
    name = name if ':' in name else 'minecraft:' + name
    return name + ('[' + ','.join(f'{k}={v}' for k, v in p.items()) + ']' if p else '')

class B(World):
    def __init__(self, seed=1):
        super().__init__(); self.rnd = random.Random(seed)

    def put(self, x, y, z, s):
        if callable(s): s = s(x, y, z)
        if isinstance(s, (list, tuple)): s = self.pick(s)
        self.set(x, y, z, s)

    def pick(self, mix):
        """mix: [(state, weight), ...] or [state, ...]: a weighted pick, for walls with texture."""
        if isinstance(mix[0], tuple):
            r = self.rnd.random() * sum(w for _, w in mix)
            for s, w in mix:
                r -= w
                if r <= 0: return s
            return mix[-1][0]
        return self.rnd.choice(mix)

    def fill(self, x0, y0, z0, x1, y1, z1, s):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1): self.put(x, y, z, s)

    def box(self, x0, y0, z0, x1, y1, z1, s):
        """The four walls of a box (no floor or roof)."""
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1): self.put(x, y, z0, s); self.put(x, y, z1, s)
            for z in range(z0, z1 + 1): self.put(x0, y, z, s); self.put(x1, y, z, s)

    def clear(self, x0, y0, z0, x1, y1, z1):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1): self.b.pop((x, y, z), None)

    def gable(self, x0, x1, z0, z1, y, stairs, ridge, along='x', over=1, gable_fill=None, top=None):
        """A pitched roof over x0..x1, z0..z1 (the walls), eaves at height y, ridge along 'x' or 'z', overhang 'over'.
        stairs/ridge are block names (e.g. 'dark_oak_stairs', 'dark_oak_slab'); gable_fill fills the end triangles."""
        if along == 'x':
            a0, a1, b0, b1 = x0 - over, x1 + over, z0 - over, z1 + over
            lo_face, hi_face = 'south', 'north'
        else:
            a0, a1, b0, b1 = z0 - over, z1 + over, x0 - over, x1 + over
            lo_face, hi_face = 'east', 'west'
        width = b1 - b0 + 1; layers = (width + 1) // 2
        for k in range(layers):
            yy = y + k; lb, hb = b0 + k, b1 - k
            for a in range(a0, a1 + 1):
                if lb == hb or (top and lb >= hb):
                    self._p(along, a, yy, lb, st(ridge, type='bottom') if 'slab' in ridge else ridge)
                    continue
                if lb > hb: break
                self._p(along, a, yy, lb, st(stairs, facing=lo_face, half='bottom'))
                self._p(along, a, yy, hb, st(stairs, facing=hi_face, half='bottom'))
            if gable_fill and lb + 1 <= hb - 1:          # the end walls under this layer
                ga = (x0, x1) if along == 'x' else (z0, z1)
                for a in ga:
                    for bb in range(max(lb + 1, (z0 if along == 'x' else x0)), min(hb - 1, (z1 if along == 'x' else x1)) + 1):
                        self._p(along, a, yy, bb, gable_fill)
        if width % 2 == 0 and ridge:                       # even width: a slab ridge on top
            k = layers; yy = y + k - 1
        return y + layers

    def _p(self, along, a, y, b, s):
        if along == 'x': self.put(a, y, b, s)
        else: self.put(b, y, a, s)

    def finish(self):
        """What the game works out by itself: joins and stair corners."""
        for (x, y, z), s in list(self.b.items()):
            name, p = parse(s)
            if any(c in name for c in CONNECT) and not name.endswith('_fence_gate'):   # a gate has no side joins (facing, open, in_wall)
                for side, (dx, dy, dz) in SIDES.items():
                    n = self.get(x + dx, y, z + dz)
                    j = bool(n) and (any(c in parse(n)[0] for c in CONNECT) and (('_wall' in name) == ('_wall' in parse(n)[0]) or True)
                                     or full(n))
                    if '_fence' in name and n and '_fence' in parse(n)[0] and 'gate' not in n: j = True
                    if '_wall' in name: p[side] = 'low' if j else 'none'
                    else: p[side] = 'true' if j else 'false'
                if '_wall' in name:
                    above = self.get(x, y + 1, z)
                    straight = (p['north'] != 'none') == (p['south'] != 'none') and (p['east'] != 'none') == (p['west'] != 'none') \
                        and ((p['north'] != 'none') != (p['east'] != 'none'))
                    p['up'] = 'false' if straight and not above else 'true'
                self.b[(x, y, z)] = st(name, **p)
        for (x, y, z), s in list(self.b.items()):
            name, p = parse(s)
            if name.endswith('_stairs') and 'facing' in p:
                p['shape'] = self._shape(x, y, z, p)
                self.b[(x, y, z)] = st(name, **p)

    def _stair(self, x, y, z):
        s = self.get(x, y, z)
        if not s: return None
        n, p = parse(s)
        return p if n.endswith('_stairs') else None

    def _shape(self, x, y, z, p):
        f, h = p['facing'], p.get('half', 'bottom')
        dx, _, dz = SIDES[f]
        back = self._stair(x + dx, y, z + dz)
        if back and back.get('half', 'bottom') == h and back['facing'] in (LEFT[f], OPP[LEFT[f]]):
            o = back['facing']; ox, _, oz = SIDES[OPP[o]]
            side = self._stair(x + ox, y, z + oz)
            if not (side and side['facing'] == f and side.get('half', 'bottom') == h):
                return 'outer_left' if o == LEFT[f] else 'outer_right'
        front = self._stair(x - dx, y, z - dz)
        if front and front.get('half', 'bottom') == h and front['facing'] in (LEFT[f], OPP[LEFT[f]]):
            o = front['facing']; ox, _, oz = SIDES[o]
            side = self._stair(x + ox, y, z + oz)
            if not (side and side['facing'] == f and side.get('half', 'bottom') == h):
                return 'inner_left' if o == LEFT[f] else 'inner_right'
        return 'straight'

    def materials(self):
        """Blocks to build it, counted the way you'd carry them (a slab is half a block's worth? no: one slab item each)."""
        from collections import Counter
        c = Counter()
        for s in self.b.values():
            n = parse(s)[0].split(':')[1]
            if n in ('air', 'water', 'lava'): continue
            if n.endswith('_door') and 'upper' in s: continue
            if n.endswith('_wall_torch'): n = n.replace('_wall_torch', '_torch')
            if n == 'wall_torch': n = 'torch'
            if n == 'farmland': n = 'dirt'
            c[n] += 1
        return c


# ---- details the reference villages use (Towns and Towers, ChoiceTheorem's, Moog's), as helpers ----
OUT = {'north': (0, -1), 'south': (0, 1), 'east': (1, 0), 'west': (-1, 0)}
ALONG = {'north': (1, 0), 'south': (1, 0), 'east': (0, 1), 'west': (0, 1)}

def window(b, x, y, z, face, wood='spruce', h=2, w=1, sill='stone_brick_stairs', shutters=True, glass='glass_pane'):
    """A window in a wall at (x, y, z) facing out 'face': panes, open shutters either side, a sill under it."""
    ox, oz = OUT[face]; ax, az = ALONG[face]
    for i in range(w):
        for j in range(h): b.put(x + ax * i, y + j, z + az * i, st(glass))
        if sill: b.put(x + ax * i + ox, y - 1, z + az * i + oz, st(sill, facing=OPP[face], half='top'))
    if shutters:
        l = (x - ax + ox, z - az + oz); r = (x + ax * w + ox, z + az * w + oz)
        for j in range(h):                      # open, lying flat against the wall either side of the window
            b.put(l[0], y + j, l[1], st(f'{wood}_trapdoor', facing=face, half='bottom', open='true'))
            b.put(r[0], y + j, r[1], st(f'{wood}_trapdoor', facing=face, half='bottom', open='true'))

def planter(b, x, y, z, face, w=2, wood='spruce'):
    """A window box under a window: trapdoors round a strip of rooted dirt (its flowers are left out)."""
    ox, oz = OUT[face]; ax, az = ALONG[face]
    for i in range(w):
        b.put(x + ax * i + ox, y, z + az * i + oz, 'minecraft:rooted_dirt')
        b.put(x + ax * i + 2 * ox, y, z + az * i + 2 * oz, st(f'{wood}_trapdoor', facing=face, half='bottom', open='true'))
    b.put(x - ax + ox, y, z - az + oz, st(f'{wood}_trapdoor', facing=('west' if face in ('north', 'south') else 'north'), half='bottom', open='true'))
    b.put(x + ax * w + ox, y, z + az * w + oz, st(f'{wood}_trapdoor', facing=('east' if face in ('north', 'south') else 'south'), half='bottom', open='true'))

def eaves(b, x0, x1, z0, z1, y, stairs, along='x', over=1):
    """Upside-down stairs under the roof's lowest row, so the eaves read thick (as the reference roofs do)."""
    if along == 'x':
        for x in range(x0 - over, x1 + over + 1):
            b.put(x, y - 1, z0 - over, st(stairs, facing='south', half='top'))
            b.put(x, y - 1, z1 + over, st(stairs, facing='north', half='top'))
    else:
        for z in range(z0 - over, z1 + over + 1):
            b.put(x0 - over, y - 1, z, st(stairs, facing='east', half='top'))
            b.put(x1 + over, y - 1, z, st(stairs, facing='west', half='top'))

def lamp_post(b, x, y, z, fence='spruce_fence', h=2, base='stone_brick_wall'):
    b.put(x, y, z, st(base))
    for j in range(1, h): b.put(x, y + j, z, st(fence))
    b.put(x, y + h, z, st('lantern', hanging='false'))


def gable_trim(b, x0, x1, z0, z1, y, stairs, along='x', over=1):
    """Finish a gable roof's ends: an upside-down stair under every stair of the end rafters, so the edge reads as a solid,
    thick board instead of bare steps (as ChoiceTheorem's and Towns and Towers roofs do)."""
    if along == 'x':
        ends, b0, b1 = (x0 - over, x1 + over), z0 - over, z1 + over
        lo, hi = 'south', 'north'
    else:
        ends, b0, b1 = (z0 - over, z1 + over), x0 - over, x1 + over
        lo, hi = 'east', 'west'
    layers = (b1 - b0 + 2) // 2
    for a in ends:
        for k in range(layers):
            lb, hb = b0 + k, b1 - k
            if lb >= hb: break
            for bb, f in ((lb, lo), (hb, hi)):
                p = (a, y + k - 1, bb) if along == 'x' else (bb, y + k - 1, a)
                if p not in b.b: b.put(*p, st(stairs, facing=f, half='top'))


def gable_frame(b, along, a, lo, hi, y, top, fill, wood, window=True, gable_fill='minecraft:spruce_planks'):
    """A gable end in half-timber: plaster with a beam across the bottom, a king post up the middle and a small window
    either side of the post. Only the gable's own infill is replaced, so the roof, ridge and eaves stay as they are.
    'a' is the end wall's x (along x) or z (along z); lo..hi its width."""
    mid = (lo + hi) // 2
    key = (lambda c, yy: (a, yy, c)) if along == 'x' else (lambda c, yy: (c, yy, a))
    def infill(c, yy): return b.get(*key(c, yy)) == gable_fill
    cells = [(c, yy) for yy in range(y, top + 1) for c in range(lo, hi + 1) if infill(c, yy)]
    axis = 'z' if along == 'x' else 'x'
    for c, yy in cells:
        if yy == y: s = st(f'{wood}_log', axis=axis)
        elif c == mid: s = st(f'{wood}_log', axis='y')
        elif window and yy == y + 1 and c in (mid - 2, mid + 2): s = st('glass_pane')
        else: s = fill
        b.put(*key(c, yy), s)


def chimney(b, wall, c, out, top, mix, base=None):
    """A stone chimney on an outside wall, the way a player builds one: a straight stack three wide and two deep standing
    against the wall from the ground up, taking the roof's overhang where it passes, then a third row over the wall once it
    is clear of the roof, so the top is a full 3 x 3 with a lit campfire set into the middle (four sides round it, nothing
    sticking out). A fireplace opening at floor level faces into the room, with the campfire inside it.
    wall: the wall's x (out east/west) or z (out north/south); c: the middle of the stack along the wall."""
    ox, oz = OUT[out]; ax, az = ALONG[out]
    def at(d, t):
        return ((wall + ox * d, c + t) if ox else (c + t, wall + oz * d))
    for d in (1, 2):
        for t in (-1, 0, 1):
            x, z = at(d, t)
            b.put(x, 0, z, base or mix)
            for y in range(1, top + 1): b.put(x, y, z, mix)
    for t in (-1, 0, 1):                         # over the wall: from just above the roof to the top
        x, z = at(0, t)
        roof = max([y for y in range(0, top) if b.get(x, y, z) not in (None, 'minecraft:air')], default=0)
        for y in range(roof + 1, top + 1): b.put(x, y, z, mix)
    for d in (0, 1, 2):                          # the top course in plain stone bricks
        for t in (-1, 0, 1):
            x, z = at(d, t); b.put(x, top, z, 'minecraft:stone_bricks')
    x, z = at(1, 0); b.put(x, top, z, st('campfire', lit='true', signal_fire='false', facing=out))
    # fireplace: an opening in the wall at floor level, the fire burning inside the stack
    wx, wz = at(0, 0); b.put(wx, 1, wz, 'minecraft:air'); b.put(x, 1, z, st('campfire', lit='true', signal_fire='false', facing=OPP[out]))


def ridge(b):
    """The height of the highest roof block (stairs or slab), for a chimney to clear by one."""
    return max(y for (x, y, z), s in b.b.items() if s and ('_stairs' in s or '_slab' in s))


def hip(b, x0, x1, z0, z1, y, stairs, cap, under=None, steep=False):
    """A hipped (pyramid) roof over x0..x1, z0..z1 (already including any overhang), eaves at height y: each layer a ring of
    stairs one block in from the one below, all facing up the slope, corners worked out by finish(). cap tops it off."""
    k = 0
    while x0 + k <= x1 - k and z0 + k <= z1 - k:
        a0, a1, c0, c1, yy = x0 + k, x1 - k, z0 + k, z1 - k, y + (2 * k if steep else k)
        if steep and k:                                # a course of blocks under each ring: twice as steep
            for x in range(a0, a1 + 1):
                for z in range(c0, c1 + 1):
                    if x in (a0, a1) or z in (c0, c1): b.put(x, yy - 1, z, under); b.put(x, yy - 2, z, under)
        if k and under:                                # boards under each ring, so the roof is solid like a player's
            for x in range(a0, a1 + 1):
                for z in range(c0, c1 + 1):
                    if (x in (a0, a1) or z in (c0, c1)) and b.get(x, yy - 1, z) in (None, 'minecraft:air'): b.put(x, yy - 1, z, under)
        if a0 == a1 and c0 == c1:
            b.put(a0, yy, c0, cap); return yy
        if a0 == a1 or c0 == c1:                       # a short ridge on an oblong roof
            for x in range(a0, a1 + 1):
                for z in range(c0, c1 + 1): b.put(x, yy, z, cap)
            return yy
        for x in range(a0, a1 + 1):
            b.put(x, yy, c0, st(stairs, facing='south')); b.put(x, yy, c1, st(stairs, facing='north'))
        for z in range(c0 + 1, c1):
            b.put(a0, yy, z, st(stairs, facing='east')); b.put(a1, yy, z, st(stairs, facing='west'))
        k += 1
    return y + k


def ladder(b, x, z, y0, y1, facing):
    """A ladder from y0 to y1 on the wall behind it ('facing' is the way it faces, out from that wall)."""
    for y in range(y0, y1 + 1): b.put(x, y, z, st('ladder', facing=facing))


def octagon(cx, cz, r, cut=None):
    """The cells of an octagon of radius r round (cx, cz): a square with its corners cut off."""
    cut = (r + 1) // 2 if cut is None else cut
    return {(cx + dx, cz + dz) for dx in range(-r, r + 1) for dz in range(-r, r + 1) if abs(dx) + abs(dz) <= 2 * r - cut}


def ring(cells):
    """The edge cells of a set of cells (those with a side open to the outside)."""
    return {(x, z) for (x, z) in cells if any((x + dx, z + dz) not in cells for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)))}


def cone(b, cx, cz, r, y, stairs, under, cap, steep=False):
    """A pointed roof over an octagon: rings of stairs, each one in and one up, every stair facing the middle, boards
    under each ring so it is solid; cap on the point. Returns the height of the point."""
    k = 0
    while r - k >= 1:
        cells = octagon(cx, cz, r - k, cut=max(0, (r - k + 1) // 2))
        yy = y + (2 * k if steep else k)
        for (x, z) in ring(cells):
            dx, dz = cx - x, cz - z
            f = ('east' if dx > 0 else 'west') if abs(dx) >= abs(dz) else ('south' if dz > 0 else 'north')
            if steep and k:
                b.put(x, yy - 2, z, under); b.put(x, yy - 1, z, under); b.put(x, yy, z, st(stairs, facing=f))
            else:
                b.put(x, yy, z, st(stairs, facing=f))
                if k and b.get(x, yy - 1, z) in (None, 'minecraft:air'): b.put(x, yy - 1, z, under)
        k += 1
    yy = y + (2 * k if steep else k)
    if steep: b.put(cx, yy - 2, cz, under); b.put(cx, yy - 1, cz, under); b.put(cx, yy, cz, cap); return yy
    b.put(cx, yy - 1, cz, under); b.put(cx, yy, cz, cap)
    return yy
