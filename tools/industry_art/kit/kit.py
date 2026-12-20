"""Material kit for Storage & Industry models (owner, 19 Dec 22:20: textures need depth, texture and colour).

Every face of a model is painted for its exact size in pixels (a 3 px copper beam gets a 3 px bevel and its own
rivets), the way Create and our crate are drawn, instead of cropping a flat 16x16 swatch. Faces are packed into one
sheet per model, with identical faces shared. Light comes from the top left: top and left edges catch it, bottom and
right edges fall into shade. Palettes have 7 hue-shifted tones (warm shadows on copper, cool on steel). All pixel
rules are integer: no anti-aliasing, no soft shapes.
"""
import json, math, os
from PIL import Image

def ramp(*cols): return {i: c for i, c in enumerate(cols)}

COPPER = ramp((62, 30, 24), (100, 50, 34), (140, 74, 44), (176, 102, 58), (204, 132, 78), (226, 166, 108), (246, 208, 160))
STEEL = ramp((52, 58, 72), (80, 90, 106), (108, 120, 136), (138, 150, 164), (168, 180, 192), (198, 208, 216), (232, 238, 242))
SLATE = ramp((22, 24, 32), (34, 38, 50), (48, 54, 68), (62, 70, 86), (80, 90, 106), (102, 112, 128), (130, 140, 156))
IRON = ramp((26, 22, 24), (40, 34, 36), (56, 48, 48), (74, 64, 62), (94, 82, 78), (120, 106, 98), (150, 136, 124))
BRICK = ramp((54, 22, 18), (84, 34, 24), (114, 48, 32), (142, 64, 42), (168, 86, 56), (192, 112, 76), (214, 142, 102))
MORTAR = ramp((58, 54, 54), (74, 70, 68), (92, 88, 84), (110, 106, 100), (128, 124, 118), (146, 142, 136), (166, 162, 156))
WOOD = ramp((52, 28, 18), (78, 44, 26), (104, 62, 36), (130, 82, 48), (154, 104, 62), (176, 128, 80), (198, 154, 104))
EMBER = ramp((90, 20, 12), (150, 40, 16), (204, 72, 22), (238, 116, 34), (252, 164, 60), (255, 210, 110), (255, 242, 196))
DIAL = ramp((60, 56, 50), (110, 104, 94), (170, 164, 150), (206, 200, 186), (228, 224, 210), (242, 240, 230), (252, 250, 244))
RED = (176, 40, 34)

# tier metals for the trim (the base machine is copper)
TIERS = {
    '': COPPER,
    'iron': ramp((40, 42, 48), (66, 70, 78), (96, 100, 108), (126, 130, 138), (156, 160, 166), (190, 192, 196), (226, 228, 230)),
    'emberbrass': ramp((76, 24, 16), (124, 44, 22), (170, 70, 30), (206, 100, 40), (232, 134, 56), (248, 172, 86), (255, 214, 140)),
    'moonsilver': ramp((36, 42, 76), (58, 68, 112), (86, 100, 150), (118, 134, 184), (152, 170, 212), (188, 204, 234), (226, 236, 252)),
}

def _h(*v):
    """A fixed small hash (same pixels every run)."""
    x = 2166136261
    for a in v: x = ((x ^ (int(a) & 0xffffffff)) * 16777619) & 0xffffffff
    return x

