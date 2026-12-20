"""Colour options for the Meadow Bee (preview: python3 meadow_bee_colours.py; Wild Pollen texture: --write): the approved drawing (meadow_bee_art.py) with its colour ramps swapped.
Owner, 20 Dec: "he looks extremely similar to the base minecraft bee, it should be a little more distinct with its
colors, but design looks good". Writes one comparison sheet; the chosen option goes into meadow_bee_art.PAL."""
import sys, tempfile
from pathlib import Path
from PIL import Image, ImageDraw
sys.path.insert(0, str(Path(__file__).resolve().parent))
import meadow_bee_art as art
import geo_render

# Each option replaces the body ramp (H L M S D, light to dark edge), the stripe ramp (b n k X) and the fuzz (w f s d).
OPTIONS = {
    "1 Lavender": {  # butter-yellow body, soft lavender stripes (meadow lavender and clover flowers)
        "H": "#fbe9a0", "L": "#f2d677", "M": "#dfb955", "S": "#b88d3c", "D": "#82602a",
        "b": "#9a7bb8", "n": "#7c5d9e", "k": "#5e437f", "X": "#3f2c5a",
        "w": "#fffaf0", "f": "#f4ead2", "s": "#dccbab", "d": "#b29f80"},
    "2 Clover": {  # cream body, sage-green stripes, like clover and new grass
        "H": "#fbf3dc", "L": "#f0e3bd", "M": "#dccb9b", "S": "#b3a272", "D": "#7f7350",
        "b": "#7f9f5a", "n": "#617f43", "k": "#4a6332", "X": "#324423",
        "w": "#fff7c8", "f": "#f6e391", "s": "#dcc265", "d": "#b29a45"},
    "3 Poppy": {  # deep amber-orange body, chestnut stripes, cream fuzz band
        "H": "#f9b35e", "L": "#ee9640", "M": "#d4772b", "S": "#a9561f", "D": "#743715",
        "b": "#6b3420", "n": "#542818", "k": "#3e1d12", "X": "#2a130c",
        "w": "#fff3d6", "f": "#f6dfb0", "s": "#ddbf87", "d": "#b39462"},
}

def render(tex, yaw, pitch, scale, size):
    return geo_render.render(art.bee_geo(), tex, size=size, yaw=yaw, pitch=pitch, scale=scale, center=(0, 5))

def main():
    base = dict(art.PAL); tmp = Path(tempfile.mkdtemp())
    entries = [("Now (you saw this)", None)] + [(k, v) for k, v in OPTIONS.items()]
    texs = []
    for name, opt in entries:
        art.PAL.clear(); art.PAL.update(base); art.PAL.update(opt or {})
        p = tmp / f"{len(texs)}.png"; art.texture().save(p); texs.append((name, p))
    art.PAL.clear(); art.PAL.update(base)
    if art.VANILLA.exists(): texs.append(("Vanilla bee", art.VANILLA))
    W = 230; sheet = Image.new("RGBA", (W * len(texs), 470), (139, 139, 139, 255)); d = ImageDraw.Draw(sheet)
    for i, (name, t) in enumerate(texs):
        x = i * W
        d.text((x + 8, 6), name, fill=(255, 255, 255, 255))
        sheet.alpha_composite(render(t, 28, -14, 12, (W, 180)), (x, 22))
        sheet.alpha_composite(render(t, 200, -14, 12, (W, 180)), (x, 196))
        small = render(t, 28, -14, 2.2, (60, 44)).resize((120, 88), Image.NEAREST)
        sheet.alpha_composite(small, (x + 50, 376))
    d.text((8, 362), "In game a few blocks away (2x):", fill=(255, 255, 255, 255))
    out = art.PREVIEW / "meadow_bee_colours_v1.png"; sheet.save(out); print(out)



# ---------------------------------------------------------------- items to match each option (owner, 20 Dec: "all comb
# and pollen should match that of vanilla or productive bees (if there are any) with only distinct coloring or effects")
PB_COMB = Path("/home/user/ref/pb/src/main/resources/assets/productivebees/textures/item/honeycombs")
MB_ITEMS = art.ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/item"

def hexrgb(h): h = h.lstrip("#"); return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))

