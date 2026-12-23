"""Chapter 14's Arcane Quarry, redrawn to the owner's notes (23 Dec: "it should be multiple blocks, one on each corner that work
together"; "use a real pickaxe"): four Quarry Corners, one at each corner of the square to mine, and a Quarry Controller (a block with a simple screen) placed against any Corner. Painted face by face by the Rune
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
    """A quarry rig, not an altar, with clean edges (owner, 23 Dec: "headed in the right direction though, they just look a little
    rough around the edges"): a bevelled stone footing with a brass trim, a slim truss post of four Runesteel rods held by two brass
    collars, a carved head whose glyph lights while it digs, and two slim brass cheeks holding the pulley wheel (quarry_wheel,
    turned by the renderer)."""
    carved = 'carved_lit' if lit else 'carved'
    box(c, (2, 0, 2), (14, 2, 14), 'rstone')                                          # footing
    box(c, (3, 2, 3), (13, 2.5, 13), 'brass')                                         # its trim
    box(c, (4, 2.5, 4), (12, 3.5, 12), 'rstone')
    for x, z in ((4.5, 4.5), (10.5, 4.5), (4.5, 10.5), (10.5, 10.5)): box(c, (x, 3.5, z), (x + 1, 16, z + 1), 'rsteel')   # truss rods
    for y in (7.5, 12):                                                               # brass collars
        box(c, (4, y, 4), (12, y + .75, 5), 'brass'); box(c, (4, y, 11), (12, y + .75, 12), 'brass')
        box(c, (4, y, 5), (5, y + .75, 11), 'brass'); box(c, (11, y, 5), (12, y + .75, 11), 'brass')
    box(c, (4, 16, 4), (12, 20, 12), carved, glow=lit, faces={'up': 'rstone', 'down': 'rstone'})   # the head, glyph on each side
    box(c, (3.5, 19.5, 3.5), (12.5, 20.5, 12.5), 'rsteel')                            # its cap
    box(c, (5.5, 20.5, 7.5), (6.5, 26, 8.5), 'brass'); box(c, (9.5, 20.5, 7.5), (10.5, 26, 8.5), 'brass')   # cheeks
    box(c, (6.5, 23, 7.75), (9.5, 23.5, 8.25), 'rsteel')                              # axle
corner('quarry_corner', False); corner('quarry_corner_lit', True)

def controller(c, lit):
    """The Quarry Controller (owner, 23 Dec: "there needs to be a separate quarry controller block that has an actual UI that you can
    right click"): placed against any Corner. A plain workshop block in the Corners' family so it reads at a glance: a stone plinth with
    a brass trim, a stone body held by four Runesteel corner posts, a Runesteel front plate with the glyph (lit while the Quarry digs)
    set in a brass frame, and a top slab with a small Runesteel survey plate the Quarry's crystal hovers over (drawn by the renderer)."""
    carved = 'carved_lit' if lit else 'carved'
    box(c, (0, 0, 0), (16, 3, 16), 'rstone'); box(c, (1, 3, 1), (15, 3.5, 15), 'brass')
    box(c, (1.5, 3.5, 1.5), (14.5, 12.5, 14.5), 'rstone')
    for x, z in ((1, 1), (13, 1), (1, 13), (13, 13)): box(c, (x, 3.5, z), (x + 2, 12.5, z + 2), 'rsteel')
    box(c, (0, 12.5, 0), (16, 15, 16), 'rstone')
    for lo, hi in (((1, 15, 1), (15, 15.5, 2)), ((1, 15, 14), (15, 15.5, 15)), ((1, 15, 2), (2, 15.5, 14)), ((14, 15, 2), (15, 15.5, 14))):
        box(c, lo, hi, 'brass')                                                       # a brass rim round the top
    box(c, (4, 15, 4), (12, 16, 12), 'rsteel')
    box(c, (4, 4.5, 1), (12, 11.5, 1.5), 'brass')                                     # front frame
    box(c, (5, 5.5, .6), (11, 10.5, 1), carved, glow=lit)                             # the glyph plate, facing north
controller('quarry_controller', False); controller('quarry_controller_lit', True)
# the pulley wheel, upright, in the y-z plane, centred on 8,8,8 (the renderer puts its centre on the axle and turns it): a rim of
# glyph stones and Runesteel links, four spokes, and the crystal hub
CM.ring('quarry_wheel_rim', 2.6, False, 1.0, 1.0); CM.ring('quarry_wheel_rim_lit', 2.6, True, 1.0, 1.0)
for part, src in (('quarry_wheel', 'quarry_wheel_rim'), ('quarry_wheel_lit', 'quarry_wheel_rim_lit')):
    PARTS[part] = [dict(e) for e in CM.PARTS[src]]
    box(part, (7.6, 7.6, 5.8), (8.4, 8.4, 10.2), 'brass'); box(part, (5.8, 7.6, 7.6), (10.2, 8.4, 8.4), 'brass')   # spokes (laid flat; the renderer stands it up)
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
