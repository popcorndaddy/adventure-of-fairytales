"""Original book art for the Adventure Book, generated procedurally at 2x texel density.

Nothing here is traced or copied: leather, parchment, ribbons and ornaments are built from noise and shapes.
Run:  python3 -m tools.book_art.textures dev/adventure_book/textures
"""
from __future__ import annotations

import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

D = 2  # texels per GUI px

PALETTE = {
    "leather": (92, 26, 28),
    "leather_dark": (52, 14, 16),
    "leather_light": (140, 58, 48),
    "brass": (196, 154, 78),
    "brass_dark": (104, 72, 30),
    "brass_light": (246, 220, 150),
    "parchment": (238, 222, 186),
    "parchment_edge": (176, 128, 74),
    "ink": (44, 27, 18),
    "ink_red": (122, 30, 24),
    "seal": (150, 24, 32),
    "gold": (201, 163, 90),
}

# Text boxes inside spread.png (texels): each page is 146x180 GUI; box 118x150, inset 14 from outer edge and gutter.
TEXT_BOXES = [(14 * D, 15 * D, (14 + 118) * D, (15 + 150) * D),
              ((146 + 14) * D, 15 * D, (146 + 14 + 118) * D, (15 + 150) * D)]


# ---------- noise helpers ----------
def _rng(seed, salt):
    return np.random.default_rng(seed * 7919 + salt)


def _smooth_noise(rng, h, w, cell):
    """Value noise: random grid of size (h/cell, w/cell) upscaled with bicubic interpolation, in [-1, 1]."""
    gh, gw = max(2, h // cell + 2), max(2, w // cell + 2)
    g = rng.random((gh, gw)).astype(np.float32)
    img = Image.fromarray((g * 255).astype(np.uint8), "L").resize((gw * cell, gh * cell), Image.BICUBIC)
    a = np.asarray(img, np.float32)[:h, :w] / 127.5 - 1.0
    return a


def _fbm(rng, h, w, cells, weights):
    out = np.zeros((h, w), np.float32)
    for c, wt in zip(cells, weights):
        out += _smooth_noise(rng, h, w, c) * wt
    return out / sum(weights)


def _apply(base, delta):
    """base: HxWx3 float, delta: HxW float (per-channel scale applied uniformly)."""
    return np.clip(base + delta[..., None], 0, 255)


def _to_img(a, alpha=None):
    a = np.clip(a, 0, 255).astype(np.uint8)
    if alpha is None:
        return Image.fromarray(a, "RGB")
    return Image.fromarray(np.dstack([a, np.clip(alpha, 0, 255).astype(np.uint8)]), "RGBA")


def _edge_dist(h, w):
    y = np.arange(h)[:, None]; x = np.arange(w)[None, :]
    return np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)).astype(np.float32)


# ---------- leather ----------
def _leather(rng, h, w):
    base = np.ones((h, w, 3), np.float32) * np.array(PALETTE["leather"], np.float32)
    mott = _fbm(rng, h, w, [64, 24], [1.0, 0.6]) * 20
    grain = _fbm(rng, h, w, [3, 2], [1.0, 1.0]) * 14
    # crackle: thin dark veins along noise ridges
    ridge = np.abs(_fbm(rng, h, w, [14, 7], [1.0, .5]))
    grain = grain - np.clip(0.06 - ridge, 0, 0.06) / 0.06 * 18
    a = _apply(base, mott + grain)
    # pores: sparse darker specks
    pores = rng.random((h, w)) < 0.025
    a[pores] *= 0.82
    # wear: lighter scuffs on raised areas
    scuff = np.clip(_fbm(rng, h, w, [24, 8], [1, .5]) - 0.35, 0, 1) * 40
    a = _apply(a, scuff)
    # edge darkening
    e = _edge_dist(h, w)
    a *= (0.55 + 0.45 * np.clip(e / 18.0, 0, 1))[..., None]
    return a


