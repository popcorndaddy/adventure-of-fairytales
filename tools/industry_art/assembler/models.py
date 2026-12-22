"""Baked block models for the Assembler's still parts (approved 20 Dec 20:28: the 3-long design in the magic palette).
The structure is 48 x 32 x 16 pixels (3 long, 2 tall, 1 deep) with its front (the chamber's glass) to the north. Everything that
doesn't move goes in two models on the middle column (bottom and top), whose -16..32 range covers the whole structure; the four
outer part blocks draw nothing. Cylinders use 16 staves so every stave turns in Minecraft's 22.5-degree steps. Runes, the floor
rune and the boiler's sight-glass are lit full bright (Forge's per-element light).
python3 models.py <models/block folder>"""
import json, math, os, sys, importlib.util
H = os.path.dirname(os.path.abspath(__file__))
sp = importlib.util.spec_from_file_location('md', H + '/../assembler_medieval/textures.py'); MD = importlib.util.module_from_spec(sp); sp.loader.exec_module(MD)
sys.path.insert(0, H + '/../assembler_medieval'); import body
P = body.Painter(MD.PAL)
BODY = {'stone': 'stone', 'wood': 'wood', 'iron': 'iron', 'copper': 'drum'}   # painted per face on assembler_body.png (22 Dec detail pass)
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
ELS = []          # (from, to, region or 'glass', glow, rotation)

def box(lo, hi, reg, glow=False, faces=None, rot=None):
    ELS.append((list(lo), list(hi), reg, glow, faces or {}, rot))

def cylinder(c, r, y0, y1, reg, th=1.0, seg=16, glow=False):
    """Staves round (c[0], c[1]); each stave a box turned about the cylinder's axis in 22.5-degree steps."""
    w = 2 * math.pi * r / seg * 1.06
    for k in range(seg):
        a = 360 * k / seg; q, rest = divmod(a, 90)
        if rest > 45: q += 1; rest -= 90
        # the stave pointing out along +x, then turned by q quarter turns (exactly, by swapping axes), then by `rest`
        x0, x1, z0, z1 = c[0] + r - th, c[0] + r, c[1] - w / 2, c[1] + w / 2
        for _ in range(int(q) % 4):                               # quarter turn about the axis: (dx, dz) -> (dz, -dx)
            pts = [(x0 - c[0], z0 - c[1]), (x1 - c[0], z1 - c[1])]
            pts = [(dz, -dx) for dx, dz in pts]
            x0, x1 = sorted((c[0] + pts[0][0], c[0] + pts[1][0])); z0, z1 = sorted((c[1] + pts[0][1], c[1] + pts[1][1]))
        n = len(ELS); box((x0, y0, z0), (x1, y1, z1), reg, glow)
        if abs(rest) > 1e-6: ELS[n] = ELS[n][:5] + ({"origin": [c[0], (y0 + y1) / 2, c[1]], "axis": "y", "angle": rest},)
        # the texture runs round it a slice per stave (the drum and hoops: one wrapped picture, see body.py)
        ELS[n][4]['slice'] = k % 4; ELS[n][4]['stave'] = (k, y0, y1)

