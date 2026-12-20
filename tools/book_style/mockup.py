"""Mock-ups of the shared book style on the Adventure Book and the Mystical Bees Field Guide, drawn the same way as
the Book of Creatures previews (1 texel per GUI pixel, GUI scale 4 on 1920x1080) so the three can be compared.

The page machinery (Screen, readable "Aa" text, the font switch) is the Book of Creatures mock-up's own, imported
rather than copied, so all three books are drawn by one set of rules. Each book only brings a theme: its leather,
brass, ribbon and accent ink, its tab icons and its item icon.

Block renders on the multiblock pages use vanilla and Mystical Agriculture textures for the preview only; those
files stay outside the repo (TEX, default /tmp/tex). In game the page draws the real blocks.

    BOOK_ART=<repo> python3 tools/book_style/mockup.py <outdir> [screen ...]
"""
from __future__ import annotations

import os
import re
import sys
from contextlib import contextmanager
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[1]
sys.path.insert(0, str(REPO / "tools"))
sys.path.insert(0, str(HERE))
sys.path.insert(1, str(REPO / "tools/creature_book"))
from book_art import layout, mockup2 as M, pixel  # noqa: E402
import blocks as B  # noqa: E402
import item_icon  # noqa: E402
import tab_icons  # noqa: E402

CB = None  # the Book of Creatures mock-up module, loaded in _cb()
C = pixel.C
TEX = Path(os.environ.get("TEX", "/tmp/tex"))
MB = REPO / "mysticalbees-mod/res/assets/mysticalbees"
ADV = REPO / "overrides/patchouli_books/adventure_book"


def _cb():
    global CB
    if CB is None:
        import importlib.util
        spec = importlib.util.spec_from_file_location("creature_mockup", REPO / "tools/creature_book/mockup.py")
        CB = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(CB)
    return CB


# ---------------------------------------------------------------- themes
# A theme swaps the kit's named colours. Paper and ink stay shared, so every book reads like the same hand.
THEMES = {
    "adventure_book": {},                                   # the kit's own oxblood leather, brass and red ink
    "field_guide": {
        # slate leather, hue-shifted cool in the shadow and a little warmer in the worn highlight
        "l0": (18, 19, 24), "l1": (34, 37, 47), "l2": (49, 52, 66), "l3": (72, 78, 98),
        # honey gilt instead of brass
        "b0": (108, 69, 11), "b1": (183, 131, 29), "b2": (255, 215, 106),
        "r0": (90, 56, 10), "r1": (150, 100, 20), "r2": (204, 152, 44),
        "w0": (110, 64, 8), "w1": (176, 116, 22), "w2": (232, 172, 62),
        "i1": (28, 111, 168),                               # storm-blue ink where the Adventure Book uses red
    },
    "artificers_journal": {
        # Storage & Industry: workshop-brown leather (the journal icon's), worn warm in the highlight, brass fittings
        "l0": (30, 18, 10), "l1": (58, 34, 18), "l2": (84, 52, 28), "l3": (118, 78, 44),
        "b0": (96, 62, 22), "b1": (176, 128, 52), "b2": (236, 196, 110),
        "r0": (80, 50, 18), "r1": (140, 98, 36), "r2": (196, 150, 64),
        "w0": (96, 58, 16), "w1": (160, 108, 34), "w2": (220, 162, 70),
        "i1": (168, 84, 30),                                # ember-orange ink where the Adventure Book uses red
    },
}

@contextmanager
def theme(book):
    swap = THEMES[book]
    old = {k: C[k] for k in swap}
    for k, v in swap.items():
        C[k] = v + (255,)
    try:
        yield
    finally:
        C.update(old)


# ---------------------------------------------------------------- shared page parts
EYE = """
....00000....
..00.....00..
.0...111...0.
0...12221...0
.0...111...0.
..00.....00..
....00000....
"""