def _emboss_rect(draw, box, dark, light, width=1):
    x0, y0, x1, y1 = box
    draw.rectangle((x0, y0, x1, y1), outline=dark, width=width)
    draw.rectangle((x0 + 1, y0 + 1, x1 + 1, y1 + 1), outline=light, width=width)


def _brass_corner(img, x, y, size, flip_x, flip_y):
    """A riveted brass corner cap: a triangle with a lit bevel."""
    cap = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(cap)
    pts = [(0, 0), (size - 1, 0), (0, size - 1)]
    d.polygon(pts, fill=PALETTE["brass"])
    # bevel: light on the outer edges, dark on the diagonal
    d.line([(0, 0), (size - 1, 0)], fill=PALETTE["brass_light"], width=2)
    d.line([(0, 0), (0, size - 1)], fill=PALETTE["brass_light"], width=2)
    d.line([(size - 1, 0), (0, size - 1)], fill=PALETTE["brass_dark"], width=2)
    # engraved inner line
    k = size // 3
    d.line([(k + 4, 3), (3, k + 4)], fill=PALETTE["brass_dark"], width=1)
    # rivet
    r = max(2, size // 9)
    cx, cy = size // 4, size // 4
    d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=PALETTE["brass_dark"])
    d.ellipse((cx - r + 1, cy - r + 1, cx + r - 1, cy + r - 1), fill=PALETTE["brass_light"])
    d.point((cx + 1, cy + 1), fill=PALETTE["brass"])
    if flip_x:
        cap = cap.transpose(Image.FLIP_LEFT_RIGHT)
    if flip_y:
        cap = cap.transpose(Image.FLIP_TOP_BOTTOM)
    shadow = Image.new("RGBA", cap.size, (0, 0, 0, 0))
    shadow.paste((20, 6, 6, 140), mask=cap.split()[3])
    img.alpha_composite(shadow.filter(ImageFilter.GaussianBlur(1.5)), (x + 1, y + 2))
    img.alpha_composite(cap, (x, y))


def cover(seed):
    w, h = 632, 408
    rng = _rng(seed, 1)
    img = _to_img(_leather(rng, h, w)).convert("RGBA")
    d = ImageDraw.Draw(img)
    dark = PALETTE["leather_dark"] + (255,)
    light = PALETTE["leather_light"] + (255,)
    d.rectangle((0, 0, w - 1, h - 1), outline=(28, 8, 8, 255), width=2)
    _emboss_rect(d, (8, 8, w - 10, h - 10), dark, light)
    _emboss_rect(d, (13, 13, w - 15, h - 15), dark, light)
    # spine shadow down the middle (the open book folds here)
    a = np.asarray(img, np.float32)
    x = np.arange(w)[None, :]
    fold = 1 - 0.45 * np.exp(-((x - w / 2) ** 2) / (2 * 14 ** 2))
    a[..., :3] *= fold[..., None]
    img = Image.fromarray(a.astype(np.uint8), "RGBA")
    s = 44
    _brass_corner(img, 0, 0, s, False, False)
    _brass_corner(img, w - s, 0, s, True, False)
    _brass_corner(img, 0, h - s, s, False, True)
    _brass_corner(img, w - s, h - s, s, True, True)
    return img


