"""Block textures and models for the Hearth Smelter and Mechanical Press (v4), plus a depth-buffered preview renderer."""
import random, math
from PIL import Image, ImageDraw
from pal import RAMPS, FIXED
from shapes import gear

def C(r, t): return RAMPS[r][t - 1] + (255,)
K = FIXED["k"] + (255,)

def panel(seed=0, ramp="iron", rivets=True, rust=True):
    """A riveted plate: dark seam, lit top-left bevel, shaded bottom-right, a smooth worn face with a few marks."""
    random.seed(seed)
    im = Image.new("RGBA", (16, 16), C(ramp, 2))
    for y in range(2, 14):
        for x in range(2, 14):
            r = random.random()
            t = 3 if r < 0.10 else 1 if r < 0.14 else 2
            if (x + y) % 11 == 0 and random.random() < 0.5: t = 3          # faint brushed streaks
            im.putpixel((x, y), C(ramp, t))
    for i in range(16):
        im.putpixel((i, 0), C(ramp, 1)); im.putpixel((0, i), C(ramp, 1))
        im.putpixel((i, 15), C(ramp, 1)); im.putpixel((15, i), C(ramp, 1))
        if 0 < i < 15:
            im.putpixel((i, 1), C(ramp, 4)); im.putpixel((1, i), C(ramp, 3))
            im.putpixel((i, 14), C(ramp, 1)); im.putpixel((14, i), C(ramp, 1))
    im.putpixel((1, 1), C(ramp, 5))
    if rivets:
        for (x, y) in [(3, 3), (12, 3), (3, 12), (12, 12)]:
            im.putpixel((x, y), C(ramp, 5)); im.putpixel((x + 1, y), C(ramp, 3)); im.putpixel((x, y + 1), C(ramp, 3)); im.putpixel((x + 1, y + 1), K)
    if rust:
        for _ in range(3):
            x, y = random.randint(3, 12), random.randint(3, 12)
            im.putpixel((x, y), FIXED["r"] + (255,))
            if random.random() < 0.6: im.putpixel((x, y + 1), FIXED["R"] + (255,))
    return im

def band(seed=0):
    """Brass band: a horizontal brass strap with rivets, used for trims."""
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            t = 5 if y == 0 else 4 if y < 4 else 3 if y < 11 else 2 if y < 15 else 1
            im.putpixel((x, y), C("brass", t))
    for x in (2, 7, 12):
        im.putpixel((x, 7), C("iron", 5)); im.putpixel((x + 1, 8), C("iron", 1)); im.putpixel((x + 1, 7), C("iron", 3)); im.putpixel((x, 8), C("iron", 3))
    return im

def fire_port(im, x0, y0, w, h, lit):
    """A brass-framed fire port with an iron grate; glowing when lit."""
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            edge = x in (x0, x0 + w - 1) or y in (y0, y0 + h - 1)
            if edge:
                t = 4 if (y == y0 or x == x0) else 2
                im.putpixel((x, y), C("brass", t))
            else:
                if lit:
                    depth = (y - y0) / (h - 1)
                    t = 5 if depth > 0.7 else 4 if depth > 0.4 else 3
                    im.putpixel((x, y), C("ember", t))
                else:
                    im.putpixel((x, y), C("char", 1 if (y - y0) % 2 else 2))
    for x in range(x0 + 2, x0 + w - 1, 2):               # grate bars
        for y in range(y0 + 1, y0 + h - 1):
            im.putpixel((x, y), C("iron", 1) if not lit else C("ember", 1))
    im.putpixel((x0, y0), K); im.putpixel((x0 + w - 1, y0), K); im.putpixel((x0, y0 + h - 1), K); im.putpixel((x0 + w - 1, y0 + h - 1), K)

def smelter_front(lit):
    im = panel(seed=3, rivets=True)
    fire_port(im, 4, 3, 8, 5, lit)
    fire_port(im, 4, 9, 8, 5, lit)
    return im

def gear_tex():
    import items
    from pal import sprite
    return sprite(items.S["gear"][0], "brass")

TEX = {}
FIT = set()
ROT = {}
def build():
    TEX.update({
        "panel": panel(1), "panel2": panel(2), "panel_plain": panel(4, rivets=False),
        "band": band(), "front_off": smelter_front(False), "front_on": smelter_front(True),
        "gear": gear_tex(), "brass": panel(5, "brass", rivets=False, rust=False),
        "dark": panel(6, "char", rivets=False, rust=False),
    })
build()
FIT.add(id(TEX["gear"]))

