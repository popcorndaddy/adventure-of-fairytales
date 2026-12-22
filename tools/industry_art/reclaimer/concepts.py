"""Reclaimer look concepts (owner, 20 Dec: breaks crafted gear back into some of its materials; enchantments come back as
experience; Apotheosis affixes and socketed gems come back too). Block-outs in the Assembler's palette, to pick a direction.
python3 concepts.py <assets/aof_industry> <vanilla textures> <out.png>"""
import sys, os, json, math, importlib.util
from PIL import Image, ImageDraw
H = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, H + '/../zview'); from zview import Scene
sp = importlib.util.spec_from_file_location('c', H + '/../sorting_station/concepts.py')
src = open(H + '/../sorting_station/concepts.py').read().split("def item(")[0].replace("A, V, OUT = sys.argv[1:4]", "")
ns = {'__file__': H + '/../sorting_station/concepts.py'}; exec(src, ns)
build = ns['build']
A, V, OUT = sys.argv[1:4]
def item(x, y, z, name, k=3, rot=None):
    e = ((x - k, y - k, z), (x + k, y + k, z + .01), {'north': 'mc:item/' + name, 'south': 'mc:item/' + name}); return e
# A: the Grindstone: a squat stone block with a big iron-banded grinding wheel; the gear is clamped in a brass vice and
# ground apart, sparks flying; what comes off drops into a tray in front. 1 block.
A_PARTS = [((0, 0, 0), (16, 2, 16), 'stone'), ((1, 2, 1), (15, 8, 15), 'stone'), ((0.5, 8, 0.5), (15.5, 9, 15.5), 'brass'),
           ((5.5, 9, 7), (6.5, 13, 9), 'iron'), ((9.5, 9, 7), (10.5, 13, 9), 'iron'), ((5.5, 12, 7.5), (10.5, 13, 8.5), 'iron'),   # posts and axle
           *[((6.7, 12.5 + 3.6 * math.sin(a) - 1.3, 8 + 3.6 * math.cos(a) - 1.3), (9.3, 12.5 + 3.6 * math.sin(a) + 1.3, 8 + 3.6 * math.cos(a) + 1.3), 'stone') for a in [k * math.pi / 6 for k in range(12)]],
           ((1.5, 9, 4), (4.5, 12, 12), 'iron'), ((2, 12, 6), (4, 13.5, 10), 'brass'),            # the vice
           item(3.5, 15.5, 3.9, 'iron_pickaxe', 3),
           ((1, 2, -1), (15, 4, 1), 'wood'), item(5, 4.5, -0.6, 'iron_ingot', 1.6), item(10, 4.5, -0.6, 'stick', 1.6)]
# B: the Unmaking Crucible: an engraved stone bowl with a violet rune ring; the gear floats down into it and comes apart in
# the light, its parts drifting up and out over the rim. 1 block, the magic side.
B_PARTS = [((0, 0, 0), (16, 2, 16), 'stone'), ((1, 2, 1), (15, 10, 15), 'stone'), ((0.5, 10, 0.5), (15.5, 11.5, 15.5), 'brass'),
           ((3, 4, 0.8), (13, 7, 1), {'north': 'rune'}), ((2, 11.5, 2), (14, 12, 14), {'up': 'altar_top'}),
           ((3, 11.4, 3), (13, 11.6, 13), 'amethyst'),
           item(8, 16, 8, 'diamond_sword', 3.2), item(4, 19, 6, 'diamond', 1.5), item(12, 20, 9, 'stick', 1.5), item(8, 22, 5, 'experience_bottle', 1.5)]
# C: the Salvager's Bench: two blocks long; a brass hammer arm over an anvil block taps the gear apart, a rune lamp watches,
# and the pieces slide down a chute into a tray at the end. Bench-like, so a multiblock.
C_PARTS = [((0, 0, 0), (32, 2, 16), 'stone'), ((1, 2, 2), (31, 10, 14), 'wood'), ((0.5, 10, 1.5), (31.5, 11, 14.5), 'iron'),
           ((4, 11, 4), (12, 14, 12), 'iron'), ((5, 14, 5), (11, 15, 11), 'iron'),                 # the anvil
           item(8, 17, 7.9, 'iron_chestplate', 3),
           ((14, 11, 6), (16, 26, 10), 'brass'), ((7, 24, 7), (16, 26, 9), 'brass'), ((6, 21, 6), (10, 25, 10), 'iron'),   # hammer arm
           ((20, 11, 5), (30, 13, 13), 'copper'), ((26, 13, 5), (30, 15, 13), 'copper'),          # chute and tray
           item(24, 14, 4.9, 'iron_ingot', 1.6), item(28, 16, 4.9, 'leather', 1.6),
           ((21, 11, 1.5), (24, 17, 4), 'stone'), ((21.5, 17, 2), (23.5, 19, 3.5), 'amethyst')]     # rune lamp
def render(parts, title, centre):
    path = f'/tmp/rc_{title[0]}.json'; json.dump(build(parts), open(path, 'w'))
    s = Scene({'aof_industry': A + '/textures', 'minecraft': V}, 13, (460, 460), centre, 30, 20)
    s.model(path, A + '/models'); im = s.image().convert('RGB'); ImageDraw.Draw(im).text((10, 8), title, fill=(20, 20, 20)); return im
ims = [render(A_PARTS, 'A  Grindstone', (8, 9, 8)), render(B_PARTS, 'B  Unmaking Crucible', (8, 11, 8)), render(C_PARTS, 'C  Salvager\'s Bench', (16, 12, 8))]
sheet = Image.new('RGB', (sum(i.width for i in ims), 460), (139, 139, 139)); x = 0
for i in ims: sheet.paste(i, (x, 0)); x += i.width
sheet.save(OUT)
