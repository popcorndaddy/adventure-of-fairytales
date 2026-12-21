"""Block-out concepts for the Assembler as a multiblock (owner, 20 Dec 19:47: bigger structures as multiblocks are encouraged).
Shapes and layout only, using the Transfer Arm's atlas and vanilla wood/glass for now; the final art is drawn once a concept is picked.
python3 concepts.py <assets/aof_industry> <vanilla textures> <out png>"""
import math, os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); sys.path.insert(0, H + '/../arm')
import numpy as np
from PIL import Image, ImageDraw
from zview import Scene, corners
import textures as TX
A, V, OUT = sys.argv[1:4]
R = {'aof_industry': A + '/textures', 'minecraft': V}
def part(s, lo, hi, tex, reg=None, full=None):
    for f in ('up', 'down', 'north', 'south', 'east', 'west'):
        cs = corners(f, lo, hi)
        uv = TX.uv(reg) if reg else (full or (0, 0, 16, 16))
        s.face(cs, tex, uv, 0, {'up': 1, 'down': .5, 'north': .8, 'south': .8, 'east': .6, 'west': .6}[f])
def floor(s, w, d): part(s, (-16, -1, -16), (w * 16 + 16, 0, d * 16 + 16), s.tex('minecraft:block/stone_bricks'))

def gantry(t):
    """A: Gantry Workbench, 3 wide x 1 deep x 2 tall. Parts rack left, the bench with a 3x3 inlay in the middle, an output
    chute right; a bronze gantry overhead whose carriage slides along and lowers a claw onto the bench."""
    s = Scene(R, 7.5, (900, 600), (24, 14, 8), 32, 22); floor(s, 3, 1)
    arm = s.tex('aof_industry:block/transfer_arm'); wood = s.tex('minecraft:block/dark_oak_planks'); top = s.tex('minecraft:block/crafting_table_top')
    iron = s.tex('minecraft:block/anvil'); glass = s.tex('minecraft:block/glass'); barrel = s.tex('minecraft:block/barrel_side')
    part(s, (1, 0, 1), (47, 3, 15), arm, 'base_side')                                   # heavy iron foot along the bench
    part(s, (2, 3, 2), (46, 12, 14), wood)                                              # the bench body
    for x in (2, 14, 30, 42): part(s, (x, 3, 1.5), (x + 4, 12, 3), arm, 'band')          # iron straps
    part(s, (16, 12, 2), (32, 13, 14), top)                                             # crafting inlay in the middle
    part(s, (2, 12, 2), (14, 22, 14), barrel)                                           # left: parts drawers where ingredients arrive
    for y in (14, 18): part(s, (2.5, y, 1.8), (13.5, y + 3, 2.2), arm, 'cheek')
    part(s, (34, 12, 3), (46, 16, 13), arm, 'beam_top'); part(s, (36, 16, 5), (44, 17, 11), glass)   # right: output tray under glass
    for x in (2, 44): part(s, (x, 12, 6), (x + 2, 30, 10), arm, 'fore_side')            # gantry posts
    part(s, (1, 28, 5), (47, 32, 11), arm, 'beam_side')                                # gantry beam
    cx = 8 + 32 * (0.5 + 0.5 * math.sin(t))                                            # carriage slides along
    part(s, (cx - 4, 25, 4), (cx + 4, 30, 12), arm, 'knuckle')
    drop = 4 + 5 * max(0, math.sin(t * 2))
    part(s, (cx - 0.5, 25 - drop, 7.5), (cx + 0.5, 25, 8.5), arm, 'rod')
    part(s, (cx - 2, 21 - drop, 6), (cx + 2, 25 - drop, 10), arm, 'lens')
    for side in (-1, 1): part(s, (cx - 2, 17 - drop, 8 + side * 1.6 - .7), (cx + 2, 21 - drop, 8 + side * 1.6 + .7), arm, 'jaw')
    part(s, (20, 14, 18), (21, 15, 18.5), iron)                                         # (scale cue)
    part(s, (7, 12, 15), (9, 32, 17), arm, 'pipe'); part(s, (38, 3, 14), (42, 8, 15), arm, 'gauge')   # steam line, gauge
    return s.image()

