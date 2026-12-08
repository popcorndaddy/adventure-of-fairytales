"""Cave Dweller, smooth build: the Meshy model -> a few hundred ROTATED blocks that follow its shape, painted at high
resolution straight from Meshy's own texture (replaces the ~4,000 half-pixel voxel boxes of cd_export.py).

Shape: each bone's part (cd_rig.py) is filled with 0.5 px voxels, then split recursively: a part gets one oriented box
(its own principal axes, fitted tight); while that box is poorly filled the part is split in two (2-means), so limbs,
claws, teeth and spikes end up as long thin blocks lying along them and the bulky parts as a few big ones.
Paint: every texel of every visible face takes the colour you see on the Meshy model looking straight in from that
face (the outermost surface point along its normal, its UV, Meshy's base colour), sub-sampled and averaged in linear
light. Purple texels (the eyes) also go into the glowmask. Faces buried inside the body are dropped.

Axes: model px (x, y, z), front = -Y, Z up. Geo file = (x, z, y); GeckoLib's internal space = file with x negated.
Cube rotation (file degrees) -> internal matrix Rz(rz) Ry(-ry) Rx(-rx) about the cube pivot (as GeckoLib 4 renders it).
py -3 cd_smooth.py <assets_dir> [bbmodel_out]"""
import sys, os, json, math, base64, io, uuid, itertools
import numpy as np
from scipy import ndimage
from scipy.cluster.vq import kmeans2
from scipy.spatial import cKDTree
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from cd_rig import B, assign

ASSETS = os.path.abspath(sys.argv[1])
BBOUT = sys.argv[2] if len(sys.argv) > 2 else None
NAME = "cave_dweller"
VOX = float(os.environ.get("CD_VOX", 0.5))        # fill grid, px
FILL = float(os.environ.get("CD_FILL", 0.62))     # a block must be at least this full of the creature, or it is split
MAXL = float(os.environ.get("CD_MAXL", 7.0))      # ...and no longer than this (px), so long parts can bend
MINV = int(os.environ.get("CD_MINV", 10))         # smallest block, in voxels
TPX = int(os.environ.get("CD_TPX", 16))           # texels per model px
SS = int(os.environ.get("CD_SS", 2))              # colour samples per texel edge
R4 = lambda v: round(float(v), 4)
rng = np.random.default_rng(7)

# ------------------------------------------------------------------ the Meshy surface: dense samples with their UVs
d = np.load(os.path.join(HERE, "data", "mesh.npz"))
V, T = d["V"].astype(np.float64), d["T"]
W3 = V[T]; UV3 = d["UV"].astype(np.float64)
e1 = W3[:, 1] - W3[:, 0]; e2 = W3[:, 2] - W3[:, 0]
nrm = np.cross(e1, e2); ar = 0.5 * np.linalg.norm(nrm, axis=1)
k = np.minimum(np.ceil(ar / 0.0025).astype(int), 6000); k[k < 1] = 1
rep = np.repeat(np.arange(len(W3)), k)
u = rng.random(len(rep)); v = rng.random(len(rep)); f_ = u + v > 1; u[f_] = 1 - u[f_]; v[f_] = 1 - v[f_]
C = W3[rep, 0] + e1[rep] * u[:, None] + e2[rep] * v[:, None]
UVC = UV3[rep, 0] * (1 - u - v)[:, None] + UV3[rep, 1] * u[:, None] + UV3[rep, 2] * v[:, None]
del e1, e2, u, v, f_, nrm
A = np.concatenate([assign(C[i:i + 500000]) for i in range(0, len(C), 500000)])
print("triangles", len(T), "surface samples", len(C), flush=True)
TREE = cKDTree(C)

