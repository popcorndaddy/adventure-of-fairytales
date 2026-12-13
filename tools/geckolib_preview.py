"""Pose a GeckoLib model at given animation times and draw it (no Blender): each cube face's texels are placed in 3D,
moved by the bone chain exactly as GeckoLib does (internal space = file x negated; per bone: translate by the animated
position, then rotate Z, Y, X about the pivot, with file x and y rotation negated), lit by face normal and drawn with a
z-buffer.  Output: one row per time, one column per camera angle.

py -3 tools/geckolib_preview.py <geo.json> <texture.png> <animation.json> <anim name> <t1,t2,..> <out.png> [--size 360]"""
import sys, json, math, numpy as np
from PIL import Image, ImageDraw

geo_p, tex_p, anim_p, aname, times, out_p = sys.argv[1:7]
SIZE = int(sys.argv[sys.argv.index("--size") + 1]) if "--size" in sys.argv else 360
g = json.load(open(geo_p))["minecraft:geometry"][0]
TW = g["description"]["texture_width"]
tex = np.asarray(Image.open(tex_p).convert("RGB")); K = tex.shape[1] / TW
anims = json.load(open(anim_p))["animations"]
A = anims[aname if aname.startswith("animation.") else next(k for k in anims if k.endswith("." + aname))]
bones = {b["name"]: b for b in g["bones"]}


def Rx(a): c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def Ry(a): c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def Rz(a): c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
def rot_int(r): return Rz(math.radians(r[2])) @ Ry(math.radians(-r[1])) @ Rx(math.radians(-r[0]))


def sample(ch, t):
    """value of a channel at time t (linear between keys)"""
    if isinstance(ch, list): return np.array(ch, float)
    ks = sorted((float(k), (v["post"] if isinstance(v, dict) else v)) for k, v in ch.items())
    if t <= ks[0][0]: return np.array(ks[0][1], float)
    for (t0, v0), (t1, v1) in zip(ks, ks[1:]):
        if t <= t1:
            f = (t - t0) / (t1 - t0) if t1 > t0 else 1
            return np.array(v0, float) * (1 - f) + np.array(v1, float) * f
    return np.array(ks[-1][1], float)


