"""The Beekeeper's Veil: a straw hat with a net hanging from its brim, as real beekeepers wear. The straw is vanilla's
hay block (its side texture's own colours, the stalk lines running round the crown and the brim), the hat band is a
strip of vanilla's white wool, and the net is a fine dark grid, sheer and open between its threads.
Edges are the straw's own darkest shade, not black.
    python3 veil_art.py <vanilla tex dir> [--write]   (preview: /tmp/dr/veil_preview.png)"""
import sys
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[3]
OUT = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/item/beekeepers_veil.png"
SHAPE = [   # c crown, b band, B brim top, u brim underside, n net thread, . clear; the net is open between threads
    "................",
    "................",
    "......cccc......",
    ".....cccccc.....",
    ".....cccccc.....",
    ".....bbbbbb.....",
    "..BBBBBBBBBBBB..",
    ".uBBBBBBBBBBBBu.",
    "..uuuuuuuuuuuu..",
    "..n..n..n..n..n.",
    "..n..n..n..n..n.",
    "..nnnnnnnnnnnnn.",
    "...n..n..n..n...",
    "...n..n..n..n...",
    "...nnnnnnnnnnn..",
    "................",
]

def ramp(img):
    cs = sorted({p[:3] for p in img.convert("RGBA").getdata() if p[3]}, key=sum)
    return cs

def make(tex):
    hay = Image.open(Path(tex) / "block/hay_block_top.png").convert("RGBA")
    wool = ramp(Image.open(Path(tex) / "block/white_wool.png"))
    straw = ramp(hay)
    dark, mid, light = straw[len(straw) // 6], straw[len(straw) // 2], straw[-len(straw) // 5]
    out = Image.new("RGBA", (16, 16)); px = out.load(); hp = hay.load()
    for y, row in enumerate(SHAPE):
        for x, ch in enumerate(row):
            if ch == ".": continue
            if ch in "cB":
                c = hp[x, (y * 3) % 16][:3]       # the hay's own stalk pattern, read across so the lines run round
                # light from the top left: the crown's right side and the brim's far edge sit in shade
                edge = (row[x + 1] == "." if x + 1 < 16 else True) or (ch == "c" and y > 0 and SHAPE[y - 1][x] == ".")
                if ch == "c" and x >= 9: c = tuple(int(v * 0.86) for v in c)
                if edge and ch == "c" and x >= 9: c = dark
                px[x, y] = c + (255,)
            elif ch == "b": px[x, y] = (wool[-3] if x < 9 else wool[len(wool) // 3]) + (255,)
            elif ch == "u": px[x, y] = dark + (255,)
            elif ch == "n":
                # sheer: the threads let light through, thinner toward the hem
                px[x, y] = (52, 50, 46, 225 - 12 * (y - 9))
    # the brim's outer edge in the straw's dark shade, so the hat has a soft rim rather than a black outline
    for x in (2, 13): px[x, 6] = mid + (255,)
    return out

if __name__ == "__main__":
    v = make(sys.argv[1])
    s = Image.new("RGBA", (300, 156), (139, 139, 139, 255))
    s.paste(v.resize((128, 128), Image.NEAREST), (10, 14), v.resize((128, 128), Image.NEAREST))
    for i in range(3): s.paste(v, (170 + i * 36, 70), v)   # real size, on the inventory grey
    Path("/tmp/dr").mkdir(exist_ok=True); s.save("/tmp/dr/veil_preview.png")
    if "--write" in sys.argv: v.save(OUT); print("wrote", OUT.name)
