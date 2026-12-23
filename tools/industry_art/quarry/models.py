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
    """A quarry rig, not an altar (owner, 23 Dec): a dressed-stone footing with a bolted Runesteel plate, an open truss post of four
    Runesteel rods held by brass rings and a brace up each face, a Runesteel head, and two brass cheeks holding the pulley wheel
    (quarry_wheel, turned by the renderer while it digs). Glyph plates on the footing light while it works."""
    box(c, (1, 0, 1), (15, 2.5, 15), 'rstone')                                        # footing
    box(c, (2.5, .5, .8), (13.5, 2, 1), 'carved_lit' if lit else 'carved', glow=lit)   # glyph plates let into the footing's sides
    box(c, (2.5, .5, 15), (13.5, 2, 15.2), 'carved_lit' if lit else 'carved', glow=lit)
    box(c, (.8, .5, 2.5), (1, 2, 13.5), 'carved_lit' if lit else 'carved', glow=lit)
    box(c, (15, .5, 2.5), (15.2, 2, 13.5), 'carved_lit' if lit else 'carved', glow=lit)
    box(c, (3, 2.5, 3), (13, 3.5, 13), 'rsteel')                                      # bolted plate
    for x, z in ((4, 4), (10.5, 4), (4, 10.5), (10.5, 10.5)): box(c, (x, 3.5, z), (x + 1.5, 18, z + 1.5), 'rsteel')   # truss rods
    for y in (8, 13):                                                                 # brass rings round the rods
        box(c, (3.5, y, 3.5), (12.5, y + 1, 4.5), 'brass'); box(c, (3.5, y, 11.5), (12.5, y + 1, 12.5), 'brass')
        box(c, (3.5, y, 4.5), (4.5, y + 1, 11.5), 'brass'); box(c, (11.5, y, 4.5), (12.5, y + 1, 11.5), 'brass')
    for axis, lo, hi, o in (('z', (4.5, 10.2, 4.1), (11.5, 10.8, 4.6), (8, 10.5, 4.35)), ('z', (4.5, 10.2, 11.4), (11.5, 10.8, 11.9), (8, 10.5, 11.65)),
                            ('x', (4.1, 10.2, 4.5), (4.6, 10.8, 11.5), (4.35, 10.5, 8)), ('x', (11.4, 10.2, 4.5), (11.9, 10.8, 11.5), (11.65, 10.5, 8))):
        box(c, lo, hi, 'brass', rot={"origin": list(o), "axis": axis, "angle": 45 if axis == 'z' else -45})          # a brace across each face
    box(c, (3.5, 18, 3.5), (12.5, 20, 12.5), 'rsteel')                                # head
    box(c, (5, 20, 7.25), (6, 27, 8.75), 'brass'); box(c, (10, 20, 7.25), (11, 27, 8.75), 'brass')                    # cheeks for the wheel
    box(c, (6, 24, 7.5), (10, 25, 8.5), 'rsteel')                              # axle
corner('quarry_corner', False); corner('quarry_corner_lit', True)
# the pulley wheel, upright, in the y-z plane, centred on 8,8,8 (the renderer puts its centre on the axle and turns it): a rim of
# glyph stones and Runesteel links, four spokes, and the crystal hub
CM.ring('quarry_wheel_rim', 3.6, False, 1.2, 1.0); CM.ring('quarry_wheel_rim_lit', 3.6, True, 1.2, 1.0)
for part, src in (('quarry_wheel', 'quarry_wheel_rim'), ('quarry_wheel_lit', 'quarry_wheel_rim_lit')):
    PARTS[part] = [dict(e) for e in CM.PARTS[src]]
    box(part, (7.5, 7.5, 4.8), (8.5, 8.5, 11.2), 'brass'); box(part, (4.8, 7.5, 7.5), (11.2, 8.5, 8.5), 'brass')   # spokes (laid flat; the renderer stands it up)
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
