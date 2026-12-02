"""Perspective render of a block grid: painter's algorithm over visible faces, fog, dusk sky and light bloom."""
import numpy as np, math, random
from PIL import Image, ImageDraw, ImageFilter
from blocks import BYID
THIN = {'stand': .4, 'spawner': 1, 'bars': .2, 'tall_grass': .3, 'skull': .5, 'trapdoor': 1, 'chain': .18, 'fence': .26, 'lantern': .42, 'candle': .2, 'pcandle': .2, 'amethyst_cl': .4, 'lilac': .4, 'lilac_top': .4, 'flower_w': .18, 'lotv': .18, 'plaque': .9, 'bench': 1, 'pot': .45, 'flower_p': .18, 'flower_y': .18, 'flower_r': .18, 'fern': .3, 'seagrass': .3, 'kelp': .5, 'kelp_top': .5, 'f_tube': .5, 'f_brain': .5, 'f_horn': .5, 'pickle': .3, 'conduit': .4, 'door_w': 1, 'dead_bush': .3, 'soul_lantern': .42}
SLAB = {'bench': .5, 'petals': .1, 'deck': .5, 'carpet': .07, 'lily': .07, 'roof_moss': .07, 'lichen': .06, 'vine': 1.0}
NONSOLID = set(THIN) | set(SLAB) | {'airx', 'seagrass', 'kelp', 'kelp_top', 'f_tube', 'f_brain', 'f_horn', 'pickle', 'water', 'vine', 'lichen', 'window', 'shroom_cap'}
def render(g, cam, look, W=1600, H=900, fov=62, sky=((40, 30, 80), (230, 150, 150)), fog=(150, 110, 150), fogd=160, ambient=1.0):
    X, Y, Z = g.shape
    cam = np.array(cam, float); f = np.array(look, float) - cam; f /= np.linalg.norm(f)
    r = np.cross(f, [0, 1, 0]); r /= np.linalg.norm(r); u = np.cross(r, f)
    foc = (W / 2) / math.tan(math.radians(fov / 2))
    img = Image.new('RGB', (W, H)); d = ImageDraw.Draw(img)
    for yy in range(H):
        t = yy / H; d.line([(0, yy), (W, yy)], fill=tuple(int(sky[0][i] * (1 - t) + sky[1][i] * t) for i in range(3)))
    glow = Image.new('RGB', (W, H)); dg = ImageDraw.Draw(glow)
    solid = np.zeros(g.shape, bool)
    for i, v in BYID.items():
        if v[0] not in NONSOLID: solid |= (g == i)
    def occ(x, y, z): return 0 <= x < X and 0 <= y < Y and 0 <= z < Z and solid[x, y, z]
    # crude skylight: a face whose open neighbour has something solid somewhere above it sits in shade
    cov = np.zeros(g.shape, bool); cov[:, :-1, :] = np.flip(np.logical_or.accumulate(np.flip(solid[:, 1:, :], 1), 1), 1)
    def shaded(x, y, z): return 0 <= x < X and 0 <= y < Y and 0 <= z < Z and cov[x, y, z]
    faces = []
    rnd = random.Random(3)
    xs, ys, zs = np.nonzero(g)
    N = [((1, 0, 0), .72), ((-1, 0, 0), .55), ((0, 1, 0), 1.0), ((0, -1, 0), .4), ((0, 0, 1), .62), ((0, 0, -1), .8)]
    for k in range(len(xs)):
        x, y, z = int(xs[k]), int(ys[k]), int(zs[k])
        name, mc, col, glows = BYID[int(g[x, y, z])]
        if name == 'airx': continue
        w = THIN.get(name, 1.0); h = SLAB.get(name, 1.0)
        if name in ('lantern', 'pot', 'candle', 'soul_lantern'): h = w
        if name in ('flower_p', 'flower_y', 'flower_r', 'fern', 'tall_grass', 'dead_bush'): h = .55
        x0, x1, z0, z1, y0, y1 = x + .5 - w / 2, x + .5 + w / 2, z + .5 - w / 2, z + .5 + w / 2, y, y + h
        jit = 1 + rnd.uniform(-.08, .08)
        for (n, shade) in N:
            nb = (x + n[0], y + n[1], z + n[2])
            if w == 1 and h == 1 and occ(*nb): continue
            if name == 'water' and n != (0, 1, 0): continue
            c = np.array([x0 + (x1 - x0) / 2 + n[0] * (x1 - x0) / 2, y0 + (y1 - y0) / 2 + n[1] * (y1 - y0) / 2, z0 + (z1 - z0) / 2 + n[2] * (z1 - z0) / 2])
            if np.dot(np.array(n), cam - c) <= 0: continue
            if n[0]: xx = x1 if n[0] > 0 else x0; q = [(xx, y0, z0), (xx, y1, z0), (xx, y1, z1), (xx, y0, z1)]
            elif n[1]: yy = y1 if n[1] > 0 else y0; q = [(x0, yy, z0), (x1, yy, z0), (x1, yy, z1), (x0, yy, z1)]
            else: zz = z1 if n[2] > 0 else z0; q = [(x0, y0, zz), (x1, y0, zz), (x1, y1, zz), (x0, y1, zz)]
            sh_ = .5 if shaded(*nb) and n != (0, -1, 0) else 1
            faces.append((np.linalg.norm(cam - c), q, col, shade * jit * sh_, glows, name))
    faces.sort(key=lambda t: -t[0])
    for dist, q, col, shade, glows, name in faces:
        pts = []
        ok = True
        for p in q:
            v = np.array(p) - cam; zc = np.dot(v, f)
            if zc < 0.3: ok = False; break
            pts.append((W / 2 + foc * np.dot(v, r) / zc, H / 2 - foc * np.dot(v, u) / zc))
        if not ok: continue
        k = min(1, max(0, (dist - 20) / fogd))
        base = np.array(col) * (1.15 if glows else shade * ambient)
        c = tuple(int(min(255, base[i] * (1 - k) + fog[i] * k)) for i in range(3))
        d.polygon(pts, fill=c)
        if glows and name != 'lichen':
            dg.polygon(pts, fill=c)
            cx_ = sum(p[0] for p in pts) / 4; cy_ = sum(p[1] for p in pts) / 4
            rr = max(1.5, foc / dist * (1.4 if name in ('lantern', 'shroomlight') else 0.5))
            dg.ellipse([cx_ - rr, cy_ - rr, cx_ + rr, cy_ + rr], fill=tuple(int(v * .5) for v in c))
    bloom = glow.filter(ImageFilter.GaussianBlur(10)); bloom2 = glow.filter(ImageFilter.GaussianBlur(30))
    out = np.asarray(img, np.int32) + np.asarray(bloom, np.int32) * .45 + np.asarray(bloom2, np.int32) * .12
    return Image.fromarray(np.clip(out, 0, 255).astype(np.uint8))
