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

GRAY, LT, DK, SLOT, SLT, SDK, TXT = (198, 198, 198, 255), (255, 255, 255, 255), (85, 85, 85, 255), (139, 139, 139, 255), (255, 255, 255, 255), (55, 55, 55, 255), (64, 64, 64, 255)

def frame(im, x0, y0, x1, y1):
    """A vanilla-style screen panel: black edge with clipped corners, white and dark bevels, light gray face."""
    d = ImageDraw.Draw(im)
    d.rectangle([x0 + 1, y0 + 1, x1 - 1, y1 - 1], fill=GRAY)
    d.line([x0 + 2, y0, x1 - 3, y0], fill=K); d.line([x0 + 2, y1, x1 - 2, y1], fill=K)
    d.line([x0, y0 + 2, x0, y1 - 3], fill=K); d.line([x1, y0 + 3, x1, y1 - 2], fill=K)
    for p in [(x0 + 1, y0 + 1), (x1 - 2, y0 + 1), (x1 - 1, y0 + 2), (x0 + 1, y1 - 2), (x0 + 2, y1 - 1), (x1 - 1, y1 - 1)]: im.putpixel(p, K)
    d.line([x0 + 2, y0 + 1, x1 - 3, y0 + 1], fill=LT); d.line([x0 + 1, y0 + 2, x0 + 1, y1 - 3], fill=LT)
    d.line([x0 + 2, y0 + 2, x0 + 3, y0 + 2], fill=LT); d.line([x0 + 2, y0 + 2, x0 + 2, y0 + 3], fill=LT)
    d.line([x0 + 3, y1 - 1, x1 - 2, y1 - 1], fill=DK); d.line([x1 - 1, y0 + 3, x1 - 1, y1 - 2], fill=DK)
    d.line([x0 + 2, y1 - 2, x1 - 2, y1 - 2], fill=DK); d.line([x1 - 2, y0 + 2, x1 - 2, y1 - 2], fill=DK)
    im.putpixel((x1 - 3, y1 - 3), DK)

def slot(im, x, y, item=None, ghost=None, big=False, count=None):
    d = ImageDraw.Draw(im); s = 26 if big else 18
    d.rectangle([x, y, x + s - 1, y + s - 1], fill=SLOT)
    d.line([x, y, x + s - 2, y], fill=SDK); d.line([x, y, x, y + s - 2], fill=SDK)
    d.line([x + 1, y + s - 1, x + s - 1, y + s - 1], fill=SLT); d.line([x + s - 1, y + 1, x + s - 1, y + s - 1], fill=SLT)
    o = 5 if big else 1
    if item is not None: im.alpha_composite(IT[item], (x + o, y + o))
    elif ghost is not None:
        g = IT[ghost].convert("LA").convert("RGBA"); g.putalpha(IT[ghost].getchannel("A").point(lambda v: v * 0.3)); im.alpha_composite(g, (x + o, y + o))
    if count:
        txt(im, x + s - 2 - len(str(count)) * 5, y + s - 8, str(count), (255, 255, 255, 255), shadow=True)

def txt(im, x, y, s, col=TXT, shadow=False):
    d = ImageDraw.Draw(im)
    if shadow: d.text((x + 1, y + 1), s, font=FONT, fill=(62, 62, 62, 255))
    d.text((x, y), s, font=FONT, fill=col)

FLAME = ["......#.......",
         "......##......",
         ".....##.....#.",
         "..#..###...##.",
         "..##.###..##..",
         ".###.####.##..",
         ".########.###.",
         ".############.",
         "##############",
         "##############",
         "##############",
         ".############.",
         ".############.",
         "..##########.."]

