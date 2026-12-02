"""The Butterfly Goddess as a real sculpture: a signed-distance figure (legs, hips, torso, arms, a face, wind-blown hair and
gown) voxelised, then shaded by how deep each block sits so the folds read like carved stone."""
import numpy as np, math

def smin(a, b, k):
    h = np.clip(.5 + .5 * (b - a) / k, 0, 1)
    return b * (1 - h) + a * h - k * h * (1 - h)

class Sculpt:
    def __init__(s, X, Y, Z, origin):
        s.shape = (X, Y, Z); ox, oy, oz = origin
        gx, gy, gz = np.meshgrid(np.arange(X) - ox, np.arange(Y) - oy, np.arange(Z) - oz, indexing='ij')
        s.x, s.y, s.z = gx.astype(np.float32), gy.astype(np.float32), gz.astype(np.float32)
        s.d = np.full(s.shape, 1e3, np.float32)
    def capsule(s, a, b, ra, rb):
        a, b = np.array(a, np.float32), np.array(b, np.float32); ba = b - a
        px, py, pz = s.x - a[0], s.y - a[1], s.z - a[2]
        h = np.clip((px * ba[0] + py * ba[1] + pz * ba[2]) / float(ba @ ba), 0, 1)
        dx, dy, dz = px - ba[0] * h, py - ba[1] * h, pz - ba[2] * h
        return np.sqrt(dx * dx + dy * dy + dz * dz) - (ra + (rb - ra) * h)
    def chain(s, pts, radii):
        out = None
        for i in range(len(pts) - 1):
            c = s.capsule(pts[i], pts[i + 1], radii[i], radii[i + 1])
            out = c if out is None else smin(out, c, 1.2)
        return out
    def ell(s, c, r):
        k0 = np.sqrt(((s.x - c[0]) / r[0]) ** 2 + ((s.y - c[1]) / r[1]) ** 2 + ((s.z - c[2]) / r[2]) ** 2)
        return (k0 - 1) * min(r)
    def add(s, d, k=1.5): s.d = smin(s.d, d, k)
    def cut(s, d): s.d = np.maximum(s.d, -d)

