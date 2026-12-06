"""Shared pieces for the drowned builds: a rolling seabed, reef overgrowth, kelp, glow, a working conduit frame,
and a voxel rotate used to tip broken buildings over."""
import math, numpy as np
from blocks import ID
from townhouse import V

CORAL = ['c_tube', 'c_brain', 'c_bubble', 'c_fire', 'c_horn']


def plants():
    return ['f_tube', 'f_brain', 'f_horn', V('minecraft:bubble_coral_fan'), V('minecraft:fire_coral_fan'),
            V('minecraft:tube_coral'), V('minecraft:brain_coral'), V('minecraft:horn_coral'), V('minecraft:fire_coral'), V('minecraft:bubble_coral')]


def noise2(x, z, ph, sc=1.0):
    return (math.sin(x * .071 * sc + ph[0]) * math.cos(z * .063 * sc + ph[1]) + .5 * math.sin(x * .17 * sc + z * .13 * sc + ph[2])
            + .25 * math.sin(x * .41 * sc - z * .37 * sc + ph[3]))


def seabed(w, base, amp=1.4, skip=None):
    """Fill a rolling sand floor under everything; skip(x, z) -> True leaves a column to the caller. Returns heights."""
    r = w.rnd; X, Z = w.X, w.Z; ph = [r.uniform(0, 6.28) for _ in range(4)]
    H = np.zeros((X, Z), int)
    clay, mud = V('minecraft:clay'), V('minecraft:gravel')
    for x in range(X):
        for z in range(Z):
            h = base + int(round(amp * noise2(x, z, ph)))
            H[x, z] = h
            if skip and skip(x, z): continue
            for y in range(0, h): w.put(x, y, z, 'sand' if y >= h - 2 else 'gravel')
            n = noise2(x * 2.3, z * 2.3, ph)
            w.put(x, h, z, clay if n > 1.25 else mud if n < -1.3 else 'sand')
    return H


def kelp(w, x, y, z, h):
    for k in range(h - 1):
        if w.get(x, y + k, z) != 0: return
        w.put(x, y + k, z, 'kelp')
    if w.get(x, y + h - 1, z) == 0: w.put(x, y + h - 1, z, 'kelp_top')


def solid_at(g, x, y, z):
    v = g[x, y, z]
    return v != 0 and v != ID['airx'] and v != ID['water']


