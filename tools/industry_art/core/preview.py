"""Previews of the Rune Core (asleep and awake) and the Wisp Lantern, rendered from the real model files with zview.
    python3 preview.py <assets dir written by models.py> <out dir>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview')
import zview as Z

A = sys.argv[1] if len(sys.argv) > 1 else ''; OUT = sys.argv[2] if len(sys.argv) > 2 else ''; MB = A + '/models/block'
ROOTS = {'aof_industry': A + '/textures', 'minecraft': '/tmp/vanilla/tex'}

def circle(r):
    pts, x, y, d = set(), r, 0, 1 - r
    while x >= y:
        for a, b in ((x, y), (y, x), (-x, y), (-y, x), (x, -y), (y, -x), (-x, -y), (-y, -x)): pts.add((a, b))
        y += 1
        if d < 0: d += 2 * y + 1
        else: x -= 1; d += 2 * (y - x) + 1
    return pts

def floor_tex(lit):
    """The circle cut into the 5x5 floor (80 x 80 px, one per model pixel): a double outer ring, a glyph at each of the eight
    points, an inner ring, and four spokes out to the pylons. Asleep it's cut dark violet; awake it's lit."""
    T = np.zeros((80, 80, 4), np.float32)
    dim, mid, hot = (62, 44, 102), (154, 114, 224), (226, 208, 255)
    def put(x, y, c):
        if 0 <= x < 80 and 0 <= y < 80: T[y, x] = (*c, 255)
    for r, c in ((35, mid), (32, mid), (14, mid)):
        for (x, y) in circle(r): put(40 + x - (x < 0), 40 + y - (y < 0), (hot if lit and r == 35 else mid) if lit else dim)
    for k in range(4):                                                     # spokes to the corners (the pylons)
        sx, sy = (1, 1) if k == 0 else (-1, 1) if k == 1 else (1, -1) if k == 2 else (-1, -1)
        for t in range(11, 26): put(40 + sx * t - (sx < 0), 40 + sy * t - (sy < 0), mid if lit else dim)
    G = ["#...#", ".#.#.", "..#..", ".#.#.", "#.#.#"]
    for k in range(8):                                                     # a glyph between the two outer rings at each point
        a = math.radians(k * 45 + 22.5); gx, gy = int(round(40 + 25 * math.cos(a))) - 2, int(round(40 + 25 * math.sin(a))) - 2
        for j, row in enumerate(G):
            for i, ch in enumerate(row):
                if ch == '#': put(gx + i, gy + j, hot if lit else dim)
    return T

def core_scene(awake, t=0.0, size=(980, 860), scale=7.0):
    S = Z.Scene(ROOTS, scale=scale, size=size, centre=(40, 40, 40), yaw=35, pitch=28)
    for bx in range(5):
        for bz in range(5):
            S.model(f'{MB}/core_flagstone.json', MB, move=Z.shift(bx * 16, 0, bz * 16))
    ft = floor_tex(awake)
    S.face(((0, 16.03, 0), (80, 16.03, 0), (0, 16.03, 80)), ft, (0, 0, 16, 16), 0, 1.0)
    S.model(f'{MB}/rune_core.json', MB, move=Z.shift(32, 16, 32))
    for bx, bz in ((0, 0), (4, 0), (0, 4), (4, 4)):
        S.model(f'{MB}/core_pylon.json', MB, move=Z.shift(bx * 16, 16, bz * 16))
        lift = 22 + (1.2 * math.sin(t * 0.08 + bx) if awake else 0) if awake else 16.5
        spin = t * 2.0 if awake else 45
        S.model(f'{MB}/core_crystal_small.json', MB, move=Z.chain(Z.rot_y(spin), Z.shift(bx * 16, 16 + lift - 8 + 6, bz * 16)) if awake
                else Z.chain(Z.rot_y(spin), Z.shift(bx * 16, 16 + 12, bz * 16)))
    if awake:
        cy = 16 + 16 + 18                                                     # the Core crystal floats about 1.4 blocks over its block
        bob = 1.0 * math.sin(t * 0.06)
        S.model(f'{MB}/core_crystal.json', MB, move=Z.chain(Z.rot_y(t * 1.5), Z.shift(32, cy - 8 + bob, 32)))
        # an armillary: each ring spins in its own plane; the inner one stands nearly upright, the middle one leans the other way,
        # the outer one lies almost flat, and their tilts drift slowly so the sphere never looks fixed
        for n, (ax, tilt, spd, ph) in enumerate((('x', 64, 2.2, 0), ('z', -48, -1.4, 30), ('x', 12, 0.6, 60))):
            def mv(p, n=n, ax=ax, tilt=tilt, spd=spd, ph=ph):
                p = Z.rot_y(ph + spd * t)(p)
                a = math.radians(tilt + 6 * math.sin(t * 0.03 + n * 2))
                if ax == 'x':
                    y, z = p[1] - 8, p[2] - 8; p = (p[0], 8 + y * math.cos(a) - z * math.sin(a), 8 + y * math.sin(a) + z * math.cos(a))
                else:
                    x, y = p[0] - 8, p[1] - 8; p = (8 + x * math.cos(a) - y * math.sin(a), 8 + x * math.sin(a) + y * math.cos(a), p[2])
                return (p[0] + 32, p[1] + cy - 8 + bob * .6, p[2] + 32)
            S.model(f'{MB}/core_ring_{n}_lit.json', MB, move=mv)
    else:                                                                     # asleep: the rings lie folded on the floor round the Core
        for n in range(3):
            S.model(f'{MB}/core_ring_{n}.json', MB, move=Z.chain(Z.rot_y(n * 11), Z.shift(32, 16 + 0.6 - 8 + 8.5 - 8, 32)))
        S.model(f'{MB}/core_crystal.json', MB, move=Z.chain(Z.rot_y(45), Z.shift(32, 16 + 16 + 4 - 8 + 6, 32)))
    return S

def label(im, text, xy=(12, None)):
    d = ImageDraw.Draw(im); y = xy[1] if xy[1] is not None else im.height - 24
    d.text((xy[0], y), text, fill=(30, 30, 30))
    return im

def lantern_scene(model, size=(300, 360), scale=16, night=False):
    S = Z.Scene(ROOTS, scale=scale, size=size, centre=(8, 9, 8), yaw=35, pitch=24)
    S.model(f'{MB}/{model}.json', MB)
    y = (2 if 'hanging' in model else 0) + 4.5                              # the middle of the glass
    S.model(f'{MB}/wisp.json', MB, move=Z.shift(0, y - 8, 0))
    halo(S, (8, y, 8), 3.2)
    return S

def halo(S, c, r):
    """The soft glow the renderer draws round the wisp (a camera-facing sprite), so the preview shows it as the game will."""
    n = 32; yy, xx = np.mgrid[0:n, 0:n]; d = np.hypot(xx - n / 2 + .5, yy - n / 2 + .5) / (n / 2)
    T = np.zeros((n, n, 4), np.float32); T[..., 0], T[..., 1], T[..., 2] = 214, 190, 255
    T[..., 3] = np.clip((1 - d) ** 2 * 200, 0, 200)
    c = np.array(c, float); R, U = S.r * r, S.u * r
    S.face((tuple(c - R + U), tuple(c + R + U), tuple(c - R - U)), T, (0, 0, 16, 16), 0, 1.0)

if __name__ == '__main__':
  os.makedirs(OUT, exist_ok=True)
  a = label(core_scene(False).image(), "Asleep: rings lie on the floor, crystals rest")
  b = label(core_scene(True, t=20).image(), "Awake: crystals float, three rings turn, the circle lights")
  sheet = Image.new('RGB', (a.width * 2, a.height), (139, 139, 139)); sheet.paste(a, (0, 0)); sheet.paste(b, (a.width, 0))
  sheet.save(OUT + '/ch12_rune_core.png')
  frames = [core_scene(True, t=t, size=(700, 640), scale=5.2).image() for t in range(0, 120, 4)]
  frames[0].save(OUT + '/ch12_rune_core_idle.gif', save_all=True, append_images=frames[1:], duration=80, loop=0)
  L = [lantern_scene('wisp_lantern').image(), lantern_scene('wisp_lantern_hanging').image()]
  ls = Image.new('RGB', (sum(i.width for i in L) + 20, L[0].height + 30), (139, 139, 139)); x = 0
  for i, t in zip(L, ("Wisp Lantern, standing", "hanging")): ls.paste(i, (x, 0)); ImageDraw.Draw(ls).text((x + 10, L[0].height + 6), t, fill=(30, 30, 30)); x += i.width + 20
  ls.save(OUT + '/ch12_wisp_lantern.png')
  print('ok')
