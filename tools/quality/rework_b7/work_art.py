"""Batch 7's working decor textures, each made from vanilla's own: the Honey Pot from terracotta with honey run over
its lip (honey block colours), the Observation Hive's little bee from the bee's colours, the Bee Weathervane from each
of the four copper stages with darker stripes and a pale wing, the Hanging Hive Lamp's woven straw from hay with honey
light in its door, and the Bee Smoker from copper ingot, leather and oak colours.
    python3 work_art.py /tmp/vanilla/tex [--write]   (preview sheet at /tmp/dr/work_tex.png)"""
import sys
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw

V = Path(sys.argv[1]); WRITE = "--write" in sys.argv
ROOT = Path(__file__).resolve().parents[3]
TEX = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures"

def img(p): return Image.open(V / (p + ".png")).convert("RGBA")
def ramp(p):
    a = np.asarray(img(p), np.float32).reshape(-1, 4); a = a[a[:, 3] > 0][:, :3]
    cols = sorted({tuple(int(v) for v in c) for c in a}, key=lambda c: c[0] * .3 + c[1] * .59 + c[2] * .11)
    return cols
def hexc(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)
def shade(c, k): return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + (255,)

def honey_pot():
    t = img("block/terracotta"); px = t.load()
    H = [hexc(c) for c in ("#c87a0a", "#f79909", "#faab1c", "#fdc134", "#ffce5d")]
    for x in range(16):
        px[x, 4] = shade(px[x, 4], 1.12)          # the lip of the neck
        px[x, 6] = shade(px[x, 6], 0.86)          # under the shoulder
        for y in (14, 15): px[x, y] = shade(px[x, y], 0.82 if y == 15 else 0.9)
    # honey that ran over the lip: drips of different lengths, darker at the tip as it thins
    for x, n in ((1, 3), (2, 5), (6, 2), (9, 6), (10, 3), (13, 4)):
        for i in range(n):
            px[x, 4 + i] = H[3] if i == 0 else H[2] if i < n - 1 else H[1]
        px[x, 4 + n] = H[0] if n > 3 else px[x, 4 + n]
    top = img("block/terracotta"); tp = top.load()
    for x in range(5, 11):
        for y in range(5, 11):
            if 6 <= x <= 9 and 6 <= y <= 9: continue
            if (x + y) % 3 != 0 or x in (5, 10) and y in (5, 10): tp[x, y] = shade(tp[x, y], 1.1)
    for x, y in ((6, 5), (7, 5), (10, 7), (10, 8), (5, 8), (8, 10), (9, 10), (5, 9)): tp[x, y] = H[3]
    return {"block/honey_pot": t, "block/honey_pot_top": top}

def observation_bee():
    # 32x32: 2 texture pixels to a model unit. Bee colours from vanilla's bee (yellow, black stripes, pale wings).
    Y, Yd, K, Kd, W, Wd = hexc("#f2c33b"), hexc("#d9a520"), hexc("#3b2a16"), hexc("#2a1d10"), (232, 240, 248, 255), (200, 214, 230, 255)
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    for y in range(4):   # back of the abdomen, 3 wide, 4 tall: stripes across, darkest toward the tail
        d.line([(0, y), (2, y)], fill=[Y, K, Y, Kd][y])
    for y in range(4): d.line([(4, y), (5, y)], fill=[Yd, K, Yd, Kd][y])   # sides
    d.rectangle([6, 0, 8, 1], fill=Y); d.line([(6, 1), (8, 1)], fill=K); d.rectangle([6, 2, 8, 3], fill=Yd)
    d.rectangle([10, 0, 12, 1], fill=K); d.rectangle([10, 2, 11, 3], fill=Kd); d.rectangle([14, 0, 16, 1], fill=Kd)
    d.rectangle([18, 0, 20, 3], fill=W); d.point([(20, 0), (18, 3)], fill=(0, 0, 0, 0)); d.line([(19, 1), (19, 2)], fill=Wd)
    return {"block/observation_bee": im}

BEE_ROWS = [  # the bee in profile, head to the right (the front): wings swept back over a banded abdomen, thorax,
    "..www.....",  # a round head with an eye, a stinger behind and three legs standing on the arrow's shaft
    ".wWWWw.ww.",
    ".wWWWwwWWw",
    "..wwwwWWw.",
    "...BABwHH.",
    ".BABABtHHH",
    "sBABABtHEH",
    ".BABABtHH.",
    "..ABA.l...",
    "..l.l.l..."]
def bee_mask(): return BEE_ROWS
BEE = bee_mask()
ARROW = ["X.", "XX", "X."]       # 2x3 point, facing right (the front)
FEATHER = ["XX", ".X", "XX"]     # a notched tail behind

