"""Mock-ups of the Sorting Crate's tell-tale (owner, 13 Dec): a subtle sign, visible from the front even with a
backpack on top, that items are waiting in the crate (not picked up, or in the unsure row).
A: the gauge's last lamp glows amber and breathes slowly.  B: a paper note sticks out of the mail slot.  C: both.
Hand-placed pixels on the real 16x16 front texture; the 3D view uses the real front, side and top textures.

    python3 tools/crate_art/telltale_mockup.py out.png
"""
import sys
from pathlib import Path
from PIL import Image, ImageDraw

T = Path(__file__).resolve().parents[2] / "industry-mod/res/assets/aof_industry/textures/block"
front = Image.open(T / "sorting_crate_front.png").convert("RGBA")
side = Image.open(T / "sorting_crate_side.png").convert("RGBA")
top = Image.open(T / "sorting_crate_top.png").convert("RGBA")

AMBER = [(0xff, 0xc8, 0x5a), (0xe8, 0x9a, 0x32), (0xb4, 0x6e, 0x22)]       # bright, mid, dim (hue-shifted ramp)
PAPER = [(0xf4, 0xec, 0xd6), (0xdc, 0xcf, 0xae), (0xb0, 0x9c, 0x78)]      # light, mid, shadow


def lamp(im, bright=True):
    px = im.load()
    px[10, 8] = AMBER[0] + (255,) if bright else AMBER[1] + (255,)
    return im


def note(im):
    """A folded slip pushed out of the slot: it hangs over the brass only (rows 4-6), with a darker left edge and a
    fold line, so it reads as paper at a glance and never covers the lamps."""
    px = im.load()
    px[7, 4] = PAPER[1] + (255,); px[8, 4] = PAPER[1] + (255,)          # in the slot's mouth
    px[7, 5] = PAPER[0] + (255,); px[8, 5] = PAPER[0] + (255,)
    px[7, 6] = PAPER[0] + (255,); px[8, 6] = PAPER[1] + (255,)
    px[6, 5] = PAPER[2] + (255,); px[6, 6] = PAPER[2] + (255,)          # its shaded edge
    px[9, 6] = (0x6a, 0x4a, 0x2a, 255)                                  # its shadow on the brass
    return im


def iso(face_front, face_side, face_top, s=8, pack=True):
    """The crate from the front-left at s pixels per texel, faces mapped with a true perspective transform, and a
    backpack-sized box sitting on top (covering most of the top, as in the owner's base)."""
    import numpy as np
    W = 16 * s
    out = Image.new("RGBA", (int(W * 2.0), int(W * 2.2)), (0, 0, 0, 0))
    E1 = np.array([0.86, 0.42]) * W         # along the front, one block
    E2 = np.array([-0.55, -0.30]) * W       # into the block (towards the back)
    UP = np.array([0.0, -1.0]) * W
    O = np.array([W * 0.75, W * 1.95])      # front-left-bottom corner
    def P(a, b, c): return tuple((O + a * E1 + b * E2 + c * UP).astype(int))
    def quad(img, pts, shade=1.0):
        im = img.resize((W, W), Image.NEAREST)
        if shade != 1.0:
            r, g, b, a = im.split(); im = Image.merge("RGBA", [x.point(lambda v: int(v * shade)) for x in (r, g, b)] + [a])
        xs = [p[0] for p in pts]; ys = [p[1] for p in pts]
        x0, y0 = min(xs), min(ys); w, h = max(xs) - x0 + 1, max(ys) - y0 + 1
        q = [(p[0] - x0, p[1] - y0) for p in pts]
        A, B = [], []
        for (X, Y), (u, v) in zip(q, [(0, 0), (0, W), (W, W), (W, 0)]):
            A.append([X, Y, 1, 0, 0, 0, -u * X, -u * Y]); B.append(u)
            A.append([0, 0, 0, X, Y, 1, -v * X, -v * Y]); B.append(v)
        coef = np.linalg.solve(np.array(A, float), np.array(B, float))
        warped = im.transform((w, h), Image.PERSPECTIVE, data=tuple(coef), resample=Image.NEAREST)
        mask = Image.new("L", (w, h), 0); ImageDraw.Draw(mask).polygon(q, fill=255)
        out.paste(warped, (x0, y0), mask)
    # faces given as (upper-left, lower-left, lower-right, upper-right) of the texture
    quad(face_side, [P(0, 1, 1), P(0, 1, 0), P(0, 0, 0), P(0, 0, 1)], 0.7)                  # left side
    quad(face_front, [P(0, 0, 1), P(0, 0, 0), P(1, 0, 0), P(1, 0, 1)])                       # front
    quad(face_top, [P(0, 1, 1), P(0, 0, 1), P(1, 0, 1), P(1, 1, 1)], 1.1)                    # top
    if pack:
        d = ImageDraw.Draw(out)
        a0, a1, b0, b1, h = 0.12, 0.88, 0.15, 0.85, 0.8
        def poly(pts, fill): d.polygon([P(*p) for p in pts], fill=fill, outline=(64, 28, 18))
        poly([(a0, b1, 1), (a0, b0, 1), (a0, b0, 1 + h), (a0, b1, 1 + h)], (118, 50, 32))     # its left
        poly([(a0, b0, 1), (a1, b0, 1), (a1, b0, 1 + h), (a0, b0, 1 + h)], (156, 66, 42))     # its front
        poly([(a0, b0, 1 + h), (a1, b0, 1 + h), (a1, b1, 1 + h), (a0, b1, 1 + h)], (184, 86, 56))  # its top
        poly([(a0 + 0.15, b0, 1.2), (a1 - 0.15, b0, 1.2), (a1 - 0.15, b0, 1.55), (a0 + 0.15, b0, 1.55)], (134, 56, 36))  # a pocket
    return out


if __name__ == "__main__":
    variants = [("Now: nothing waiting", front.copy()), ("A: amber lamp", lamp(front.copy())),
                ("B: a note in the slot", note(front.copy())), ("C: both", lamp(note(front.copy())))]
    tile = 230
    out = Image.new("RGBA", (tile * 4 + 40, 640), (36, 38, 40, 255))
    d = ImageDraw.Draw(out)
    for i, (name, f) in enumerate(variants):
        x = 20 + i * tile
        d.text((x, 10), name, fill=(230, 226, 214))
        out.paste(f.resize((192, 192), Image.NEAREST), (x, 34))
        out.alpha_composite(iso(f, side, top, s=8), (x - 30, 260))
    d.text((20, 610), "Flat face at 12x; below, the crate in 3D with a backpack on top. A's lamp would breathe slowly (dim to bright over ~2 s).", fill=(200, 196, 180))
    out.convert("RGB").save(sys.argv[1] if len(sys.argv) > 1 else "/tmp/telltale.png")
