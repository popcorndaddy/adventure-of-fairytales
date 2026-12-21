"""The Assembler preview animation: the approved fresh design (3 long, 1 deep, 2 tall) moved by motion.py, at game speed.
python3 anim.py <assets/aof_industry> <vanilla textures> <out folder>      (uses vanilla textures: keep the output outside the repo)"""
import math, os, sys, importlib.util
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); sys.path.insert(0, H + '/../arm')
import numpy as np
from PIL import Image, ImageDraw
from zview import Scene, corners
import textures as TX
def load_from(path):
    sp = importlib.util.spec_from_file_location(os.path.basename(path)[:-3] + 'x', path); m = importlib.util.module_from_spec(sp); sp.loader.exec_module(m); return m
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

MEDIEVAL = os.environ.get('PALETTE') == 'medieval'                        # owner, 20 Dec 20:26: this design, the new palette
if MEDIEVAL:
    MD = load_from(H + '/../assembler_medieval/textures.py')
    MAPU = {'base_side': 'stone', 'cylinder': 'brass', 'fore_side': 'iron', 'pipe': 'copper', 'rod': 'iron', 'turret_side': 'stone',
            'turret_top': 'stone', 'band': 'iron'}
    MAPQ = {'band': 'brass', 'copper': 'copper', 'crystal': 'amethyst', 'plate': 'altar_top', 'rim': 'iron'}
    MAPF = {'back': 'stone', 'beam_side': 'wood', 'beam_top': 'wood', 'wall': 'stone'}
