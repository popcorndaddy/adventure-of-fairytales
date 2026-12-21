"""Assembler, fresh start (owner, 20 Dec 19:55): 3 long, 1 deep, 2 tall. No bars, no gauge; a new top and new sides.
Left: a riveted copper boiler standing the full height, with twin smokestacks; it powers the rest.
Middle: the working chamber behind a glass front: the rune plate, the focusing crystal in its armillary rings, the ingredients
floating round it. Right: a pedestal under a glass bell where the finished item comes to rest, and a brass valve wheel.
Top: a long bronze ridge beam the full length, the claw's carriage running inside it from chamber to bell.
python3 concept3.py <assets/aof_industry> <vanilla textures> <out png>"""
import math, os, sys, importlib.util
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); sys.path.insert(0, H + '/../arm')
import numpy as np
from PIL import Image
from zview import Scene, corners
import textures as TX
_sp = importlib.util.spec_from_file_location('asmtex', H + '/textures.py'); AT = importlib.util.module_from_spec(_sp); _sp.loader.exec_module(AT)
A, V, OUT = sys.argv[1:4]
R = {'aof_industry': A + '/textures', 'minecraft': V}
def Rx(d): a = math.radians(d); c, s_ = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s_], [0, s_, c]])
def Ry(d): a = math.radians(d); c, s_ = math.cos(a), math.sin(a); return np.array([[c, 0, s_], [0, 1, 0], [-s_, 0, c]])
def Rz(d): a = math.radians(d); c, s_ = math.cos(a), math.sin(a); return np.array([[c, -s_, 0], [s_, c, 0], [0, 0, 1]])
def box(s, lo, hi, tex, uv, M=np.eye(3), o=np.zeros(3), bright=False):
    for f in ('up', 'down', 'north', 'south', 'east', 'west'):
        cs = [M @ np.array(c, float) + o for c in corners(f, lo, hi)]
        n = np.cross(cs[1] - cs[0], cs[2] - cs[0]); n = -n / (np.linalg.norm(n) + 1e-9); ax = int(np.argmax(np.abs(n)))
        s.face(cs, tex, uv, 0, 1.0 if bright else (.6, 1 if n[1] > 0 else .5, .8)[ax])
def cylinder(s, c, r, y0, y1, tex, uv, seg=12, wrap=False):
    """An upright cylinder from flat staves round c; with wrap, the texture runs round it a slice per stave."""
    for k in range(seg):
        a = 360 * k / seg; w = 2 * math.pi * r / seg * 1.05
        u = uv if not wrap else (uv[0] + (uv[2] - uv[0]) * (k % 4) / 4, uv[1], uv[0] + (uv[2] - uv[0]) * (k % 4 + 1) / 4, uv[3])
        box(s, (r - 1, y0, -w / 2), (r, y1, w / 2), tex, u, Ry(-a), np.array([c[0], 0, c[1]]))
def ring(s, M, o, r, tex, uv, seg=18, w=0.7, t=1.0):
    for k in range(seg):
        a = 2 * math.pi * k / seg; L = 2 * math.pi * r / seg * 1.08
        box(s, (r - w / 2, -t / 2, -L / 2), (r + w / 2, t / 2, L / 2), tex, uv, M @ Ry(-math.degrees(a)), o)
def item(s, tex, c, k=2.0, spin=0):
    a = math.radians(spin); d = np.array([math.cos(a), 0, math.sin(a)]) * k; u = np.array([0, k, 0]); c = np.array(c, float)
    s.face((c - d + u, c + d + u, c - d - u), tex, (0, 0, 16, 16), 0, 1.0); s.face((c + d + u, c - d + u, c + d - u), tex, (0, 0, 16, 16), 0, 1.0)