def cover_closed(seed):
    w, h = 340, 420
    rng = _rng(seed, 2)
    img = _to_img(_leather(rng, h, w)).convert("RGBA")
    d = ImageDraw.Draw(img)
    dark = PALETTE["leather_dark"] + (255,)
    light = PALETTE["leather_light"] + (255,)
    gold = PALETTE["gold"] + (255,)
    gold_d = (110, 80, 34, 255)
    d.rectangle((0, 0, w - 1, h - 1), outline=(28, 8, 8, 255), width=2)
    # spine on the left with raised bands
    spine = 30
    a = np.asarray(img, np.float32)
    x = np.arange(w)[None, :]
    sh = np.where(x < spine, 0.78 + 0.22 * np.sin(np.pi * x / spine), 1.0)
    sh = sh * np.where((x >= spine) & (x < spine + 6), 0.6 + 0.4 * (x - spine) / 6, 1.0)
    a[..., :3] *= sh[..., None]
    img = Image.fromarray(a.astype(np.uint8), "RGBA")
    d = ImageDraw.Draw(img)
    for i in range(5):
        y = 60 + i * 72
        d.rectangle((2, y, spine - 2, y + 7), fill=PALETTE["leather"] + (255,))
        d.line([(2, y), (spine - 2, y)], fill=light, width=2)
        d.line([(2, y + 7), (spine - 2, y + 7)], fill=dark, width=2)
    # gilt frame on the board
    fx0, fy0, fx1, fy1 = spine + 18, 18, w - 18, h - 18
    _emboss_rect(d, (fx0, fy0, fx1, fy1), gold_d, gold)
    _emboss_rect(d, (fx0 + 7, fy0 + 7, fx1 - 7, fy1 - 7), dark, light)
    # corner fleurons in gilt
    for cx, cy, sx, sy in [(fx0 + 7, fy0 + 7, 1, 1), (fx1 - 7, fy0 + 7, -1, 1), (fx0 + 7, fy1 - 7, 1, -1), (fx1 - 7, fy1 - 7, -1, -1)]:
        for t in range(3):
            r = 9 + t * 7
            d.arc((cx - r, cy - r, cx + r, cy + r),
                  start={(1, 1): 0, (-1, 1): 90, (-1, -1): 180, (1, -1): 270}[(sx, sy)],
                  end={(1, 1): 90, (-1, 1): 180, (-1, -1): 270, (1, -1): 360}[(sx, sy)],
                  fill=gold if t != 1 else gold_d, width=2)
        d.ellipse((cx + sx * 4 - 3, cy + sy * 4 - 3, cx + sx * 4 + 3, cy + sy * 4 + 3), fill=gold)
    # central medallion (a crown over a compass rose, our own mark)
    cx, cy = (fx0 + fx1) // 2, (fy0 + fy1) // 2 + 54
    for r, col in [(46, gold_d), (44, gold), (40, dark), (38, PALETTE["leather"] + (255,))]:
        d.ellipse((cx - r, cy - r, cx + r, cy + r), outline=col, width=2)
    for k in range(8):
        ang = k * math.pi / 4
        L = 32 if k % 2 == 0 else 20
        tip = (cx + L * math.sin(ang), cy - L * math.cos(ang))
        l = (cx + 6 * math.sin(ang - math.pi / 2), cy - 6 * math.cos(ang - math.pi / 2))
        r = (cx + 6 * math.sin(ang + math.pi / 2), cy - 6 * math.cos(ang + math.pi / 2))
        d.polygon([tip, l, (cx, cy), r], fill=gold if k % 2 == 0 else gold_d)
    d.ellipse((cx - 5, cy - 5, cx + 5, cy + 5), fill=gold_d, outline=gold)
    # crown above the rose
    ky = cy - 62
    d.polygon([(cx - 22, ky + 14), (cx - 22, ky), (cx - 11, ky + 8), (cx, ky - 6), (cx + 11, ky + 8), (cx + 22, ky), (cx + 22, ky + 14)],
              fill=gold, outline=gold_d)
    d.rectangle((cx - 23, ky + 14, cx + 23, ky + 19), fill=gold_d)
    for px in (cx - 22, cx, cx + 22):
        py = ky if px != cx else ky - 6
        d.ellipse((px - 3, py - 4, px + 3, py + 2), fill=gold_d, outline=gold)
    _brass_corner(img, w - 40, 0, 40, True, False)
    _brass_corner(img, w - 40, h - 40, 40, True, True)
    return img