def smelter(lit):
    T = TEX
    f = T["front_on"] if lit else T["front_off"]
    return [
        (0, 0, 0, 16, 2, 16, T["band"], T["band"], T["band"]),                 # brass-banded footing
        (1, 2, 1, 15, 12, 15, T["panel"], f, T["panel2"]),                       # iron body with fire ports
        (0, 12, 0, 16, 13, 16, T["band"], T["band"], T["band"]),                # brass collar
        (1, 13, 1, 15, 14, 15, T["panel_plain"], T["panel_plain"], T["panel_plain"]),   # roof
        (9, 14, 2, 13, 16, 6, T["dark"], T["panel_plain"], T["panel_plain"]),   # chimney (smoke rises from here)
        (0, 2, 14, 2, 12, 16, T["brass"], T["brass"], T["brass"]),             # brass corner posts
        (14, 2, 14, 16, 12, 16, T["brass"], T["brass"], T["brass"]),
        (14, 2, 0, 16, 12, 2, T["brass"], T["brass"], T["brass"]),
        (15, 3, 4, 16, 11, 12, None, None, T["gear"]),                         # drive gear on the side
    ]

def press(head, item=None, item_tex=None):
    T = TEX
    P = T["panel_plain"]
    parts = [
        (0, 0, 0, 16, 3, 16, T["band"], T["band"], T["band"]),                 # brass-banded base
        (1, 3, 1, 15, 4, 15, P, P, P),                                         # iron deck
        (4, 4, 6, 12, 5, 14, T["brass"], T["brass"], T["brass"]),              # brass bed, out front
        (1, 4, 0, 15, 15, 5, T["panel2"], T["panel"], T["panel2"]),            # tall back housing
        (0, 15, 0, 16, 16, 6, T["brass"], T["band"], T["band"]),               # brass cap on the housing
        (1, 4, 4.99, 2, 15, 5, None, T["brass"], None), (14, 4, 4.99, 15, 15, 5, None, T["brass"], None),
        (6, 12, 5, 10, 15, 12, T["panel2"], P, P),                             # arm reaching over the bed
        (7, head + 2, 9, 9, 12, 11, P, P, P),                                  # piston rod
        (5, head, 7, 11, head + 2, 13, T["brass"], T["brass"], T["brass"]),    # press head
        (15, 5, 0, 16, 13, 8, None, None, T["gear"]),                         # drive gear on the right
    ]
    if item == "raw": parts.insert(3, (6, 5, 8, 10, 7, 12, item_tex, item_tex, item_tex))
    if item == "flat": parts.insert(3, (5, 5, 7, 11, 6, 13, item_tex, item_tex, item_tex))
    return parts

# ---------- renderer ----------
S = 12                                     # screen pixels per texel
def proj(x, y, z, ox, oy): return (ox + (x - z) * S * 0.866, oy + (x + z) * S * 0.5 - y * S)

FIT_UNUSED = set()          # textures that are stretched to fit their face (gears), instead of tiled in block space
def quads(b):
    x0, y0, z0, x1, y1, z1, top, front, side = b
    out = []
    def tex(t, u, v):
        if t is None: return None
        return t.getpixel((int(u) % 16, int(v) % 16))
    if side is not None and id(side) in FIT:
        fz = lambda z: (z - z0) / (z1 - z0) * 16; fy = lambda y: (y - y0) / (y1 - y0) * 16
        out2 = []
        n = 16
        for i in range(n):
            for j in range(n):
                c = side.getpixel((15 - i, 15 - j))
                if not c[3]: continue
                za = z0 + (z1 - z0) * i / n; zb_ = z0 + (z1 - z0) * (i + 1) / n
                ya = y0 + (y1 - y0) * j / n; yb = y0 + (y1 - y0) * (j + 1) / n
                cz, cy = (z0 + z1) / 2, (y0 + y1) / 2; an = ROT.get("gear", 0.0)
                def rt(y, z):
                    dz, dy = z - cz, y - cy
                    return (cy + dy * math.cos(an) - dz * math.sin(an), cz + dz * math.cos(an) + dy * math.sin(an))
                my, mz = (ya + yb) / 2, (za + zb_) / 2; gr = 0.62     # slightly oversized texels so rotation leaves no gaps
                corners = [rt(my + gr * (yb - ya) * sy, mz + gr * (zb_ - za) * sz) for sy, sz in ((1, -1), (1, 1), (-1, 1), (-1, -1))]
                out2.append(([(x1, y, z) for (y, z) in corners], c, 0.64, x1 + (ya + yb) / 2 + (za + zb_) / 2))
        return out2
    xs = range(int(math.floor(x0)), int(math.ceil(x1))); zs = range(int(math.floor(z0)), int(math.ceil(z1))); ys = range(int(math.floor(y0)), int(math.ceil(y1)))
    for x in xs:
        for z in zs:
            c = tex(top, x, z)
            if c and c[3]: out.append(([(x, y1, z), (x + 1, y1, z), (x + 1, y1, z + 1), (x, y1, z + 1)], c, 1.0, x + 0.5 + y1 + z + 0.5))
    for x in xs:
        for y in ys:
            c = tex(front, x, 15 - y)
            if c and c[3]: out.append(([(x, y + 1, z1), (x + 1, y + 1, z1), (x + 1, y, z1), (x, y, z1)], c, 0.82, x + 0.5 + y + 0.5 + z1))
    for z in zs:
        for y in ys:
            c = tex(side, 15 - z, 15 - y)
            if c and c[3]: out.append(([(x1, y + 1, z), (x1, y + 1, z + 1), (x1, y, z + 1), (x1, y, z)], c, 0.64, x1 + y + 0.5 + z + 0.5))
    return out

