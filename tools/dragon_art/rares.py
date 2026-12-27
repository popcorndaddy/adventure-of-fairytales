"""Rare skins for the four new dragon types, second pass (owner, 26 Dec 22:40). Each has its own look and its own motion,
so none can be mistaken for Ice and Fire's lightning veins or our lava cracks:
  Dune    Glassed: sun-glass scales with a slow glint sweeping along the body.   Mirage: heat haze rippling up the body.
  Astral  Constellation: fewer, brighter stars that twinkle, a few joined into constellations on the wings.
          Eclipse: a pale corona ring on each wing, slowly breathing, with soft flares turning round it.
  Thorn   Bloom: flowering vines grown over the scales; the blossoms glow softly and open and close.
          Blight: creeping rot spreading from a few patches; a sickly pulse travels out along it.
  Umbral  Soulfire: soul flames flickering up the body like soul-lantern fire.   Wraith: pale, with slow drifting smoke.
make_rare(name, ...) -> (body texture, frame(t) -> RGBA glow layer for t in 0..1, looping)."""
import numpy as np
from skins import recolour, part_map, uv_to_body

def _smooth(x): x = np.clip(x, 0, 1); return x * x * (3 - 2 * x)

def _neigh(m, solid):
    n = np.zeros_like(m)
    for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)): n |= np.roll(np.roll(m, dy, 0), dx, 1)
    return n & ~m & solid