# ---------- parchment ----------
def _parchment(rng, h, w):
    base = np.ones((h, w, 3), np.float32) * np.array(PALETTE["parchment"], np.float32)
    mott = _fbm(rng, h, w, [90, 40, 14], [1.0, 0.7, 0.35]) * 9
    a = _apply(base, mott)
    # fibres: short slanted strokes, a touch darker or lighter
    fib = Image.new("L", (w, h), 128)
    fd = ImageDraw.Draw(fib)
    for _ in range(w * h // 260):
        x, y = rng.random() * w, rng.random() * h
        L = 3 + rng.random() * 9
        ang = rng.normal(0, 0.35)
        v = int(128 + (-1 if rng.random() < 0.7 else 1) * (4 + rng.random() * 7))
        fd.line([(x, y), (x + L * math.cos(ang), y + L * math.sin(ang))], fill=v, width=1)
    a = _apply(a, (np.asarray(fib.filter(ImageFilter.GaussianBlur(0.4)), np.float32) - 128) * 0.55)
    # warm tint toward brown
    return a


def _foxing(rng, h, w, n, keep_out):
    spots = Image.new("L", (w, h), 0)
    sd = ImageDraw.Draw(spots)
    for _ in range(n):
        x, y = rng.random() * w, rng.random() * h
        if any(x0 + 6 < x < x1 - 6 and y0 + 6 < y < y1 - 6 for x0, y0, x1, y1 in keep_out):
            if rng.random() < 0.85:
                continue
        r = 1 + rng.random() ** 2 * 6
        sd.ellipse((x - r, y - r, x + r, y + r), fill=int(40 + rng.random() * 70))
    return np.asarray(spots.filter(ImageFilter.GaussianBlur(1.2)), np.float32) / 255.0


def spread(seed):
    w, h = 584, 360
    rng = _rng(seed, 3)
    a = _parchment(rng, h, w)
    fox = _foxing(rng, h, w, 140, TEXT_BOXES)
    brown = np.array([150, 96, 52], np.float32)
    a = a * (1 - fox[..., None] * 0.55) + brown * (fox[..., None] * 0.55)
    # edge burn per page: outer edges darker, ragged
    page_w = w // 2
    ragged = _fbm(rng, h, w, [10, 4], [1, .5]) * 5
    x = np.arange(w)[None, :].repeat(h, 0).astype(np.float32)
    y = np.arange(h)[:, None].repeat(w, 1).astype(np.float32)
    xo = np.where(x < page_w, x, (w - 1) - x)                       # distance to outer side edge
    yo = np.minimum(y, h - 1 - y)
    edge = np.minimum(xo, yo) + ragged
    burn = np.clip(1 - edge / 26.0, 0, 1) ** 1.6
    edge_col = np.array(PALETTE["parchment_edge"], np.float32)
    a = a * (1 - burn[..., None] * 0.75) + edge_col * (burn[..., None] * 0.75)
    # page curvature: each page lifts toward the outside and sinks into the gutter
    g = np.abs(x - page_w)
    deep = np.exp(-(g ** 2) / (2 * 5 ** 2)) * 0.55 + np.exp(-(g ** 2) / (2 * 22 ** 2)) * 0.22
    shadow_col = np.array([112, 70, 38], np.float32)
    a = a * (1 - deep[..., None]) + shadow_col * deep[..., None]
    # a soft highlight where the page rolls up out of the gutter
    hump = np.exp(-((g - 30) ** 2) / (2 * 10 ** 2)) * 0.035
    lift = 1 + hump + 0.03 * np.clip((g - 40) / (page_w - 40), 0, 1)
    a *= lift[..., None]
    # thin dark outline so the page block reads against the cover
    img = _to_img(a).convert("RGBA")
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w - 1, h - 1), outline=(120, 84, 48, 255))
    # page-block edges: stacked leaves visible at the outer sides and bottom
    for i in range(1, 4):
        c = (205 - i * 18, 180 - i * 18, 140 - i * 16, 255)
        d.line([(i, h - 1 - i), (page_w - 6, h - 1 - i)], fill=c)
        d.line([(page_w + 6, h - 1 - i), (w - 1 - i, h - 1 - i)], fill=c)
    # stitching in the gutter
    for yy in range(18, h - 18, 26):
        d.line([(page_w, yy), (page_w, yy + 9)], fill=(150, 118, 80, 255), width=1)
        d.point((page_w, yy - 2), fill=(70, 46, 30, 255))
        d.point((page_w, yy + 11), fill=(70, 46, 30, 255))
    return img


