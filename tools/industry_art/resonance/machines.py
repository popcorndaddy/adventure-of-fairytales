"""Chapter 10's machines in the workshop set, painted face by face by the shared painter
(tools/industry_art/assembler_medieval/body.py) on one sheet, resonance_machines.png:
  extractor  a stone plinth, an iron firebox with a glowing grate at the front, a glass belly of Raw Resonance in brass bands, and
             a brass tap driven into the block behind it (the Budding Resonance); an iron lid with a valve wheel
  attuner    an iron and stone base with a brass ring, a glass dome over a small crystal that the liquid swirls round, a brass funnel
  cell       a jar of light: an iron lid and foot with brass rings and knob, iron corner posts, glass between; the light fills in 8 steps
             (resonance_cell_level_1..8, drawn over the jar by the blockstate)
Moving and glowing parts (the swirl, the stream of light) are drawn by the renderers.
    python3 machines.py <assets/aof_industry>"""
import json, math, os, sys, importlib.util
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../assembler_medieval')
sp = importlib.util.spec_from_file_location('wpal', H + '/../assembler_medieval/textures.py'); WP = importlib.util.module_from_spec(sp); sp.loader.exec_module(WP)
import body

PAL = dict(WP.PAL)
PAL.update({'1': '34407A', '2': '4A5BA8', '3': '6B7FD6', '4': '8FB4EC', '5': '9FE6F2', '6': 'D2F7FA', '7': 'F4FFFF',   # Resonance
            'P': '8E9ECD', 'k': 'B7C4E5', 'l': '6475AD', 'x': '404880',                                              # Moonsilver
            'G': 'C8DCEE', 'F': '8EA6C4', 'Q': 'F4FFFF',                                                             # glass
            '8': 'E8823A', '9': 'FFD36B', '0': '6E2A14'})                                                            # embers
PAL.update({'(': '1E1330', ')': '2E1B4A', '[': '42286A', ']': '5A3A8C', '{': '7653AE', '}': '9E7FD0', '~': 'C9B5EC'})   # Raw Resonance: murky violet
RAW = '()[]{}~'; PURE = '1234567'
ALPHA = {'G': 70, 'F': 165, 'Q': 210}

