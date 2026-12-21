"""The Sorting Station, concept B5 (owner, 21 Dec 16:57: "Yes!"): B3's dark dressed stone with glowing rune strips and violet
rune rings round a clear glass column, B2's gold caps on the shoulders, three amethyst orbs, a clean empty centre.
Hand-drawn 32x32 atlas in the Assembler's palette (assembler_medieval/textures.py), cleaner stone than the Assembler's
(less moss: this one is "smart", not old). Every glowing part has its own region so the renderer can light each one alone.
python3 station.py <assets/aof_industry>  writes the textures, models and blockstate"""
import sys, os, importlib.util
from PIL import Image
H = os.path.dirname(os.path.abspath(__file__))
sp = importlib.util.spec_from_file_location('md', H + '/../assembler_medieval/textures.py'); MD = importlib.util.module_from_spec(sp); sp.loader.exec_module(MD)
PAL = dict(MD.PAL)
PAL.update({'W': 'F2FAFC', 'X': 'C6E2E8', 'Y': '96BCC6'})          # glass: frame light, frame, frame shade
GLASS_A = {'W': 150, 'X': 200, 'Y': 210, '.': 34}                   # glass is tinted, not empty: a faint pane in the middle
VIOLET = 'pqrst'

A_ = ["EEEEEEDBEEEDEEDB", "DDDEDDCBDDDDDDCB", "CDDDDCCBDCDDDCCB", "BBBmBBBBBBBBBBBB"]
B_ = ["EEDBEEEDEEDBEEEE", "DDCBDDDDDDCBDEDD", "CCCBCDDCDCCBCDDC", "BBBBBBBBBBnBBBBB"]
A2 = ["EEEDEEDBEEEEEEDB", "DDDDDDCBDDDEDDCB", "DCDDDCCBCDDDDCCB", "BBBBBBBBBBBBBmBB"]
B2 = ["EEDBEEEEEEDBEEED", "DECBDDDEDDCBDDDD", "CCCBCDCCDCCBCDCC", "BBBBBnBBBBBBBBBB"]
STRIP = ["ApA", "AqA", "qrq", "AsA", "ArA", "AqA", "qsq", "ArA", "AqA", "ApA"]
PORT = ["CDDDDDDC", "DCqrrqCD", "DqCDDCqD", "DrDstDpD", "DqDssDpD", "DqCDDCpD", "DCpqqpCD", "CDDDDDDC"]
ORB = ["rssq", "srqq", "rqqp", "qqpp"]
R = {
    'stone': (0, 0, A_ + B_ + A2 + B2),
    'glass': (16, 0, ["X........Y", "X........Y", "X.W......Y", "X..W.....Y", "X...W....Y", "X........Y",
                      "X........Y", "X.....W..Y", "X......W.Y", "X........Y", "X........Y", "X........Y"]),
    'rune_l': (26, 0, STRIP), 'rune_r': (29, 0, STRIP),
    'port_l': (16, 12, PORT), 'port_r': (24, 12, PORT),
    'orb_t': (16, 20, ORB), 'orb_l': (20, 20, ORB), 'orb_r': (24, 20, ORB),
    'ring': (16, 24, ["qrqpqsqpqrq"]),
    'plate': (16, 26, ["JJJJJI", "JIIIIH", "JIHHIH", "JIHHIH", "JIIIIH", "IHHHHH"]),
    'cap': (0, 16, ["JJJJJJJJJI", "JHIIIIIIHH", "JIIIIIIIIH", "JIIIIIIIIH", "JIIIIIIIIH", "JIIIIIIIIH", "JIIIIIIIIH",
                    "JIIIIIIIIH", "JIIIIIIIIH", "JIIIIIIIIH", "JIIIIIIIIH", "JHIIIIIIHH", "IHHHHHHHHH"]),
    'cap_edge': (0, 29, ["IIIIIIIIIIIIH"]),
    # owner 17:06: a small sign in the front glass that a backpack can go there: a backpack drawn in rune light
    'pack': (10, 16, ["..pp..", ".p..p.", "qqqqqq", "q....q", "q.rr.q", "q....q", "pqqqqp"]),
}
def rgb(c): return tuple(int(PAL[c][i:i + 2], 16) for i in (0, 2, 4))
def mix(a, b, k): return tuple(round(x + (y - x) * k) for x, y in zip(a, b))
def lit(c, g):
    """A violet pixel raised g steps up its ramp (0 = as drawn, 2 = two steps brighter); other pixels unchanged."""
    if c not in VIOLET or g <= 0: return rgb(c)
    i = VIOLET.index(c) + g; lo = min(int(i), 4); hi = min(lo + 1, 4)
    return mix(rgb(VIOLET[lo]), rgb(VIOLET[hi]), i - int(i)) if i < 4 else rgb('t')
