"""Chapter 14's Arcane Quarry, redrawn to the owner's notes (23 Dec: "it should be multiple blocks, one on each corner that work
together"; "use a real pickaxe"): four Quarry Corners, one at each corner of the square to mine. Painted face by face by the Rune
Core's painter (core/models.py) on quarry.png, in the rune side's colours. Our own shapes. Studied first: BuildCraft's landmarks
(corner markers that join into a frame), vanilla's end rod and lightning rod (a clean single post), our Core Pylon (the family look,
but the Corner is a plainer obelisk so it never reads as cluttered).
  quarry_corner      a dressed-stone obelisk: a base slab with a brass step, a carved glyph shaft that narrows twice, a stepped cap
                     and a Runesteel point
  quarry_corner_lit  the same, its glyphs lit while it works
  quarry_shard       the small crystal that floats over each point; light runs from shard to shard round the square, and from all
                     four to a point over the middle, then down the shaft
The floating picks are the real pickaxe the player gives the Quarry, drawn by the renderer with a soft glow.
    python3 models.py <assets/aof_industry>"""
import json, math, os, sys, importlib.util
H = os.path.dirname(os.path.abspath(__file__))
sp = importlib.util.spec_from_file_location('coremodels', H + '/../core/models.py'); CM = importlib.util.module_from_spec(sp); sp.loader.exec_module(CM)

P = CM.Painter(CM.PAL)
PARTS = {}
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
T = {"a": "aof_industry:block/quarry", "particle": "aof_industry:block/quarry"}
def box(part, lo, hi, mat, rot=None, glow=False, faces=None):
    PARTS.setdefault(part, []).append(dict(lo=list(lo), hi=list(hi), mat=mat, rot=rot, glow=glow, faces=faces or {}))

def corner(c, lit):
    carved = 'carved_lit' if lit else 'carved'
    box(c, (1, 0, 1), (15, 2, 15), 'rstone')                                          # base slab
    box(c, (2, 2, 2), (14, 3, 14), 'brass')                                           # brass step
    box(c, (3.5, 3, 3.5), (12.5, 8, 12.5), carved, glow=lit, faces={'up': 'rstone', 'down': 'rstone'})   # the shaft, lower
    box(c, (3, 7.5, 3), (13, 8.5, 13), 'rsteel')                                      # a Runesteel band where it narrows
    box(c, (4.5, 8.5, 4.5), (11.5, 13, 11.5), carved, glow=lit, faces={'up': 'rstone', 'down': 'rstone'})  # the shaft, upper
    box(c, (4, 13, 4), (12, 14, 12), 'rstone')                                        # stepped cap
    box(c, (5, 14, 5), (11, 15, 11), 'brass')
    box(c, (6.5, 15, 6.5), (9.5, 16.5, 9.5), 'rsteel')                                # the point
    box(c, (7.25, 16.5, 7.25), (8.75, 17.5, 8.75), 'rsteel')
corner('quarry_corner', False); corner('quarry_corner_lit', True)
for (w, y0, y1) in ((1.2, -6, -4), (2.6, -4, -1.5), (3.6, -1.5, 2), (2.6, 2, 4.5), (1.2, 4.5, 6.5)):
    box('quarry_shard', (8 - w / 2, 8 + y0 * .7, 8 - w / 2), (8 + w / 2, 8 + y1 * .7, 8 + w / 2), 'crys', glow=True, rot={"origin": [8, 8, 8], "axis": "y", "angle": 45})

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