# ------------------------------------------------------------------ solid (global): voxels the surface touches, filled
G0 = np.floor(C.min(0) / VOX).astype(int) - 2
gi = np.floor(C / VOX).astype(int) - G0
GD = gi.max(0) + 3
occ = np.zeros(GD, bool); occ[tuple(gi.T)] = True
SOLID = ndimage.binary_fill_holes(occ)                       # no closing: keeps the open mouth and the gaps between teeth
sv = np.argwhere(SOLID)
BONEGRID = np.full(GD, -1, np.int16)
BN = list(B)
BONEGRID[tuple(sv.T)] = np.array([BN.index(x) for x in np.concatenate([assign((sv[i:i + 400000] + G0 + 0.5) * VOX) for i in range(0, len(sv), 400000)])])
print("solid voxels", len(sv), flush=True)


def lookup(P, grid, fill):
    ij = np.floor(P / VOX).astype(int) - G0
    ok = np.all((ij >= 0) & (ij < GD), 1)
    out = np.full(len(P), fill, grid.dtype); out[ok] = grid[tuple(ij[ok].T)]
    return out


MI = np.array([[-1.0, 0, 0], [0, 0, 1], [0, 1, 0]])          # model px -> GeckoLib internal (a proper rotation)
ROTS = []
for perm in itertools.permutations(range(3)):
    for sg in itertools.product((1, -1), repeat=3):
        M = np.zeros((3, 3))
        for i, (p, s) in enumerate(zip(perm, sg)):
            M[p, i] = s
        if np.linalg.det(M) > 0:
            ROTS.append(M)

# ------------------------------------------------------------------ each bone's block direction, from Meshy's own faces
from scipy.optimize import minimize
from scipy.spatial.transform import Rotation as Rot
cen = W3.mean(1)
TA = np.concatenate([assign(cen[i:i + 400000]) for i in range(0, len(cen), 400000)])
TN = np.cross(W3[:, 1] - W3[:, 0], W3[:, 2] - W3[:, 0]); TAR = np.linalg.norm(TN, axis=1); TN /= TAR[:, None] + 1e-12


def frame(b):
    s = TA == b; n = TN[s]; w = TAR[s] / TAR[s].sum()
    f = lambda rv: -(w * ((n @ Rot.from_rotvec(rv).as_matrix()) ** 4).sum(1)).sum()
    starts = [np.zeros(3)] + [Rot.random(random_state=int(q)).as_rotvec() for q in range(24)]
    best = min((minimize(f, s0, method="Powell") for s0 in starts), key=lambda r: r.fun)
    R = Rot.from_rotvec(best.x).as_matrix()
    # relabel axes so the cube rotation stays as small as possible
    R = max((R @ M for M in ROTS), key=lambda Q: np.trace(MI @ Q @ MI))
    return R, -best.fun, -f(np.zeros(3))


def greedy(sol):
    sol = sol.copy(); out = []
    for i, j, k in np.argwhere(sol):
        if not sol[i, j, k]:
            continue
        i2 = i + 1
        while i2 < sol.shape[0] and sol[i2, j, k]:
            i2 += 1
        j2 = j + 1
        while j2 < sol.shape[1] and sol[i:i2, j2, k].all():
            j2 += 1
        k2 = k + 1
        while k2 < sol.shape[2] and sol[i:i2, j:j2, k2].all():
            k2 += 1
        sol[i:i2, j:j2, k:k2] = False
        out.append(((i, j, k), (i2, j2, k2)))
    return out


