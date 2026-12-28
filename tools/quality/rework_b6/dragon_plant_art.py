"""Batch 6: the seven Dragonblooms (owner, 28 Dec: each Dragon Bee's flower, grown from seeds made with a dragon scale;
"this works, and makes sense"). Vanilla's Torchflower, its two crop stages and its seeds, recoloured for each dragon
(owner: when vanilla has the item, recolour its texture): the flame petals take the dragon's colours, the seeds its scale
colours; the stems stay green, except the Umbral Dragonbloom's, which grows slate-dark like the deep dark it lives in.

    python3 tools/quality/rework_b6/dragon_plant_art.py VANILLA_TEX_DIR [--write]
"""
import sys
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[3]
OUT = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures"

PETALS_VANILLA = [(252, 226, 87), (246, 185, 39), (222, 139, 37), (232, 114, 114), (208, 49, 20), (161, 38, 16)]
BASE_VANILLA = [(101, 45, 112), (70, 88, 102)]          # the flower's purple heart and its grey-blue sepals
BUD_VANILLA = {(235, 223, 93): 0, (110, 78, 108): 5}    # stage 1's bud: its tip and its base
STEMS_VANILLA = [(39, 132, 93), (28, 91, 58), (19, 69, 50)]
# the same greens' other shades, on stage 1's bud stalk and on the seeds' vine (only the Umbral Dragonbloom changes them)
STEMS_MORE = {(40, 131, 92): 0, (35, 111, 75): 0, (34, 110, 74): 1, (29, 90, 57): 1, (28, 89, 56): 1, (20, 70, 51): 2,
              (130, 158, 85): 0, (184, 192, 90): 0, (74, 105, 100): 1, (101, 135, 110): 1}
SEEDS_VANILLA = [(211, 186, 84), (173, 164, 82), (133, 139, 78), (119, 109, 70)]

KINDS = {   # petals light to dark, heart and sepals, seed husk light to dark, stems (None: vanilla green)
    "fire": (["#ffc848", "#e8622a", "#c8321e", "#a8241a", "#84150e", "#560b08"], ["#5a1410", "#6e5a52"],
             ["#d9a256", "#b9823d", "#962a24", "#721d1a"], None),
    "ice": (["#f2fbff", "#cfe8fb", "#9ec8ef", "#7cb4e8", "#4f80c8", "#2a4a82"], ["#1b3159", "#8396b2"],
            ["#f4f8ff", "#aebfd6", "#4f80c8", "#2a4a82"], None),
    "lightning": (["#f4ecff", "#d4b8ff", "#b088ee", "#9a6fd0", "#643f99", "#3b2266"], ["#c4763d", "#703c1b"],
                  ["#e0965a", "#c4763d", "#7d52b6", "#4b2e76"], None),
    "dune": (["#fff1c8", "#f0c45a", "#d29a34", "#c0603a", "#a24b2c", "#6a3018"], ["#7a5c30", "#a07c44"],
             ["#e8cf97", "#d8b878", "#c29c5c", "#a07c44"], None),
    "astral": (["#fff6d6", "#e8e0c0", "#b49cf0", "#8a68d8", "#553a9c", "#2e1f5e"], ["#111a40", "#22316e"],
               ["#e8e0c0", "#8a68d8", "#22316e", "#111a40"], None),
    "thorn": (["#e6f2b4", "#c9cf6a", "#a9b14c", "#8a6a3e", "#6a4f2c", "#47341c"], ["#355d20", "#626a24"],
              ["#c9cf6a", "#8a6a3e", "#46752a", "#264618"], None),
    "umbral": (["#e2dcff", "#c8bcf2", "#8c84a8", "#6e6c80", "#43414f", "#201f29"], ["#0d0c12", "#302f3a"],
               ["#8c84a8", "#575566", "#2b2a36", "#16151d"], ["#6e6c80", "#43414f", "#201f29"]),
}


def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


def recolour(img, table):
    out = img.copy(); px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x, y]
            if p[3] and p[:3] in table: px[x, y] = table[p[:3]] + (p[3],)
    return out


def tables(kind):
    petals, base, seeds, stems = KINDS[kind]
    t = {a: rgb(b) for a, b in zip(PETALS_VANILLA, petals)}
    t.update({a: rgb(b) for a, b in zip(BASE_VANILLA, base)})
    t.update({a: rgb(petals[i]) for a, i in BUD_VANILLA.items()})
    if stems:
        t.update({a: rgb(b) for a, b in zip(STEMS_VANILLA, stems)})
        t.update({a: rgb(stems[i]) for a, i in STEMS_MORE.items()})
    s = {a: rgb(b) for a, b in zip(SEEDS_VANILLA, seeds)}
    if stems:
        s.update({a: rgb(b) for a, b in zip(STEMS_VANILLA, stems)})
        s.update({a: rgb(stems[i]) for a, i in STEMS_MORE.items()})
    return t, s


def make(van, kind):
    t, s = tables(kind)
    blk = lambda n: Image.open(van / "block" / f"{n}.png").convert("RGBA")
    return {f"block/{kind}_dragonbloom_stage0": recolour(blk("torchflower_crop_stage0"), t),
            f"block/{kind}_dragonbloom_stage1": recolour(blk("torchflower_crop_stage1"), t),
            f"block/{kind}_dragonbloom": recolour(blk("torchflower"), t),
            f"item/{kind}_dragonbloom_seeds": recolour(Image.open(van / "item/torchflower_seeds.png").convert("RGBA"), s)}


if __name__ == "__main__":
    van = Path(sys.argv[1])
    sheet = Image.new("RGBA", (40 + 5 * 140, 40 + 8 * 150), (139, 139, 139, 255)); d = ImageDraw.Draw(sheet)
    rows = [("vanilla Torchflower", {"a": Image.open(van / "block/torchflower_crop_stage0.png").convert("RGBA"),
                                     "b": Image.open(van / "block/torchflower_crop_stage1.png").convert("RGBA"),
                                     "c": Image.open(van / "block/torchflower.png").convert("RGBA"),
                                     "d": Image.open(van / "item/torchflower_seeds.png").convert("RGBA")})]
    for k in KINDS:
        imgs = make(van, k)
        if "--write" in sys.argv:
            for n, im in imgs.items(): im.save(OUT / f"{n}.png")
        rows.append((f"{k.title()} Dragonbloom", dict(zip("abcd", imgs.values()))))
    for i, (label, imgs) in enumerate(rows):
        y = 20 + i * 150
        d.text((10, y), label, fill=(255, 255, 255, 255))
        for j, im in enumerate(imgs.values()):
            sheet.alpha_composite(im.resize((112, 112), Image.NEAREST), (20 + j * 140, y + 18))
    d.text((20 + 4 * 140, 20), "stage 0, stage 1, grown, seeds", fill=(255, 255, 255, 255))
    sheet.save("/tmp/dragon_bees/dragonblooms.png"); print("/tmp/dragon_bees/dragonblooms.png")
