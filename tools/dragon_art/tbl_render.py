"""Renders an Ice and Fire Tabula dragon model (.tbl) with any texture, for skin and model-extra previews.
Box UV like Minecraft's ModelPart; part transforms translate(pivot) * Rz * Ry * Rx, children inherit.
Software z-buffer, nearest texture lookup, simple light. Reference files are read from the I&F jar (not committed).
python3 tbl_render.py <model.tbl> <texture.png> <out.png> [yaw] [pitch] [extras.json]"""
import json, math, sys, zipfile
import numpy as np
from PIL import Image

def rot(axis, deg):
    a = math.radians(deg); c, s = math.cos(a), math.sin(a)
    if axis == 'x': return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
    if axis == 'y': return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])

def faces_of(cube, M, T, tw, th, out, scale_uv, key='dragon'):
    w, h, d = cube['dimensions']; ox, oy, oz = cube['offset']; u, v = cube['txOffset']
    x0, y0, z0, x1, y1, z1 = ox, oy, oz, ox + w, oy + h, oz + d
    P = lambda x, y, z: M @ np.array([x, y, z]) + T
    # (corners in u,v order: top-left, top-right, bottom-right, bottom-left), uv rect
    F = [
        ([P(x0, y0, z0), P(x1, y0, z0), P(x1, y0, z1), P(x0, y0, z1)], (u + d, v, w, d)),               # top (model -y)
        ([P(x0, y1, z1), P(x1, y1, z1), P(x1, y1, z0), P(x0, y1, z0)], (u + d + w, v, w, d)),           # bottom
        ([P(x0, y0, z1), P(x0, y0, z0), P(x0, y1, z0), P(x0, y1, z1)], (u, v + d, d, h)),               # -x side
        ([P(x0, y0, z0), P(x1, y0, z0), P(x1, y1, z0), P(x0, y1, z0)], (u + d, v + d, w, h)),           # front (-z)
        ([P(x1, y0, z0), P(x1, y0, z1), P(x1, y1, z1), P(x1, y1, z0)], (u + d + w, v + d, d, h)),       # +x side
        ([P(x1, y0, z1), P(x0, y0, z1), P(x0, y1, z1), P(x1, y1, z1)], (u + 2 * d + w, v + d, w, h)),   # back (+z)
    ]
    for corners, (fu, fv, fw, fh) in F:
        if fw <= 0 or fh <= 0: continue
        out.append((corners, (fu * scale_uv, fv * scale_uv, fw * scale_uv, fh * scale_uv), cube.get('txMirror', False), key))

def walk(cubes, M, T, tw, th, out, scale_uv):
    for c in cubes:
        if c.get('hidden'): continue
        if all(v == 0 for v in c['dimensions']):          # an invisible helper part: only its transform matters
            px, py, pz = c['position']; rx, ry, rz = c['rotation']
            walk(c.get('children', []), M @ rot('z', rz) @ rot('y', ry) @ rot('x', rx), M @ np.array([px, py, pz]) + T, tw, th, out, scale_uv); continue
        px, py, pz = c['position']; rx, ry, rz = c['rotation']
        T2 = M @ np.array([px, py, pz]) + T
        M2 = M @ rot('z', rz) @ rot('y', ry) @ rot('x', rx)
        if 'scale3' in c: M2 = M2 @ np.diag(c['scale3'])
        k = c.get('tex', 'dragon')
        faces_of(c, M2, T2, tw, th, out, scale_uv if k == 'dragon' else EXTRA_SCALE.get(k, 1), k)
        walk(c.get('children', []), M2, T2, tw, th, out, scale_uv)

STAGE = [5]
EXTRA_SCALE = {}          # an extra texture drawn at N times its layout size (the game divides by the JSON size)
GROWTH = {1: 0, 2: .45, 3: .7, 4: .9, 5: 1}

def load(tbl, extras=None):
    z = zipfile.ZipFile(tbl); d = json.loads(z.read('model.json'))
    cubes = list(d['cubes'])
    for g in d.get('cubeGroups', []): cubes += g.get('cubes', [])
    if extras:                                            # our extra parts (assets/aof_buddies/dragon_extras/*.json), hung on their parents
        index = {}
        def walk(cs):
            for c in cs: index[c['name']] = c; walk(c.get('children', []))
        walk(cubes)
        for p in json.load(open(extras))['parts']:
            par = index.get(p['parent'])
            if par is None: raise SystemExit('no parent ' + p['parent'])
            sx, sy, sz = p.get('scale', [1, 1, 1])
            c = {'minStage': p.get('minStage', 1), 'grows': p.get('grows', False), 'name': p['name'], 'dimensions': p['dims'], 'position': p['pos'], 'offset': p['offset'], 'rotation': p['rot'],
                 'txOffset': p['uv'], 'tex': p.get('tex', 'dragon'), 'scale3': [sx, sy, sz], 'children': []}
            if p.get('minStage', 1) > STAGE[0] or (p.get('grows') and GROWTH[STAGE[0]] <= 0): c['hidden'] = True
            if p.get('grows'): c['scale3'] = [v * GROWTH[STAGE[0]] for v in c['scale3']]
            par.setdefault('children', []).append(c); index[c['name']] = c
    return d, cubes

