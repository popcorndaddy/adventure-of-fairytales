"""Look test for the conveyor belt (Ch 7, not built yet):  python3 preview.py <assets/aof_industry> <out folder> [one|gif] [colour set A-D]

Every block of belt is one curve from the edge it comes in by to the edge it leaves by. Belt, rails, slats and items all follow
that curve, and two neighbours always meet at the same height and angle, so no bend can show a gap or a kink."""
import math, os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/..'); sys.path.insert(0, H + '/../zview')
import numpy as np
from PIL import Image, ImageDraw
from hand import PAL
from zview import Scene
A, OUT = sys.argv[1:3]; TOP = 6; V = lambda *a: np.array(a, float)
def curve(p0, t0, p1, t1, n=48):
    k = np.linalg.norm(p1 - p0) * .55; u = np.linspace(0, 1, n + 1)[:, None]; a, b = p0 + t0 * k, p1 - t1 * k
    return (1 - u) ** 3 * p0 + 3 * (1 - u) ** 2 * u * a + 3 * (1 - u) * u * u * b + u ** 3 * p1
class Path:
    """Curves end to end, measured by length in pixels. side: which way is right, for each stretch."""
    def __init__(s, cells):
        P = [cells[0][0][:1]]; S = []
        for c, flat in cells: P.append(c[1:]); S += [flat] * (len(c) - 1)
        s.p = np.vstack(P); d = np.diff(s.p, axis=0); s.l = np.concatenate([[0], np.cumsum(np.linalg.norm(d, axis=1))]); s.t = d / np.linalg.norm(d, axis=1)[:, None]; s.w = S; s.len = s.l[-1]
    def at(s, x):
        x = min(max(x, 0), s.len - 1e-6); i = min(int(np.searchsorted(s.l, x, 'right')) - 1, len(s.t) - 1); p = s.p[i] + s.t[i] * (x - s.l[i])
        j = min(len(s.t) - 1, i + 1) if x - s.l[i] > (s.l[i + 1] - s.l[i]) / 2 else max(0, i - 1); t = s.t[i] + (s.t[j] - s.t[i]) * .5; t = t / np.linalg.norm(t)
        w = s.w[i] if s.w[i] is not None else np.cross(t, V(0, 1, 0)); w = w / np.linalg.norm(w); return p, t, w, np.cross(w, t)
# ---- the pieces. Cell (x, y, z) in blocks; d is the way it runs
D = {'s': V(0, 0, 1), 'w': V(-1, 0, 0), 'e': V(1, 0, 0)}; UP = V(0, 1, 0)
def mid(c): return V(c[0] * 16 + 8, c[1] * 16 + TOP, c[2] * 16 + 8)
def flat(c, d): v = D[d]; return curve(mid(c) - v * 8, v, mid(c) + v * 8, v), np.cross(v, UP)
def corner(c, a, b): return curve(mid(c) - D[a] * 8, D[a], mid(c) + D[b] * 8, D[b]), None
def slope(c, d, first, last):
    v = D[d]; k = (v + UP) / math.sqrt(2); return curve(mid(c) - v * 8, v if first else k, mid(c) + v * 8 + UP * 16, v if last else k), np.cross(v, UP)
def foot(c, d): v = D[d]; return curve(mid(c) - v * 8, v, V(*(mid(c)[[0]]), c[1] * 16 + 16, mid(c)[2]), UP), np.cross(v, UP)
def rise(c, d): m = mid(c); return curve(V(m[0], c[1] * 16, m[2]), UP, V(m[0], c[1] * 16 + 16, m[2]), UP), np.cross(D[d], UP)
def head(c, d): v = D[d]; m = mid(c); return curve(V(m[0], c[1] * 16, m[2]), UP, m + v * 8, v), np.cross(v, UP)
def quad(s, a, b, c, out, rgb, dim=1, e=None):
    if e is not None and np.abs(b + c - a - e).max() > .02: quad(s, e, c, b, out, rgb, dim)          # a bend: the far half has its own slant
    n = np.cross(b - a, c - a)
    if n @ out > 0: b, c = c, b                         # the renderer wants corners wound inwards
    o = out / np.linalg.norm(out); sh = o[0] ** 2 * .6 + o[2] ** 2 * .8 + o[1] ** 2 * (1 if o[1] > 0 else .5)
    t = np.zeros((16, 16, 4), np.float32); t[...] = (*rgb, 255); s.face((a, b, c), t, (0, 0, 16, 16), 0, sh * dim)
