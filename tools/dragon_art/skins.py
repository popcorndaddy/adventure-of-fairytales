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

def bolts(solid, r, count, kinks=.25):
    """Jagged, forking paths like lightning, kept inside solid parts of the texture."""
    h, w = solid.shape; m = np.zeros_like(solid); ys, xs = np.nonzero(solid)
    if len(ys) == 0: return m
    def walk(y, x, ang, steps, depth):
        for _ in range(steps):
            if not (0 <= y < h and 0 <= x < w) or not solid[int(y), int(x)]: return
            m[int(y), int(x)] = True
            if r.random() < kinks: ang += r.choice([-.8, .8])                # sharp kinks
            ang += r.normal(0, .15)
            y += np.sin(ang); x += np.cos(ang)
            if depth < 2 and r.random() < .05: walk(y, x, ang + r.choice([-1, 1]) * r.uniform(.5, 1.1), steps // 3, depth + 1)
    for _ in range(count):
        i = r.integers(len(ys)); walk(float(ys[i]), float(xs[i]), r.uniform(0, 6.283), int(r.integers(26, 70)), 0)
    return m

# where each kind of glow belongs, by body part (owner, 21:25: Obsidian was "crowded in the chest and face, but not the
# wings like it should"): wings and tail carry most of it, the head almost none, horns, teeth and claws none
PART_WEIGHT = [('membrane', 1.0), ('finger', .8), ('arm', .7), ('Tail', .6), ('Thigh', .4), ('Leg', .4), ('BodyLower', .22),
               ('BodyUpper', .1), ('Neck', .1), ('Club', .5), ('Jaw', .05), ('HeadFront', .05), ('Head', .08)]

def part_map(tbl, shape):
    """How much glow each texture pixel may carry, from which model part uses it."""
    import zipfile, json
    z = zipfile.ZipFile(tbl); d = json.loads(z.read('model.json'))
    k = shape[1] / d['textureWidth']; wmap = np.zeros(shape, np.float32)
    def walk(cs):
        for c in cs:
            wgt = next((v for key, v in PART_WEIGHT if c['name'].startswith(key)), 0)
            w, h, dd = c['dimensions']; u, v = c['txOffset']
            y0, y1, x0, x1 = int(v * k), int((v + dd + h) * k), int(u * k), int((u + 2 * dd + 2 * w) * k)
            wmap[y0:y1, x0:x1] = np.maximum(wmap[y0:y1, x0:x1], wgt)
            walk(c.get('children', []))
    walk(d['cubes'])
    return wmap

def aurora_frame(alpha, parts, t):
    """Northern-light ribbons, green into violet, that drift and waver over time t (0..1 loops); mostly on the wings and back."""
    h, w = alpha.shape; yy, xx = np.mgrid[0:h, 0:w]; g = np.zeros((h, w, 4), np.float32)
    wgt = parts if parts is not None else np.full((h, w), .5, np.float32)
    a = np.zeros((h, w), np.float32); T = 2 * np.pi * t
    for fx, fy, ph in ((.05, .9, 0), (.037, 1.4, 2.1), (.061, .7, 4.0), (.028, 1.8, 5.3)):
        wave = np.sin(xx * fx - T + np.sin(yy * .045 + ph + T) * fy * 2 + ph)
        a = np.maximum(a, np.clip(1 - np.abs(wave) / .26, 0, 1) ** 1.2)
    a *= np.clip(.25 + wgt, 0, 1)
    m = (a > .05) & (alpha > 8)
    tt = (np.sin(xx * .012 + yy * .02 - T) * .5 + .5)[m]
    g[m, 0] = 80 + 140 * tt; g[m, 1] = 250 - 120 * tt; g[m, 2] = 180 + 75 * tt; g[m, 3] = 225 * a[m]
    return g

def caustic_frame(alpha, parts, t):
    """Bright ripples like sunlight through moving ice, drifting slowly over time t; stronger on the thin wing membranes."""
    h, w = alpha.shape; yy, xx = np.mgrid[0:h, 0:w]; g = np.zeros((h, w, 4), np.float32)
    wgt = parts if parts is not None else np.full((h, w), .5, np.float32)
    T = 2 * np.pi * t
    v = np.abs(np.sin(xx * .11 + np.sin(yy * .07 + T) * 1.6 + T) + np.sin(yy * .13 - np.sin(xx * .05 - T) * 1.4 + T * 2) + .7 * np.sin((xx + yy) * .09 - T))
    lines = np.clip(1 - v / .35, 0, 1) ** 1.5                                  # the bright network where the waves meet
    a = lines * np.clip(.2 + wgt, 0, 1)
    m = (a > .05) & (alpha > 8)
    g[m, 0] = 205; g[m, 1] = 248; g[m, 2] = 255; g[m, 3] = 170 * a[m]
    return g

def glow_layer(kind, lum, alpha, seed, parts=None):
    h, w = lum.shape; g = np.zeros((h, w, 4), np.float32); r = np.random.default_rng(seed)
    if kind is None: return None
    yy, xx = np.mgrid[0:h, 0:w]
    if kind == 'lava':                                   # whole runs of scale seams glow like cooling lava, in patches
        wgt = parts if parts is not None else np.full((h, w), .5, np.float32)
        patch = (np.sin(xx * .045 + yy * .021) + np.sin(xx * .017 - yy * .052) + .6 * np.sin(xx * .11 + yy * .09)) > (1.6 - 3.4 * wgt)
        solid = alpha > 8                                # not on thin parts (wing bones, toes): they'd read as neon tubes
        for _ in range(5):                               # the texture is drawn at twice Tabula's scale: 7 px is a thin part
            e = solid.copy()
            for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)): e &= np.roll(np.roll(solid, dy, 0), dx, 1)
            solid = e
        m = seams(lum, alpha) & patch & solid & (wgt > .02) & (wgt < 1)
        wing = (wgt >= 1) & (alpha > 8)                  # on the wing membranes: forking fissures, like a lava field from above
        m |= bolts(wing, r, max(6, int(wing.sum() / 260)), kinks=.12)
        g[m, 0] = 255; g[m, 1] = 150; g[m, 2] = 40; g[m, 3] = 235
        near = np.zeros_like(m)                          # a dull red glow just around each crack
        for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)): near |= np.roll(np.roll(m, dy, 0), dx, 1)
        near &= ~m & (alpha > 8)
        g[near] = [190, 50, 10, 95]
    elif kind == 'aurora':                               # soft green-violet bands drifting across the scales
        g = aurora_frame(alpha, parts, 0)
    elif kind == 'frost':                                # light rippling through the ice (frame 0 of the caustics)
        g = caustic_frame(alpha, parts, 0)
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