def render(parts, size=(440, 540), ox=220, oy=370):
    import numpy as np
    W, H = size
    img = np.zeros((H, W, 4), np.uint8); zb = np.full((H, W), -1e9)
    for b in parts:
        if b[8] is not None and id(b[8]) in FIT:                 # rotating part: exact per-pixel inverse mapping
            x0, y0, z0, x1, y1, z1, _, _, tx = b
            an = ROT.get("gear", 0.0); cy_, cz_ = (y0 + y1) / 2, (z0 + z1) / 2
            corners = [proj(x1, y, z, ox, oy) for y in (y0 - 3, y1 + 3) for z in (z0 - 3, z1 + 3)]
            X0 = max(0, int(min(p[0] for p in corners))); X1 = min(W, int(max(p[0] for p in corners)) + 1)
            Y0 = max(0, int(min(p[1] for p in corners))); Y1 = min(H, int(max(p[1] for p in corners)) + 1)
            for sy in range(Y0, Y1):
                for sx in range(X0, X1):
                    z = x1 - (sx + 0.5 - ox) / (S * 0.866)
                    y = (oy + (x1 + z) * S * 0.5 - (sy + 0.5)) / S
                    dz, dy = z - cz_, y - cy_                    # undo the spin
                    rz = cz_ + dz * math.cos(an) - dy * math.sin(an); ry = cy_ + dy * math.cos(an) + dz * math.sin(an)
                    u = (rz - z0) / (z1 - z0); v = (ry - y0) / (y1 - y0)
                    if not (0 <= u < 1 and 0 <= v < 1): continue
                    c = tx.getpixel((15 - int(u * 16), 15 - int(v * 16)))
                    d = x1 + y + z
                    if c[3] and zb[sy, sx] < d:
                        zb[sy, sx] = d; img[sy, sx] = [int(c[0] * 0.64), int(c[1] * 0.64), int(c[2] * 0.64), 255]
            continue
        for poly, c, light, d in quads(b):
            pts = [proj(*p, ox, oy) for p in poly]
            xs = [p[0] for p in pts]; ys = [p[1] for p in pts]
            bx0, by0 = int(min(xs)), int(min(ys)); bx1, by1 = int(max(xs)) + 2, int(max(ys)) + 2
            m = Image.new("L", (bx1 - bx0, by1 - by0))
            ImageDraw.Draw(m).polygon([(p[0] - bx0, p[1] - by0) for p in pts], fill=255)
            m = np.array(m) > 0
            if bx0 < 0 or by0 < 0 or bx1 > W or by1 > H: continue
            sub = zb[by0:by1, bx0:bx1]
            hit = m & (sub < d)
            sub[hit] = d
            col = [int(c[0] * light), int(c[1] * light), int(c[2] * light), 255]
            img[by0:by1, bx0:bx1][hit] = col
    out = Image.fromarray(img, "RGBA")
    # dark silhouette outline, like the reference sheet
    a = np.array(out)[:, :, 3] > 0
    edge = np.zeros_like(a)
    for dx, dy in [(-2, 0), (2, 0), (0, -2), (0, 2), (-1, -1), (1, 1), (-1, 1), (1, -1), (-2, -2), (2, 2), (-2, 2), (2, -2)]:
        edge |= np.roll(np.roll(a, dy, 0), dx, 1)
    edge &= ~a
    edge[:3, :] = edge[-3:, :] = False; edge[:, :3] = edge[:, -3:] = False
    o = np.array(out); o[edge] = list(FIXED["k"]) + [255]
    bg = Image.new("RGBA", size, (46, 46, 52, 255)); bg.alpha_composite(Image.fromarray(o, "RGBA"))
    return bg
