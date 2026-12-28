"""Batch 7's food art (Mystical Bees rework): each dish is a Farmer's Delight item (or vanilla's) recoloured colour by
colour, so it sits beside the base mods' own food (owner: "take that texture and recolour it"). Bowls, plates, cups and
greens keep their own colours; only what the dish is made of changes.

    python3 dish_art.py FD_ITEM_TEXTURES VANILLA_TEXTURES AQUACULTURE_WORM            # preview
    python3 dish_art.py ... --write                                                    # into the mod
"""
import sys
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw

FD, VAN, WORM = Path(sys.argv[1]), Path(sys.argv[2]), Path(sys.argv[3])
ROOT = Path(__file__).resolve().parents[3]
TEX = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures"

def H(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))

def swap(img, table):
    im = img.convert("RGBA").copy(); px = im.load()
    t = {H(a): H(b) for a, b in table.items()}
    for y in range(im.height):
        for x in range(im.width):
            p = px[x, y]
            if p[3] and p[:3] in t: px[x, y] = t[p[:3]] + (p[3],)
    return im

def ramp(img, colours):
    """Every pixel to the ramp by brightness, darkest first (for things with one material, like bread)."""
    a = np.asarray(img.convert("RGBA"), np.float32).copy(); sel = a[..., 3] > 0
    L = a[..., 0] * .299 + a[..., 1] * .587 + a[..., 2] * .114
    vals = sorted(set(np.round(L[sel], 2)))
    r = np.array([H(c) for c in colours], np.float32)
    for y, x in zip(*np.nonzero(sel)):
        i = vals.index(round(float(L[y, x]), 2)); a[y, x, :3] = r[int(i * len(colours) / len(vals))]
    return Image.fromarray(a.astype(np.uint8))

fd = lambda n: Image.open(FD / f"{n}.png")
DISHES = {
    # Honeycomb Toast: Farmer's Delight's egg sandwich, its egg turned to honeycomb with a drip of honey on toasted bread
    "honeycomb_toast": lambda: swap(fd("egg_sandwich"), {"#f8f1e9": "#ffe08a", "#d4bea4": "#f5b02e", "#b3936c": "#d9962a", "#966f51": "#a8661a",
                                                          "#f1d243": "#fff0a0", "#e9b115": "#f8c440", "#dc8413": "#e09a1e"}),
    # Bloom Pollen Salad: its mixed salad, the tomatoes now Bloom Pollen's petals
    "bloom_pollen_salad": lambda: swap(fd("mixed_salad"), {"#cf4d3b": "#c873d8", "#ff8073": "#f0b0f4", "#c0341f": "#9e4fb8", "#941e33": "#6e2f8a"}),
    # Rime Pollen Pudding (the plan's Frost Pollen Pudding, from the Rime Bee's pollen): its glow berry custard, a cold white pudding with crystals on top
    "rime_pollen_pudding": lambda: swap(fd("glow_berry_custard"), {"#fff5e3": "#ffffff", "#fadfad": "#e4f6f8", "#f3b679": "#bfe6ec",
                                                                    "#f19645": "#8fcfdc", "#d57219": "#5aa8bc", "#f7e26b": "#ffffff",
                                                                    "#bf6717": "#9ec8ef", "#92441a": "#5a86b8"}),
    # Ember Honey Chili: its beef stew, dark red chili with ember honey through it
    "ember_honey_chili": lambda: swap(fd("beef_stew"), {"#4e2719": "#5a1410", "#7c4835": "#8e2414", "#713f2d": "#7a1c10", "#985c43": "#a83a1c",
                                                        "#ff8e09": "#ffb347", "#d36a0d": "#e06a1e", "#ac3900": "#c8321e", "#9a5500": "#9c2a0c",
                                                        "#c8973a": "#f0c45a", "#d9aa51": "#ffd46a"}),
    # Storm Glazed Wings: its roast chicken with a storm-blue shine on the glaze
    "storm_glazed_wings": lambda: swap(fd("roast_chicken"), {"#ffe1cd": "#e4f6ff", "#e6bea4": "#9ad4f5", "#d28e62": "#c88a4a"}),
    # Moon Pollen Tea: its hot cocoa, a pale lavender tea
    "moon_pollen_tea": lambda: swap(fd("hot_cocoa"), {"#af6c4c": "#d8d0f0", "#8f563b": "#b0a4dc", "#663931": "#7e70b8", "#45283c": "#4a3f7e"}),
    # Echo Pollen Porridge: its mushroom rice, oats with flecks of Echo Pollen's sculk teal
    "echo_pollen_porridge": lambda: swap(fd("mushroom_rice"), {"#e21212": "#2aa7ad", "#a9121a": "#0f5d68", "#84160d": "#0a414a",
                                                               "#9e765d": "#c8b48a", "#84624c": "#a89468", "#664b38": "#806e4a",
                                                               "#d2a080": "#e0c898", "#bb8967": "#c8a478"}),
    # Ancient Honey Bread: vanilla's bread, baked a deeper gold with honey from an Ancient Comb
    "ancient_honey_bread": lambda: ramp(Image.open(VAN / "item/bread.png"), ["#4a2a08", "#7a4a10", "#a86c1a", "#d0942a", "#eab84a", "#f8d878", "#fff0b0"]),
    # Dragon Honey Glazed Roast: its honey glazed ham, the meat a darker dragon red under the same honey glaze
    "dragon_honey_glazed_roast": lambda: swap(fd("honey_glazed_ham"), {"#ffc6c6": "#f0a080", "#fab1a1": "#e08060", "#f1938e": "#c85a3c",
                                                                       "#e5756e": "#a8402a", "#b34c47": "#7a2418", "#df467e": "#9c3020",
                                                                       "#a50700": "#6a1408", "#691f21": "#4a0e08", "#820b05": "#5a1008"}),
    # Mead: its apple cider, golden honey mead with a bit of comb on the rim
    "mead": lambda: swap(fd("apple_cider"), {"#e0af79": "#ffe08a", "#c68a47": "#f5b02e", "#b86633": "#d9962a", "#9c4414": "#a8661a",
                                             "#c5853e": "#f5c04a", "#a50700": "#e9b115"}),
    # Waxworm: Aquaculture's worm in a waxworm's pale wax cream
    "waxworm": lambda: swap(Image.open(WORM), {"#763a53": "#8a6a3a", "#804358": "#a8844a", "#905168": "#c8a868", "#db90b3": "#e8d4a0",
                                               "#f8afce": "#f6e6bc", "#ffbbd5": "#fff4d8"}),
}
# Glow Honey Cake: vanilla's cake with honey-gold frosting and glow berries in place of the cherries
CAKE_TABLE = None