# texels of every cube in bone-local internal coords
NRM = {"north": (0, 0, -1), "south": (0, 0, 1), "east": (-1, 0, 0), "west": (1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}
pts, nrm, col, bid = [], [], [], []
names = list(bones)
for bi, n in enumerate(names):
    for cu in bones[n].get("cubes", []):
        o = np.array(cu["origin"], float); s = np.array(cu["size"], float); x0, y0, z0 = o; x1, y1, z1 = o + s
        F = {"north": ([x0, y1, z0], [x1 - x0, 0, 0], [0, y0 - y1, 0]), "south": ([x1, y1, z1], [x0 - x1, 0, 0], [0, y0 - y1, 0]),
             "east": ([x0, y1, z1], [0, 0, z0 - z1], [0, y0 - y1, 0]), "west": ([x1, y1, z0], [0, 0, z1 - z0], [0, y0 - y1, 0]),
             "up": ([x0, y1, z1], [x1 - x0, 0, 0], [0, 0, z0 - z1]), "down": ([x0, y0, z0], [x1 - x0, 0, 0], [0, 0, z1 - z0])}
        Rc = rot_int(cu["rotation"]) if "rotation" in cu else None
        pc = np.array(cu.get("pivot", [0, 0, 0]), float) * [-1, 1, 1]
        for f, fu in cu.get("uv", {}).items():
            P0, U, V = (np.array(q, float) for q in F[f])
            w, h = max(1, round(fu["uv_size"][0] * K)), max(1, round(fu["uv_size"][1] * K))
            step = max(1, int(max(w, h) / 24))                  # cap texels per face for speed
            ii, jj = np.meshgrid((np.arange(0, w, step) + .5) / w, (np.arange(0, h, step) + .5) / h)
            p = (P0 + U * ii[..., None] + V * jj[..., None]).reshape(-1, 3) * [-1, 1, 1]
            nn = np.tile(np.array(NRM[f], float) * [-1, 1, 1], (len(p), 1))
            if Rc is not None: p = (p - pc) @ Rc.T + pc; nn = nn @ Rc.T
            rr = np.clip(round(fu["uv"][1] * K) + (np.arange(0, h, step)), 0, tex.shape[0] - 1)
            cc = np.clip(round(fu["uv"][0] * K) + (np.arange(0, w, step)), 0, tex.shape[1] - 1)
            pts.append(p); nrm.append(nn); col.append(tex[rr][:, cc].reshape(-1, 3)); bid.append(np.full(len(p), bi))
pts, nrm, col, bid = np.concatenate(pts), np.concatenate(nrm), np.concatenate(col).astype(float), np.concatenate(bid)


def world(t):
    M = {}
    def get(n):
        if n in M: return M[n]
        b = bones[n]; piv = np.array(b["pivot"], float) * [-1, 1, 1]
        ch = A["bones"].get(n, {})
        r = np.array(b.get("rotation", [0, 0, 0]), float) + (sample(ch["rotation"], t) if "rotation" in ch else 0)
        pos = (sample(ch["position"], t) if "position" in ch else np.zeros(3)) * [-1, 1, 1]
        R = rot_int(r); L = np.eye(4); L[:3, :3] = R; L[:3, 3] = piv + pos - R @ piv
        P = get(b["parent"]) if b.get("parent") in bones else np.eye(4)
        M[n] = P @ L; return M[n]
    for n in names: get(n)
    return M


LIGHT = np.array([-0.5, 0.7, -0.5]); LIGHT /= np.linalg.norm(LIGHT)
lo, hi = pts.min(0), pts.max(0); span = (hi - lo).max() * 1.25; cen = (lo + hi) / 2
rows = []
TS = [float(q) for q in times.split(",")]
for t in TS:
    M = world(t); Ms = np.stack([M[n] for n in names])
    W = np.einsum("nij,nj->ni", Ms[bid][:, :3, :3], pts) + Ms[bid][:, :3, 3]
    N = np.einsum("nij,nj->ni", Ms[bid][:, :3, :3], nrm)
    W = W * [-1, 1, 1]; N = N * [-1, 1, 1]                        # back to file space for viewing
    tiles = []
    for yaw in (math.radians(200), math.radians(250), math.radians(290)):      # front-left 3/4, side, back-ish 3/4
        c_, s_ = math.cos(yaw), math.sin(yaw)
        X = (W[:, 0] - cen[0]) * c_ - (W[:, 2] - cen[2]) * s_; Z = (W[:, 0] - cen[0]) * s_ + (W[:, 2] - cen[2]) * c_
        Y = W[:, 1]
        sc = SIZE / span; u = (X * sc + SIZE / 2).astype(int); v = (SIZE * 0.95 - Y * sc).astype(int)
        sh = 0.45 + 0.55 * np.clip(N @ LIGHT, 0, 1)
        cc = np.clip(col * sh[:, None], 0, 255).astype(np.uint8)
        img = np.full((SIZE, SIZE, 3), 46, np.uint8); zb = np.full((SIZE, SIZE), np.inf)
        o = np.argsort(-Z)
        for dx in (0, 1, 2):
            for dy in (0, 1, 2):
                uu, vv = u[o] + dx, v[o] + dy; ok = (uu >= 0) & (uu < SIZE) & (vv >= 0) & (vv < SIZE)
                img[vv[ok], uu[ok]] = cc[o][ok]
        im = Image.fromarray(img); ImageDraw.Draw(im).text((6, 6), "t=%.2fs" % t, fill=(255, 255, 255)); tiles.append(np.asarray(im))
    rows.append(np.concatenate(tiles, 1))
Image.fromarray(np.concatenate(rows, 0)).save(out_p)
print("POSE", aname, TS, out_p, len(pts), "texels")