def cabinet(t):
    """B: Clockwork Cabinet, 2 x 2 footprint, 2 tall. An iron and bronze cabinet with a big glass front; inside, a turntable
    where the ingredients float in a ring, spin together and become the result; gears turning on the sides, a chimney on top."""
    s = Scene(R, 7.5, (900, 600), (16, 16, 16), 32, 22); floor(s, 2, 2)
    arm = s.tex('aof_industry:block/transfer_arm'); glass = s.tex('minecraft:block/glass'); wood = s.tex('minecraft:block/dark_oak_planks')
    part(s, (0, 0, 0), (32, 4, 32), arm, 'base_side')
    for x, z in ((0, 0), (28, 0), (0, 28), (28, 28)): part(s, (x, 4, z), (x + 4, 28, z + 4), arm, 'fore_side')   # corner posts
    part(s, (4, 4, 28), (28, 28, 32), wood); part(s, (28, 4, 4), (32, 28, 28), wood)  # back walls
    part(s, (0, 4, 4), (2, 28, 28), arm, 'beam_side')                                  # one side plate
    part(s, (0, 28, 0), (32, 32, 32), arm, 'beam_top')                                 # roof
    part(s, (12, 32, 12), (20, 40, 20), arm, 'turret_side')                            # chimney
    part(s, (8, 6, 8), (24, 8, 24), arm, 'turret_top')                                 # turntable
    for i in range(4):                                                                 # ingredients circling
        a = t + i * math.pi / 2; c = (16 + 6 * math.cos(a), 14, 16 + 6 * math.sin(a))
        part(s, (c[0] - 1.5, c[1] - 1.5, c[2] - 1.5), (c[0] + 1.5, c[1] + 1.5, c[2] + 1.5), arm, 'pipe')
    part(s, (4, 4, 0.5), (28, 28, 1.5), glass)                                         # glass front
    for z in (8, 24): part(s, (-1, 12, z - 4), (0, 20, z + 4), arm, 'gear')            # side gears
    part(s, (32, 10, 10), (33, 16, 16), arm, 'gauge')
    return s.image()

def mixed(t):
    """C (owner's mix): 2 x 2, 2 tall. A heavy foot and a turntable where the ingredients float in a ring behind a glass front (B);
    the gantry beam spans the top and its claw plucks each ingredient from the ring and sets it in the middle, where the craft
    comes together (A). Open iron-and-bronze frame on the other sides, so you can watch from anywhere."""
    s = Scene(R, 8, (900, 640), (16, 15, 16), 32, 22); floor(s, 2, 2)
    arm = s.tex('aof_industry:block/transfer_arm'); glass = s.tex('minecraft:block/glass'); top = s.tex('minecraft:block/crafting_table_top')
    part(s, (0, 0, 0), (32, 4, 32), arm, 'base_side'); part(s, (1, 4, 1), (31, 5, 31), arm, 'beam_top')
    part(s, (8, 5, 8), (24, 7, 24), arm, 'turret_top'); part(s, (13, 7, 13), (19, 8, 19), top)            # turntable, the work spot
    for x, z in ((0, 0), (28, 0), (0, 28), (28, 28)): part(s, (x, 4, z), (x + 4, 30, z + 4), arm, 'fore_side')
    for y in (12, 22): part(s, (4, y, 29), (28, y + 1.5, 31), arm, 'band'); part(s, (29, y, 4), (31, y + 1.5, 28), arm, 'band'); part(s, (1, y, 4), (3, y + 1.5, 28), arm, 'band')
    for z in (6, 26): part(s, (0, 30, z - 2), (32, 34, z + 2), arm, 'beam_side')                          # twin gantry rails
    cx = 16 + 8 * math.sin(t)
    part(s, (cx - 4, 28, 3), (cx + 4, 33, 29), arm, 'beam_top')                                            # cross beam riding the rails
    part(s, (cx - 3, 25, 13), (cx + 3, 30, 19), arm, 'knuckle')
    drop = 5 + 4 * max(0, math.sin(t * 2))
    part(s, (cx - .5, 25 - drop, 15.5), (cx + .5, 25, 16.5), arm, 'rod'); part(s, (cx - 2, 21 - drop, 14), (cx + 2, 25 - drop, 18), arm, 'lens')
    for side in (-1, 1): part(s, (cx - 2, 17 - drop, 16 + side * 1.6 - .7), (cx + 2, 21 - drop, 16 + side * 1.6 + .7), arm, 'jaw')
    for i in range(6):
        a = t * .7 + i * math.pi / 3; c = (16 + 9 * math.cos(a), 12 + math.sin(a * 2), 16 + 9 * math.sin(a))
        part(s, (c[0] - 1.5, c[1] - 1.5, c[2] - 1.5), (c[0] + 1.5, c[1] + 1.5, c[2] + 1.5), arm, ('pipe', 'cylinder', 'cheek')[i % 3])
    part(s, (4, 5, 0.5), (28, 30, 1.5), glass)                                                             # the glass front
    part(s, (32, 6, 12), (33, 12, 18), arm, 'gauge')
    return s.image()