FLOWS = 8
# glows that move (owner, 21:25: "does it flow and move"): a slow wave of heat runs through the lava; the aurora drifts
FLOW = {'lava': ((150, 28, 6), (255, 205, 80)), 'veins': ((40, 90, 200), (190, 240, 255)),
        'edges': ((110, 70, 190), (245, 225, 255)), 'bolts': ((200, 150, 60), (255, 255, 245))}

def flow_frames(g, cols):
    """FLOWS frames of a glow layer with brightness travelling through it; the game blends between them."""
    h, w = g.shape[:2]; yy, xx = np.mgrid[0:h, 0:w]
    phase = xx * .05 + yy * .03 + np.sin(xx * .013 + yy * .021) * 2.5           # waves that bend, never straight bands
    lit = g[..., 3] > 0; core = g[..., 3] > 120
    out = []
    for f in range(FLOWS):
        if cols is None:                                                         # aurora: the ribbons themselves shimmer
            heat = .5 + .5 * np.sin(phase * 1.7 - 2 * np.pi * f / FLOWS)
            fr = g.copy(); fr[..., 3] = g[..., 3] * (.45 + .55 * heat)
        else:
            heat = .5 + .5 * np.sin(phase - 2 * np.pi * f / FLOWS)
            lo, hi = np.array(cols[0], np.float32), np.array(cols[1], np.float32)
            fr = np.zeros_like(g)
            fr[..., :3] = lo + (hi - lo) * heat[..., None]
            fr[..., 3] = np.where(core, 120 + 135 * heat, g[..., 3] * (.5 + .7 * heat))
        fr[~lit] = 0
        out.append(np.clip(fr, 0, 255))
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
                tbl = os.path.join(src, '..', '..', 'models', 'tabula', folder, f'{folder}_base_male.tbl')
                parts = part_map(tbl, lum.shape) if os.path.exists(tbl) else None
                g = glow_layer(kind, lum, a, hash((name, stage)) & 0xffff, parts)
                if g is not None and suffix == '':
                    Image.fromarray(g.astype(np.uint8)).save(os.path.join(d, f'{name}_{stage}_glow.png'))
                    if kind == 'aurora' or kind == 'frost':                    # these move by being redrawn each frame
                        frames = [(aurora_frame if kind == 'aurora' else caustic_frame)(a, parts, f / FLOWS) for f in range(FLOWS)]
                        for f, fr in enumerate(frames):
                            Image.fromarray(np.clip(fr, 0, 255).astype(np.uint8)).save(os.path.join(d, f'{name}_{stage}_glow_{f}.png'))
                    elif kind in FLOW:
                        for f, fr in enumerate(flow_frames(g, FLOW[kind])):
                            Image.fromarray(fr.astype(np.uint8)).save(os.path.join(d, f'{name}_{stage}_glow_{f}.png'))
            pe = os.path.join(src, folder, f'{base}_{stage}_eyes.png')
            if os.path.exists(pe): Image.fromarray(eyes(pe, eye).astype(np.uint8)).save(os.path.join(d, f'{name}_{stage}_eyes.png'))

if __name__ == '__main__':
    build(sys.argv[1], sys.argv[2], sys.argv[3:] or list(SKINS))