# ---------- ribbon, ornaments ----------
def ribbon(seed, color=(140, 32, 40)):
    """A silk ribbon tab, pointing right, with a forked (swallowtail) end. Tinted per section in code."""
    w, h = 48, 32
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    notch = 9
    d.polygon([(0, 2), (w - 1, 2), (w - 1 - notch, h // 2), (w - 1, h - 3), (0, h - 3)], fill=color + (255,))
    a = np.asarray(img, np.float32)
    y = np.arange(h)[:, None].astype(np.float32)
    shade = 0.78 + 0.35 * np.exp(-((y - 10) ** 2) / 14) - 0.2 * np.clip((y - 18) / 10, 0, 1)
    a[..., :3] *= shade[..., None]
    rng = _rng(seed, 9)
    a[..., :3] *= (1 + (rng.random((h, w)) - 0.5) * 0.06)[..., None]
    img = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), "RGBA")
    d = ImageDraw.Draw(img)
    d.line([(0, 2), (w - 1, 2)], fill=(255, 255, 255, 60))
    d.line([(0, h - 3), (w - 1 - 1, h - 3)], fill=(0, 0, 0, 90))
    return img


def tab(seed):
    """A parchment index tab, cut from the same paper as the pages: rounded outer corners, burnt edges, grain.
    Drawn pointing right (the left edge tucks under the page block); flipped in code for the left side."""
    w, h = 64, 32
    rng = _rng(seed, 13)
    a = _parchment(rng, h, w)
    fox = _foxing(rng, h, w, 3, [])
    brown = np.array([150, 96, 52], np.float32)
    a = a * (1 - fox[..., None] * 0.5) + brown * (fox[..., None] * 0.5)
    mask = Image.new("L", (w, h), 0)
    md = ImageDraw.Draw(mask)
    md.rounded_rectangle((-12, 1, w - 1, h - 2), 9, fill=255)
    # distance to the cut edge drives the burn, like the pages
    m = np.asarray(mask.filter(ImageFilter.GaussianBlur(3)), np.float32) / 255.0
    ragged = _fbm(rng, h, w, [6, 3], [1, .5]) * 0.12
    burn = np.clip(1 - (m + ragged) * 1.25, 0, 1) ** 1.1
    edge_col = np.array(PALETTE["parchment_edge"], np.float32)
    a = a * (1 - burn[..., None] * 0.85) + edge_col * (burn[..., None] * 0.85)
    # the tab sinks into the page block on its left end
    x = np.arange(w)[None, :].astype(np.float32)
    a *= (0.80 + 0.20 * np.clip(x / 14.0, 0, 1))[..., None].repeat(h, 0)
    img = _to_img(a, np.asarray(mask, np.float32))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle((-12, 1, w - 1, h - 2), 9, outline=(110, 74, 42, 255), width=1)
    # a hand-inked border, like a ruled label
    ink = PALETTE["ink"] + (150,)
    d.rounded_rectangle((-12, 5, w - 5, h - 6), 6, outline=ink, width=1)
    return img


def seal(seed):
    s = 36
    img = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rng = _rng(seed, 11)
    pts = []
    for k in range(18):
        ang = k * 2 * math.pi / 18
        r = 15.5 + rng.random() * 2.2
        pts.append((s / 2 + r * math.cos(ang), s / 2 + r * math.sin(ang)))
    d.polygon(pts, fill=PALETTE["seal"] + (255,))
    d.ellipse((7, 7, s - 8, s - 8), outline=(98, 12, 20, 255), width=2)
    # pressed crown
    cx, cy = s // 2, s // 2 + 1
    d.polygon([(cx - 7, cy + 4), (cx - 7, cy - 3), (cx - 3, cy + 1), (cx, cy - 6), (cx + 3, cy + 1), (cx + 7, cy - 3), (cx + 7, cy + 4)],
              fill=(104, 14, 22, 255))
    a = np.asarray(img, np.float32)
    y = np.arange(s)[:, None]; x = np.arange(s)[None, :]
    light = 1 + 0.25 * np.clip(1 - np.hypot(x - 12, y - 11) / 16, 0, 1)
    a[..., :3] *= light[..., None]
    return Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), "RGBA")


