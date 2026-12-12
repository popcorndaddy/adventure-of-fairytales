"""Pixel-art mock-ups of the Adventure Book at true Minecraft GUI scale.

The book is drawn at 1 texel per GUI pixel and scaled up with nearest-neighbour, exactly as the game draws GUI
textures; item icons are drawn at their real texel size too. The world behind stays at screen resolution.
Run:  python3 -m tools.book_art.mockup2 dev/adventure_book/preview
"""
from __future__ import annotations

import io
import re
import subprocess
import sys
from functools import lru_cache
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

from . import handfont, layout, pixel
from .assets import icon, _recipe, _ingredient, BOOK

C = pixel.C
FONTS = Path(__file__).parent / "fonts"
ART = Path(__file__).resolve().parents[2] / "dev/adventure_book/pixel"
LINE = {"body": 9, "hand": 10}


# ---------- type ----------
@lru_cache(maxsize=None)
def _font(role: str, bold: bool = False):
    if role == "head":
        # Pixelify Sans only lands on whole pixels at its native 16
        return ImageFont.truetype(str(FONTS / "PixelifySans.ttf"), 16)
    f = ImageFont.truetype(str(FONTS / "Tiny5.ttf"), 8)
    if bold:
        f.set_variation_by_axes([700, 100, 0, 0, 0])
    return f


def measure_px(text: str, role: str, bold: bool = False) -> int:
    if role == "hand":
        return handfont.measure(text)
    return round(_font(role, bold).getlength(text))


def _draw_text(img, x, y, text, role, color, bold=False):
    if role == "hand":
        return handfont.draw(img, x, y, text, color)
    d = ImageDraw.Draw(img)
    d.fontmode = "1"
    f = _font(role, bold)
    d.text((x, y - (5 if role == "head" else 2)), text, font=f, fill=color)
    return measure_px(text, role, bold)


def _pieces(runs):
    for r in runs:
        for part in re.split(r"(\n| +)", r.text):
            if part:
                yield layout.Run(part, r.style, r.link)


def wrap_runs(runs, role, width):
    lines, used = [[]], 0
    for p in _pieces(runs):
        if p.text == "\n":
            lines.append([]); used = 0; continue
        w = measure_px(p.text, role)
        if p.text.isspace():
            if lines[-1]:
                lines[-1].append(p); used += w
            continue
        if used + w > width and lines[-1]:
            while lines[-1] and lines[-1][-1].text.isspace():
                lines[-1].pop()
            lines.append([]); used = 0
        lines[-1].append(p); used += w
    return lines


def wrap_px(text, role, width):
    return ["".join(r.text for r in ln) for ln in wrap_runs(layout.parse(text), role, width)]


def _draw_lines(img, lines, x, y, role, max_lines=99):
    for i, ln in enumerate(lines[:max_lines]):
        cx = x
        for r in ln:
            col = C["i1"] if (r.link or "bold" in r.style) else C["i0"]   # emphasis is red ink, not bold
            cx += _draw_text(img, cx, y + i * LINE[role], r.text, role, col)
    return y + min(len(lines), max_lines) * LINE[role]


# ---------- art ----------
@lru_cache(maxsize=None)
def art(name):
    if not (ART / f"{name}.png").exists():
        pixel.build(ART)
    return Image.open(ART / f"{name}.png").convert("RGBA")


def _panel(img, x0, y0, x1, y1):
    """A torn paper card laid on the page: shade fill, hand-nicked outline."""
    d = ImageDraw.Draw(img)
    d.rectangle((x0 + 1, y0 + 1, x1 - 1, y1 - 1), fill=C["p1"])
    nicks = [3, 0, 0, 1, 0, 0, 0, 2, 0, 1, 0, 0]
    for x in range(x0 + 2, x1 - 1):
        d.point((x, y0 + (1 if nicks[x % len(nicks)] == 2 else 0)), fill=C["p3"])
        d.point((x, y1 - (1 if nicks[(x + 5) % len(nicks)] == 2 else 0)), fill=C["p3"])
    for y in range(y0 + 2, y1 - 1):
        d.point((x0 + (1 if nicks[y % len(nicks)] == 2 else 0), y), fill=C["p3"])
        d.point((x1 - (1 if nicks[(y + 3) % len(nicks)] == 2 else 0), y), fill=C["p3"])
    for cx, cy in ((x0 + 1, y0 + 1), (x1 - 1, y0 + 1), (x0 + 1, y1 - 1), (x1 - 1, y1 - 1)):
        d.point((cx, cy), fill=C["p3"])


