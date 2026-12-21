"""Sorting Station look concepts (owner, 21 Dec 16:48): 2 long, 1 deep, 2 tall, smart and crafted rather than sci-fi, later game
like the Assembler (its magic palette, docs/art/magic-direction.md). Block-outs only, for the owner to pick a direction.
python3 concepts.py <assets/aof_industry> <vanilla textures> <out.png> [round2]"""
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
            if tt[:3] in ('mc:', 'aof'): e["faces"][f] = {"texture": "#" + tt.split(':')[1].replace('/', '_'), "uv": [0, 0, 16, 16]}
            else: e["faces"][f] = {"texture": "#a", "uv": list(MD.uv(tt))}
        els.append(e)
    tex = {"a": "aof_industry:block/assembler_medieval"}
    for lo, hi, t in parts:
        for tt in (t.values() if isinstance(t, dict) else [t]):
            if tt and tt.startswith('mc:'): tex[tt[3:].replace('/', '_')] = "minecraft:" + tt[3:]
            if tt and tt.startswith('aof:'): tex[tt[4:].replace('/', '_')] = "aof_industry:" + tt[4:]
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
if len(sys.argv) <= 4:
    ims = [render(A_PARTS, 'A  Ledger Cabinet'), render(B_PARTS, 'B  Sorting Column'), render(C_PARTS, 'C  Clockwork Carousel')]
    sheet = Image.new('RGB', (sum(i.width for i in ims), ims[0].height), (139, 139, 139))
    x = 0
    for i in ims: sheet.paste(i, (x, 0)); x += i.width
    sheet.save(OUT)

# ---- round 2 (owner 16:52: "B, but slightly cleaner and more magic ... animated and fun to look at, seeing them work") ----
def spark(x, y, z, k=0.9):
    return ((x - k, y - k, z), (x + k, y + k, z + .01), {'north': 'aof:block/assembler_spark'})
def column(items):
    out = [((11, 4, 3), (21, 27, 13), {'north': 'mc:block/glass', 'south': 'mc:block/glass', 'east': 'mc:block/glass', 'west': 'mc:block/glass'})]
    for (x, y, n) in items: out.append(item(x, y, 7.9, n, 2.0))
    return out
SWIRL = [(14, 9), (18.5, 12), (13, 15.5), (19, 19), (15.5, 22.5), (17.5, 7)]
B2_PARTS = [((0, 0, 0), (32, 2, 16), 'stone'), ((0.5, 2, 0.5), (31.5, 2.6, 15.5), 'brass'),
            ((1, 2.6, 2), (10, 17, 14), 'stone'), ((22, 2.6, 2), (31, 17, 14), 'stone'),
            ((4, 5, 1.8), (7, 15, 2), {'north': 'rune'}), ((25, 5, 1.8), (28, 15, 2), {'north': 'rune'}),
            ((0.5, 17, 1.5), (10.5, 18, 14.5), 'brass'), ((21.5, 17, 1.5), (31.5, 18, 14.5), 'brass'),
            ((-0.3, 5, 4), (1, 13, 12), {'west': 'altar_top'}), ((31, 5, 4), (32.3, 13, 12), {'east': 'altar_top'}),
            ((10.5, 2.6, 2.5), (21.5, 4, 13.5), 'brass'),
            *column([(16, 9, 'iron_ingot'), (13.6, 15, 'enchanted_book'), (18.4, 20, 'wheat_seeds')]),
            ((10.5, 12, 2.5), (21.5, 12.8, 13.5), 'brass'),
            ((10, 27, 2), (22, 28.5, 14), 'brass'), ((12, 28.5, 4), (20, 29.5, 12), 'iron'), ((12.5, 29.4, 4.5), (19.5, 29.6, 11.5), {'up': 'mc:block/iron_bars'}),
            ((14.5, 31, 6.5), (17.5, 34.5, 9.5), 'amethyst'),
            *[spark(x, y, 7.6) for x, y in SWIRL]]
