"""Batch 8's Iron's Spells art: the three nature spell icons in Iron's nature-school look (a mossy green ground in
Iron's own nature greens, as on root.png and poison_splash.png, with the symbol lit on it), the stinger dart (vanilla's
arrow recoloured: a dark tip, an amber shaft, pale wing-like fletching) and the Ars swarm's conjured bee (vanilla's bee,
brightened to a warm gold).
    python3 spell_art.py /tmp/vanilla/tex /tmp/dr/iron [--write]   (needs arrow.png and bee.png in the second folder)"""
import math, random, sys
from pathlib import Path
from PIL import Image, ImageDraw

V, REF = Path(sys.argv[1]), Path(sys.argv[2]); WRITE = "--write" in sys.argv
ROOT = Path(__file__).resolve().parents[3]
TEX = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures"
def hx(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))
GREEN = [hx(c) for c in ("#0e2408", "#163a0c", "#1f4f10", "#2b6a16", "#3a8a1e", "#56b02a")]   # Iron's nature ground, dark to light
HONEY = [hx(c) for c in ("#6b3a05", "#b8650a", "#f79909", "#fdc134", "#ffe58a", "#fff6cf")]
POLLEN = [hx(c) for c in ("#7a5a0c", "#c99a1c", "#f2c33b", "#ffe36a", "#fff4b0", "#ffffff")]

def ground(seed):
    r = random.Random(seed); im = Image.new("RGB", (16, 16)); px = im.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5) / 10.6                     # darker toward the corners, as Iron's are
            k = max(0, min(5, int((1 - d) * 4.6 + r.random() * 1.6)))
            px[x, y] = GREEN[max(1, min(4, k))]
    return im

def put(px, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16: px[x, y] = c

def honey_trap():
    im = ground(3); px = im.load()
    for y in range(9, 15):                                   # the pool, seen a little from above
        for x in range(2, 14):
            e = ((x - 7.5) / 5.8) ** 2 + ((y - 11.6) / 2.6) ** 2
            if e <= 1: px[x, y] = HONEY[1] if e > 0.75 else HONEY[2] if e > 0.35 else HONEY[3]
    for x, y in ((5, 11), (6, 11), (9, 12), (10, 11)): px[x, y] = HONEY[4]   # the shine on it
    put(px, 6, 10, HONEY[5])
    for x, y0, n in ((5, 2, 5), (10, 4, 4), (8, 0, 3)):        # honey still dripping into it
        for i in range(n): put(px, x, y0 + i, HONEY[3] if i < n - 1 else HONEY[2])
        put(px, x, y0 + n, HONEY[1])
    put(px, 8, 6, HONEY[3]); put(px, 8, 7, HONEY[2])
    return im

def pollen_burst():
    im = ground(7); px = im.load()
    for a in range(12):                                     # twelve rays of pollen, longer and shorter in turn
        ang = a * math.pi / 6 + 0.26; L = 6.4 if a % 2 == 0 else 4.6
        for t in range(2, int(L) + 1):
            x, y = 7.5 + math.cos(ang) * t, 7.5 + math.sin(ang) * t
            put(px, int(round(x)), int(round(y)), POLLEN[4] if t < 3 else POLLEN[3] if t < L - 1 else POLLEN[2])
    for y in range(6, 10):
        for x in range(6, 10):
            put(px, x, y, POLLEN[5] if 7 <= x <= 8 and 7 <= y <= 8 else POLLEN[4])
    for x, y in ((6, 6), (9, 6), (6, 9), (9, 9)): put(px, x, y, POLLEN[3])
    for x, y in ((2, 3), (13, 2), (1, 12), (14, 13), (12, 8)): put(px, x, y, POLLEN[3])   # loose grains drifting out
    return im

def stinger_volley():
    im = ground(11); px = im.load()
    K = [hx("#2a1d10"), hx("#4a3218")]
    for o in (-3, 0, 3):                                     # three stingers flying side by side, up and to the right
        for t in range(7):
            x, y = 3 + t + o, 12 - t + o
            put(px, x, y, K[0] if t >= 5 else HONEY[3] if t % 2 else HONEY[2])
            if 1 <= t < 5: put(px, x, y + 1, HONEY[1])        # the shaft's shaded underside
        put(px, 2 + o, 13 + o, (232, 240, 248)); put(px, 1 + o, 12 + o, (200, 214, 230)); put(px, 2 + o, 12 + o, (214, 226, 238))   # pale fletching
    return im

def stinger_tex():
    a = Image.open(REF / "arrow.png").convert("RGBA"); px = a.load()
    for y in range(a.height):
        for x in range(a.width):
            r, g, b, al = px[x, y]
            if al == 0: continue
            L = (r * 0.3 + g * 0.59 + b * 0.11) / 255
            if x < 5 and y < 5: px[x, y] = tuple(int(v) for v in (40 + L * 40, 28 + L * 28, 16 + L * 14)) + (al,)          # the tip: dark
            elif r > g + 15 and r > 80: px[x, y] = tuple(int(v) for v in (150 + L * 100, 95 + L * 90, 20 + L * 30)) + (al,)   # wooden shaft -> amber
            else: px[x, y] = tuple(int(v) for v in (200 + L * 50, 210 + L * 40, 220 + L * 30)) + (al,)                       # fletching -> pale wing
    return a

def conjured_bee():
    b = Image.open(REF / "bee.png").convert("RGBA"); px = b.load()
    for y in range(b.height):
        for x in range(b.width):
            r, g, bb, al = px[x, y]
            if al == 0: continue
            px[x, y] = (min(255, int(r * 1.08 + 18)), min(255, int(g * 1.05 + 14)), min(255, int(bb * 0.9 + 10)), al)
    return b

art = {"gui/spell_icons/honey_trap": honey_trap(), "gui/spell_icons/pollen_burst": pollen_burst(), "gui/spell_icons/stinger_volley": stinger_volley(),
       "entity/projectiles/stinger": stinger_tex(), "entity/conjured_bee": conjured_bee()}
if WRITE:
    for n, im in art.items():
        p = TEX / f"{n}.png"; p.parent.mkdir(parents=True, exist_ok=True); im.save(p)
    print("written", len(art))
refs = [Image.open(REF / f"{n}.png").convert("RGBA") for n in ("poison_splash", "acid_orb", "poison_arrow")]
sheet = Image.new("RGBA", (8 * 104 + 10, 120), (60, 60, 60, 255)); d = ImageDraw.Draw(sheet)
for i, im in enumerate([art["gui/spell_icons/honey_trap"], art["gui/spell_icons/pollen_burst"], art["gui/spell_icons/stinger_volley"]] + refs):
    sheet.alpha_composite(im.convert("RGBA").resize((96, 96), Image.NEAREST), (10 + i * 104, 16))
d.text((10, 2), "ours: honey trap, pollen burst, stinger volley | Iron's own nature icons for comparison", fill="white")
s2 = art["entity/projectiles/stinger"].resize((art["entity/projectiles/stinger"].width * 4, art["entity/projectiles/stinger"].height * 4), Image.NEAREST)
sheet.alpha_composite(s2, (10 + 6 * 104, 16))
Path("/tmp/dr").mkdir(exist_ok=True); sheet.save("/tmp/dr/spell_art.png"); print("/tmp/dr/spell_art.png")
