"""Small helpers that rasterise clean 2:1 pixel shapes, then the art is touched up by hand-written masks."""
from PIL import Image, ImageDraw
from pal import RAMPS, FIXED

def outline(im, col=FIXED["k"]):
    """Black outline outside the silhouette (4-neighbour), like vanilla items."""
    w, h = im.size; px = im.load(); out = im.copy(); o = out.load()
    for y in range(h):
        for x in range(w):
            if px[x, y][3]: continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                X, Y = x + dx, y + dy
                if 0 <= X < w and 0 <= Y < h and px[X, Y][3]:
                    o[x, y] = col + (255,); break
    return out

def tones_to_image(grid, ramp):
    """grid values: tone 1-5 of ramp, 0 = outline black, or (ramp, tone) for a second material."""
    im = Image.new("RGBA", (16, 16))
    for (x, y), t in grid.items():
        if not (0 <= x < 16 and 0 <= y < 16): continue
        if isinstance(t, tuple): c = RAMPS[t[0]][t[1] - 1]
        elif t == 0: c = FIXED["k"]
        else: c = RAMPS[ramp][t - 1]
        im.putpixel((x, y), c + (255,))
    return im

def poly(grid, pts, t):
    m = Image.new("L", (16, 16)); ImageDraw.Draw(m).polygon(pts, fill=255)
    for y in range(16):
        for x in range(16):
            if m.getpixel((x, y)): grid[(x, y)] = t

def para(grid, o, u, v, t, edge=None):
    """Fill the parallelogram o + s*u + r*v (0<=s,r<1) sampled at pixel centres. edge: {'u0':tone,...} paints its borders."""
    det = u[0] * v[1] - u[1] * v[0]
    for y in range(16):
        for x in range(16):
            px, py = x + 0.5 - o[0], y + 0.5 - o[1]
            s_ = (px * v[1] - py * v[0]) / det; r_ = (u[0] * py - u[1] * px) / det
            if 0 <= s_ < 1 and 0 <= r_ < 1:
                tt = t
                if edge:
                    lu = abs(u[0]) + abs(u[1]); lv = abs(v[0]) + abs(v[1])
                    if "r0" in edge and r_ * lv < 1.0: tt = edge["r0"]
                    if "r1" in edge and (1 - r_) * lv < 1.0: tt = edge["r1"]
                    if "s0" in edge and s_ * lu < 1.2: tt = edge["s0"]
                    if "s1" in edge and (1 - s_) * lu < 1.2: tt = edge["s1"]
                grid[(x, y)] = tt

def bar(ramp, L=(1, 8), length=(10, -5), width=(4, 2), h=4, g=None):
    """An isometric box: top, long front face (below the length edge), left end (below the width edge)."""
    g = {} if g is None else g
    N = (L[0] + width[0], L[1] + width[1])
    para(g, L, width, (0, h), 2, {"s0": 3})                      # left end
    para(g, N, length, (0, h), 3, {"r1": 2})                     # front face, dark foot
    para(g, L, length, width, 4, {"r1": 5, "r0": 4})             # top, lit front edge
    return g

def ingot(ramp):
    g = bar(ramp)
    for p in [(5, 7), (6, 7), (7, 6)]: g[p] = 5                  # a small glint on the top
    return outline(tones_to_image(g, ramp))

import math
def plate(ramp):
    """A thin stamped sheet: a parallelogram one pixel thick, lit rim, four rivets."""
    g = {}
    L, length, width = (0, 10), (10, -5), (6, 3)
    N = (L[0] + width[0], L[1] + width[1])
    para(g, L, width, (0, 1), 2)
    para(g, N, length, (0, 1), 1)
    para(g, L, length, width, 3, {"r1": 4, "s0": 4, "r0": 5, "s1": 2})
    for (x, y) in [(3, 10), (6, 11), (10, 6), (13, 7)]:
        if (x, y) in g: g[(x, y)] = 5; g[(x, y + 1)] = 2 if (x, y + 1) in g else g.get((x, y + 1))
    return outline(tones_to_image({k: v for k, v in g.items() if v is not None}, ramp))

