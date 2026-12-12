"""Book of Creatures mock-ups, drawn in the Adventure Book's pixel style at true GUI scale (1 texel per GUI pixel,
GUI scale 4 on a 1920x1080 screen), so the look can be approved before the screen is built.

It reuses the Adventure Book's art kit from the book-phase1 branch (tools/book_art). Point BOOK_ART at that branch's
checkout; the page text comes from the real FieldGuideWriter (tools/creature_check.sh --sample) and the creatures
are drawn from their real models (geo_render.py).

    BOOK_ART=/path/to/book-phase1 python3 tools/creature_book/mockup.py dev/creature_book/preview
"""
from __future__ import annotations

import json
import os
import subprocess
import sys
from contextlib import contextmanager
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[1]
sys.path.insert(0, str(Path(os.environ.get("BOOK_ART", "/home/claude/bookwt")) / "tools"))
sys.path.insert(0, str(HERE))
from book_art import handfont, mockup2 as M, pixel  # noqa: E402
import geo_render  # noqa: E402

C = pixel.C
ASSETS = REPO / "buddies-mod/res/assets/aof_buddies"
SCALE = 4

# Field-guide green leather, so the two books are told apart at a glance in the hotbar and on the desk.
# Hue-shifted like the red one: cool, deep shadow to a warmer, yellower worn highlight.
GREEN = {"l0": (20, 32, 24), "l1": (36, 56, 38), "l2": (56, 82, 50), "l3": (88, 112, 64)}


@contextmanager
def leather(colours):
    old = {k: C[k] for k in colours}
    for k, v in colours.items():
        C[k] = v + (255,)
    try:
        yield
    finally:
        C.update(old)


# A paw print pressed in gilt, drawn by hand (0 dark brass, 1 brass, 2 lit brass; light from the top left).
PAW = """
.......000...000.......
......02110.02110......
......01110.01110......
......01110.01110......
.......000...000.......
..000.............000..
.02110...........02110.
.01110...........01110.
..000.............000..
........0000000........
......00211111100......
.....0211111111110.....
....021111111111110....
....011111111111110....
....011111111111110....
.....0111111111110.....
......00111111100......
........0000000........
"""


def paw():
    return pixel._sprite(PAW, {"0": "b0", "1": "b1", "2": "b2"})


def book_art():
    with leather(GREEN):
        return pixel.book()


def cover_art():
    with leather(GREEN):
        img = pixel.cover_closed()
        d = ImageDraw.Draw(img)
        fx0, fx1 = 17, 128 - 7
        cx, cy = (fx0 + fx1) // 2, 104
        d.ellipse((cx - 17, cy - 17, cx + 17, cy + 17), fill=C["l2"])       # clear the crown, keep the tooled ring
        img.alpha_composite(paw(), (cx - 11, cy - 9))
    return img


# ---------------------------------------------------------------- data
def sample():
    out = subprocess.run([str(REPO / "tools/creature_check.sh"), "--sample"], capture_output=True, text=True, check=True).stdout
    return json.loads(out[out.index("{"):])


def creature(name, tex=None, yaw=28, pitch=-12, size=(360, 360), anim="idle"):
    geo = ASSETS / f"geo/{name}.geo.json"
    an = ASSETS / f"animations/{name}.animation.json"
    an_name = None
    if an.exists():
        names = list(json.load(open(an))["animations"])
        an_name = next((n for n in names if n.endswith(anim)), next((n for n in names if "idle" in n), None))
    return geo_render.render(geo, ASSETS / f"textures/entity/{tex or name}.png", size=size, yaw=yaw, pitch=pitch,
                             anim=an if an_name else None, anim_name=an_name)


def ink_sketch(img, gui_w, gui_h):
    """A creature only glimpsed: its shape in quick ink, no colour. Drawn at GUI resolution, as the book is."""
    a = img.split()[3].resize((gui_w, gui_h), Image.BILINEAR)
    solid = a.point(lambda v: 255 if v > 110 else 0)
    edge = solid.filter(ImageFilter.FIND_EDGES)
    out = Image.new("RGBA", (gui_w, gui_h), (0, 0, 0, 0))
    po, ps, pe = out.load(), solid.load(), edge.load()
    for y in range(gui_h):
        for x in range(gui_w):
            if pe[x, y]:
                po[x, y] = C["i0"]
            elif ps[x, y] and (x - y) % 4 == 0:                        # hatched, not filled: a sketch from memory
                po[x, y] = C["i2"]
    return out