def goddess():
    X, Y, Z = 64, 84, 56; O = (30, 0, 26)
    S = Sculpt(X, Y, Z, O)
    # ---------------- legs: weight on the right, the left stepping forward through the slit
    S.add(S.chain([(3.2, 33, -.5), (3.4, 17.5, .3), (3.0, 3.2, -.4)], [4.3, 2.7, 1.5]), 2)
    S.add(S.ell((3.0, 2.0, 1.4), (1.6, 1.3, 3.4)), 1)                          # right foot
    S.add(S.ell((3.2, 13, -1.4), (2.3, 3.6, 2.2)), 1.5)                         # calf
    S.add(S.chain([(-3.2, 33, 0), (-4.6, 18.5, 4.6), (-4.8, 4.0, 3.2)], [4.3, 2.7, 1.5]), 2)
    S.add(S.ell((-4.8, 2.6, 6.0), (1.6, 1.2, 3.2)), 1)                          # left foot, a step ahead
    S.add(S.ell((-4.6, 13.5, 2.2), (2.3, 3.5, 2.2)), 1.5)
    # ---------------- hips, waist, torso, bust, shoulders, neck
    S.add(S.ell((0, 34, -.4), (7.2, 5.4, 4.8)), 2.5)
    S.add(S.ell((0, 40.5, 0), (5.0, 4.6, 3.6)), 2.5)
    S.add(S.ell((0, 46.5, 0), (6.0, 5.8, 4.0)), 2.5)
    for sx in (-2.7, 2.7): S.add(S.ell((sx, 47.2, 2.9), (2.5, 2.4, 2.3)), 1.4)
    S.add(S.capsule((-6.6, 51.6, -.6), (6.6, 51.6, -.6), 2.3, 2.3), 2)
    S.add(S.capsule((0, 51.5, -.2), (0, 56.2, .8), 1.9, 1.7), 1.2)
    # ---------------- head and face
    S.add(S.ell((0, 60.2, .6), (3.3, 4.1, 3.7)), 1.2)                          # cranium
    S.add(S.ell((0, 57.4, 1.8), (2.4, 2.0, 2.5)), 1.4)                          # jaw and chin
    S.add(S.capsule((0, 60.6, 4.0), (0, 58.7, 4.9), .65, .75), .5)              # nose
    S.add(S.ell((0, 57.2, 3.9), (1.1, .45, .6)), .4)                            # lips
    S.add(S.capsule((-2.3, 61.6, 3.4), (2.3, 61.6, 3.4), .55, .55), .6)         # brow
    # ---------------- arms: the right reaches to the staff, the left trails behind
    S.add(S.chain([(6.9, 51.2, -.5), (11.6, 44.6, 2.6), (14.2, 40.4, 5.6)], [2.1, 1.6, 1.15]), 1.2)
    S.add(S.ell((14.6, 39.2, 6.3), (1.5, 1.9, 1.4)), .8)                        # hand closed on the staff
    S.add(S.chain([(-6.9, 51.2, -.5), (-9.6, 43.0, -2.2), (-10.6, 35.2, -.2)], [2.1, 1.6, 1.15]), 1.2)
    S.add(S.ell((-10.8, 33.8, .4), (1.2, 1.9, 1.5)), .8)
    body = S.d.copy()
    # ---------------- the gown: a fitted bodice, a skirt that blows back and to the right, with folds and a high slit
    bod = S.ell((0, 45, 0), (6.5, 7.2, 4.6))
    th = np.arctan2(S.z, S.x)
    skirt = np.full(S.shape, 1e3, np.float32)
    t = np.clip((S.y - 1) / 39, 0, 1)
    cx = 5.5 * (1 - t) ** 2; cz = -4.8 * (1 - t) ** 2                       # the wind pushes the hem back and right
    rx = 6.0 + 5.8 * (1 - t) ** 1.6; rz = 4.6 + 5.2 * (1 - t) ** 1.6
    fold = 1 + .085 * np.cos(9 * (np.arctan2(S.z - cz, S.x - cx) - math.pi / 2) + .9 * (1 - t))
    e = np.sqrt(((S.x - cx) / (rx * fold)) ** 2 + ((S.z - cz) / (rz * fold)) ** 2)
    skirt = np.where((S.y > 1) & (S.y < 41.5), (e - 1) * 4, 1e3)
    slit = (S.x < -.8) & (S.z > -1.5) & (S.y < 31) & (S.z - cz > -(S.x - cx) * .25)
    skirt = np.where(slit, 1e3, skirt)
    S.d = smin(S.d, skirt, 1.5); S.d = smin(S.d, bod, 1.2)
    for k, (dx_, dz_) in enumerate(((7, -8), (9, -5))):                         # loose cloth lifting off the hip in the wind
        S.add(S.capsule((4, 38, -2), (4 + dx_ * .6, 30 + k * 3, -2 + dz_ * .6), 1.6, 1.0) , 1)
        S.add(S.capsule((4 + dx_ * .6, 30 + k * 3, -2 + dz_ * .6), (4 + dx_, 23 + k * 4, -2 + dz_), 1.0, .5), 1)
    # ---------------- hair: long, streaming to the right and back
    hair = smin(S.ell((0, 61.6, -1.6), (3.5, 4.2, 3.1)), S.ell((0, 63.4, 0), (3.2, 1.6, 3.4)), 1)
    for i, (ox_, oy_, oz_) in enumerate(((0, 0, 0), (1.2, -1.5, .8), (-1, -2.5, -.6), (2.2, .8, -1), (.5, -4, .5), (1.6, -3, -1.6))):
        pts = [(1 + ox_ * .3, 63 + oy_ * .3, -2.4 + oz_ * .3), (5 + ox_, 59 + oy_, -4.2 + oz_), (9.5 + ox_ * 1.3, 55.5 + oy_ * 1.2, -6 + oz_), (14 + ox_ * 1.6, 53 + oy_ * 1.6, -8 + oz_), (18 + ox_ * 2, 52.5 + oy_ * 2, -9 + oz_ * 1.2)]
        hair = smin(hair, S.chain(pts, [1.7, 1.4, 1.05, .75, .5]), 1)
    S.d = smin(S.d, hair, 1.0)
    for k in range(9):                                                         # a crown of points
        a = k / 9 * 2 * math.pi
        if math.sin(a) < -.3: continue
        p0 = (math.cos(a) * 3.1, 63.2, .4 + math.sin(a) * 3.3)
        S.add(S.capsule(p0, (p0[0] * 1.05, 65.8 + (k % 2) * 1.2, p0[2] * 1.05), .5, .25), .3)
    solid = S.d <= 0
    # the eyes: the frontmost block of the face at eye height, on each side, in a darker stone
    eyes = []
    for ex in (-1, 1):
        for xx in (30 + ex * 1, 30 + ex * 2):
            zs = np.nonzero(solid[xx, 60, :])[0]
            if len(zs): eyes.append((xx, 60, int(zs.max())))
    return S, solid, {'eyes': eyes, 'hand': (30 + 14.6, 39.2, 26 + 6.3)}

def shade(solid, eyes=()):
    """Lighter where open to the sky and facing out, darker deep in folds: four stones from bright to dark."""
    from scipy.ndimage import uniform_filter
    occ = uniform_filter(solid.astype(np.float32), size=5)
    up = np.zeros_like(occ); up[:, :-1, :] = solid[:, 1:, :]
    val = occ + up * .12
    names = np.empty(solid.shape, object)
    names[:] = None
    names[solid & (val < .62)] = 'sqz'
    names[solid & (val >= .62) & (val < .74)] = 'calcite'
    names[solid & (val >= .74) & (val < .85)] = 'pdio'
    names[solid & (val >= .85)] = 'andp'
    face = np.zeros(solid.shape, bool); face[24:37, 54:66, 26:] = True                 # keep her face and throat light
    names[solid & face & (names != 'sqz')] = 'calcite'
    for p in eyes: names[p] = 'lgc'
    return names