def frame(t, scale=13, size=(1000, 720), centre=(24, 17, 8), yaw=22, pitch=16, p=None, stack=0, ptime=None):
    """stack: items already in the dome (drawn as a small pile with its count); ptime: time used for drifting things."""
    p = p or MO.pose(t)
    s = Scene(R, scale, size, centre, yaw, pitch)
    arm, asm, frm, glass = (s.tex('aof_industry:block/' + n) for n in ('transfer_arm', 'assembler', 'assembler_frame')), None, None, None
    arm, asm, frm = [s.tex('aof_industry:block/' + n) for n in ('transfer_arm', 'assembler', 'assembler_frame')]
    glass = s.tex('minecraft:block/glass'); U, Q, F = TX.uv, AT.uv, FT.uv
    if MEDIEVAL:
        arm = asm = frm = s.tex('aof_industry:block/assembler_medieval')
        U = lambda n: MD.uv(MAPU[n]); Q = lambda n: MD.uv(MAPQ[n]); F = lambda n: MD.uv(MAPF[n])
    box(s, (-16, -1, -16), (64, 0, 32), s.tex('minecraft:block/stone_bricks'), (0, 0, 16, 16))
    box(s, (0, 0, 0), (48, 3, 16), arm, U('base_side')); box(s, (0.5, 3, 0.5), (47.5, 4, 15.5), frm, F('beam_top'))
    # boiler (swells a touch on the wind-up)
    box(s, (1, 4, 1), (15, 6, 15), arm, U('turret_side'))
    sw = p['swell']; cylinder(s, (8, 8), 6 * sw, 6, 16.5, asm, Q('copper'), 16, True); cylinder(s, (8, 8), 6 * sw, 16.5, 27, asm, Q('copper'), 16, True)
    for y in (9, 16, 23): cylinder(s, (8, 8), 6.4 * sw, y, y + 1.2, arm, U('band'))
    box(s, (3, 27, 3), (13, 29, 13), arm, U('turret_top'))
    for x in (5, 11): box(s, (x - 1.2, 29, 9.8), (x + 1.2, 38, 12.2), arm, U('fore_side')); box(s, (x - 1.6, 38, 9.4), (x + 1.6, 39, 12.6), arm, U('band'))
    box(s, (14, 18, 6.5), (17, 21, 9.5), arm, U('pipe'))
    if MEDIEVAL:
        box(s, (6.8, 8, 1.2), (9.2, 24, 2.6), asm, MD.uv('flask'), light=1.0); box(s, (6.4, 7.4, 1), (9.6, 8, 2.8), asm, MD.uv('brass')); box(s, (6.4, 24, 1), (9.6, 24.6, 2.8), asm, MD.uv('brass'))
    smoke = s.tex('preview:particle/green_smoke' if MEDIEVAL else 'preview:particle/puff')        # stands in for Minecraft's own smoke particles
    for k in range(4):                                                     # puffs drifting up from the stacks
        age = (t - 30) if 30 <= t < 48 else (t if t < 14 else None)
        if age is None: break
        y = 40 + age * 0.9 + k * 2.2; x = (5 if k % 2 else 11) + math.sin(age * .3 + k) * 1.2; kk = 1.2 + age * 0.12
        item(s, smoke, (x, y, 11), kk, 20 + k * 40)
    # chamber: side walls, back, plate, crystal and rings, ingredients
    box(s, (16, 4, 1), (17, 28, 15), frm, F('wall'))
    box(s, (31, 4, 1), (32, 28, 15), frm, F('wall'))
    box(s, (17, 4, 14), (31, 28, 15.5), frm, F('back'))
    if MEDIEVAL:                                                            # one carved rune strip on each outer chamber wall
        box(s, (15.8, 9, 6), (16, 23, 10), asm, MD.uv('rune'), light=.95); box(s, (32, 9, 6), (32.2, 23, 10), asm, MD.uv('rune'), light=.95)
    g = p['glow']
    box(s, (20, 4, 4), (28, 5.5, 12), arm, U('cylinder')); box(s, (20.5, 5.5, 4.5), (27.5, 6, 11.5), asm, Q('plate'), light=.55 + .45 * g)
    C = np.array([24, 15 + p['bob'], 8.0]); fl = p['flare']; a = p['rings']
    box(s, (-1.2 * fl, -1.8 * fl, -1.2 * fl), (1.2 * fl, 1.8 * fl, 1.2 * fl), asm, Q('crystal'), Ry(a * .3), C, light=.6 + .4 * g)
    ring(s, Rx(70) @ Rz(a), C, 4.0, asm, Q('band')); ring(s, Rz(70) @ Rx(-a * 1.3), C, 3.2, asm, Q('rim'))
    box(s, (23.6, 6, 7.6), (24.4, 11, 8.4), arm, U('rod'))
    icons = [s.tex('aof_industry:item/' + n) for n in ('iron_plate', 'emberbrass_gear', 'emberbrass_plate')] + [s.tex('minecraft:item/redstone')]
    if p['pull'] > 0:
        pl = p['pull']
        for i, ic in enumerate(icons):
            ang = t * .1 + pl * 3 + i * math.pi / 2; r = 5.5 * (1 - pl); y = 10 + 5 * pl + .5 * math.sin(t * .2 + i)
            item(s, ic, (24 + r * math.cos(ang), y, 8 + r * .9 * math.sin(ang)), 1.6 * (1 - .7 * pl ** 3), math.degrees(-ang) + 90)
    result = s.tex('aof_industry:item/transfer_arm') if False else None
    RES = Image.open(sys.argv[4]).convert('RGBA') if len(sys.argv) > 4 else None
    spark = s.tex('preview:particle/spark')                                 # stands in for the game's purple particles
    def swirl(cx, cy, cz, strength, wind, phase):
        if strength <= 0: return
        for arm_ in range(3):
            for k in range(7):
                f = k / 6; r = (1 - wind * .7) * (1.4 + 4.8 * f); ang = phase + arm_ * 2.094 + f * (2.6 + 2 * wind)
                item(s, spark, (cx + r * math.cos(ang), cy + (f - .5) * 3 * (1 - wind * .6), cz + r * .8 * math.sin(ang)), (.8 + .5 * (1 - f)) * strength, 0)
    res = icons[1]
    if p['here'] > 0: item(s, res, (24, 20.5 + p['bob'], 6.5), 2.4 * p['here'], p['here_spin'])
    swirl(24, 20.5, 7, p['swirl_here'], p['wind_here'], t * .35)
    if p['flash'] > 0: box(s, (-1.4, -2, -1.4), (1.4, 2, 1.4), asm, Q('crystal'), Ry(a), C, light=1.0)
    # dome end: base, pedestal, open glass dome, valve wheel
    box(s, (33, 4, 1), (47, 10, 15), arm, U('turret_side')); box(s, (36, 10, 4), (44, 11, 12), arm, U('turret_top'))
    if stack > 0 and p.get('stack', 1) > 0:                                # the dome's pile, shrinking into the swirl when sent home
        k = p.get('stack', 1)
        for j in range(min(3, stack)): item(s, res, (40 + (j - 1) * 1.1, 13 + j * .6, 8 - j * .4), 2.0 * k, 15 + j * 40)
    if p['there'] > 0: item(s, res, (40, 15.2 if stack else 14, 8), 2.2 * p['there'], p['there_spin'])
    swirl(40, 14.5, 8, p['swirl_there'], p['wind_there'], -t * .35)
    cylinder(s, (40, 8), 3.8, 11, 19, glass, (0, 0, 16, 16), seg=10); box(s, (36, 19, 4), (44, 20.5, 12), arm, U('turret_top')); box(s, (39, 20.5, 7), (41, 22.5, 9), arm, U('band'))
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
    picks = [0, 10, 22, 31, 36, 41, 45, 49, 53, 58, 66, 76]; cols = 4; w, h = 450, 280
    sheet = Image.new('RGB', (cols * w, math.ceil(len(picks) / cols) * h), (139, 139, 139)); dr = ImageDraw.Draw(sheet)
    for i, t in enumerate(picks): sheet.paste(fr[t * 2].resize((w, h)), ((i % cols) * w, (i // cols) * h)); dr.text(((i % cols) * w + 6, (i // cols) * h + 4), f"tick {t}", fill=(20, 20, 20))
    sheet.save(OUT + '/assembler_sheet.png')
    frame(40, 15).save(OUT + '/assembler_swirl.png')
