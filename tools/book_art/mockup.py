"""Full-screen mock-ups of the new Adventure Book, at true Minecraft GUI scale, from the book's real text.

Run:  python3 -m tools.book_art.mockup dev/adventure_book/preview
"""
from __future__ import annotations

import glob
import io
import json
import re
import subprocess
import sys
import zipfile
from functools import lru_cache
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

from . import fontkit, layout, textures

REPO = Path(__file__).resolve().parents[2]
BOOK = REPO / "overrides/patchouli_books/adventure_book"
TEX = REPO / "dev/adventure_book/textures"
JARS = ["/home/claude/gk_tc/moj/mc-moj.jar"] + sorted(glob.glob("/mnt/user-data/uploads/Adventures of Fairytale (1)/mods/*.jar"))
D = 2  # texture density (texels per GUI px)

COVER_GUI = (316, 204)
TAB_OUT = 22          # GUI px a ribbon shows beyond the cover
TAB_STEP = 18
RIBBONS = [(132, 30, 38), (40, 70, 120), (54, 96, 52), (150, 104, 30), (92, 46, 110), (30, 104, 108), (150, 66, 34), (70, 70, 78),
           (118, 40, 80), (60, 88, 140), (110, 120, 40), (140, 50, 50), (50, 60, 100), (96, 70, 40), (36, 110, 80), (120, 100, 130)]
INK = textures.PALETTE["ink"]
RED = textures.PALETTE["ink_red"]


# ---------- assets ----------
@lru_cache(maxsize=None)
def _tex(name):
    return Image.open(TEX / f"{name}.png").convert("RGBA")


@lru_cache(maxsize=1)
def _jar_index():
    idx = {}
    for j in JARS:
        try:
            z = zipfile.ZipFile(j)
        except Exception:
            continue
        for n in z.namelist():
            m = re.match(r"assets/([^/]+)/textures/(item|block)/(.+)\.png$", n)
            if m:
                idx.setdefault((m.group(1), m.group(3).split("/")[-1], m.group(2)), (j, n))
    return idx


@lru_cache(maxsize=None)
def icon(item_id: str) -> Image.Image:
    """16x16 item icon from the mod jars (flat item texture, else the block's texture)."""
    ns, name = item_id.split(":", 1)
    idx = _jar_index()
    for kind in ("item", "block"):
        for cand in (name, name + "_front", name + "_side", name + "_top", name.replace("_block", "")):
            hit = idx.get((ns, cand, kind))
            if hit:
                im = Image.open(io.BytesIO(zipfile.ZipFile(hit[0]).read(hit[1]))).convert("RGBA")
                return im.crop((0, 0, im.width, im.width)).resize((16, 16), Image.NEAREST)
    return _placeholder()


def _placeholder():
    """Vanilla textures aren't available offline: a small inked lozenge marks where the game draws the real icon."""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.polygon([(8, 2), (14, 8), (8, 14), (2, 8)], outline=INK + (170,), fill=(160, 120, 80, 70))
    d.point((8, 8), fill=RED + (220,))
    return im


@lru_cache(maxsize=1)
def _background(size):
    frame = Path("/tmp/trl/shots/s08.mp4")
    if frame.exists():
        raw = subprocess.run(["ffmpeg", "-nostdin", "-loglevel", "error", "-ss", "1.5", "-i", str(frame), "-frames:v", "1",
                              "-f", "image2pipe", "-vcodec", "png", "-"], capture_output=True).stdout
        bg = Image.open(io.BytesIO(raw)).convert("RGB")
    else:
        bg = Image.new("RGB", (1920, 1080), (60, 70, 60))
    bg = bg.resize(size, Image.LANCZOS).filter(ImageFilter.GaussianBlur(size[0] / 240))
    # Minecraft dims the world behind a screen; add a soft vignette on top
    dim = Image.new("RGB", size, (16, 12, 10))
    bg = Image.blend(bg, dim, 0.55)
    vig = Image.new("L", size, 0)
    ImageDraw.Draw(vig).ellipse((-size[0] * 0.15, -size[1] * 0.2, size[0] * 1.15, size[1] * 1.2), fill=255)
    vig = vig.filter(ImageFilter.GaussianBlur(size[0] / 10))
    return Image.composite(bg, Image.new("RGB", size, (6, 4, 4)), vig).convert("RGBA")