def eye_button(s, x, y, on=False, hover=False):
    """The hologram button. Raised paper like the Aa switch; pressed in and inked in the accent when showing."""
    w, h = 17, 11
    d = ImageDraw.Draw(s.gui)
    d.rectangle((x + 1, y, x + w - 2, y + h - 1), fill=C["p2" if on else "p1"])
    d.rectangle((x, y + 1, x + w - 1, y + h - 2), fill=C["p2" if on else "p1"])
    for px_ in range(x + 1, x + w - 1):
        d.point((px_, y), fill=C["p3"]); d.point((px_, y + h - 1), fill=C["p3"])
    for py_ in range(y + 1, y + h - 1):
        d.point((x, py_), fill=C["p3"]); d.point((x + w - 1, py_), fill=C["p3"])
    d.line([(x + 1, y + 1), (x + w - 2, y + 1)], fill=C["p3" if on else "p0"])
    eye = pixel._sprite(EYE, {"0": "i1" if on else "i0", "1": "i1", "2": "i0"})
    s.gui.alpha_composite(eye, (x + 2, y + 2 + (1 if on else 0)))
    if hover:
        s.after.append(lambda: M._tooltip(s, x + w + 3, y - 1, [("Show in the world", "i0"), ("Click again to hide", "i2")]))
    return w


def small_arrow(s, x, y, right):
    d = ImageDraw.Draw(s.gui)
    for i in range(3):
        xx = x + (i if right else 2 - i)
        d.line([(xx, y + i), (xx, y + 4 - i)], fill=C["i0"])


