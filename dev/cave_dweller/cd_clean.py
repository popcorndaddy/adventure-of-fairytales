"""Cave Dweller, clean Blockbench build: the Meshy model on the plain Minecraft grid.
Every block sits on whole pixels with no rotation (like a hand-made Blockbench mob), each bone's flesh is merged into
as few big blocks as possible, stray single specks are cleaned away, and the texture is painted at 4 texels per pixel
in a small palette taken from Meshy's own colours, so faces read as clean pixel art instead of noise.

Axes: model px (x, y, z), front = -Y, Z up, feet at z=0. Geo file = (x, z, y).
py -3 cd_clean.py <assets_dir> [bbmodel_out]"""
import sys, os, json, base64, io, uuid, itertools
import numpy as np
from scipy import ndimage
from scipy.spatial import cKDTree
from scipy.cluster.vq import kmeans2
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from cd_rig import B, assign

ASSETS = os.path.abspath(sys.argv[1])
BBOUT = sys.argv[2] if len(sys.argv) > 2 else None
NAME = "cave_dweller"
TPX = int(os.environ.get("CD_TPX", 4))            # texels per pixel
SS = 4                                             # colour samples per texel edge
NPAL = int(os.environ.get("CD_PAL", 28))           # palette size
SHIFT = np.array([float(q) for q in os.environ.get("CD_SHIFT", "0,0,0").split(",")])   # grid offset, px
rng = np.random.default_rng(7)

# ------------------------------------------------------------------ Meshy surface samples
d = np.load(os.path.join(HERE, "data", "mesh.npz"))
V, T = d["V"].astype(np.float64), d["T"]
W3 = V[T]; UV3 = d["UV"].astype(np.float64)
e1 = W3[:, 1] - W3[:, 0]; e2 = W3[:, 2] - W3[:, 0]
ar = 0.5 * np.linalg.norm(np.cross(e1, e2), axis=1)
k = np.clip(np.ceil(ar / 0.0025).astype(int), 1, 6000)
rep = np.repeat(np.arange(len(W3)), k)
u = rng.random(len(rep)); v = rng.random(len(rep)); f_ = u + v > 1; u[f_] = 1 - u[f_]; v[f_] = 1 - v[f_]
C = W3[rep, 0] + e1[rep] * u[:, None] + e2[rep] * v[:, None]
UVC = UV3[rep, 0] * (1 - u - v)[:, None] + UV3[rep, 1] * u[:, None] + UV3[rep, 2] * v[:, None]
del e1, e2, u, v, f_
TREE = cKDTree(C)
print("samples", len(C), flush=True)

# ------------------------------------------------------------------ 1 px solid
Cs = C + SHIFT
G0 = np.floor(Cs.min(0)).astype(int) - 2
gi = np.floor(Cs).astype(int) - G0
GD = gi.max(0) + 3
FINE = 4                                           # inside/outside on a 1/4 px grid, then a pixel is solid if mostly inside
fi_ = np.floor(Cs * FINE).astype(int) - G0 * FINE
FD = GD * FINE
focc = np.zeros(FD, bool); focc[tuple(fi_.T)] = True
fsol = ndimage.binary_fill_holes(focc)
frac = fsol.reshape(GD[0], FINE, GD[1], FINE, GD[2], FINE).mean((1, 3, 5))
SOLID = frac >= float(os.environ.get("CD_FRAC", 0.4))
# teeth, claws and spikes are thin: in the head, jaw and hands a pixel only needs to be a quarter inside
cand = np.argwhere((frac >= 0.22) & ~SOLID)
if len(cand):
    cb = assign(cand + G0 + 0.5 - SHIFT)
    keep = np.isin(cb, ["head", "jaw", "hand_L", "hand_R"])
    SOLID[tuple(cand[keep].T)] = True
del focc, fsol
# clean specks: a voxel touching at most one other solid voxel is a stray chip (teeth and claw tips keep 2+ neighbours)
K6 = ndimage.generate_binary_structure(3, 1)
for _ in range(2):
    nb = ndimage.convolve(SOLID.astype(np.int8), K6.astype(np.int8), mode="constant") - SOLID
    SOLID &= ~(SOLID & (nb <= 0))
lab, n = ndimage.label(SOLID)
sz = ndimage.sum(SOLID, lab, range(1, n + 1))
SOLID = np.isin(lab, 1 + np.nonzero(sz >= 3)[0])
sv = np.argwhere(SOLID)
BN = [b for b in B if B[b][2]]
bone_of = np.concatenate([assign(sv[i:i + 200000] + G0 + 0.5 - SHIFT) for i in range(0, len(sv), 200000)])
BG = np.full(GD, -1, np.int16); BG[tuple(sv.T)] = [BN.index(b) for b in bone_of]
print("solid voxels", len(sv), flush=True)


