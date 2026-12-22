"""Block models for the Transfer Arm, redrawn 22 Dec in the workshop set (owner: the old arm "was really basic looking";
"everything should have that same effort"). Same parts, pivots and lengths as before, so the motion and the renderer's
joints are unchanged: each moving part's pivot is at (8, 8, 8) and arms reach along -z.
  foot      a dressed-stone plinth with an iron deck and brass corner bolts (the block itself)
  turret    a round black-iron turntable with a brass band, two iron shoulder cheeks, a pressure gauge on the back
  gear      a brass cog (eight teeth) on each side of the shoulder, turning with it
  upper     a dark oak beam with riveted iron bands and a round iron hub at the shoulder
  knuckle   the elbow: a round iron hub with brass bolt heads
  fore      an iron channel with a steel push-rod inside and a brass pipe clamped along the top
  housing   the wrist: an eight-sided iron bell, a brass rim and a violet glass eye at the front (lit)
  jaw       two curved iron talons on a brass hinge pin (the renderer draws one jaw each side)
  cylinder  the steam cylinder: iron with brass end bands; rod: polished steel
Every face is painted on transfer_arm.png at vanilla's pixel density by the shared workshop painter
(tools/industry_art/assembler_medieval/body.py).
python3 models.py <models/block folder> <models/item folder>"""
import json, math, os, sys, importlib.util
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../assembler_medieval')
sp = importlib.util.spec_from_file_location('wpal', H + '/../assembler_medieval/textures.py'); WP = importlib.util.module_from_spec(sp); sp.loader.exec_module(WP)
import body
U, FORE, HAND = 10.0, 9.0, 3.5
T = {"a": "aof_industry:block/transfer_arm", "particle": "aof_industry:block/transfer_arm"}
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
P = body.Painter(WP.PAL)
PARTS = {}

def box(part, lo, hi, mat, rot=None, glow=False, faces=None, slice_=None):
    PARTS.setdefault(part, []).append(dict(lo=list(lo), hi=list(hi), mat=mat, rot=rot, glow=glow, faces=faces or {}, slice=slice_))

def octagon(part, axis, lo, hi, mat, glow=False):
    """An eight-sided bar: the box and the same box turned 45 degrees about its own middle (axis 'x', 'y' or 'z')."""
    c = [(lo[i] + hi[i]) / 2 for i in range(3)]; a = 'xyz'.index(axis)
    box(part, lo, hi, mat, glow=glow)
    lo2, hi2 = list(lo), list(hi); lo2[a] += .02; hi2[a] -= .02                  # a hair thinner, so the flat ends never fight
    box(part, lo2, hi2, mat, rot={"origin": c, "axis": axis, "angle": 45}, glow=glow)

def drum(part, c, r, y0, y1, mat, seg=16, th=0.75):
    """A round drum about y: 16 staves, each turned in Minecraft's 22.5-degree steps (quarter turns done by swapping axes)."""
    w = 2 * math.pi * r / seg * 1.06
    for k in range(seg):
        a = 360 * k / seg; q, rest = divmod(a, 90)
        if rest > 45: q += 1; rest -= 90
        x0, x1, z0, z1 = c[0] + r - th, c[0] + r, c[1] - w / 2, c[1] + w / 2
        for _ in range(int(q) % 4):
            pts = [(dz, -dx) for dx, dz in ((x0 - c[0], z0 - c[1]), (x1 - c[0], z1 - c[1]))]
            x0, x1 = sorted((c[0] + pts[0][0], c[0] + pts[1][0])); z0, z1 = sorted((c[1] + pts[0][1], c[1] + pts[1][1]))
        box(part, (x0, y0, z0), (x1, y1, z1), mat, rot={"origin": [c[0], (y0 + y1) / 2, c[1]], "axis": "y", "angle": rest} if rest else None,
            slice_=(k, w, seg))