def cake(img):
    a = np.asarray(img.convert("RGBA"), np.float32).copy()
    r, g, b = a[..., 0], a[..., 1], a[..., 2]
    grey = (np.abs(r - g) < 18) & (np.abs(g - b) < 18) & (a[..., 3] > 0)
    L = r * .299 + g * .587 + b * .114
    frost = ["#c8862a", "#e0a43a", "#f2c45a", "#fbdc86", "#fff0b8"]
    if grey.any():
        lo, hi = L[grey].min(), L[grey].max()
        idx = np.clip(((L - lo) / max(1, hi - lo) * len(frost)).astype(int), 0, len(frost) - 1)
        rr = np.array([H(c) for c in frost], np.float32)
        a[..., :3][grey] = rr[idx[grey]]
    red = (r > g + 60) & (r > 140) & (a[..., 3] > 0)   # the cherries: glow berries' orange
    a[..., 0][red] = 255; a[..., 1][red] = np.clip(g[red] + 120, 0, 230); a[..., 2][red] = 60
    return Image.fromarray(a.astype(np.uint8))

def all_art():
    out = {f"item/{k}": f() for k, f in DISHES.items()}
    out["item/glow_honey_cake"] = cake(Image.open(VAN / "item/cake.png"))
    for part in ("top", "side", "inner", "bottom"):
        out[f"block/glow_honey_cake_{part}"] = cake(Image.open(VAN / f"block/cake_{part}.png"))
    return out

if __name__ == "__main__":
    art = all_art()
    if "--write" in sys.argv:
        for n, im in art.items(): im.save(TEX / f"{n}.png")
        print("written", len(art))
    names = list(art); S = 6
    sheet = Image.new("RGBA", (8 * (16 * S + 20) + 20, 2 * (16 * S + 40) + 10), (60, 60, 60, 255)); d = ImageDraw.Draw(sheet)
    for i, n in enumerate(names):
        x, y = 20 + (i % 8) * (16 * S + 20), 30 + (i // 8) * (16 * S + 40)
        sheet.alpha_composite(art[n].resize((16 * S, 16 * S), Image.NEAREST), (x, y)); d.text((x, y - 18), n.split("/")[1][:18], fill=(255, 255, 255, 255))
    sheet.save("/tmp/dr/dishes.png"); print("/tmp/dr/dishes.png")
