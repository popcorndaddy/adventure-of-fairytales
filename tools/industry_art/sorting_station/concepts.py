"""Sorting Station look concepts (owner, 21 Dec 16:48): 2 long, 1 deep, 2 tall, smart and crafted rather than sci-fi, later game
like the Assembler (its magic palette, docs/art/magic-direction.md). Block-outs only, for the owner to pick a direction.
python3 concepts.py <assets/aof_industry> <vanilla textures> <out.png>"""
import sys, os, json, importlib.util, math
from PIL import Image, ImageDraw
H = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, H + '/../zview'); from zview import Scene
sp = importlib.util.spec_from_file_location('md', H + '/../assembler_medieval/textures.py'); MD = importlib.util.module_from_spec(sp); sp.loader.exec_module(MD)
A, V, OUT = sys.argv[1:4]
FACES = ('north', 'south', 'east', 'west', 'up', 'down')

def build(parts):
    """parts: (lo, hi, texture) with texture an atlas region name, or 'mc:<path>' for a whole vanilla texture, or a dict per face."""
    els = []
    for lo, hi, t in parts:
        e = {"from": list(lo), "to": list(hi), "faces": {}}
        for f in FACES:
            tt = t.get(f) if isinstance(t, dict) else t
            if tt is None: continue
            if tt.startswith('mc:'): e["faces"][f] = {"texture": "#" + tt[3:].replace('/', '_'), "uv": [0, 0, 16, 16]}
            else: e["faces"][f] = {"texture": "#a", "uv": list(MD.uv(tt))}
        els.append(e)
    tex = {"a": "aof_industry:block/assembler_medieval"}
    for lo, hi, t in parts:
        for tt in (t.values() if isinstance(t, dict) else [t]):
            if tt and tt.startswith('mc:'): tex[tt[3:].replace('/', '_')] = "minecraft:" + tt[3:]
    return {"textures": tex, "elements": els}

def item(x, y, z, name, k=3):   # a flat item picture facing front
    return ((x - k, y - k, z), (x + k, y + k, z + .01), {'north': 'mc:item/' + name, 'south': 'mc:item/' + name})

# A: the Ledger Cabinet: pigeonhole drawers on the left, a slanted desk with an open glowing ledger on the right, a grated
# hopper mouth on top for backpacks, outlet chutes low on both ends
A_PARTS = [((0, 0, 0), (32, 3, 16), 'stone'),
           ((1, 3, 1), (16, 27, 15), 'wood'),
           *[((2 + c * 4.5, 5 + r * 7, 0.5), (5.5 + c * 4.5, 11 + r * 7, 1), {'north': 'wood', 'up': 'wood', 'down': 'wood', 'east': 'wood', 'west': 'wood'}) for c in range(3) for r in range(3)],
           *[((3 + c * 4.5, 7.5 + r * 7, 0.2), (4.5 + c * 4.5, 8.3 + r * 7, 0.5), 'brass') for c in range(3) for r in range(3)],
           ((0.5, 27, 0.5), (16.5, 28.5, 15.5), 'iron'),
           ((3, 28.5, 3), (14, 32, 13), 'iron'), ((4, 31.9, 4), (13, 32.1, 12), {'up': 'mc:block/iron_bars'}),
           ((16, 3, 1), (31, 10, 15), 'stone'),
           ((17, 10, 4), (30, 30, 15), 'stone'), ((22, 12, 3.8), (25, 28, 4), {'north': 'rune'}),
           ((17, 10, 0.5), (30, 13, 4), 'brass'), ((18, 12.8, 0.8), (29, 13.3, 3.8), {'up': 'altar_top'}),
           ((19, 30, 5), (28, 31, 14), 'iron'), ((22.5, 31, 8.5), (24.5, 33, 10.5), 'amethyst'),
           ((-1.5, 4, 6), (0, 8, 10), 'copper'), ((32, 4, 6), (33.5, 8, 10), 'copper')]