def greedy(sol, order):
    """merge a voxel set into boxes, growing along axes in `order`"""
    sol = sol.copy(); out = []
    a0, a1, a2 = order
    for p in np.argwhere(sol):
        if not sol[tuple(p)]:
            continue
        lo = p.copy(); hi = p + 1
        for ax in (a0, a1, a2):
            while hi[ax] < sol.shape[ax]:
                sl = [slice(lo[i], hi[i]) for i in range(3)]; sl[ax] = slice(hi[ax], hi[ax] + 1)
                if sol[tuple(sl)].all():
                    hi[ax] += 1
                else:
                    break
        sol[tuple(slice(lo[i], hi[i]) for i in range(3))] = False
        out.append((lo, hi))
    return out


boxes = []                                        # (bone, lo, hi) in model px
for bi, b in enumerate(BN):
    m = BG == bi
    best = min((greedy(m, o) for o in itertools.permutations(range(3))), key=len)
    for lo, hi in best:
        boxes.append((b, (lo + G0).astype(float) - SHIFT, (hi + G0).astype(float) - SHIFT, bi))
    print("bone", b, "voxels", int(m.sum()), "blocks", len(best), flush=True)
print("TOTAL blocks", len(boxes), flush=True)

# ------------------------------------------------------------------ faces (model px corners, GeckoLib's uv order)
FACES = ("north", "south", "east", "west", "up", "down")
MI = np.array([[-1.0, 0, 0], [0, 0, 1], [0, 1, 0]])
QUADS = {
    "north": lambda f, t: [(t[0], t[1], f[2]), (f[0], t[1], f[2]), (f[0], f[1], f[2]), (t[0], f[1], f[2])],
    "south": lambda f, t: [(f[0], t[1], t[2]), (t[0], t[1], t[2]), (t[0], f[1], t[2]), (f[0], f[1], t[2])],
    "east": lambda f, t: [(t[0], t[1], t[2]), (t[0], t[1], f[2]), (t[0], f[1], f[2]), (t[0], f[1], t[2])],
    "west": lambda f, t: [(f[0], t[1], f[2]), (f[0], t[1], t[2]), (f[0], f[1], t[2]), (f[0], f[1], f[2])],
    "up": lambda f, t: [(f[0], t[1], f[2]), (t[0], t[1], f[2]), (t[0], t[1], t[2]), (f[0], t[1], t[2])],
    "down": lambda f, t: [(f[0], f[1], t[2]), (t[0], f[1], t[2]), (t[0], f[1], f[2]), (f[0], f[1], f[2])],
}
gg = (np.arange(4) + 0.5) / 4
GA, GB = np.meshgrid(gg, gg)
cubes = []; nf = 0
for b, lo, hi, bi in boxes:
    fi = MI @ lo; ti = MI @ hi                    # internal min / max (x flips)
    fmin = np.minimum(fi, ti); fmax = np.maximum(fi, ti)
    cu = dict(bone=b, origin=[float(lo[0]), float(lo[2]), float(lo[1])], size=[float(hi[0] - lo[0]), float(hi[2] - lo[2]), float(hi[1] - lo[1])], vis={})
    cc = (lo + hi) / 2
    for fc in FACES:
        cor = np.array([MI @ np.array(p) for p in QUADS[fc](fmin, fmax)])
        TL, TR, BR, BL = cor
        nn = np.cross(BL - TL, TR - TL); nn /= np.linalg.norm(nn)
        if np.dot(nn, (TL + BR) / 2 - cc) < 0:
            nn = -nn
        pts = TL + (TR - TL) * GA.reshape(-1, 1) + (BL - TL) * GB.reshape(-1, 1) + nn * 0.5
        ij = np.floor(pts + SHIFT).astype(int) - G0
        ok = np.all((ij >= 0) & (ij < GD), 1)
        same = np.zeros(len(pts), bool); same[ok] = BG[tuple(ij[ok].T)] == bi
        if not same.all():                         # hidden only by its own bone (others move away when animated)
            cu["vis"][fc] = (cor, nn)
    nf += len(cu["vis"]); cubes.append(cu)
print("visible faces", nf, flush=True)

# ------------------------------------------------------------------ atlas
items = []
for ci, cu in enumerate(cubes):
    for fc, (cor, nn) in cu["vis"].items():
        TL, TR, BR, BL = cor
        items.append((ci, fc, int(round(np.linalg.norm(TR - TL) * TPX)), int(round(np.linalg.norm(BL - TL) * TPX))))