def gear(ramp, teeth=8, R=7.2, r=5.3, hole=1.8):
    g = {}
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            dx, dy = x + 0.5 - 8, y + 0.5 - 8
            d = math.hypot(dx, dy); a = math.atan2(dy, dx)
            tooth = (math.cos(a * teeth) > 0.15)
            if d > (R if tooth else r) or d < hole: continue
            light = -(dx + dy) / (d + 1e-6)          # top-left lit
            t = 3 + (1 if light > 0.35 else 0) - (1 if light < -0.35 else 0)
            if 2.6 < d < 3.6: t = max(1, t - 1)       # hub groove
            if hole <= d < hole + 0.9: t = 2 if light > 0 else 4   # inner lip, reversed light
            if d > (R if tooth else r) - 0.9: t = min(5, t + 1) if light > 0 else max(1, t - 1)
            g[(x, y)] = t
    return outline(tones_to_image(g, ramp))

def spring(ramp, loops=3):
    """A coil spring standing upright: back arcs first, then front arcs over them."""
    g = {}
    n = 600
    pts = []
    for i in range(n):
        t = i / n * loops * 2 * math.pi
        x = 7.5 + 4.2 * math.cos(t)
        y = 12.6 - (i / n) * 10.0 + 1.3 * math.sin(t)
        pts.append((x, y, math.sin(t), math.cos(t)))
    for front in (False, True):
        for x, y, sn, cs in pts:
            if (sn > 0) != front: continue
            X, Y = int(x), int(y)
            if front:
                g[(X, Y)] = 5 if cs < -0.3 else 4 if cs < 0.4 else 3
                g[(X, Y + 1)] = 2
            else:
                if (X, Y) not in g: g[(X, Y)] = 1
    # end caps: flat ground ends
    return outline(tones_to_image(g, ramp))

def _old_spring(ramp, turns=4.5):
    g = {}; zb = {}
    n = 400
    for i in range(n):
        t = i / n * turns * 2 * math.pi
        u = i / n
        ax, ay = 3.5 + u * 8.5, 12.5 - u * 9.0          # axis bottom-left to top-right
        ox, oy = 3.2 * math.cos(t) * 0.7, 3.2 * math.cos(t) * 0.7   # radius perpendicular to the axis
        x, y = ax + ox, ay + oy
        front = math.sin(t)
        X, Y = int(x), int(y)
        for (px, py) in [(X, Y), (X + 1, Y)]:
            if zb.get((px, py), -9) <= front:
                zb[(px, py)] = front
                g[(px, py)] = 5 if front > 0.6 else 4 if front > 0 else 2 if front > -0.6 else 1
    return outline(tones_to_image(g, ramp))

def octagon_inside(dx, dy, R, cut):
    return max(abs(dx), abs(dy)) <= R and abs(dx) + abs(dy) <= cut

def badge(rim="brass", face="iron"):
    """Upgrade frame: an octagonal brass rim with rivets around a dark recessed iron face."""
    g = {}
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            if not octagon_inside(dx, dy, 7.0, 10.6): continue
            inner = octagon_inside(dx, dy, 4.6, 7.4)
            if inner:
                g[(x, y)] = (face, 2)                                   # recessed face
                if (dx < -3.6 or dy < -3.6 or dx + dy < -6.2): g[(x, y)] = (face, 1)   # shadow under the top-left lip
            else:
                lit = -(dx + dy)
                t = 4 if lit > 3 else 3 if lit > -3 else 2
                if not octagon_inside(dx, dy, 6.0, 9.4): t = 5 if lit > 2 else 3 if lit > -4 else 1
                if octagon_inside(dx, dy, 5.5, 8.2) and not octagon_inside(dx, dy, 4.6, 7.4): t = 1   # dark lip
                g[(x, y)] = t
    for p in [(7, 1), (8, 1), (1, 7), (1, 8), (14, 7), (14, 8), (7, 14), (8, 14)]:
        pass
    for (x, y) in [(3, 3), (12, 3), (3, 12), (12, 12)]:  # rivets on the corner faces
        g[(x, y)] = ("iron", 5); g[(x, y + 1)] = ("iron", 1)
    return g

