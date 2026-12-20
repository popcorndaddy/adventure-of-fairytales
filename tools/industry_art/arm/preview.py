"""Transfer Arm preview: a GIF of one cycle at game speed (half-tick frames) and a contact sheet every 3 ticks.
python3 preview.py <assets/aof_industry> <vanilla textures> <out folder>     (vanilla textures: keep the output outside the repo)"""
import math, os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); sys.path.insert(0, H)
import numpy as np
from PIL import Image, ImageDraw
from zview import Scene, corners, default_uv
import arm
A, VAN, OUT = sys.argv[1:4]
R = {'aof_industry': A + '/textures', 'minecraft': VAN}

def Rx(d):
    a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def Rz(d):
    a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
def Ry(d):
    a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def box(s, M, o, lo, hi, tex, full=False):
    """A box given in a part's own frame, turned by M and moved to o."""
    for f in ('up', 'down', 'north', 'south', 'east', 'west'):
        cs = [M @ np.array(c, float) + o for c in corners(f, lo, hi)]
        n = np.cross(cs[1] - cs[0], cs[2] - cs[0]); n = -n / (np.linalg.norm(n) + 1e-9)
        ax = int(np.argmax(np.abs(n))); sh = (.6, 1 if n[1] > 0 else .5, .8)[ax]
        a = [v % 16 for v in lo]; uv = (0, 0, 16, 16) if full and f in ('east', 'west') else default_uv(f, a, [a[i] + hi[i] - lo[i] for i in range(3)])
        s.face(cs, tex, uv, 0, sh)

def along(a, b):
    """A frame whose -z runs from a to b (for rods)."""
    z = -(b - a) / np.linalg.norm(b - a); up = np.array([0, 1.0, 0]) if abs(z[1]) < .95 else np.array([1.0, 0, 0])
    x = np.cross(up, z); x /= np.linalg.norm(x); y = np.cross(z, x)
    return np.stack([x, y, z], axis=1)

def draw_arm(s, at, p, T, item=None):
    """The arm at block `at` (pixels of its corner), facing north at yaw 0. Steampunk: blackened iron, tarnished bronze, gears."""
    o = np.array(at, float); C = o + np.array([8, 0, 8])
    box(s, np.eye(3), o, (1.5, 0, 1.5), (14.5, 1.5, 14.5), T['iron'])                 # heavy foot
    box(s, np.eye(3), o, (3, 1.5, 3), (13, 2.5, 13), T['bronze'])                     # bronze ring it turns on
    Y = Ry(-p['yaw'])
    box(s, Y, C, (-4, 2.5, -4), (4, 5.5, 4), T['iron'])                               # turret
    box(s, Y, C, (-3, 3, 4), (3, 7, 7), T['iron']); box(s, Y, C, (-3.2, 5.5, 4.2), (3.2, 6.3, 7.2), T['bronze'])   # counterweight behind, banded
    box(s, Y, C, (-4.5, 5, -1.75), (-3, 9.5, 1.75), T['iron']); box(s, Y, C, (3, 5, -1.75), (4.5, 9.5, 1.75), T['iron'])   # shoulder cheeks
    S = C + Y @ np.array([0, arm.SH[1] + 0.5, 0])
    for side in (-1, 1):                                                              # a gear on each cheek, turning with the shoulder
        G = Y @ Rx(p['shoulder'] * 2)
        box(s, G, S + Y @ np.array([side * 4.9, 0, 0]), (-0.4, -3.2, -3.2), (0.4, 3.2, 3.2), T['gear'], True)
    U = Y @ Rx(p['shoulder'])
    box(s, U, S, (-1.75, -1.75, -arm.UPPER), (1.75, 1.75, 1), T['bronze'])
    a0 = C + Y @ np.array([0, 5.5, 2.5]); a1 = S + U @ np.array([0, -1.75, -4.5])    # piston from the turret to the upper arm
    mid = a0 + (a1 - a0) * 0.55; Pm = along(a0, a1)
    box(s, Pm, a0, (-0.9, -0.9, -np.linalg.norm(mid - a0)), (0.9, 0.9, 0), T['bronze'])
    box(s, Pm, a0, (-0.45, -0.45, -np.linalg.norm(a1 - a0)), (0.45, 0.45, 0), T['iron'])
    E = S + U @ np.array([0, 0, -arm.UPPER])
    box(s, U, E, (-2.25, -1.5, -1.5), (2.25, 1.5, 1.5), T['iron'])
    for side in (-1, 1): box(s, Y @ Rx(p['elbow'] * 2), E + Y @ np.array([side * 2.5, 0, 0]), (-0.3, -1.8, -1.8), (0.3, 1.8, 1.8), T['gear'], True)
    F = Y @ Rx(p['elbow'])
    box(s, F, E, (-1.25, -1.25, -arm.FORE), (1.25, 1.25, 0.5), T['bronze'])
    W = E + F @ np.array([0, 0, -arm.FORE])
    box(s, Y, W, (-1.75, -1.75, -1.75), (1.75, 0.75, 1.75), T['iron'])
    for side in (-1, 1):                                                              # the claw: two jaws that swing apart sideways
        G = Y @ Rz(-side * p['fingers'])
        pin = W + Y @ np.array([side * 1.1, -1.75, 0])
        box(s, G, pin, (-0.6 if side > 0 else -0.6, -arm.HAND, -1.1), (0.6, 0, 1.1), T['iron'])
        box(s, G, pin, (-0.6 - side * 1.3, -arm.HAND - 1.2, -1.1), (0.6 - side * 0.2, -arm.HAND, 1.1), T['bronze'])   # bronze tip, turned in
    if item is not None and p['holding']:
        c = W + Y @ np.array([0, -1.75 - arm.HAND - 0.2, 0]); k = 2.4; d = Y @ np.array([0, 0, k]); u = np.array([0, k, 0])
        s.face((c - d + u, c + d + u, c - d - u), item, (0, 0, 16, 16), 0, 1.0); s.face((c + d + u, c - d + u, c + d - u), item, (0, 0, 16, 16), 0, 1.0)