def scene(t, scale=8.5, size=(1000, 620), centre=(24, 15, 8), yaw=28, pitch=20):
    s = Scene(R, scale, size, centre, yaw, pitch)
    arm, asm, glass = s.tex('aof_industry:block/transfer_arm'), s.tex('aof_industry:block/assembler'), s.tex('minecraft:block/glass')
    U = TX.uv; Q = AT.uv
    box(s, (-16, -1, -16), (64, 0, 32), s.tex('minecraft:block/stone_bricks'), (0, 0, 16, 16))
    # plinth the full length, bronze lip
    box(s, (0, 0, 0), (48, 3, 16), arm, U('base_side')); box(s, (0.5, 3, 0.5), (47.5, 4, 15.5), arm, U('beam_top'))
    # LEFT: the boiler
    box(s, (1, 4, 1), (15, 6, 15), arm, U('turret_side'))
    cylinder(s, (8, 8), 6, 6, 16.5, asm, Q('copper'), 16, True); cylinder(s, (8, 8), 6, 16.5, 27, asm, Q('copper'), 16, True)
    for y in (9, 16, 23): cylinder(s, (8, 8), 6.4, y, y + 1.2, arm, U('band'))
    box(s, (3, 27, 3), (13, 29, 13), arm, U('turret_top'))
    for x in (5, 11): box(s, (x - 1.2, 29, 9.8), (x + 1.2, 38, 12.2), arm, U('fore_side')); box(s, (x - 1.6, 38, 9.4), (x + 1.6, 39, 12.6), arm, U('band'))
    box(s, (14, 18, 6.5), (17, 21, 9.5), arm, U('pipe'))                                  # steam line into the chamber
    # MIDDLE: the chamber
    box(s, (16, 4, 14), (32, 28, 16), arm, U('fore_side'))                                # back wall
    box(s, (16, 4, 1), (17, 28, 15), arm, U('cheek')); box(s, (31, 4, 1), (32, 28, 15), arm, U('cheek'))
    box(s, (20, 4, 4), (28, 5.5, 12), arm, U('cylinder')); box(s, (20.5, 5.5, 4.5), (27.5, 6, 11.5), asm, Q('plate'), bright=True)
    C = np.array([24, 14, 8.0]); spin = t * 90
    box(s, (-1.2, -1.8, -1.2), (1.2, 1.8, 1.2), asm, Q('crystal'), Ry(spin * .6), C, bright=True)
    ring(s, Rx(70) @ Rz(spin), C, 4.0, asm, Q('band')); ring(s, Rz(70) @ Rx(-spin * 1.3), C, 3.2, asm, Q('rim'))
    box(s, (23.6, 6, 7.6), (24.4, 11, 8.4), arm, U('rod'))
    icons = [s.tex('aof_industry:item/' + n) for n in ('iron_plate', 'emberbrass_gear', 'emberbrass_plate')] + [s.tex('minecraft:item/redstone')]
    for i, ic in enumerate(icons):
        a = t * .8 + i * math.pi / 2; item(s, ic, (24 + 5.5 * math.cos(a), 10 + .6 * math.sin(a * 2 + i), 8 + 5.0 * math.sin(a)), 1.6, -math.degrees(a) + 90)
    box(s, (17, 4, 0.5), (31, 28, 1.3), glass, (0, 0, 16, 16))                            # glass front
    # RIGHT: the bell and the valve wheel
    box(s, (33, 4, 1), (47, 10, 15), arm, U('turret_side')); box(s, (36, 10, 4), (44, 11, 12), arm, U('turret_top'))
    for k in range(8): box(s, (39.5 - 3.6, 11, 7.6), (39.5 + 3.6, 11 + 9 - abs(k - 3.5) * 0 , 8.4), glass, (0, 0, 16, 16), Ry(22.5 * k), np.array([0, 0, 0]) * 0 + 0) if False else None
    cylinder(s, (40, 8), 3.8, 11, 19, glass, (0, 0, 16, 16), seg=10); box(s, (37, 19, 5), (43, 20.5, 11), glass, (0, 0, 16, 16)); box(s, (39.3, 20.5, 7.3), (40.7, 22, 8.7), arm, U('band'))
    item(s, s.tex('aof_industry:block/transfer_arm') if False else icons[1], (40, 14, 8), 2.2, 20)
    wheel = Rz(t * 60)
    box(s, (40, 6, 16), (41, 7, 17), arm, U('rod'))
    ring(s, Rx(90) @ Rz(0), np.array([40.5, 7, 17]), 2.2, arm, U('cylinder'), seg=12, w=.8, t=.8)
    box(s, (44, 10, 6), (47, 30, 10), arm, U('fore_side')); box(s, (43.5, 28, 5.5), (47.5, 30, 10.5), arm, U('band'))   # post holding the beam's far end
    # TOP: the ridge beam the full length, the claw's carriage inside it
    box(s, (15, 28, 1), (33, 30, 15), arm, U('turret_top'))
    box(s, (14, 30, 5), (48, 33, 11), arm, U('beam_side')); box(s, (14, 33, 6.5), (48, 34, 9.5), arm, U('beam_top'))
    box(s, (33, 10, 14), (47, 30, 16), arm, U('fore_side')) if False else None
    cx = 24 + 16 * (0.5 - 0.5 * math.cos(t))
    box(s, (cx - 3, 27, 5.5), (cx + 3, 30, 10.5), arm, U('knuckle'))
    drop = 4 + 3 * abs(math.sin(t))
    box(s, (cx - .5, 27 - drop, 7.5), (cx + .5, 27, 8.5), arm, U('rod')); box(s, (cx - 2.2, 23 - drop, 5.8), (cx + 2.2, 27 - drop, 10.2), arm, U('lens'))
    for sd in (-1, 1): box(s, (cx - 2.2, 18.5 - drop, 8 + sd * 1.7 - .8), (cx + 2.2, 23 - drop, 8 + sd * 1.7 + .8), arm, U('jaw'))
    return s.image()

o = Image.new('RGB', (2000, 620), (139, 139, 139)); o.paste(scene(0.6), (0, 0)); o.paste(scene(2.6, yaw=-30), (1000, 0)); o.save(OUT)
scene(1.2, 17, (1000, 760), (24, 15, 8), 18, 14).save(OUT.replace('.png', '_close.png'))