def para_fn(grid, o, u, v, fn):
    """Like para, but fn(s, r) returns the value for each pixel (None leaves it)."""
    det = u[0] * v[1] - u[1] * v[0]
    for y in range(16):
        for x in range(16):
            px, py = x + 0.5 - o[0], y + 0.5 - o[1]
            s_ = (px * v[1] - py * v[0]) / det; r_ = (u[0] * py - u[1] * px) / det
            if 0 <= s_ < 1 and 0 <= r_ < 1:
                val = fn(s_, r_)
                if val is not None: grid[(x, y)] = val

DIE_BASE = """
................
..kkkkkkkkkkkk..
.kdc55555555cbk.
.kcb44444444bak.
.k543333333321k.
.k543333333321k.
.k433333333321k.
.k433333333321k.
.k433333333321k.
.k433333333321k.
.k433333333321k.
.k333333333321k.
.kcb22222222bak.
.kba11111111aak.
..kkkkkkkkkkkk..
................"""
DIE_SHAPES = {
    "plate": [".......", ".......", "#######", "#######", ".......", ".......", "......."],
    "gear":  ["...#...", ".#####.", "##...##", ".#...#.", "##...##", ".#####.", "...#..."],
    "wire":  [".......", "..###..", ".#####.", ".#####.", ".#####.", "..###..", "......."],
    "crushing": ["+.+.+.+", ".......", ".+.+.+.", ".......", "+.+.+.+", ".......", ".+.+.+."],
}
def die(kind):
    """A heavy iron die seen front-on: brass corner caps, the shape it stamps cut into its face."""
    from pal import sprite
    rows = [r.strip() for r in DIE_BASE.strip("\n").split("\n")]
    g = {}
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch == "k": g[(x, y)] = 0
            elif ch in "12345": g[(x, y)] = int(ch)
            elif ch in "abcde": g[(x, y)] = ("brass", "abcde".index(ch) + 1)
    sh = DIE_SHAPES[kind]
    ox, oy = 3, 4
    for y, row in enumerate(sh):
        for x, ch in enumerate(row):
            if ch == "#":
                g[(ox + x, oy + y)] = 1
                up = sh[y - 1][x] if y > 0 else "."
                g[(ox + x, oy + y)] = 0 if up != "#" else 1          # deep shadow under the top lip
            if ch == "+":
                g[(ox + x, oy + y)] = 5
                g[(ox + x + 1, oy + y + 1)] = 1 if g.get((ox + x + 1, oy + y + 1)) == 3 else g.get((ox + x + 1, oy + y + 1))
    for y, row in enumerate(sh):                                       # lit lower lip of each recess
        for x, ch in enumerate(row):
            below = sh[y + 1][x] if y < 6 else "."
            if ch == "#" and below != "#": g[(ox + x, oy + y + 1)] = 4
    return outline(tones_to_image({k: v for k, v in g.items() if v is not None}, "iron"))

ICONS = {
    "speed": ("moon", """
...5...
..545..
.54.43.
54...32
...5...
..545..
.54.43.
54...32""", 0),
    "parallel": ("ebrass", """
.5.5.5.
.5.5.5.
.4.4.4.
.4.4.4.
.3.3.3.
.3.3.3.
.2.2.2.""", 0),
    "efficiency": ("leaf", """
.....55
...4554
..45543
.45433.
.4533..
.332...
3......""", 0),
    "output": ("ember", """
...4...
...44..
555554.
4444443
333332.
...32..
...2...""", 0),
}

def upgrade(kind):
    g = badge()
    if kind != "frame":
        ramp, rows, dy = ICONS[kind]
        rows = rows.strip("\n").split("\n")
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch in "12345":
                    g[(4 + x, 4 + y + dy)] = (ramp, int(ch))
        for y, row in enumerate(rows):                                # soft shadow down-right of the icon
            for x, ch in enumerate(row):
                if ch in "12345":
                    p = (5 + x, 5 + y + dy); q = g.get(p)
                    if isinstance(q, tuple) and q[0] == "iron": g[p] = ("iron", 1) if q[1] != 1 else 0
    return outline(tones_to_image(g, "brass"))