def cube(s, lo, hi, tex, top=None):
    for f in ('up', 'north', 'east', 'south', 'west'):
        a = [v % 16 for v in lo]; s.face(corners(f, lo, hi), top if f == 'up' and top is not None else tex, default_uv(f, a, [a[i] + hi[i] - lo[i] for i in range(3)]), 0, {'up': 1, 'north': .8, 'south': .8, 'east': .6, 'west': .6}[f])

def frame(t, size=(560, 460), scale=11, centre=(8, 10, 8), yaw=38, barrel=True):
    s = Scene(R, scale, size, centre, yaw, 24)
    T = {k: s.tex(v) for k, v in dict(iron='aof_industry:block/transfer_arm_iron', bronze='aof_industry:block/transfer_arm_bronze',
                                         gear='aof_industry:block/transfer_arm_gear', belt_frame='aof_industry:block/conveyor_frame').items()}
    if barrel: cube(s, (1, 0, 17), (15, 14, 31), s.tex('minecraft:block/barrel_side'), s.tex('minecraft:block/barrel_top'))    # what it takes from, behind
    cube(s, (0, 0, -16), (16, 6, 0), T['belt_frame'], s.tex('aof_industry:block/conveyor_belt'))                          # stand-in for a belt in front
    cube(s, (-16, -16, -16), (32, 0, 32), s.tex('minecraft:block/stone'))
    p = arm.pose(t); draw_arm(s, (0, 0, 0), p, T, s.tex('minecraft:item/raw_iron'))
    if t >= 38.5: c = (8, 7, -8); k = 3.2; s.face(((c[0] - k, c[1] + 2 * k, c[2]), (c[0] + k, c[1] + 2 * k, c[2]), (c[0] - k, c[1], c[2])), s.tex('minecraft:item/raw_iron'), (0, 0, 16, 16), 0, 1)
    return s.image()

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    fr = [frame(t / 2) for t in range(arm.CYCLE * 2)]
    q = [f.convert('RGB').quantize(128) for f in fr]; q[0].save(OUT + '/transfer_arm.gif', save_all=True, append_images=q[1:], duration=25, loop=0)
    picks = list(range(0, arm.CYCLE, 3)); cols = 5; w, h = 280, 230
    sheet = Image.new('RGB', (cols * w, math.ceil(len(picks) / cols) * h), (139, 139, 139)); d = ImageDraw.Draw(sheet)
    for i, t in enumerate(picks):
        im = frame(t).resize((w, int(w * 460 / 560))); sheet.paste(im, ((i % cols) * w, (i // cols) * h)); d.text(((i % cols) * w + 6, (i // cols) * h + 4), f"tick {t}", fill=(20, 20, 20))
    sheet.save(OUT + '/transfer_arm_sheet.png')
    # the claw up close from the front as it comes down, lets go and opens wide (ticks 32-42, then 0-6), slowed to half speed
    ts = [t / 4 for t in range(128, 168)] + [t / 4 for t in range(0, 24)]
    cl = [frame(t, (420, 360), 20, (8, 12, -3), 30, barrel=False).convert('RGB').quantize(128) for t in ts]
    cl[0].save(OUT + '/transfer_arm_claw.gif', save_all=True, append_images=cl[1:], duration=25, loop=0)