# -- the foot (the block itself) --------------------------------------------------------------------------------------------
box('', (1.5, 0, 1.5), (14.5, 1.25, 14.5), 'stone')
box('', (2.25, 1.25, 2.25), (13.75, 2, 13.75), 'iron')
for x in (2.5, 12.5):
    for z in (2.5, 12.5): box('', (x, 2, z), (x + 1, 2.5, z + 1), 'brass')
# -- the turret ---------------------------------------------------------------------------------------------------------------
drum('turret', (8, 8), 4, 2, 6, 'tdrum')
box('turret', (4.75, 2, 4.75), (11.25, 6, 11.25), 'under')                    # fills the drum
box('turret', (4.5, 6, 4.5), (11.5, 6.6, 11.5), 'iron')                         # its deck
for x0, x1 in ((3.5, 5), (11, 12.5)):                                          # the shoulder cheeks, with a stepped foot
    box('turret', (x0, 6.6, 5.5), (x1, 11.2, 10.5), 'iron')
    box('turret', (x0, 6, 4.75), (x1, 7.6, 11.25), 'iron')
    octagon('turret', 'x', (x0 - .01, 6.9, 6.9), (x1 + .01, 9.1, 9.1), 'iron')        # the axle boss
for b in (0, 1):                                                               # the pressure gauge, behind: a round dial
    box('turret', (6.2, 2.2, 11.7 + b * .02), (9.8, 5.8, 12.4 - b * .02), 'gauge', faces={'south': 'gauge'},
        rot={"origin": [8, 4, 12], "axis": "z", "angle": 45} if b else None)
box('turret', (7.6, 5.4, 11.6), (8.4, 6.2, 12.2), 'brass')                            # its pipe
# -- the shoulder cogs --------------------------------------------------------------------------------------------------------
octagon('gear', 'x', (7.7, 6.1, 6.1), (8.3, 9.9, 9.9), 'brass')
for k in range(4):                                                             # eight teeth: four square on, four turned 45
    lo, hi = [(7.75, 9.8, 7.4), (8.25, 10.7, 8.6)], None
    a = [(7.75, 9.8, 7.4, 8.25, 10.7, 8.6), (7.75, 5.3, 7.4, 8.25, 6.2, 8.6), (7.75, 7.4, 9.8, 8.25, 8.6, 10.7), (7.75, 7.4, 5.3, 8.25, 8.6, 6.2)][k]
    box('gear', a[:3], a[3:], 'brass')
    box('gear', (7.77,) + a[1:3], (8.23,) + a[4:], 'brass', rot={"origin": [8, 8, 8], "axis": "x", "angle": 45})
