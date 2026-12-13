"""Storage Ledger mock-ups, the simple one-page version (owner, 13 Dec: "keep this simple and organized").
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

CHESTS = [("Copper chest", "Logs", GREEN), ("Chest 2", "Mostly food", SOFT), ("Chest 3", "Tools, weapons", GREEN),
          ("Chest 4", "Mostly plants", SOFT), ("Chest 5", "Empty", FAINT)]


def chest_list(p, selected=None):
    p.title(L, "Your chests")
    y = 29
    for i, (name, what, col) in enumerate(CHESTS):
        if i == selected: p.box(L - 4, y - 3, 110, 21, fill=(236, 218, 178), edge=(196, 166, 120))
        chest_glyph(p.d, p.x0 + L, p.y0 + y + 1)
        p.text(L + 14, y, name, RED if i == selected else INK)
        p.text(L + 14, y + 9, what, col)
        y += 22
    p.text(L, 142, "Page 1 of 3", FAINT)
    p.text(L + 88, 142, ">", RED)


def overview():
    p = Page()
    chest_list(p)
    p.title(R, "What Leafy learned")
    rows = [("Iron bars", "Chest 3"), ("Bamboo", "Chest 4"), ("Moss block", "Copper chest"), ("Bread", "Chest 2")]
    y = 29
    for item, dest in rows:
        p.text(R, y, item, INK)
        p.button(R + 74, y - 2, "Forget")
        p.text(R, y + 11, "in " + dest, SOFT)
        y += 25
    p.text(R, 132, "Pick a chest on the", FAINT)
    p.text(R, 141, "left to change it", FAINT)
    return p


def chest():
    p = Page()
    chest_list(p, selected=0)
    p.title(R, "Copper chest")
    p.text(R, 30, "For", SOFT); p.text(R + 26, 30, "Logs", GREEN)
    x = R + p.button(R, 44, "What it's for") + 3
    p.button(R, 60, "Rename"); p.button(R + 50, 60, "Unmark")
    p.text(R, 82, "Leafy learned", SOFT)
    p.text(R, 93, "Moss block", INK); p.button(R + 74, 91, "Forget")
    return p


def purpose():
    p = Page()
    chest_list(p, selected=0)
    p.title(R, "What is it for?")
    opts = ["Building blocks", "Logs", "Planks", "Stone", "Ores", "Food", "Plants and farming", "Tools and weapons", "Armor", "Potions"]
    y = 29
    for i, o in enumerate(opts[:8]):
        on = o == "Logs"
        p.d.rectangle((p.x0 + R, p.y0 + y + 1, p.x0 + R + 5, p.y0 + y + 6), outline=(150, 116, 80), fill=(150, 40, 34) if on else (240, 226, 196))
        p.text(R + 9, y, o, RED if on else INK)
        y += 10
    p.text(R + 9, y, "more...", FAINT)
    p.box(R, 122, 18, 18, fill=(214, 196, 160), edge=(140, 110, 76))
    p.text(R + 22, 124, "The item in", INK); p.text(R + 22, 133, "your hand", INK)
    x = R + p.button(R, 145, "Nothing") + 3
    p.button(R + 74, 145, "Done")
    return p


if __name__ == "__main__":
    out = Path(sys.argv[1] if len(sys.argv) > 1 else "/tmp/ledger2"); out.mkdir(parents=True, exist_ok=True)
    overview().save(out / "1_ledger.png", "Storage Ledger: your marked chests on the left, what Leafy learned on the right")
    chest().save(out / "2_chest.png", "Pick a chest: what it's for, rename or unmark it, and what Leafy learned about it")
    purpose().save(out / "3_purpose.png", "What is it for? One list, or the item in your hand, or nothing")
    print(out)