def _header(img, box, text):
    """Headings are in Apollo's hand, centred over a quill rule."""
    x0, _, x1, _ = box
    w = handfont.measure(text)
    x = x0 + (x1 - x0 - w) // 2
    handfont.draw(img, x, box[1], text, C["i0"])
    ul = art("underline")
    img.alpha_composite(ul, (x0 + (x1 - x0 - ul.width) // 2, box[1] + 11))
    return box[1] + 18


# ---------- screen ----------
class Screen:
    def __init__(self, size, scale):
        self.size, self.k = size, scale
        self.gw, self.gh = size[0] // scale, size[1] // scale
        self.gui = Image.new("RGBA", (self.gw, self.gh), (0, 0, 0, 0))
        self.icons = []   # (item, gx, gy, gui_px)

    def icon(self, item, gx, gy, px=16):
        self.icons.append((item, gx, gy, px))

    def finish(self):
        bg = _world(self.size)
        up = self.gui.resize((self.gw * self.k, self.gh * self.k), Image.NEAREST)
        bg.alpha_composite(up)
        for item, gx, gy, px in self.icons:
            ic = icon(item).resize((px * self.k, px * self.k), Image.NEAREST)
            bg.alpha_composite(ic, (int(gx * self.k), int(gy * self.k)))
        return bg.convert("RGB")


@lru_cache(maxsize=4)
def _world_cached(size):
    frame = Path("/tmp/trl/shots/s03.mp4")
    if frame.exists():
        raw = subprocess.run(["ffmpeg", "-nostdin", "-loglevel", "error", "-ss", "2", "-i", str(frame), "-frames:v", "1",
                              "-f", "image2pipe", "-vcodec", "png", "-"], capture_output=True).stdout
        bg = Image.open(io.BytesIO(raw)).convert("RGB").resize(size, Image.LANCZOS)
    else:
        bg = Image.new("RGB", size, (60, 70, 60))
    # vanilla darkens the world behind a screen with a flat translucent fill
    return Image.blend(bg, Image.new("RGB", size, (16, 16, 16)), 0.62).convert("RGBA")


def _world(size):
    return _world_cached(size).copy()


def book_origin(s):
    return (s.gw - pixel.BOOK_W) // 2, (s.gh - pixel.BOOK_H) // 2 + 4


def book_bounds(size, scale):
    gw, gh = size[0] // scale, size[1] // scale
    bx, by = (gw - pixel.BOOK_W) // 2, (gh - pixel.BOOK_H) // 2 + 4
    return ((bx - 16) * scale, by * scale, (bx + pixel.BOOK_W + 16) * scale, (by + pixel.BOOK_H) * scale)


def _tabs(s, bx, by, cats, hover=None):
    """Torn parchment slips tucked behind the page block: nine down the right, the rest down the left."""
    tab = art("tab")
    slips = []
    for i, cat in enumerate(cats):
        right = i < 9
        row = i if right else i - 9
        y = by + 18 + row * 16
        out = 16 + (5 if cat["id"] == hover else 0)
        if right:
            x = bx + pixel.BOOK_W - 1 + out - tab.width
            s.gui.alpha_composite(tab, (x, y))
            s.icon(cat["icon"], x + tab.width - 15, y + 2, 12)
        else:
            x = bx + 1 - out
            s.gui.alpha_composite(tab.transpose(Image.FLIP_LEFT_RIGHT), (x, y))
            s.icon(cat["icon"], x + 3, y + 2, 12)
        if cat["id"] == hover:
            slips.append((x, y, cat["name"], right))
    return slips


def _tooltip(s, x, y, lines):
    w = max(measure_px(t, "body") for t, _ in lines) + 7
    h = len(lines) * 9 + 4
    _panel(s.gui, x, y, x + w, y + h)
    ImageDraw.Draw(s.gui).rectangle((x + 1, y + 1, x + w - 1, y + h - 1), fill=C["p0"])
    _panel_outline_only(s.gui, x, y, x + w, y + h)
    for i, (t, col) in enumerate(lines):
        _draw_text(s.gui, x + 4, y + 3 + i * 9, t, "body", C[col])


def _panel_outline_only(img, x0, y0, x1, y1):
    d = ImageDraw.Draw(img)
    d.line([(x0 + 1, y0), (x1 - 1, y0)], fill=C["p3"]); d.line([(x0 + 1, y1), (x1 - 1, y1)], fill=C["p3"])
    d.line([(x0, y0 + 1), (x0, y1 - 1)], fill=C["p3"]); d.line([(x1, y0 + 1), (x1, y1 - 1)], fill=C["p3"])


def _open(s, book, hover=None):
    bx, by = book_origin(s)
    slips = _tabs(s, bx, by, book.categories, hover)
    s.gui.alpha_composite(art("book"), (bx, by))
    for x, y, name, right in slips:
        w = measure_px(name, "body") + 8
        tx = x + art("tab").width + 2 if right else x - w - 2
        _tooltip(s, tx, y + 3, [(name, "i0")])
    return bx, by


def _boxes(bx, by):
    L = pixel.TEXT_LEFT; R = pixel.TEXT_RIGHT
    return (bx + L[0], by + L[1], bx + L[2], by + L[3]), (bx + R[0], by + R[1], bx + R[2], by + R[3])


def _folio(s, box, n):
    t = str(n)
    _draw_text(s.gui, box[0] + (box[2] - box[0] - measure_px(t, "body")) // 2, box[3] - 2, t, "body", C["i2"])


def _arrows(s, bx, by, back=True):
    s.gui.alpha_composite(art("arrow_prev"), (bx + 16, by + 145))
    s.gui.alpha_composite(art("arrow_next"), (bx + 229, by + 145))


# ---------- screens ----------
def screen_cover(s, book):
    c = art("cover_closed")
    x, y = (s.gw - c.width) // 2, (s.gh - c.height) // 2 - 4
    s.gui.alpha_composite(c, (x, y))
    cx0, cx1 = x + 17, x + c.width - 11
    for t, yy in (("ADVENTURE", y + 30), ("BOOK", y + 44)):
        w = measure_px(t, "head")
        tx = cx0 + (cx1 - cx0 - w) // 2
        _draw_text(s.gui, tx + 1, yy + 1, t, "head", C["l0"])
        _draw_text(s.gui, tx, yy, t, "head", C["b2"])
    sub = "Apollo Thorne"
    tx = cx0 + (cx1 - cx0 - handfont.measure(sub)) // 2
    handfont.draw(s.gui, tx, y + 136, sub, C["b1"])
    hint = "Click to open"
    _draw_text(s.gui, (s.gw - measure_px(hint, "body")) // 2, y + c.height + 6, hint, "body", (220, 210, 190, 255))


def screen_contents(s, book):
    bx, by = _open(s, book, hover="dragons")
    L, R = _boxes(bx, by)
    yy = _header(s.gui, L, "Contents")
    cats = book.categories
    for box, part, y0 in ((L, cats[:8], yy), (R, cats[8:], R[1] + 2)):
        y = y0
        for cat in part:
            s.icon(cat["icon"], box[0] + 1, y - 2, 12)
            _draw_text(s.gui, box[0] + 16, y, cat["name"], "body", C["i0"])
            y += 13
    # continue reading
    y = R[1] + 2 + 8 * 13 + 1
    _panel(s.gui, R[0] - 2, y, R[2], y + 22)
    _draw_text(s.gui, R[0] + 3, y + 4, "Continue reading", "body", C["i2"])
    handfont.draw(s.gui, R[0] + 3, y + 11, "What's Left", C["i1"])
    s.gui.alpha_composite(art("seal"), (R[2] - 16, y + 5))
    _arrows(s, bx, by)


def _entry(s, book, eid, role):
    entry = book.entries[eid]
    bx, by = _open(s, book)
    L, R = _boxes(bx, by)
    y = _header(s.gui, L, entry["name"])
    # flow the entry's pages across the spread
    lines = []
    for p in entry["pages"]:
        if p.get("type") != "patchouli:text":
            break
        if lines:
            lines.append([])
        lines += wrap_runs(layout.parse(p["text"]), role, L[2] - L[0])
    cap_left = (L[3] - 10 - y) // LINE[role]
    _draw_lines(s.gui, lines, L[0], y, role, cap_left)
    rest = lines[cap_left:]
    while rest and not rest[0]:
        rest = rest[1:]
    end = _draw_lines(s.gui, rest, R[0], R[1], role, (R[3] - 10 - R[1]) // LINE[role])
    _folio(s, L, 1); _folio(s, R, 2)
    _arrows(s, bx, by)
    return bx, by, L, R, end


def screen_guide(s, book):
    _entry(s, book, "world/difficulty" if "world/difficulty" in book.entries else "world/seasons", "body")


def screen_letter(s, book):
    bx, by, L, R, end = _entry(s, book, "notes/night", "hand")
    if end < R[3] - 30:                       # sign off with the seal only where the letter leaves room
        s.gui.alpha_composite(art("seal"), (R[2] - 18, end + 4))


def screen_recipe(s, book):
    eid = next(k for k, e in book.entries.items() if any(p.get("recipe") == "tconstruct:tables/pattern" for p in e["pages"]))
    entry = book.entries[eid]
    raw = next(p for p in entry["pages"] if p.get("recipe") == "tconstruct:tables/pattern")
    bx, by = _open(s, book)
    L, R = _boxes(bx, by)
    y = _header(s.gui, L, entry["name"])
    _draw_lines(s.gui, wrap_runs(layout.parse(entry["pages"][0]["text"]), "body", L[2] - L[0]), L[0], y, "body")
    # recipe card on the right page
    y = _header(s.gui, R, "Pattern")
    gx, gy = R[0] + 6, y + 2
    _panel(s.gui, gx - 4, gy - 4, gx + 58, gy + 58)
    d = ImageDraw.Draw(s.gui)
    rec = _recipe(None, raw["recipe"])
    cells = [None] * 9
    for r, row in enumerate(rec["pattern"]):
        for k, ch in enumerate(row):
            if ch != " ":
                cells[r * 3 + k] = _ingredient(rec["key"][ch])
    for i, it in enumerate(cells):
        cx, cy = gx + (i % 3) * 18, gy + (i // 3) * 18
        d.rectangle((cx, cy, cx + 17, cy + 17), fill=C["p2"])
        d.rectangle((cx + 1, cy + 1, cx + 17, cy + 17), fill=C["p1"])
        if it:
            s.icon(it, cx + 1, cy + 1)
    s.gui.alpha_composite(art("arrow_next"), (gx + 62, gy + 24))
    rx, ry = gx + 78, gy + 19
    _panel(s.gui, rx - 2, ry - 2, rx + 19, ry + 19)
    s.icon(rec["result"]["item"], rx + 1, ry + 1)
    _tooltip(s, gx + 8, gy + 62, [("Oak Planks", "i0"), ("R: recipes   U: uses", "i2")])
    _folio(s, L, 1); _folio(s, R, 2)
    _arrows(s, bx, by)


SCREENS = {"cover": screen_cover, "contents": screen_contents, "guide": screen_guide,
           "letter": screen_letter, "recipe": screen_recipe}


def render(screen, size=(1920, 1080), scale=4):
    book = layout.load_book(BOOK)
    s = Screen(size, scale)
    SCREENS[screen](s, book)
    return s.finish()


if __name__ == "__main__":
    out = Path(sys.argv[1] if len(sys.argv) > 1 else "dev/adventure_book/preview")
    out.mkdir(parents=True, exist_ok=True)
    for name in SCREENS:
        render(name).save(out / f"{name}.png")
    render("contents", (1366, 768), 3).save(out / "small_1366.png")