def build(glow=None):
    glow = glow or {}
    im = Image.new("RGBA", (32, 32))
    for n, (x0, y0, rows) in R.items():
        assert all(len(r) == len(rows[0]) for r in rows), (n, [len(r) for r in rows])
        for y, r in enumerate(rows):
            for x, c in enumerate(r):
                if n == 'glass':
                    im.putpixel((x0 + x, y0 + y), (rgb(c) if c != '.' else (210, 236, 242)) + (GLASS_A[c],)); continue
                if c == '.': continue
                assert im.getpixel((x0 + x, y0 + y))[3] == 0, (n, x, y)
                im.putpixel((x0 + x, y0 + y), lit(c, glow.get(n, 0)) + (255,))
    return im
def region(n): x0, y0, rows = R[n]; return x0, y0, len(rows[0]), len(rows)

# ---- the model (units are 1/16 block; front faces north, z = 0; 2 long on x, 2 tall) ----
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
def size(face, lo, hi):
    d = [hi[i] - lo[i] for i in range(3)]
    return {'north': (d[0], d[1]), 'south': (d[0], d[1]), 'east': (d[2], d[1]), 'west': (d[2], d[1]), 'up': (d[0], d[2]), 'down': (d[0], d[2])}[face]
def uvs(name, face, lo, hi):
    """One texture pixel per model unit: a face takes the patch of its region it needs, never stretched (thin faces under
    a pixel take a one-pixel line)."""
    x0, y0, rw, rh = region(name); w, h = size(face, lo, hi)
    w, h = max(1, min(rw, round(w))), max(1, min(rh, round(h)))
    ox = int(lo[0] + lo[2]) % (rw - w + 1); oy = int(lo[1]) % (rh - h + 1)
    return [(x0 + ox) / 2, (y0 + oy) / 2, (x0 + ox + w) / 2, (y0 + oy + h) / 2]
def el(lo, hi, t, rot=None):
    e = {"from": list(lo), "to": list(hi), "faces": {}}
    for f in FACES:
        n = t.get(f) if isinstance(t, dict) else t
        if n: e["faces"][f] = {"texture": "#s", "uv": uvs(n, f, lo, hi)}
    if rot: e["rotation"] = rot
    return e
def orb(cx, cy, cz, n):
    return [el((cx - 2, cy - 1.5, cz - 2), (cx + 2, cy + 1.5, cz + 2), n), el((cx - 1.5, cy - 2, cz - 1.5), (cx + 1.5, cy + 2, cz + 1.5), n)]
def ring(y):
    return [el((10.5, y, 2.5), (21.5, y + 1, 3), 'ring'), el((10.5, y, 13), (21.5, y + 1, 13.5), 'ring'),
            el((10.5, y, 3), (11, y + 1, 13), 'ring'), el((21, y, 3), (21.5, y + 1, 13), 'ring')]
