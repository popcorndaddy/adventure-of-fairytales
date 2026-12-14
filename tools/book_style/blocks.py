"""Draws a multiblock from real block-model JSON elements, the way a book page shows it: orthographic, crisp
texels, vanilla's fixed face shading (top 1.0, north/south 0.8, east/west 0.6, bottom 0.5). Used for the book
mock-ups; in game the page renders the real blocks.

A placement is (x, y, z, model) where model is a list of elements in block-model form:
    {"from": [x,y,z], "to": [x,y,z], "faces": {"north": {"tex": Image, "uv": [u0,v0,u1,v1], "tint": (r,g,b)}},
     "rotation": {"origin": [8,8,8], "axis": "y", "angle": 45, "rescale": True}}
`ghost` placements draw as the in-world hologram does: tinted and see-through.
"""
from __future__ import annotations

import json
import math
from pathlib import Path

import numpy as np
from PIL import Image

SHADE = {"up": 1.0, "down": 0.5, "north": 0.8, "south": 0.8, "east": 0.6, "west": 0.6}

# corners of each face as (top-left, top-right, bottom-left) in the element's 0..1 box, texture top toward +y
FACES = {
    "north": ((1, 1, 0), (0, 1, 0), (1, 0, 0)),
    "south": ((0, 1, 1), (1, 1, 1), (0, 0, 1)),
    "east": ((1, 1, 1), (1, 1, 0), (1, 0, 1)),
    "west": ((0, 1, 0), (0, 1, 1), (0, 0, 0)),
    "up": ((0, 1, 0), (1, 1, 0), (0, 1, 1)),
    "down": ((0, 0, 1), (1, 0, 1), (0, 0, 0)),
}


