"""Chapter 10's machines in the workshop set, painted face by face by the shared painter
(tools/industry_art/assembler_medieval/body.py) on one sheet, resonance_machines.png:
  extractor  a stone plinth, an iron firebox with a glowing grate at the front, a glass belly of Raw Resonance in brass bands, and
             a brass tap driven into the block behind it (the Singing Stone); an iron lid with a valve wheel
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
            '8': 'E8823A', '9': 'FFD36B', '0': '6E2A14', 'Y': 'FFF4C2', 'R': 'B8431E'})                                                            # embers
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

    def m_grate(self, r, i, j, W, H, key):
        """The firebox burning, seen through its bars: red at the top, orange, then a white-hot bed of coals at the bottom."""
        if i in (0, W - 1): return 'c'
        if i % 3 == 0: return 'b'
        n = self.h('e', i, j, key)
        if j == 0: return 'R' if n < .6 else '0'
        if j == H - 1: return 'Y' if n < .45 else '9'
        return '9' if n < .35 else '8'

    def m_grate_cold(self, r, i, j, W, H, key):
        """The same door with the fire out: iron bars over grey ash and a last dull ember or two."""
        if i in (0, W - 1) or j == 0: return 'd'
        if i % 3 == 0: return 'c'
        n = self.h('e', i, j, key)
        if j == H - 1: return 'o' if n < .15 else ('d' if n < .5 else 'c')
        return 'a' if n < .5 else 'b'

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

# -- the Extractor: its front (firebox) faces north; the tap goes into the block behind (south) ----------------------------------
E = 'extractor'
box(E, (1, 0, 1), (15, 2, 15), 'stone')                                         # plinth
box(E, (2, 2, 2), (14, 6, 13), 'iron')                                          # firebox body
box(E, (4, 2.4, 1.6), (12, 5.8, 2), 'grate_cold')                              # its door, cold (the fire is extractor_fire)
box(E, (3, 6, 3), (13, 7, 13), 'brass')                                         # brass seat
box(E, (4, 7, 4), (12, 13, 12), 'glass')                                        # the glass belly
for x, z in ((3.5, 3.5), (11.5, 3.5), (3.5, 11.5), (11.5, 11.5)): box(E, (x, 7, z), (x + 1, 13, z + 1), 'iron')   # corner straps
box(E, (3, 13, 3), (13, 14, 13), 'brass')                                       # top band
box(E, (4.5, 14, 4.5), (11.5, 15, 11.5), 'iron')                                # lid
box(E, (7.5, 15, 7.5), (8.5, 16, 8.5), 'brass')                                 # valve stem
box(E, (5.5, 15.6, 7.6), (10.5, 16, 8.4), 'brass'); box(E, (7.6, 15.6, 5.5), (8.4, 16, 10.5), 'brass')   # its wheel
box(E, (7, 9, 12), (9, 11, 14.5), 'brass')                                      # the tap, out of the belly
box(E, (6, 8, 14.5), (10, 12, 16), 'iron')                                      # flange against the stone
box(E, (7.25, 9.25, 16), (8.75, 10.75, 17.5), 'steel')                          # driven into the stone behind
for x, z in ((1.6, 1.6), (13.6, 1.6), (1.6, 13.6), (13.6, 13.6)): box(E, (x, 2, z), (x + .8, 2.5, z + .8), 'brass')   # plinth bolts
box('extractor_fire', (4.1, 2.5, 1.45), (11.9, 5.7, 1.6), 'grate', glow=True)   # the fire behind the bars, drawn when it's lit
for n in range(1, 9):                                                           # Raw Resonance in the belly, in eighths of the tank
    box(f'extractor_level_{n}', (4.6, 7, 4.6), (11.4, 7 + 5.6 * n / 8, 11.4), 'glow', glow=True)
for b in (0, 1):                                                                # a pressure gauge on the firebox's side
    box(E, (14, 2.6 + b * .02, 6.2), (14.6, 5.4 - b * .02, 9), 'gauge', faces={'east': 'gauge'},
        rot={"origin": [14.3, 4, 7.6], "axis": "x", "angle": 45} if b else None)
box(E, (2.5, 6, 10.5), (4.5, 15.5, 12.5), 'iron')                                # the firebox's flue, up the back corner
box(E, (2.2, 15.5, 10.2), (4.8, 16.3, 12.8), 'iron')                            # its cap
box(E, (2.3, 10, 10.3), (4.7, 10.8, 12.7), 'brass')                             # a brass collar where it passes the belly
box(E, (12, 9.5, 5.2), (12.6, 12.5, 6.4), 'brass'); box(E, (12, 7.6, 5.2), (12.6, 8.2, 6.4), 'brass')   # level marks on the glass
# -- the Attuner --------------------------------------------------------------------------------------------------------------
A = 'attuner'
box(A, (1, 0, 1), (15, 2, 15), 'stone')
box(A, (2, 2, 2), (14, 4.5, 14), 'iron')
box(A, (2.5, 4.5, 2.5), (13.5, 5.5, 13.5), 'brass')                             # brass ring
box(A, (3, 5.5, 3), (13, 11.5, 13), 'glass')                                    # the dome's wall
box(A, (4.5, 11.5, 4.5), (11.5, 13.5, 11.5), 'glass')                           # its shoulder
for x, z in ((2.5, 2.5), (12.5, 2.5), (2.5, 12.5), (12.5, 12.5)): box(A, (x, 5.5, z), (x + 1, 12, z + 1), 'brass')   # brass ribs
for lo, hi in (((3, 11.5, 3), (13, 12, 4)), ((3, 11.5, 12), (13, 12, 13)), ((3, 11.5, 4), (4, 12, 12)), ((12, 11.5, 4), (13, 12, 12))):
    box(A, lo, hi, 'brass')                                                     # a brass frame round the dome's top edge
box(A, (6.5, 5.5, 6.5), (9.5, 10.5, 9.5), 'crystal', glow=True)                 # the crystal it sings round
box(A, (7, 10.5, 7), (9, 12, 9), 'crystal', glow=True)
box(A, (4.5, 5.5, 7.5), (6, 8.5, 9), 'crystal', glow=True, rot={"origin": [6, 5.5, 8.25], "axis": "z", "angle": 22.5})
box(A, (10, 5.5, 7), (11.5, 9, 8.5), 'crystal', glow=True, rot={"origin": [10, 5.5, 7.75], "axis": "z", "angle": -22.5})
box(A, (6, 13.5, 6), (10, 14.5, 10), 'brass'); box(A, (6.75, 14.5, 6.75), (9.25, 16, 9.25), 'brass')   # the funnel
box(A, (7.25, 15.5, 7.25), (8.75, 16.02, 8.75), 'under')                                                  # its mouth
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
        if mat in ('grate', 'grate_cold') and f != 'north': mat = 'iron'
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
