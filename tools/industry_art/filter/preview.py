"""Preview of the Item Filter on a belt branch and on a pipe end, with the real conveyor mesh and the real models.
python3 preview.py <assets/aof_industry> <vanilla textures> <out png>   (uses vanilla textures, so the picture stays outside the repo)"""
import importlib.util, math, os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview')
A, VAN, OUT = sys.argv[1:4]
sys.argv = [sys.argv[0], A, '/tmp']
spec = importlib.util.spec_from_file_location('cv', H + '/../conveyor/preview.py'); cv = importlib.util.module_from_spec(spec); spec.loader.exec_module(cv)
from zview import Scene, rot_y, shift, chain
import numpy as np
from PIL import Image, ImageDraw
M = A + '/models'
R = {'aof_industry': A + '/textures', 'minecraft': VAN}
def tex(ref): return Scene(R).tex(ref)
def icon(s, t, c, along, up, k=4.0):
    """A flat item picture centred on c, its width along `along`, height along `up`."""
    c, a, u = np.array(c, float), np.array(along, float) * k / 2, np.array(up, float) * k / 2
    s.face((c - a + u, c + a + u, c - a - u), t, (0, 0, 16, 16), 0, 1.0)
def upright(s, t, p, k=6.5, spin=30):
    a = math.radians(spin); d = np.array([math.cos(a), 0, math.sin(a)]) * k / 2; p = np.array(p, float); u = np.array([0, k / 2, 0])
    s.face((p - d + u, p + d + u, p - d - u), t, (0, 0, 16, 16), 0, .95); s.face((p + d + u, p - d + u, p + d - u), t, (0, 0, 16, 16), 0, .95)

F, END = cv.flat(1, 1), cv.flat(1, 0)
cells = [((0, 0, -1), 's', cv.flat(0, 1)), ((0, 0, 0), 's', F), ((0, 0, 1), 's', cv.flat(1, 5)), ((0, 0, 2), 's', F), ((0, 0, 3), 's', END),
         ((1, 0, 1), 's', cv.flat(4, 1)), ((1, 0, 2), 's', F), ((1, 0, 3), 's', END)]
Q = cv.mesh(sorted({(c[2], 0.0) for c in cells}))
IRON, COBBLE = tex('minecraft:item/raw_iron'), tex('minecraft:block/cobblestone')
s = Scene(R, 9, (1000, 760), (14, 14, 34), 40, 28)
for at, f, sh in cells: cv.draw(s, Q[(sh, 0.0)], at, f, 0)
# which way the branch comes in decides how the gate turns: try both, keep the one at the branch's entry edge
gate = chain(rot_y(90), shift(16, 0, 16))
s.model(M + '/block/item_filter_belt.json', M, gate)
def plate_icons(s, move, items, y=16.5):
    """Icons on both faces of the plate (model x 2..14 at z 1.5 and 2.5), placed through the same move as the model."""
    for i, t in enumerate(items):
        x = 4 + 4 * i
        for z, sign in ((1.4, 1), (2.6, -1)):
            c = np.array(move((x, y, z))); a = np.array(move((x + 1, y, z))) - c
            icon(s, t, c, a * -sign if sign < 0 else a * -1, (0, 1, 0))
GOLD, MOON = tex('minecraft:item/raw_gold'), tex('aof_industry:item/raw_moonsilver')
plate_icons(s, gate, (IRON, GOLD, MOON))
for p in ((8, 9, -4), (8, 9, 6)): upright(s, COBBLE, p)
for p in ((8, 9, 40), (8, 9, 52)): upright(s, COBBLE, p)
for p in ((24, 9, 38), (24, 9, 50)): upright(s, IRON, p)
upright(s, GOLD, (24, 9, 26))
upright(s, IRON, (8, 9, 18))
# the pipe: an Output end on a barrel to the west, the filter grate in its mouth and its tag on top
px, py, pz = -34, 0, 34
BAR = tex('minecraft:block/barrel_side'); BTOP = tex('minecraft:block/barrel_top')
from zview import corners, SHADE
for f in ('up', 'north', 'east'):
    s.face(corners(f, (px - 16, py, pz), (px, py + 16, pz + 16)), BTOP if f == 'up' else BAR, (0, 0, 16, 16), 0, SHADE[f])
W = rot_y(270); P = chain(W, shift(px, py, pz)); P2 = chain(W, shift(px + 16, py, pz))
for name in ('item_pipe_core', 'item_pipe_output', 'item_filter_pipe'): s.model(f'{M}/block/{name}.json', M, P)
s.model(M + '/block/item_pipe_arm.json', M, chain(rot_y(180), P))
s.model(M + '/block/item_pipe_arm.json', M, chain(rot_y(0), P2))
s.model(M + '/block/item_pipe_core.json', M, P2)
for d in (90, 270): s.model(M + '/block/item_pipe_shut.json', M, chain(rot_y(d), P2))
for i, t in enumerate((IRON, GOLD)):
    x = 6 + 4 * i
    c = np.array(P((x, 16, 2.15))); a = np.array(P((x + 1, 16, 2.15))) - c
    icon(s, t, c, a, (0, 1, 0), 3.6)
big = s.image()
# a close look at the plate, straight on
c = Scene(R, 30, (520, 360), (8, 15, 2), 180, 8)
c.model(M + '/block/item_filter_belt.json', M)
plate_icons(c, lambda p: p, (IRON, GOLD, MOON))
close = c.image()
out = Image.new('RGB', (big.width + 230, big.height - 120), (139, 139, 139)); out.paste(big.crop((180, 150, big.width, big.height - 20)), (410, 40))
close = close.resize((390, 270)); out.paste(close, (10, 10))
ImageDraw.Draw(out).rectangle([9, 9, 401, 281], outline=(60, 60, 60), width=2)
# and a close look at the pipe end from the pipe's side
c2 = Scene(R, 26, (420, 300), (2, 12, 8), 90, 18)
for f in ('up', 'north', 'east'): pass
for name in ('item_pipe_core', 'item_pipe_output', 'item_filter_pipe'): c2.model(f'{M}/block/{name}.json', M, W)
for i, t in enumerate((IRON, GOLD)):
    x = 6 + 4 * i
    cc = np.array(W((x, 16, 2.15))); a = np.array(W((x + 1, 16, 2.15))) - cc
    icon(c2, t, cc, a, (0, 1, 0), 3.6)
pc = c2.image().resize((300, 214)); out.paste(pc, (10, 300)); ImageDraw.Draw(out).rectangle([9, 299, 311, 515], outline=(60, 60, 60), width=2)
out.save(OUT)