# ---------- geometry ----------
def book_bounds(size, gui_scale):
    """Screen-pixel box of the open book including its ribbons."""
    gw, gh = size[0] // gui_scale, size[1] // gui_scale
    cx, cy = (gw - COVER_GUI[0]) // 2, (gh - COVER_GUI[1]) // 2
    return ((cx - TAB_OUT - 6) * gui_scale, cy * gui_scale, (cx + COVER_GUI[0] + TAB_OUT + 6) * gui_scale, (cy + COVER_GUI[1]) * gui_scale)


class Canvas:
    """Draws in GUI coordinates onto a 2x-density canvas, scaled to the real screen at the end."""

    def __init__(self, size, gui_scale):
        self.size, self.s = size, gui_scale
        self.gw, self.gh = size[0] // gui_scale, size[1] // gui_scale
        self.im = _background((self.gw * D, self.gh * D)).copy()
        self.d = ImageDraw.Draw(self.im)
        self.ops = []   # text and rules are drawn after scaling, sharp at screen resolution like the game's TTF fonts

    def paste(self, img, gx, gy):
        self.im.alpha_composite(img, (int(gx * D), int(gy * D)))

    def text(self, gx, gy, s, role="body", fill=INK, gui_px=10, bold=False, shadow=None):
        self.ops.append(("text", gx, gy, s, role, fill, gui_px, bold, shadow))
        return fontkit.measure(s, role, gui_px)

    def rule(self, gx0, gy, gx1, fill):
        self.ops.append(("rule", gx0, gy, gx1, fill))

    def finish(self):
        k = self.s
        out = self.im.resize((self.gw * k, self.gh * k), Image.NEAREST).convert("RGBA")
        d = ImageDraw.Draw(out)
        for op in self.ops:
            if op[0] == "rule":
                _, x0, y, x1, fill = op
                d.line([(x0 * k, y * k), (x1 * k, y * k)], fill=fill, width=max(1, k // 2))
                continue
            _, gx, gy, s, role, fill, gui_px, bold, shadow = op
            f = fontkit.load_px(role, gui_px * k)
            x, y = gx * k, gy * k - (k if role == "hand" else 0)
            if shadow:
                d.text((x + k / 2, y + k / 2), s, font=f, fill=shadow)
            d.text((x, y), s, font=f, fill=fill)
            if bold:
                d.text((x + max(1, k // 3), y), s, font=f, fill=fill)
        canvas = Image.new("RGB", self.size, (0, 0, 0))
        canvas.paste(out.convert("RGB"), (0, 0))
        return canvas


def _shadow(c, gx, gy, gw, gh, r=8, alpha=150):
    sh = Image.new("RGBA", c.im.size, (0, 0, 0, 0))
    ImageDraw.Draw(sh).rounded_rectangle((gx * D, gy * D, (gx + gw) * D, (gy + gh) * D), r * D // 2, fill=(0, 0, 0, alpha))
    c.im.alpha_composite(sh.filter(ImageFilter.GaussianBlur(r * D)))


# ---------- book parts ----------
def _tinted_ribbon(color, flip=False):
    r = _tex("ribbon")
    import numpy as np
    a = np.asarray(r, np.float32)
    base = np.array((140, 32, 40), np.float32)
    a[..., :3] = np.clip(a[..., :3] / base * np.array(color, np.float32), 0, 255)
    img = Image.fromarray(a.astype("uint8"), "RGBA")
    return img.transpose(Image.FLIP_LEFT_RIGHT) if flip else img


def _ribbons(c, bx, by, cats, hover=None):
    """Ribbon tabs tucked under the cover: first 9 on the right edge, the rest on the left."""
    labels = []
    for i, cat in enumerate(cats):
        right = i < 9
        row = i if right else i - 9
        y = by + 14 + row * TAB_STEP
        out = TAB_OUT + (8 if cat["id"] == hover else 0)
        rib = _tex("tab") if right else _tex("tab").transpose(Image.FLIP_LEFT_RIGHT)
        x = bx + COVER_GUI[0] - 32 + out if right else bx + 32 - out - 32
        sh = Image.new("RGBA", rib.size, (0, 0, 0, 0))
        sh.paste((0, 0, 0, 110), mask=rib.split()[3])
        c.paste(sh.filter(ImageFilter.GaussianBlur(2)), x + 1, y + 1.5)
        c.paste(rib, x, y)
        ic = icon(cat["icon"])
        c.paste(ic, x + (32 - 8 - 8 if right else 8), y + 4)
        if cat["id"] == hover:
            labels.append((x + (32 if right else 0), y, cat["name"], right))
    return labels


def _slip(c, gx, gy, text, right=True):
    """A small parchment slip with the hovered section's name."""
    w = fontkit.measure(text, "body") + 10
    x = gx + 2 if right else gx - w - 2
    _shadow(c, x, gy + 1, w, 15, r=3, alpha=120)
    c.d.rounded_rectangle((x * D, (gy + 1) * D, (x + w) * D, (gy + 16) * D), 4, fill=(240, 226, 192, 255), outline=(120, 84, 48, 255), width=2)
    c.text(x + 5, gy + 3, text)


def _open_book(c, cats, hover=None):
    bx, by = (c.gw - COVER_GUI[0]) // 2, (c.gh - COVER_GUI[1]) // 2
    _shadow(c, bx + 2, by + 6, COVER_GUI[0], COVER_GUI[1], r=10, alpha=170)
    labels = _ribbons(c, bx, by, cats, hover)
    c.paste(_tex("cover"), bx, by)
    c.paste(_tex("spread"), bx + 12, by + 12)
    for lx, ly, name, right in labels:
        _slip(c, lx, ly, name, right)
    return bx + 12, by + 12  # spread origin


def _page_box(sx, sy, side):
    return (sx + 14 + (146 if side else 0), sy + 15)


def _draw_lines(c, lines, x, y, role="body", width=layout.TEXT_W):
    for i, line in enumerate(lines):
        cx = x
        for run in line:
            col = RED if run.link else INK
            for st in run.style:
                if st.startswith("#"):
                    col = tuple(int(st[k:k + 2], 16) for k in (1, 3, 5))
            r = "italic" if "italic" in run.style and role == "body" else role
            w = c.text(cx, y + i * 10, run.text.replace(layout.HYPHEN, "-"), role=r, fill=col, bold="bold" in run.style)
            if run.link and not run.text.isspace():
                c.rule(cx, y + i * 10 + 9.5, cx + w, RED + (150,))
            cx += w


def _folio(c, sx, sy, n, side):
    t = f"{n}"
    x = sx + (146 if side else 0) + 73 - fontkit.measure(t, "italic") / 2
    c.text(x, sy + 166, t, role="italic", fill=(110, 80, 52))


def _arrows(c, sx, sy):
    c.paste(_tex("arrow_prev"), sx + 10, sy + 164)
    c.paste(_tex("arrow_next"), sx + 292 - 28, sy + 164)


def _title(c, px, y, s, role="title", size=11):
    """Centred title with a divider, both centred on the page text box starting at px. Long titles shrink to fit."""
    while size > 7 and fontkit.measure(s, role, size) > 116:
        size -= 1
    c.text(px + (118 - fontkit.measure(s, role, size)) / 2, y, s, role=role, fill=(74, 36, 24), gui_px=size)
    c.paste(_tex("divider"), px + (118 - 90) / 2, y + 13)


# ---------- screens ----------
def screen_cover(c, book):
    w, h = 170, 210
    bx, by = (c.gw - w) // 2, (c.gh - h) // 2 - 6
    _shadow(c, bx + 3, by + 6, w + 3, h, r=10, alpha=180)
    block = Image.new("RGBA", ((w - 10) * D, (h - 8) * D), (0, 0, 0, 0))
    bd = ImageDraw.Draw(block)
    bd.rectangle((0, 0, block.width - 1, block.height - 1), fill=(222, 204, 164, 255))
    for yy in range(0, block.height, 3):
        bd.line([(block.width - 8, yy), (block.width - 1, yy)], fill=(196, 172, 128, 255))
    for xx in range(0, block.width, 3):
        bd.line([(xx, block.height - 6), (xx, block.height - 1)], fill=(196, 172, 128, 255))
    c.paste(block, bx + 13, by + 5)
    c.paste(_tex("cover_closed"), bx, by)
    gold, gold_d = textures.PALETTE["brass_light"], (70, 44, 16)
    for line, yy, size in (("Adventure", by + 30, 15), ("Book", by + 50, 15)):
        tw = fontkit.measure(line, "title", size)
        x = bx + 15 + (w - 15 - tw) / 2
        c.text(x, yy, line, role="title", gui_px=size, fill=gold, shadow=gold_d)
    sub = "Adventures of Fairytale"
    tw = fontkit.measure(sub, "italic", 8)
    c.text(bx + 15 + (w - 15 - tw) / 2, by + h - 30, sub, role="italic", gui_px=8, fill=textures.PALETTE["gold"], shadow=gold_d)
    hint = "Click to open"
    c.text((c.gw - fontkit.measure(hint, "italic", 9)) / 2, by + h + 10, hint, role="italic", gui_px=9, fill=(235, 225, 205), shadow=(0, 0, 0))


def screen_contents(c, book):
    cats = book.categories
    sx, sy = _open_book(c, cats, hover="dragons")
    for side, part, heading in ((0, cats[:8], "Contents"), (1, cats[8:], "")):
        x, y = _page_box(sx, sy, side)
        if heading:
            _title(c, x, y, heading)
        yy = y + (24 if heading else 4)
        for cat in part:
            c.paste(icon(cat["icon"]), x + 2, yy)
            c.text(x + 14, yy - 1, cat["name"], fill=INK)
            yy += 13
    # "continue reading" card on the right page
    x, y = _page_box(sx, sy, 1)
    yy = y + 4 + 8 * 13 + 6
    c.paste(_tex("divider"), x + 14, yy)
    c.text(x, yy + 12, "Continue reading", role="italic", fill=(110, 80, 52))
    c.text(x, yy + 23, "What's Left", role="hand", fill=RED)
    c.paste(_tex("seal"), x + 100, yy + 14)
    _folio(c, sx, sy, "i", 0); _folio(c, sx, sy, "ii", 1)


def _entry_spread(c, book, eid, role, dropcap=False, seal=False):
    entry = book.entries[eid]
    cats = book.categories
    cat_id = eid.split("/")[0]
    sx, sy = _open_book(c, cats, hover=None)
    pages = layout.paginate(entry, role=role)
    for side in (0, 1):
        if side >= len(pages):
            break
        pg = pages[side]
        x, y = _page_box(sx, sy, side)
        if side == 0:
            name = entry["name"]
            if role == "hand":
                c.text(x, y - 2, name, role="hand", gui_px=13, fill=RED)
                c.paste(_tex("divider"), x + 14, y + 13)
            else:
                _title(c, x, y, name)
            y += 20
        if side == 0 and dropcap:
            runs = layout.parse(entry["pages"][0]["text"])
            first = runs[0].text[0]
            runs[0] = layout.Run(runs[0].text[1:], runs[0].style, runs[0].link)
            head = layout.wrap(runs, layout.TEXT_W - 24, role)[:2]
            rest_text = entry["pages"][0]["text"][1:]
            c.paste(_tex("dropcap"), x, y)
            c.text(x + 4, y + 1, first, role="title", gui_px=17, fill=RED)
            _draw_lines(c, head, x + 25, y, role)
            # the rest of the page continues full width
            flat = "".join(r.text for ln in head for r in ln)
            tail = layout.wrap(layout.parse(_after(rest_text, flat)), layout.TEXT_W, role)
            _draw_lines(c, tail[:pg.capacity - 2], x, y + 22, role)
        else:
            _draw_lines(c, pg.lines, x, y, role)
        _folio(c, sx, sy, side + 1, side)
    if seal:
        c.paste(_tex("seal"), sx + 292 - 40, sy + 132)
    _arrows(c, sx, sy)
    return sx, sy, pages


def _after(raw, shown):
    """Raw text that follows the words already shown (markup-aware enough for a mock-up)."""
    words = shown.split()
    plain = re.sub(r"\$\([^)]*\)", lambda m: "\x00" * len(m.group(0)), raw)
    i = 0
    for w in words:
        i = plain.find(w, i) + len(w)
    return raw[i:].lstrip()


def screen_guide(c, book):
    def fill(eid):
        pg = layout.paginate(book.entries[eid])
        return sum(len(p.lines) for p in pg[:2]) if len(pg) >= 2 and pg[0].kind == pg[1].kind == "text" else 0
    best = max((e for e in book.entries if e.split("/")[0] in ("world", "villages", "travel")), key=fill)
    _entry_spread(c, book, best, "body", dropcap=True)


def screen_letter(c, book):
    _entry_spread(c, book, "notes/night", "hand", seal=True)


def _recipe(jar_glob, rid):
    ns, path = rid.split(":", 1)
    for j in JARS:
        try:
            z = zipfile.ZipFile(j)
            return json.loads(z.read(f"data/{ns}/recipes/{path}.json"))
        except Exception:
            continue
    return None


def _ingredient(ing):
    if isinstance(ing, list):
        ing = ing[0]
    if "item" in ing:
        return ing["item"]
    tag = ing.get("tag", "")
    return {"minecraft:planks": "minecraft:oak_planks", "forge:rods/wooden": "minecraft:stick", "minecraft:logs": "minecraft:oak_log"}.get(tag, "minecraft:oak_planks")


def _grid(c, x, y, recipe, hover_slot=None):
    cells = [None] * 9
    if recipe and recipe.get("type", "").endswith("crafting_shaped"):
        for r, row in enumerate(recipe["pattern"]):
            for k, ch in enumerate(row):
                if ch != " ":
                    cells[r * 3 + k] = _ingredient(recipe["key"][ch])
    elif recipe:
        for k, ing in enumerate(recipe.get("ingredients", [])[:9]):
            cells[k] = _ingredient(ing)
    frame = (120, 84, 48, 255)
    c.d.rounded_rectangle(((x - 3) * D, (y - 3) * D, (x + 57) * D, (y + 57) * D), 6, outline=frame, width=2, fill=(226, 206, 166, 255))
    hovered = None
    for i, it in enumerate(cells):
        gx, gy = x + (i % 3) * 18, y + (i // 3) * 18
        c.d.rectangle((gx * D, gy * D, (gx + 17) * D - 1, (gy + 17) * D - 1), fill=(212, 190, 148, 255), outline=(150, 112, 70, 255), width=2)
        if it:
            c.im.alpha_composite(icon(it).resize((32, 32), Image.NEAREST), (int(gx * D) + 1, int(gy * D) + 1))
            if i == hover_slot:
                hovered = (gx, gy, it)
    # arrow and result
    c.paste(_tex("arrow_next"), x + 60, y + 18)
    rx, ry = x + 82, y + 15
    c.d.rounded_rectangle(((rx - 3) * D, (ry - 3) * D, (rx + 23) * D, (ry + 23) * D), 6, fill=(232, 212, 170, 255), outline=textures.PALETTE["gold"] + (255,), width=3)
    if recipe:
        out = recipe["result"]["item"] if isinstance(recipe["result"], dict) else recipe["result"]
        c.im.alpha_composite(icon(out).resize((32, 32), Image.NEAREST), (int((rx + 1) * D) + 1, int((ry + 1) * D) + 1))
    return hovered


def _tooltip(c, gx, gy, lines):
    """Vanilla-style tooltip: the game draws these, so the mock-up matches it."""
    w = max(fontkit.measure(t, "body") for t, _ in lines) + 8
    h = len(lines) * 10 + 4
    x, y = gx - 4, gy + 60
    c.d.rectangle((x * D, y * D, (x + w) * D, (y + h) * D), fill=(16, 0, 16, 240))
    c.d.rectangle((x * D + 2, y * D + 2, (x + w) * D - 2, (y + h) * D - 2), outline=(80, 0, 255, 120), width=2)
    for i, (t, col) in enumerate(lines):
        c.text(x + 4, y + 2 + i * 10, t, fill=col)


def screen_recipe(c, book):
    eid = next(k for k, e in book.entries.items() if any(p.get("recipe") == "tconstruct:tables/pattern" for p in e["pages"]))
    entry = book.entries[eid]
    idx = next(i for i, p in enumerate(entry["pages"]) if p.get("recipe") == "tconstruct:tables/pattern")
    sx, sy = _open_book(c, book.categories)
    pages = layout.paginate(entry)
    # left page: the text page before the recipe
    lx, ly = _page_box(sx, sy, 0)
    _title(c, lx, ly, entry["name"])
    _draw_lines(c, pages[0].lines, lx, ly + 20)
    _folio(c, sx, sy, 1, 0)
    # right page: the recipe
    raw = entry["pages"][idx]
    x, y = _page_box(sx, sy, 1)
    rec = _recipe(None, raw["recipe"])
    name = raw.get("title") or "Pattern"
    _title(c, x, y, name)
    hov = _grid(c, x + 6, y + 22, rec, hover_slot=0)
    text = layout.wrap(layout.parse(raw.get("text", "")), layout.TEXT_W)
    _draw_lines(c, text[:5], x, y + 88)
    _folio(c, sx, sy, 2, 1)
    _arrows(c, sx, sy)
    if hov:
        gx, gy, it = hov
        _tooltip(c, gx + 8, gy + 4, [(it.split(":")[1].replace("_", " ").title(), (255, 255, 255)),
                                    ("Press R for recipes, U for uses", (150, 150, 150))])


SCREENS = {"cover": screen_cover, "contents": screen_contents, "guide": screen_guide, "letter": screen_letter, "recipe": screen_recipe}


def render(screen: str, size=(1920, 1080), gui_scale=2) -> Image.Image:
    book = layout.load_book(BOOK)
    c = Canvas(size, gui_scale)
    SCREENS[screen](c, book)
    return c.finish()


if __name__ == "__main__":
    out = Path(sys.argv[1] if len(sys.argv) > 1 else "dev/adventure_book/preview")
    out.mkdir(parents=True, exist_ok=True)
    for s in SCREENS:
        render(s, (1920, 1080), 4).save(out / f"{s}.png")
    render("contents", (1366, 768), 3).save(out / "small_1366.png")
