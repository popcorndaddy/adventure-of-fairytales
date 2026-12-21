"""The Assembler for the end of Stage II (art direction: docs/art/magic-direction.md): mostly dark rustic material with the first
taste of magic. 3 long, 1 deep, 2 tall. Left: a copper still with a coiled chimney breathing faint green smoke and a glowing green
flask. Middle: a carved, mossy stone arch behind glass, a violet rune in its keystone, an amethyst floating over a brass ring.
Right: the output jar, brass-capped, with a candle burning beside it. Dark aged-wood bench with iron straps on a stone foot.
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
        s.face(cs, tex, (faces or {}).get(f, uv), 0, light if light is not None else (.6, 1 if n[1] > 0 else .5, .8)[ax])
def cylinder(s, c, r, y0, y1, tex, uv, seg=14, light=None, th=1.0):
    for k in range(seg):
        a = 360 * k / seg; w = 2 * math.pi * r / seg * 1.06
        u = (uv[0] + (uv[2] - uv[0]) * (k % 4) / 4, uv[1], uv[0] + (uv[2] - uv[0]) * (k % 4 + 1) / 4, uv[3])
        box(s, (r - th, y0, -w / 2), (r, y1, w / 2), tex, u, Ry(-a), np.array([c[0], 0, c[1]]), light)
def bill(s, tex, c, k, spin=0, uv=(0, 0, 16, 16), kx=None):
    M = Ry(spin); d = M @ np.array([kx or k, 0, 0]); u = np.array([0, k, 0]); c = np.array(c, float)
    s.face((c - d + u, c + d + u, c - d - u), tex, uv, 0, 1.0); s.face((c + d + u, c - d + u, c + d - u), tex, uv, 0, 1.0)

def scene(t, scale=13, size=(1000, 760), centre=(24, 16, 8), yaw=24, pitch=16):
    s = Scene(R, scale, size, centre, yaw, pitch)
    m = s.tex('aof_industry:block/assembler_medieval'); glass = s.tex('minecraft:block/glass'); U = MT.uv
    box(s, (-16, -1, -16), (64, 0, 32), s.tex('minecraft:block/deepslate_tiles'), (0, 0, 16, 16))
    # stone foot, wooden bench with iron straps
    box(s, (0, 0, 0), (48, 2, 16), m, U('stone'))
    box(s, (1, 2, 1), (47, 9, 15), m, U('wood')); box(s, (0.5, 9, 0.5), (47.5, 10, 15.5), m, U('wood'))
    for x in (3, 15, 32, 44): box(s, (x, 2, .7), (x + 1.4, 9.5, 15.3), m, U('iron'))
    # LEFT: copper still, green flask, coiled chimney with faint green smoke
    cylinder(s, (8, 8), 5, 10, 16, m, U('copper'), th=1.2); box(s, (3.5, 16, 3.5), (12.5, 17, 12.5), m, U('brass'))
    cylinder(s, (8, 7.5), 2.6, 17, 22.5, m, U('flask'), light=1.0, th=1.2); cylinder(s, (8, 7.5), 3.0, 17, 22.5, glass, (0, 0, 16, 16), th=.3)
    box(s, (7.2, 22.5, 6.7), (8.8, 25, 8.3), glass, (0, 0, 16, 16)); box(s, (7, 25, 6.5), (9, 26, 8.5), m, U('wood'))       # neck, cork
    for k in range(26):                                                    # the coil, winding up the back corner
        f = k / 25; ang = f * 5 * 2 * math.pi; y = 12 + f * 20
        box(s, (-.7, -.7, -.7), (.7, .7, .7), m, U('copper'), np.eye(3), np.array([3.5 + 1.6 * math.cos(ang), y, 12.5 + 1.6 * math.sin(ang)]))
    box(s, (2.6, 32, 11.6), (4.4, 33, 13.4), m, U('brass'))
    gs = s.tex('preview:particle/green_smoke')
    for k in range(4):
        age = (t * .5 + k * 6) % 24; bill(s, gs, (3.5 + math.sin(age * .3 + k) * 1.5, 34 + age * .5, 12.5), 1 + age * .08, 30 * k)
    # MIDDLE: carved stone arch behind glass, rune keystone, amethyst over a brass ring
    for x0 in (16, 29): box(s, (x0, 10, 1.5), (x0 + 3, 28, 14.5), m, U('stone'), faces={'north': U('rune')})
    box(s, (19, 10, 13), (29, 28, 14.5), m, U('stone'))
    box(s, (15.5, 28, 1), (32.5, 31, 15), m, U('stone')); box(s, (22.5, 27, .6), (25.5, 31.5, 1.4), m, U('rune'), light=.95)   # keystone
    cylinder(s, (24, 7.5), 3.5, 10, 11, m, U('brass'), th=1)
    C = np.array([24, 17.5 + .6 * math.sin(t * .15), 7.5])
    box(s, (-1.6, -2.4, -1.6), (1.6, 2.4, 1.6), m, U('amethyst'), Ry(t * 3), C, light=1.0)
    box(s, (19, 10, .9), (29, 28, 1.6), glass, (0, 0, 16, 16))
    # RIGHT: the output jar, brass cap, candle beside it
    cylinder(s, (40, 7.5), 3.6, 10, 18, glass, (0, 0, 16, 16), seg=12, th=.3); box(s, (36.5, 18, 4), (43.5, 19.2, 11), m, U('brass')); box(s, (39, 19.2, 6.5), (41, 20.5, 8.5), m, U('iron'))
    bill(s, s.tex('aof_industry:item/emberbrass_gear'), (40, 13, 7.5), 2.2, 25)
    box(s, (44.5, 10, 11), (46, 14, 12.5), s.tex('minecraft:block/white_wool'), (0, 0, 16, 16))   # candle (stand-in wax)
    bill(s, s.tex('preview:particle/candle_flame'), (45.25, 15, 11.75), .9, 10, kx=.7)
    return s.image()
if __name__ == '__main__':
    o = Image.new('RGB', (2000, 760)); o.paste(scene(4), (0, 0)); o.paste(scene(20, yaw=-26), (1000, 0)); o.save(OUT)