def tint(img, colour):
    """Productive Bees' item tint: each pixel's colour multiplied by the bee's colour, as its comb items are drawn."""
    r, g_, b = hexrgb(colour); out = img.convert("RGBA").copy(); px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x, y]
            if p[3]: px[x, y] = (p[0] * r // 255, p[1] * g_ // 255, p[2] * b // 255, p[3])
    return out

def comb(opt):
    """Productive Bees' own comb (base layer tinted with the comb colour, crystal layer with the highlight colour)."""
    im = tint(Image.open(PB_COMB / "base.png"), opt["comb"])
    im.alpha_composite(tint(Image.open(PB_COMB / "crystals.png"), opt["comb_hi"]))
    return im

def pollen(opt):
    """Our own Bloom Pollen (neither vanilla nor Productive Bees has a pollen item), recoloured; its pink sparkle
    becomes the option's fleck colour."""
    src = Image.open(MB_ITEMS / "bloom_pollen.png").convert("RGBA"); px = src.load()
    old = [(122, 63, 10), (194, 122, 28), (232, 168, 50), (246, 209, 86), (255, 143, 200), (255, 243, 176)]
    new = [hexrgb(c) for c in opt["pollen"]]   # edge, dark, mid, light, fleck, highlight
    out = src.copy(); po = out.load()
    for y in range(16):
        for x in range(16):
            p = px[x, y]
            if p[3] and p[:3] in old: po[x, y] = new[old.index(p[:3])] + (255,)
    return out

ITEMS = {
    "Now (you saw this)": None,
    "1 Lavender": {"comb": "#fbe39a", "comb_hi": "#d7b8ee", "pollen": ["#6e4f8c", "#b88d3c", "#dfb955", "#f2d677", "#c9a8e0", "#fff6cf"]},
    "2 Clover": {"comb": "#fbf1d2", "comb_hi": "#c2df95", "pollen": ["#4a6332", "#b29a45", "#dcc265", "#f6e391", "#a6d77c", "#fffbe0"]},
    "3 Poppy": {"comb": "#ffab52", "comb_hi": "#ffab52", "pollen": ["#743715", "#c96a2a", "#e8963f", "#f9c27a", "#d8343a", "#fff0d4"]},
}

def item_sheet():
    names = list(ITEMS)
    sheet = Image.new("RGBA", (230 * (len(names) + 1), 250), (139, 139, 139, 255)); d = ImageDraw.Draw(sheet)
    for i, name in enumerate(names + ["Vanilla / Productive Bees"]):
        x = i * 230; d.text((x + 8, 6), name, fill=(255, 255, 255, 255))
        if name == "Now (you saw this)":
            c, p = Image.open(MB_ITEMS / "meadow_comb.png").convert("RGBA"), Image.open(MB_ITEMS / "wild_pollen.png").convert("RGBA")
        elif name.startswith("Vanilla"):
            c, p = Image.open(art.ROOT.parent / "ref/mcassets/assets/minecraft/textures/item/honeycomb.png").convert("RGBA"), \
                   tint(Image.open(PB_COMB / "base.png"), "#9f9f9f")
        else:
            c, p = comb(ITEMS[name]), pollen(ITEMS[name])
        for j, (im, lab) in enumerate(((c, "comb"), (p, "pollen" if not name.startswith("Vanilla") else "PB comb, untinted"))):
            sheet.alpha_composite(im.resize((96, 96), Image.NEAREST), (x + 10 + j * 106, 24))
            d.text((x + 10 + j * 106, 124), lab, fill=(230, 230, 230, 255))
            slot = Image.new("RGBA", (36, 36), (139, 139, 139, 255)); ImageDraw.Draw(slot).rectangle((0, 0, 35, 35), outline=(55, 55, 55, 255))
            slot.alpha_composite(im.resize((32, 32), Image.NEAREST), (2, 2)); sheet.alpha_composite(slot, (x + 40 + j * 106, 150))
            sheet.alpha_composite(im, (x + 50 + j * 106, 200))
    d.text((8, 232), "Rows: 6x, in a slot at 2x GUI scale, true size", fill=(255, 255, 255, 255))
    out = art.PREVIEW / "meadow_items_colours_v1.png"; sheet.save(out); print(out)


CHOSEN = "1 Lavender"   # owner, 20 Dec


def write_items():
    """Wild Pollen in the chosen colours. The Meadow Comb needs no file: its model uses Productive Bees' own comb
    textures, tinted in code (ClientSetup.MEADOW_COMB)."""
    out = MB_ITEMS / "wild_pollen.png"; pollen(ITEMS[CHOSEN]).save(out); return out


if __name__ == "__main__" and "--write" in sys.argv:
    print(write_items())


if __name__ == "__main__" and "--write" not in sys.argv:
    main(); item_sheet()