def subtree(cubes, name, M=None, T=None):
    """The named part with its children, plus the transform its ancestors give it, for close-ups."""
    M = np.eye(3) if M is None else M; T = np.zeros(3) if T is None else T
    for c in cubes:
        px, py, pz = c['position']; rx, ry, rz = c['rotation']
        T2 = M @ np.array([px, py, pz]) + T; M2 = M @ rot('z', rz) @ rot('y', ry) @ rot('x', rx)
        if c['name'] == name: return c, M, T
        r = subtree(c.get('children', []), name, M2, T2)
        if r: return r
    return None

def render(tbl, tex_path, yaw=210, pitch=18, size=(900, 620), extras=None, glow_path=None, parts=None, only=None, extra_tex=None):
    d, cubes = load(tbl, parts)
    tex = texd = np.asarray(Image.open(tex_path).convert('RGBA')).astype(np.float32)
    texs = {k: np.asarray(Image.open(v).convert('RGBA')).astype(np.float32) for k, v in (extra_tex or {}).items()}
    glow = np.asarray(Image.open(glow_path).convert('RGBA')).astype(np.float32) if glow_path else None
    scale_uv = tex.shape[1] / d['textureWidth']
    faces = []
    if only:
        c, M0, T0 = subtree(cubes, only); walk([c], M0, T0, d['textureWidth'], d['textureHeight'], faces, scale_uv)
    else: walk(cubes, np.eye(3), np.zeros(3), d['textureWidth'], d['textureHeight'], faces, scale_uv)
    if extras: faces += extras(scale_uv)
    V = rot('x', pitch) @ rot('y', yaw) @ np.diag([1, -1, 1])           # model y is down
    pts = np.array([[V @ p for p in f[0]] for f in faces])               # (n, 4, 3)
    lo, hi = pts.reshape(-1, 3).min(0), pts.reshape(-1, 3).max(0)
    W, H = size; s = min((W - 40) / (hi[0] - lo[0]), (H - 40) / (hi[1] - lo[1]))
    img = np.zeros((H, W, 4), np.float32); zb = np.full((H, W), -1e9)
    light = np.array([.4, .8, -.45]); light /= np.linalg.norm(light)
    for (corners, (fu, fv, fw, fh), mirror, key), q in zip(faces, pts):
        tex = texs.get(key, texd)
        sx = (q[:, 0] - lo[0]) * s + 20; sy = H - ((q[:, 1] - lo[1]) * s + 20); sz = q[:, 2]
        n = np.cross(q[1] - q[0], q[3] - q[0]); ln = np.linalg.norm(n)
        if ln < 1e-9: continue
        shade = .55 + .45 * abs(np.dot(n / ln, light))
        uvs = np.array([[0, 0], [1, 0], [1, 1], [0, 1]], np.float32)
        if mirror: uvs[:, 0] = 1 - uvs[:, 0]
        for tri in ((0, 1, 2), (0, 2, 3)):
            ax, ay = sx[list(tri)], sy[list(tri)]
            x0, x1 = int(max(0, np.floor(ax.min()))), int(min(W - 1, np.ceil(ax.max())))
            y0, y1 = int(max(0, np.floor(ay.min()))), int(min(H - 1, np.ceil(ay.max())))
            if x1 < x0 or y1 < y0: continue
            X, Y = np.meshgrid(np.arange(x0, x1 + 1) + .5, np.arange(y0, y1 + 1) + .5)
            (xa, xb, xc), (ya, yb, yc) = ax, ay
            den = (yb - yc) * (xa - xc) + (xc - xb) * (ya - yc)
            if abs(den) < 1e-9: continue
            l1 = ((yb - yc) * (X - xc) + (xc - xb) * (Y - yc)) / den
            l2 = ((yc - ya) * (X - xc) + (xa - xc) * (Y - yc)) / den
            l3 = 1 - l1 - l2
            m = (l1 >= -1e-4) & (l2 >= -1e-4) & (l3 >= -1e-4)
            if not m.any(): continue
            z = l1 * sz[tri[0]] + l2 * sz[tri[1]] + l3 * sz[tri[2]]
            uv = l1[..., None] * uvs[tri[0]] + l2[..., None] * uvs[tri[1]] + l3[..., None] * uvs[tri[2]]
            tu = np.clip((fu + uv[..., 0] * fw).astype(int), 0, tex.shape[1] - 1)
            tv = np.clip((fv + uv[..., 1] * fh).astype(int), 0, tex.shape[0] - 1)
            col = tex[tv, tu]
            if glow is not None and key == 'dragon':
                gl = glow[tv, tu]; a = gl[..., 3:4] / 255
                lit = col[..., :3] * shade * (1 - a) + gl[..., :3] * a
            else: lit = col[..., :3] * shade
            m &= col[..., 3] > 8
            ys, xs = np.nonzero(m)
            zz = z[ys, xs]; Yi, Xi = ys + y0, xs + x0
            win = zz > zb[Yi, Xi]
            Yi, Xi = Yi[win], Xi[win]
            zb[Yi, Xi] = zz[win]
            img[Yi, Xi, :3] = lit[ys[win], xs[win]]; img[Yi, Xi, 3] = 255
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8))

if __name__ == '__main__':
    a = sys.argv
    render(a[1], a[2], float(a[4]) if len(a) > 4 else 210, float(a[5]) if len(a) > 5 else 18).save(a[3])