LEATHER = ["BCCBCCCBCCBB", "CDCCCDCCDCCB", "CCDCCCCDCCCB", "BCCCDCCCCCDB", "CDCCCCDCCCCB", "CCCDCCCCCDCB", "BCDCCCDCCCCB"]; SLAT = "afeffeefeedb"
# colour sets: the belt (5 tones, dark to light), the slats, the rails (light to dark) and their straps. Tones sit on the pack's own metals and woods
def tones(*h): return [tuple(int(x[i:i + 2], 16) for i in (0, 2, 4)) for x in h]
LOOKS = {
 'A': dict(belt=tones('26272c', '2f3036', '393a41', '45464d'), slat=tones('5a4029', '8e643c', 'a87a48', 'c0945c'), rail=tones('c0945c', 'a87a48', '8e643c', '74502e', '5a3a24'), strap=tones('9ea9b6', '788392', '5a6373', '424958')),          # charcoal belt, oak frame
 'B': dict(belt=tones('26272c', '2f3036', '393a41', '45464d'), slat=tones('4a4843', '7d7a73', '97948c', 'b4b1a8'), rail=tones('a9a39a', '8a857d', '6e6a64', '55524e', '3e3c3a'), strap=tones('e08a48', 'c06a30', '944c22', '6a3418')),          # charcoal belt, weathered iron, Emberbrass straps
 'C': dict(belt=tones('5c2226', '6e2a2d', '803436', '924242'), slat=tones('3a3c44', '5c6270', '788392', '9ea9b6'), rail=tones('6e5848', '5a463a', '48382f', '3a2c26', '2c211e'), strap=tones('e6c26a', 'c69a44', '96702e', '6a4c20')),          # deep red belt, dark oak, brass straps
 'D': dict(belt=tones('8c7a58', '9c8a66', 'ac9a74', 'bcaa84'), slat=tones('4a3222', '6a4a30', '825c3c', '9a7048'), rail=tones('8a6a4a', '745638', '60462e', '4c3624', '3a281c'), strap=tones('9ea9b6', '788392', '5a6373', '424958'))}          # canvas belt, spruce frame
LOOK = LOOKS['A']
def belt(s, path, shift, a=0, b=None, rails=(-1, 1)):
    """Leather with an oak slat every 8 pixels, between two oak rails with an iron strap now and then."""
    b = path.len if b is None else b; off = shift % 8; x = a
    cuts = [a] + [v for v in np.arange(math.floor(a) + off % 1, b, 1) if a < v < b] + [b]
    for x0, x1 in zip(cuts, cuts[1:]):
        p, t, w, n = path.at(x0); q, _, w2, n2 = path.at(x1); k = int(math.floor(((x0 + x1) / 2 - shift) % 8)); slat = k == 0
        for i in range(12):
            u0, u1 = i - 6, i - 5; c = LOOK['slat'][{'a': 0, 'b': 0, 'd': 1, 'e': 2, 'f': 3}[SLAT[i]]] if slat else LOOK['belt'][{'B': 0, 'C': 1, 'D': 3}[LEATHER[k - 1][i]]]; h = .9 if slat else 0
            quad(s, p + w * u0 + n * h, p + w * u1 + n * h, q + w2 * u0 + n2 * h, n, c, e=q + w2 * u1 + n2 * h)
        if slat: quad(s, p - w * 6, p + w * 6, p - w * 6 + n * .9, -t, LOOK['slat'][0]); quad(s, q - w2 * 6, q + w2 * 6, q - w2 * 6 + n2 * .9, t, LOOK['slat'][0])
    for x0, x1 in zip(*(lambda e: (e, e[1:]))(np.append(np.arange(a, b - .4, 1), b))):
        p, t, w, n = path.at(x0); q, _, w2, n2 = path.at(x1); k = int((x0 - a) % 16); iron = k in (7, 8)
        for sd in rails:
            o, o2, i, i2 = w * 7.5 * sd, w2 * 7.5 * sd, w * 6 * sd, w2 * 6 * sd; R = LOOK['strap' if iron else 'rail']; tone = (R[0], R[1], R[2]) if iron else (R[(0, 1, 2)[k % 3]], R[(1, 2, 1)[k % 3]], R[3])
            quad(s, p + i + n * 1.4, p + o + n * 1.4, q + i2 + n2 * 1.4, n, tone[0], e=q + o2 + n2 * 1.4); quad(s, p + i, p + i + n * 1.4, q + i2, -w * sd, tone[2], e=q + i2 + n2 * 1.4)
            for j, (lo, hi) in enumerate(((.2, 1.4), (-1.6, .2), (-3, -1.6))): quad(s, p + o + n * lo, p + o + n * hi, q + o2 + n2 * lo, w * sd, tone[1] if j == 0 else tone[2] if j == 1 else R[-1], e=q + o2 + n2 * hi)
def roller(s, path, x, way):
    p, t, w, n = path.at(x); out = t * way
    for i in range(15):
        u = i - 7.5; e = i in (0, 14)
        for j in range(3): quad(s, p + w * u - n * (j + 1), p + w * (u + 1) - n * (j + 1), p + w * u - n * j, out, LOOK['rail'][1 + j] if e else LOOK['strap'][j if i % 5 else j + 1])