AW = 64
while AW * AW < sum((w + 1) * (h + 1) for *_, w, h in items) * 1.15:
    AW *= 2


def pack(AW, AH):
    x = y = rowh = 0; out = {}
    for ci, fc, w, h in sorted(items, key=lambda q: (-q[3], -q[2])):
        if x + w > AW:
            x = 0; y += rowh; rowh = 0
        if y + h > AH:
            return None
        out[(ci, fc)] = (x, y, w, h); x += w; rowh = max(rowh, h)
    return out, y + rowh


AH = AW
r = pack(AW, AH)
while r is None:
    AH *= 2; r = pack(AW, AH)
place, used = r
while AH // 2 >= used:
    AH //= 2
print("atlas", AW, "x", AH, flush=True)

# ------------------------------------------------------------------ paint: what you see on Meshy looking straight at each face
tex = np.asarray(Image.open(os.path.join(HERE, "data", str(d["tex"]))).convert("RGB")).astype(np.float32)
TH, TW = tex.shape[:2]


def sample_tex(uv):
    x = np.clip(((uv[:, 0] % 1.0) * TW).astype(int), 0, TW - 1); y = np.clip(((uv[:, 1] % 1.0) * TH).astype(int), 0, TH - 1)
    return (tex[y, x] / 255.0) ** 2.2


OUT, IN = 1.5, 2.0
lin = np.zeros((AH, AW, 3), np.float32); alpha = np.zeros((AH, AW), bool); bones_px = np.full((AH, AW), -1, np.int16)
for (ci, fc), (x, y, w, h) in place.items():
    cor, n = cubes[ci]["vis"][fc]; TL, TR, BR, BL = cor
    Uv = TR - TL; Vv = BL - TL
    ii, jj = np.meshgrid((np.arange(w * SS) + 0.5) / (w * SS), (np.arange(h * SS) + 0.5) / (h * SS))
    if fc in ("up", "down"):
        ii, jj = 1 - ii, 1 - jj
    P = TL + Uv * ii.reshape(-1, 1) + Vv * jj.reshape(-1, 1)
    rad = 0.5 * (np.linalg.norm(Uv) + np.linalg.norm(Vv)) + OUT + IN
    near = np.asarray(TREE.query_ball_point((TL + BR) / 2, rad), np.int64)
    hit = np.full(len(P), -1, np.int64)
    if len(near):
        Q = C[near] - TL; dep = Q @ n
        ok = (dep <= OUT) & (dep >= -IN); near, Q, dep = near[ok], Q[ok], dep[ok]
        if len(near):
            lu, lv = np.linalg.norm(Uv), np.linalg.norm(Vv)
            q2 = np.stack([Q @ Uv / lu, Q @ Vv / lv], 1); p2 = np.stack([ii.ravel() * lu, jj.ravel() * lv], 1)
            t2 = cKDTree(q2); KN = min(24, len(near))
            for rr in (0.15, 0.3, 0.6):
                todo = np.nonzero(hit < 0)[0]
                if not len(todo):
                    break
                dd, jx = t2.query(p2[todo], k=KN, distance_upper_bound=rr)
                dd = dd.reshape(len(todo), -1); jx = jx.reshape(len(todo), -1)
                okk = np.isfinite(dd); dv = np.where(okk, dep[np.minimum(jx, len(near) - 1)], -np.inf)
                bst = np.argmax(dv, 1); got = okk.any(1); hit[todo[got]] = near[jx[got, bst[got]]]
    m = hit < 0
    if m.any():
        hit[m] = TREE.query(P[m], k=1)[1]
    lin[y:y + h, x:x + w] = sample_tex(UVC[hit]).reshape(h, SS, w, SS, 3).mean((1, 3))
    alpha[y:y + h, x:x + w] = True; bones_px[y:y + h, x:x + w] = BN.index(cubes[ci]["bone"])

