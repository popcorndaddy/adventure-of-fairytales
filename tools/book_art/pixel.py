"""The Adventure Book as pixel art: one texel per GUI pixel, a fixed hand-picked palette, no generated noise.

Shapes are drawn deliberately (stepped page stacks, torn edges from hand-written offset runs, small sprites
written out pixel by pixel). Run:  python3 -m tools.book_art.pixel dev/adventure_book/pixel
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

PALETTE = {
    # the Adventure Book: old oxblood leather
    "l0": (34, 15, 14),     # outline
    "l1": (66, 26, 22),     # shadow
    "l2": (98, 38, 30),     # leather
    "l3": (128, 56, 40),    # worn highlight
    # brass fittings
    "b0": (78, 50, 20),
    "b1": (164, 118, 50),
    "b2": (226, 184, 96),
    # page stack edges
    "e1": (226, 200, 156),
    "e2": (196, 164, 118),
    "e3": (150, 116, 78),
    # paper
    "p0": (246, 228, 192),  # page
    "p1": (236, 212, 170),  # page shade / panel
    "p2": (214, 184, 136),  # fold, stamp
    "p3": (176, 136, 90),   # torn-edge line
    # ink
    "i0": (58, 36, 24),
    "i1": (150, 40, 30),    # red ink
    "i2": (120, 96, 70),    # faded ink
    # wax
    "w0": (96, 16, 20),
    "w1": (150, 30, 34),
    "w2": (196, 70, 66),
    # ribbon
    "r0": (70, 18, 22),
    "r1": (120, 30, 34),
    "r2": (160, 52, 50),
}
C = {k: v + (255,) for k, v in PALETTE.items()}

# Hand-written tear runs: each value is how many pixels the torn edge rises at that column (repeats).
TEAR = [0, 0, 1, 1, 1, 2, 2, 1, 1, 0, 0, 0, 0, 1, 2, 3, 3, 2, 2, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0, 1, 2, 2, 3, 2, 1, 1, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 2, 3, 2, 1, 0, 0]


def _sprite(rows: str, colors: dict) -> Image.Image:
    rows = rows.strip("\n").split("\n")
    w = max(len(r) for r in rows)
    img = Image.new("RGBA", (w, len(rows)), (0, 0, 0, 0))
    px = img.load()
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch in colors:
                px[x, y] = C[colors[ch]]
    return img


# ---------------- the open book ----------------
BOOK_W, BOOK_H = 256, 184
COVER = (0, 12, 255, 176)       # leather board
LEFT = (9, 4, 127, 158)         # left page (x0, y0, x1, y1)
RIGHT = (128, 4, 246, 158)
# how far the page top rises above y0, from the outer edge (index 0) to the gutter: drawn by hand, not computed
TOP_PROFILE = [0, 1, 1, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3,
               3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 2, 2, 2, 2, 2, 2, 2, 2,
               2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1,
               1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
TEXT_LEFT = (18, 14, 120, 150)  # text boxes
TEXT_RIGHT = (136, 14, 238, 150)


def _cover(d):
    x0, y0, x1, y1 = COVER
    d.rectangle((x0 + 1, y0, x1 - 1, y1), fill=C["l2"])
    d.rectangle((x0, y0 + 1, x1, y1 - 1), fill=C["l2"])
    # outline with stepped (rounded) corners
    d.line([(x0 + 2, y0), (x1 - 2, y0)], fill=C["l0"])
    d.line([(x0 + 2, y1), (x1 - 2, y1)], fill=C["l0"])
    d.line([(x0, y0 + 2), (x0, y1 - 2)], fill=C["l0"])
    d.line([(x1, y0 + 2), (x1, y1 - 2)], fill=C["l0"])
    for cx, cy in [(x0 + 1, y0 + 1), (x1 - 1, y0 + 1), (x0 + 1, y1 - 1), (x1 - 1, y1 - 1)]:
        d.point((cx, cy), fill=C["l0"])
    # light along the top, shadow along the bottom
    d.line([(x0 + 2, y0 + 1), (x1 - 2, y0 + 1)], fill=C["l3"])
    d.line([(x0 + 2, y1 - 1), (x1 - 2, y1 - 1)], fill=C["l1"])
    d.line([(x0 + 2, y1 - 2), (x1 - 2, y1 - 2)], fill=C["l1"])
    # blind-tooled border, broken where years of thumbs wore it away
    for x in range(x0 + 4, x1 - 3):
        if x % 23 not in (7, 8):
            d.point((x, y1 - 4), fill=C["l1"])
    # worn patches: a few deliberate scuffs on the board edges
    for (sx, sy, w) in [(30, y1 - 3, 9), (190, y1 - 3, 6), (x1 - 3, 60, 1), (x0 + 2, 120, 1)]:
        d.line([(sx, sy), (sx + w, sy)], fill=C["l3"])


def _brass(img, x, y, flip_x=False, flip_y=False):
    s = _sprite("""