def box(s, lo, hi, tones):
    (x0, y0, z0), (x1, y1, z1) = lo, hi; a = lambda *v: V(*v)
    quad(s, a(x0, y1, z0), a(x1, y1, z0), a(x0, y1, z1), UP, LOOK['rail'][tones[0]]); quad(s, a(x0, y0, z0), a(x1, y0, z0), a(x0, y1, z0), V(0, 0, -1), LOOK['rail'][tones[1]]); quad(s, a(x1, y0, z0), a(x1, y0, z1), a(x1, y1, z0), V(1, 0, 0), LOOK['rail'][tones[2]])
def feet(s, c):
    x, y, z = (v * 16 for v in c)
    for dx in (1, 13): box(s, (x + dx, y, z + 6), (x + dx + 2, y + 3, z + 10), (1, 2, 3))
ICON = {}
def item(s, path, x, name):
    """Lying on the belt, or resting on a slat where the belt stands up."""
    if name not in ICON: ICON[name] = np.asarray(Image.open(f'{A}/textures/item/{name}.png').convert('RGBA').crop((0, 0, 16, 16)))
    im = ICON[name]; p, t, w, n = path.at(x); p = p + n * 1.3; k = .56
    for lift, dim in ((0, .62), (.45, .8), (.9, 1)):
        for y in range(16):
            for c in range(16):
                if im[y, c, 3] < 128: continue
                a = p + n * lift + w * (8 - c - 1) * -k + t * (8 - y) * k; quad(s, a, a + w * k, a - t * k, n, tuple(int(v) for v in im[y, c, :3]), dim)
if __name__ == '__main__':
    start = [flat((0, 0, -1), 's'), flat((0, 0, 0), 's')]; Y = (0, 0, 1)
    left = Path(start + [corner(Y, 's', 'w'), corner((-1, 0, 1), 'w', 's'), slope((-1, 0, 2), 's', True, False), slope((-1, 1, 3), 's', False, True), flat((-1, 2, 4), 's'), flat((-1, 2, 5), 's')])
    right = Path(start + [corner(Y, 's', 'e'), corner((1, 0, 1), 'e', 's'), flat((1, 0, 2), 's'), foot((1, 0, 3), 's'), rise((1, 1, 3), 's'), head((1, 2, 3), 's'), flat((1, 2, 4), 's'), flat((1, 2, 5), 's')])
    size = (900, 720); cam = lambda: Scene({}, 8, size, (8, 20, 45), 52, 24); y0, y1 = 32, 32 + (left.l[48 * 3] - 32)
    def still(shift):
        s = cam(); inner = {id(left): 1, id(right): -1}
        for p in (left, right):
            if p is left: belt(s, p, shift, 0, y0)
            belt(s, p, shift, y0, y1, rails=(inner[id(p)] * (1 if p.at(y0 + 4)[2] @ (V(-1, 0, 0) if p is left else V(-1, 0, 0)) > 0 else -1),)); belt(s, p, shift, y1); roller(s, p, p.len, 1)
        roller(s, left, 0, -1)
        box(s, (4.5, 1, 31), (11.5, 8, 32), (1, 2, 3)); box(s, (6, 1, 29.5), (10, 8.6, 31), (0, 1, 2)); box(s, (7, 3, 28.2), (9, 9, 29.5), (0, 1, 2))       # the wedge that parts the two ways
        box(s, (0, 3, 31), (16, 7.4, 32), (1, 2, 3))
        for c in ((0, 0, -1), (0, 0, 0), Y, (-1, 0, 1), (1, 0, 1), (1, 0, 2)): feet(s, c)
        return s
    LOOK = LOOKS[sys.argv[4]] if len(sys.argv) > 4 else LOOK
    base = [still(i * 2) for i in range(4)]; frames = []; GAP = 44; names = ['raw_emberstone', 'emberbrass_ingot', 'moonsilver_ingot', 'emberbrass_gear']
    for f in range(88):
        b = base[f % 4]; s = cam(); s.img = b.img.copy(); s.z = b.z.copy()
        for k in range(-4, 10):
            x = f * 2 + (k - 4) * GAP * 1 + 2; p = left if k % 2 else right
            for p_len in (x,):
                if 5 < x < p.len - 5: item(s, p, x, names[k % 4])
        frames.append(s.image().convert('RGB'))
        if len(sys.argv) > 3 and sys.argv[3] == 'one': break
    frames[0].save(OUT + '/conveyor' + (sys.argv[4] if len(sys.argv) > 4 else '') + '.png')
    if len(frames) > 1: q = [f.quantize(96) for f in frames]; q[0].save(OUT + '/conveyor.gif', save_all=True, append_images=q[1:], duration=70, loop=0)