# ---------------------------------------------------------------- drawing helpers
class Screen(M.Screen):
    def __init__(self, size=(1920, 1080), scale=SCALE):
        super().__init__(size, scale)
        self.models = []          # (image, gx, gy, gui_w, gui_h): drawn at screen resolution like the live entity

    def model(self, img, gx, gy, gw, gh):
        self.models.append((img, gx, gy, gw, gh))

    def finish(self):
        bg = M._world(self.size)
        bg.alpha_composite(self.gui.resize((self.gw * self.k, self.gh * self.k), Image.NEAREST))
        for img, gx, gy, gw, gh in self.models:
            bg.alpha_composite(img.resize((gw * self.k, gh * self.k), Image.NEAREST), (gx * self.k, gy * self.k))
        return bg.convert("RGB")


def text(s, x, y, t, col="i0", role="body"):
    return M._draw_text(s.gui, x, y, t, role, C[col] if isinstance(col, str) else col)


def para(s, box, y, t, col="i0", role="body", max_y=None):
    lines = M.wrap_px(t, role, box[2] - box[0])
    for ln in lines:
        if max_y is not None and y + M.LINE[role] > max_y:
            return y, False
        text(s, box[0], y, ln, col, role)
        y += M.LINE[role]
    return y, True


def fact(s, box, y, label, value, col="i0"):
    """'Label: value', the label in red ink, wrapped under itself."""
    lw = M.measure_px(label + ": ", "body")
    text(s, box[0], y, label + ":", "i1")
    lines = M.wrap_px(value, "body", box[2] - box[0] - lw)
    for i, ln in enumerate(lines):
        text(s, box[0] + lw, y + i * 9, ln, col)
    return y + 9 * len(lines)


def stamp(s, x, y, word, col="i1"):
    """A small inked stamp in a box, like a naturalist's tick-mark ('Befriended', 'Glimpsed')."""
    w = M.measure_px(word, "body") + 6
    d = ImageDraw.Draw(s.gui)
    d.rectangle((x, y, x + w, y + 10), outline=C[col])
    d.point((x, y), fill=(0, 0, 0, 0)); d.point((x + w, y + 10), fill=(0, 0, 0, 0))
    text(s, x + 3, y + 2, word, col)
    return w


def open_book(s, tabs, active):
    bx, by = M.book_origin(s)
    tab = M.art("tab")
    for i, (key, icon) in enumerate(tabs):
        y = by + 18 + i * 16
        out = 16 + (5 if key == active else 0)
        x = bx + pixel.BOOK_W - 1 + out - tab.width
        s.gui.alpha_composite(tab, (x, y))
        s.model(icon, x + tab.width - 16, y + 1, 14, 14)
    s.gui.alpha_composite(book_art(), (bx, by))
    return bx, by