# the stone foot and the wooden bench top
box((0, 0, 0), (48, 2, 16), 'stone'); box((0.5, 2, 0.5), (47.5, 3, 15.5), 'stone'); box((1, 3, 1), (47, 4, 15), 'wood')   # a stepped plinth (22 Dec)
# the boiler: stone seat, copper drum, iron bands, stone cap, two iron stacks, the steam pipe, the green sight-glass
box((1, 4, 1), (15, 6, 15), 'stone')
cylinder((8, 8), 6, 6, 16.5, 'copper'); cylinder((8, 8), 6, 16.5, 27, 'copper')
for y in (9, 16, 23): cylinder((8, 8), 6.4, y, y + 1.2, 'iron', th=.6)
box((3, 27, 3), (13, 29, 13), 'stone')
for x in (5, 11): box((x - 1.2, 29, 9.8), (x + 1.2, 38, 12.2), 'iron'); box((x - 1.6, 38, 9.4), (x + 1.6, 39, 12.6), 'iron')
box((14, 18, 6.5), (17, 21, 9.5), 'copper')
box((7.2, 8, 1.2), (8.8, 24, 2.4), 'flask', glow=True); box((6.8, 7.4, 1), (9.2, 8, 2.6), 'brass'); box((6.8, 24, 1), (9.2, 24.6, 2.6), 'brass')   # slimmer (22 Dec)
# the chamber: stone walls and back, a rune strip on each outer wall, the brass seat and floor rune, the crystal's stem, the glass
box((16, 4, 1), (17, 28, 15), 'stone'); box((31, 4, 1), (32, 28, 15), 'stone'); box((17, 4, 14), (31, 28, 15.5), 'stone')
box((15.8, 9, 6), (16, 23, 10), 'rune', glow=True); box((32, 9, 6), (32.2, 23, 10), 'rune', glow=True)
box((20, 4, 4), (28, 5.5, 12), 'iron')           # (black iron since 22 Dec, was bright brass) the glowing rune plate on top is drawn by the renderer (it brightens with a craft)
box((23.6, 6, 7.6), (24.4, 11, 8.4), 'iron')
box((17, 4, 0.5), (31, 28, 1.3), 'glass')
for x in (15.8, 31): box((x, 4, 0.4), (x + 1.2, 27, 1), 'iron')       # riveted iron straps up the chamber's front corners (22 Dec)
box((15.4, 27, 0.4), (32.6, 28, 15.6), 'stone')                          # a stone course under the roof (22 Dec)
# the dome end: stone seat and stand, glass dome, stone lid with an iron knob, the iron post holding the beam's end
box((33, 4, 1), (47, 9.5, 15), 'stone'); box((32.8, 9.5, 0.8), (47.2, 10, 15.2), 'iron'); box((36, 10, 4), (44, 11, 12), 'stone')   # iron edging on the seat (22 Dec)
cylinder((40, 8), 3.8, 11, 19, 'glass', th=.3)
box((36, 19, 4), (44, 20.5, 12), 'stone'); box((39, 20.5, 7), (41, 22.5, 9), 'iron')
box((44, 10, 6), (47, 30, 10), 'iron'); box((43.5, 28, 5.5), (47.5, 30, 10.5), 'iron')
# the valve on the back of the dome end: a stub and a wheel (12.5-degree-free: 8 spokes of the rim turned in 22.5 steps about z)
box((40, 6, 16), (41, 7, 17), 'iron')
for k in range(8):
    n = len(ELS); box((40.5 - 0.85, 7 + 2.0, 16.8), (40.5 + 0.85, 7 + 2.6, 17.6), 'brass')
    if k: ELS[n] = ELS[n][:5] + ({"origin": [40.5, 7, 17.2], "axis": "z", "angle": 0},)
    ELS[n][4]['spin'] = k
# the chamber's wooden roof and the long beam
box((15, 28, 1), (33, 29, 15), 'wood'); box((14, 30, 5), (48, 33, 11), 'wood')

def spin_z(lo, hi, k, c=(40.5, 7)):
    q, rest = divmod(45 * k, 90)
    for _ in range(int(q) % 4):
        pts = [(lo[0] - c[0], lo[1] - c[1]), (hi[0] - c[0], hi[1] - c[1])]; pts = [(-dy, dx) for dx, dy in pts]
        xs = sorted((c[0] + pts[0][0], c[0] + pts[1][0])); ys = sorted((c[1] + pts[0][1], c[1] + pts[1][1]))
        lo, hi = [xs[0], ys[0], lo[2]], [xs[1], ys[1], hi[2]]
    return lo, hi, rest

def face_uv(reg, f, lo, hi, sl):
    if reg == 'glass': return [0, 0, 16, 16] if sl is None else [0, 2, 3, 14]   # a pane shows its frame; each dome stave an iron rib and clear glass
    u = list(MD.uv(reg))
    if sl is not None: w = (u[2] - u[0]) / 4; u = [u[0] + w * sl, u[1], u[0] + w * (sl + 1), u[3]]
    return [round(v, 3) for v in u]

def hidden(idx, f, lo, hi):
    """A face lying wholly against another (unturned) box never shows, so it gets the shared underside patch."""
    ax = {'east': 0, 'west': 0, 'up': 1, 'down': 1, 'south': 2, 'north': 2}[f]; out = 1 if f in ('east', 'up', 'south') else -1
    plane = hi[ax] if out > 0 else lo[ax]; others = [i for i in range(3) if i != ax]
    for j, (lo2, hi2, reg2, glow2, faces2, rot2) in enumerate(ELS):
        if j == idx or rot2 or 'stave' in faces2 or reg2 == 'glass': continue
        inside = lo2[ax] <= plane + 1e-6 and plane - 1e-6 <= hi2[ax] and (hi2[ax] > plane + 1e-6 if out > 0 else lo2[ax] < plane - 1e-6)
        if inside and all(lo2[i] <= lo[i] + 1e-6 and hi[i] <= hi2[i] + 1e-6 for i in others): return True
    return False

