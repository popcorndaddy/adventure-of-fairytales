"""The Summon Swarm glyph's icon, made the way Ars Nouveau's own glyphs look: its Summon Wolves glyph
(ars_nouveau:item/summon_wolves, a parchment tile with teal corner studs and a dark silhouette) with the wolf taken off
the parchment and a bee drawn in the same dark ink, white eyes as Ars draws them.
    python3 glyph_art.py <summon_wolves.png> [--write]   (preview: /tmp/dr/glyph_preview.png)"""
import sys
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[3]
OUT = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/item/glyph_summon_swarm.png"
BEE = [   # a bee seen from above, head up: antennae, head with two white eyes, wings out to the sides, striped body, sting
    "..#......#..",
    "...#....#...",
    "....####....",
    "....#WW#....",
    "##...##...##",
    "###.####.###",
    ".##.#..#.##.",
    "..#.####.#..",
    "....#..#....",
    "....####....",
    ".....##.....",
]

def make(src):
    im = Image.open(src).convert("RGBA"); px = im.load()
    ink = (45, 45, 45, 255)
    # the parchment under the wolf: each row's parchment runs light at the middle, so take the nearest parchment pixel
    # in the same row (the tile's shading is in rings, and a row's neighbours share the ring)
    def parchment(x, y):
        for d in range(1, 16):
            for xx in (x - d, x + d):
                if 2 <= xx <= 13:
                    c = px[xx, y]
                    if sum(c[:3]) >= 150 and sum(c[:3]) <= 720: return c
        return px[x, y]
    clean = im.copy(); cp = clean.load()
    for y in range(2, 14):
        for x in range(2, 14):
            if sum(px[x, y][:3]) < 150 or sum(px[x, y][:3]) > 720: cp[x, y] = parchment(x, y)
    for r, row in enumerate(BEE):
        for c, ch in enumerate(row):
            if ch == "#": cp[2 + c, 2 + r] = ink
            elif ch == "W": cp[2 + c, 2 + r] = (255, 255, 255, 255)
    return clean

if __name__ == "__main__":
    g = make(sys.argv[1])
    wolf = Image.open(sys.argv[1]).convert("RGBA")
    s = Image.new("RGBA", (290, 150), (60, 60, 60, 255))
    s.paste(wolf.resize((128, 128), Image.NEAREST), (8, 11)); s.paste(g.resize((128, 128), Image.NEAREST), (154, 11))
    Path("/tmp/dr").mkdir(exist_ok=True); s.save("/tmp/dr/glyph_preview.png")
    if "--write" in sys.argv: g.save(OUT); print("wrote", OUT.name)