boxes = []                                                    # (bone, centre(model), axes(model cols), half extents)
LOCAL = {}
for b in [n for n in B if B[n][2]]:
    R, sc, sc0 = frame(b)
    P = (sv[BONEGRID[tuple(sv.T)] == BN.index(b)] + G0 + 0.5) * VOX
    L = P @ R
    lo = np.floor(L.min(0) / VOX).astype(int) - 2; hi = np.floor(L.max(0) / VOX).astype(int) + 3
    ii = np.stack(np.meshgrid(*[np.arange(l_, h_) for l_, h_ in zip(lo, hi)], indexing="ij"), -1).reshape(-1, 3)
    Pm = ((ii + 0.5) * VOX) @ R.T                            # local voxel centres -> model
    sol = (lookup(Pm, BONEGRID, -1) == BN.index(b)).reshape(hi - lo)
    lab, n = ndimage.label(sol)
    if n:
        sz = ndimage.sum(sol, lab, range(1, n + 1)); sol = np.isin(lab, 1 + np.nonzero(sz >= 2)[0])
    LOCAL[b] = (R, lo, sol)
    gb = greedy(sol)
    for s0, s1 in gb:
        l0 = (np.array(s0) + lo) * VOX; l1 = (np.array(s1) + lo) * VOX
        boxes.append((b, R @ ((l0 + l1) / 2), R, (l1 - l0) / 2))
    print("bone", b, "align %.2f (unrotated %.2f)" % (sc, sc0), "voxels", int(sol.sum()), "blocks", len(gb), flush=True)
print("TOTAL blocks", len(boxes), flush=True)

# ------------------------------------------------------------------ to GeckoLib cubes (file units) + face geometry
FACES = ("north", "south", "east", "west", "up", "down")
QUADS = {  # TL, TR, BR, BL corners (internal space) as GeckoLib/Blockbench map a face's uv rectangle
    "north": lambda f, t: [(t[0], t[1], f[2]), (f[0], t[1], f[2]), (f[0], f[1], f[2]), (t[0], f[1], f[2])],
    "south": lambda f, t: [(f[0], t[1], t[2]), (t[0], t[1], t[2]), (t[0], f[1], t[2]), (f[0], f[1], t[2])],
    "east": lambda f, t: [(t[0], t[1], t[2]), (t[0], t[1], f[2]), (t[0], f[1], f[2]), (t[0], f[1], t[2])],
    "west": lambda f, t: [(f[0], t[1], f[2]), (f[0], t[1], t[2]), (f[0], f[1], t[2]), (f[0], f[1], f[2])],
    "up": lambda f, t: [(f[0], t[1], f[2]), (t[0], t[1], f[2]), (t[0], t[1], t[2]), (f[0], t[1], t[2])],
    "down": lambda f, t: [(f[0], f[1], t[2]), (t[0], f[1], t[2]), (t[0], f[1], f[2]), (f[0], f[1], f[2])],
}


def euler_file(R):
    """internal rotation matrix = Rz(c) Ry(b) Rx(a) -> file degrees [-a, -b, c]"""
    b_ = -math.asin(max(-1.0, min(1.0, R[2, 0])))
    a_ = math.atan2(R[2, 1], R[2, 2]); c_ = math.atan2(R[1, 0], R[0, 0])
    return [-math.degrees(a_), -math.degrees(b_), math.degrees(c_)]


def rot_int(r):
    a, b_, c_ = math.radians(-r[0]), math.radians(-r[1]), math.radians(r[2])
    Rx = np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]])
    Ry = np.array([[math.cos(b_), 0, math.sin(b_)], [0, 1, 0], [-math.sin(b_), 0, math.cos(b_)]])
    Rz = np.array([[math.cos(c_), -math.sin(c_), 0], [math.sin(c_), math.cos(c_), 0], [0, 0, 1]])
    return Rz @ Ry @ Rx


cubes = []    # dict per block
for bi, (b, ctr, ax, h) in enumerate(boxes):
    best = None
    for M in ROTS:                                           # the equivalent axis choice closest to unrotated
        Ri = MI @ (ax @ M)
        if best is None or np.trace(Ri) > best[0]:
            best = (np.trace(Ri), Ri, np.abs(M.T) @ h)
    _, Ri, hh = best
    rot = [R4(q) for q in euler_file(Ri)]
    Rr = rot_int(rot)
    ci = MI @ ctr                                            # centre, internal
    fmin, fmax = ci - hh, ci + hh
    piv_i = ci
    cube = dict(bone=b, origin=[R4(-fmax[0]), R4(fmin[1]), R4(fmin[2])], size=[R4(2 * hh[0]), R4(2 * hh[1]), R4(2 * hh[2])],
                pivot=[R4(-piv_i[0]), R4(piv_i[1]), R4(piv_i[2])], rotation=rot, faces={})
    # the rounded origin/size/rotation are what GeckoLib draws: rebuild the corners from them
    o_ = np.array(cube["origin"]); s_ = np.array(cube["size"])
    fi = np.array([-(o_[0] + s_[0]), o_[1], o_[2]]); ti = np.array([-o_[0], o_[1] + s_[1], o_[2] + s_[2]])
    pv = np.array([-cube["pivot"][0], cube["pivot"][1], cube["pivot"][2]])
    for fc in FACES:
        cor = np.array([Rr @ (np.array(p) - pv) + pv for p in QUADS[fc](fi, ti)])      # internal
        cube["faces"][fc] = cor @ MI                         # -> model px (MI is symmetric & orthogonal)
    cubes.append(cube)