def dropcap(seed):
    s = 44
    img = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    red = PALETTE["ink_red"] + (255,)
    gold = PALETTE["gold"] + (255,)
    d.rectangle((1, 1, s - 2, s - 2), fill=(232, 210, 168, 255), outline=red, width=2)
    d.rectangle((5, 5, s - 6, s - 6), outline=gold, width=1)
    # vine flourish in the corners
    for cx, cy in [(5, 5), (s - 6, 5), (5, s - 6), (s - 6, s - 6)]:
        d.ellipse((cx - 3, cy - 3, cx + 3, cy + 3), fill=gold, outline=red)
    return img


def divider(seed):
    w, h = 180, 12
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    ink = PALETTE["ink"] + (235,)
    cx, cy = w // 2, h // 2
    d.line([(8, cy), (cx - 12, cy)], fill=ink, width=2)
    d.line([(cx + 12, cy), (w - 9, cy)], fill=ink, width=2)
    d.polygon([(cx, cy - 5), (cx + 6, cy), (cx, cy + 5), (cx - 6, cy)], fill=PALETTE["ink_red"] + (230,))
    d.polygon([(cx, cy - 2), (cx + 2, cy), (cx, cy + 2), (cx - 2, cy)], fill=PALETTE["gold"] + (255,))
    for x in (cx - 16, cx + 16):
        d.ellipse((x - 2, cy - 2, x + 2, cy + 2), fill=ink)
    for x in (4, w - 5):
        d.ellipse((x - 2, cy - 2, x + 2, cy + 2), outline=ink)
    return img


def arrow(seed, right=True):
    w, h = 36, 20
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    ink = PALETTE["ink"] + (230,)
    # a quill-style pointing hand is too busy at this size: a calligraphic arrow with a tail curl
    d.line([(4, h // 2), (w - 10, h // 2)], fill=ink, width=2)
    d.polygon([(w - 3, h // 2), (w - 13, h // 2 - 7), (w - 10, h // 2), (w - 13, h // 2 + 7)], fill=PALETTE["ink_red"] + (255,))
    d.arc((0, h // 2 - 6, 8, h // 2 + 2), 90, 270, fill=ink, width=2)
    return img if right else img.transpose(Image.FLIP_LEFT_RIGHT)


def build(out: Path, seed: int = 1347):
    out = Path(out)
    out.mkdir(parents=True, exist_ok=True)
    cover(seed).save(out / "cover.png", optimize=False)
    cover_closed(seed).save(out / "cover_closed.png", optimize=False)
    spread(seed).save(out / "spread.png", optimize=False)
    tab(seed).save(out / "tab.png", optimize=False)
    seal(seed).save(out / "seal.png", optimize=False)
    dropcap(seed).save(out / "dropcap.png", optimize=False)
    divider(seed).save(out / "divider.png", optimize=False)
    arrow(seed, True).save(out / "arrow_next.png", optimize=False)
    arrow(seed, False).save(out / "arrow_prev.png", optimize=False)


if __name__ == "__main__":
    build(Path(sys.argv[1] if len(sys.argv) > 1 else "dev/adventure_book/textures"))