# palette: Meshy's colours boiled down to a few, in a perceptual-ish space; the purple eye colours are kept apart
srgb = lin ** (1 / 2.2) * 255
px = srgb[alpha]
r_, g_, b_ = px[:, 0], px[:, 1], px[:, 2]
eye = (b_ > 70) & (b_ > g_ * 1.4) & (r_ > g_ * 1.15)
head = np.isin(bones_px[alpha], [BN.index("head"), BN.index("jaw")])
white = head & (np.minimum(np.minimum(r_, g_), b_) > 150) & (b_ >= r_ - 4)
body = ~(eye | white)
pal, _ = kmeans2(px[body][rng.choice(body.sum(), min(200000, body.sum()), replace=False)], NPAL, minit="++", seed=7)
q = px.copy()
q[body] = pal[cKDTree(pal).query(px[body])[1]]
q[white] = np.array([235, 232, 240])
ep = np.array([[200, 120, 255], [150, 70, 210], [100, 40, 150]], float)
q[eye] = ep[cKDTree(ep).query(px[eye])[1]]
alb = np.zeros((AH, AW, 4), np.uint8); alb[alpha, :3] = np.clip(q, 0, 255).astype(np.uint8); alb[alpha, 3] = 255
glw = np.zeros((AH, AW, 4), np.uint8)
gm = np.zeros(len(px), bool); gm[eye | white] = True
tmp = np.zeros((alpha.sum(), 4), np.uint8); tmp[gm, :3] = np.clip(q[gm] * 1.1 + 15, 0, 255).astype(np.uint8); tmp[gm, 3] = 255
glw[alpha] = tmp
print("palette", NPAL, "glow texels", int(gm.sum()), flush=True)

# ------------------------------------------------------------------ geo.json
bones_out = {}
for nme, (par, piv, segs) in B.items():
    e = {"name": nme, "pivot": [float(piv[0]), float(piv[2]), float(piv[1])]}
    if par:
        e["parent"] = par
    bones_out[nme] = e
for ci, cu in enumerate(cubes):
    if not cu["vis"]:
        continue
    c = {"origin": cu["origin"], "size": cu["size"], "uv": {}}
    for fc in FACES:
        if (ci, fc) in place:
            x, y, w, h = place[(ci, fc)]
            c["uv"][fc] = {"uv": [x / TPX, y / TPX], "uv_size": [w / TPX, h / TPX]}
    bones_out[cu["bone"]].setdefault("cubes", []).append(c)
geo = {"format_version": "1.12.0", "minecraft:geometry": [{"description": {
    "identifier": "geometry." + NAME, "texture_width": AW // TPX, "texture_height": AH // TPX,
    "visible_bounds_width": 5, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.5, 0]},
    "bones": list(bones_out.values())}]}
for sub in ("geo", "textures/entity"):
    os.makedirs(os.path.join(ASSETS, sub), exist_ok=True)
json.dump(geo, open(os.path.join(ASSETS, "geo", NAME + ".geo.json"), "w"), indent=None, separators=(",", ":"))
Image.fromarray(alb, "RGBA").save(os.path.join(ASSETS, "textures/entity", NAME + ".png"), optimize=True)
Image.fromarray(glw, "RGBA").save(os.path.join(ASSETS, "textures/entity", NAME + "_glowmask.png"), optimize=True)
print("GEO", sum(1 for cu in cubes if cu["vis"]), "cubes", AW, AH, flush=True)

# ------------------------------------------------------------------ Blockbench project with the animations
if BBOUT:
    def uid(s):
        return str(uuid.uuid5(uuid.NAMESPACE_URL, "aof/cave_dweller_clean/" + s))
    els = []; kids = {nme: [] for nme in B}
    for ci, cu in enumerate(cubes):
        if not cu["vis"]:
            continue
        o, s = cu["origin"], cu["size"]
        frm = [-o[0] - s[0], o[1], o[2]]; to = [frm[0] + s[0], o[1] + s[1], o[2] + s[2]]
        faces = {}
        for fc in FACES:
            if (ci, fc) in place:
                x, y, w, h = place[(ci, fc)]
                uvb = [x / TPX, y / TPX, (x + w) / TPX, (y + h) / TPX]
                if fc in ("up", "down"):
                    uvb = [uvb[2], uvb[3], uvb[0], uvb[1]]
                faces[fc] = {"uv": uvb, "texture": 0}
            else:
                faces[fc] = {"uv": [0, 0, 0, 0], "texture": None}
        id_ = uid("c%d" % ci)
        els.append({"name": cu["bone"], "box_uv": False, "rescale": False, "locked": False, "render_order": "default",
                    "allow_mirror_modeling": True, "from": frm, "to": to, "autouv": 0, "color": ci % 8,
                    "origin": [0, 0, 0], "faces": faces, "type": "cube", "uuid": id_})
        kids[cu["bone"]].append(id_)

    def group(nme):
        piv = B[nme][1]
        ch = [group(c) for c in B if B[c][0] == nme]
        return {"name": nme, "origin": [-float(piv[0]), float(piv[2]), float(piv[1])], "rotation": [0, 0, 0], "color": 0, "uuid": uid("g" + nme),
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