# buried faces: just outside the face is solid body everywhere -> never seen
gg = (np.arange(5) + 0.5) / 5
GA, GB = np.meshgrid(gg, gg)
nf = 0
for cu in cubes:
    vis = {}
    R, lo, sol = LOCAL[cu["bone"]]
    cc = np.mean([c for c in cu["faces"].values()], axis=(0, 1))
    for fc, cor in cu["faces"].items():
        TL, TR, BR, BL = cor
        nn = np.cross(BL - TL, TR - TL); nn /= np.linalg.norm(nn) + 1e-12
        if np.dot(nn, (TL + BR) / 2 - cc) < 0:
            nn = -nn
        pts = TL + (TR - TL) * GA.reshape(-1, 1) + (BL - TL) * GB.reshape(-1, 1) + nn * (VOX / 2)
        ij = np.floor((pts @ R) / VOX).astype(int) - lo
        ok = np.all((ij >= 0) & (ij < sol.shape), 1)
        inn = np.zeros(len(pts), bool); inn[ok] = sol[tuple(ij[ok].T)]
        if not (inn.all() or (lookup(pts, SOLID, False).all() and lookup(pts + nn * VOX, SOLID, False).all())):
            vis[fc] = cor
    cu["vis"] = vis; nf += len(vis)
print("visible faces", nf, "of", 6 * len(cubes), flush=True)

# ------------------------------------------------------------------ atlas
items = []
for ci_, cu in enumerate(cubes):
    for fc, cor in cu["vis"].items():
        TL, TR, BR, BL = cor
        w = max(1, int(round(np.linalg.norm(TR - TL) * TPX))); hgt = max(1, int(round(np.linalg.norm(BL - TL) * TPX)))
        items.append((ci_, fc, w, hgt))
tot = sum((w + 2) * (hh + 2) for _, _, w, hh in items)
AW = 256
while AW * AW < tot * 1.2:
    AW *= 2


def pack(AW, AH):
    x = y = rowh = 0; out = {}
    for ci_, fc, w, hh in sorted(items, key=lambda q: (-q[3], -q[2])):
        if x + w + 2 > AW:
            x = 0; y += rowh; rowh = 0
        if y + hh + 2 > AH:
            return None
        out[(ci_, fc)] = (x + 1, y + 1, w, hh); x += w + 2; rowh = max(rowh, hh + 2)
    return out, y + rowh


AH = AW
r = pack(AW, AH)
while r is None:
    AH *= 2; r = pack(AW, AH)
place, used = r
while AH // 2 >= used:
    AH //= 2
print("atlas", AW, "x", AH, "faces", len(items), flush=True)

# ------------------------------------------------------------------ paint
tex = np.asarray(Image.open(os.path.join(HERE, "data", str(d["tex"]))).convert("RGB")).astype(np.float32)
TH, TW = tex.shape[:2]
alb = np.zeros((AH, AW, 4), np.uint8); glw = np.zeros((AH, AW, 4), np.uint8)
OUT, IN, RAD = 2.0, 3.0, 0.11            # look in from 2 px outside the face, up to 3 px inside it; ray radius


