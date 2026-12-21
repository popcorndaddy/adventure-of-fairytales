"""The Assembler preview animation: the approved fresh design (3 long, 1 deep, 2 tall) moved by motion.py, at game speed.
python3 anim.py <assets/aof_industry> <vanilla textures> <out folder>      (uses vanilla textures: keep the output outside the repo)"""
import math, os, sys, importlib.util
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); sys.path.insert(0, H + '/../arm')
import numpy as np
from PIL import Image, ImageDraw
from zview import Scene, corners
import textures as TX
def load(n):
    sp = importlib.util.spec_from_file_location(n, f'{H}/{n}.py'); m = importlib.util.module_from_spec(sp); sp.loader.exec_module(m); return m
AT, FT, MO = load('textures'), load('frame_textures'), load('motion')
A, V, OUT = sys.argv[1:4]
R = {'aof_industry': A + '/textures', 'minecraft': V, 'preview': '/tmp/asmprev'}
def Rx(d): a = math.radians(d); c, s_ = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s_], [0, s_, c]])
def Ry(d): a = math.radians(d); c, s_ = math.cos(a), math.sin(a); return np.array([[c, 0, s_], [0, 1, 0], [-s_, 0, c]])
def Rz(d): a = math.radians(d); c, s_ = math.cos(a), math.sin(a); return np.array([[c, -s_, 0], [s_, c, 0], [0, 0, 1]])
def box(s, lo, hi, tex, uv, M=np.eye(3), o=np.zeros(3), light=None, faces=None):
    for f in ('up', 'down', 'north', 'south', 'east', 'west'):
        u = (faces or {}).get(f, uv)
        cs = [M @ np.array(c, float) + o for c in corners(f, lo, hi)]
        n = np.cross(cs[1] - cs[0], cs[2] - cs[0]); n = -n / (np.linalg.norm(n) + 1e-9); ax = int(np.argmax(np.abs(n)))
        s.face(cs, tex, u, 0, light if light is not None else (.6, 1 if n[1] > 0 else .5, .8)[ax])
def cylinder(s, c, r, y0, y1, tex, uv, seg=12, wrap=False):
    for k in range(seg):
        a = 360 * k / seg; w = 2 * math.pi * r / seg * 1.05
        u = uv if not wrap else (uv[0] + (uv[2] - uv[0]) * (k % 4) / 4, uv[1], uv[0] + (uv[2] - uv[0]) * (k % 4 + 1) / 4, uv[3])
        box(s, (r - 1, y0, -w / 2), (r, y1, w / 2), tex, u, Ry(-a), np.array([c[0], 0, c[1]]))
def ring(s, M, o, r, tex, uv, seg=18, w=0.7, t=1.0, light=None):
    for k in range(seg):
        a = 2 * math.pi * k / seg; L = 2 * math.pi * r / seg * 1.08
        box(s, (r - w / 2, -t / 2, -L / 2), (r + w / 2, t / 2, L / 2), tex, uv, M @ Ry(-math.degrees(a)), o, light)
def item(s, tex, c, k=2.0, spin=0, tilt=0):
    M = Ry(spin) @ Rx(tilt); d = M @ np.array([k, 0, 0]); u = M @ np.array([0, k, 0]); c = np.array(c, float)
    s.face((c - d + u, c + d + u, c - d - u), tex, (0, 0, 16, 16), 0, 1.0); s.face((c + d + u, c - d + u, c + d - u), tex, (0, 0, 16, 16), 0, 1.0)