box('gear', (7.5, 7.4, 7.4), (8.5, 8.6, 8.6), 'iron')                           # the axle nut
# -- the upper arm ------------------------------------------------------------------------------------------------------------
box('upper', (6, 6.6, 8 - U + 0.5), (10, 9.4, 9), 'wood')                       # a dark oak beam, so the arm reads apart from the iron
for z in (-1, 3.5): box('upper', (5.7, 6.3, z), (10.3, 9.7, z + 1.2), 'iron')      # riveted iron bands
octagon('upper', 'x', (5.3, 6.2, 6.2), (10.7, 9.8, 9.8), 'iron')                    # the shoulder hub
# -- the elbow ----------------------------------------------------------------------------------------------------------------
octagon('knuckle', 'x', (5.2, 6.2, 6.2), (10.8, 9.8, 9.8), 'iron')
for x0 in (4.8, 10.8): box('knuckle', (x0, 7.2, 7.2), (x0 + .4, 8.8, 8.8), 'brass')
# -- the forearm --------------------------------------------------------------------------------------------------------------
box('fore', (6.5, 6.5, 8 - FORE), (9.5, 7.25, 8.5), 'iron')                     # an iron channel
for x0, x1 in ((6.5, 7.1), (8.9, 9.5)): box('fore', (x0, 7.25, 8 - FORE), (x1, 9.4, 8.5), 'iron')
box('fore', (7.4, 7.25, 0), (8.6, 8.2, 8), 'steel')                             # the push-rod inside it
box('fore', (7.5, 9.4, 0.2), (8.5, 10.3, 6.8), 'brass')                         # a brass pipe along the top
for z in (1, 5): box('fore', (7.2, 9.3, z), (8.8, 10.6, z + .8), 'iron')           # its clamps
# -- the wrist ----------------------------------------------------------------------------------------------------------------
box('housing', (6.6, 8.2, 6.6), (9.4, 9.4, 9.4), 'iron')                         # collar
octagon('housing', 'y', (6, 5, 6), (10, 8.2, 10), 'iron')                         # the bell
box('housing', (5.8, 4.5, 5.8), (10.2, 5, 10.2), 'brass')                        # its brass rim
box('housing', (7, 5.8, 5.55), (9, 7.6, 5.9), 'lens', glow=True)                  # the eye (front)
# -- a jaw: two curved talons on a hinge pin, pivot at the top --------------------------------------------------------------
box('jaw', (6.2, 7.3, 7.4), (9.8, 8.4, 8.6), 'brass')                            # hinge pin
for x0, x1 in ((6.3, 7.6), (8.4, 9.7)):
    box('jaw', (x0, 5.2, 7.5), (x1, 7.6, 8.5), 'iron')                            # the upper bone
    box('jaw', (x0, 3.4, 6.9), (x1, 5.4, 7.9), 'iron', rot={"origin": [8, 5.3, 8], "axis": "x", "angle": 22.5})   # curls inward
    box('jaw', (x0 + .2, 2.9, 6.3), (x1 - .2, 3.7, 7.1), 'steel', rot={"origin": [8, 5.3, 8], "axis": "x", "angle": 45})  # steel tip
# -- the steam cylinder and its rod (16 long along -z; the renderer stretches them) -----------------------------------------
box('cylinder', (7, 7, -8), (9, 9, 8), 'iron')
for z in (-8, 6.5): box('cylinder', (6.8, 6.8, z), (9.2, 9.2, z + 1.5), 'brass')
box('rod', (7.5, 7.5, -8), (8.5, 8.5, 8), 'steel')

def hidden(els, idx, f):
    e = els[idx]; lo, hi = e['lo'], e['hi']
    if e['rot']: return False
    ax = {'east': 0, 'west': 0, 'up': 1, 'down': 1, 'south': 2, 'north': 2}[f]; out = 1 if f in ('east', 'up', 'south') else -1
    plane = hi[ax] if out > 0 else lo[ax]; others = [i for i in range(3) if i != ax]
    for j, o in enumerate(els):
        if j == idx or o['rot'] or o['slice'] or o['mat'] in ('lens',): continue
        inside = o['lo'][ax] <= plane + 1e-6 <= o['hi'][ax] + 2e-6 and (o['hi'][ax] > plane + 1e-6 if out > 0 else o['lo'][ax] < plane - 1e-6)
        if inside and all(o['lo'][i] <= lo[i] + 1e-6 and hi[i] <= o['hi'][i] + 1e-6 for i in others): return True
    return False

def uv_for(part, i, e, f):
    if e['slice']:
        k, w, seg = e['slice']; P.shared((part, 'drum'), 'tdrum', w * seg, e['hi'][1] - e['lo'][1])
        return P.uv((part, 'drum'), (k * w, 0, (k + 1) * w, e['hi'][1] - e['lo'][1])) if hasattr(P, 'pos') else None
    if e['mat'] == 'under' or hidden(PARTS[part], i, f):
        P.shared('under', 'under', 4, 4); return P.uv('under') if hasattr(P, 'pos') else None
    mat = e['faces'].get(f, 'iron' if e['mat'] == 'gauge' else e['mat'])
    P.face((part, i, f), mat, f, e['lo'], e['hi']); return P.uv((part, i, f)) if hasattr(P, 'pos') else None

