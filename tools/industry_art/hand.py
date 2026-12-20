"""Shared parts for hand-drawn block models (docs/art/style-guide.md): the colours, packing pixel grids into one sheet, and
turning a part with its pixels. Every grid is drawn by hand in the script that uses this (wheel/, pipe/)."""
import json, os, sys
from PIL import Image

PAL = {  # one letter per tone, darkest first
    # dry timber (the Sorting Crate's warm oak, with deeper shadows)
    'a': (64, 41, 29), 'b': (90, 58, 36), 'c': (116, 78, 46), 'd': (142, 100, 60), 'e': (168, 122, 72), 'f': (192, 148, 92), 'g': (214, 174, 116),
    # wet timber
    'h': (44, 36, 36), 'i': (60, 48, 44), 'j': (80, 63, 54), 'k': (102, 81, 65), 'l': (126, 103, 82),
    # copper, then its green patina
    'm': (92, 46, 34), 'n': (134, 70, 44), 'o': (172, 98, 58), 'p': (204, 132, 80), 'q': (240, 190, 140),
    'r': (54, 98, 88), 's': (82, 138, 118), 't': (132, 182, 154),
    # iron
    '0': (30, 33, 43), '1': (46, 51, 64), '2': (66, 73, 88), '3': (90, 99, 115), '4': (120, 131, 146), '5': (158, 169, 182), '6': (208, 217, 225),
}
PAL.update({
    # leather, then glass (the pipe's window: mostly clear)
    'A': (58, 34, 26), 'B': (84, 50, 34), 'C': (112, 70, 44), 'D': (140, 92, 58), 'E': (170, 118, 76), 'F': (222, 190, 138),
    'u': (176, 208, 214), 'v': (206, 230, 232), 'w': (238, 248, 248),
    # the bands that show a pipe end's mode: orange for Output, blue for Import (the wrench's own colours)
    'G': (128, 60, 18), 'H': (194, 98, 26), 'I': (240, 146, 46), 'J': (255, 196, 110),
    'K': (28, 66, 124), 'L': (48, 106, 184), 'M': (76, 155, 232), 'N': (156, 208, 252),
})

def pack(G, size=64):
    """One sheet holding every grid, and each grid's place on it in Minecraft's 0-16 units. '.' is see-through."""
    for k, g in G.items(): assert len({len(r) for r in g}) == 1, k
    im = Image.new('RGBA', (size, size), (0, 0, 0, 0)); at = {}; x = y = h = 0
    for k in sorted(G, key=lambda k: (-len(G[k]), k)):
        g = G[k]; w = len(g[0])
        if x + w > size: x = 0; y += h + 1; h = 0
        for j, r in enumerate(g):
            for i, c in enumerate(r):
                if c != '.': im.putpixel((x + i, y + j), PAL[c] + (255,))
        at[k] = [v * 16 / size for v in (x, y, x + w, y + len(g))]; x += w + 1; h = max(h, len(g))
    assert y + h <= size, (y + h, size)
    return im, at

# ---- geometry. Parts are written for the 12 o'clock position, then turned in quarter turns (boxes) and 45s (rotation).
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), 'zview'))
from zview import corners, rot_z

NORMAL = {'north': (0, 0, -1), 'south': (0, 0, 1), 'east': (1, 0, 0), 'west': (-1, 0, 0), 'up': (0, 1, 0), 'down': (0, -1, 0)}
def near(a, b): return all(abs(x - y) < 1e-6 for x, y in zip(a, b))

def quarter(el, k):
    """The same element k quarter turns clockwise (seen from in front, the north), its pixels turning with it."""
    if k % 4 == 0: return el
    fr, to, faces = el; turn = rot_z(90 * k)
    p, q = turn(fr), turn(to)
    lo = [round(min(a, b), 4) for a, b in zip(p, q)]; hi = [round(max(a, b), 4) for a, b in zip(p, q)]
    out = {}
    for f, (tex, rot) in faces.items():
        n = rot_z(90 * k, 0, 0)(NORMAL[f])
        nf = next(g for g, v in NORMAL.items() if near(v, n))
        tl, tr, bl = (turn(c) for c in corners(f, fr, to))
        TL, TR, BL = corners(nf, lo, hi); BR = tuple(TR[i] + BL[i] - TL[i] for i in range(3))
        add = next(a for a, (c0, c1) in {0: (TL, TR), 90: (TR, BR), 180: (BR, BL), 270: (BL, TL)}.items() if near(c0, tl) and near(c1, tr))
        out[nf] = (tex, (rot + add) % 360)
    return lo, hi, out

def part(fr, to, **faces): return fr, to, {f: (t, 0) for f, t in faces.items()}

def model(els, at, texture, particle, display=None, turned=(), cutout=False):
    """els: (part, angle about z through the block's middle). Grids named in ``turned`` are drawn lengthways, so they get a
    quarter turn on the top and bottom."""
    out = []
    for (fr, to, faces), angle in els:
        e = {'from': list(fr), 'to': list(to)}
        if angle: e['rotation'] = {'origin': [8, 8, 8], 'axis': 'z', 'angle': angle}
        e['faces'] = {}
        for f, (t, r) in faces.items():
            if t in turned and f in ('up', 'down'): r = (r + 90) % 360
            e['faces'][f] = {'texture': '#s', 'uv': at[t], **({'rotation': r} if r else {})}
        out.append(e)
    m = {'parent': 'minecraft:block/block', 'textures': {'s': texture, 'particle': particle}, 'elements': out}
    if cutout: m['render_type'] = 'minecraft:cutout'
    if display: m['display'] = display
    return m

def save(path, d): json.dump(d, open(path, 'w'), separators=(',', ':'))
