"""Mystical Bees phase 4 (Botany) art: the four new hybrid crops (Cinderbloom, Rimebloom, Mossbloom, Duskshade),
their 32px flowers and pollens, the beeswax blocks, the Glow Wax and Soul Wax candles and the Moonpetal Lantern.

Crops, essences and seeds are Mystical Agriculture's own blank textures tinted in code, as with the earlier hybrids.
Pollens are our Bloom Pollen recoloured (owner, 20 Dec: pollens match ours with only distinct colouring). Candles and
the lantern are vanilla's recoloured, each with its own mark. The three beeswax blocks are drawn by hand and are kept
apart from vanilla's Honeycomb Block (no round cells, a paler waxy yellow).

    python3 tools/quality/batch4_botany_art.py           # preview sheets in /tmp/b4
    python3 tools/quality/batch4_botany_art.py --write   # also writes the textures into the mod, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_items_art as b1  # noqa: E402
import batch4_flowers  # noqa: E402,F401  (adds the four flowers to hybrid_flowers.FLOWERS)
import hybrid_flowers as hf  # noqa: E402
from pix import draw  # noqa: E402

ROOT = HERE.parents[1]
MOD = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures"
MA = Path("/home/user/ref/ma/src/main/resources/assets/mysticalagriculture/textures")
MC = Path("/home/user/ref/mcassets/assets/minecraft/textures")
OUT = Path("/tmp/b4")

# name: (tint, flower blank, essence blank, MA tier)
CROPS = {
    "cinderbloom": (0xE8642C, "flower_ingot", "essence_flame", "3"),
    "rimebloom": (0x8CDDF5, "flower_rock", "essence_gem", "2"),
    "mossbloom": (0x7DB33A, "flower_dust", "essence_dust", "3"),
    "duskshade": (0x7A52A8, "flower_face", "essence_quartz", "5"),
}

# pollen colours: edge, dark, mid, light, fleck, highlight
POLLENS = {
    "smoulder_pollen": ["#1e1210", "#3e2420", "#6a3426", "#a8482a", "#ff9a2e", "#ffcf70"],   # Cinderbloom: embers in ash
    "hoarfrost_pollen": ["#2a3444", "#556274", "#8a98aa", "#c4cedb", "#6fd0ff", "#f4f8fc"],  # Rimebloom: frosted silver
    "moss_pollen": ["#26360e", "#4f6a1c", "#7f9e2e", "#b5cc58", "#8a5a2c", "#e6f0a8"],       # Mossbloom
    "dusk_pollen": ["#140c1e", "#2e2040", "#4e3c6a", "#7e6c9c", "#5ee0ea", "#c8bee0"],       # Duskshade
}

# beeswax: a paler, waxier yellow than vanilla's Honeycomb Block, edges in its own darker shade
WAX = {"1": "#8c5a16", "2": "#b87e24", "3": "#d8a23c", "4": "#ebc261", "5": "#f7dd92", "6": "#fff3c8",
       "7": "#e2b450", "8": "#f2d27c"}  # 7 and 8: the faint rings left where the wax was poured

# Smooth Beeswax: a soft bevelled slab of poured wax, a sheen in the lit corner and faint rings where it was poured
SMOOTH = [
    "4444444444444443",
    "4655554444444432",
    "4554444444444432",
    "4544444477744432",
    "4544447744477432",
    "4444474444447432",
    "4444474448444742",
    "4444744488444742",
    "4444744484444742",
    "4444744444447432",
    "4444474444447332",
    "4444447744773332",
    "4444444477733332",
    "4444444444333332",
    "4333333333333332",
    "3222222222222221",
]

# Carved Beeswax: a bee in relief, set in a sunken square
CARVED = [
    "4444444444444443",
    "4655555555555532",
    "4511111111111142",
    "4512222542222242",
    "4512552432542242",
    "4515654545443242",
    "4515445443433242",
    "4512431111322242",
    "4512225443122242",
    "4512221111122242",
    "4512224433122242",
    "4512222431222242",
    "4512222211222242",
    "4524444444444442",
    "4322222222222232",
    "3222222222222221",
]

# Beeswax Tiles: offset rows of square tiles with cut corners, so the joints form a honeycomb without round cells
def _tiles():
    cell = ["m55554mm", "5444432m", "5445432m", "4433332m", "4333332m", "4333322m", "m22222mm", "mmmmmmmm"]
    rows = [(c + c).replace("m", "1") for c in cell]
    return rows + [r[4:] + r[:4] for r in rows]


TILES = _tiles()

# vanilla candle (item and block) shades, light to dark, mapped onto each wax
CANDLE_OLD = [(255, 247, 230), (254, 238, 200), (253, 228, 171), (228, 205, 130), (209, 173, 100), (172, 122, 56),
              (255, 247, 213), (254, 240, 179), (250, 218, 163), (230, 185, 140)]
GLOW = ["#f0fffb", "#bdf9ea", "#8eecd5", "#66d4bd", "#40a893", "#2c7a6c", "#e4fff8", "#bdf9ea", "#8eecd5", "#5cc4ad"]
SOUL = ["#fffaf0", "#f0e8d6", "#e0d6c0", "#c8baa0", "#aa9a80", "#7a6c58", "#fff8ec", "#ece4d2", "#d6ccb6", "#b4a68e"]
GLOW_MARK = (240, 255, 251)  # a couple of bright specks in the glow wax
SOUL_MARK = (111, 233, 242)  # a soul-blue vein in the soul wax



def tint(path: Path, colour: int) -> Image.Image:
    im = Image.open(path).convert("RGBA")
    r0, g0, b0 = (colour >> 16) & 255, (colour >> 8) & 255, colour & 255
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a:
                px[x, y] = (r * r0 // 255, g * g0 // 255, b * b0 // 255, a)
    return im


def recolour_map(src: Path, mapping: dict) -> Image.Image:
    im = Image.open(src).convert("RGBA")
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            p = px[x, y]
            if p[3] and p[:3] in mapping:
                px[x, y] = mapping[p[:3]] + (p[3],)
    return im


def candle(src: Path, new: list, mark, marks) -> Image.Image:
    im = recolour_map(src, {o: b1.mc.hexrgb(n) for o, n in zip(CANDLE_OLD, new)})
    for xy in marks:
        if im.getpixel(xy)[3]:
            im.putpixel(xy, mark + (255,))
    return im


def lantern_map(src: Path) -> dict:
    """Sort vanilla lantern colours into the frame (grey-blue), the cap (brown) and the light (orange to white),
    then map each group by brightness onto moon silver, deep violet and moon lavender."""
    im = Image.open(src).convert("RGBA")
    cols = sorted({im.getpixel((x, y))[:3] for x in range(im.width) for y in range(im.height) if im.getpixel((x, y))[3]},
                  key=lambda c: sum(c))
    frame = [c for c in cols if c[2] >= c[0]]
    warm = [c for c in cols if c[2] < c[0]]
    cap = [c for c in warm if sum(c) < 330]
    light = [c for c in warm if sum(c) >= 330]
    silver = ["#3a3e52", "#545a72", "#727892", "#9298b2", "#b4b8d0", "#d0d4e6"]
    violet = ["#3a2652", "#5a3d7c", "#7a58a2"]
    lavender = ["#8e6cc8", "#b394e6", "#d2bcf6", "#ece2ff", "#ffffff"]

    def spread(group, ramp):
        out = {}
        for i, c in enumerate(group):
            j = round(i * (len(ramp) - 1) / max(1, len(group) - 1))
            out[c] = b1.mc.hexrgb(ramp[j])
        return out
    m = {}
    m.update(spread(frame, silver))
    m.update(spread(cap, violet))
    m.update(spread(light, lavender))
    return m


def build() -> dict[str, Image.Image]:
    out = {}
    for name in CROPS:
        out[f"block/{name}_flower"] = hf.draw(name)
    for name, cols in POLLENS.items():
        out[f"item/{name}"] = b1.recolour(b1.ITEMS / "bloom_pollen.png", b1.POLLEN_OLD, cols)
    out["block/smooth_beeswax"] = draw(SMOOTH, WAX)
    out["block/carved_beeswax"] = draw(CARVED, WAX)
    out["block/beeswax_tiles"] = draw(TILES, WAX)
    out["item/glow_wax_candle"] = candle(MC / "item/candle.png", GLOW, GLOW_MARK, [(6, 5), (9, 9)])
    out["item/soul_wax_candle"] = candle(MC / "item/candle.png", SOUL,
                                         SOUL_MARK, [(7, 6), (7, 7), (8, 8), (8, 9)])
    out["block/glow_wax_candle"] = candle(MC / "block/candle.png", GLOW, GLOW_MARK, [(0, 9)])
    out["block/glow_wax_candle_lit"] = candle(MC / "block/candle_lit.png", GLOW, GLOW_MARK, [(0, 9)])
    out["block/soul_wax_candle"] = candle(MC / "block/candle.png", SOUL, SOUL_MARK, [(1, 8), (0, 9)])
    out["block/soul_wax_candle_lit"] = candle(MC / "block/candle_lit.png", SOUL, SOUL_MARK, [(1, 8), (0, 9)])
    lm = lantern_map(MC / "block/lantern.png")
    out["block/moonpetal_lantern"] = recolour_map(MC / "block/lantern.png", lm)
    out["item/moonpetal_lantern"] = recolour_map(MC / "item/lantern.png", lantern_map(MC / "item/lantern.png"))
    return out


def big(im: Image.Image, s: int) -> Image.Image:
    return im.resize((im.width * s, im.height * s), Image.NEAREST)


def sheet(rows, s, bg=(139, 139, 139, 255), gap=1):
    w = max(sum(i.width * s + gap * s for i in r) for r in rows) + gap * s
    h = sum(max(i.height for i in r) * s + gap * s for r in rows) + gap * s
    out = Image.new("RGBA", (w, h), bg)
    y = gap * s
    for r in rows:
        x = gap * s
        for i in r:
            b = big(i, s)
            out.paste(b, (x, y), b)
            x += b.width + gap * s
        y += max(i.height for i in r) * s + gap * s
    return out


def tile3(im):
    t = Image.new("RGBA", (im.width * 3, im.height * 3))
    for i in range(3):
        for j in range(3):
            t.paste(im, (i * im.width, j * im.height))
    return t


def previews(art):
    OUT.mkdir(exist_ok=True)
    # crops: flower, tinted MA crop flower, essence, seeds, pollen, at 8x
    rows = []
    for name, (col, fl, es, tier) in CROPS.items():
        p = [k for k in POLLENS][list(CROPS).index(name)]
        rows.append([art[f"block/{name}_flower"], tint(MA / f"block/{fl}.png", col),
                     tint(MA / f"item/{es}.png", col), tint(MA / "item/mystical_seeds.png", col), art[f"item/{p}"]])
    sheet(rows, 8).save(OUT / "crops.png")
    # all the hybrid pollens side by side, true-ish size, to check they don't clash
    pol = [Image.open(b1.ITEMS / f"{n}.png").convert("RGBA").crop((0, 0, 16, 16)) for n in
           ("bloom_pollen", "charged_pollen", "warding_pollen", "sovereign_pollen", "ember_pollen", "rime_pollen",
            "verdant_pollen")] + [art[f"item/{n}"] for n in POLLENS]
    sheet([pol], 6).save(OUT / "pollens.png")
    # wax blocks: each alone and tiled 3x3, beside vanilla honeycomb block and cut sandstone
    hc = Image.open(MC / "block/honeycomb_block.png").convert("RGBA")
    cs = Image.open(MC / "block/cut_sandstone.png").convert("RGBA")
    wax = [art["block/smooth_beeswax"], art["block/carved_beeswax"], art["block/beeswax_tiles"]]
    sheet([[tile3(w) for w in wax] + [tile3(hc), tile3(cs)]], 4).save(OUT / "wax.png")
    # candles and lantern: items and block textures beside vanilla's
    vc = Image.open(MC / "item/candle.png").convert("RGBA")
    vl = Image.open(MC / "item/lantern.png").convert("RGBA")
    vsl = Image.open(MC / "item/soul_lantern.png").convert("RGBA")
    sheet([[vc, art["item/glow_wax_candle"], art["item/soul_wax_candle"], vl, vsl, art["item/moonpetal_lantern"]],
           [art["block/glow_wax_candle"], art["block/glow_wax_candle_lit"], art["block/soul_wax_candle"],
            art["block/soul_wax_candle_lit"], art["block/moonpetal_lantern"].crop((0, 0, 16, 16))]], 8).save(
        OUT / "lights.png")


def labelled(art, path_crops, path_wax):
    from PIL import ImageDraw, ImageFont
    font = ImageFont.load_default(size=22)
    s = 6
    bg = (139, 139, 139, 255)
    # crops sheet: one row per hybrid
    heads = ["Flower item", "Crop (MA style)", "Essence", "Seeds", "Pollen"]
    cw, rh, lw = 32 * s + 40, 32 * s + 30, 300
    im = Image.new("RGBA", (lw + cw * 5, 60 + rh * 4), bg)
    d = ImageDraw.Draw(im)
    for i, h in enumerate(heads):
        d.text((lw + i * cw, 20), h, fill="white", font=font)
    names = {"cinderbloom": "Cinderbloom\nFire + Nether\ntier 3",
             "rimebloom": "Rimebloom\nWater + Ice\ntier 2",
             "mossbloom": "Mossbloom\nNature + Wood\ntier 3",
             "duskshade": "Duskshade\nSoulium + Zombie\ntier 5"}
    pnames = list(POLLENS)
    for r, (name, (col, fl, es, tier)) in enumerate(CROPS.items()):
        y = 60 + r * rh
        d.multiline_text((20, y + 50), names[name], fill="white", font=font, spacing=6)
        cells = [art[f"block/{name}_flower"], tint(MA / f"block/{fl}.png", col), tint(MA / f"item/{es}.png", col),
                 tint(MA / "item/mystical_seeds.png", col), art[f"item/{pnames[r]}"]]
        for c, cell in enumerate(cells):
            sc = s if cell.width == 32 else s * 2
            b = big(cell, sc)
            im.paste(b, (lw + c * cw, y), b)
    im.save(path_crops)
    # wax and lights sheet
    hc = Image.open(MC / "block/honeycomb_block.png").convert("RGBA")
    blocks = [("Smooth Beeswax", art["block/smooth_beeswax"]), ("Carved Beeswax", art["block/carved_beeswax"]),
              ("Beeswax Tiles", art["block/beeswax_tiles"]), ("Vanilla Honeycomb Block", hc)]
    items = [("Glow Wax Candle", art["item/glow_wax_candle"]), ("Soul Wax Candle", art["item/soul_wax_candle"]),
             ("Moonpetal Lantern", art["item/moonpetal_lantern"]), ("Vanilla Candle", Image.open(MC / "item/candle.png").convert("RGBA")),
             ("Vanilla Lantern", Image.open(MC / "item/lantern.png").convert("RGBA"))]
    W = 4 * 310 + 40
    im = Image.new("RGBA", (W, 60 + 3 * 16 * 6 + 60 + 160 + 60), bg)
    d = ImageDraw.Draw(im)
    for i, (n, b0) in enumerate(blocks):
        x = 20 + i * 310
        d.text((x, 20), n, fill="white", font=font)
        t = big(tile3(b0), 6)
        im.paste(t, (x, 60), t)
    y = 60 + 3 * 16 * 6 + 40
    for i, (n, b0) in enumerate(items):
        x = 20 + i * 250
        d.text((x, y), n, fill="white", font=font)
        t = big(b0, 8)
        im.paste(t, (x + 40, y + 36), t)
    im.save(path_wax)


if __name__ == "__main__":
    art = build()
    previews(art)
    if "--write" in sys.argv:
        for key, im in art.items():
            im.save(MOD / f"{key}.png")
