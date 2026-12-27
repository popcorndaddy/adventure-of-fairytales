"""Art for the Garden Post charms that came with rework batch 1 (owner, 27 Dec).

Where vanilla has the thing, its own sprite is used and only tied up with twine (or wool) so it can hang on a post:
the apple, sugar cane, wheat and fern. The Season and Rich Soil Charms use the mod's own wax charm (the Essence Charm's
shape). The Greater Wreath and Greater Bundle are the mod's own sprites with their set pollen worked in.

    python3 tools/quality/rework_b1/charm_art.py VANILLA_TEXTURES MOD_ITEM_TEXTURES [--write] [--preview OUT.png]

VANILLA_TEXTURES is a vanilla 1.20.1 assets/minecraft/textures folder (never copied into the repo).
"""
import os, sys
from PIL import Image, ImageDraw, ImageFont

TWINE = {'t': (88, 56, 28), 'u': (150, 108, 62), 'v': (200, 160, 104)}
WOOL = {'t': (150, 150, 158), 'u': (214, 214, 220), 'v': (246, 246, 250)}
LEAF = [(38, 104, 40), (76, 150, 54), (140, 198, 86)]

def blank(): return Image.new("RGBA", (16, 16), (0, 0, 0, 0))

def shift(im, dx, dy):
    out = blank(); out.alpha_composite(im, (dx, dy)); return out

def put(im, pts, pal):
    for (x, y, c) in pts: im.putpixel((x, y), pal[c] + (255,))

def loop(im, x, y, pal=TWINE):
    """A small twine loop whose bottom ends meet at (x, y): what the charm hangs from on the hook."""
    put(im, [(x - 1, y - 2, 't'), (x, y - 2, 'u'), (x - 2, y - 1, 't'), (x + 1, y - 1, 'v'), (x - 1, y, 'u'), (x, y, 'v')], pal)

def orchard(V):
    """Vanilla's apple, a leaf on its stem, hung by the stem."""
    im = shift(Image.open(V + "/item/apple.png").convert("RGBA"), 0, 1)   # rows 1-14 -> 2-15
    put(im, [(10, 3, 1), (11, 3, 1), (11, 2, 2), (10, 4, 0)], {0: LEAF[0], 1: LEAF[1], 2: LEAF[2]})
    loop(im, 9, 1)
    return im

def reed(V):
    """Vanilla's sugar cane, tied round the middle with twine and hung from its top."""
    im = Image.open(V + "/item/sugar_cane.png").convert("RGBA")
    a = im.copy()
    for x in range(16):
        for y in range(16):   # a band across the bundle, square to its length (the canes run along x + y = 19)
            if a.getpixel((x, y))[3] and x - y in (-1, 0):
                im.putpixel((x, y), (TWINE['u'] if (x + y) % 2 else TWINE['t']) + (255,))
    loop(im, 11, 2)
    return im

def shepherd(V):
    """Vanilla's wheat, flipped to hang by its stalks, tied with a band of white wool."""
    im = Image.open(V + "/item/wheat.png").convert("RGBA").transpose(Image.FLIP_TOP_BOTTOM)
    a = im.copy()
    for x in range(16):
        for y in range(16):
            if a.getpixel((x, y))[3] and x + y in (6, 7) and y >= 1:
                im.putpixel((x, y), (WOOL['v'] if x % 2 else WOOL['u']) + (255,))
    im.putpixel((1, 0), (0, 0, 0, 0)); im.putpixel((1, 1), (0, 0, 0, 0))   # clear room for the cord over the stalk ends
    put(im, [(0, 0, 't'), (1, 0, 'u'), (2, 1, 'v')], TWINE)
    return im

