"""New Ice and Fire dragon skins (owner, 26 Dec 21:10-21:15). Each is a hand-picked colour ramp laid over one of
Ice and Fire's own dragon textures by brightness (so every scale, plate and membrane keeps their shading), plus an
optional glow layer drawn full-bright in game (lava cracks, aurora, storm veins). Every growth stage, sleeping and
eye texture. Reads Ice and Fire's textures from a folder you extract from its jar (not committed):
python3 skins.py <iceandfire textures/models dir> <out dir> [skin ...]"""
import os, sys, random
import numpy as np
from PIL import Image

# skin: (dragon folder, base colour to recolour, ramp from dark to light, glow kind, eye colour)
SKINS = {
    'obsidian':  ('firedragon', 'gray', [(9, 7, 13), (20, 16, 26), (32, 27, 42), (50, 43, 64), (74, 66, 94), (104, 96, 128)], 'lava', (255, 150, 50)),
    'sunforged': ('firedragon', 'gray', [(58, 30, 8), (112, 66, 16), (168, 112, 30), (214, 162, 58), (240, 204, 108), (255, 238, 170)], None, (255, 236, 150)),
    'aurora':    ('icedragon', 'white', [(140, 132, 170), (178, 172, 204), (206, 202, 226), (226, 224, 240), (240, 239, 249), (252, 252, 255)], 'aurora', (150, 255, 210)),
    'glacier':   ('icedragon', 'white', [(14, 58, 70), (26, 96, 108), (52, 140, 148), (100, 186, 188), (168, 224, 222), (222, 248, 246)], 'frost', (190, 250, 255)),
    'stormcloud':('lightningdragon', 'black', [(20, 23, 28), (34, 38, 46), (50, 56, 66), (70, 78, 90), (96, 104, 118), (132, 140, 154)], 'veins', (120, 210, 255)),
    'tempest':   ('lightningdragon', 'black', [(14, 8, 34), (26, 16, 58), (42, 28, 90), (64, 46, 126), (100, 82, 170), (168, 152, 224)], 'edges', (225, 190, 255)),
    'thunder':   ('lightningdragon', 'black', [(64, 44, 12), (110, 82, 26), (156, 124, 50), (196, 164, 82), (224, 198, 122), (244, 228, 172)], 'bolts', (255, 255, 230)),
}

def ramp(lum, stops):
    """Brightness 0..1 -> colour, smoothly through the stops."""
    stops = np.array(stops, np.float32); n = len(stops) - 1
    x = np.clip(lum, 0, 1) * n; i = np.clip(x.astype(int), 0, n - 1); f = (x - i)[..., None]
    return stops[i] * (1 - f) + stops[i + 1] * f

def stretch(lum, alpha):
    """Spread the base texture's own brightness over the whole ramp (its darkest 2% to brightest 2%)."""
    v = lum[alpha > 8]
    lo, hi = np.percentile(v, 2), np.percentile(v, 98)
    return np.clip((lum - lo) / max(1e-3, hi - lo), 0, 1)

def seams(lum, alpha):
    """Scale borders: pixels darker than their neighbours."""
    pad = np.pad(lum, 1, mode='edge')
    mean = sum(pad[1 + dy:1 + dy + lum.shape[0], 1 + dx:1 + dx + lum.shape[1]] for dy in (-1, 0, 1) for dx in (-1, 0, 1)) / 9
    return (lum < mean - .06) & (alpha > 8)

