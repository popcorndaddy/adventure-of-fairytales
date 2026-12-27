"""Ancient Wax (rework batch 3): the mod's wax lump (the Soul and Glow Wax shape, itself Productive Bees' wax) recoloured
to old, darkened amber wax, with the Soul Wax's flecks kept as tiny bits of trapped grit.
    python3 tools/quality/rework_b3/ancient_wax_art.py MOD_ITEM_TEXTURES [--write] [--preview OUT.png]
"""
import os, sys
from PIL import Image

RAMP = [(46, 26, 12), (84, 50, 20), (128, 80, 30), (170, 112, 44), (204, 146, 66), (232, 186, 104)]
GRIT = (70, 58, 44)

def lum(c): return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]

def ancient(M):
    src = Image.open(os.path.join(M, "soul_wax.png")).convert("RGBA").crop((0, 0, 16, 16))
    px = [src.getpixel((x, y)) for y in range(16) for x in range(16) if src.getpixel((x, y))[3]]
    lo, hi = min(lum(p) for p in px), max(lum(p) for p in px)
    out = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            r, g, b, a = src.getpixel((x, y))
            if not a: continue
            if b > r + 40:   # the Soul Wax's blue flecks become grit trapped in the wax
                out.putpixel((x, y), GRIT + (255,)); continue
            t = (lum((r, g, b)) - lo) / max(1, hi - lo)
            out.putpixel((x, y), RAMP[min(len(RAMP) - 1, int(t * len(RAMP)))] + (255,))
    return out

if __name__ == "__main__":
    M = sys.argv[1]
    im = ancient(M)
    if "--write" in sys.argv: im.save(os.path.join(M, "ancient_wax.png"))
    if "--preview" in sys.argv:
        out = sys.argv[sys.argv.index("--preview") + 1]
        sheet = Image.new("RGBA", (440, 150), (139, 139, 139, 255))
        for i, n in enumerate(["soul_wax", "glow_wax"]):
            sheet.alpha_composite(Image.open(os.path.join(M, n + ".png")).convert("RGBA").crop((0, 0, 16, 16)).resize((128, 128), Image.NEAREST), (6 + i * 140, 11))
        sheet.alpha_composite(im.resize((128, 128), Image.NEAREST), (286, 11))
        sheet.save(out)
