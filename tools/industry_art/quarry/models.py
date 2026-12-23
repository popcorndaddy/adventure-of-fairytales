"""Chapter 14's Arcane Quarry, painted face by face by the Rune Core's painter (core/models.py) on quarry.png, in the rune side's
colours: deep green-black engraved stone, brass, Runesteel, violet light. Our own shapes. Studied first: Create's Mechanical Drill
and deployer (how a working head reads), BuildCraft's quarry frame and Mekanism's Digital Miner (what a quarry block says at a
glance), our Rune Core pylon (so the Quarry belongs to the same family).
  arcane_quarry      the block: a stepped plinth, a carved glyph drum bound by four Runesteel posts, a brass-rimmed cap, and four
                     Runesteel claws curling up and in to hold the lens
  arcane_quarry_lit  the same, its glyphs lit while it works
  quarry_lens        the lens crystal, pointing down; the renderer floats and turns it, and the light falls from its tip
  quarry_pick        a glowing pick: a Runesteel head with lit violet edges on a handle of violet light; idle, the picks circle
                     the lens slowly; at work they fly (drawn by the renderer)
    python3 models.py <assets/aof_industry>"""
import json, math, os, sys, importlib.util
H = os.path.dirname(os.path.abspath(__file__))
sp = importlib.util.spec_from_file_location('coremodels', H + '/../core/models.py'); CM = importlib.util.module_from_spec(sp); sp.loader.exec_module(CM)

class Painter(CM.Painter):
    def m_spirit(self, r, i, j, W, H, key):
        """Violet light: a bright core down the middle, softer at the edges, a slow ripple along it."""
        n = W if r['face'] in ('up', 'down') else W
        if W >= 3 and (i == 0 or i == W - 1): return 'v2'
        return 'v4' if (j + (key[1] if isinstance(key, tuple) else 0)) % 4 == 0 else 'v3'
    def m_edge(self, r, i, j, W, H, key):
        """A cutting edge: Runesteel lit violet along its length."""
        return 'v4' if (i + j) % 3 == 0 else 'v3'
P = Painter(CM.PAL)
PARTS = {}
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
T = {"a": "aof_industry:block/quarry", "particle": "aof_industry:block/quarry"}
def box(part, lo, hi, mat, rot=None, glow=False, faces=None):
    PARTS.setdefault(part, []).append(dict(lo=list(lo), hi=list(hi), mat=mat, rot=rot, glow=glow, faces=faces or {}))

def quarry(q, lit):
    carved = 'carved_lit' if lit else 'carved'
    box(q, (0, 0, 0), (16, 2.5, 16), 'rstone')                                        # plinth
    box(q, (1, 2.5, 1), (15, 3.5, 15), 'brass')                                       # its brass step
    box(q, (2.5, 3.5, 2.5), (13.5, 10, 13.5), carved, glow=lit, faces={'up': 'rstone', 'down': 'rstone'})   # the glyph drum
    for x, z in ((1, 1), (13, 1), (1, 13), (13, 13)):
        box(q, (x, 3.5, z), (x + 2, 11, z + 2), 'rsteel')                             # Runesteel posts binding it
        box(q, (x - .25, 6.25, z - .25), (x + 2.25, 7.25, z + 2.25), 'brass')         # a brass band on each
    box(q, (1.5, 10, 1.5), (14.5, 12, 14.5), 'rstone')                                # cap
    box(q, (2.5, 12, 2.5), (13.5, 13, 13.5), 'brass')                                 # brass rim
    box(q, (5.5, 13, 5.5), (10.5, 14.5, 10.5), 'rsteel')                             # the socket the light rises from
    box(q, (6.5, 14.5, 6.5), (9.5, 15, 9.5), carved, glow=lit, faces={'north': 'rsteel', 'south': 'rsteel', 'east': 'rsteel', 'west': 'rsteel'})
    # four Runesteel ribs rising from the middle of each side, leaning in toward the lens, brass-tipped
    for axis, ang, lo, hi, tlo, thi in (('x', 22.5, (7, 12.5, 2), (9, 21, 3.5), (6.75, 21, 1.75), (9.25, 22.5, 3.75)),
                                        ('x', -22.5, (7, 12.5, 12.5), (9, 21, 14), (6.75, 21, 12.25), (9.25, 22.5, 14.25)),
                                        ('z', -22.5, (2, 12.5, 7), (3.5, 21, 9), (1.75, 21, 6.75), (3.75, 22.5, 9.25)),
                                        ('z', 22.5, (12.5, 12.5, 7), (14, 21, 9), (12.25, 21, 6.75), (14.25, 22.5, 9.25))):
        o = [(lo[0] + hi[0]) / 2, 12.5, (lo[2] + hi[2]) / 2]
        box(q, lo, hi, 'rsteel', rot={"origin": o, "axis": axis, "angle": ang})
        box(q, (lo[0] + .5, 16, lo[2] - .25), (hi[0] - .5, 17, hi[2] + .25), 'brass', rot={"origin": o, "axis": axis, "angle": ang}) if axis == 'x' else \
            box(q, (lo[0] - .25, 16, lo[2] + .5), (hi[0] + .25, 17, hi[2] - .5), 'brass', rot={"origin": o, "axis": axis, "angle": ang})
        box(q, tlo, thi, 'brass', rot={"origin": o, "axis": axis, "angle": ang})