def sample_tex(uv):
    """bilinear sample of Meshy's base colour at glTF UVs (v runs down the image), linear light"""
    x = (uv[:, 0] % 1.0) * TW - 0.5; y = (uv[:, 1] % 1.0) * TH - 0.5
    x0 = np.floor(x).astype(int); y0 = np.floor(y).astype(int); fx = (x - x0)[:, None]; fy = (y - y0)[:, None]
    x0c = np.clip(x0, 0, TW - 1); x1c = np.clip(x0 + 1, 0, TW - 1); y0c = np.clip(y0, 0, TH - 1); y1c = np.clip(y0 + 1, 0, TH - 1)
    c = (tex[y0c, x0c] * (1 - fx) * (1 - fy) + tex[y0c, x1c] * fx * (1 - fy) + tex[y1c, x0c] * (1 - fx) * fy + tex[y1c, x1c] * fx * fy)
    return (c / 255.0) ** 2.2


seen = miss = 0
for (ci_, fc), (x, y, w, hh) in place.items():
    TL, TR, BR, BL = cubes[ci_]["vis"][fc]
    Uv = TR - TL; Vv = BL - TL
    n = np.cross(Vv, Uv); n /= np.linalg.norm(n) + 1e-12
    ctr_c = (TL + BR) / 2
    if np.dot(n, ctr_c - (MI @ np.array([-cubes[ci_]["pivot"][0], cubes[ci_]["pivot"][1], cubes[ci_]["pivot"][2]]))) < 0:
        n = -n                                               # outward
    ii, jj = np.meshgrid((np.arange(w * SS) + 0.5) / (w * SS), (np.arange(hh * SS) + 0.5) / (hh * SS))
    if fc in ("up", "down"):
        ii, jj = 1 - ii, 1 - jj
    P = TL + Uv * ii.reshape(-1, 1) + Vv * jj.reshape(-1, 1)
    # surface points near this face, in face coordinates (a along U, b along V, depth along the outward normal)
    rad = 0.5 * (np.linalg.norm(Uv) + np.linalg.norm(Vv)) + OUT + IN
    near = np.asarray(TREE.query_ball_point(ctr_c, rad), np.int64)
    hit = np.full(len(P), -1, np.int64)
    if len(near):
        Q = C[near] - TL
        un = Uv / (np.linalg.norm(Uv) ** 2 + 1e-12); vn = Vv / (np.linalg.norm(Vv) ** 2 + 1e-12)
        dep = Q @ n
        ok = (dep <= OUT) & (dep >= -IN)
        near, Q, dep = near[ok], Q[ok], dep[ok]
        if len(near):
            lu = np.linalg.norm(Uv); lv = np.linalg.norm(Vv)
            q2 = np.stack([(Q @ un) * lu, (Q @ vn) * lv], 1)
            p2 = np.stack([ii.ravel() * lu, jj.ravel() * lv], 1)
            t2 = cKDTree(q2)
            KN = min(24, len(near))
            for rr in (RAD, 2 * RAD, 4 * RAD):
                todo = np.nonzero(hit < 0)[0]
                if not len(todo):
                    break
                dd, jx = t2.query(p2[todo], k=KN, distance_upper_bound=rr)
                dd = dd.reshape(len(todo), -1); jx = jx.reshape(len(todo), -1)
                okk = np.isfinite(dd)
                dv = np.where(okk, dep[np.minimum(jx, len(near) - 1)], -np.inf)
                best = np.argmax(dv, 1); got = okk.any(1)                           # the outermost = what you see
                hit[todo[got]] = near[jx[got, best[got]]]
    m = hit < 0
    seen += int((~m).sum()); miss += int(m.sum())
    if m.any():
        hit[m] = TREE.query(P[m], k=1)[1]
    col = sample_tex(UVC[hit]).reshape(hh, SS, w, SS, 3).mean((1, 3)) ** (1 / 2.2) * 255
    alb[y:y + hh, x:x + w, :3] = np.clip(col, 0, 255).astype(np.uint8); alb[y:y + hh, x:x + w, 3] = 255
    r_, g_, b_ = col[..., 0], col[..., 1], col[..., 2]
    eye = (b_ > 70) & (b_ > g_ * 1.4) & (r_ > g_ * 1.15)
    if cubes[ci_]["bone"] in ("head", "jaw"):                  # the white eye windows glow too (teeth are warm beige)
        eye |= (np.minimum(np.minimum(r_, g_), b_) > 150) & (b_ >= r_ - 4)
    if eye.any():
        gl = np.clip(col * 1.6 + 20, 0, 255).astype(np.uint8)
        sub = glw[y:y + hh, x:x + w]; sub[eye, :3] = gl[eye]; sub[eye, 3] = 255
