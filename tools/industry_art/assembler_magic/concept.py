"""The Assembler, magical direction (owner, 20 Dec 20:11). 3 long, 1 deep, 2 tall, in pale marble, gold and moonsilver with
glowing essence: an essence well (left) under a floating prismatic spire, the open chamber (middle) with the rune disc, a big
prismatic crystal and its gold rune rings, and the output orb held in gold claws (right); a moonsilver arch joins spire to orb.
python3 concept.py <assets/aof_industry> <vanilla textures> <out png>"""
import math, os, sys, importlib.util
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview')
import numpy as np
from PIL import Image
from zview import Scene, corners
sp = importlib.util.spec_from_file_location('mt', H + '/textures.py'); MT = importlib.util.module_from_spec(sp); sp.loader.exec_module(MT)
A, V, OUT = sys.argv[1:4]
R = {'aof_industry': A + '/textures', 'minecraft': V, 'preview': '/tmp/asmprev'}
def Rx(d): a = math.radians(d); c, s_ = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s_], [0, s_, c]])
def Ry(d): a = math.radians(d); c, s_ = math.cos(a), math.sin(a); return np.array([[c, 0, s_], [0, 1, 0], [-s_, 0, c]])
def Rz(d): a = math.radians(d); c, s_ = math.cos(a), math.sin(a); return np.array([[c, -s_, 0], [s_, c, 0], [0, 0, 1]])
def box(s, lo, hi, tex, uv, M=np.eye(3), o=np.zeros(3), light=None, faces=None):
    for f in ('up', 'down', 'north', 'south', 'east', 'west'):
        cs = [M @ np.array(c, float) + o for c in corners(f, lo, hi)]
        n = np.cross(cs[1] - cs[0], cs[2] - cs[0]); n = -n / (np.linalg.norm(n) + 1e-9); ax = int(np.argmax(np.abs(n)))
        s.face(cs, tex, (faces or {}).get(f, uv), 0, light if light is not None else (.72, 1 if n[1] > 0 else .55, .86)[ax])
def cylinder(s, c, r, y0, y1, tex, uv, seg=14, light=None, th=1.0):
    for k in range(seg):
        a = 360 * k / seg; w = 2 * math.pi * r / seg * 1.06
        u = (uv[0] + (uv[2] - uv[0]) * (k % 4) / 4, uv[1], uv[0] + (uv[2] - uv[0]) * (k % 4 + 1) / 4, uv[3])
        box(s, (r - th, y0, -w / 2), (r, y1, w / 2), tex, u, Ry(-a), np.array([c[0], 0, c[1]]), light)
def ring(s, M, o, r, tex, uv, seg=20, w=0.8, t=0.9, light=None):
    for k in range(seg):
        a = 2 * math.pi * k / seg; L = 2 * math.pi * r / seg * 1.08
        box(s, (r - w / 2, -t / 2, -L / 2), (r + w / 2, t / 2, L / 2), tex, uv, M @ Ry(-math.degrees(a)), o, light)
def item(s, tex, c, k=2.0, spin=0):
    M = Ry(spin); d = M @ np.array([k, 0, 0]); u = np.array([0, k, 0]); c = np.array(c, float)
    s.face((c - d + u, c + d + u, c - d - u), tex, (0, 0, 16, 16), 0, 1.0); s.face((c + d + u, c - d + u, c + d - u), tex, (0, 0, 16, 16), 0, 1.0)