class Canvas:
    def __init__(self, w, h): self.w, self.h = w, h; self.px = [[None] * w for _ in range(h)]
    def put(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h: self.px[y][x] = c
    def fill(self, c):
        for y in range(self.h):
            for x in range(self.w): self.px[y][x] = c
    def image(self):
        im = Image.new('RGBA', (self.w, self.h), (0, 0, 0, 0))
        for y in range(self.h):
            for x in range(self.w):
                c = self.px[y][x]
                if c is not None: im.putpixel((x, y), tuple(c) + (255,))
        return im

def bevel(cv, pal, base=3, hi=5, lo=1, top=None):
    cv.fill(pal[base])
    w, h = cv.w, cv.h
    if w >= 2 and h >= 2:
        for x in range(w): cv.put(x, 0, pal[top if top is not None else hi]); cv.put(x, h - 1, pal[lo])
        for y in range(1, h - 1): cv.put(0, y, pal[hi - 1]); cv.put(w - 1, y, pal[lo + 1])
        cv.put(0, 0, pal[min(6, hi + 1)]); cv.put(w - 1, h - 1, pal[max(0, lo - 1)])

def rivet(cv, pal, x, y):
    cv.put(x, y, pal[6]); cv.put(x + 1, y, pal[4]); cv.put(x, y + 1, pal[4]); cv.put(x + 1, y + 1, pal[1])

# ---------------------------------------------------------------- face skins: (canvas, palette set, seed)
def metal_band(cv, P, s, metal='trim'):
    """Copper (or the tier's metal). Thin strips: a lit top lip and a shaded underside. Wide faces: hammered plates
    with seams every 8 px along the long side, a rivet each side of every seam, and a soft wear pattern."""
    pal = P[metal]; w, h = cv.w, cv.h
    if min(w, h) <= 2:
        for y in range(h):
            for x in range(w):
                t = 4 if y == 0 and h > 1 else 3 if h > 1 else 4
                if _h(s, x // 2, y) % 6 == 0: t += 1
                cv.put(x, y, pal[t])
        if w > 1: cv.put(w - 1, h - 1, pal[2])
        return
    bevel(cv, pal, base=3, hi=5, lo=1)
    long_x = w >= h
    for y in range(1, h - 1):
        for x in range(1, w - 1):
            a, b2 = (x, y) if long_x else (y, x)
            k = _h(s, a // 2, b2) % 10
            cv.put(x, y, pal[4] if k == 0 else pal[2] if k == 1 else pal[3])
    if long_x:
        for x in range(1, w - 1): cv.put(x, 1, pal[4])
    else:
        for y in range(1, h - 1): cv.put(1, y, pal[4])
    L = w if long_x else h
    seams = list(range(8, L - 2, 8)) if L >= 12 else []
    for q in seams:
        for r in range(1, (h if long_x else w) - 1):
            if long_x: cv.put(q, r, pal[1]); cv.put(q + 1, r, pal[4])
            else: cv.put(r, q, pal[1]); cv.put(r, q + 1, pal[4])
    if (h if long_x else w) >= 4:
        mid = (h if long_x else w) // 2 - 1
        spots = [1, L - 3] + [q - 2 for q in seams] + [q + 2 for q in seams]
        for q in spots:
            if 1 <= q <= L - 3:
                rivet(cv, pal, q, mid) if long_x else rivet(cv, pal, mid, q)

def round_bar(cv, P, s, metal='steel', vertical=True):
    """A turned steel post or rod: shaded across its width like a cylinder, a bright reflection a third of the way in."""
    pal = P[metal]
    n = cv.w if vertical else cv.h
    prof = [1, 3, 5, 6, 5, 4, 3, 3, 2, 2, 1, 1] if n > 4 else [2, 5, 3, 1]
    for i in range(n):
        t = prof[min(len(prof) - 1, int(i * len(prof) / n))]
        for j in range(cv.h if vertical else cv.w):
            k = _h(s, i, j // 2) % 13
            c = pal[max(0, min(6, t + (1 if k == 0 else -1 if k == 1 else 0)))]
            cv.put(i, j, c) if vertical else cv.put(j, i, c)

def panel(cv, P, s, metal='slate', rivets=True):
    """A slate plate: raised bevelled rim, a recessed field with soft wear, rivets in the corners when there's room."""
    pal = P[metal]; bevel(cv, pal, base=3, hi=5, lo=1)
    w, h = cv.w, cv.h
    if w >= 6 and h >= 6:
        for x in range(1, w - 1): cv.put(x, 1, pal[2])                   # shadow cast into the recess by the top rim
        for y in range(2, h - 1): cv.put(1, y, pal[2])
        for x in range(2, w - 1): cv.put(x, h - 2, pal[4])               # light caught on the recess's lower lip
        for y in range(1, h - 2): cv.put(w - 2, y, pal[4])
        for y in range(2, h - 2):
            for x in range(2, w - 2):
                k = _h(s, x // 2, y) % 9
                cv.put(x, y, pal[2] if k == 0 else pal[4] if k == 1 else pal[3])
        if rivets and w >= 9 and h >= 9:
            for x, y in ((2, 2), (w - 4, 2), (2, h - 4), (w - 4, h - 4)): rivet(cv, P['trim'], x, y)
    else:
        for y in range(1, h - 1):
            for x in range(1, w - 1):
                if _h(s, x, y) % 7 == 0: cv.put(x, y, pal[2])

def tread(cv, P, s, metal='steel'):
    """Steel tread plate: raised diagonal bars catching the light, on a darker field."""
    pal = P[metal]; bevel(cv, pal, base=2, hi=4, lo=0)
    for y in range(1, cv.h - 1):
        for x in range(1, cv.w - 1):
            u = (x + 2 * (y // 3)) % 6; v = y % 3
            if (u, v) in ((0, 0), (1, 1)): cv.put(x, y, pal[5])
            elif (u, v) in ((1, 0), (2, 1)): cv.put(x, y, pal[1])

def brick(cv, P, s):
    """Fire brick in running bond: 4x2 bricks, light top edges, dark mortar."""
    b, m = P['brick'], P['mortar']
    for y in range(cv.h):
        for x in range(cv.w):
            row = y // 3; off = 2 if row % 2 else 0
            if y % 3 == 2 or (x + off) % 5 == 4: cv.put(x, y, m[1]); continue
            t = 3 + (1 if y % 3 == 0 else 0) - (1 if (x + off) % 5 == 3 else 0)
            k = _h(s, (x + off) // 5, row) % 4
            cv.put(x, y, b[max(0, min(6, t + (k == 0) - (k == 1)))])

def tank(cv, P, s, rows=True):
    """Riveted boiler plate: shaded like a curved drum across its width, a riveted seam across the middle."""
    round_bar(cv, P, s, 'steel', vertical=True)
    pal = P['steel']
    if rows and cv.h >= 6:
        y = cv.h // 2
        for x in range(cv.w): cv.put(x, y, pal[1]); cv.put(x, y - 1, pal[4])
        for x in range(1, cv.w - 1, 3): cv.put(x, y - 1, pal[6]); cv.put(x, y, pal[2])

def door(cv, P, s, lit=False):
    """A fire-box door: a bevelled metal frame with hinges and a latch round horizontal grate bars. Unlit, the gaps
    are black; lit, the fire shows between the bars, brightest at the bottom where the coals are."""
    pal = P['trim']; bevel(cv, pal, base=3, hi=5, lo=1)
    w, h = cv.w, cv.h
    for y in range(1, h - 1):
        for x in range(2, w - 2):
            bar = y % 2 == 1
            if bar: c = P['slate'][4] if x == 2 else P['slate'][3] if x < w - 3 else P['slate'][2]
            elif lit:
                depth = (y - 1) / max(1, h - 3)                   # 0 at the top, 1 at the bottom
                t = 3 + int(depth * 3) + (1 if _h(s, x, y) % 4 == 0 else 0)
                c = EMBER[min(6, t)]
            else: c = P['slate'][0]
            cv.put(x, y, c)
    for y in (1, h - 2): cv.put(1, y, P['slate'][1])           # hinges on the left
    cv.put(w - 2, h // 2, pal[6]); cv.put(w - 2, h // 2 + 1, pal[1])   # latch on the right

def dial(cv, P, s):
    """A round pressure gauge: a metal ring (corners filled to read round), a pale face, a red needle at the top."""
    pal = P['trim']; w, h = cv.w, cv.h
    cv.fill(pal[3])
    for x in range(w): cv.put(x, 0, pal[4]); cv.put(x, h - 1, pal[1])
    for y in range(h): cv.put(0, y, pal[4] if y < h - 1 else pal[1]); cv.put(w - 1, y, pal[2])
    cv.put(0, 0, pal[3]); cv.put(w - 1, 0, pal[3]); cv.put(0, h - 1, pal[1]); cv.put(w - 1, h - 1, pal[0])
    for y in range(1, h - 1):
        for x in range(1, w - 1): cv.put(x, y, DIAL[5] if y > 1 else DIAL[4])
    if w >= 5 and h >= 5:
        cv.put(1, 1, pal[3]); cv.put(w - 2, 1, pal[3]); cv.put(1, h - 2, pal[2]); cv.put(w - 2, h - 2, pal[2])   # round the face
        cx, cy = w // 2, h // 2
        cv.put(cx, cy, DIAL[0]); cv.put(cx - 1, cy - 1, RED); cv.put(cx + 1, cy - 1, DIAL[2])

def wood(cv, P, s):
    """Worn handle wood: grain along the length, darker at the ends."""
    pal = P['wood']
    for y in range(cv.h):
        for x in range(cv.w):
            t = 3 + (1 if x == 0 or y == 0 else 0) - (1 if x == cv.w - 1 or y == cv.h - 1 else 0)
            if _h(s, x, y // 3) % 5 == 0: t -= 1
            cv.put(x, y, pal[max(0, t)])

def pipe(cv, P, s, hot=False):
    """A copper pipe seen from the side: round-shaded across it; hot, a glowing line runs along the bright side."""
    round_bar(cv, {'steel': P['trim']}, s, 'steel', vertical=cv.w < cv.h)
    if hot:
        along_y = cv.w < cv.h
        n = cv.w if along_y else cv.h
        i = max(1, n // 3)
        for j in range(cv.h if along_y else cv.w):
            c = EMBER[5] if j % 4 else EMBER[6]
            cv.put(i, j, c) if along_y else cv.put(j, i, c)
            k = i + 1
            cv.put(k, j, EMBER[3]) if along_y else cv.put(j, k, EMBER[3])

def flange(cv, P, s):
    """A pipe flange or collar: a bevelled ring with bolt heads."""
    metal_band(cv, P, s, 'trim')
    if cv.w >= 5 and cv.h >= 5:
        for x, y in ((1, 1), (cv.w - 2, cv.h - 2)): cv.put(x, y, P['steel'][6])

def dark(cv, P, s):
    pal = P['slate']; bevel(cv, pal, base=1, hi=3, lo=0)

SKINS = {'band': metal_band, 'bar': round_bar, 'panel': panel, 'plate': lambda c, P, s: panel(c, P, s, rivets=False),
         'tread': tread, 'brick': brick, 'tank': tank, 'door': door, 'door_lit': lambda c, P, s: door(c, P, s, True),
         'dial': dial, 'wood': wood, 'pipe': pipe, 'pipe_hot': lambda c, P, s: pipe(c, P, s, True), 'flange': flange,
         'dark': dark, 'iron': lambda c, P, s: panel(c, {**P, 'slate': IRON}, s, 'slate', rivets=True),
         'hbar': lambda c, P, s: round_bar(c, P, s, 'steel', vertical=False)}

def palettes(tier=''):
    return {'trim': TIERS[tier], 'steel': STEEL, 'slate': SLATE, 'brick': BRICK, 'mortar': MORTAR, 'wood': WOOD}

# ---------------------------------------------------------------- models
FACES = ('north', 'south', 'east', 'west', 'up', 'down')

def face_size(face, fr, to):
    dx, dy, dz = (to[i] - fr[i] for i in range(3))
    w, h = {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy), 'up': (dx, dz), 'down': (dx, dz)}[face]
    return max(1, round(w)), max(1, round(h))

class Model:
    """Elements whose faces are painted by skins: Model().add(from, to, skin or {face: skin}, hide=(faces...))."""
    def __init__(self, name): self.name = name; self.els = []

    def add(self, fr, to, skin, hide=()):
        skins = skin if isinstance(skin, dict) else {f: skin for f in FACES}
        if isinstance(skin, dict) and 'all' in skin: skins = {**{f: skin['all'] for f in FACES}, **skin}
        self.els.append((fr, to, {f: s for f, s in skins.items() if f in FACES and f not in hide}))
        return self

    def build(self, assets, tier='', size=None, extra_textures=None):
        """Paint the sheet, write the texture and return the model JSON (textures in aof_industry:block/<name>)."""
        P = palettes(tier)
        regions = {}; order = []
        for i, (fr, to, faces) in enumerate(self.els):
            for f, sk in faces.items():
                w, h = face_size(f, fr, to)
                key = (sk, w, h, f in ('up', 'down'))
                if key not in regions: regions[key] = None; order.append(key)
        S = size or 64
        while True:                                   # shelf packing; grow the sheet until everything fits
            x = y = rowh = 0; ok = True
            for key in sorted(order, key=lambda k: -k[2]):
                w, h = key[1], key[2]
                if x + w > S: x, y, rowh = 0, y + rowh + 1, 0
                if y + h > S: ok = False; break
                regions[key] = (x, y); x += w + 1; rowh = max(rowh, h)
            if ok: break
            S *= 2
        sheet = Image.new('RGBA', (S, S), (0, 0, 0, 0))
        for key, (x, y) in regions.items():
            sk, w, h, flat = key
            cv = Canvas(w, h); SKINS[sk](cv, P, _h(hash(sk) & 0xffff, w, h))
            sheet.alpha_composite(cv.image(), (x, y))
        tex = self.name + (f'_{tier}' if tier else '')
        sheet.save(os.path.join(assets, 'textures/block', tex + '.png'))
        k = 16 / S
        elements = []
        for fr, to, faces in self.els:
            e = {'from': fr, 'to': to, 'faces': {}}
            for f, sk in faces.items():
                w, h = face_size(f, fr, to); x, y = regions[(sk, w, h, f in ('up', 'down'))]
                e['faces'][f] = {'texture': '#s', 'uv': [x * k, y * k, (x + w) * k, (y + h) * k]}
            elements.append(e)
        return {'parent': 'minecraft:block/block', 'textures': {'s': f'aof_industry:block/{tex}', 'particle': f'aof_industry:block/{tex}'},
                'elements': elements}

def octagon(m, cx, cz, size, y0, y1, skin, cut=None):
    """A round column or drum made of two crossed boxes (an octagon from above)."""
    c = cut if cut is not None else max(1, size // 4)
    r = size / 2
    m.add([cx - r, y0, cz - r + c], [cx + r, y1, cz + r - c], skin)                    # the middle, full width
    m.add([cx - r + c, y0, cz - r], [cx + r - c, y1, cz - r + c], skin, hide=('south',))   # front cap
    m.add([cx - r + c, y0, cz + r - c], [cx + r - c, y1, cz + r], skin, hide=('north',))   # back cap (no overlap: no flicker)