def flame(im, x, y, level):
    """14 x 14 fuel gauge: separate tongues of fire, red at the edges, orange, then a yellow core. Gray when spent."""
    on = lambda i, j: 0 <= j < 14 and 0 <= i < 14 and FLAME[j][i] == "#"
    for j in range(14):
        for i in range(14):
            if not on(i, j): continue
            depth = 0
            while depth < 4 and all(on(i + dx, j + dy) for dx in range(-depth - 1, depth + 2) for dy in range(-depth - 1, depth + 2) if abs(dx) + abs(dy) <= depth + 1):
                depth += 1
            lit = j >= 14 - level
            if lit:
                col = [(178, 40, 8), (236, 112, 18), (252, 186, 40), (255, 236, 120), (255, 250, 200)][min(depth, 4)]
            else:
                col = [(110, 110, 110), (128, 128, 128), (128, 128, 128), (128, 128, 128), (128, 128, 128)][min(depth, 4)]
            im.putpixel((x + i, y + j), col + (255,))

ARROW = ["..............#.......",
         "..............##......",
         "..............###.....",
         "..............####....",
         "###################...",
         "####################..",
         "###################...",
         "..............####....",
         "..............###.....",
         "..............##......",
         "..............#......."]

def arrow(im, x, y, frac, down=False):
    """22 x 11 progress arrow: a slim shaft and a sharp head, gray, filling white left to right."""
    for j, row in enumerate(ARROW):
        for i, ch in enumerate(row):
            if ch != "#": continue
            px, py = (x + i, y + j) if not down else (x + j, y + i)
            im.putpixel((px, py), LT if i < frac * 20 else SLOT)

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
        txt(im, x0 + 28, y + 2, eff, TXT if n else (130, 130, 130, 255))
        txt(im, x0 + 28, y + 10, f"{n}/{caps[k]}", (90, 90, 90, 255) if n else (150, 150, 150, 255))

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
        arrow(im, 80, 36, progress)
        slot(im, 111, 30, "moonsilver_ingot", big=True, count=3)
    else:
        for i in range(lanes):
            x = 36 + i * 22
            slot(im, x, 14, "raw_moonsilver" if i < 4 else None, ghost="raw_moonsilver")
            arrow(im, x + 4, 33, progress if i < 4 else 0, down=True)
            slot(im, x, 52, "moonsilver_ingot" if i < 3 else None)
        flame(im, 11, 18, int(14 * burning)); slot(im, 9, 34, "ember_charge", count=40)
        txt(im, 8, 56, f"{lanes} lanes", TXT)
    player_inv(im, 8, 84, [(0, "raw_emberstone", 23), (1, "ember_dust", 9), (2, "speed_upgrade", None)])
    upgrade_panel(im, 172, 4, counts)
    return im

def press(counts, die="crushing_die", progress=0.4):
    im = Image.new("RGBA", (176 + 80 + 4, 170), (0, 0, 0, 0))
    frame(im, 0, 0, 175, 165)
    txt(im, 8, 6, "Mechanical Press")
    for i in range(3): slot(im, 30 + i * 18, 20, ["copper_ingot_x", None, None][i] if False else None)
    slot(im, 30, 20, "raw_emberstone", count=8)
    txt(im, 30, 41, "Die", TXT); slot(im, 48, 38, die)
    flame(im, 12, 22, 9); slot(im, 10, 38, "ember_charge", count=7)
    arrow(im, 96, 34, progress)
    slot(im, 126, 26, "ember_dust", big=True, count=5)
    player_inv(im, 8, 84)
    upgrade_panel(im, 172, 4, counts, ("speed", "efficiency", "output"))
    return im

if __name__ == "__main__":
    shots = [smelter(1, {"speed": 2, "efficiency": 1}), smelter(5, {"speed": 4, "parallel": 4, "efficiency": 2, "output": 1}), press({"speed": 1})]
    Z = 3
    pad = 24
    W = sum(s.width * Z + pad for s in shots) + pad; H = max(s.height for s in shots) * Z + 2 * pad
    out = Image.new("RGBA", (W, H), (24, 24, 28, 255))
    x = pad
    for s in shots:
        out.alpha_composite(s.resize((s.width * Z, s.height * Z), Image.NEAREST), (x, pad)); x += s.width * Z + pad
    out.save("/tmp/v4_gui.png"); print(out.size)