# the same, darker and taller: rune rings round the glass instead of brass bands, crystal caps on the shoulders
B3_PARTS = [((0, 0, 0), (32, 2, 16), 'stone'),
            ((1, 2, 2), (10, 15, 14), 'stone'), ((22, 2, 2), (31, 15, 14), 'stone'),
            ((4, 4, 1.8), (7, 13, 2), {'north': 'rune'}), ((25, 4, 1.8), (28, 13, 2), {'north': 'rune'}),
            ((4, 15, 6), (7, 18, 9), 'amethyst'), ((25, 15, 6), (28, 18, 9), 'amethyst'),
            ((-0.3, 4, 4), (1, 12, 12), {'west': 'altar_top'}), ((31, 4, 4), (32.3, 12, 12), {'east': 'altar_top'}),
            ((10.5, 2, 2.5), (21.5, 4, 13.5), 'stone'),
            *column([(15, 10, 'iron_ingot'), (17.5, 16, 'enchanted_book'), (14.5, 21.5, 'wheat_seeds')]),
            ((10.6, 8, 2.6), (21.4, 8.6, 13.4), {'north': 'altar_top', 'east': 'altar_top', 'west': 'altar_top', 'south': 'altar_top'}),
            ((10.6, 18, 2.6), (21.4, 18.6, 13.4), {'north': 'altar_top', 'east': 'altar_top', 'west': 'altar_top', 'south': 'altar_top'}),
            ((10, 27, 2), (22, 28, 14), 'stone'), ((12.5, 28, 4.5), (19.5, 29, 11.5), 'brass'),
            ((14.5, 30.5, 6.5), (17.5, 34, 9.5), 'amethyst'),
            *[spark(x, y, 7.6) for x, y in SWIRL]]
# B4 (owner 16:55): B3, with B2's little gold shelves in the column, keeping all three amethyst orbs
B4_PARTS = [p for p in B3_PARTS if not (isinstance(p[2], dict) and p[2].get('north') == 'altar_top' and p[1][1] - p[0][1] < 1) and p[:2] != ((10.5, 2, 2.5), (21.5, 4, 13.5))] + [
            ((10.5, 2, 2.5), (21.5, 4, 13.5), 'brass'),
            ((11.2, 12, 3.2), (20.8, 12.8, 12.8), 'brass'), ((11.2, 19, 3.2), (20.8, 19.8, 12.8), 'brass'),
            ((10.6, 8, 2.6), (21.4, 8.6, 13.4), {'north': 'altar_top', 'east': 'altar_top', 'west': 'altar_top', 'south': 'altar_top'}),
            ((10.6, 24, 2.6), (21.4, 24.6, 13.4), {'north': 'altar_top', 'east': 'altar_top', 'west': 'altar_top', 'south': 'altar_top'})]
# B5 (owner 16:56): B3 with B2's gold caps on the side shoulders; the centre column stays empty and clean; all three orbs
B5_PARTS = [p for p in B3_PARTS if p[2] != 'amethyst' or p[0][1] > 20] + [
            ((0.5, 15, 1.5), (10.5, 16, 14.5), 'brass'), ((21.5, 15, 1.5), (31.5, 16, 14.5), 'brass'),
            ((4, 16, 6), (7, 19, 9), 'amethyst'), ((25, 16, 6), (28, 19, 9), 'amethyst')]
if len(sys.argv) > 4 and sys.argv[4] == 'b5':
    render(B5_PARTS, 'B5  B3 with gold shoulder caps').save(OUT)
if len(sys.argv) > 4 and sys.argv[4] == 'b4':
    render(B4_PARTS, 'B4  B3 with gold shelves').save(OUT)
if len(sys.argv) > 4 and sys.argv[4] == 'round2':
    ims = [render(B2_PARTS, 'B2  Column, stone and brass'), render(B3_PARTS, 'B3  Column, darker with rune rings')]
    sheet = Image.new('RGB', (sum(i.width for i in ims), ims[0].height), (139, 139, 139)); x = 0
    for i in ims: sheet.paste(i, (x, 0)); x += i.width
    sheet.save(OUT)