def overgrow(w, density=.08, kelp_p=.05, pickle_p=.02, encrust=.06, area=None, ymax=None, keep_clear=None):
    """Reef life on every open top surface: coral and fans, seagrass, kelp, sea pickles; coral and lichen crusting walls."""
    r = w.rnd; g = w.g; X, Y, Z = g.shape; P = plants()
    soft = {ID[k] for k in ('sand', 'gravel', 'ssand')} | {ID[V('minecraft:clay')]}
    solid = (g != 0) & (g != ID['airx']) & (g != ID['water'])
    tops = solid[:, :-1, :] & (g[:, 1:, :] == 0)
    xs, ys, zs = np.nonzero(tops)
    for k in range(len(xs)):
        x, y, z = int(xs[k]), int(ys[k]), int(zs[k])
        if area and not area(x, z): continue
        if ymax and y > ymax: continue
        if keep_clear and keep_clear(x, z): continue
        q = r.random(); base = int(g[x, y, z])
        if q < kelp_p and base in soft: kelp(w, x, y + 1, z, r.randint(5, 16))
        elif q < kelp_p + pickle_p: w.put(x, y + 1, z, 'pickle'); w.mark(x, y + 1, z, {'pickles': str(r.randint(1, 4)), 'waterlogged': 'true'})
        elif q < kelp_p + pickle_p + density:
            if base in soft and r.random() < .55: w.put(x, y + 1, z, 'seagrass')
            else: w.put(x, y + 1, z, r.choice(P))
    if encrust:
        side = solid & ~np.isin(g, list(soft) + [ID['kelp'], ID['kelp_top'], ID['seagrass']])
        xs, ys, zs = np.nonzero(side)
        for k in range(len(xs)):
            if r.random() > encrust: continue
            x, y, z = int(xs[k]), int(ys[k]), int(zs[k])
            if area and not area(x, z): continue
            wet = any(0 <= x + dx < X and 0 <= z + dz < Z and g[x + dx, y, z + dz] == 0 for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if not wet: continue
            dry = any(0 <= x + dx < X and 0 <= z + dz < Z and g[x + dx, y, z + dz] == ID['airx'] for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if dry: continue                                       # never eat a wall that keeps a room dry
            g[x, y, z] = ID[CORAL[(x // 3 + y // 4 + z // 3) % 5]] if r.random() < .7 else ID[V('minecraft:dead_tube_coral_block')]


def conduit(w, cx, cy, cz, mats=('pris', 'pris_b', 'pris_d')):
    """The full 42-block prismarine frame: three 5x5 rings round the conduit, water inside. Range about 96 blocks."""
    for dx in range(-2, 3):
        for dy in range(-2, 3):
            for dz in range(-2, 3):
                ring = sum(1 for v in (dx, dy, dz) if v == 0) >= 1 and sorted(map(abs, (dx, dy, dz)))[-1] == 2 and \
                    (dx == 0 or dy == 0 or dz == 0) and max(abs(dx), abs(dy), abs(dz)) == 2
                inner = max(abs(dx), abs(dy), abs(dz)) <= 1
                if inner: w.put(cx + dx, cy + dy, cz + dz, None)
                elif ring: w.put(cx + dx, cy + dy, cz + dz, mats[(dx + dy + dz) % len(mats)])
                else: w.put(cx + dx, cy + dy, cz + dz, None)
    w.put(cx, cy, cz, 'conduit')


def rotate_part(g, mask, pivot, axis, deg, out):
    """Rigidly rotate the voxels selected by mask about pivot (axis 'x' or 'z') by deg and draw them into out."""
    X, Y, Z = g.shape; t = math.radians(deg); c, s = math.cos(t), math.sin(t)
    px, py, pz = pivot
    xs, ys, zs = np.nonzero(mask & (g > 0))
    if not len(xs): return
    # forward-map the bounding box, then inverse-sample so the result has no holes
    pts = np.stack([xs, ys, zs], 1).astype(float)
    def fwd(p):
        x, y, z = p[:, 0] - px, p[:, 1] - py, p[:, 2] - pz
        if axis == 'z': return np.stack([x * c - y * s + px, x * s + y * c + py, z + pz], 1)
        return np.stack([x + px, y * c - z * s + py, y * s + z * c + pz], 1)
    f = fwd(pts)
    lo = np.floor(f.min(0)).astype(int) - 1; hi = np.ceil(f.max(0)).astype(int) + 1
    lo = np.maximum(lo, 0); hi = np.minimum(hi, np.array(out.shape) - 1)
    gx, gy, gz = np.meshgrid(np.arange(lo[0], hi[0] + 1), np.arange(lo[1], hi[1] + 1), np.arange(lo[2], hi[2] + 1), indexing='ij')
    x, y, z = gx - px, gy - py, gz - pz
    if axis == 'z': sx, sy, sz = x * c + y * s + px, -x * s + y * c + py, z + pz
    else: sx, sy, sz = x + px, y * c + z * s + py, -y * s + z * c + pz
    sx, sy, sz = np.rint(sx).astype(int), np.rint(sy).astype(int), np.rint(sz).astype(int)
    ok = (sx >= 0) & (sx < X) & (sy >= 0) & (sy < Y) & (sz >= 0) & (sz < Z)
    src = np.zeros(gx.shape, g.dtype); m = np.zeros(gx.shape, bool)
    src[ok] = g[sx[ok], sy[ok], sz[ok]]; m[ok] = mask[sx[ok], sy[ok], sz[ok]]
    put = m & (src > 0)
    out[gx[put], gy[put], gz[put]] = src[put]
