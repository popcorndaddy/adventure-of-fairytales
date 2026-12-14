"""A small 3D preview renderer for block models: textured boxes in isometric view, seen from above-front-right, with
Minecraft-style face shading. Convention: the model's FRONT is the +z face (facing the viewer), the SIDE shown is +x,
and the top is +y with its texture row 0 along the front edge. Parts can rotate about an x axis (a hinge).
Every face projects to a parallelogram, so each texture maps with one exact affine transform."""
import math
from PIL import Image

C30, S30 = math.cos(math.radians(30)), math.sin(math.radians(30))
SHADE = {'up': 1.0, 'down': 0.55, 'front': 0.82, 'side': 0.64}

def project(p, s):
    x, y, z = p
    return ((x - z) * C30 * s, ((x + z) * S30 - y) * s)

def rot_x(p, angle, pivot):
    """Rotate p about the x axis through pivot (y, z); positive angles lift the +z side (a lid opening at the front)."""
    x, y, z = p; py, pz = pivot; a = math.radians(angle)
    dy, dz = y - py, z - pz
    return (x, py + dy * math.cos(a) + dz * math.sin(a), pz - dy * math.sin(a) + dz * math.cos(a))

def box_faces(lo, hi):
    """Each face's corners as seen from outside: top-left, top-right, bottom-left of its texture."""
    (x0, y0, z0), (x1, y1, z1) = lo, hi
    return {
        'front': ((x0, y1, z1), (x1, y1, z1), (x0, y0, z1)),
        'side': ((x1, y1, z1), (x1, y1, z0), (x1, y0, z1)),
        'up': ((x1, y1, z1), (x0, y1, z1), (x1, y1, z0)),     # texture row 0 along the front edge
        'down': ((x0, y0, z1), (x1, y0, z1), (x0, y0, z0)),
    }

def visible(cs, s):
    a, b, c = [project(p, s) for p in cs]
    return (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]) > 0

def draw_face(canvas, tex, uv, cs, s, ox, oy, shade):
    u0, v0, u1, v1 = uv
    t = tex.crop((u0, v0, u1, v1)).convert('RGBA')
    if shade != 1.0:
        px = t.load()
        for yy in range(t.height):
            for xx in range(t.width):
                r, g, b, a = px[xx, yy]; px[xx, yy] = (int(r * shade), int(g * shade), int(b * shade), a)
    (ax, ay), (bx, by), (cx, cy) = [project(p, s) for p in cs]
    ax += ox; bx += ox; cx += ox; ay += oy; by += oy; cy += oy
    ux, uy = (bx - ax) / t.width, (by - ay) / t.width
    vx, vy = (cx - ax) / t.height, (cy - ay) / t.height
    det = ux * vy - uy * vx
    if abs(det) < 1e-9: return
    ia, ib, ic, id_ = vy / det, -vx / det, -uy / det, ux / det
    data = (ia, ib, -(ia * ax + ib * ay), ic, id_, -(ic * ax + id_ * ay))
    canvas.alpha_composite(t.transform(canvas.size, Image.AFFINE, data, Image.NEAREST, fillcolor=(0, 0, 0, 0)))

def render(parts, s=12, size=None):
    """parts: (lo, hi, {face: (texture, uv)}, rotate) with rotate = (angle, (pivot_y, pivot_z)), a list of those
    applied in order (a latch on a lid: the latch hinge, then the lid hinge), or None."""
    W = H = size or int(36 * s)
    canvas = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    ox, oy = W * 0.5, H * 0.62
    items = []
    for lo, hi, faces, rot in parts:
        for name, cs in box_faces(lo, hi).items():
            if name not in faces: continue
            cs = list(cs)
            for r in ([rot] if rot and not isinstance(rot, list) else rot or []):   # a list nests hinges, innermost first
                cs = [rot_x(c, *r) for c in cs]
            if not visible(cs, s): continue
            cx = sum(c[0] for c in cs) / 3; cy = sum(c[1] for c in cs) / 3; cz = sum(c[2] for c in cs) / 3
            items.append((cx + cy + cz, faces[name], cs, name))
    for _, (tex, uv), cs, name in sorted(items, key=lambda i: i[0]):
        draw_face(canvas, tex, uv, cs, s, ox, oy, SHADE[name])
    return canvas
