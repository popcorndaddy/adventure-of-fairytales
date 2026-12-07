"""Cave Dweller: the user's Meshy model -> GeckoLib block model (geo.json + painted texture + glowmask) + Blockbench .bbmodel.

No Blender: the Meshy GLB is read directly (cd_glb.py -> data/mesh.npz, every one of its 5.1M triangles). Each bone's part
(cd_rig.py) is filled with half-pixel voxels, merged greedily into boxes (fully buried faces dropped), and every visible
texel takes the colour you see on the Meshy model from that face's side (the first triangle straight in from the face,
its UV, Meshy's own base colour pixel). Purple texels (the eyes) also go into the glowmask.

Axes: model px (x, y, z), front = -Y, Z up  ->  geo file (x, z, y), front = north (-z). Same mapping as the Sentinel.
py -3 cd_export.py <assets_dir> [bbmodel_out]"""
import sys, os, json, math, base64, io, uuid
import numpy as np
from scipy import ndimage
from scipy.spatial import cKDTree
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from cd_rig import B, assign

ASSETS = os.path.abspath(sys.argv[1])
BBOUT = sys.argv[2] if len(sys.argv) > 2 else None
NAME = "cave_dweller"
VOX = float(os.environ.get("CD_VOX", 0.5))        # box grid, px (finer = smoother, more boxes)
TPX = int(os.environ.get("CD_TPX", 8))            # texels per model px (4 per box edge); must divide the atlas width
SIGMA = float(os.environ.get("CD_SIGMA", 0.8))    # surface smoothing (voxels): irons out stair-steps and stray bumps
THR = float(os.environ.get("CD_THR", 0.40))       # ...re-thresholded a little under half so thin claws/teeth survive
SS = int(os.environ.get("CD_SS", 3))              # colour samples per texel edge (SS x SS, averaged: anti-aliased)
R4 = lambda v: round(float(v), 4)

d = np.load(os.path.join(HERE, "data", "mesh.npz"))      # straight from the Meshy GLB (cd_glb.py), full detail
V, T = d["V"].astype(np.float64), d["T"]
W3 = V[T]; UV3 = d["UV"].astype(np.float64)
# surface samples spread over every triangle (~0.055 px apart), each with its own UV: works for dense and low-poly models
_rng = np.random.default_rng(7); e1 = W3[:, 1] - W3[:, 0]; e2 = W3[:, 2] - W3[:, 0]
_ar = 0.5 * np.linalg.norm(np.cross(e1, e2), axis=1)
_k = np.minimum(np.ceil(_ar / 0.003).astype(int), 4000); _k[_k < 1] = 1
_rep = np.repeat(np.arange(len(W3)), _k)
_u = _rng.random(len(_rep)); _v = _rng.random(len(_rep)); _f = _u + _v > 1; _u[_f] = 1 - _u[_f]; _v[_f] = 1 - _v[_f]
C = W3[_rep, 0] + e1[_rep] * _u[:, None] + e2[_rep] * _v[:, None]
UVC = UV3[_rep, 0] * (1 - _u - _v)[:, None] + UV3[_rep, 1] * _u[:, None] + UV3[_rep, 2] * _v[:, None]
del e1, e2, _u, _v, _f
A = np.concatenate([assign(C[i:i + 500000]) for i in range(0, len(C), 500000)])
SP, SB = C, A
print("triangles", len(T), "surface samples", len(C), flush=True)