def weathervane():
    out = {}
    for age, n in enumerate(("copper_block", "exposed_copper", "weathered_copper", "oxidized_copper")):
        base = img(f"block/{n}"); r = ramp(f"block/{n}"); px = base.load()
        P = lambda i: r[max(0, min(len(r) - 1, i))] + (255,)
        n_ = len(r)
        pal = {"W": P(n_ - 1), "w": P(n_ - 2), "A": P(n_ // 2 + 1), "a": P(n_ // 2), "B": shade(P(0), 0.78), "t": P(n_ // 2 - 1),
               "H": P(2), "h": P(3), "E": shade(P(0), 0.6), "s": shade(P(0), 0.85), "l": shade(P(0), 0.85), "X": P(n_ // 2)}
        for x in range(4, 16):          # the cut-out parts: clear first, then the silhouettes
            for y in range(0, 16):
                if x >= 6 and y < 10 or x < 6 and y >= 10: px[x, y] = (0, 0, 0, 0)
        for y, rowc in enumerate(BEE):
            for x, ch in enumerate(rowc):
                if ch in pal: px[6 + x, y] = pal[ch]
        for y, rowc in enumerate(ARROW):
            for x, ch in enumerate(rowc):
                if ch in pal: px[4 + x, 10 + y] = pal[ch]
        for y, rowc in enumerate(FEATHER):
            for x, ch in enumerate(rowc):
                if ch in pal: px[4 + x, 13 + y] = pal[ch]
        for x in range(0, 3):
            for y in range(13, 16): px[x, y] = P(len(r) - 2)
        for x, y in ((0, 13), (0, 14), (0, 15), (1, 14), (2, 13), (2, 14), (2, 15)): px[x, y] = P(0)   # an N
        out[f"block/bee_weathervane_{age}"] = base
    return out

def hive_lamp():
    hay = img("block/hay_block_side").rotate(90); px = hay.load()
    r = ramp("block/hay_block_side"); straw = [c for c in r if c[1] > c[2] + 30]
    straw = sorted(straw, key=sum)
    im = Image.new("RGBA", (16, 16)); q = im.load()
    for x in range(16):
        for y in range(16):
            c = px[x, y]
            if not (c[1] > c[2] + 30) or c[0] > c[1] + 20: c = straw[len(straw) // 2 - 1] + (255,)
            q[x, y] = c
    for x in range(16):   # the coils' seams, a soft darker straw, every second row
        for y in (1, 3, 5, 7): q[x, y] = shade(q[x, y], 0.8)
    G = [hexc(h) for h in ("#b85d06", "#f79909", "#ffc43d", "#ffe58a", "#fff3c4")]
    for x in range(10, 13):
        for y in range(8, 11):
            q[x, y] = G[4] if (x == 11 and y >= 9) else G[3] if x == 11 or y == 10 else G[2]
    q[10, 8] = q[12, 8] = G[1]
    for x in range(13, 15): q[x, 12] = straw[-1] + (255,)
    return {"block/hanging_hive_lamp": im}

def smoker():
    cu = ramp("item/copper_ingot"); le = ramp("item/leather"); wd = ramp("block/oak_planks")
    C = [cu[i] + (255,) for i in (0, 2, len(cu) // 2, -3, -1)]
    L = [le[i] + (255,) for i in (0, len(le) // 3, 2 * len(le) // 3, -1)]
    Wd = [wd[i] + (255,) for i in (0, 2, -3, -1)]
    g = {}
    rows = [   # a copper can with a bent nozzle on its lid, and the leather bellows strapped to its side
        "................",
        "..........dd....",
        ".........dcd....",
        "........dcd.....",
        "......ddcd......",
        ".....dcccd......",
        "....dhhccd......",
        "....dhHhccdWWW..",
        "....dhHhccdLlL..",
        "....bbbbbbdlLl..",
        "....dhHhccdLlL..",
        "....dhHhccdlLl..",
        "....dhHhccdLlL..",
        "....bbbbbbdwww..",
        ".....dcccd......",
        "................"]
    pal = {"c": C[2], "h": C[3], "H": C[4], "d": C[0], "b": C[1],
           "W": Wd[2], "w": Wd[1], "l": L[1], "L": L[2]}
    im = Image.new("RGBA", (16, 16)); px = im.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal: px[x, y] = pal[ch]
    return {"item/bee_smoker": im}

art = {}
for f in (honey_pot, observation_bee, weathervane, hive_lamp, smoker): art.update(f())
if WRITE:
    for n, im in art.items():
        p = TEX / f"{n}.png"; p.parent.mkdir(parents=True, exist_ok=True); im.save(p)
    print("written", len(art))
sheet = Image.new("RGBA", (len(art) * 140 + 20, 170), (70, 70, 70, 255)); d = ImageDraw.Draw(sheet)
for i, (n, im) in enumerate(art.items()):
    k = 128 // im.width
    sheet.alpha_composite(im.resize((im.width * k, im.height * k), Image.NEAREST), (10 + i * 140, 30)); d.text((10 + i * 140, 8), n.split("/")[1], fill="white")
Path("/tmp/dr").mkdir(exist_ok=True); sheet.save("/tmp/dr/work_tex.png"); print("/tmp/dr/work_tex.png")
