"""A real ingot shape for the anvil: a wide base, sloped sides and a narrow top (a frustum), drawn for the preview the
way the game will draw it (each face gets its pixel texture). Each strike spreads it wider and flatter until it is a
plate. Colours come from the actual item's texture (metal_palette)."""
import math
from PIL import Image, ImageDraw
import sys; sys.path.insert(0, '../v6')
import blockview as bv

# (bottom width, bottom depth, top width, top depth, height) in pixels, from ingot to plate
STEPS = [(7.0, 3.4, 5.0, 1.8, 2.0), (7.8, 4.0, 6.0, 2.6, 1.6), (8.6, 4.8, 7.2, 3.6, 1.2),
         (9.2, 5.6, 8.4, 4.9, 0.85), (9.8, 6.4, 9.4, 6.0, 0.6)]

def metal_palette(icon):
    """Five colours from an item texture, darkest to brightest."""
    px = [p[:3] for p in icon.getdata() if p[3] > 0]
    px.sort(key=lambda c: c[0] * 0.3 + c[1] * 0.59 + c[2] * 0.11)
    return [px[min(len(px) - 1, int(q * len(px)))] for q in (0.04, 0.3, 0.55, 0.8, 0.97)]

def lerp(a, b, k): return tuple(int(a[i] + (b[i] - a[i]) * k) for i in range(3))

def face_colour(pal, face, u, v, w, h, dents):
    """The ingot's pixel texture: a bright top with a highlight rim and strike dents, lit slopes, darker ends."""
    if face == 'top':
        c = pal[3]
        if v == 0 or u == 0: c = pal[4]
        if (u, v) in dents: c = pal[2]
        return c
    rowk = v / max(1, h - 1)
    if face in ('front', 'back'): return lerp(pal[3], pal[1], rowk) if v else pal[4]
    return lerp(pal[2], pal[0], rowk) if v else pal[3]

def draw(canvas, centre, step, pal, s, ox, oy, glow=None, squash=1.0, spread=1.0):
    """centre: model coords (x, y of the base, z) in pixels; the view turns 180 like the block previews."""
    bw, bd, tw, td, h = step
    bw, bd, tw, td, h = bw * spread, bd * spread, tw * spread, td * spread, h * squash
    cx, y0, cz = centre
    X, Z = 16 - cx, 16 - cz
    def P(x, y, z):
        px, py = bv.project((X + x, y0 + y, Z + z), s); return (ox + px, oy + py)
    b = [(-bw / 2, 0, -bd / 2), (bw / 2, 0, -bd / 2), (bw / 2, 0, bd / 2), (-bw / 2, 0, bd / 2)]
    t = [(-tw / 2, h, -td / 2), (tw / 2, h, -td / 2), (tw / 2, h, td / 2), (-tw / 2, h, td / 2)]
    faces = {  # corners: top-left, top-right, bottom-right, bottom-left (texture orientation)
        'top': (t[3], t[2], t[1], t[0]),
        'front': (t[3], t[2], b[2], b[3]),        # +z, toward the viewer
        'side': (t[2], t[1], b[1], b[2]),         # +x
    }
    shade = {'top': 1.0, 'front': 0.86, 'side': 0.66}
    dents = {(2, 1), (5, 2), (3, 3), (7, 1)} if step[4] < 1.9 else set()
    d = ImageDraw.Draw(canvas)
    for name in ('side', 'front', 'top'):
        q = faces[name]
        if name == 'top': nu, nv = max(2, round(tw)), max(2, round(td))
        elif name == 'front': nu, nv = max(2, round(bw)), max(1, round(h * 1.4))
        else: nu, nv = max(2, round(bd)), max(1, round(h * 1.4))
        for v in range(nv):
            for u in range(nu):
                def at(fu, fv):
                    tl, tr, br, bl = q
                    top_ = tuple(tl[i] + (tr[i] - tl[i]) * fu for i in range(3)); bot = tuple(bl[i] + (br[i] - bl[i]) * fu for i in range(3))
                    return P(*(top_[i] + (bot[i] - top_[i]) * fv for i in range(3)))
                poly = [at(u / nu, v / nv), at((u + 1) / nu, v / nv), at((u + 1) / nu, (v + 1) / nv), at(u / nu, (v + 1) / nv)]
                c = face_colour(pal, name, u, v, nu, nv, dents)
                if glow: c = glow(c)
                c = tuple(int(ch * shade[name]) for ch in c)
                d.polygon(poly, fill=c + (255,))