def herbalist(V):
    """Vanilla's fern (tinted a dried-herb sage), hung upside down to dry with twine round its stems."""
    src = Image.open(V + "/block/fern.png").convert("RGBA")
    tint = (150, 188, 104)
    g = blank()
    for x in range(16):
        for y in range(13):   # the stem's last three rows are trimmed to make room for the cord
            r, gg, b, al = src.getpixel((x, y))
            if al: g.putpixel((x, y), (r * tint[0] // 255, gg * tint[1] // 255, b * tint[2] // 255, 255))
    im = shift(g.transpose(Image.FLIP_TOP_BOTTOM), 0, 0)   # rows 0-12 -> 3-15
    for x in range(5, 10):   # the twine wraps the stems (the frond's base, rows 3-4 once flipped)
        if im.getpixel((x, 3))[3]: im.putpixel((x, 3), (TWINE['v'] if x % 2 else TWINE['u']) + (255,))
        if im.getpixel((x, 4))[3]: im.putpixel((x, 4), TWINE['t'] + (255,))
    loop(im, 7, 2)
    return im

WAX = {'a': (110, 52, 12), 'b': (240, 176, 60), 'c': (190, 120, 30)}
CHARM = [
    "................",
    ".......tu.......",
    "......t..u......",
    ".......uv.......",
    "......abba......",
    ".....abccba.....",
    "....abc45cba....",
    "...abc4554cba...",
    "...abc5543cba...",
    "...abc4432cba...",
    "...abc3321cba...",
    "....abc21cba....",
    ".....abccba.....",
    "......abba......",
    ".......aa.......",
    "................",
]

def wax_charm(colour_at):
    im = blank()
    for y, row in enumerate(CHARM):
        for x, ch in enumerate(row):
            if ch in TWINE: im.putpixel((x, y), TWINE[ch] + (255,))
            elif ch in WAX: im.putpixel((x, y), WAX[ch] + (255,))
            elif ch in "12345": im.putpixel((x, y), colour_at(x, y, int(ch)) + (255,))
    return im

def ramp(dark, light):
    return lambda k: tuple(int(dark[i] + (light[i] - dark[i]) * (k - 1) / 4) for i in range(3))

def season(V):
    """The wax charm with its stone split into the four seasons: spring blossom, summer leaf, autumn, winter frost."""
    q = {(0, 0): ramp((150, 60, 100), (255, 200, 226)), (1, 0): ramp((40, 96, 30), (170, 220, 100)),
         (0, 1): ramp((60, 80, 120), (236, 246, 255)), (1, 1): ramp((130, 56, 10), (250, 170, 60))}
    return wax_charm(lambda x, y, k: q[(x >= 8, y >= 9)](k))

def rich_soil(V):
    """The wax charm holding a stone of dark rich soil with a sprout growing from it."""
    soil = ramp((40, 24, 14), (120, 84, 54))
    im = wax_charm(lambda x, y, k: soil(k))
    put(im, [(7, 7, 0), (8, 6, 1), (7, 6, 1), (8, 7, 0), (6, 6, 2), (9, 5, 2)], {0: LEAF[0], 1: LEAF[1], 2: LEAF[2]})
    return im

MOSS = [(79, 106, 28), (127, 158, 46), (181, 204, 88), (230, 240, 168)]
FROST = [(85, 98, 116), (138, 152, 170), (196, 206, 219), (244, 248, 252)]

def greater_wreath(V, M):
    """The Honeycomb Wreath with Moss Pollen: tufts of moss flowering on the ring, and the leaves a richer green."""
    im = Image.open(M + "/honeycomb_wreath.png").convert("RGBA")
    for (x, y) in [(3, 4), (12, 4), (1, 7), (14, 8), (2, 10), (13, 10)]:
        if im.getpixel((x, y))[3]:
            im.putpixel((x, y), MOSS[3] + (255,))
    for (x, y) in [(4, 4), (11, 4), (2, 7), (13, 8)]:
        if im.getpixel((x, y))[3]:
            im.putpixel((x, y), MOSS[2] + (255,))
    return im

def greater_bundle(V, M):
    """The Bloom Bundle with Hoarfrost Pollen: its tie becomes a frosted ribbon and frost rims the petals."""
    im = Image.open(M + "/bloom_bundle.png").convert("RGBA")
    a = im.copy()
    for y in (9, 10):
        for x in range(16):
            if a.getpixel((x, y))[3]: im.putpixel((x, y), FROST[(x + y) % 3 + (1 if y == 9 else 0)] + (255,))
    for (x, y) in [(4, 1), (5, 1), (9, 1), (10, 1), (14, 3), (15, 5)]:
        if a.getpixel((x, y))[3]: im.putpixel((x, y), FROST[3] + (255,))
    return im

def all_art(V, M):
    return {"orchard_charm": orchard(V), "reed_charm": reed(V), "herbalists_charm": herbalist(V),
            "shepherds_charm": shepherd(V), "season_charm": season(V), "rich_soil_charm": rich_soil(V),
            "greater_honeycomb_wreath": greater_wreath(V, M), "greater_bloom_bundle": greater_bundle(V, M)}

def preview(art, M, out):
    try: font = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 15)
    except Exception: font = ImageFont.load_default()
    names = list(art)
    base = {"greater_honeycomb_wreath": "honeycomb_wreath", "greater_bloom_bundle": "bloom_bundle"}
    W = 150
    sheet = Image.new("RGBA", (W * len(names) + 10, 300), (48, 48, 52, 255)); d = ImageDraw.Draw(sheet)
    for i, n in enumerate(names):
        x = 10 + i * W
        d.rectangle([x, 10, x + 137, 147], fill=(139, 139, 139))
        sheet.alpha_composite(art[n].resize((128, 128), Image.NEAREST), (x + 5, 15))
        # true size and the 2x GUI size, as they look in the inventory
        d.rectangle([x, 156, x + 60, 216], fill=(139, 139, 139))
        sheet.alpha_composite(art[n].resize((32, 32), Image.NEAREST), (x + 4, 170))
        sheet.alpha_composite(art[n], (x + 42, 178))
        if n in base:
            d.text((x + 66, 160), "was:", fill=(220, 220, 220), font=font)
            sheet.alpha_composite(Image.open(M + "/" + base[n] + ".png").convert("RGBA").resize((32, 32), Image.NEAREST), (x + 70, 180))
        label = n.replace("_", " ").replace("herbalists", "herbalist's").replace("shepherds", "shepherd's")
        label = " ".join(w[0].upper() + w[1:] for w in label.split())
        import textwrap
        d.text((x, 226), "\n".join(textwrap.wrap(label, 15)), fill=(235, 235, 235), font=font)
    sheet.save(out)

if __name__ == "__main__":
    V, M = sys.argv[1], sys.argv[2]
    art = all_art(V, M)
    if "--preview" in sys.argv: preview(art, M, sys.argv[sys.argv.index("--preview") + 1])
    if "--write" in sys.argv:
        for n, im in art.items(): im.save(os.path.join(M, n + ".png"))
