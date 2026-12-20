"""Tinkers' Construct part textures for our metals, made the way Tinkers makes its own: its greyscale part textures
recoloured through a 7-stop palette (Tinkers' grey_to_color). Usage: parts.py <tconstruct jar dir> <out assets dir> [check]
With 'check' it rebuilds Tinkers' own silver from its palette and reports how close it comes."""
import sys, os, glob
from PIL import Image

PALETTES = {
    "moonsilver": {0: "000000", 63: "404880", 102: "6475AD", 140: "8E9ECD", 178: "B7C4E5", 216: "D8E0F5", 255: "F7FAFF"},
    "emberbrass": {0: "000000", 63: "6C2810", 102: "923C16", 140: "B8581E", 178: "D87A2C", 216: "FFB03A", 255: "FFE6A8"},
    "silver": {0: "000000", 63: "4F6770", 102: "65858D", 140: "83A4AA", 178: "97C1C5", 216: "B7DFDD", 255: "DDF6F0"},
}

def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))

def recolour(img, pal):
    keys = sorted(pal); out = Image.new("RGBA", img.size)
    src = img.convert("RGBA").load(); dst = out.load()
    for y in range(img.size[1]):
        for x in range(img.size[0]):
            r, g, b, a = src[x, y]
            if a == 0: continue
            v = r                       # Tinkers' bases are grey; it reads one channel
            lo = max(k for k in keys if k <= v); hi = min(k for k in keys if k >= v)
            c0, c1 = rgb(pal[lo]), rgb(pal[hi]); t = 0 if hi == lo else (v - lo) / (hi - lo)
            dst[x, y] = tuple(round(c0[i] + (c1[i] - c0[i]) * t) for i in range(3)) + (a,)
    return out

def bases(root):
    for f in glob.glob(f"{root}/assets/tconstruct/textures/item/tool/**/*_tconstruct_silver.png", recursive=True):
        yield f[:-len("_tconstruct_silver.png")] + ".png", f

if __name__ == "__main__":
    root, out = sys.argv[1], sys.argv[2]
    if len(sys.argv) > 3:
        diff = n = 0
        for b, ref in bases(root):
            mine, theirs = recolour(Image.open(b), PALETTES["silver"]).load(), Image.open(ref).convert("RGBA")
            for y in range(theirs.size[1]):
                for x in range(theirs.size[0]):
                    p, q = mine[x, y], theirs.getpixel((x, y))
                    if q[3]: n += 1; diff += max(abs(p[i] - q[i]) for i in range(3))
        print(f"silver rebuilt: mean largest channel difference {diff / n:.2f} over {n} pixels"); sys.exit()
    count = 0
    for name in ("moonsilver", "emberbrass"):
        for b, ref in bases(root):
            rel = os.path.relpath(b, f"{root}/assets")[:-4] + f"_aof_industry_{name}.png"
            os.makedirs(os.path.dirname(f"{out}/{rel}"), exist_ok=True)
            recolour(Image.open(b), PALETTES[name]).save(f"{out}/{rel}"); count += 1
    print(count, "textures")

def molten(root, out):
    """Molten metal textures from Tinkers' molten silver, carried through our palettes the same way."""
    src = f"{root}/assets/tconstruct/textures/fluid/molten/compat_ore/silver"
    for name in ("moonsilver", "emberbrass"):
        d = f"{out}/aof_industry/textures/fluid/molten/{name}"; os.makedirs(d, exist_ok=True)
        for f in ("still.png", "flowing.png", "camera.png"):
            im = Image.open(f"{src}/{f}").convert("RGBA"); px = im.load()
            lum = [0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2] for p in (px[x, y] for y in range(im.size[1]) for x in range(im.size[0])) if p[3]]
            lo, hi = min(lum), max(lum)
            grey = Image.new("RGBA", im.size); g = grey.load()
            for y in range(im.size[1]):
                for x in range(im.size[0]):
                    r, gg, b, a = px[x, y]; v = round(63 + (0.3 * r + 0.59 * gg + 0.11 * b - lo) / max(1, hi - lo) * 192)
                    g[x, y] = (v, v, v, a)
            recolour(grey, PALETTES[name]).save(f"{d}/{f}")
        for f in ("still.png.mcmeta", "flowing.png.mcmeta"):
            open(f"{d}/{f}", "w").write(open(f"{src}/{f}").read())