quarry('arcane_quarry', False); quarry('arcane_quarry_lit', True)
# the lens: the Core's crystal shape, upside down (point at the bottom), smaller
for (w, y0, y1) in ((2.0, -9, -6.5), (4.0, -6.5, -3.5), (5.6, -3.5, 1.5), (4.0, 1.5, 4.0), (2.4, 4.0, 5.5)):
    s = .62
    box('quarry_lens', (8 - w * s / 2, 8 + y0 * s, 8 - w * s / 2), (8 + w * s / 2, 8 + y1 * s, 8 + w * s / 2), 'crys', glow=True, rot={"origin": [8, 8, 8], "axis": "y", "angle": 45})
# the small glyph ring that turns round the lens (the Core's ring, smaller), asleep and lit
CM.ring('quarry_ring', 7, False, 1.4, 1.0); CM.ring('quarry_ring_lit', 7, True, 1.4, 1.0)
PARTS['quarry_ring'] = CM.PARTS['quarry_ring']; PARTS['quarry_ring_lit'] = CM.PARTS['quarry_ring_lit']
# a glowing pick, in the x-y plane, centred on 8,8,8 (head up): a handle of violet light bound in brass at the grip, a Runesteel head
# that sweeps down to two points, its cutting edges lit violet
box('quarry_pick', (7.5, 1, 7.5), (8.5, 10.5, 8.5), 'spirit', glow=True)                 # handle
box('quarry_pick', (7.25, 1, 7.25), (8.75, 3, 8.75), 'brass')                              # grip
box('quarry_pick', (7.25, 10, 7.25), (8.75, 11, 8.75), 'brass')                            # collar under the head
for sx in (-1, 1):                                                                           # the head, stepping down to each point
    for (a, b, y0, y1, m) in ((0, 2, 11, 13.5, 'rsteel'), (2, 4, 10.5, 13, 'rsteel'), (4, 5.5, 9.5, 12, 'rsteel'), (5.5, 6.5, 8, 10.5, 'edge')):
        lo, hi = (8 + sx * a, 8 + sx * b) if sx > 0 else (8 - b, 8 - a)
        box('quarry_pick', (lo, y0, 7.5), (hi, y1, 8.5), m, glow=m == 'edge', faces={} if m == 'edge' else {'down': 'edge'})
box('quarry_pick', (1, 7, 7.75), (1.5, 8, 8.25), 'spirit', glow=True); box('quarry_pick', (14.5, 7, 7.75), (15, 8, 8.25), 'spirit', glow=True)

def element(part, i, e):
    out = {"from": [round(v, 3) for v in e['lo']], "to": [round(v, 3) for v in e['hi']], "faces": {}}
    for f in FACES:
        P.face((part, i, f), e['faces'].get(f, e['mat']), f, e['lo'], e['hi'])
        out["faces"][f] = {"texture": "#a", "uv": P.uv((part, i, f)) if hasattr(P, 'pos') else None}
    if e['rot']: out["rotation"] = e['rot']
    if e['glow']: out["forge_data"] = {"block_light": 15, "sky_light": 15}
    return out

if __name__ == "__main__":
    A = sys.argv[1]; MB = A + '/models/block'; os.makedirs(MB, exist_ok=True); os.makedirs(A + '/textures/block', exist_ok=True)
    for part, els in PARTS.items():
        for i, e in enumerate(els): element(part, i, e)
    P.pack(); P.image().save(A + '/textures/block/quarry.png')
    for part, els in PARTS.items():
        json.dump({"parent": "minecraft:block/block", "textures": T, "render_type": "minecraft:cutout",
                   "elements": [element(part, i, e) for i, e in enumerate(els)]}, open(f"{MB}/{part}.json", "w"))
    print("atlas", P.size, {k: len(v) for k, v in PARTS.items()})