def bolts(solid, r, count):
    """Jagged, forking paths like lightning, kept inside solid parts of the texture."""
    h, w = solid.shape; m = np.zeros_like(solid); ys, xs = np.nonzero(solid)
    if len(ys) == 0: return m
    def walk(y, x, ang, steps, depth):
        for _ in range(steps):
            if not (0 <= y < h and 0 <= x < w) or not solid[int(y), int(x)]: return
            m[int(y), int(x)] = True
            if r.random() < .25: ang += r.choice([-.8, .8])                 # sharp kinks
            ang += r.normal(0, .15)
            y += np.sin(ang); x += np.cos(ang)
            if depth < 2 and r.random() < .05: walk(y, x, ang + r.choice([-1, 1]) * r.uniform(.5, 1.1), steps // 3, depth + 1)
    for _ in range(count):
        i = r.integers(len(ys)); walk(float(ys[i]), float(xs[i]), r.uniform(0, 6.283), int(r.integers(26, 70)), 0)
    return m

def glow_layer(kind, lum, alpha, seed):
    h, w = lum.shape; g = np.zeros((h, w, 4), np.float32); r = np.random.default_rng(seed)
    if kind is None: return None
    yy, xx = np.mgrid[0:h, 0:w]
    if kind == 'lava':                                   # whole runs of scale seams glow like cooling lava, in patches
        patch = (np.sin(xx * .045 + yy * .021) + np.sin(xx * .017 - yy * .052) + .6 * np.sin(xx * .11 + yy * .09)) > -.35
        solid = alpha > 8                                # not on thin parts (wing bones, toes): they'd read as neon tubes
        for _ in range(5):                               # the texture is drawn at twice Tabula's scale: 7 px is a thin part
            e = solid.copy()
            for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)): e &= np.roll(np.roll(solid, dy, 0), dx, 1)
            solid = e
        m = seams(lum, alpha) & patch & solid
        heat = np.sin(xx * .2 + yy * .13) * .5 + .5
        g[m, 0] = 255; g[m, 1] = (110 + 90 * heat)[m]; g[m, 2] = (20 + 30 * heat)[m]; g[m, 3] = 235
        near = np.zeros_like(m)                          # a dull red glow just around each crack
        for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)): near |= np.roll(np.roll(m, dy, 0), dx, 1)
        near &= ~m & (alpha > 8)
        g[near] = [190, 50, 10, 95]
    elif kind == 'aurora':                               # soft green-violet bands drifting across the scales
        a = np.zeros((h, w), np.float32)
        for k, (fx, fy, ph) in enumerate(((.05, .9, 0), (.037, 1.4, 2.1), (.061, .7, 4.0))):   # three thin ribbons, each wavering
            wave = np.sin(xx * fx + np.sin(yy * .045 + ph) * fy * 2 + ph)
            a = np.maximum(a, np.clip(1 - np.abs(wave) / .24, 0, 1) ** 1.2)
        m = (a > .05) & (alpha > 8)
        t = (np.sin(xx * .012 + yy * .02) * .5 + .5)[m]        # green fading to violet along each ribbon
        g[m, 0] = 80 + 130 * t; g[m, 1] = 250 - 110 * t; g[m, 2] = 180 + 75 * t
        g[m, 3] = 210 * a[m]
    elif kind == 'frost':                                # frost catching the light along the scale edges
        m = seams(lum, alpha) & (r.random((h, w)) < .07)
        g[m] = [225, 252, 255, 70]
    elif kind in ('veins', 'edges', 'bolts'):            # forked lightning across the scales, never straight lines
        core, halo, per = {'veins': ((150, 220, 255, 235), (60, 140, 255, 90), 300),
                           'edges': ((236, 210, 255, 200), (170, 110, 240, 80), 380),
                           'bolts': ((255, 255, 240, 240), (255, 220, 120, 90), 420)}[kind]
        solid = alpha > 8
        for _ in range(3):
            e = solid.copy()
            for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)): e &= np.roll(np.roll(solid, dy, 0), dx, 1)
            solid = e
        m = bolts(solid, r, max(4, int(solid.sum() / per)))
        near = np.zeros_like(m)
        for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)): near |= np.roll(np.roll(m, dy, 0), dx, 1)
        near &= ~m & (alpha > 8)
        g[near] = halo; g[m] = core
    return g

def recolour(src, stops):
    im = np.asarray(Image.open(src).convert('RGBA')).astype(np.float32)
    lum = (.299 * im[..., 0] + .587 * im[..., 1] + .114 * im[..., 2]) / 255
    a = im[..., 3]
    out = im.copy(); out[..., :3] = ramp(stretch(lum, a), stops)
    # horns, claws, spines and the mouth keep their own colours (warm, saturated pixels in every base)
    mx, mn = im[..., :3].max(-1), im[..., :3].min(-1)
    keep = ((mx - mn) / np.maximum(mx, 1) > .15) & (im[..., 0] - im[..., 2] > 15)
    out[keep] = im[keep]
    return out, stretch(lum, a), a

def eyes(src, colour):
    im = Image.open(src).convert('RGBA'); px = np.asarray(im).astype(np.float32)
    lum = px[..., :3].max(-1) / 255
    out = px.copy(); out[..., :3] = np.array(colour, np.float32) * np.clip(lum[..., None] * 1.2, 0, 1)
    return out

def build(src, out, names):
    for name in names:
        folder, base, stops, kind, eye = SKINS[name]
        d = os.path.join(out, folder); os.makedirs(d, exist_ok=True)
        for stage in range(1, 6):
            for suffix in ('', '_sleeping'):
                p = os.path.join(src, folder, f'{base}_{stage}{suffix}.png')
                if not os.path.exists(p): continue
                img, lum, a = recolour(p, stops)
                Image.fromarray(img.astype(np.uint8)).save(os.path.join(d, f'{name}_{stage}{suffix}.png'))
                g = glow_layer(kind, lum, a, hash((name, stage)) & 0xffff)
                if g is not None and suffix == '':
                    Image.fromarray(g.astype(np.uint8)).save(os.path.join(d, f'{name}_{stage}_glow.png'))
            pe = os.path.join(src, folder, f'{base}_{stage}_eyes.png')
            if os.path.exists(pe): Image.fromarray(eyes(pe, eye).astype(np.uint8)).save(os.path.join(d, f'{name}_{stage}_eyes.png'))

if __name__ == '__main__':
    build(sys.argv[1], sys.argv[2], sys.argv[3:] or list(SKINS))