def frame(t, scale=13, size=(1000, 720), centre=(24, 17, 8), yaw=22, pitch=16):
    p = MO.pose(t)
    s = Scene(R, scale, size, centre, yaw, pitch)
    arm, asm, frm, glass = (s.tex('aof_industry:block/' + n) for n in ('transfer_arm', 'assembler', 'assembler_frame')), None, None, None
    arm, asm, frm = [s.tex('aof_industry:block/' + n) for n in ('transfer_arm', 'assembler', 'assembler_frame')]
    glass = s.tex('minecraft:block/glass'); U, Q, F = TX.uv, AT.uv, FT.uv
    box(s, (-16, -1, -16), (64, 0, 32), s.tex('minecraft:block/stone_bricks'), (0, 0, 16, 16))
    box(s, (0, 0, 0), (48, 3, 16), arm, U('base_side')); box(s, (0.5, 3, 0.5), (47.5, 4, 15.5), frm, F('beam_top'))
    # boiler (swells a touch on the wind-up)
    box(s, (1, 4, 1), (15, 6, 15), arm, U('turret_side'))
    sw = p['swell']; cylinder(s, (8, 8), 6 * sw, 6, 16.5, asm, Q('copper'), 16, True); cylinder(s, (8, 8), 6 * sw, 16.5, 27, asm, Q('copper'), 16, True)
    for y in (9, 16, 23): cylinder(s, (8, 8), 6.4 * sw, y, y + 1.2, arm, U('band'))
    box(s, (3, 27, 3), (13, 29, 13), arm, U('turret_top'))
    for x in (5, 11): box(s, (x - 1.2, 29, 9.8), (x + 1.2, 38, 12.2), arm, U('fore_side')); box(s, (x - 1.6, 38, 9.4), (x + 1.6, 39, 12.6), arm, U('band'))
    box(s, (14, 18, 6.5), (17, 21, 9.5), arm, U('pipe'))
    smoke = s.tex('preview:particle/puff')        # stands in for Minecraft's own smoke particles
    for k in range(4):                                                     # puffs drifting up from the stacks
        age = (t - 30) if 30 <= t < 48 else (t if t < 14 else None)
        if age is None: break
        y = 40 + age * 0.9 + k * 2.2; x = (5 if k % 2 else 11) + math.sin(age * .3 + k) * 1.2; kk = 1.2 + age * 0.12
        item(s, smoke, (x, y, 11), kk, 20 + k * 40)
    # chamber: side walls, back, plate, crystal and rings, ingredients
    box(s, (16, 4, 1), (17, 28, 15), frm, F('wall'))
    box(s, (31, 4, 1), (32, 19, 15), frm, F('wall'))                          # the dome side: a slot up top lets the claw through
    box(s, (31, 19, 1), (32, 28, 4), frm, F('wall')); box(s, (31, 19, 12), (32, 28, 15), frm, F('wall'))
    box(s, (17, 4, 14), (31, 28, 15.5), frm, F('back'))
    g = p['glow']
    box(s, (20, 4, 4), (28, 5.5, 12), arm, U('cylinder')); box(s, (20.5, 5.5, 4.5), (27.5, 6, 11.5), asm, Q('plate'), light=.55 + .45 * g)
    C = np.array([24, 15 + p['bob'], 8.0]); fl = p['flare']; a = p['rings']
    box(s, (-1.2 * fl, -1.8 * fl, -1.2 * fl), (1.2 * fl, 1.8 * fl, 1.2 * fl), asm, Q('crystal'), Ry(a * .3), C, light=.6 + .4 * g)
    ring(s, Rx(70) @ Rz(a), C, 4.0, asm, Q('band')); ring(s, Rz(70) @ Rx(-a * 1.3), C, 3.2, asm, Q('rim'))
    box(s, (23.6, 6, 7.6), (24.4, 11, 8.4), arm, U('rod'))
    icons = [s.tex('aof_industry:item/' + n) for n in ('iron_plate', 'emberbrass_gear', 'emberbrass_plate')] + [s.tex('minecraft:item/redstone')]
    if t < 31:
        pl = p['pull']
        for i, ic in enumerate(icons):
            ang = t * .1 + pl * 3 + i * math.pi / 2; r = 5.5 * (1 - pl); y = 10 + 5 * pl + .5 * math.sin(t * .2 + i)
            item(s, ic, (24 + r * math.cos(ang), y, 8 + r * .9 * math.sin(ang)), 1.6 * (1 - .7 * pl ** 3), math.degrees(-ang) + 90)
    result = s.tex('aof_industry:item/transfer_arm') if False else None
    RES = Image.open(sys.argv[4]).convert('RGBA') if len(sys.argv) > 4 else None
    # claw from the beam
    x, d, j = p['claw_x'], p['claw_drop'], p['jaws']; top = 29.5
    box(s, (x - 3, top - 2.5, 5.5), (x + 3, top, 10.5), arm, U('knuckle'))
    box(s, (x - .5, top - d, 7.5), (x + .5, top - 2.5, 8.5), arm, U('rod'))
    hy = top - d
    box(s, (x - 2.2, hy - 3.5, 5.8), (x + 2.2, hy, 10.2), arm, U('lens'))
    for sd in (-1, 1):                                                       # jaws hinged left and right, so the front shows what they hold
        G = Rz(sd * j); o = np.array([x + sd * 2.0, hy - 3.5, 8])
        box(s, (-.7, -3.8, -2.2), (.7, 0, 2.2), arm, U('jaw'), G, o, faces={'north': U('jaw'), 'south': U('jaw')})
    rt = s.tex('aof_industry:item/emberbrass_gear') if RES is None else None
    if p['result']:
        if t < 41: item(s, icons[1] if RES is None else rt, (24, 13.5 + p['bob'], 8), 2.2, t * 4)
        else: item(s, icons[1], (x, hy - 5.6, 7.2), 2.0, 0, p['swing'])
    # dome end: base, pedestal, open glass dome, valve wheel
    box(s, (33, 4, 1), (47, 10, 15), arm, U('turret_side')); box(s, (36, 10, 4), (44, 11, 12), arm, U('turret_top'))
    if p['on_dome'] or t >= 67: item(s, icons[1], (40, 13.2, 8), 2.2, 20)
    cylinder(s, (40, 8), 3.8, 11, 19, glass, (0, 0, 16, 16), seg=10); ring(s, np.eye(3), np.array([40, 19.3, 8]), 3.6, arm, U('cylinder'), seg=12, w=.8, t=.8)
    box(s, (40, 6, 16), (41, 7, 17), arm, U('rod')); ring(s, Rx(90), np.array([40.5, 7, 17.2]), 2.2, arm, U('cylinder'), seg=12, w=.8, t=.8)
    box(s, (44, 10, 6), (47, 30, 10), arm, U('fore_side')); box(s, (43.5, 28, 5.5), (47.5, 30, 10.5), arm, U('band'))
    # roof over the chamber and the ridge beam (drawn last so the claw sits inside it)
    box(s, (15, 28, 1), (33, 29, 15), frm, F('beam_top'))
    box(s, (14, 30, 5), (48, 33, 11), frm, F('beam_side'), faces={'up': F('beam_top'), 'down': F('beam_top')})
    box(s, (17, 4, 0.5), (31, 28, 1.3), glass, (0, 0, 16, 16))
    return s.image()

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    fr = [frame(t / 2, 12, (1000, 660), (24, 17, 8), 24, 16).convert('RGB') for t in range(MO.CYCLE * 2)]
    q = [f.quantize(200) for f in fr]; q[0].save(OUT + '/assembler_anim.gif', save_all=True, append_images=q[1:], duration=25, loop=0)
    picks = [0, 6, 16, 26, 32, 38, 43, 52, 63, 68, 75]; cols = 4; w, h = 450, 280
    sheet = Image.new('RGB', (cols * w, math.ceil(len(picks) / cols) * h), (139, 139, 139)); dr = ImageDraw.Draw(sheet)
    for i, t in enumerate(picks): sheet.paste(fr[t * 2].resize((w, h)), ((i % cols) * w, (i // cols) * h)); dr.text(((i % cols) * w + 6, (i // cols) * h + 4), f"tick {t}", fill=(20, 20, 20))
    sheet.save(OUT + '/assembler_sheet.png')
    frame(30.5, 15).save(OUT + '/assembler_flare.png')
