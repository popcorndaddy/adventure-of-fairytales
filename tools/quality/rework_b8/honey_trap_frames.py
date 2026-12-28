"""Samples the Honey Trap's look (client/SpellRenderers.HoneyTrapRenderer.look, the same maths) through one cast at
level 1 (radius 2.5, 6 seconds), seen from above over grass: the spread (fast, then slowing to a stop), the hold, the drying.
    python3 honey_trap_frames.py <vanilla tex dir> <out.png>"""
import math, sys
from pathlib import Path
from PIL import Image, ImageDraw

SPREAD, DRY = 7, 20
def look(age, life):
    k = min(1, age / SPREAD)
    spread = 1 - (1 - k) ** 3
    dry = max(0, min(1, (life - age) / DRY))
    return spread * (0.75 + 0.25 * dry), 0.35 + 0.55 * dry

tex, out = Path(sys.argv[1]), sys.argv[2]
honey = Image.open(tex / "block/honey_block_top.png").convert("RGBA")
grass = Image.open(tex / "block/grass_block_top.png").convert("L")
G = Image.merge("RGBA", [grass.point(lambda v: int(v * 0.57)), grass.point(lambda v: int(v * 0.74)), grass.point(lambda v: int(v * 0.36)),
                         grass.point(lambda v: 255)])
life, R, PX = 120, 2.5, 22          # ticks, blocks, pixels a block
ages = [0, 2, 4, 6, 8, 12, 60, 100, 108, 116]
cell = int(2 * 3.2 * PX)
sheet = Image.new("RGBA", (cell * 5, (cell + 18) * 2 + 120), (40, 40, 40, 255)); d = ImageDraw.Draw(sheet)
for i, a in enumerate(ages):
    f = Image.new("RGBA", (cell, cell))
    for y in range(0, cell, PX):
        for x in range(0, cell, PX): f.paste(G.resize((PX, PX), Image.NEAREST), (x, y))
    s, alpha = look(a, life)
    r = R * s * PX
    tile = Image.new("RGBA", (cell, cell))
    for y in range(0, cell, PX):
        for x in range(0, cell, PX): tile.paste(honey.resize((PX, PX), Image.NEAREST), (x, y))
    shimmer = 0.9 + 0.1 * math.sin(a * 0.25)
    mask = Image.new("L", (cell, cell)); md = ImageDraw.Draw(mask)
    c = cell / 2
    pts = [(c + r * math.cos(t * 2 * math.pi / 24), c + r * math.sin(t * 2 * math.pi / 24)) for t in range(24)]
    md.polygon(pts, fill=int(255 * alpha * 0.92))
    tile = Image.merge("RGBA", [*(ch.point(lambda v: int(v * shimmer)) for ch in tile.split()[:3]), mask])
    f.alpha_composite(tile)
    col, row = i % 5, i // 5
    sheet.alpha_composite(f, (col * cell, row * (cell + 18) + 18))
    d.text((col * cell + 6, row * (cell + 18) + 3), f"tick {a}" + ("  (spread)" if a <= 8 else "  (drying)" if a > 100 else "  (holding)"), fill=(255, 255, 255, 255))
# the size and opacity curves across the whole cast
y0 = (cell + 18) * 2 + 10; w = sheet.width - 20
d.text((10, y0), "size (gold) and opacity (white) over the 120-tick cast", fill=(255, 255, 255, 255))
for key, colour in ((0, (240, 180, 40, 255)), (1, (230, 230, 230, 255))):
    pts = [(10 + w * t / life, y0 + 100 - 70 * look(t, life)[key]) for t in range(life + 1)]
    d.line(pts, fill=colour, width=2)
sheet.save(out)
