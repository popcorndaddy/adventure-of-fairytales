"""Machine screens (v4): drawn at true GUI pixels (vanilla 176 x 166 layout), previewed at 3x."""
from PIL import Image, ImageDraw, ImageFont
from pal import RAMPS, FIXED
import export
FONT = ImageFont.truetype("/home/claude/adventure-of-fairytales/tools/industry_art/fonts/Tiny5.ttf", 8)
def C(r, t): return RAMPS[r][t - 1] + (255,)
K = FIXED["k"] + (255,)
IT = export.ITEMS

def bevel(d, x0, y0, x1, y1, fill, lt, dk):
    d.rectangle([x0, y0, x1, y1], fill=fill)
    d.line([x0, y0, x1 - 1, y0], fill=lt); d.line([x0, y0, x0, y1 - 1], fill=lt)
    d.line([x0 + 1, y1, x1, y1], fill=dk); d.line([x1, y0 + 1, x1, y1], fill=dk)

def frame(im, x0, y0, x1, y1):
    """The iron screen plate: black edge, brass trim, riveted iron face."""
    d = ImageDraw.Draw(im)
    d.rectangle([x0, y0, x1, y1], fill=K)
    bevel(d, x0 + 1, y0 + 1, x1 - 1, y1 - 1, C("brass", 3), C("brass", 5), C("brass", 1))
    bevel(d, x0 + 3, y0 + 3, x1 - 3, y1 - 3, C("iron", 2), C("iron", 3), C("iron", 1))
    import random; random.seed(x0 * 7 + y1)
    for _ in range((x1 - x0) * (y1 - y0) // 40):                         # faint mottling on the iron
        x, y = random.randint(x0 + 5, x1 - 5), random.randint(y0 + 5, y1 - 5)
        im.putpixel((x, y), C("iron", random.choice((1, 3))))
    for (x, y) in [(x0 + 5, y0 + 5), (x1 - 6, y0 + 5), (x0 + 5, y1 - 6), (x1 - 6, y1 - 6)]:   # corner rivets
        im.putpixel((x, y), C("iron", 5)); im.putpixel((x + 1, y), C("iron", 3)); im.putpixel((x, y + 1), C("iron", 3)); im.putpixel((x + 1, y + 1), K)

def slot(im, x, y, item=None, ghost=None, big=False, count=None):
    d = ImageDraw.Draw(im); s = 26 if big else 18
    bevel(d, x, y, x + s - 1, y + s - 1, C("char", 1), K, C("iron", 4))
    d.rectangle([x + 1, y + 1, x + s - 2, y + s - 2], fill=C("char", 2))
    o = 5 if big else 1
    if item is not None: im.alpha_composite(IT[item], (x + o, y + o))
    elif ghost is not None:
        g = IT[ghost].copy(); a = g.getchannel("A").point(lambda v: v * 0.28); g.putalpha(a)
        gray = g.convert("LA").convert("RGBA"); gray.putalpha(a); im.alpha_composite(gray, (x + o, y + o))
    if count:
        txt(im, x + s - 2 - len(str(count)) * 5, y + s - 8, str(count), (255, 255, 255, 255), shadow=True)

def txt(im, x, y, s, col=(236, 214, 150, 255), shadow=True):
    d = ImageDraw.Draw(im)
    if shadow: d.text((x + 1, y + 1), s, font=FONT, fill=(20, 14, 10, 255))
    d.text((x, y), s, font=FONT, fill=col)

def flame(im, x, y, level):
    """14 x 14 fire-box gauge: dark outline of a flame, filled from the bottom with ember colours."""
    rows = ["......kk......", ".....kyyk.....", ".....kyyk.....", "....kyzyk.....", "....kyzyyk....", "...kyyzzyk....",
            "..kyyzzzyyk...", "..kyzzzzzyk...", ".kyyzzwzzyyk..", ".kyzzwwwzzyk..", ".kyzwwwwwzyk..", "..kyzwwwzyk...", "...kyyyyyk....", "....kkkkk....."]
    pal = {"w": C("ember", 5), "z": C("ember", 4), "y": C("ember", 3)}
    for j, row in enumerate(rows):
        for i, ch in enumerate(row):
            if ch == "k": im.putpixel((x + i, y + j), C("char", 1))
            elif ch in pal:
                lit = j >= 14 - level
                im.putpixel((x + i, y + j), pal[ch] if lit else C("char", 3))

def arrow(im, x, y, frac, down=False):
    """24 x 17 progress arrow: brass outline, fills with glowing ember."""
    shape = ["..........kk..........", "..........kbk.........", "..........kbbk........", "kkkkkkkkkkkbbbk.......", "kbbbbbbbbbbbbbbk......",
             "kbbbbbbbbbbbbbbbk.....", "kbbbbbbbbbbbbbbbbk....", "kbbbbbbbbbbbbbbbk.....", "kbbbbbbbbbbbbbbk......", "kkkkkkkkkkkbbbk.......",
             "..........kbbk........", "..........kbk.........", "..........kk.........."]
    for j, row in enumerate(shape):
        for i, ch in enumerate(row):
            px, py = (x + i, y + j) if not down else (x + j, y + i)
            if ch == "k": im.putpixel((px, py), C("brass", 2))
            elif ch == "b":
                filled = i < frac * 18
                im.putpixel((px, py), (C("ember", 4) if j < 6 else C("ember", 3)) if filled else C("char", 1))

def player_inv(im, x0, y0, fill=None):
    txt(im, x0, y0 - 11, "Inventory")
    for r in range(3):
        for c in range(9): slot(im, x0 + c * 18, y0 + r * 18)
    for c in range(9): slot(im, x0 + c * 18, y0 + 58)
    for (c, it, n) in (fill or []): slot(im, x0 + c * 18, y0 + 58, it, count=n)

def upgrade_panel(im, x0, y0, counts, allowed=("speed", "parallel", "efficiency", "output")):
    """The side panel: one slot per kind with its cap, and what it is doing right now."""
    w, h = 74, 22 + len(allowed) * 24
    frame(im, x0, y0, x0 + w, y0 + h)
    txt(im, x0 + 8, y0 + 7, "Upgrades")
    caps = {"speed": 4, "parallel": 4, "efficiency": 4, "output": 1}
    for i, k in enumerate(allowed):
        n = counts.get(k, 0)
        y = y0 + 19 + i * 24
        slot(im, x0 + 7, y, k + "_upgrade" if n else None, ghost=k + "_upgrade", count=n if n > 1 else None)
        eff = {"speed": f"{1.5 ** n:.3g}x speed" if n else "speed", "parallel": f"{1 + n} lanes" if n else "lanes",
               "efficiency": f"{1.25 ** n:.3g}x fuel" if n else "fuel", "output": "auto-out" if n else "auto-out"}[k]
        txt(im, x0 + 28, y + 2, eff, (236, 214, 150, 255) if n else (150, 140, 120, 255))
        txt(im, x0 + 28, y + 10, f"{n}/{caps[k]}", (190, 190, 190, 255) if n else (120, 116, 110, 255))

def tab(im, x0, y0, open_):
    d = ImageDraw.Draw(im)
    frame(im, x0 - 3, y0, x0 + 24, y0 + 26)
    im.alpha_composite(IT["upgrade_frame"] if not open_ else IT["speed_upgrade"], (x0 + 3, y0 + 5))

def smelter(lanes, counts, burning=0.7, progress=0.55):
    W, H = 176 + 80, 166
    im = Image.new("RGBA", (W + 4, H + 4), (0, 0, 0, 0))
    frame(im, 0, 0, 175, 165)
    txt(im, 8, 6, "Hearth Smelter")
    if lanes == 1:
        slot(im, 55, 16, "raw_moonsilver")
        flame(im, 57, 36, int(14 * burning))
        slot(im, 55, 52, "ember_charge", count=12)
        arrow(im, 79, 34, progress)
        slot(im, 111, 30, "moonsilver_ingot", big=True, count=3)
    else:
        for i in range(lanes):
            x = 36 + i * 22
            slot(im, x, 14, "raw_moonsilver" if i < 4 else None, ghost="raw_moonsilver")
            arrow(im, x + 4, 33, progress if i < 4 else 0, down=True)
            slot(im, x, 52, "moonsilver_ingot" if i < 3 else None)
        flame(im, 11, 18, int(14 * burning)); slot(im, 9, 34, "ember_charge", count=40)
        txt(im, 8, 56, f"{lanes} lanes", (190, 190, 190, 255))
    player_inv(im, 8, 84, [(0, "raw_emberstone", 23), (1, "ember_dust", 9), (2, "speed_upgrade", None)])
    upgrade_panel(im, 172, 4, counts)
    return im

def press(counts, die="crushing_die", progress=0.4):
    im = Image.new("RGBA", (176 + 80 + 4, 170), (0, 0, 0, 0))
    frame(im, 0, 0, 175, 165)
    txt(im, 8, 6, "Mechanical Press")
    for i in range(3): slot(im, 30 + i * 18, 20, ["copper_ingot_x", None, None][i] if False else None)
    slot(im, 30, 20, "raw_emberstone", count=8)
    txt(im, 30, 41, "Die", (190, 190, 190, 255)); slot(im, 48, 38, die)
    flame(im, 12, 22, 9); slot(im, 10, 38, "ember_charge", count=7)
    arrow(im, 94, 30, progress)
    slot(im, 126, 26, "ember_dust", big=True, count=5)
    player_inv(im, 8, 84)
    upgrade_panel(im, 172, 4, counts, ("speed", "efficiency", "output"))
    return im

if __name__ == "__main__":
    shots = [smelter(1, {"speed": 2, "efficiency": 1}), smelter(5, {"speed": 4, "parallel": 4, "efficiency": 2, "output": 1}), press({"speed": 1})]
    Z = 3
    pad = 24
    W = sum(s.width * Z + pad for s in shots) + pad; H = max(s.height for s in shots) * Z + 2 * pad
    out = Image.new("RGBA", (W, H), (30, 34, 40, 255))
    x = pad
    for s in shots:
        out.alpha_composite(s.resize((s.width * Z, s.height * Z), Image.NEAREST), (x, pad)); x += s.width * Z + pad
    out.save("/tmp/v4_gui.png"); print(out.size)