# bleed 1 texel round every face so filtering / rounding never shows the empty atlas
for _ in range(1):
    a = alb[..., 3] > 0
    for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)):
        src = np.roll(np.roll(alb, dy, 0), dx, 1); fill = (~a) & (src[..., 3] > 0)
        alb[fill] = src[fill]; a = alb[..., 3] > 0
print("texels: seen", seen, "nearest fallback", miss, "glow", int((glw[..., 3] > 0).sum()), flush=True)

# ------------------------------------------------------------------ geo.json
bones_out = {}
for nme, (par, piv, segs) in B.items():
    e = {"name": nme, "pivot": [R4(piv[0]), R4(piv[2]), R4(piv[1])]}
    if par:
        e["parent"] = par
    bones_out[nme] = e
for ci_, cu in enumerate(cubes):
    if not cu["vis"]:
        continue
    c = {"origin": cu["origin"], "size": cu["size"], "uv": {}}
    if any(abs(q) > 1e-3 for q in cu["rotation"]):
        c["pivot"] = cu["pivot"]; c["rotation"] = cu["rotation"]
    for fc in FACES:
        if (ci_, fc) in place:
            x, y, w, hh = place[(ci_, fc)]
            c["uv"][fc] = {"uv": [R4(x / TPX), R4(y / TPX)], "uv_size": [R4(w / TPX), R4(hh / TPX)]}
    bones_out[cu["bone"]].setdefault("cubes", []).append(c)
geo = {"format_version": "1.12.0", "minecraft:geometry": [{"description": {
    "identifier": "geometry." + NAME, "texture_width": AW // TPX, "texture_height": AH // TPX,
    "visible_bounds_width": 5, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.5, 0]},
    "bones": list(bones_out.values())}]}
for sub in ("geo", "textures/entity"):
    os.makedirs(os.path.join(ASSETS, sub), exist_ok=True)
json.dump(geo, open(os.path.join(ASSETS, "geo", NAME + ".geo.json"), "w"), separators=(",", ":"))
Image.fromarray(alb, "RGBA").save(os.path.join(ASSETS, "textures/entity", NAME + ".png"), optimize=True)
Image.fromarray(glw, "RGBA").save(os.path.join(ASSETS, "textures/entity", NAME + "_glowmask.png"), optimize=True)
ncube = sum(1 for cu in cubes if cu["vis"])
print("GEO", ncube, "cubes", AW, AH, flush=True)