class Painter(body.Painter):
    def image(self):
        from PIL import Image
        im = Image.new("RGBA", (self.size, self.size))
        for k in self.order:
            r = self.req[k]; x0, y0 = self.pos[k]; W, Hh = max(1, math.ceil(r['w'])), max(1, math.ceil(r['h']))
            for j in range(Hh):
                for i in range(W):
                    c = getattr(self, 'm_' + r['mat'])(r, i, j, W, Hh, k)
                    im.putpixel((x0 + i, y0 + j), tuple(int(self.pal[c][n:n + 2], 16) for n in (0, 2, 4)) + (ALPHA.get(c, 255),))
        return im

    def m_glass(self, r, i, j, W, H, key):
        """A clear pane: a darker rim, a bright glint running down from the top left, faint glass between."""
        if i in (0, W - 1) or j in (0, H - 1): return 'F'
        if (i == 1 and 1 <= j <= H // 2) or (i == 2 and j == 1): return 'Q'
        return 'G'

    def m_glow(self, r, i, j, W, H, key):
        """Raw Resonance or Resonance light: deep at the bottom, bright at the top, a few sparks."""
        f = j / max(1, H - 1); n = self.h('g', i, j, key)
        if n < .06: return '7'
        if j == 0: return '6'
        return '5' if f < .3 else ('4' if f < .6 else ('3' if f < .85 else '2'))

    def m_crystal(self, r, i, j, W, H, key):
        if j == 0 and r['face'] not in ('up', 'down'): return '7'
        c = i / max(1, W - 1)
        return '6' if c < .25 else ('5' if c < .5 else ('4' if c < .8 else '3'))

    def m_moon(self, r, i, j, W, H, key):
        n = self.h('m', i, j, key)
        if j == 0 or (i == 0 and W > 1): return 'k'
        if (j == H - 1 and H > 1) or (i == W - 1 and W > 2): return 'l'
        if min(W, H) >= 4 and (i, j) in ((1, 1), (W - 2, 1), (1, H - 2), (W - 2, H - 2)): return 'k'
        return 'k' if n < .07 else ('l' if n > .93 else 'P')

    def m_raw(self, r, i, j, W, H, key):
        """Raw Resonance as it is drawn out of the crystals: cloudy dark violet, slow paler swirls through it."""
        w = math.sin(i * 0.9 + j * 0.55) + math.sin(i * 0.37 - j * 1.1) + (self.h('r', i, j, key) - .5)
        return RAW[1] if w < -1.1 else (RAW[2] if w < -0.2 else (RAW[3] if w < 0.6 else (RAW[4] if w < 1.3 else RAW[5])))

    def m_refine(self, r, i, j, W, H, key):
        """In the Attuner's column: murky violet at the bottom, clearing upward into bright pure Resonance at the top."""
        if r['face'] in ('up', 'down'): return PURE[5] if r['face'] == 'up' else RAW[2]
        f = 1 - j / max(1, H - 1)                                   # 0 at the bottom, 1 at the top
        n = self.h('f', i, j, key) * .25
        k = f + n - .12
        if k < .2: return RAW[2]
        if k < .35: return RAW[4]
        if k < .5: return PURE[2]
        if k < .68: return PURE[3]
        if k < .85: return PURE[4]
        return PURE[5] if k < 1 else PURE[6]

P = Painter(PAL)
PARTS = {}
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
T = {"a": "aof_industry:block/resonance_machines", "particle": "aof_industry:block/resonance_machines"}

def box(part, lo, hi, mat, rot=None, glow=False, faces=None):
    PARTS.setdefault(part, []).append(dict(lo=list(lo), hi=list(hi), mat=mat, rot=rot, glow=glow, faces=faces or {}))

def octagon(part, axis, lo, hi, mat, glow=False):
    """An eight-sided column: the box and the same box turned 45 degrees about its middle, a hair shorter so ends never fight."""
    c = [(lo[i] + hi[i]) / 2 for i in range(3)]; a = 'xyz'.index(axis)
    s = (hi[(a + 1) % 3] - lo[(a + 1) % 3]) * 0.4142 / 1.0                       # the turned box is smaller, so the sides meet as an octagon
    box(part, lo, hi, mat, glow=glow)
    lo2, hi2 = list(lo), list(hi); lo2[a] += .02; hi2[a] -= .02
    for k in range(3):
        if k != a: lo2[k] += (hi[k] - lo[k]) * 0.0429; hi2[k] -= (hi[k] - lo[k]) * 0.0429
    box(part, lo2, hi2, mat, rot={"origin": c, "axis": axis, "angle": 45}, glow=glow)

# -- the Extractor (owner, 22 Dec: no fuel, no tap; set it in a geode and it draws from the crystals near it) -------------------
#    a stone plinth and an iron drum, a glass belly of Raw Resonance in brass, and on its lid a brass tuning fork with a small crystal
#    at its root: the fork rings while it draws, and threads of light run from each crystal to it (drawn by the renderer)
E = 'extractor'
box(E, (1, 0, 1), (15, 2, 15), 'stone')                                         # plinth
box(E, (2, 2, 2), (14, 5, 14), 'iron')                                          # iron drum
box(E, (1.8, 3, 1.8), (14.2, 3.8, 14.2), 'brass')                               # a brass band round it
box(E, (3, 5, 3), (13, 6, 13), 'brass')                                         # brass seat
box(E, (4, 6, 4), (12, 13, 12), 'glass')                                        # the glass belly (its Raw Resonance is extractor_level_N)
for x, z in ((3.5, 3.5), (11.5, 3.5), (3.5, 11.5), (11.5, 11.5)): box(E, (x, 6, z), (x + 1, 13, z + 1), 'iron')   # corner straps
box(E, (3, 13, 3), (13, 14, 13), 'brass')                                       # top band
box(E, (4.5, 14, 4.5), (11.5, 15, 11.5), 'iron')                                # lid
box(E, (6.5, 15, 6.5), (9.5, 15.8, 9.5), 'brass')                              # the fork's foot on the lid
box(E, (7.3, 15.8, 7.3), (8.7, 17.4, 8.7), 'crystal', glow=True)                # a small crystal set in it, lit while it draws
box(E, (7.5, 17.4, 7.5), (8.5, 18.4, 8.5), 'brass')                             # the stem
box(E, (6.2, 18.4, 7.5), (9.8, 19.2, 8.5), 'brass')                             # the bend of the fork
box(E, (5.8, 19, 7.5), (6.8, 23.6, 8.5), 'brass'); box(E, (9.2, 19, 7.5), (10.2, 23.6, 8.5), 'brass')   # the two tines
box(E, (5.9, 23.6, 7.6), (6.7, 24.2, 8.4), 'steel'); box(E, (9.3, 23.6, 7.6), (10.1, 24.2, 8.4), 'steel')   # their tips
box(E, (6.8, 2.6, 1.2), (9.2, 4.6, 2), 'brass'); box(E, (7.5, 3, 0.4), (8.5, 4, 1.2), 'iron')   # a spout on the drum for buckets
for x, z in ((1.6, 1.6), (13.6, 1.6), (1.6, 13.6), (13.6, 13.6)): box(E, (x, 2, z), (x + .8, 2.5, z + .8), 'brass')   # plinth bolts
box(E, (12, 9.5, 5.2), (12.6, 12.5, 6.4), 'brass'); box(E, (12, 7.6, 5.2), (12.6, 8.2, 6.4), 'brass')   # level marks on the glass
for n in range(1, 9):                                                           # Raw Resonance in the belly, in eighths of the tank
    box(f'extractor_level_{n}', (4.6, 6, 4.6), (11.4, 6 + 6.6 * n / 8, 11.4), 'raw', glow=True)

# -- the Attuner: three blocks stacked (owner, 22 Dec: it turns raw energy into a pure form for fuel and magic, and should look it)
#    basin   an iron tub on a stone plinth: you pour Raw Resonance in and it churns, cloudy violet
#    column  a glass column where the liquid rises and clears, violet to bright, through three brass rings that turn (attuner_ring)
#    crown   brass prongs holding a floating crystal of pure light (attuner_crystal) that streams Resonance to the Cells
B = 'attuner_basin'
box(B, (0.5, 0, 0.5), (15.5, 2, 15.5), 'stone')
box(B, (1.5, 2, 1.5), (14.5, 10, 3), 'iron'); box(B, (1.5, 2, 13), (14.5, 10, 14.5), 'iron')
box(B, (1.5, 2, 3), (3, 10, 13), 'iron'); box(B, (13, 2, 3), (14.5, 10, 13), 'iron')
box(B, (3, 2, 3), (13, 3, 13), 'under')
box(B, (3, 3, 3), (13, 8.4, 13), 'raw', glow=True)                              # the churning Raw Resonance
for y in (4, 7.5): box(B, (1.3, y, 1.3), (14.7, y + .7, 14.7), 'brass')        # bands round the tub
box(B, (1, 10, 1), (15, 11, 2.5), 'brass'); box(B, (1, 10, 13.5), (15, 11, 15), 'brass')   # its brass rim
box(B, (1, 10, 2.5), (2.5, 11, 13.5), 'brass'); box(B, (13.5, 10, 2.5), (15, 11, 13.5), 'brass')
box(B, (6.5, 9.6, 0.2), (9.5, 10.6, 1.5), 'brass')                              # a pouring lip at the front
box(B, (5.5, 8.4, 5.5), (10.5, 15, 10.5), 'glass')                              # a glass neck the liquid rises through
box(B, (6.1, 8.4, 6.1), (9.9, 15, 9.9), 'raw', glow=True)
box(B, (5, 8.4, 5), (11, 9.2, 11), 'iron'); box(B, (4.5, 15, 4.5), (11.5, 16, 11.5), 'brass')   # its iron foot and brass collar
for x, z in ((0.8, 0.8), (14.2, 0.8), (0.8, 14.2), (14.2, 14.2)): box(B, (x, 2, z), (x + 1, 11, z + 1), 'iron')   # corner posts
C = 'attuner_column'
box(C, (3, 0, 3), (13, 1.5, 13), 'brass'); box(C, (3, 14.5, 3), (13, 16, 13), 'brass')
octagon(C, 'y', (4, 1.5, 4), (12, 14.5, 12), 'glass')
box(C, (5.2, 1.5, 5.2), (10.8, 14.5, 10.8), 'refine', glow=True)                # clearing as it rises
for x, z in ((2.6, 2.6), (12.4, 2.6), (2.6, 12.4), (12.4, 12.4)): box(C, (x, 0, z), (x + 1, 16, z + 1), 'iron')   # posts
R = 'attuner_ring'                                                              # one turning ring (the renderer draws three)
box(R, (3.4, 7.7, 3.4), (12.6, 8.3, 4.2), 'brass'); box(R, (3.4, 7.7, 11.8), (12.6, 8.3, 12.6), 'brass')
box(R, (3.4, 7.7, 4.2), (4.2, 8.3, 11.8), 'brass'); box(R, (11.8, 7.7, 4.2), (12.6, 8.3, 11.8), 'brass')
for x, z in ((7.5, 3.0), (7.5, 12.6), (3.0, 7.5), (12.6, 7.5)): box(R, (x, 7.5, z), (x + 1, 8.5, z + .4) if z in (3.0, 12.6) else (x + .4, 8.5, z + 1), 'steel')   # studs
K = 'attuner_crown'
box(K, (2, 0, 2), (14, 1.5, 14), 'iron'); box(K, (2.5, 1.5, 2.5), (13.5, 2.5, 13.5), 'brass')
box(K, (5, 2.5, 5), (11, 3, 11), 'glow', glow=True)                             # a pool of pure light the crystal hangs over
for (lo, hi, ang, org) in (((7.25, 2.5, 2.6), (8.75, 10, 4.1), -22.5, (8, 2.5, 3.35)), ((7.25, 2.5, 11.9), (8.75, 10, 13.4), 22.5, (8, 2.5, 12.65))):
    box(K, lo, hi, 'brass', rot={"origin": list(org), "axis": "x", "angle": ang})
for (lo, hi, ang, org) in (((2.6, 2.5, 7.25), (4.1, 10, 8.75), 22.5, (3.35, 2.5, 8)), ((11.9, 2.5, 7.25), (13.4, 10, 8.75), -22.5, (12.65, 2.5, 8))):
    box(K, lo, hi, 'brass', rot={"origin": list(org), "axis": "z", "angle": ang})
for x, z in ((2.2, 2.2), (12.8, 2.2), (2.2, 12.8), (12.8, 12.8)): box(K, (x, 1.5, z), (x + 1, 4, z + 1), 'steel')   # corner studs
X = 'attuner_crystal'                                                           # floats and turns above the crown
box(X, (6.5, 7, 6.5), (9.5, 12, 9.5), 'crystal', glow=True)
box(X, (6.5, 7.3, 6.5), (9.5, 11.7, 9.5), 'crystal', glow=True, rot={"origin": [8, 9.5, 8], "axis": "y", "angle": 45})
box(X, (7.1, 12, 7.1), (8.9, 14, 8.9), 'crystal', glow=True); box(X, (7.1, 5.4, 7.1), (8.9, 7, 8.9), 'crystal', glow=True)
box(X, (7.6, 14, 7.6), (8.4, 15, 8.4), 'crystal', glow=True)

# -- the Cell (the jar; its light is cell_level_N). Iron and brass, to match the Extractor and Attuner (owner's pick of three,
#    22 Dec, after the first Moonsilver jar's colours didn't land) ---------------------------------------------------------------
def cell(part, cap, trim, post):
    box(part, (2, 0, 2), (14, 2, 14), cap)                                      # foot
    box(part, (2.5, 2, 2.5), (13.5, 2.8, 13.5), trim)                           # ring the glass sits in
    box(part, (2.5, 12.7, 2.5), (13.5, 13.5, 13.5), trim)                       # and under the lid
    box(part, (2, 13.5, 2), (14, 15, 14), cap)                                  # lid
    box(part, (4.5, 15, 4.5), (11.5, 15.6, 11.5), cap)                          # its raised top
    box(part, (7, 15.6, 7), (9, 16.4, 9), trim)                                 # knob
    for x, z in ((2.5, 2.5), (12.5, 2.5), (2.5, 12.5), (12.5, 12.5)): box(part, (x, 2.8, z), (x + 1, 12.7, z + 1), post)
    box(part, (3, 2.8, 3), (13, 12.7, 13), 'glass')
    for x, z in ((2.2, 2.2), (13.2, 2.2), (2.2, 13.2), (13.2, 13.2)): box(part, (x, 0.6, z), (x + .6, 1.4, z + .6), trim)   # foot bolts
cell('cell', 'iron', 'brass', 'iron')
for n in range(1, 9):
    box(f'cell_level_{n}', (4, 2.8, 4), (12, 2.8 + 9.9 * n / 8 - 0.02, 12), 'glow', glow=True)

def element(part, i, e):
    out = {"from": [round(v, 3) for v in e['lo']], "to": [round(v, 3) for v in e['hi']], "faces": {}}
    for f in FACES:
        mat = e['faces'].get(f, e['mat'])
        P.face((part, i, f), mat, f, e['lo'], e['hi'])
        out["faces"][f] = {"texture": "#a", "uv": P.uv((part, i, f)) if hasattr(P, 'pos') else None}
    if e['rot']: out["rotation"] = e['rot']
    if e['glow']: out["forge_data"] = {"block_light": 15, "sky_light": 15}
    return out

def check(m):
    for e in m["elements"]:
        assert all(-16 <= v <= 32 for v in e["from"] + e["to"]), e
        if "rotation" in e: assert e["rotation"]["angle"] in (-45, -22.5, 0, 22.5, 45), e

if __name__ == "__main__":
    A_ = sys.argv[1]; MB = A_ + '/models/block'; os.makedirs(MB, exist_ok=True)
    for part, els in PARTS.items():
        for i, e in enumerate(els): element(part, i, e)
    P.pack(); P.image().save(A_ + '/textures/block/resonance_machines.png')
    for part, els in PARTS.items():
        m = {"parent": "minecraft:block/block", "textures": T, "render_type": "minecraft:translucent",
             "elements": [element(part, i, e) for i, e in enumerate(els)]}
        check(m); json.dump(m, open(f"{MB}/resonance_{part}.json", "w"))
    print("atlas", P.size, {k: len(v) for k, v in PARTS.items()})
