"""Pictures of the Meshy GLB alone (front, 3/4, side, back, top) from data/mesh.npz, no Blender. py -3 cd_look.py out.png"""
import sys, os, numpy as np
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
d = np.load(os.path.join(HERE, "data", "mesh.npz")); V, T = d["V"].astype(float), d["T"]; W3 = V[T]
tex = np.asarray(Image.open(os.path.join(HERE, "data", str(d["tex"]))).convert("RGB")); TH, TW = tex.shape[:2]
# dense surface samples (low-poly models have big triangles)
rng = np.random.default_rng(1); e1 = W3[:, 1] - W3[:, 0]; e2 = W3[:, 2] - W3[:, 0]
nrm = np.cross(e1, e2); ar = 0.5 * np.linalg.norm(nrm, axis=1); nrm /= (2 * ar[:, None] + 1e-12)
k = np.minimum(np.ceil(ar / 0.003).astype(int) + 1, 3000); rep = np.repeat(np.arange(len(W3)), k)
u = rng.random(len(rep)); v = rng.random(len(rep)); fl = u + v > 1; u[fl] = 1 - u[fl]; v[fl] = 1 - v[fl]
P = W3[rep, 0] + e1[rep] * u[:, None] + e2[rep] * v[:, None]
UV = d["UV"]; uv = UV[rep, 0] * (1 - u - v)[:, None] + UV[rep, 1] * u[:, None] + UV[rep, 2] * v[:, None]
col = tex[np.clip((uv[:, 1] % 1 * TH).astype(int), 0, TH - 1), np.clip((uv[:, 0] % 1 * TW).astype(int), 0, TW - 1)].astype(float)
N = nrm[rep]; L = np.array([-0.45, -0.6, 0.65]); L /= np.linalg.norm(L)
W, H, SC = 400, 400, 10.0
def view(yaw, pitch):
    cy, sy, cp, sp = np.cos(yaw), np.sin(yaw), np.cos(pitch), np.sin(pitch)
    return np.array([[1, 0, 0], [0, cp, -sp], [0, sp, cp]]) @ np.array([[cy, -sy, 0], [sy, cy, 0], [0, 0, 1]])
tiles = []
for yaw, pitch in ((0, 0.1), (-0.75, 0.3), (np.pi / 2, 0.05), (np.pi, 0.1), (0, 1.5)):
    R = view(yaw, pitch); Q = (P - [0, 0, 16]) @ R.T
    sh = 0.4 + 0.6 * np.abs(N @ L); c = np.clip(col * sh[:, None], 0, 255).astype(np.uint8)
    uu = (Q[:, 0] * SC + W / 2).astype(int); vv = (H / 2 - Q[:, 2] * SC).astype(int)
    img = np.full((H, W, 3), 58, np.uint8); o = np.argsort(-Q[:, 1])
    for dx in (0, 1):
        for dy in (0, 1):
            a, b = uu[o] + dx, vv[o] + dy; ok = (a >= 0) & (a < W) & (b >= 0) & (b < H); img[b[ok], a[ok]] = c[o][ok]
    tiles.append(img)
Image.fromarray(np.concatenate(tiles, 1)).save(sys.argv[1]); print("LOOK", len(P), "samples")