2222211
2111100
2110.
210.
210
21
1.
""", {"2": "b2", "1": "b1", "0": "b0"})
    if flip_x:
        s = s.transpose(Image.FLIP_LEFT_RIGHT)
    if flip_y:
        s = s.transpose(Image.FLIP_TOP_BOTTOM)
    img.alpha_composite(s, (x, y))


def _page(d, box, outer_left: bool):
    x0, y0, x1, y1 = box
    width = x1 - x0
    top = y0 + 3
    # stacked leaves under the page: three stepped layers on the outer side and the bottom
    for k, col in ((6, "e3"), (4, "e2"), (2, "e1")):
        ox0 = x0 - k if outer_left else x0
        ox1 = x1 if outer_left else x1 + k
        d.rectangle((ox0, top + k + 2, ox1, y1 + k), fill=C[col])
        # leaf lines on the stack
        for x in range(ox0, ox1 + 1, 5):
            d.point((x, y1 + k), fill=C["e3"] if col != "e3" else C["l1"])
    # the page, its top curving up from the outer edge
    d.rectangle((x0, top, x1, y1), fill=C["p0"])
    for i in range(width + 1):
        x = x0 + i if outer_left else x1 - i
        r = TOP_PROFILE[min(i, len(TOP_PROFILE) - 1)]
        if r:
            d.line([(x, top - r), (x, top)], fill=C["p0"])
        d.point((x, top - r - 1), fill=C["p3"])
    # torn bottom edge: the tear shows the leaf beneath
    for i in range(width + 1):
        x = x0 + i
        h = TEAR[(i + (0 if outer_left else 17)) % len(TEAR)]
        if h:
            d.line([(x, y1 - h + 1), (x, y1)], fill=C["e1"])
        d.point((x, y1 - h), fill=C["p3"])
    # outer edge
    xo = x0 if outer_left else x1
    d.line([(xo, top), (xo, y1)], fill=C["p3"])
    # fold: the page darkens into the gutter
    sgn = 1 if outer_left else -1
    xg = x1 if outer_left else x0
    for k, col in ((0, "p2"), (1, "p2"), (2, "p1"), (3, "p1"), (4, "p1"), (6, "p1")):
        xx = xg - sgn * k
        d.line([(xx, top - (TOP_PROFILE[-1] if k > 2 else 0)), (xx, y1 - 1)], fill=C[col])


def _curl(img, x, y):
    """Dog-eared bottom-right corner of the right page."""
    s = _sprite("""
......3
.....31
....311
...3111
..33221
.3.3221
3...333
""", {"3": "p3", "2": "p2", "1": "p1"})
    img.alpha_composite(s, (x, y))


def _ribbon(img, x, y):
    s = _sprite("""
0110
0120
0120
0110
0120
0120
0110
0120
0120
0110
0120
0120
0110
0120
0120
0110
0120
0120
0110
0120
0110
01.0
0..0
""", {"0": "r0", "1": "r1", "2": "r2"})
    img.alpha_composite(s, (x, y))


def book() -> Image.Image:
    img = Image.new("RGBA", (BOOK_W, BOOK_H), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    _cover(d)
    _page(d, LEFT, True)
    _page(d, RIGHT, False)
    # gutter: the two pages meet in a dark fold
    d.line([(127, 6), (127, 158)], fill=C["p3"])
    d.line([(128, 6), (128, 158)], fill=C["e3"])
    _curl(img, RIGHT[2] - 7, RIGHT[3] - 7)
    _brass(img, COVER[0], COVER[1])
    _brass(img, COVER[2] - 6, COVER[1], flip_x=True)
    _brass(img, COVER[0], COVER[3] - 6, flip_y=True)
    _brass(img, COVER[2] - 6, COVER[3] - 6, flip_x=True, flip_y=True)
    _ribbon(img, 126, 158)
    return img


# ---------------- small pieces ----------------
def tab() -> Image.Image:
    """A torn parchment slip pinned to the page edge; the icon sits on it."""
    return _sprite("""
..33333333333333333.....
.3000000000000000003....
30000000000000000000333.
300000000000000000000003
3000000000000000000000.3
300000000000000000000003
300000000000000000000003
3000000000000000000000.3
300000000000000000000003
300000000000000000000003
30000000000000000000003.
300000000000000000000003
3000000000000000000000.3
300000000000000000000003
311111111111111111111113
311111111111111111113333
.33333333333333333333...
........................
""", {"3": "p3", "0": "p0", "1": "p1"})


def _seal():
    return _sprite("""
....00000....
..001111100..
.01112221110.
.01121112110.
0112111112110
0111222221110
0111121211110
0111222221110
0111111111110
.01111111110.
.00111111100.
..001111100..
....00000....
""", {"0": "w0", "1": "w1", "2": "w2"})


def arrow(right=True) -> Image.Image:
    s = _sprite("""
......1....
......11...
0000000011.
00000000011
0000000011.
......11...
......1....
""", {"0": "i0", "1": "i1"})
    return s if right else s.transpose(Image.FLIP_LEFT_RIGHT)


def underline() -> Image.Image:
    """A quick inked rule with a flick at each end, as if drawn with a quill."""
    w = 96
    img = Image.new("RGBA", (w, 4), (0, 0, 0, 0))
    px = img.load()
    for x in range(4, w - 4):
        y = 1 if (x // 19) % 2 == 0 else 2
        px[x, y] = C["i0"]
    for x, y in [(0, 3), (1, 3), (2, 2), (3, 2), (w - 4, 2), (w - 3, 1), (w - 2, 1), (w - 1, 0)]:
        px[x, y] = C["i0"]
    return img






def build(out: Path):
    out = Path(out)
    out.mkdir(parents=True, exist_ok=True)
    book().save(out / "book.png")
    tab().save(out / "tab.png")
    _seal().save(out / "seal.png")
    arrow(True).save(out / "arrow_next.png")
    arrow(False).save(out / "arrow_prev.png")
    underline().save(out / "underline.png")


if __name__ == "__main__":
    build(Path(sys.argv[1] if len(sys.argv) > 1 else "dev/adventure_book/pixel"))