# ------------------------------------------------------------------ Blockbench project (bedrock entity, per-face UV)
if BBOUT:
    def uid(s):
        return str(uuid.uuid5(uuid.NAMESPACE_URL, "aof/cave_dweller/" + s))
    els = []; kids = {nme: [] for nme in B}
    for ci_, cu in enumerate(cubes):
        if not cu["vis"]:
            continue
        o, s = cu["origin"], cu["size"]
        frm = [-o[0] - s[0], o[1], o[2]]; to = [frm[0] + s[0], o[1] + s[1], o[2] + s[2]]
        faces = {}
        for fc in FACES:
            if (ci_, fc) in place:
                x, y, w, hh = place[(ci_, fc)]
                uvb = [x / TPX, y / TPX, (x + w) / TPX, (y + hh) / TPX]
                if fc in ("up", "down"):
                    uvb = [uvb[2], uvb[3], uvb[0], uvb[1]]
                faces[fc] = {"uv": [R4(q) for q in uvb], "texture": 0}
            else:
                faces[fc] = {"uv": [0, 0, 0, 0], "texture": None}
        pv, rt = cu["pivot"], cu["rotation"]
        id_ = uid("s%d" % ci_)
        els.append({"name": cu["bone"], "box_uv": False, "rescale": False, "locked": False, "render_order": "default",
                    "allow_mirror_modeling": True, "from": [R4(q) for q in frm], "to": [R4(q) for q in to], "autouv": 0, "color": 0,
                    "origin": [R4(-pv[0]), R4(pv[1]), R4(pv[2])], "rotation": [R4(-rt[0]), R4(-rt[1]), R4(rt[2])],
                    "faces": faces, "type": "cube", "uuid": id_})
        kids[cu["bone"]].append(id_)

    def group(nme):
        piv = B[nme][1]
        ch = [group(c) for c in B if B[c][0] == nme]
        return {"name": nme, "origin": [R4(-piv[0]), R4(piv[2]), R4(piv[1])], "rotation": [0, 0, 0], "color": 0, "uuid": uid("g" + nme),
                "export": True, "mirror_uv": False, "isOpen": nme in ("root", "body", "chest"), "locked": False, "visibility": True,
                "autouv": 0, "children": kids[nme] + ch}

    def b64(a):
        bio = io.BytesIO(); Image.fromarray(a, "RGBA").save(bio, "PNG"); return "data:image/png;base64," + base64.b64encode(bio.getvalue()).decode()
    anims = []
    ap = os.path.join(ASSETS, "animations", NAME + ".animation.json")
    if os.path.exists(ap):
        for an, ad in json.load(open(ap))["animations"].items():
            animators = {}
            for bn, ch in ad.get("bones", {}).items():
                kfs = []
                for chan in ("rotation", "position"):
                    if chan not in ch:
                        continue
                    for ts, val in ch[chan].items():
                        vv = val["post"] if isinstance(val, dict) else val
                        kfs.append({"channel": chan, "data_points": [{"x": str(vv[0]), "y": str(vv[1]), "z": str(vv[2])}],
                                    "uuid": uid(an + bn + chan + ts), "time": float(ts), "color": -1, "interpolation": "linear"})
                animators[uid("g" + bn)] = {"name": bn, "type": "bone", "keyframes": kfs}
            anims.append({"uuid": uid("a" + an), "name": an, "loop": "loop" if ad.get("loop") is True else ("hold" if ad.get("loop") == "hold_on_last_frame" else "once"),
                          "override": False, "length": ad.get("animation_length", 1), "snapping": 20, "selected": False,
                          "anim_time_update": "", "blend_weight": "", "start_delay": "", "loop_delay": "", "animators": animators})
    bb = {"meta": {"format_version": "4.10", "model_format": "bedrock", "box_uv": False},
          "name": NAME, "model_identifier": NAME, "visible_box": [5, 3.5, 1.5], "variable_placeholders": "", "variable_placeholder_buttons": [],
          "timeline_setups": [], "unhandled_root_fields": {},
          "resolution": {"width": AW // TPX, "height": AH // TPX},
          "elements": els, "outliner": [group("root")],
          "textures": [{"path": "", "name": NAME + ".png", "folder": "", "namespace": "", "id": "0", "width": AW, "height": AH,
                        "uv_width": AW // TPX, "uv_height": AH // TPX, "particle": False, "render_mode": "default", "render_sides": "auto",
                        "frame_time": 1, "frame_order_type": "loop", "frame_order": "", "frame_interpolate": False, "visible": True,
                        "internal": True, "saved": False, "uuid": uid("tex"), "source": b64(alb)}],
          "animations": anims}
    json.dump(bb, open(BBOUT, "w"))
    print("BBMODEL", BBOUT, len(anims), "animations", flush=True)
