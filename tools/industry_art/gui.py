"""Mock-ups of the Hearth Smelter and Mechanical Press screens with the Upgrades panel (176x166 + a 30-wide panel)."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import machines
P = machines.P
TEX = Path(__file__).resolve().parents[2] / "industry-mod/res/assets/aof_industry/textures"
FONT = ImageFont.truetype(str(Path(__file__).resolve().parent / "fonts/Tiny5.ttf"), 8)
C = lambda k: P[k] + (255,)

def panel(d, x0, y0, x1, y1):
    d.rectangle((x0, y0, x1, y1), fill=C("3"))
    d.line([(x0, y0), (x1, y0)], fill=C("4")); d.line([(x0, y0), (x0, y1)], fill=C("4"))
    d.line([(x1, y0), (x1, y1)], fill=C("2")); d.line([(x0, y1), (x1, y1)], fill=C("2"))
    d.rectangle((x0 - 1, y0 - 1, x1 + 1, y1 + 1), outline=C("1"))
    for cx, cy in ((x0 + 2, y0 + 2), (x1 - 2, y0 + 2), (x0 + 2, y1 - 2), (x1 - 2, y1 - 2)):  # rivets
        d.point((cx, cy), fill=C("4")); d.point((cx + 1, cy + 1), fill=C("2"))

def slot(d, x, y, big=False):
    s = 26 if big else 18
    d.rectangle((x, y, x + s - 1, y + s - 1), fill=C("2"))
    d.line([(x, y), (x + s - 2, y)], fill=C("1")); d.line([(x, y), (x, y + s - 2)], fill=C("1"))
    d.line([(x + s - 1, y + 1), (x + s - 1, y + s - 1)], fill=C("4")); d.line([(x + 1, y + s - 1), (x + s - 1, y + s - 1)], fill=C("4"))

def item(im, name, x, y, count=None):
    p = TEX / "item" / f"{name}.png"
    if not p.exists(): p = TEX / "block" / f"{name}.png"
    im.alpha_composite(Image.open(p).convert("RGBA"), (x + 1, y + 1))
    if count:
        d = ImageDraw.Draw(im); t = str(count)
        d.text((x + 17 - d.textlength(t, font=FONT), y + 10), t, font=FONT, fill=(255, 255, 255, 255))

def text(d, x, y, s, col=(46, 40, 34, 255)):
    d.fontmode = "1"; d.text((x, y - 2), s, font=FONT, fill=col)

def heat(d, x, y, frac):
    """Heat gauge: a brass-rimmed column filling with ember colour."""
    d.rectangle((x, y, x + 9, y + 34), fill=C("1"))
    d.rectangle((x + 1, y + 1, x + 8, y + 33), fill=C("k"))
    h = int(32 * frac)
    for i in range(h):
        yy = y + 33 - i
        col = C("f") if i < h * 0.4 else (C("F") if i < h * 0.8 else C("G"))
        d.line([(x + 2, yy), (x + 7, yy)], fill=col)
    d.rectangle((x - 1, y - 1, x + 10, y + 35), outline=C("b"))

def arrow(d, x, y, frac):
    for i in range(22):
        col = C("G") if i < 22 * frac else C("2")
        h = 3 if i < 15 else 3 + (i - 14)
        d.line([(x + i, y + 7 - min(h, 7 - (i - 15) * 1 if i > 14 else 3)), (x + i, y + 7 + min(h, 7 - (i - 15) * 1 if i > 14 else 3))], fill=col)

def inventory(im, d, x0, y0):
    text(d, x0 + 8, y0 + 73, "Inventory")
    for r in range(3):
        for c in range(9): slot(d, x0 + 7 + c * 18, y0 + 83 + r * 18)
    for c in range(9): slot(d, x0 + 7 + c * 18, y0 + 141)

def upgrades(im, d, x, y, contents):
    """The Upgrades panel opened on the right: four slots, each holding one kind (stackable to its limit)."""
    panel(d, x, y, x + 30, y + 92)
    text(d, x + 4, y + 4, "Upgr.")
    for i, it in enumerate(contents):
        slot(d, x + 6, y + 14 + i * 19)
        if it: item(im, it[0], x + 6, y + 14 + i * 19, it[1])

def tab(d, x, y, active):
    d.rectangle((x, y, x + 22, y + 22), fill=C("3") if active else C("2"), outline=C("1"))
    d.rectangle((x + 6, y + 6, x + 16, y + 16), outline=C("B")); d.point((x + 11, y + 11), fill=C("Y"))

def smelter(lanes=1, title="Hearth Smelter", ups=(None, None, None, None)):
    im = Image.new("RGBA", (176 + 40, 170), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    panel(d, 0, 0, 175, 165)
    text(d, 8, 6, title)
    heat(d, 20, 20, 0.7)
    d.text((14, 58), "Heat", font=FONT, fill=(46, 40, 34, 255))
    for i in range(lanes):
        y = 14 + i * 19 if lanes > 1 else 33
        slot(d, 44, y); item(im, "raw_moonsilver", 44, y, 12)
        arrow(d, 70, y + 2, 0.55)
        slot(d, 100, y); item(im, "moonsilver_ingot", 100, y, 7)
    slot(d, 140, 54); item(im, "ember_charge", 140, 54, 3)
    text(d, 138, 46, "Fuel")
    inventory(im, d, 0, 0)
    upgrades(im, d, 180, 4, ups)
    return im

def press():
    im = Image.new("RGBA", (176 + 40, 170), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    panel(d, 0, 0, 175, 165)
    text(d, 8, 6, "Mechanical Press")
    heat(d, 20, 20, 0.4)
    for i, entry in enumerate((("raw_emberstone", 8), None, None)):
        slot(d, 44, 14 + i * 19)
        if entry: item(im, entry[0], 44, 14 + i * 19, entry[1])
    slot(d, 70, 54); item(im, "crushing_die", 70, 54); text(d, 68, 46, "Die")
    arrow(d, 94, 22, 0.35)
    slot(d, 122, 18, big=True); item(im, "ember_dust", 126, 22, 5)
    slot(d, 140, 54); item(im, "ember_charge", 140, 54, 1)
    text(d, 112, 58, "Fuel")
    inventory(im, d, 0, 0)
    upgrades(im, d, 180, 4, (("speed_upgrade", 2), ("efficiency_upgrade", 1), None, None))
    return im

if __name__ == "__main__":
    shots = [smelter(1), smelter(3, ups=(("parallel_upgrade", 2), ("speed_upgrade", 4), ("output_upgrade", 1), None)), press()]
    w = sum(s.width for s in shots) + 40
    sheet = Image.new("RGBA", (w, 180), (40, 40, 44, 255))
    x = 10
    for s in shots: sheet.alpha_composite(s, (x, 5)); x += s.width + 10
    sheet.resize((sheet.width * 3, sheet.height * 3), Image.NEAREST).save("/tmp/industry_gui.png")