# ------------------------------------------------------------------ voxels -> boxes per bone
FACES = ("north", "south", "east", "west", "up", "down")
boxes = []          # (bone, lo_b, hi_b (Blender px), hidden set)
for b in [n for n in B if B[n][2]]:
    P = SP[SB == b]
    lo = np.floor(P.min(0) / VOX).astype(int) - 1
    ijk = np.floor(P / VOX).astype(int) - lo
    dims = ijk.max(0) + 2
    occ = np.zeros(dims, bool); occ[ijk[:, 0], ijk[:, 1], ijk[:, 2]] = True
    solid = ndimage.binary_fill_holes(occ)
    if SIGMA > 0:                                            # smooth surface: blur the solid, keep what is mostly inside
        solid = ndimage.binary_fill_holes(ndimage.gaussian_filter(solid.astype(np.float32), SIGMA) > THR)
    lab, n = ndimage.label(solid)
    if n > 1:
        sz = ndimage.sum(solid, lab, range(1, n + 1))
        solid &= np.isin(lab, 1 + np.nonzero(sz >= max(14, 0.04 * sz.max()))[0])   # loose bits would float when it moves
    todo = solid.copy()
    nb = 0
    for (i0, j0, k0) in zip(*np.nonzero(solid)):
        if not todo[i0, j0, k0]:
            continue
        i1 = i0 + 1
        while i1 < dims[0] and todo[i1, j0, k0]:
            i1 += 1
        j1 = j0 + 1
        while j1 < dims[1] and todo[i0:i1, j1, k0].all():
            j1 += 1
        k1 = k0 + 1
        while k1 < dims[2] and todo[i0:i1, j0:j1, k1].all():
            k1 += 1
        todo[i0:i1, j0:j1, k0:k1] = False
        hide = set()
        # Blender axes: x -> file x (west=+x, east=-x), y -> file z (north=-y), z -> file y (up=+z)
        for ax, a0, a1, neg, pos in ((0, i0, i1, "east", "west"), (1, j0, j1, "north", "south"), (2, k0, k1, "down", "up")):
            for nm, edge in ((neg, a0 - 1), (pos, a1)):
                if edge < 0 or edge >= dims[ax]:
                    continue
                sl = [slice(i0, i1), slice(j0, j1), slice(k0, k1)]; sl[ax] = edge
                if solid[tuple(sl)].all():
                    hide.add(nm)
        if len(hide) == 6:
            continue
        mn = (np.array([i0, j0, k0]) + lo) * VOX; mx = (np.array([i1, j1, k1]) + lo) * VOX
        boxes.append((b, mn, mx, hide)); nb += 1
    print("bone", b, "voxels", int(solid.sum()), "boxes", nb, flush=True)
print("TOTAL boxes", len(boxes), flush=True)

# ------------------------------------------------------------------ atlas
faces_all = []
for bi, (b, mn, mx, hide) in enumerate(boxes):
    sx, sy, sz = mx[0] - mn[0], mx[2] - mn[2], mx[1] - mn[1]          # file x, y(up), z(depth)
    dims = {"north": (sx, sy), "south": (sx, sy), "east": (sz, sy), "west": (sz, sy), "up": (sx, sz), "down": (sx, sz)}
    for f in FACES:
        if f not in hide:
            w, h = dims[f]
            faces_all.append((bi, f, int(round(w * TPX)), int(round(h * TPX))))
tot = sum((w + 1) * (h + 1) for _, _, w, h in faces_all)
AW = 256
while AW * AW < tot * 1.25:
    AW *= 2
AH = AW


def pack(AW, AH):
    x = y = rowh = 0; out = {}
    for bi, f, w, h in sorted(faces_all, key=lambda q: (-q[3], -q[2])):
        if x + w > AW:
            x = 0; y += rowh; rowh = 0
        if y + h > AH:
            return None
        out[(bi, f)] = (x, y, w, h); x += w + 1; rowh = max(rowh, h + 1)
    return out, y + rowh


r = pack(AW, AH)
while r is None:
    AH *= 2; r = pack(AW, AH)
place, used = r
while AH // 2 >= used and AH > AW // 2:
    AH //= 2
print("atlas", AW, "x", AH, "faces", len(faces_all), flush=True)

# ------------------------------------------------------------------ paint
tex = np.asarray(Image.open(os.path.join(HERE, "data", str(d["tex"]))).convert("RGB"))   # Meshy's own base colour
TH, TW = tex.shape[:2]
alb = np.zeros((AH, AW, 4), np.uint8)
glw = np.zeros((AH, AW, 4), np.uint8)


def face_frame(f, lo, hi):
    """file-space box lo/hi -> (P0, U, V): texel (a, b) in [0,1]^2 lies at P0 + U*a + V*b (file px). Matches GeckoLib."""
    x0, y0, z0 = lo; x1, y1, z1 = hi
    if f == "north": return np.array([x0, y1, z0]), np.array([x1 - x0, 0, 0]), np.array([0, y0 - y1, 0])
    if f == "south": return np.array([x1, y1, z1]), np.array([x0 - x1, 0, 0]), np.array([0, y0 - y1, 0])
    if f == "east": return np.array([x0, y1, z1]), np.array([0, 0, z0 - z1]), np.array([0, y0 - y1, 0])
    if f == "west": return np.array([x1, y1, z0]), np.array([0, 0, z1 - z0]), np.array([0, y0 - y1, 0])
    if f == "up": return np.array([x0, y1, z1]), np.array([x1 - x0, 0, 0]), np.array([0, 0, z0 - z1])
    return np.array([x0, y0, z0]), np.array([x1 - x0, 0, 0]), np.array([0, 0, z1 - z0])