# B: the Sorting Column: a glass column where items rise and part ways in a violet swirl, iron funnel on top, carved
# stone shoulders with drawer fronts, brass rings, copper outlet chutes at both ends
B_PARTS = [((0, 0, 0), (32, 3, 16), 'stone'),
           ((1, 3, 2), (10, 20, 14), 'stone'), ((22, 3, 2), (31, 20, 14), 'stone'),
           ((2, 6, 1.6), (9, 10, 2), {'north': 'wood'}), ((2, 12, 1.6), (9, 16, 2), {'north': 'wood'}),
           ((23, 6, 1.6), (30, 10, 2), {'north': 'wood'}), ((23, 12, 1.6), (30, 16, 2), {'north': 'wood'}),
           ((1, 20, 2), (10, 21.5, 14), 'brass'), ((22, 20, 2), (31, 21.5, 14), 'brass'),
           ((11, 3, 3), (21, 27, 13), {'north': 'mc:block/glass', 'south': 'mc:block/glass', 'east': 'mc:block/glass', 'west': 'mc:block/glass'}),
           ((10.5, 8, 2.5), (21.5, 9.2, 13.5), 'brass'), ((10.5, 18, 2.5), (21.5, 19.2, 13.5), 'brass'),
           ((9, 27, 1), (23, 29, 15), 'iron'), ((11, 29, 3), (21, 32, 13), 'iron'), ((12, 31.9, 4), (20, 32.1, 12), {'up': 'mc:block/iron_bars'}),
           ((14.5, 3, 7), (17.5, 5, 9), 'amethyst'),
           item(16, 11, 7.9, 'iron_ingot', 2.2), item(13.5, 16, 7.9, 'enchanted_book', 2.2), item(18.5, 21, 7.9, 'bone_meal', 2.2),
           ((-1.5, 4, 6), (1, 8, 10), 'copper'), ((31, 4, 6), (33.5, 8, 10), 'copper')]

# C: the Clockwork Carousel: a wooden case with a round window on a turning wheel of trays, a brass dial and gear on top,
# a hopper on the other side, a rune plaque under the window, outlet chutes at both ends
C_PARTS = [((0, 0, 0), (32, 3, 16), 'stone'),
           ((1, 3, 1), (5, 26, 15), 'wood'), ((27, 3, 1), (31, 26, 15), 'wood'),          # a case open round the window
           ((5, 3, 1), (27, 6, 15), 'wood'), ((5, 25, 1), (27, 26, 15), 'wood'), ((5, 6, 7), (27, 25, 15), 'stone'),
           ((5, 6, 0.6), (27, 25, 1), {'north': 'mc:block/glass'}),
           *[((16 + 7.5 * math.cos(a) - 1.6, 15.5 + 7.5 * math.sin(a) - 1, 1.2), (16 + 7.5 * math.cos(a) + 1.6, 15.5 + 7.5 * math.sin(a) + 1, 6), 'brass') for a in [k * math.pi / 4 for k in range(8)]],
           ((14.5, 14, 1.5), (17.5, 17, 7), 'iron'), *[((15.5, 15, 3), (16.5, 16, 7), 'iron')],
           item(23.5, 17.5, 1.4, 'iron_ingot', 1.8), item(16, 24, 1.4, 'wheat_seeds', 1.8), item(8.5, 17.5, 1.4, 'arrow', 1.8), item(16, 9, 1.4, 'emerald', 1.8),
           ((9, 3.5, 0.6), (23, 5.5, 1), {'north': 'altar_top'}),
           ((0.5, 26, 0.5), (31.5, 27.5, 15.5), 'iron'),
           ((3, 27.5, 4), (12, 31, 12), 'brass'), ((5.5, 31, 6.5), (9.5, 32.5, 9.5), 'iron'),
           ((19, 27.5, 3), (29, 32, 13), 'iron'), ((20, 31.9, 4), (28, 32.1, 12), {'up': 'mc:block/iron_bars'}),
           ((-1.5, 4, 6), (1, 8, 10), 'copper'), ((31, 4, 6), (33.5, 8, 10), 'copper')]

def render(parts, title):
    path = f'/tmp/ss_{title[0]}.json'; json.dump(build(parts), open(path, 'w'))
    s = Scene({'aof_industry': A + '/textures', 'minecraft': V}, 11, (520, 520), (16, 16, 8), 30, 18)
    s.model(path, A + '/models')
    im = s.image().convert('RGB'); ImageDraw.Draw(im).text((10, 8), title, fill=(20, 20, 20)); return im
ims = [render(A_PARTS, 'A  Ledger Cabinet'), render(B_PARTS, 'B  Sorting Column'), render(C_PARTS, 'C  Clockwork Carousel')]
sheet = Image.new('RGB', (sum(i.width for i in ims), ims[0].height), (139, 139, 139))
x = 0
for i in ims: sheet.paste(i, (x, 0)); x += i.width
sheet.save(OUT)