def body_uv(idx, reg, f, lo, hi, stave):
    """The face's patch on assembler_body.png (requested on the first pass, read back on the second)."""
    if stave is not None:
        k, y0, y1 = stave; W = 16 * 2.5
        if reg == 'copper':
            P.shared('drum', 'drum', W, 21); return P.uv('drum', (k * 2.5, 27 - y1, (k + 1) * 2.5, 27 - y0)) if hasattr(P, 'pos') else None
        P.shared('band', 'band', W, 2); return P.uv('band', (k * 2.5, 0, (k + 1) * 2.5, y1 - y0)) if hasattr(P, 'pos') else None
    if (f == 'down' and lo[1] == 0) or hidden(idx, f, lo, hi):
        P.shared('under', 'under', 4, 4); return P.uv('under') if hasattr(P, 'pos') else None
    key = (idx, f); P.face(key, BODY[reg] if reg != 'copper' else 'iron', f, lo, hi)
    return P.uv(key) if hasattr(P, 'pos') else None

def element(lo, hi, reg, glow, faces, rot, shift, idx=None):
    sl = faces.pop('slice', None); k = faces.pop('spin', None); stave = faces.pop('stave', None)
    if stave is not None and reg == 'iron': reg = 'band'
    lo0, hi0 = list(lo), list(hi)
    if k is not None:
        lo, hi, rest = spin_z(list(lo), list(hi), k)
        rot = {"origin": [40.5, 7, 17.2], "axis": "z", "angle": rest} if rest else None
    e = {"from": [round(lo[i] - shift[i], 3) for i in range(3)], "to": [round(hi[i] - shift[i], 3) for i in range(3)], "faces": {}}
    for f in FACES:
        r = faces.get(f, reg)
        if r in BODY or r == 'band':
            e["faces"][f] = {"texture": "#b", "uv": body_uv(idx, 'iron' if r == 'band' else r, f, lo0, hi0, stave)}
        else:
            e["faces"][f] = {"texture": "#g" if r == 'glass' else "#a", "uv": face_uv(r, f, lo, hi, sl)}
    if rot: e["rotation"] = {"origin": [round(rot["origin"][i] - shift[i], 3) for i in range(3)], "axis": rot.get("axis", "y"), "angle": rot["angle"]}
    if glow: e["forge_data"] = {"block_light": 15, "sky_light": 15}
    assert shift == (0, 0, 0) or all(-16 <= v <= 32 for v in e["from"] + e["to"]), (reg, e["from"], e["to"])
    return e

if __name__ == "__main__":
    out = sys.argv[1]
    T = {"a": "aof_industry:block/assembler_medieval", "b": "aof_industry:block/assembler_body", "g": "aof_industry:block/assembler_glass",
         "particle": "aof_industry:block/assembler_body"}
    for i, (lo, hi, reg, glow, faces, rot) in enumerate(ELS): element(lo, hi, reg, glow, dict(faces), rot, (0, 0, 0), i)   # ask for every patch
    P.pack(); P.image().save(f"{out}/../../textures/block/assembler_body.png")
    bottom, top = [], []
    for i, (lo, hi, reg, glow, faces, rot) in enumerate(ELS):
        cy = (lo[1] + hi[1]) / 2
        (bottom if cy < 16 else top).append(element(lo, hi, reg, glow, dict(faces), rot, (16, 0, 0) if cy < 16 else (16, 16, 0), i))
    for name, els in (("assembler_bottom", bottom), ("assembler_top", top)):
        json.dump({"parent": "minecraft:block/block", "textures": T, "elements": els, "render_type": "minecraft:cutout"}, open(f"{out}/{name}.json", "w"))
    json.dump({"textures": {"particle": "aof_industry:block/assembler_body"}}, open(f"{out}/assembler_part.json", "w"))
    # the item: the whole machine in one model (shifted so it fits Minecraft's -16..32 limit), shrunk for slots and hands
    whole = [element(lo, hi, reg, glow, dict(faces), rot, (16, 7, 0), i) for i, (lo, hi, reg, glow, faces, rot) in enumerate(ELS)]
    small = lambda k, rx=30, ry=225, ty=-1.2: {"rotation": [rx, ry, 0], "translation": [0, ty, 0], "scale": [k, k, k]}
    json.dump({"parent": "minecraft:block/block", "textures": T, "elements": whole, "display": {
        "gui": small(.27, 30, 225, -.7), "ground": small(.14, 0, 0, 1), "fixed": small(.33, 0, 180, -1),
        "thirdperson_righthand": small(.13, 75, 225, 1), "firstperson_righthand": small(.16, 0, 225, 1),
        "firstperson_lefthand": small(.16, 0, 45, 1), "head": small(.3, 0, 180, 4)}}, open(f"{out}/../item/assembler.json", "w"))
    print(len(bottom), "bottom elements,", len(top), "top elements")
