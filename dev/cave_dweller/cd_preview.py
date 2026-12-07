"""No-Blender preview: draws the Meshy GLB (every triangle, its own texture) next to the block model (every painted
texel) from the same camera with the same light, by z-buffered point splatting. py -3 cd_preview.py <geo> <png> <out.png>"""
import sys, os, json, numpy as np
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
geo_p, png_p, out_p = sys.argv[1:4]
CLOSE = "--close" in sys.argv          # close-up of the head, maw and front claws
W, H, SC = (520, 420, 17.0) if CLOSE else (520, 330, 7.5)
CEN = np.array([0.0, 0.0, 15.0]) if CLOSE else None                      # image px per model px
LIGHT = np.array([-0.45, -0.6, 0.65]); LIGHT /= np.linalg.norm(LIGHT)

def view(yaw, pitch):
    cy, sy, cp, sp = np.cos(yaw), np.sin(yaw), np.cos(pitch), np.sin(pitch)
    Rz = np.array([[cy, -sy, 0], [sy, cy, 0], [0, 0, 1]]); Rx = np.array([[1, 0, 0], [0, cp, -sp], [0, sp, cp]])
    return Rx @ Rz

def splat(P, N, col, R, r):
    Q = P @ R.T                                 # x right, y depth (into screen = +y), z up
    if CEN is not None:
        c_ = np.array([0.0, -16.0, 15.0]) @ R.T; Q = Q - c_; Q[:, 2] += 330 / SC * 0.0 + (H * 0.86 - H / 2) / SC
    sh = 0.45 + 0.55 * np.abs(N @ LIGHT)
    c = np.clip(col * sh[:, None], 0, 255)
    u = (Q[:, 0] * SC + W / 2).astype(int); v = (H * 0.86 - Q[:, 2] * SC).astype(int)
    img = np.full((H, W, 3), 58, np.uint8); zb = np.full((H, W), np.inf)
    o = np.argsort(-Q[:, 1])                    # far first, near overwrite
    for dx in range(r):
        for dy in range(r):
            uu, vv = u[o] + dx, v[o] + dy; ok = (uu >= 0) & (uu < W) & (vv >= 0) & (vv < H)
            img[vv[ok], uu[ok]] = c[o][ok]
    return img

# the GLB
d = np.load(os.path.join(HERE, "data", "mesh.npz")); V, T = d["V"].astype(float), d["T"]; W3 = V[T]
tex = np.asarray(Image.open(os.path.join(HERE, "data", str(d["tex"]))).convert("RGB")); TH, TW = tex.shape[:2]
rng = np.random.default_rng(1); e1 = W3[:, 1] - W3[:, 0]; e2 = W3[:, 2] - W3[:, 0]
nr = np.cross(e1, e2); ar = 0.5 * np.linalg.norm(nr, axis=1); nr /= (2 * ar[:, None] + 1e-12)
k = np.minimum(np.ceil(ar / (0.002 if CLOSE else 0.006)).astype(int), 4000); k[k < 1] = 1; rep = np.repeat(np.arange(len(W3)), k)
u = rng.random(len(rep)); v = rng.random(len(rep)); fl = u + v > 1; u[fl] = 1 - u[fl]; v[fl] = 1 - v[fl]
Pg = W3[rep, 0] + e1[rep] * u[:, None] + e2[rep] * v[:, None]; Ng = nr[rep]
UV3 = d["UV"]; uv = UV3[rep, 0] * (1 - u - v)[:, None] + UV3[rep, 1] * u[:, None] + UV3[rep, 2] * v[:, None]
Cg = tex[np.clip((uv[:, 1] % 1 * TH).astype(int), 0, TH - 1), np.clip((uv[:, 0] % 1 * TW).astype(int), 0, TW - 1)].astype(float)
# the blocks: every texel of every face, at its 3D spot
g = json.load(open(geo_p))["minecraft:geometry"][0]; tw = g["description"]["texture_width"]
at = np.asarray(Image.open(png_p).convert("RGB")); k = at.shape[1] / tw
Pb, Nb, Cb = [], [], []
NRM = {"north": (0, -1, 0), "south": (0, 1, 0), "east": (-1, 0, 0), "west": (1, 0, 0), "up": (0, 0, 1), "down": (0, 0, -1)}
for bone in g["bones"]:
    for cu in bone.get("cubes", []):
        o = np.array(cu["origin"]); s = np.array(cu["size"]); lo, hi = o, o + s       # file (x, y up, z)
        x0, y0, z0 = lo; x1, y1, z1 = hi
        F = {"north": ([x0, y1, z0], [x1 - x0, 0, 0], [0, y0 - y1, 0]), "south": ([x1, y1, z1], [x0 - x1, 0, 0], [0, y0 - y1, 0]),
             "east": ([x0, y1, z1], [0, 0, z0 - z1], [0, y0 - y1, 0]), "west": ([x1, y1, z0], [0, 0, z1 - z0], [0, y0 - y1, 0]),
             "up": ([x0, y1, z1], [x1 - x0, 0, 0], [0, 0, z0 - z1]), "down": ([x0, y0, z0], [x1 - x0, 0, 0], [0, 0, z1 - z0])}
        for f, fu in cu["uv"].items():
            P0, U, Vv = (np.array(q, float) for q in F[f])
            u0, v0 = fu["uv"]; w_, h_ = fu["uv_size"]; wt, ht = max(1, round(w_ * k)), max(1, round(h_ * k))
            ii, jj = np.meshgrid((np.arange(wt) + .5) / wt, (np.arange(ht) + .5) / ht)
            pf = P0 + U * ii[..., None] + Vv * jj[..., None]
            Pb.append(pf[..., [0, 2, 1]].reshape(-1, 3)); Nb.append(np.tile(NRM[f], (wt * ht, 1)))
            rr = np.clip(round(v0 * k) + np.arange(ht), 0, at.shape[0] - 1); cc = np.clip(round(u0 * k) + np.arange(wt), 0, at.shape[1] - 1)
            Cb.append(at[rr][:, cc].reshape(-1, 3))
Pb, Nb, Cb = np.concatenate(Pb), np.concatenate(Nb).astype(float), np.concatenate(Cb).astype(float)
rows = []
for yaw, pitch in (((0.0, 0.12), (-0.75, 0.3)) if CLOSE else ((0.0, 0.12), (-0.75, 0.3), (np.pi / 2, 0.08))):
    R = view(yaw, pitch)
    rows.append(np.concatenate([splat(Pg, Ng, Cg, R, 2), np.full((H, 6, 3), 255, np.uint8), splat(Pb, Nb, Cb, R, 4 if CLOSE else 2)], 1))
Image.fromarray(np.concatenate(rows, 0)).save(out_p)
print("PREVIEW", out_p, len(Pg), "glb points", len(Pb), "block texels")
