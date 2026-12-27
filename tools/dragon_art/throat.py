"""Glowing throat (owner, 26 Dec: fire and lightning dragons glow through the neck and jaw before and while they breathe).
A full-bright layer on the underside of the neck, jaw and chin, softer up the neck's sides; 8 frames of slow flicker
moving up toward the mouth. Drawn in game with its strength following the breath. python3 throat.py <iaf dir> <out dir>"""
import os, sys, json, zipfile
import numpy as np
from PIL import Image
from tbl_render import load, walk

KINDS = {'firedragon': ((150, 30, 4), (255, 150, 40), (255, 230, 150)), 'lightningdragon': ((40, 80, 200), (120, 200, 255), (235, 250, 255))}
BASE = {'firedragon': 'red', 'lightningdragon': 'electric'}
THROAT = ('Neck1', 'Neck2', 'Neck3', 'Jaw', 'Head', 'HeadFront')

def mask(tbl, shape):
    """Texture pixels of the throat: undersides fully, sides fading upward. Also each pixel's place along the neck (0 chest .. 1 chin)."""
    d, cubes = load(tbl); k = shape[1] / d['textureWidth']
    m = np.zeros(shape, np.float32); along = np.zeros(shape, np.float32)
    order = {n: i / (len(THROAT) - 1) for i, n in enumerate(THROAT)}
    def go(cs):
        for c in cs:
            if c['name'] in THROAT:
                w, h, dd = c['dimensions']; u, v = c['txOffset']; a = order[c['name']]
                def rect(x, y, fw, fh, vals):
                    x0, y0 = int(x * k), int(y * k); x1, y1 = int((x + fw) * k), int((y + fh) * k)
                    if x1 > x0 and y1 > y0:
                        m[y0:y1, x0:x1] = np.maximum(m[y0:y1, x0:x1], vals(y1 - y0, x1 - x0)); along[y0:y1, x0:x1] = a
                if c['name'] != 'Head' and c['name'] != 'HeadFront' or True:
                    rect(u + dd + w, v, w, dd, lambda H, W: np.ones((H, W)))                        # underside
                for sx in (u, u + dd + w):                                                       # the two sides, brighter low down
                    rect(sx, v + dd, dd, h, lambda H, W: np.repeat(np.linspace(0, .75, H)[:, None] ** 1.5, W, 1))
                rect(u + dd, v + dd, w, h, lambda H, W: np.repeat(np.linspace(0, .5, H)[:, None] ** 2, W, 1) * (c['name'] == 'Jaw'))
            go(c.get('children', []))
    go(cubes)
    if 'Head' in THROAT: pass
    return m, along

def build(iaf, out):
    os.makedirs(out, exist_ok=True)
    for folder, cols in KINDS.items():
        tex = np.asarray(Image.open(f'{iaf}/textures/models/{folder}/{BASE[folder]}_4.png').convert('RGBA')).astype(np.float32)
        tbl = f'{iaf}/models/tabula/{folder}/{folder}_base_male.tbl'
        m, along = mask(tbl, tex.shape[:2]); m[tex[..., 3] < 8] = 0
        yy, xx = np.mgrid[0:m.shape[0], 0:m.shape[1]]
        lum = tex[..., :3].mean(-1) / 255
        for f in range(8):
            T = 2 * np.pi * f / 8
            flick = .75 + .25 * np.sin(along * 7 - T + np.sin(xx * .3 + yy * .2) * .8)            # waves of heat rising to the mouth
            rel = (lum - lum[m > 0].min()) / max(1e-3, np.ptp(lum[m > 0])) if (m > 0).any() else lum
            i = np.clip(m * flick * (.4 + .6 * np.clip(1 - rel, 0, 1) ** 1.4), 0, 1)                        # brightest between the scales
            c0, c1, c2 = (np.array(c, np.float32) for c in cols)
            col = np.where(i[..., None] < .5, c0 + (c1 - c0) * (i[..., None] * 2), c1 + (c2 - c1) * (i[..., None] * 2 - 1))
            g = np.zeros(tex.shape, np.float32); g[..., :3] = col; g[..., 3] = 235 * i
            Image.fromarray(np.clip(g, 0, 255).astype(np.uint8)).save(f'{out}/{folder}_throat_{f}.png')

if __name__ == '__main__':
    build(sys.argv[1], sys.argv[2])