all_pts = []; all_idx = []; all_n = []
NRM_B = {"north": (0, -1, 0), "south": (0, 1, 0), "east": (-1, 0, 0), "west": (1, 0, 0), "up": (0, 0, 1), "down": (0, 0, -1)}
for bi, (b, mn, mx, hide) in enumerate(boxes):
    lo = np.array([mn[0], mn[2], mn[1]]); hi = np.array([mx[0], mx[2], mx[1]])
    for f in FACES:
        if (bi, f) not in place:
            continue
        x, y, w, h = place[(bi, f)]
        P0, U, Vv = face_frame(f, lo, hi)
        ii, jj = np.meshgrid((np.arange(w * SS) + 0.5) / (w * SS), (np.arange(h * SS) + 0.5) / (h * SS))
        pf = P0 + U * ii[..., None] + Vv * jj[..., None]                   # file px, SS x SS sub-samples per texel
        pb = pf[..., [0, 2, 1]].reshape(-1, 3)                             # model px
        all_pts.append(pb); all_n.append(np.tile(NRM_B[f], (len(pb), 1)))
        yy, xx = np.meshgrid(np.arange(h * SS) // SS + y, np.arange(w * SS) // SS + x, indexing="ij")
        all_idx.append(np.stack([yy.ravel(), xx.ravel()], 1))
Pq = np.concatenate(all_pts); Iq = np.concatenate(all_idx)
# each texel takes the colour you SEE on the model from that face's side: a ray straight in from just outside the face
# (pure Python: the first of Meshy's triangles along that line), then its UV, then the texture's own pixel (no blending)
Nq = np.concatenate(all_n)
hit = np.full(len(Pq), -1, np.int64)
for ax in range(3):
    oth = [q for q in range(3) if q != ax]
    sel = np.nonzero(Nq[:, ax] != 0)[0]
    if not len(sel):
        continue
    tr2 = cKDTree(C[:, oth])
    for r in (0.06, 0.12, 0.25):                              # a thin ray first; wider only where it slips through a gap
        todo = sel[hit[sel] < 0]
        for c0 in range(0, len(todo), 40000):
            ch = todo[c0:c0 + 40000]
            lists = tr2.query_ball_point(Pq[ch][:, oth], r, workers=-1)
            ln = np.fromiter((len(l) for l in lists), int, len(lists))
            if ln.sum() == 0:
                continue
            cand = np.concatenate([np.asarray(l, np.int64) for l in lists if len(l)])
            row = np.repeat(np.arange(len(ch)), ln)
            sg = Nq[ch[row], ax]
            tdist = (Pq[ch[row], ax] + sg * 0.9 - C[cand, ax]) * sg  # distance travelled in from just outside the face
            ok = (tdist >= 0) & (tdist <= 2.6)
            row, cand, tdist = row[ok], cand[ok], tdist[ok]
            o = np.lexsort((tdist, row)); row, cand = row[o], cand[o]
            first = np.unique(row, return_index=True)[1]
            hit[ch[row[first]]] = cand[first]
miss = hit < 0
print("texels", len(Pq), "seen by ray", int((~miss).sum()), "nearest fallback", int(miss.sum()), flush=True)
if miss.any():
    hit[miss] = cKDTree(C).query(Pq[miss], k=1)[1]
uvq = UVC[hit]
px = np.clip((uvq[:, 0] % 1.0 * TW).astype(int), 0, TW - 1); py = np.clip((uvq[:, 1] % 1.0 * TH).astype(int), 0, TH - 1)   # glTF UVs: v runs down the image
sub = tex[py, px].astype(np.float32) ** 2.2                   # average the sub-samples in linear light
key = Iq[:, 0] * AW + Iq[:, 1]
uk, inv = np.unique(key, return_inverse=True)
acc_ = np.zeros((len(uk), 3)); np.add.at(acc_, inv, sub); cnt = np.bincount(inv)
col = (acc_ / cnt[:, None]) ** (1 / 2.2)
Iq = np.stack([uk // AW, uk % AW], 1)
alb[Iq[:, 0], Iq[:, 1], :3] = np.clip(col, 0, 255).astype(np.uint8); alb[Iq[:, 0], Iq[:, 1], 3] = 255
r_, g_, b_ = col[:, 0], col[:, 1], col[:, 2]
eye = (b_ > 70) & (b_ > g_ * 1.4) & (r_ > g_ * 1.15)
gl = np.clip(col[eye] * 1.6 + 20, 0, 255)
glw[Iq[eye, 0], Iq[eye, 1], :3] = gl.astype(np.uint8); glw[Iq[eye, 0], Iq[eye, 1], 3] = 255
print("glow texels", int(eye.sum()), flush=True)

# ------------------------------------------------------------------ geo.json
bones_out = {}
for n, (par, piv, segs) in B.items():
    e = {"name": n, "pivot": [R4(piv[0]), R4(piv[2]), R4(piv[1])]}
    if par:
        e["parent"] = par
    bones_out[n] = e
for bi, (b, mn, mx, hide) in enumerate(boxes):
    cube = {"origin": [R4(mn[0]), R4(mn[2]), R4(mn[1])], "size": [R4(mx[0] - mn[0]), R4(mx[2] - mn[2]), R4(mx[1] - mn[1])], "uv": {}}
    for f in FACES:
        if (bi, f) in place:
            x, y, w, h = place[(bi, f)]
            cube["uv"][f] = {"uv": [x / TPX, y / TPX], "uv_size": [w / TPX, h / TPX]}
    bones_out[b].setdefault("cubes", []).append(cube)
geo = {"format_version": "1.12.0", "minecraft:geometry": [{"description": {
    "identifier": "geometry." + NAME, "texture_width": AW // TPX, "texture_height": AH // TPX,
    "visible_bounds_width": 5, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.5, 0]},
    "bones": list(bones_out.values())}]}
for sub in ("geo", "textures/entity"):
    os.makedirs(os.path.join(ASSETS, sub), exist_ok=True)
json.dump(geo, open(os.path.join(ASSETS, "geo", NAME + ".geo.json"), "w"), separators=(",", ":"))
Image.fromarray(alb, "RGBA").save(os.path.join(ASSETS, "textures/entity", NAME + ".png"), optimize=True)
Image.fromarray(glw, "RGBA").save(os.path.join(ASSETS, "textures/entity", NAME + "_glowmask.png"), optimize=True)
print("GEO", len(boxes), "cubes", AW, AH, flush=True)

# ------------------------------------------------------------------ Blockbench project (bedrock entity, per-face UV)
if BBOUT:
    def uid(s):
        return str(uuid.uuid5(uuid.NAMESPACE_URL, "aof/cave_dweller/" + s))
    els = []; kids = {n: [] for n in B}
    for bi, (b, mn, mx, hide) in enumerate(boxes):
        o = [mn[0], mn[2], mn[1]]; s = [mx[0] - mn[0], mx[2] - mn[2], mx[1] - mn[1]]
        frm = [-o[0] - s[0], o[1], o[2]]; to = [frm[0] + s[0], o[1] + s[1], o[2] + s[2]]
        faces = {}
        for f in FACES:
            if (bi, f) in place:
                x, y, w, h = place[(bi, f)]
                uvb = [x / TPX, y / TPX, (x + w) / TPX, (y + h) / TPX]
                if f in ("up", "down"):
                    uvb = [uvb[2], uvb[3], uvb[0], uvb[1]]
                faces[f] = {"uv": [R4(q) for q in uvb], "texture": 0}
            else:
                faces[f] = {"uv": [0, 0, 0, 0], "texture": None}
        id_ = uid("c%d" % bi)
        els.append({"name": b, "box_uv": False, "rescale": False, "locked": False, "render_order": "default", "allow_mirror_modeling": True,
                    "from": [R4(q) for q in frm], "to": [R4(q) for q in to], "autouv": 0, "color": 0,
                    "origin": [R4(-B[b][1][0]), R4(B[b][1][2]), R4(B[b][1][1])], "faces": faces, "type": "cube", "uuid": id_})
        kids[b].append(id_)

    def group(n):
        piv = B[n][1]
        ch = [group(c) for c in B if B[c][0] == n]
        return {"name": n, "origin": [R4(-piv[0]), R4(piv[2]), R4(piv[1])], "rotation": [0, 0, 0], "color": 0, "uuid": uid("g" + n),
                "export": True, "mirror_uv": False, "isOpen": n in ("root", "body", "chest"), "locked": False, "visibility": True,
                "autouv": 0, "children": kids[n] + ch}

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