def head_icon(name, tex=None, yaw=20):
    """The creature's head and shoulders, for tabs and the index (cropped from the full model)."""
    im = creature(name, tex, yaw=yaw, size=(300, 300))
    bb = im.getbbox()
    w = bb[2] - bb[0]
    top = bb[1]
    crop = im.crop((bb[0] + w * 0.1, top, bb[2] - w * 0.1, top + (bb[2] - bb[0]) * 0.8))
    side = max(crop.size)
    sq = Image.new("RGBA", (side, side), (0, 0, 0, 0))
    sq.alpha_composite(crop, ((side - crop.width) // 2, (side - crop.height) // 2))
    return sq


# ---------------------------------------------------------------- screens
def tabs():
    return [("creatures", head_icon("leafy_traveler")), ("companions", head_icon("leafy_traveler", "leafy_traveler_copper", yaw=-20)),
            ("bosses", head_icon("gate_knight"))]


def screen_cover(s, data):
    c = cover_art()
    x, y = (s.gw - c.width) // 2, (s.gh - c.height) // 2 - 4
    s.gui.alpha_composite(c, (x, y))
    cx0, cx1 = x + 17, x + c.width - 11
    for t, yy in (("BOOK OF", y + 30), ("CREATURES", y + 44)):
        w = M.measure_px(t, "head")
        tx = cx0 + (cx1 - cx0 - w) // 2
        M._draw_text(s.gui, tx + 1, yy + 1, t, "head", C["l0"])
        M._draw_text(s.gui, tx, yy, t, "head", C["b2"])
    sub = "Field notes"
    tx = cx0 + (cx1 - cx0 - handfont.measure(sub)) // 2
    handfont.draw(s.gui, tx, y + 136, sub, C["b1"])
    hint = "Click to open"
    text(s, (s.gw - M.measure_px(hint, "body")) // 2, y + c.height + 6, hint, (220, 210, 190, 255))


def screen_index(s, data):
    bx, by = open_book(s, tabs(), "creatures")
    L, R = M._boxes(bx, by)
    y = M._header(s.gui, L, "Creatures")
    rows = [("Leafy Traveler", "leafy_traveler", None, "Befriended", "i1"),
            ("Cave Dweller", "cave_dweller", None, "Glimpsed", "i2"),
            ("Bunny Courier", "bunny_courier", None, "Studied", "i0"),
            (None, None, None, None, None), (None, None, None, None, None), (None, None, None, None, None)]
    for name, model, tex, state, col in rows:
        if name:
            if state == "Glimpsed":
                s.gui.alpha_composite(ink_sketch(creature(model, yaw=35, size=(300, 300)).crop(creature(model, yaw=35, size=(300, 300)).getbbox()), 14, 10), (L[0], y - 1))
            else:
                s.model(head_icon(model, tex), L[0], y - 3, 14, 14)
            text(s, L[0] + 17, y - 1, name)
            text(s, L[0] + 17, y + 7, state, col)
        else:
            d = ImageDraw.Draw(s.gui)
            for k in range(14):                                        # an empty frame: not met yet
                if k % 2 == 0:
                    d.point((L[0] + k, y - 3), fill=C["p3"]); d.point((L[0] + k, y + 10), fill=C["p3"])
                    d.point((L[0], y - 3 + k), fill=C["p3"]); d.point((L[0] + 13, y - 3 + k), fill=C["p3"])
            text(s, L[0] + 17, y + 3, "Not yet met", "p3")
        y += 20
    # right page: how the book fills in
    y = M._header(s.gui, R, "Field notes")
    y, _ = para(s, R, y, "Every creature you meet gets a page. Watch one a while and the page fills in; befriend one "
                         "and it tells you what it likes.", "i0", "hand")
    y += 6
    text(s, R[0], y, "Met 3 of 18", "i2")
    d = ImageDraw.Draw(s.gui)
    d.rectangle((R[0], y + 10, R[2] - 4, y + 13), outline=C["p3"])
    d.rectangle((R[0] + 1, y + 11, R[0] + 1 + (R[2] - 6 - R[0]) * 3 // 18, y + 12), fill=C["i1"])
    M._folio(s, L, 1); M._folio(s, R, 2)
    M._arrows(s, bx, by)


def screen_species(s, data):
    page = data["leafy"]
    bx, by = open_book(s, tabs(), "creatures")
    L, R = M._boxes(bx, by)
    y = M._header(s.gui, L, page["title"])
    # the live creature on a torn card, the stamp pinned to its corner
    M._panel(s.gui, L[0], y - 2, L[2] - 2, y + 58)
    s.model(creature("leafy_traveler", yaw=30, size=(420, 420)), L[0] + 8, y - 2, 60, 60)
    stamp(s, L[2] - 2 - 3 - (M.measure_px("Befriended", "body") + 6), y + 1, "Befriended")
    y += 62
    facts = dict((k, v) for k, v in page["facts"])
    for k in ("Danger", "Active", "Found in"):
        if k in facts:
            y = fact(s, L, y, k, facts[k])
    # right page: the rest of the facts, then the notes
    yy = R[1]
    for k in ("Diet", "Lives"):
        if k in facts:
            yy = fact(s, R, yy, k, facts[k])
    yy += 4
    for t in page["paragraphs"][:3]:
        yy, ok = para(s, R, yy, t, max_y=R[3] - 2)
        yy += 4
        if not ok:
            break
    M._folio(s, L, 1); M._folio(s, R, 2)
    M._arrows(s, bx, by)


def scale_row(s, box, y, tr, show_value=True):
    """One temperament scale: the words at each end, the species' usual range shaded, this one's mark in red."""
    text(s, box[0], y, tr["low"], "i2")
    hw = M.measure_px(tr["high"], "body")
    text(s, box[2] - hw, y, tr["high"], "i2")
    d = ImageDraw.Draw(s.gui)
    x0, x1, by = box[0], box[2] - 1, y + 9
    for x in range(x0, x1 + 1):
        d.point((x, by + 2), fill=C["p3"])
    r0 = x0 + round(tr["min"] * (x1 - x0)); r1 = x0 + round(tr["max"] * (x1 - x0))
    d.rectangle((r0, by + 1, r1, by + 3), fill=C["p2"])
    if show_value:
        v = x0 + round(tr["value"] * (x1 - x0))
        d.rectangle((v - 1, by, v + 1, by + 4), fill=C["i1"])
    return y + 16


def screen_companion(s, data):
    page = data["fern"]
    bx, by = open_book(s, tabs(), "companions")
    L, R = M._boxes(bx, by)
    y = M._header(s.gui, L, page["title"])
    text(s, L[0] + (L[2] - L[0] - M.measure_px("Your Leafy Traveler", "body")) // 2, y, "Your Leafy Traveler", "i2")
    y += 11
    M._panel(s.gui, L[0], y - 2, L[2] - 2, y + 56)
    s.model(creature("leafy_traveler", "leafy_traveler_copper", yaw=-24, size=(420, 420)), L[0] + 24, y - 2, 56, 56)
    y += 59
    for k, v in page["facts"]:
        y = fact(s, L, y, k, v)
    # right page: temperament against its kind
    y = M._header(s.gui, R, "Temperament")
    traits = sorted(data["fern_traits"], key=lambda t: -abs(t["value"] - (t["min"] + t["max"]) / 2) / max(0.05, (t["max"] - t["min"]) / 2))
    for tr in traits[:4]:
        y = scale_row(s, R, y, tr)
    y += 2
    for t in page["paragraphs"]:
        y, ok = para(s, R, y, t, max_y=R[3] - 10)
        y += 3
    M._folio(s, L, 7); M._folio(s, R, 8)
    M._arrows(s, bx, by)


def screen_glimpsed(s, data):
    page = data["dweller"]
    bx, by = open_book(s, tabs(), "creatures")
    L, R = M._boxes(bx, by)
    y = M._header(s.gui, L, page["title"])
    sketch = ink_sketch(creature("cave_dweller", yaw=35, size=(420, 420)), 92, 64)
    s.gui.alpha_composite(sketch, (L[0] + 4, y))
    stamp(s, L[2] - 2 - 4 - (M.measure_px("Glimpsed", "body") + 6), y + 56, "Glimpsed", "i2")
    y += 70
    facts = dict((k, v) for k, v in page["facts"])
    y = fact(s, L, y, "Danger", facts.get("Danger", "?"))
    for k in ("Active", "Found in", "Diet"):
        y = fact(s, L, y, k, "?", "p3")
    yy = R[1]
    for t in page["paragraphs"]:
        yy, _ = para(s, R, yy, t, "i0" if not t.startswith("Watch") else "i2", max_y=R[3] - 12)
        yy += 4
    M._folio(s, L, 3); M._folio(s, R, 4)
    M._arrows(s, bx, by)


SCREENS = {"cover": screen_cover, "index": screen_index, "species": screen_species, "companion": screen_companion,
           "glimpsed": screen_glimpsed}


def render(name, data, size=(1920, 1080), scale=SCALE):
    s = Screen(size, scale)
    SCREENS[name](s, data)
    return s.finish()


if __name__ == "__main__":
    out = Path(sys.argv[1] if len(sys.argv) > 1 else REPO / "dev/creature_book/preview")
    out.mkdir(parents=True, exist_ok=True)
    data = sample()
    for n in sys.argv[2:] or SCREENS:
        render(n, data).save(out / f"{n}.png")
        print(out / f"{n}.png")
