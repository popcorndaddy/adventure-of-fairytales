"""Draws a GeckoLib / Bedrock .geo.json model with its texture, posed by the first frame of an animation, the way the
game draws a creature inside a screen (orthographic, crisp texels, simple two-sided light). Used for the Book of
Creatures mock-ups; the real book shows the live entity.

    python3 tools/creature_book/geo_render.py <geo.json> <texture.png> <out.png> [--anim file --name animation.x.y]
"""
from __future__ import annotations

import json
import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image


def _rx(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])


def _ry(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])


def _rz(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


def _first(ch):
    """Value of an animation channel at time 0 (a constant, or the earliest keyframe)."""
    if isinstance(ch, list):
        return ch
    if isinstance(ch, dict):
        if "vector" in ch:
            return ch["vector"]
        k = min(ch, key=float)
        v = ch[k]
        if isinstance(v, dict):
            v = v.get("post", v.get("pre", v.get("vector")))
            if isinstance(v, dict):
                v = v.get("vector")
        return v
    return None


def _num(v):
    try:
        return float(v)
    except (TypeError, ValueError):
        return 0.0          # molang expressions read as their rest value


def load_pose(anim_path, name):
    if not anim_path:
        return {}
    a = json.load(open(anim_path))["animations"][name]["bones"]
    pose = {}
    for bone, chans in a.items():
        p = {}
        for key in ("rotation", "position", "scale"):
            v = _first(chans.get(key))
            if v is not None:
                p[key] = [_num(x) for x in (v if isinstance(v, list) else [v, v, v])]
        pose[bone] = p
    return pose


def bone_matrices(geo, pose):
    """4x4 model matrix per bone in the Java frame (x mirrored from the Bedrock file, as GeckoLib does)."""
    bones = {b["name"]: b for b in geo["bones"]}
    out = {}

    def local(b):
        name = b["name"]
        piv = np.array(b.get("pivot", [0, 0, 0]), float) * [-1, 1, 1]
        rot = np.array(b.get("rotation", [0, 0, 0]), float)
        p = pose.get(name, {})
        rot = rot + np.array(p.get("rotation", [0, 0, 0]))
        pos = np.array(p.get("position", [0, 0, 0])) * [-1, 1, 1]
        sc = np.array(p.get("scale", [1, 1, 1]))
        R = _rz(math.radians(rot[2])) @ _ry(math.radians(-rot[1])) @ _rx(math.radians(-rot[0]))
        M = np.eye(4)
        T = np.eye(4); T[:3, 3] = pos
        P = np.eye(4); P[:3, 3] = piv
        Q = np.eye(4); Q[:3, :3] = R @ np.diag(sc)
        Pi = np.eye(4); Pi[:3, 3] = -piv
        return T @ P @ Q @ Pi

    def world(name):
        if name in out:
            return out[name]
        b = bones[name]
        M = local(b)
        if b.get("parent"):
            M = world(b["parent"]) @ M
        out[name] = M
        return M

    for n in bones:
        world(n)
    return out


# face -> corners (top-left, top-right, bottom-left) as fractions of the box, in the Java frame:
# a face seen from outside, with the texture's top toward +y (up/down: toward north/south)
FACES = {
    "north": ((1, 1, 0), (0, 1, 0), (1, 0, 0)),
    "south": ((0, 1, 1), (1, 1, 1), (0, 0, 1)),
    "east":  ((1, 1, 1), (1, 1, 0), (1, 0, 1)),
    "west":  ((0, 1, 0), (0, 1, 1), (0, 0, 0)),
    "up":    ((0, 1, 0), (1, 1, 0), (0, 1, 1)),
    "down":  ((0, 0, 1), (1, 0, 1), (0, 0, 0)),
}
NORMAL = {"north": (0, 0, -1), "south": (0, 0, 1), "east": (1, 0, 0), "west": (-1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}


def render(geo_path, tex_path, size=(400, 400), yaw=28, pitch=-12, scale=None, anim=None, anim_name=None, center=None,
           hide=(), pose=None):
    """pose: a ready {bone: {"rotation": [...], "position": [...], "scale": [...]}} (tools/anim samples one at any time)."""
    geo = json.load(open(geo_path))["minecraft:geometry"][0]
    tex = np.asarray(Image.open(tex_path).convert("RGBA"))
    TH, TW = tex.shape[:2]
    tw, th = geo["description"].get("texture_width", TW), geo["description"].get("texture_height", TH)
    ku, kv = TW / tw, TH / th
    mats = bone_matrices(geo, pose if pose is not None else load_pose(anim, anim_name))
    cam = _rx(math.radians(pitch)) @ _ry(math.radians(yaw))
    light = np.array([-0.35, 0.85, -0.45]); light /= np.linalg.norm(light)

    quads = []
    for b in geo["bones"]:
        if b["name"] in hide:
            continue
        M = mats[b["name"]]
        for c in b.get("cubes", []):
            o = np.array(c["origin"], float); s = np.array(c["size"], float)
            inf = c.get("inflate", 0)
            lo = np.array([-(o[0] + s[0]), o[1], o[2]]) - inf       # Java frame: x mirrored
            hi = lo + s + 2 * inf
            for face, (a, bb, cc) in FACES.items():
                uv = c.get("uv", {}).get(face) if isinstance(c.get("uv"), dict) else None
                if not uv:
                    continue
                pts = []
                for f in (a, bb, cc):
                    p = lo + (hi - lo) * np.array(f)
                    pts.append((M @ np.append(p, 1))[:3])
                n = M[:3, :3] @ np.array(NORMAL[face], float)
                nn = np.linalg.norm(n)
                n = n / nn if nn > 1e-9 else n
                quads.append((pts, uv, n))

    # project: camera looks along +z from the creature's front (-z); screen right is -x
    P = []
    for pts, uv, n in quads:
        q = [cam @ p for p in pts]
        P.append((q, uv, cam @ n, n))
    allp = np.array([p for q, *_ in P for p in q])
    if scale is None:
        ext = max(np.ptp(allp[:, 0]), np.ptp(allp[:, 1]))
        scale = 0.86 * min(size) / max(ext, 1e-6)
    cx = (allp[:, 0].min() + allp[:, 0].max()) / 2 if center is None else center[0]
    cy = (allp[:, 1].min() + allp[:, 1].max()) / 2 if center is None else center[1]
    W, H = size
    img = np.zeros((H, W, 4), np.uint8)
    zb = np.full((H, W), np.inf)
    for q, uv, ncam, nmodel in P:
        sp = [np.array([W / 2 - (p[0] - cx) * scale, H / 2 - (p[1] - cy) * scale, p[2]]) for p in q]
        o, es, et = sp[0], sp[1] - sp[0], sp[2] - sp[0]
        det = es[0] * et[1] - es[1] * et[0]
        if abs(det) < 1e-6:
            continue
        xs = [o[0], o[0] + es[0], o[0] + et[0], o[0] + es[0] + et[0]]
        ys = [o[1], o[1] + es[1], o[1] + et[1], o[1] + es[1] + et[1]]
        x0, x1 = max(0, int(math.floor(min(xs)))), min(W, int(math.ceil(max(xs))) + 1)
        y0, y1 = max(0, int(math.floor(min(ys)))), min(H, int(math.ceil(max(ys))) + 1)
        if x0 >= x1 or y0 >= y1:
            continue
        gx, gy = np.meshgrid(np.arange(x0, x1) + 0.5, np.arange(y0, y1) + 0.5)
        dx, dy = gx - o[0], gy - o[1]
        s_ = (dx * et[1] - dy * et[0]) / det
        t_ = (es[0] * dy - es[1] * dx) / det
        inside = (s_ >= 0) & (s_ < 1) & (t_ >= 0) & (t_ < 1)
        if not inside.any():
            continue
        u0, v0 = uv["uv"]; us, vs = uv.get("uv_size", [0, 0])
        u = np.floor((u0 + s_ * us) * ku).astype(int); v = np.floor((v0 + t_ * vs) * kv).astype(int)
        if us < 0: u = np.floor((u0 + s_ * us) * ku - 1e-6).astype(int)
        if vs < 0: v = np.floor((v0 + t_ * vs) * kv - 1e-6).astype(int)
        u = np.clip(u, 0, TW - 1); v = np.clip(v, 0, TH - 1)
        col = tex[v, u]
        depth = o[2] + s_ * es[2] + t_ * et[2]
        ok = inside & (col[..., 3] >= 128) & (depth < zb[y0:y1, x0:x1])
        if not ok.any():
            continue
        # light the side that faces the viewer (thin leaves are seen from both sides)
        nf = nmodel if ncam[2] <= 0 else -nmodel
        lit = 0.55 + 0.45 * max(0.0, float(nf @ light))
        rgb = np.clip(col[..., :3].astype(float) * lit, 0, 255).astype(np.uint8)
        region = img[y0:y1, x0:x1]
        region[ok, :3] = rgb[ok]; region[ok, 3] = 255
        zb[y0:y1, x0:x1][ok] = depth[ok]
    return Image.fromarray(img, "RGBA")


if __name__ == "__main__":
    geo, tex, out = sys.argv[1:4]
    kw = {}
    if "--anim" in sys.argv:
        kw["anim"] = sys.argv[sys.argv.index("--anim") + 1]
        kw["anim_name"] = sys.argv[sys.argv.index("--name") + 1]
    render(geo, tex, **kw).save(out)
    print(out)