def element(part, i, e):
    out = {"from": [round(v, 3) for v in e['lo']], "to": [round(v, 3) for v in e['hi']], "faces": {}}
    for f in FACES: out["faces"][f] = {"texture": "#a", "uv": uv_for(part, i, e, f)}
    if e['rot']: out["rotation"] = e['rot']
    if e['glow']: out["forge_data"] = {"block_light": 15, "sky_light": 15}
    return out

def item_model():
    """The arm at rest in one model for the inventory: foot, turret, cogs, the upper arm standing up, the forearm reaching out,
    the wrist and its jaws. Pieces are moved (not turned) into place, apart from the upper arm, whose pieces are stood up."""
    els = [element('', i, e) for i, e in enumerate(PARTS[''])] + [element('turret', i, e) for i, e in enumerate(PARTS['turret'])]
    def moved(part, d, extra=None):
        for i, e in enumerate(PARTS[part]):
            m = element(part, i, e); m["from"] = [round(m["from"][k] + d[k], 3) for k in range(3)]; m["to"] = [round(m["to"][k] + d[k], 3) for k in range(3)]
            if "rotation" in m: m["rotation"] = dict(m["rotation"], origin=[m["rotation"]["origin"][k] + d[k] for k in range(3)])
            els.append(m)
    for side in (-4.75, 4.75): moved('gear', (side, 1, 0))
    for i, e in enumerate(PARTS['upper']):                                     # stood up: z (-2..9.5) becomes height
        if e['rot']: continue
        m = element('upper', i, e); lo, hi = m["from"], m["to"]
        m["from"] = [lo[0], 9 + (8 - hi[2]), lo[1]]; m["to"] = [hi[0], 9 + (8 - lo[2]), hi[1]]
        m["faces"] = {"north": m["faces"]["up"], "south": m["faces"]["down"], "east": m["faces"]["east"], "west": m["faces"]["west"],
                      "up": m["faces"]["north"], "down": m["faces"]["south"]}
        els.append(m)
    moved('knuckle', (0, 11, 0)); moved('fore', (0, 11, 0)); moved('housing', (0, 11, -9))
    for dz in (-1.6, 1.6): moved('jaw', (0, 7.5, -9 + dz))
    for m in els: m.pop("forge_data", None)
    return {"parent": "minecraft:block/block", "textures": T, "elements": els, "render_type": "minecraft:cutout",
            "display": {"gui": {"rotation": [30, 225, 0], "translation": [0, -2, 0], "scale": [0.45, 0.45, 0.45]},
                        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.3, 0.3, 0.3]},
                        "fixed": {"rotation": [0, 0, 0], "translation": [0, -1.5, 0], "scale": [0.42, 0.42, 0.42]},
                        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.3, 0.3, 0.3]},
                        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.35, 0.35, 0.35]}}}

def check(model):
    for e in model["elements"]:
        assert all(-16 <= v <= 32 for v in e["from"] + e["to"]), e
        if "rotation" in e: assert e["rotation"]["angle"] in (-45, -22.5, 0, 22.5, 45), e

if __name__ == "__main__":
    blocks, items = sys.argv[1:3]
    for part, els in PARTS.items():                                             # first pass: ask for every patch
        for i, e in enumerate(els): element(part, i, e)
    P.pack(); P.image().save(f"{blocks}/../../textures/block/transfer_arm.png")
    for part, els in PARTS.items():
        m = {"parent": "minecraft:block/block", "textures": T, "elements": [element(part, i, e) for i, e in enumerate(els)], "render_type": "minecraft:cutout"}
        check(m); json.dump(m, open(f"{blocks}/transfer_arm{'_' + part if part else ''}.json", "w"))
    m = item_model(); check(m); json.dump(m, open(f"{items}/transfer_arm.json", "w"))
    print("atlas", P.size, "parts", {k: len(v) for k, v in PARTS.items()})