import importlib.util
_sp = importlib.util.spec_from_file_location('asmtex', H + '/textures.py'); AT = importlib.util.module_from_spec(_sp); _sp.loader.exec_module(AT)
def Rx(d): a = math.radians(d); c, s_ = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s_], [0, s_, c]])
def Ry(d): a = math.radians(d); c, s_ = math.cos(a), math.sin(a); return np.array([[c, 0, s_], [0, 1, 0], [-s_, 0, c]])
def Rz(d): a = math.radians(d); c, s_ = math.cos(a), math.sin(a); return np.array([[c, -s_, 0], [s_, c, 0], [0, 0, 1]])
def obox(s, M, o, lo, hi, tex, uv, bright=False):
    for f in ('up', 'down', 'north', 'south', 'east', 'west'):
        cs = [M @ np.array(c, float) + o for c in corners(f, lo, hi)]
        n = np.cross(cs[1] - cs[0], cs[2] - cs[0]); n = -n / (np.linalg.norm(n) + 1e-9); ax = int(np.argmax(np.abs(n)))
        s.face(cs, tex, uv, 0, 1.0 if bright else (.6, 1 if n[1] > 0 else .5, .8)[ax])
def ring(s, M, o, r, tex, uv, seg=20, w=0.8, t=1.2):
    """An armillary ring of `seg` short bands around o, in the plane M turns the x-z plane into."""
    for k in range(seg):
        a = 2 * math.pi * k / seg; L = 2 * math.pi * r / seg * 1.08
        obox(s, M @ Ry(-math.degrees(a)), o, (r - w / 2, -t / 2, -L / 2), (r + w / 2, t / 2, L / 2), tex, uv)
def item(s, tex, c, k=2.4, spin=0):
    a = math.radians(spin); d = np.array([math.cos(a), 0, math.sin(a)]) * k; u = np.array([0, k, 0]); c = np.array(c, float)
    s.face((c - d + u, c + d + u, c - d - u), tex, (0, 0, 16, 16), 0, 1.0); s.face((c + d + u, c - d + u, c + d - u), tex, (0, 0, 16, 16), 0, 1.0)