def body(orb_lift=0.0):
    """Everything but the moving items and sparks. orb_lift raises the top orb (it hovers and bobs)."""
    E = [el((0, 0, 0), (16, 2, 16), 'stone'), el((16, 0, 0), (32, 2, 16), 'stone'),
         el((1, 2, 2), (10, 15, 14), 'stone'), el((22, 2, 2), (31, 15, 14), 'stone'),
         el((4, 4, 1.9), (7, 14, 2), {'north': 'rune_l'}), el((25, 4, 1.9), (28, 14, 2), {'north': 'rune_r'}),
         el((0.5, 15, 1.5), (10.5, 16, 14.5), {'up': 'cap', 'down': 'cap', 'north': 'cap_edge', 'south': 'cap_edge', 'east': 'cap_edge', 'west': 'cap_edge'}),
         el((21.5, 15, 1.5), (31.5, 16, 14.5), {'up': 'cap', 'down': 'cap', 'north': 'cap_edge', 'south': 'cap_edge', 'east': 'cap_edge', 'west': 'cap_edge'}),
         el((0, 4, 4), (1, 12, 12), {'west': 'port_l', 'north': 'stone', 'south': 'stone', 'up': 'stone', 'down': 'stone'}),
         el((31, 4, 4), (32, 12, 12), {'east': 'port_r', 'north': 'stone', 'south': 'stone', 'up': 'stone', 'down': 'stone'}),
         el((10.5, 2, 2.5), (21.5, 4, 13.5), 'stone'),
         el((10, 27, 2), (22, 28, 14), 'stone'), el((13, 28, 5), (19, 29, 11), 'plate'),
         *orb(5.5, 18, 8, 'orb_l'), *orb(26.5, 18, 8, 'orb_r'), *orb(16, 31 + orb_lift, 8, 'orb_t'),
         *ring(8), *ring(20),
         # owner 17:05: each pillar sends out through all three open sides: its end (port), its front (the rune strip is the
         # port there) and its back (a port like the end's)
         el((1.5, 4, 14), (9.5, 12, 14.1), {'south': 'port_l'}),
         el((22.5, 4, 14), (30.5, 12, 14.1), {'south': 'port_r'}),
         el((13, 11, 2.95), (19, 18, 3), {'north': 'pack'})]
    return E
def glass():   # drawn last: tinted panes
    t = {'north': 'glass', 'south': 'glass', 'east': 'glass', 'west': 'glass'}
    return [el((11, 4, 3), (21, 16, 13), t), el((11, 16, 3), (21, 27, 13), t)]
def glow_sheet():
    """The bright copy the renderer lays over the glowing parts: every violet pixel two steps up its ramp, nothing else."""
    im = build({n: 2 for n in R}); px = im.load()
    for n, (x0, y0, rows) in R.items():
        for y, r in enumerate(rows):
            for x, c in enumerate(r):
                if c not in VIOLET: px[x0 + x, y0 + y] = (0, 0, 0, 0)
    return im
def models(assets):
    """The still model (everything but the hovering top orb, which the renderer draws), the empty part model, the item model."""
    import json
    els = [e for e in body() if not (e['from'][1] >= 29 and e['to'][1] > 30)] + glass()
    block = {"parent": "block/block", "ambientocclusion": False, "render_type": "minecraft:translucent",
             "textures": {"s": "aof_industry:block/sorting_station", "particle": "aof_industry:block/sorting_station"}, "elements": els}
    json.dump(block, open(f"{assets}/models/block/sorting_station.json", "w"), indent=1)
    json.dump({"textures": {"particle": "aof_industry:block/sorting_station"}}, open(f"{assets}/models/block/sorting_station_part.json", "w"), indent=1)
    json.dump({"parent": "aof_industry:block/sorting_station", "display": {
        "gui": {"rotation": [30, 225, 0], "translation": [-2.6, -2.2, 0], "scale": [0.36, 0.36, 0.36]},
        "ground": {"rotation": [0, 0, 0], "translation": [-2, 3, 0], "scale": [0.2, 0.2, 0.2]},
        "fixed": {"rotation": [0, 0, 0], "translation": [-4, -4, 0], "scale": [0.4, 0.4, 0.4]},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [-1, 2.5, -1], "scale": [0.2, 0.2, 0.2]},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [-2, 0, 0], "scale": [0.25, 0.25, 0.25]},
        "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [-2, 0, 0], "scale": [0.25, 0.25, 0.25]}}},
        open(f"{assets}/models/item/sorting_station.json", "w"), indent=1)
    vs = {}
    for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for part in range(4):
            v = {"model": "aof_industry:block/sorting_station" + ("" if part == 0 else "_part")}
            if y and part == 0: v["y"] = y
            vs[f"facing={f},part={part}"] = v
    json.dump({"variants": vs}, open(f"{assets}/blockstates/sorting_station.json", "w"), indent=1)
if __name__ == "__main__":
    a = sys.argv[1]                                   # assets/aof_industry
    build().save(f"{a}/textures/block/sorting_station.png"); glow_sheet().save(f"{a}/textures/block/sorting_station_glow.png"); models(a)