def scene(t, scale=13, size=(1000, 760), centre=(24, 19, 8), yaw=22, pitch=16):
    s = Scene(R, scale, size, centre, yaw, pitch)
    m = s.tex('aof_industry:block/assembler_arcane'); glass = s.tex('minecraft:block/glass'); U = MT.uv
    box(s, (-16, -1, -16), (64, 0, 32), s.tex('minecraft:block/polished_deepslate'), (0, 0, 16, 16))
    # plinth: marble, gold band, moonsilver lip
    box(s, (0, 0, 0), (48, 3, 16), m, U('marble')); box(s, (-.2, 2.2, -.2), (48.2, 3.4, 16.2), m, U('filigree'), faces={'up': U('trim')})
    # LEFT: the essence well
    box(s, (2, 3.4, 2), (14, 5, 14), m, U('marble')); box(s, (2.5, 5, 2.5), (13.5, 5.6, 13.5), m, U('trim'))
    cylinder(s, (8, 8), 3.8, 5.6, 22, m, U('essence'), light=1.0, th=1.2)
    cylinder(s, (8, 8), 4.6, 5.6, 22, glass, (0, 0, 16, 16), th=.3)
    for y in (5.6, 13.5): ring(s, np.eye(3), np.array([8, y, 8]), 4.9, m, U('filigree'), 18, 1.0, 1.2)
    box(s, (3, 22, 3), (13, 23.5, 13), m, U('marble'), faces={'north': U('filigree'), 'south': U('filigree'), 'east': U('filigree'), 'west': U('filigree')})
    for k in range(4):                                                      # gold crown prongs
        a = 45 + 90 * k; o = np.array([8, 23.5, 8]) + Ry(-a) @ np.array([3.5, 0, 0])
        box(s, (-.6, 0, -.6), (.6, 3.2, .6), m, U('filigree'), Rz(-12) if False else np.eye(3), o)
    sp_ = np.array([8, 30 + .6 * math.sin(t * .1), 8])
    box(s, (-1.8, -3, -1.8), (1.8, 3, 1.8), m, U('crystal'), Ry(t * 3), sp_, light=1.0)
    # MIDDLE: the chamber, open, marble pillars with gold, rune disc, big crystal and rings
    for x0 in (16, 30): box(s, (x0, 3.4, 1), (x0 + 2, 26, 15), m, U('marble'), faces={'north': U('trim'), 'south': U('trim')})
    for x0 in (16, 30): box(s, (x0 - .2, 24, .8), (x0 + 2.2, 25.2, 15.2), m, U('filigree'))
    box(s, (18, 3.4, 13), (30, 26, 15), m, U('marble'))                                         # back wall
    box(s, (19, 8, 12.9), (29, 9, 13), m, U('runes'), light=1.0); box(s, (19, 20, 12.9), (29, 21, 13), m, U('runes'), light=1.0)
    box(s, (15, 26, 0), (33, 28, 16), m, U('marble'), faces={'north': U('filigree'), 'south': U('filigree')})   # roof slab
    box(s, (18.5, 3.4, 2.5), (29.5, 4, 13.5), m, U('disc'), light=1.0)
    C = np.array([24, 15 + .5 * math.sin(t * .15), 8.0])
    box(s, (-2.2, -3.2, -2.2), (2.2, 3.2, 2.2), m, U('crystal'), Ry(t * 4), C, light=1.0)
    ring(s, Rx(68) @ Rz(t * 6), C, 5.0, m, U('runes'), light=1.0); ring(s, Rz(64) @ Rx(-t * 8), C, 4.0, m, U('trim'))
    box(s, (17.5, 4, 0.6), (30.5, 26, 1.2), glass, (0, 0, 16, 16))
    # RIGHT: the output orb in gold claws
    box(s, (35, 3.4, 3), (45, 6, 13), m, U('marble')); box(s, (36, 6, 4), (44, 7, 12), m, U('filigree'), faces={'up': U('trim')})
    O = np.array([40, 13, 8.0])
    for k in range(3):
        a = 90 * k + 30; base = np.array([40, 7, 8]) + Ry(-a) @ np.array([3.2, 0, 0])
        box(s, (-.6, 0, -.6), (.6, 6, .6), m, U('filigree'), Ry(-a) @ Rz(14), base)
    for k, (y, r) in enumerate(((9, 2.6), (10.5, 4.0), (12.5, 4.6), (14.5, 4.4), (16.5, 3.4), (18, 1.8))):
        cylinder(s, (40, 8), r, y - 1, y + .8, glass, (0, 0, 16, 16), seg=12, th=.3)
    item(s, s.tex('aof_industry:item/emberbrass_gear'), O + [0, .5, 0], 2.2, t * 6)
    # TOP: moonsilver arch from the spire's crown to the orb, runes drifting along it
    for k in range(22):
        f = k / 21; x = lerp(8, 40, f); y = 27 + 10 * math.sin(math.pi * f) + (2 if f < .15 or f > .85 else 0)
        box(s, (-1.1, -.7, -1.1), (1.1, .7, 1.1), m, U('trim'), Rz(math.degrees(math.atan(10 * math.pi / 32 * math.cos(math.pi * f)))), np.array([x, y, 8]))
    spark = s.tex('preview:particle/spark')
    for k in range(6):
        f = (k / 6 + t * .01) % 1; x = lerp(8, 40, f); y = 29 + 10 * math.sin(math.pi * f)
        item(s, spark, (x, y, 8), .8, 0)
    return s.image()
def lerp(a, b, k): return a + (b - a) * k
if __name__ == '__main__':
    o = Image.new('RGB', (2000, 760)); o.paste(scene(5), (0, 0)); o.paste(scene(25, yaw=-28), (1000, 0)); o.save(OUT)
