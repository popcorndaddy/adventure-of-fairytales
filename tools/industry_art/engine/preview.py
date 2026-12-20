"""python3 preview.py <assets> <vanilla textures> <out folder> [gif]"""
import math, os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview')
from zview import *
A, V, OUT = sys.argv[1:4]; M = A + '/models/block/'; R = {'aof_industry': A + '/textures', 'minecraft': V}; REF = 'aof_industry:block/ember_engine'
BRASS = (.95, .55, .24); SILVER = (.72, .8, .98)
def put(s, n, move=shift(0, 0, 0), rgb=None):
    if rgb is None: return s.model(M + n + '.json', A + '/models', move)
    keep = s.tex(REF); t = keep.copy(); t[..., :3] *= np.array(rgb); s.cache[REF] = t; s.model(M + n + '.json', A + '/models', move); s.cache[REF] = keep
def about(deg, cx, cy):
    c, n = math.cos(math.radians(deg)), math.sin(math.radians(deg))
    return lambda p: (cx + (p[0] - 8) * c - (p[1] - 8) * n, cy + (p[0] - 8) * n + (p[1] - 8) * c, p[2])
def link(a, b, dz=0):
    """the rod, stretched from a to b"""
    L = math.hypot(b[0] - a[0], b[1] - a[1]); ux, uy = (b[0] - a[0]) / L, (b[1] - a[1]) / L
    return lambda p: (a[0] + ux * p[1] * L + uy * (p[0] - 8), a[1] + uy * p[1] * L - ux * (p[0] - 8), p[2] + dz)
def engine(s, o=shift(0, 0, 0), a=20, lit=True, fuel=1):
    put(s, 'ember_engine', o)
    if fuel: put(s, 'ember_engine_' + ('embers' if lit else 'coal'), o)
    cx, cy = 5.2, 8.0; th = math.radians(a); pin = (cx - 2.6 * math.sin(th), cy + 2.6 * math.cos(th))
    tilt = -11 * math.cos(th) * -1; k = math.radians(-tilt); px, py = 9.5, 14.4
    left = (px - 5.6 * math.cos(k), py - 5.6 * math.sin(k)); right = (px + 3.6 * math.cos(k), py + 3.6 * math.sin(k))
    put(s, 'ember_engine_wheel', chain(about(a, cx, cy), o)); put(s, 'ember_engine_rod', chain(link(pin, left, -.7), o)); put(s, 'ember_engine_rod', chain(link((right[0], 9.5), right, .6), o))
    put(s, 'ember_engine_beam', chain(lambda p: (8 + (p[0] - 8) * .86 - 1.0, p[1], p[2]), about(-tilt, px, py), o))
def press(s, o=shift(0, 0, 0), shape=None, metal=None, rgb=BRASS, drop=0, tier='', wheel=True):
    put(s, tier + 'mechanical_press', o); put(s, 'mechanical_press_head', chain(shift(0, -drop, 0), o)); put(s, 'mechanical_press_wheel', o) if wheel else None
    if shape: put(s, 'press_shape_' + shape, o)
    if metal == 'ingot': put(s, 'press_ingot', chain(shift(0, 1 if shape else 0, 0), o), rgb)
    elif metal == 'plate': put(s, 'press_plate', o, rgb)
    elif metal: put(s, 'press_metal_' + metal, o, rgb)
if __name__ == '__main__':
    W = Image.new('RGB', (1620, 1200), (139, 139, 139))
    for i, (y, p) in enumerate(((12, 12), (35, 25), (62, 22))): s = Scene(R, 20, (540, 560), (8, 8.5, 8), y, p); engine(s, a=20 + 50 * i, lit=i > 0); W.paste(s.image(), (540 * i, 0))
    for i, (sh, me, c, d) in enumerate(((None, 'ingot', BRASS, 0), (None, 'plate', BRASS, 0), ('gear', None, BRASS, 0), ('gear', 'gear', BRASS, 0), ('wire', 'wire', SILVER, 0))):
        s = Scene(R, 15, (324, 420), (8, 8.5, 8), 28, 33); press(s, shape=sh, metal=me, rgb=c, drop=d); W.paste(s.image(), (324 * i, 560))
    W.crop((0, 0, 1620, 985)).save(OUT + '/press_engine.png')
    T = Image.new('RGB', (1720, 900), (139, 139, 139))
    for i, t in enumerate(('', 'iron_', 'emberbrass_', 'moonsilver_')): s = Scene(R, 17, (430, 470), (8, 8.5, 8), 30, 28); press(s, tier=t, metal='plate', rgb=(BRASS, (.8, .8, .82), BRASS, SILVER)[i]); T.paste(s.image(), (430 * i, 0))
    s = Scene(R, 12, (430, 430), (8, 12, 8), 32, 22); press(s, shape='gear', metal='gear', wheel=False)          # the crank turns the screw
    up = lambda p: (p[0], 16 + 16 - p[2], p[1]); put(s, 'hand_crank', up); put(s, 'hand_crank_arm', up); T.paste(s.image(), (0, 470))
    s = Scene(R, 11, (430, 430), (8, 15, 8), 32, 18); press(s, metal='plate', wheel=False)                           # a belt's pulley on top
    put(s, 'belt_bracket_top', lambda p: (p[0], 26 + 8 - p[2], p[1])); put(s, 'belt_pulley', shift(0, 18, 0)); T.paste(s.image(), (430, 470))
    for i, n in enumerate(('wire_shape', 'moonsilver_wire', 'moonsilver_spool', 'moonsilver_spring', 'gear_shape')): im = Image.open(f'{A}/textures/item/{n}.png').convert('RGBA'); b = im.resize((160, 160), 0); T.paste(b, (880 + 168 * i, 520), b); b = im.resize((48, 48), 0); T.paste(b, (936 + 168 * i, 720), b)
    T.save(OUT + '/press_tiers.png')
    if len(sys.argv) > 4:
        fr = []; ease = lambda u: u * u * (3 - 2 * u)
        def stroke(i):                                  # 0 to 1: how far down. Lift a little, drive, hold, rise
            if i < 5: return -.06 * ease(i / 5)
            if i < 9: return -.06 + 1.06 * ((i - 5) / 4) ** 2
            if i < 13: return 1
            return 1 - ease(min(1, (i - 13) / 10))
        for k, (shape, done, floor) in enumerate(((None, 'plate', 5.5), ('gear', 'gear', 6.05))):
            for i in range(40):
                F = Image.new('RGB', (1000, 480), (139, 139, 139))
                s = Scene(R, 17, (500, 480), (8, 8.5, 8), 32, 22); engine(s, a=(i + 40 * k) * 9); F.paste(s.image(), (0, 0))
                c = i - 8; m = None if i < 3 or i > 36 else done if c >= 9 else 'ingot'
                s = Scene(R, 17, (500, 480), (8, 8.5, 8), 28, 32); press(s, shape=shape, metal=m, drop=(stroke(c) if c >= 0 else 0) * (10 - floor)); F.paste(s.image(), (500, 0)); fr.append(F.quantize(160))
        fr[0].save(OUT + '/press_engine_moving.gif', save_all=True, append_images=fr[1:], duration=80, loop=0)