def layer_stepper(s, box, y, label):
    """'< Layer 2 of 3 >' under the picture: steps through the build one layer at a time."""
    w = round(CB.measure(s, label))
    cx = (box[0] + box[2]) // 2
    small_arrow(s, cx - w // 2 - 8, y + 1, False)
    CB.text(s, cx - w // 2, y, label, "i2")
    small_arrow(s, cx + w // 2 + 5, y + 1, True)


TICK = """
......0
.....0.
0...0..
.0.0...
..0....
"""


def checklist(s, box, y, rows):
    """'You'll need': the item, its name, and have/need from your inventory. Missing counts in the accent ink."""
    for icon, name, need, have in rows:
        s.model(icon, box[0], y - 4, 16, 16)
        CB.text(s, box[0] + 19, y, name)
        cnt = f"{min(have, need)}/{need}"
        cw = round(CB.measure(s, cnt))
        if have >= need:
            s.gui.alpha_composite(pixel._sprite(TICK, {"0": "i0"}), (box[2] - 8, y + 1))
            CB.text(s, box[2] - 11 - cw, y, cnt, "i2")
        else:
            CB.text(s, box[2] - 11 - cw, y, cnt, "i1")
        y += 18
    return y


def block_icon(model, size=64, fill=False):
    return B.render([(0, 0, 0, model)], (size, size), scale=None if fill else size * 0.42)


def arrows(s, bx, by):
    """Page-turn arrows, drawn at render time so they take the book's accent ink."""
    s.gui.alpha_composite(pixel.arrow(False), (bx + 16, by + 145))
    s.gui.alpha_composite(pixel.arrow(True), (bx + 229, by + 145))


def flat_icon(tex, tint=None):
    im = Image.open(tex).convert("RGBA")
    if im.height > im.width:                                  # animated strip: first frame
        im = im.crop((0, 0, im.width, im.width))
    if tint:
        px = im.load()
        for yy in range(im.height):
            for xx in range(im.width):
                r, g, b, a = px[xx, yy]
                px[xx, yy] = (r * tint[0] // 255, g * tint[1] // 255, b * tint[2] // 255, a)
    return im.resize((64, 64), Image.NEAREST)


def tab_rows(n):
    """Tops of n tabs down one edge, 20 apart and centred between y 10 and 174 of the book (BookScreen.tabY)."""
    step = min(20, (164 - 18) // (n - 1)) if n > 1 else 0
    first = 10 + (164 - (18 + (n - 1) * step)) // 2
    return [first + i * step for i in range(n)]


def open_book(s, book, active=None, hover=None, hover_button=False):
    """The open spread with this book's hand-drawn tabs: the Adventure Book splits them evenly between the edges
    with a gap; the others put nine down the right edge and the rest down the left."""
    cb = _cb()
    bx, by = M.book_origin(s)
    tab = M.art("tab")
    slips = []
    items = list(tab_icons.icons(book).items())
    if book == "adventure_book":
        half = (len(items) + 1) // 2
        place = [(True, y) for y in tab_rows(half)] + [(False, y) for y in tab_rows(len(items) - half)]
    else:
        place = [(i < 9, 18 + (i if i < 9 else i - 9) * 18) for i in range(len(items))]
    for (key, icon), (right, y) in zip(items, place):
        y += by
        out = 16 + (5 if key in (active, hover) else 0)
        if right:
            x = bx + pixel.BOOK_W - 1 + out - tab.width
            s.gui.alpha_composite(tab, (x, y))
            s.gui.alpha_composite(icon, (x + tab.width - 9 - icon.width // 2, y + 9 - icon.height // 2))
        else:
            x = bx + 1 - out
            s.gui.alpha_composite(tab.transpose(Image.FLIP_LEFT_RIGHT), (x, y))
            s.gui.alpha_composite(icon, (x + 9 - (icon.width + 1) // 2, y + 9 - icon.height // 2))
        if key == hover:
            slips.append((x, y, right))
    s.gui.alpha_composite(pixel.book(), (bx, by))
    cb.font_button(s, bx, by, hover_button)
    for x, y, right in slips:
        name = CATS[book][hover]
        w = M.measure_px(name, "body") + 8
        tx = x + tab.width + 2 if right else x - w - 2
        s.after.append(lambda tx=tx, y=y, name=name: M._tooltip(s, tx, y + 3, [(name, "i0")]))
    return bx, by


def plain(t):
    """Patchouli markup to plain paragraphs (styles are dropped in the mock-up; the real screen keeps them)."""
    t = t.replace("$(br2)", "\n\n").replace("$(br)", "\n").replace("$(li)", "\n- ")
    t = re.sub(r"\$\([^()]*\)", "", t)
    return [p.strip() for p in t.split("\n") if p.strip()]


def flow(s, boxes, y, paras, role="body"):
    """Lays paragraphs down the left page, then the right."""
    i = 0
    box = boxes[0]
    for p in paras:
        for ln in CB.wrap(s, p, role, box[2] - box[0]):
            if y + M.LINE[role] > box[3] - 10:
                i += 1
                if i >= len(boxes):
                    return box, y
                box = boxes[i]
                y = box[1]
            CB.text(s, box[0], y, ln, "i0", role)
            y += M.LINE[role]
        y += 4
    return box, y


# ---------------------------------------------------------------- book data
ADV_BOOK = layout.load_book(ADV)
import json as _json  # noqa: E402
ADV_BOOK_JSON = _json.load(open(ADV / "book.json"))
CATS = {"adventure_book": {c["id"]: c["name"] for c in ADV_BOOK.categories}, "field_guide": {}, "artificers_journal": {}}
for f in sorted((MB / "patchouli_books/field_guide/en_us/categories").glob("*.json")):
    import json
    d = json.load(open(f))
    CATS["field_guide"][f.stem] = (d.get("sortnum", 0), d["name"])
CATS["field_guide"] = {k: v[1] for k, v in sorted(CATS["field_guide"].items(), key=lambda kv: kv[1][0])}


def entry_pages(path):
    import json
    return json.load(open(path))["pages"]


# ---------------------------------------------------------------- screens
def screen_contents(s, book, hover):
    bx, by = open_book(s, book, hover=hover)
    L, R = M._boxes(bx, by)
    y0 = M._header(s.gui, L, "Contents")
    cats = list(CATS[book].items())
    icons = tab_icons.icons(book)
    if book == "adventure_book":
        # like BookScreen: 15 px rows (theme contents_row), flowed down the left page and on to the right, then
        # the book's landing text
        row, bottom = 15, lambda box: box[1] + (pixel.TEXT_LEFT[3] - 6 - pixel.TEXT_LEFT[1])
        boxes, b, y = [L, R], 0, y0
        for key, name in cats:
            lines = CB.wrap(s, name, "body", L[2] - L[0] - 16)
            h = row + M.LINE["body"] * (len(lines) - 1)
            if y + h > bottom(boxes[b]):
                if b == 1:
                    break                                       # the rest would go on the next spread
                b, y = 1, R[1]
            box = boxes[b]
            ic = icons[key]
            s.gui.alpha_composite(ic, (box[0] + 7 - ic.width // 2, y + 3 - ic.height // 2))
            for i, ln in enumerate(lines):
                CB.text(s, box[0] + 16, y + i * M.LINE["body"], ln)
            y += h
        y += 4
        for p in plain(ADV_BOOK_JSON["landing_text"]) if y < bottom(boxes[b]) else ():
            y, _ = CB.para(s, boxes[b], y, p, "i0", "body", bottom(boxes[b]))
            y += 4
    split = 8 if len(cats) > 13 else 7 if len(cats) > 9 else len(cats)
    for box, part, y in (() if book == "adventure_book" else ((L, cats[:split], y0), (R, cats[split:], R[1] + 2))):
        for key, name in part:
            ic = icons[key]
            s.gui.alpha_composite(ic, (box[0] + 7 - ic.width // 2, y + 3 - ic.height // 2))
            lines = CB.wrap(s, name, "body", box[2] - box[0] - 16)   # a long title wraps, never runs into the gutter
            for i, ln in enumerate(lines):
                CB.text(s, box[0] + 16, y + i * M.LINE["body"], ln)
            y += 13 + M.LINE["body"] * (len(lines) - 1)
    if book == "field_guide":
        y = M._header(s.gui, R, "Welcome")
        for pg in entry_pages(MB / "patchouli_books/field_guide/en_us/entries/start/welcome.json"):
            for p in plain(pg.get("text", "")):
                if len(CB.wrap(s, p, "hand", R[2] - R[0])) * M.LINE["hand"] + y > R[3] - 12:
                    break
                y, _ = CB.para(s, R, y, p, "i0", "hand")
                y += 4
            else:
                continue
            break
    M._folio(s, L, 1); M._folio(s, R, 2)
    arrows(s, bx, by)


def screen_letter(s, book):
    bx, by = open_book(s, book, active="notes")
    L, R = M._boxes(bx, by)
    pages = entry_pages(ADV / "en_us/entries/notes/night.json")
    y = M._header(s.gui, L, "What's Left")
    paras = [p for pg in pages for p in plain(pg["text"])]
    flow(s, [L, R], y, paras, "hand")
    M._folio(s, L, 1); M._folio(s, R, 2)
    arrows(s, bx, by)


def wither_models():
    ss = Image.open(TEX / "soul_sand.png")
    w = Image.open(TEX / "wither_skeleton.png")
    k = 16 / 64
    f = {"up": (8, 0, 16, 8), "down": (16, 0, 24, 8), "east": (0, 8, 8, 16), "south": (8, 8, 16, 16),
         "west": (16, 8, 24, 16), "north": (24, 8, 32, 16)}
    skull = [{"from": [4, 0, 4], "to": [12, 8, 12],
              "faces": {d: {"tex": w, "uv": [a * k, b * k, c * k, dd * k]} for d, (a, b, c, dd) in f.items()}}]
    return B.cube(ss), skull


def screen_hologram_adv(s, book):
    """A vanilla multiblock in the Adventure Book: how to summon the Wither, with the eye, layers and a checklist."""
    bx, by = open_book(s, book, active="bosses")
    L, R = M._boxes(bx, by)
    y = M._header(s.gui, L, "Summoning the Wither")
    sand, skull = wither_models()
    full = [(1, 0, 0, sand)] + [(x, 1, 0, sand) for x in range(3)] + [(x, 2, 0, skull) for x in range(3)]
    # stepping to layer 2 of 3: layers above are drawn faint, as an outline of what's still to come
    shown = [p if p[1] <= 1 else p[:4] + (((200, 190, 170), 0.35),) for p in full]
    ph = 100
    M._panel(s.gui, L[0], y - 2, L[2] - 2, y + ph)
    img = B.render(shown, ((L[2] - L[0] - 4) * 4, (ph - 4) * 4), yaw=215, pitch=28)
    s.model(img, L[0] + 1, y, L[2] - L[0] - 4, ph - 4)
    eye_button(s, L[2] - 2 - 19, y + 1)
    layer_stepper(s, L, y + ph + 4, "Layer 2 of 3")
    y = M._header(s.gui, R, "You'll need")
    y = checklist(s, R, y + 2, [(block_icon(sand), "Soul Sand", 4, 4),
                                (block_icon(skull, fill=True), "Wither Skull", 3, 1)])
    M._folio(s, L, 7); M._folio(s, R, 8)
    arrows(s, bx, by)


def cross_models():
    st = Image.open(MB / "textures/block/cross_stake.png")
    stake = {p: B.turn(B.from_json(MB / f"models/block/cross_stake_{p}.json", {"all": st}), 180)
             for p in ("bottom", "middle", "top")}
    fl = B.cube(Image.open(TEX / "farmland_moist.png"), Image.open(TEX / "dirt.png"))
    for e in fl:
        e["to"][1] = 15
    cd = B.cube(Image.open(TEX / "coarse_dirt.png"))
    crop = B.cross([Image.open(TEX / "mystical_resource_crop_7.png"), Image.open(TEX / "flower_ingot.png")],
                   [None, (226, 218, 212)])
    return stake, fl, cd, crop


def cross_setup():
    stake, fl, cd, crop = cross_models()
    P = []
    for x in range(5):
        for z in range(5):
            if x == 2 and z == 2:
                P.append((x, 0, z, cd))
                continue
            P.append((x, 0, z, fl))
            P.append((x, 1 - 1 / 16, z, crop))
    for i, p in enumerate(("bottom", "middle", "top")):
        P.append((2, 1 + i, 2, stake[p]))
    return P


def screen_hologram_bees(s, book):
    bx, by = open_book(s, book, active="cross")
    L, R = M._boxes(bx, by)
    y = M._header(s.gui, L, "Example Setup")
    ph = 70
    M._panel(s.gui, L[0], y - 2, L[2] - 2, y + ph)
    img = B.render(cross_setup(), ((L[2] - L[0] - 4) * 4, (ph - 4) * 4), yaw=215, pitch=28)
    s.model(img, L[0] + 1, y, L[2] - L[0] - 4, ph - 4)
    eye_button(s, L[2] - 2 - 19, y + 1, on=True)                # pressed: the setup is showing in the world
    y += ph + 3
    layer_stepper(s, L, y, "All layers")
    y += 12
    CB.para(s, L, y, "A stake in the middle of an Iron crop patch.", max_y=L[3] - 10)
    stake, fl, cd, crop = cross_models()
    y = M._header(s.gui, R, "You'll need")
    y = checklist(s, R, y + 2, [(flat_icon(MB / "textures/item/cross_stake.png"), "Cross Stake", 1, 1),
                                (flat_icon(TEX / "mystical_seeds.png", (214, 206, 200)), "Iron Seeds", 24, 16),
                                (block_icon(fl), "Farmland", 24, 24),
                                (block_icon(cd), "Coarse Dirt", 1, 0)])
    M._folio(s, L, 3); M._folio(s, R, 4)
    arrows(s, bx, by)


def screen_spotlight_bees(s, book):
    bx, by = open_book(s, book, active="stormforged")
    L, R = M._boxes(bx, by)
    pages = entry_pages(MB / "patchouli_books/field_guide/en_us/entries/stormforged/armor.json")
    y = M._header(s.gui, L, "Stormforged Armor")
    M._panel(s.gui, L[0] + 26, y - 2, L[2] - 28, y + 40)
    s.model(flat_icon(MB / "textures/item/stormforged_chestplate.png").resize((128, 128), Image.NEAREST),
            L[0] + (L[2] - L[0]) // 2 - 17, y + 2, 32, 32)
    y += 44
    CB.para(s, L, y, plain(pages[0]["text"])[0], max_y=L[3] - 10)
    y = R[1]
    for pg in pages[1:]:
        ps = plain(pg["text"])
        need = 10 + sum(len(CB.wrap(s, p, "body", R[2] - R[0])) * M.LINE["body"] + 3 for p in ps)
        if y + need > R[3] - 12:                              # a section that won't fit waits for the next spread
            break
        CB.text(s, R[0], y, pg["title"], "i1")
        y += 10
        for p in ps:
            y, _ = CB.para(s, R, y, p)
            y += 3
    M._folio(s, L, 9); M._folio(s, R, 10)
    arrows(s, bx, by)


def screen_items(s, book):
    """All three books in a hotbar and an inventory row, at GUI scale."""
    books = ["adventure_book", "book_of_creatures", "field_guide"]
    d = ImageDraw.Draw(s.gui)
    x0, y0 = s.gw // 2 - 91, s.gh // 2 - 30
    d.rectangle((x0 - 1, y0 - 1, x0 + 182, y0 + 22), fill=(20, 20, 20, 230))
    for i in range(9):
        sx = x0 + 1 + i * 20
        d.rectangle((sx, y0 + 1, sx + 19, y0 + 20), outline=(110, 110, 110, 255), fill=(60, 60, 60, 200))
    for j, b in enumerate(books):
        s.gui.alpha_composite(item_icon.render(b), (x0 + 3 + (1 + j) * 20, y0 + 3))
    d.rectangle((x0 + 20, y0, x0 + 20 + 21, y0 + 21), outline=(240, 240, 240, 255))
    iy = y0 + 40
    d.rectangle((x0 - 4, iy - 4, x0 + 166, iy + 21), fill=(198, 198, 198, 255), outline=(85, 85, 85, 255))
    for i in range(9):
        sx = x0 + i * 18
        d.rectangle((sx, iy, sx + 17, iy + 17), fill=(139, 139, 139, 255))
        d.line([(sx, iy), (sx + 16, iy)], fill=(55, 55, 55, 255)); d.line([(sx, iy), (sx, iy + 16)], fill=(55, 55, 55, 255))
        d.line([(sx + 17, iy + 1), (sx + 17, iy + 17)], fill=(255, 255, 255, 255))
        d.line([(sx + 1, iy + 17), (sx + 17, iy + 17)], fill=(255, 255, 255, 255))
    for j, b in enumerate(books):
        s.gui.alpha_composite(item_icon.render(b), (x0 + 1 + (3 + j) * 18, iy + 1))
    M._tooltip(s, x0 + 5 * 18 + 14, iy - 26, [("Mystical Bees Field Guide", "i0"), ("Bees, crops and the storm", "i2")])


def hologram_world(size=(1920, 1080)):
    """What the eye does: the setup hangs in the world as a ghost. Placed blocks go solid, a wrong one shows red,
    and a line over the hotbar counts what's left. A mock-up, drawn over the dimmed preview backdrop."""
    stake, fl, cd, crop = cross_models()
    dirt = B.cube(Image.open(TEX / "dirt.png"))
    full = cross_setup()
    placed = set()
    for x in range(5):
        for z in range(5):
            if z >= 3 or (z == 2 and x < 2):
                placed.add((x, 0, z))
                if z >= 3:
                    placed.add((x, round(1 - 1 / 16, 3), z))
    placed.add((2, 1, 2))
    P = []
    for p in full:
        key = (p[0], round(p[1], 3), p[2])
        if key in placed:
            P.append(p[:4])
        elif key == (4, 0, 2):
            P.append((4, 0, 2, dirt, ((235, 70, 60), 0.55)))     # dirt where farmland belongs: red
        else:
            P.append(p[:4] + (((120, 220, 255), 0.42),))
    bg = M._world(size)
    img = B.render(P, (1100, 900), yaw=215, pitch=30)
    bg.alpha_composite(img, ((size[0] - 1100) // 2, 70))
    gui = Image.new("RGBA", (size[0] // 4, size[1] // 4), (0, 0, 0, 0))
    msg = "Cross Stake setup: 33 of 51 placed, 1 wrong block"
    w = M.measure_px(msg, "body")
    M._draw_text(gui, (gui.width - w) // 2 + 1, gui.height - 47, msg, "body", (40, 40, 40, 255))
    M._draw_text(gui, (gui.width - w) // 2, gui.height - 48, msg, "body", (255, 255, 255, 255))
    bg.alpha_composite(gui.resize(size, Image.NEAREST))
    return bg.convert("RGB")


# No cover screens: right-clicking a book opens straight to its first page (owner, Dec 12). The book face is the
# default; "_pixel" screens show the Minecraft font the Aa button switches to.
SCREENS = {
    "adventure_contents": ("adventure_book", lambda s, b: screen_contents(s, b, "dragons")),
    "adventure_letter": ("adventure_book", screen_letter),
    "adventure_hologram": ("adventure_book", screen_hologram_adv),
    "bees_contents": ("field_guide", lambda s, b: screen_contents(s, b, "stormforged")),
    "bees_hologram": ("field_guide", screen_hologram_bees),
    "bees_spotlight": ("field_guide", screen_spotlight_bees),
    "bees_spotlight_pixel": ("field_guide", screen_spotlight_bees),
    "books_in_hand": ("field_guide", screen_items),
}


def render(name, size=(1920, 1080)):
    if name == "hologram_in_world":
        return hologram_world(size)
    cb = _cb()
    book, fn = SCREENS[name]
    with theme(book):
        s = cb.Screen(size, 4, readable=not name.endswith("_pixel"))
        fn(s, book)
        s.overlay()
        return s.finish()


if __name__ == "__main__":
    out = Path(sys.argv[1] if len(sys.argv) > 1 else REPO / "dev/book_style/preview")
    out.mkdir(parents=True, exist_ok=True)
    _cb()
    globals()["CB"] = CB
    for n in sys.argv[2:] or list(SCREENS) + ["hologram_in_world"]:
        render(n).save(out / f"{n}.png")
        print(out / f"{n}.png")
