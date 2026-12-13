"""Storage Ledger mock-ups (owner, 13 Dec: the ledger must be clean, well organised and never overwhelming).
Drawn at true GUI scale 4 on 1920x1080 from the Book of Creatures' own page art (recoloured to a brown ledger
cover), with the Minecraft font, so the look can be approved before the screen is built.

    python3 tools/storage_ledger/mockup.py out_dir
"""
import sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

REPO = Path(__file__).resolve().parents[2]
TEX = Image.open(REPO / "buddies-mod/res/assets/aof_buddies/textures/gui/book_of_creatures.png").convert("RGBA")
ASCII = Image.open("/tmp/mcfont/ascii.png").convert("RGBA")      # vanilla font sheet (study copy, not shipped)


def _glyph(ch):
    c = ord(ch)
    if c > 255: c = ord("?")
    g = ASCII.crop(((c % 16) * 8, (c // 16) * 8, (c % 16) * 8 + 8, (c // 16) * 8 + 8))
    if ch == " ": return g, 4
    w = 0
    for x in range(8):
        if any(g.getpixel((x, y))[3] for y in range(8)): w = x + 1
    return g, w + 1


def text_width(s): return sum(_glyph(ch)[1] for ch in s) - 1


def draw_text(im, x, y, s, col):
    for ch in s:
        g, w = _glyph(ch)
        if ch != " ":
            mask = g.split()[3]
            im.paste(Image.new("RGBA", g.size, col + (255,)), (int(x), int(y)), mask)
        x += w
S = 4                                    # GUI scale
W, H = 1920 // S, 1080 // S              # 480 x 270 GUI pixels
INK, SOFT, FAINT, RED, GREEN = (58, 40, 28), (120, 94, 70), (170, 146, 116), (150, 40, 34), (60, 110, 50)


def brown(im):
    """Recolour the green leather cover to a worn brown ledger leather (keep the pages)."""
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a and g > r and g > b:                       # the green cover pixels
                l = (r + g + b) / 3
                px[x, y] = (int(l * 1.45), int(l * 1.0), int(l * 0.68), a)
    return im


BOOK = brown(TEX.crop((0, 0, 256, 178)))
TAB = TEX.crop((256, 0, 280, 16))
RULE = TEX.crop((256, 18, 352, 23))
PANEL = TEX.crop((256, 40, 356, 100))


class Page:
    def __init__(self):
        self.im = Image.new("RGBA", (W, H), (30, 33, 30, 255))
        self.x0, self.y0 = (W - 256) // 2, (H - 178) // 2
        self.im.alpha_composite(BOOK, (self.x0, self.y0))
        self.d = ImageDraw.Draw(self.im)
        self.d.fontmode = "1"

    def text(self, x, y, s, col=INK, center=False, width=None):
        if center: x = x + (width - text_width(s)) // 2
        assert center or x + text_width(s) <= (124 if x < 128 else 246), "too wide for the page: " + s
        draw_text(self.im, self.x0 + x, self.y0 + y, s, col)

    def title(self, x, s, width=108):
        self.text(x, 10, s, INK, center=True, width=width)
        self.im.alpha_composite(RULE.crop((0, 0, min(96, width), 5)), (self.x0 + x + (width - min(96, width)) // 2, self.y0 + 21))

    def box(self, x, y, w, h, fill=(232, 214, 176), edge=(176, 146, 108)):
        self.d.rectangle((self.x0 + x, self.y0 + y, self.x0 + x + w - 1, self.y0 + y + h - 1), fill=fill, outline=edge)

    def button(self, x, y, s, w=None, active=False):
        w = w or text_width(s) + 8
        self.box(x, y, w, 12, fill=(214, 190, 146) if active else (236, 220, 186), edge=(150, 116, 80))
        self.text(x + 4, y + 2, s, RED if active else INK)
        return w

    def tab(self, i, glyph, active=False):
        x, y = self.x0 + 252, self.y0 + 16 + i * 20
        t = TAB.copy()
        if not active:
            t = Image.eval(t, lambda v: v)                   # same art; the active one sits further out
        self.im.alpha_composite(t, (x + (2 if active else 0), y))
        glyph(self.d, x + (2 if active else 0) + 7, y + 3)

    def arrows(self, page_l, page_r):
        pass                                   # one spread: nothing to turn to

    def save(self, path, caption=""):
        out = self.im.resize((W * S, H * S), Image.NEAREST)
        if caption:
            cap = Image.new("RGBA", (W, 12), (0, 0, 0, 0)); draw_text(cap, 0, 0, caption, (200, 196, 180))
            out.alpha_composite(cap.resize((W * 3, 36), Image.NEAREST), (40, 1020))
        out.convert("RGB").save(path)


# ------------------------------------------------------------ tiny hand-drawn glyphs (8x10) for the side tabs and rows
def chest_glyph(d, x, y, c=(140, 92, 44)):
    d.rectangle((x, y + 2, x + 9, y + 9), fill=c, outline=(70, 44, 22)); d.line((x, y + 5, x + 9, y + 5), fill=(70, 44, 22))
    d.rectangle((x + 4, y + 4, x + 5, y + 6), fill=(214, 190, 120))


def book_glyph(d, x, y):
    d.rectangle((x, y + 1, x + 8, y + 9), fill=(150, 40, 34), outline=(80, 20, 18)); d.line((x + 2, y + 1, x + 2, y + 9), fill=(80, 20, 18))
    d.line((x + 4, y + 4, x + 7, y + 4), fill=(230, 200, 160)); d.line((x + 4, y + 6, x + 7, y + 6), fill=(230, 200, 160))


def shape_glyph(d, x, y):
    c = (60, 150, 220)
    d.line((x, y + 2, x + 6, y + 2), fill=c); d.line((x + 6, y + 2, x + 6, y + 5), fill=c); d.line((x + 6, y + 5, x + 9, y + 5), fill=c)
    d.line((x + 9, y + 5, x + 9, y + 9), fill=c); d.line((x, y + 9, x + 9, y + 9), fill=c); d.line((x, y + 2, x, y + 9), fill=c)


def dot(d, x, y, c):
    d.rectangle((x, y, x + 3, y + 3), fill=c)


L, R = 14, 134                         # left and right page text columns (page width ~108)


def rooms_list(p, selected=0):
    p.title(L, "Storerooms")
    rows = [("Mine storage", "14 chests"), ("Kitchen", "6 chests"), ("Armory", "5 chests"), ("Not in a room", "3 chests")]
    y = 30
    for i, (name, sub) in enumerate(rows):
        if i == selected: p.box(L - 4, y - 3, 110, 21, fill=(236, 218, 178), edge=(196, 166, 120))
        chest_glyph(p.d, p.x0 + L, p.y0 + y + 1, (140, 92, 44) if i < 3 else (150, 140, 120))
        p.text(L + 14, y, name, RED if i == selected else INK)
        p.text(L + 14, y + 9, sub, SOFT)
        y += 22
    p.text(L, y + 2, "Networks", INK)
    p.text(L + 4, y + 12, "Adventure gear", SOFT)
    p.text(L + 4, y + 21, "Kitchen, Armory", FAINT)


def overview():
    p = Page()
    rooms_list(p)
    p.title(R, "Mine storage")
    p.text(R, 30, "For", SOFT);      p.text(R + 50, 30, "Building")
    p.text(R, 41, "Overflow", SOFT); p.text(R + 50, 41, "Chest 9")
    p.text(R, 52, "Network", SOFT);  p.text(R + 50, 52, "none")
    p.text(R, 66, "14 chests, 2 boxes", FAINT)
    y = 82
    x = R + p.button(R, y, "Rename") + 3; p.button(x, y, "Purpose")
    x = R + p.button(R, y + 15, "Overflow") + 3; p.button(x, y + 15, "Merge")
    p.button(R, y + 30, "Draw boxes here", active=True)
    p.text(R, 132, "New staff boxes", FAINT)
    p.text(R, 141, "join this room", FAINT)
    p.tab(0, chest_glyph); p.tab(1, book_glyph); p.tab(2, shape_glyph)
    return p


def chests():
    p = Page()
    rooms_list(p)
    p.title(R, "Chests")
    rows = [("Chest 1", "Stone, cobble", GREEN), ("Chest 2", "Logs, planks", SOFT), ("Copper chest", "Building blocks", SOFT),
            ("Chest 9", "Overflow", RED), ("Chest 10", "Empty, free", FAINT)]
    y = 29
    for i, (name, what, col) in enumerate(rows):
        if i == 2: p.box(R - 3, y - 2, 108, 20, fill=(236, 218, 178), edge=(196, 166, 120))
        chest_glyph(p.d, p.x0 + R, p.y0 + y + 1)
        p.text(R + 14, y, name, INK)
        p.text(R + 14, y + 9, what, col)
        y += 21
    x = R + p.button(R, 136, "Purpose") + 3; p.button(x, 136, "Unmark")
    p.tab(0, chest_glyph, active=True); p.tab(1, book_glyph); p.tab(2, shape_glyph)
    return p


def lessons():
    p = Page()
    rooms_list(p)
    p.title(R, "Lessons")
    rows = [("Iron bars", "to Copper chest"), ("Bamboo block", "to Chest 2"), ("Moss block", "to Chest 1")]
    y = 29
    for i, (item, dest) in enumerate(rows):
        p.text(R, y, item, INK)
        p.text(R, y + 9, dest, SOFT)
        x = R + p.button(R, y + 19, "Everywhere") + 3; p.button(x, y + 19, "Forget")
        y += 36
    p.text(R, 138, "Learned in this room", FAINT)
    p.tab(0, chest_glyph); p.tab(1, book_glyph, active=True); p.tab(2, shape_glyph)
    return p


def purpose():
    p = Page()
    rooms_list(p)
    p.title(R, "What is it for?")
    def radio(y, label, on=False):
        p.d.rectangle((p.x0 + R, p.y0 + y + 1, p.x0 + R + 5, p.y0 + y + 6), outline=(150, 116, 80), fill=(150, 40, 34) if on else (240, 226, 196))
        p.text(R + 9, y, label, RED if on else INK)
    p.text(R, 28, "A kind of thing", SOFT)
    radio(38, "Building blocks", True); radio(48, "Food"); radio(58, "Tools and weapons")
    p.text(R + 9, 68, "more...", FAINT)
    p.text(R, 82, "Things of one shape", SOFT)
    radio(92, "Logs"); radio(102, "Ingots")
    p.text(R, 116, "One item", SOFT)
    p.box(R, 125, 18, 18, fill=(214, 196, 160), edge=(140, 110, 76))
    p.text(R + 22, 130, "Drop it here", FAINT)
    p.button(R + 74, 146, "Done")
    p.tab(0, chest_glyph); p.tab(1, book_glyph); p.tab(2, shape_glyph)
    return p


def shape():
    p = Page()
    rooms_list(p)
    p.title(R, "Room shape")
    mx, my, c = R + 8, 30, (60, 150, 220)          # the boxes seen from above, as one outline
    pts = [(0, 0), (70, 0), (70, 9), (88, 9), (88, 19), (70, 19), (70, 28), (0, 28), (0, 0)]
    for (a, b), (c2, d2) in zip(pts, pts[1:]): p.d.line((p.x0 + mx + a, p.y0 + my + b, p.x0 + mx + c2, p.y0 + my + d2), fill=c)
    p.text(R + 26, my + 11, "Box 1", FAINT); p.text(R + 81, my + 10, "2", FAINT)
    p.text(R, 68, "Box 1  14 x 4 x 7", INK); p.button(R, 78, "Remove")
    p.text(R, 96, "Box 2  4 x 7 x 3", INK);  p.button(R, 106, "Remove")
    p.button(R, 126, "Draw boxes here", active=True)
    p.text(R, 141, "Seen from above", FAINT)
    p.tab(0, chest_glyph); p.tab(1, book_glyph); p.tab(2, shape_glyph, active=True)
    return p


if __name__ == "__main__":
    out = Path(sys.argv[1] if len(sys.argv) > 1 else "/tmp/ledger"); out.mkdir(parents=True, exist_ok=True)
    overview().save(out / "1_room.png", "Storage Ledger: your storerooms on the left, the chosen room on the right")
    chests().save(out / "2_chests.png", "Chests tab: every chest in the room and what it is for")
    lessons().save(out / "3_lessons.png", "Lessons tab: what Leafy learned in this room; make one apply everywhere, or forget it")
    shape().save(out / "4_shape.png", "Shape tab: the boxes that make up the room")
    purpose().save(out / "5_purpose.png", "Purpose: a kind of thing, things of one shape, or one item")
    print(out)