def _vines(solid, r, count, wander=.09, step_len=1.0, length=(60, 140), branch=.03):
    """Smooth, organic paths (like vines or roots), never jagged; returns list of (y, x, step) pixels."""
    h, w = solid.shape; ys, xs = np.nonzero(solid); out = []
    def walk(y, x, ang, steps, s0, depth):
        for k in range(steps):
            iy, ix = int(y), int(x)
            if not (0 <= iy < h and 0 <= ix < w) or not solid[iy, ix]: return
            out.append((iy, ix, s0 + k))
            ang += r.normal(0, wander); y += np.sin(ang) * step_len; x += np.cos(ang) * step_len
            if depth < 2 and r.random() < branch: walk(y, x, ang + r.choice([-1, 1]) * r.uniform(.6, 1.1), steps // 2, s0 + k, depth + 1)
    for _ in range(count):
        i = r.integers(len(ys)); walk(float(ys[i]), float(xs[i]), r.uniform(0, 6.283), int(r.integers(*length)), 0, 0)
    return out

def membranes(tbl, shape):
    """The wing membrane panels' texture areas: [(u0, v0, width, height)] in pixels, de-duplicated (Ice and Fire paints
    several panels from one shared area), plus a map of how far each membrane pixel is from the wing bone (0) to the
    trailing edge (1)."""
    import zipfile, json
    d = json.loads(zipfile.ZipFile(tbl).read('model.json')); k = shape[1] / d['textureWidth']; rects = {}
    def walk(cs):
        for c in cs:
            if 'embrane' in c['name'].lower():
                w_, h_, d_ = c['dimensions']; u, v = c['txOffset']
                rects[(u, v)] = (u * k, (v + d_) * k, d_ * k, h_ * k)
            walk(c.get('children', []))
    walk(d['cubes'])
    frac = np.full(shape, np.nan, np.float32); yy, xx = np.mgrid[0:shape[0], 0:shape[1]]
    for (u0, v0, pw, ph) in rects.values():
        m = (xx >= u0) & (xx < u0 + pw) & (yy >= v0) & (yy < v0 + ph)
        f = (yy - v0) / max(1, ph); frac[m] = np.fmax(frac[m], f[m])
    return sorted(rects.values(), key=lambda r: -r[2] * r[3]), frac

def _blank(shape): return np.zeros(shape + (4,), np.float32)

def make_rare(kind, src_tex, ramp, tbl, seed):
    img, lum, a = recolour(src_tex, ramp); h, w = lum.shape; solid = a > 8
    parts = part_map(tbl, lum.shape); body = uv_to_body(tbl, lum.shape)
    ok = solid & ~np.isnan(body[..., 0]); bx, by, bz = (np.nan_to_num(body[..., i]) for i in range(3))
    r = np.random.default_rng(seed); yy, xx = np.mgrid[0:h, 0:w]

    wing = (parts >= .99) & ok
    # how far out along the dragon each pixel is: 0 at the chest, 1 at the wing tips and tail end
    reach = np.zeros((h, w), np.float32)
    if ok.any():
        rr = np.abs(bx) * 1.0 + np.clip(bz, 0, None) * .6
        reach = np.clip(rr / max(1e-3, np.percentile(rr[ok], 97)), 0, 1)
    rects, mfrac = membranes(tbl, lum.shape)
    on_m = ~np.isnan(mfrac) & solid
    reach = np.where(on_m, np.nan_to_num(mfrac) * .95 + .05, reach)       # on the wing panels: bone 0 to trailing edge 1
    noise = (np.sin(bx * .21 + bz * .13) + np.sin(by * .27 - bx * .09) + np.sin(bz * .19 + by * .11)) / 3

    if kind == 'glassed':
        img[ok, :3] = img[ok, :3] * .8 + np.array([90, 50, 14], np.float32) * .2
        def frame(t):
            g = _blank((h, w))
            s = bz * .06 + by * .05 + np.abs(bx) * .045
            band = np.exp(-((np.mod(s - t * 9 + 4.5, 9) - 4.5) ** 2) / .12)  # a sharp sunlit glint sweeping slowly along
            inner = (.3 + .45 * lum) * (.75 + .25 * np.sin(bz * .05 + by * .07 - 2 * np.pi * t))   # amber light inside the glass
            i = np.clip(inner + band * (.3 + .7 * lum), 0, 1)
            col = np.array([230, 140, 40], np.float32) * (1 - band[..., None]) + np.array([255, 248, 225], np.float32) * band[..., None]
            m = ok & (i > .03); g[m, :3] = col[m]; g[m, 3] = 235 * i[m]; return g
    elif kind == 'mirage':
        def frame(t):
            g = _blank((h, w)); T = 2 * np.pi * t
            wave = np.sin(by * .45 + np.sin(bz * .06 + T) * 2 + np.sin(bx * .05 - T) * 1.4 - T * 3)
            i = _smooth((wave - .55) / .45) * (.55 + .45 * lum)             # thin shimmering heat lines rising up the body
            tint = .5 + .5 * np.sin(bz * .04 - T)
            col = np.stack([200 - 40 * tint, 236 + 0 * tint, 255 + 0 * tint], -1)    # the pale sky-blue of a desert mirage
            m = ok & (i > .03); g[m, :3] = col[m]; g[m, 3] = 210 * i[m]; return g
    elif kind == 'constellation':
        pts = np.argwhere(((r.random((h, w)) < 1 / 330) & wing) | ((r.random((h, w)) < 1 / 2000) & ok & ~wing))
        phase = r.uniform(0, 6.283, len(pts)); size = r.random(len(pts)) < .2
        lines = np.zeros((h, w), bool)
        for c in r.choice(len(pts), min(len(pts), 9), replace=False):
            y0, x0 = pts[c]
            if not wing[y0, x0]: continue
            d = np.hypot(*(pts - pts[c]).T); near = [j for j in np.argsort(d)[1:4] if 6 < d[j] < 36]
            for j in near[:2]:
                y1, x1 = pts[j]
                for f in np.linspace(0, 1, int(d[j]) * 2):
                    yi, xi = int(round(y0 + (y1 - y0) * f)), int(round(x0 + (x1 - x0) * f))
                    if wing[yi, xi]: lines[yi, xi] = True
        def frame(t):
            g = _blank((h, w)); T = 2 * np.pi * t
            g[lines] = [170, 160, 255, 85 + 25 * np.sin(T)]
            for (y, x), ph, big in zip(pts, phase, size):
                tw = .55 + .45 * np.sin(T * 2 + ph)
                g[y, x] = [255, 252, 255, 150 + 105 * tw]
                if big or tw > .85:
                    for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)):
                        yi, xi = y + dy, x + dx
                        if 0 <= yi < h and 0 <= xi < w and solid[yi, xi]: g[yi, xi] = [190, 170, 255, 100 * tw]
            return g
    elif kind == 'eclipse':
        # the wings' own outline glows like the corona round an eclipsed sun: brightest at the very edge, fading inward
        dist = np.full((h, w), 9, np.int32); cur = solid.copy()
        for k_ in range(5):
            edge_ = cur & ~(np.roll(cur, 1, 0) & np.roll(cur, -1, 0) & np.roll(cur, 1, 1) & np.roll(cur, -1, 1))
            dist[edge_ & (dist == 9)] = k_; cur = cur & ~edge_
        rim = np.where(dist < 9, np.array([1, .6, .34, .17, .07])[np.clip(dist, 0, 4)], 0) * on_m * _smooth((np.nan_to_num(mfrac) - .55) / .35)
        def frame(t):
            g = _blank((h, w)); T = 2 * np.pi * t
            breathe = .8 + .2 * np.sin(T)
            flare = .7 + .3 * np.sin(xx * .09 + yy * .06 - T * 2) ** 2         # soft brighter flares travelling along the edge
            i = np.clip(rim * breathe * flare, 0, 1)
            m = (i > .03); g[m, :3] = np.array([236, 240, 255], np.float32); g[m, 3] = 240 * i[m]
            return g
    elif kind == 'bloom':
        s = _smooth((reach - .35) / .6)[..., None]                           # wings and tail flush into petal colours outward
        petal = np.array([236, 150, 190], np.float32) * (1 - s * .4) + np.array([255, 236, 230], np.float32) * (s * .4)
        shade = (.55 + .6 * lum)[..., None]
        mm = on_m | (ok & (reach > .55))
        img[mm, :3] = img[mm, :3] * (1 - s[mm] * .85) + (petal * shade)[mm] * s[mm] * .85
        def frame(t):
            g = _blank((h, w)); T = 2 * np.pi * t
            glow = _smooth((reach - .6) / .4) * (.55 + .45 * np.sin(reach * 9 + noise * 2 - T)) * (.5 + .5 * lum)
            m = mm & (glow > .03); g[m, :3] = np.array([255, 196, 220], np.float32); g[m, 3] = 150 * glow[m]; return g
    elif kind == 'blight':
        front = reach + noise * .12                                          # rot creeping in from the wing tips and tail
        rot = _smooth((front - .55) / .2)[..., None]
        dead = np.array(ramp[0], np.float32) * .7 + np.array([20, 26, 12], np.float32) * .3
        okb = ok | on_m
        img[okb, :3] = (img[..., :3] * (1 - rot * .8) + (dead * (.6 + .6 * lum[..., None])) * rot * .8)[okb]
        def frame(t):
            g = _blank((h, w)); T = 2 * np.pi * t
            edge = np.exp(-((front - .6) ** 2) / .0012)                      # a sickly light along the edge of the rot
            pools = _smooth((np.sin(bx * .12 + T) + np.sin(bz * .1 - by * .08 - T) + noise - .9) / .9) * rot[..., 0]
            pulse = .6 + .4 * np.sin(front * 14 - T * 2)                     # that creeps inward
            i = np.clip(edge * pulse * .9 + pools * .28, 0, 1) * (.55 + .45 * lum)
            m = okb & (i > .03); g[m, :3] = np.array([150, 255, 90], np.float32); g[m, 3] = 175 * i[m]; return g
    elif kind == 'soulfire':
        def frame(t):
            g = _blank((h, w)); T = 2 * np.pi * t
            rise = by * .22 - T * 2
            f = (np.sin(rise + np.sin(bx * .15 + T) * 1.3) + .8 * np.sin(rise * 1.9 + bz * .12 + np.sin(bz * .07 - T)) + .5 * np.sin(bx * .3 - bz * .2 + T * 3)) / 2.3
            i = _smooth((f - .15) / .55) * (.5 + .5 * lum) * np.clip(.55 + parts * .45, 0, 1)
            m = ok & (i > .04)
            hot = _smooth((f - .55) / .35)[..., None]
            col = np.array([30, 150, 220], np.float32) * (1 - hot) + np.array([200, 255, 255], np.float32) * hot
            g[m, :3] = col[m]; g[m, 3] = 245 * i[m]; return g
    elif kind == 'wraith':
        def frame(t):
            g = _blank((h, w)); T = 2 * np.pi * t
            f = (np.sin(bz * .07 + np.sin(by * .1 + T) * 2 - T) + np.sin(bx * .09 + by * .12 + T) + .6 * np.sin((bz + by) * .15 - 2 * T)) / 2.6
            i = _smooth((f + .05) / .6) * (.7 + .3 * (1 - lum)) * _smooth((reach - .15) / .5)   # smoke trailing off the wings and tail
            m = ok & (i > .04); g[m, :3] = np.array([22, 18, 32], np.float32); g[m, 3] = 225 * i[m]; return g
    else: raise ValueError(kind)
    return img, frame
