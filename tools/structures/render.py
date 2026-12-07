import numpy as np, math, random
from PIL import Image, ImageDraw, ImageFilter
from blocks import BYID
SMALL = {'chain': .25, 'fence': .3, 'lantern': .45, 'flower_p': .35, 'flower_y': .35, 'flower_r': .35, 'fern': .5,
         'vine': .5, 'lichen': .2, 'candle': .2, 'pot': .45, 'lily': 1, 'door': 1, 'carpet': 1}
FLAT = {'deck': .5, 'carpet': .1, 'lily': .08, 'roof_moss': .1, 'roof': 1, 'roof2': 1}
def render(g, rot=0, s=9, bg=((60, 40, 96), (196, 140, 170)), cut=None):
    g = np.rot90(g, rot, axes=(0, 2)).copy()
    if cut: g = cut(g)
    X, Y, Z = g.shape
    W = int((X + Z) * s * 0.866) + 40; H = int((X + Z) * s * 0.5 + Y * s) + 40
    img = Image.new('RGB', (W, H)); d0 = ImageDraw.Draw(img)
    for yy in range(H):                                   # dusk sky gradient
        t = yy / H; c = tuple(int(bg[0][i] * (1 - t) + bg[1][i] * t) for i in range(3)); d0.line([(0, yy), (W, yy)], fill=c)
    glow = Image.new('RGB', (W, H)); dg = ImageDraw.Draw(glow)
    d = ImageDraw.Draw(img)
    ox, oy = W / 2 - (X - Z) * s * 0.866 / 2, Y * s + 20
    def P(x, y, z): return (ox + (x - z) * s * 0.866, oy + (x + z) * s * 0.5 - y * s)
    solid = np.zeros_like(g, bool)
    for i, v in BYID.items():
        if v[0] not in SMALL and v[0] not in ('deck', 'carpet', 'lily', 'roof_moss', 'water', 'vine', 'lichen'): solid |= (g == i)
    xs, ys, zs = np.nonzero(g)
    order = np.lexsort((ys, xs + zs))
    rnd = random.Random(1)
    for k in order:
        x, y, z = int(xs[k]), int(ys[k]), int(zs[k])
        name, mc, col, glows = BYID[int(g[x, y, z])]
        def occ(a, b, c): return 0 <= a < X and 0 <= b < Y and 0 <= c < Z and solid[a, b, c]
        if occ(x + 1, y, z) and occ(x, y, z + 1) and occ(x, y + 1, z): continue
        w = SMALL.get(name, 1); h = FLAT.get(name, 1) if name in FLAT else (w if name in ('lantern', 'pot', 'candle') else 1)
        if name in ('fence', 'chain', 'vine', 'fern', 'flower_p', 'flower_y', 'flower_r'): h = 1
        j = 1 + rnd.uniform(-.07, .07)
        x0, x1 = x + .5 - w / 2, x + .5 + w / 2; z0, z1 = z + .5 - w / 2, z + .5 + w / 2; y1 = y + h
        cols = [tuple(min(255, int(c * j * f)) for c in col) for f in (1.0, .78, .62)]
        top = [P(x0, y1, z0), P(x1, y1, z0), P(x1, y1, z1), P(x0, y1, z1)]
        right = [P(x1, y, z0), P(x1, y1, z0), P(x1, y1, z1), P(x1, y, z1)]
        left = [P(x0, y, z1), P(x0, y1, z1), P(x1, y1, z1), P(x1, y, z1)]
        faces = []
        if not occ(x, y + 1, z) or h < 1: faces.append((top, cols[0]))
        if name != 'water':
            if not occ(x + 1, y, z) or w < 1: faces.append((right, cols[1]))
            if not occ(x, y, z + 1) or w < 1: faces.append((left, cols[2]))
        for poly, c in faces:
            d.polygon(poly, fill=c)
            if glows: dg.polygon(poly, fill=col)
            elif not occ(x, y, z): pass
        if glows:   # light pooling around lit blocks
            cxp, cyp = P(x + .5, y + .5, z + .5)
            rr = s * (1.7 if name == 'lantern' else 2.2 if name in ('shroomlight', 'shroom_cap') else 1.0)
            dg.ellipse([cxp - rr, cyp - rr, cxp + rr, cyp + rr], fill=tuple(int(c * .55) for c in col))
    bx=[1e9,1e9,-1e9,-1e9]
    for (a,b,c) in [(0,0,0),(X,0,0),(0,0,Z),(X,0,Z)]:
        pass
    bloom = glow.filter(ImageFilter.GaussianBlur(s * 1.6))
    out = Image.fromarray(np.clip(np.asarray(img, np.int32) + np.asarray(bloom, np.int32) * 0.6, 0, 255).astype(np.uint8))
    arr=np.asarray(img,np.int32); sky=np.asarray(Image.new('RGB',(W,H)),np.int32)
    ys_=[P(int(xs[k]),int(ys[k])+1,int(zs[k]))[1] for k in range(0,len(xs),7)]
    top_=max(0,int(min(ys_))-30) if ys_ else 0
    return out.crop((0, top_, W, H))