def magic(t, scale=8, size=(900, 680), centre=(16, 16, 16), yaw=32):
    """The Assembler, v2 (owner: no crafting-table face; steam machinery meets magic, make it unique). 2 x 2, 2 tall.
    Below: a rune plate whose teal runes glow while it works, set in a bronze turntable; the ingredients float round it in a ring.
    Above the plate: a focusing crystal held in two armillary rings that spin up as the craft comes together.
    Overhead: twin gantry rails, a sliding cross-beam and a big claw that plucks each ingredient from the ring and gives it to the
    crystal. Glass front, open iron-and-bronze frame elsewhere, a gauge, and a chimney that puffs."""
    s = Scene(R, scale, size, centre, yaw, 22); floor(s, 2, 2)
    arm = s.tex('aof_industry:block/transfer_arm'); asm = s.tex('aof_industry:block/assembler'); glass = s.tex('minecraft:block/glass')
    part(s, (0, 0, 0), (32, 4, 32), arm, 'base_side'); part(s, (1, 4, 1), (31, 5, 31), arm, 'turret_top')
    T = lambda n: TX.uv(n)
    obox(s, np.eye(3), np.zeros(3), (6, 5, 6), (26, 6.5, 26), arm, T('cylinder'))                         # bronze turntable
    obox(s, np.eye(3), np.zeros(3), (8, 6.5, 8), (24, 7, 24), asm, AT.uv('plate'), bright=True)             # the rune plate
    for x, z in ((0, 0), (28, 0), (0, 28), (28, 28)): part(s, (x, 4, z), (x + 4, 30, z + 4), arm, 'fore_side')
    for y in (12, 22): part(s, (4, y, 29), (28, y + 1.5, 31), arm, 'band'); part(s, (29, y, 4), (31, y + 1.5, 28), arm, 'band'); part(s, (1, y, 4), (3, y + 1.5, 28), arm, 'band')
    for z in (6, 26): part(s, (0, 30, z - 2), (32, 34, z + 2), arm, 'beam_side')
    part(s, (22, 34, 22), (28, 42, 28), arm, 'turret_side'); part(s, (21.5, 42, 21.5), (28.5, 43, 28.5), arm, 'band')   # chimney
    C = np.array([16, 15, 16.0])                                                                           # crystal and armillary
    spin = t * 90
    obox(s, Ry(spin * .6), C, (-1.5, -2, -1.5), (1.5, 2, 1.5), asm, AT.uv('crystal'), bright=True)
    ring(s, Rx(70) @ Rz(spin), C, 5.0, asm, AT.uv('band')); ring(s, Rz(70) @ Rx(-spin * 1.3), C, 4.0, asm, AT.uv('rim'))
    obox(s, np.eye(3), np.zeros(3), (15.5, 7, 15.5), (16.5, 9.5, 16.5), arm, T('rod'))                     # the crystal's stem
    cx = 16 + 9 * math.sin(t)                                                                              # gantry
    part(s, (cx - 4, 28, 3), (cx + 4, 33, 29), arm, 'beam_top')
    part(s, (cx - 3.5, 24, 12.5), (cx + 3.5, 30, 19.5), arm, 'knuckle')
    drop = 3 + 3 * max(0, math.sin(t * 2))
    part(s, (cx - .5, 23 - drop, 15.5), (cx + .5, 24, 16.5), arm, 'rod'); part(s, (cx - 3, 18 - drop, 13), (cx + 3, 23 - drop, 19), arm, 'lens')
    for side in (-1, 1): part(s, (cx - 3, 12.5 - drop, 16 + side * 2.2 - 1), (cx + 3, 18 - drop, 16 + side * 2.2 + 1), arm, 'jaw')
    icons = [s.tex('aof_industry:item/' + n) for n in ('iron_plate', 'emberbrass_gear', 'emberbrass_plate')] + [s.tex('minecraft:item/redstone'), s.tex('minecraft:item/iron_ingot'), s.tex('aof_industry:item/steel_plate')]
    for i, ic in enumerate(icons):
        a = t * .6 + i * math.pi / 3; item(s, ic, (16 + 10.5 * math.cos(a), 10 + 0.8 * math.sin(a * 2 + i), 16 + 10.5 * math.sin(a)), 2.4, -math.degrees(a) + 90)
    item(s, icons[1], (cx, 11 - drop, 16), 2.0, 30)                                                        # one in the claw
    part(s, (4, 5, 0.5), (28, 30, 1.5), glass)
    part(s, (32, 6, 12), (33, 12, 18), arm, 'gauge')
    return s.image()

if len(sys.argv) > 4 and sys.argv[4] == 'magic':
    o = Image.new('RGB', (1800, 700), (139, 139, 139)); o.paste(magic(0.5), (0, 10)); o.paste(magic(2.0, yaw=-40), (900, 10)); o.save(OUT)
    c = magic(1.2, 18, (900, 700), (16, 14, 16), 25); c.save(OUT.replace('.png', '_close.png')); sys.exit()
if len(sys.argv) > 4 and sys.argv[4] == 'mixed':
    o = Image.new('RGB', (1800, 680), (139, 139, 139))
    o.paste(mixed(0.5), (0, 20)); o.paste(mixed(2.2), (900, 20)); o.save(OUT); sys.exit()
o = Image.new('RGB', (1800, 640), (139, 139, 139)); d = ImageDraw.Draw(o)
o.paste(gantry(0.6), (0, 30)); o.paste(cabinet(0.4), (900, 30))
d.text((20, 8), "A  Gantry Workbench  (3 wide, 1 deep, 2 tall)", fill=(20, 20, 20)); d.text((920, 8), "B  Clockwork Cabinet  (2 x 2, 2 tall)", fill=(20, 20, 20))
o.save(OUT)