def cube(top, side=None, bottom=None):
    side = side or top
    bottom = bottom or side
    f = {d: {"tex": side, "uv": [0, 0, 16, 16]} for d in ("north", "south", "east", "west")}
    f["up"] = {"tex": top, "uv": [0, 0, 16, 16]}
    f["down"] = {"tex": bottom, "uv": [0, 0, 16, 16]}
    return [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": f}]


def from_json(path, textures, tint=None):
    """Load a block-model JSON's elements; textures maps '#name' keys to images."""
    m = json.loads(Path(path).read_text())
    out = []
    for e in m.get("elements", []):
        faces = {}
        for d, fc in e["faces"].items():
            key = fc["texture"].lstrip("#")
            faces[d] = {"tex": textures[key], "uv": fc.get("uv", [0, 0, 16, 16]),
                        "tint": tint if "tintindex" in fc else None}
        out.append({"from": e["from"], "to": e["to"], "faces": faces, "rotation": e.get("rotation")})
    return out


def _rot(e):
    r = e.get("rotation")
    if not r or r.get("axis") != "y":
        return np.eye(3), np.zeros(3), np.ones(3)
    a = math.radians(r["angle"])
    c, s = math.cos(a), math.sin(a)
    R = np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
    sc = np.ones(3)
    if r.get("rescale"):
        k = 1 / math.cos(math.radians(45))
        sc = np.array([k, 1, k])
    return R, np.array(r["origin"], float) / 16, sc


def render(placements, size=(400, 400), yaw=215, pitch=28, scale=None, center=None):
    cy_, sy_ = math.cos(math.radians(yaw)), math.sin(math.radians(yaw))
    cp, sp = math.cos(math.radians(pitch)), math.sin(math.radians(pitch))
    Ry = np.array([[cy_, 0, sy_], [0, 1, 0], [-sy_, 0, cy_]])
    Rx = np.array([[1, 0, 0], [0, cp, -sp], [0, sp, cp]])
    cam = Rx @ Ry
    quads = []
    for p in placements:
        bx, by, bz, model = p[:4]
        ghost = p[4] if len(p) > 4 else None
        for e in model:
            lo, hi = np.array(e["from"], float) / 16, np.array(e["to"], float) / 16
            R, org, sc = _rot(e)
            for d, fc in e["faces"].items():
                a, b, c = FACES[d]
                pts = []
                for f in (a, b, c):
                    q = lo + (hi - lo) * np.array(f)
                    q = org + R @ ((q - org) * sc)
                    pts.append(cam @ (q + [bx, by, bz]))
                quads.append((pts, fc, SHADE[d], ghost))
    allp = np.array([q for pts, *_ in quads for q in pts])
    if scale is None:
        ext = max(np.ptp(allp[:, 0]), np.ptp(allp[:, 1]))
        scale = 0.9 * min(size) / max(ext, 1e-6)
    cx = (allp[:, 0].min() + allp[:, 0].max()) / 2 if center is None else center[0]
    cy = (allp[:, 1].min() + allp[:, 1].max()) / 2 if center is None else center[1]
    W, H = size
    img = np.zeros((H, W, 4), np.float64)
    zb = np.full((H, W), -np.inf)
    # solid first, then ghosts blended over in depth order
    solid = [q for q in quads if q[3] is None]
    ghosts = sorted([q for q in quads if q[3] is not None], key=lambda q: min(p[2] for p in q[0]))
    for pts, fc, shade, ghost in solid + ghosts:
        sp_ = [np.array([W / 2 + (p[0] - cx) * scale, H / 2 - (p[1] - cy) * scale, p[2]]) for p in pts]
        o, es, et = sp_[0], sp_[1] - sp_[0], sp_[2] - sp_[0]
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
        tex = np.asarray(fc["tex"].convert("RGBA"))
        TH, TW = tex.shape[:2]
        if TH > TW:                              # animated strip: first frame
            tex = tex[:TW]
            TH = TW
        u0, v0, u1, v1 = fc["uv"]
        k = TW / 16
        u = np.clip(np.floor((u0 + s_ * (u1 - u0)) * k).astype(int), 0, TW - 1)
        v = np.clip(np.floor((v0 + t_ * (v1 - v0)) * k).astype(int), 0, TH - 1)
        col = tex[v, u].astype(float)
        depth = o[2] + s_ * es[2] + t_ * et[2]
        ok = inside & (col[..., 3] >= 128) & (depth > zb[y0:y1, x0:x1] - (1e-4 if ghost else 0))
        if not ok.any():
            continue
        rgb = col[..., :3] * shade
        if fc.get("tint"):
            rgb = rgb * np.array(fc["tint"]) / 255
        region = img[y0:y1, x0:x1]
        if ghost is None:
            region[ok, :3] = rgb[ok]
            region[ok, 3] = 255
            zb[y0:y1, x0:x1][ok] = depth[ok]
        else:
            tint, alpha = ghost
            g = rgb * 0.45 + np.array(tint) * 0.55
            a = alpha
            dst_a = region[..., 3:4] / 255
            out_a = a + dst_a[..., 0] * (1 - a)
            mix = (g * a + region[..., :3] * dst_a * (1 - a)) / np.maximum(out_a[..., None], 1e-6)
            region[ok, :3] = mix[ok]
            region[ok, 3] = (out_a * 255)[ok]
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGBA")


_TURN = {"north": "east", "east": "south", "south": "west", "west": "north", "up": "up", "down": "down"}


def turn(model, deg):
    """Blockstate-style y rotation (90-degree steps, clockwise seen from above, like "y": 90)."""
    out = model
    for _ in range((deg // 90) % 4):
        nxt = []
        for e in out:
            (x0, y0, z0), (x1, y1, z1) = e["from"], e["to"]
            nxt.append({"from": [16 - z1, y0, x0], "to": [16 - z0, y1, x1],
                        "faces": {_TURN[d]: f for d, f in e["faces"].items()},
                        "rotation": e.get("rotation")})
        out = nxt
    return out


def cross(textures, tint_layers=()):
    """Vanilla 'cross' plant model: two diagonal planes, each layer drawn as its own pair (overlay order)."""
    out = []
    for i, tex in enumerate(textures):
        tint = tint_layers[i] if i < len(tint_layers) else None
        f = {"tex": tex, "uv": [0, 0, 16, 16], "tint": tint}
        off = i * 0.01
        out.append({"from": [0.8, 0, 8 + off], "to": [15.2, 16, 8 + off],
                    "faces": {"north": f, "south": f},
                    "rotation": {"origin": [8, 8, 8], "axis": "y", "angle": 45, "rescale": True}})
        out.append({"from": [8 + off, 0, 0.8], "to": [8 + off, 16, 15.2],
                    "faces": {"east": f, "west": f},
                    "rotation": {"origin": [8, 8, 8], "axis": "y", "angle": 45, "rescale": True}})
    return out
