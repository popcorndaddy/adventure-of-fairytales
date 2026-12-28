"""Batch 7's decor building blocks (Mystical Bees rework), every one a vanilla or our own texture recoloured (owner: "take
that texture and recolour it"; decor "not just honey and wax colored either"):

- Beeswax Bricks: vanilla Stone Bricks in our beeswax yellows (the same six shades as Smooth Beeswax and Beeswax Tiles).
- Soul, Glow, Ancient and Frost Wax: Smooth, Bricks and Tiles, the beeswax textures in each wax's own colours (taken from
  the Soul Wax, Glow Wax and Ancient Wax items; Frost in Rime's icy blues).
- Hive Stone, Hive Deepslate and Hive Blackstone: the Honeycomb Block's cells carved into that stone, in its own shades.
- Oak, Spruce and Dark Oak Comb Panels: a frame of the planks round a panel of honeycomb.
- Honey Glass and Hex Glass, and their panes: vanilla glass tinted honey; Hex Glass leaded in a honeycomb pattern.
- Wax Lantern and Soul Wax Lantern: vanilla's lanterns with their iron turned to honey brass.

    python3 decor_art.py VANILLA_TEXTURES            # preview
    python3 decor_art.py VANILLA_TEXTURES --write    # into the mod
"""
import sys
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw

V = Path(sys.argv[1])
ROOT = Path(__file__).resolve().parents[3]
TEX = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/block"

def H(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))
def L(a): return a[..., 0] * .299 + a[..., 1] * .587 + a[..., 2] * .114

def rank(img, ramp, mask=None):
    """Each distinct brightness in the picture to a step of the ramp, darkest to lightest, so the pattern stays the same."""
    a = np.asarray(img.convert("RGBA"), np.float32).copy()
    sel = a[..., 3] > 0 if mask is None else mask & (a[..., 3] > 0)
    lv = np.round(L(a), 1); vals = sorted(set(lv[sel].tolist()))
    r = np.array([H(c) for c in ramp], np.float32)
    for y, x in zip(*np.nonzero(sel)):
        a[y, x, :3] = r[min(len(ramp) - 1, int(vals.index(lv[y, x]) * len(ramp) / len(vals)))]
    return Image.fromarray(a.astype(np.uint8))

def vt(n): return Image.open(V / f"block/{n}.png").convert("RGBA")
def mine(n): return Image.open(TEX / f"{n}.png").convert("RGBA")
def shades(img):
    a = np.asarray(img.convert("RGBA"), np.float32); sel = a[..., 3] > 0
    cols = sorted({tuple(int(c) for c in p) for p in a[..., :3][sel]}, key=lambda c: c[0] * .299 + c[1] * .587 + c[2] * .114)
    step = max(1, len(cols) // 6)
    return ["#%02x%02x%02x" % c for c in cols[::step]][:6]

BEESWAX = ["#8c5a16", "#b87e24", "#d8a23c", "#ebc261", "#f7dd92", "#fff3c8"]
WAXES = {
    "soul_wax": ["#3b342c", "#5e554a", "#8a7f70", "#b3a895", "#d6ccb8", "#ece4d2"],
    "glow_wax": ["#1d554d", "#2c7a6c", "#40a893", "#66d4bd", "#8eecd5", "#bdf9ea"],
    "ancient_wax": ["#2e1a0c", "#543214", "#80501e", "#aa702c", "#cc9242", "#e8ba68"],
    "frost_wax": ["#3a5a78", "#5a82a4", "#82aac8", "#acd0e6", "#d4ecf6", "#f6fdff"],
}
HONEY = ["#6a3a08", "#9c5a10", "#c8801c", "#e8a632", "#f8cc5e", "#ffe9a0"]
BRASS = ["#3a2410", "#5c3a16", "#8a5c22", "#b88a36", "#e0b85a", "#fbe39a"]

def comb_panel(planks):
    p = vt(planks); h = vt("honeycomb_block"); out = p.copy()
    a = np.asarray(out, np.float32).copy(); hc = np.asarray(h, np.float32)
    a[2:14, 2:14] = hc[2:14, 2:14]
    dark = np.asarray(rank(p, shades(p)[:2]), np.float32)   # a shadow line where the comb meets the frame
    for i in range(2, 14):
        a[2, i, :3] = a[2, i, :3] * 0.7; a[i, 2, :3] = a[i, 2, :3] * 0.7
    return Image.fromarray(a.astype(np.uint8))

def honey_glass(src):
    a = np.asarray(vt(src), np.float32).copy()
    frame = a[..., 3] > 200
    a[..., :3][frame] = np.array([H(c) for c in HONEY], np.float32)[np.clip(((L(a)[frame] - 120) / 140 * 6).astype(int), 0, 5)]
    clear = a[..., 3] <= 200
    a[..., :3][clear] = H("#f2b440"); a[..., 3][clear] = 96
    return Image.fromarray(a.astype(np.uint8))

def hex_glass(pane=False):
    h = np.asarray(vt("honeycomb_block"), np.float32); a = np.zeros_like(h)
    lead = L(h) >= np.percentile(L(h), 72)   # the comb's bright rims become leading, the cells honey-tinted glass
    a[..., :3][lead] = H("#8a5a1a"); a[..., 3][lead] = 255
    a[..., :3][~lead] = H("#f6c95a"); a[..., 3][~lead] = 80
    if pane:   # a pane's edge strip, as vanilla's glass_pane_top
        e = np.zeros_like(a); e[:, 7:9] = a[:, 7:9]; a = e
    return Image.fromarray(a.astype(np.uint8))

def lantern(src):
    im = vt(src); a = np.asarray(im, np.float32)
    r, g, b = a[..., 0], a[..., 1], a[..., 2]
    iron = (np.abs(r - g) < 22) & (np.abs(g - b) < 26) & (a[..., 3] > 0) & (L(a) < 150)   # the dark iron frame, not the flame
    return rank(im, BRASS, iron)

def build():
    out = {}
    out["beeswax_bricks"] = rank(vt("stone_bricks"), BEESWAX)
    for k, ramp in WAXES.items():
        n = k.replace("_wax", "")
        out[f"smooth_{n}_wax"] = rank(mine("smooth_beeswax"), ramp)
        out[f"{n}_wax_bricks"] = rank(out["beeswax_bricks"], ramp)
        out[f"{n}_wax_tiles"] = rank(mine("beeswax_tiles"), ramp)
    for stone in ("stone", "deepslate", "blackstone"):
        out[f"hive_{stone}"] = rank(vt("honeycomb_block"), shades(vt(stone)))
    for wood in ("oak", "spruce", "dark_oak"):
        out[f"{wood}_comb_panel"] = comb_panel(f"{wood}_planks")
    out["honey_glass"] = honey_glass("glass"); out["honey_glass_pane_top"] = honey_glass("glass_pane_top")
    out["hex_glass"] = hex_glass(); out["hex_glass_pane_top"] = hex_glass(True)
    out["wax_lantern"] = lantern("lantern"); out["soul_wax_lantern"] = lantern("soul_lantern")
    for n, src in (("wax_lantern", "lantern"), ("soul_wax_lantern", "soul_lantern")):   # their item icons, vanilla's recoloured the same way
        im = Image.open(V / f"item/{src}.png").convert("RGBA"); a = np.asarray(im, np.float32)
        iron = (np.abs(a[..., 0] - a[..., 1]) < 22) & (np.abs(a[..., 1] - a[..., 2]) < 26) & (a[..., 3] > 0) & (L(a) < 150)
        out["item/" + n] = rank(im, BRASS, iron)
    return out

if __name__ == "__main__":
    art = build()
    if "--write" in sys.argv:
        for n, im in art.items(): im.save((TEX.parent / n if n.startswith("item/") else TEX / n).with_suffix(".png") if n.startswith("item/") else TEX / f"{n}.png")
        import shutil
        for n, src in (("wax_lantern", "lantern"), ("soul_wax_lantern", "soul_lantern")): shutil.copy(V / f"block/{src}.png.mcmeta", TEX / f"{n}.png.mcmeta")
        print("written", len(art))
    names = list(art); S = 4; cols = 8
    sheet = Image.new("RGBA", (cols * (16 * S * 2 + 16) + 16, (len(names) + cols - 1) // cols * (16 * S * 2 + 34) + 10), (70, 70, 70, 255))
    d = ImageDraw.Draw(sheet)
    for i, n in enumerate(names):
        im = art[n].crop((0, 0, 16, 16))
        tile = Image.new("RGBA", (32, 32)); [tile.alpha_composite(im, (x, y)) for x in (0, 16) for y in (0, 16)]   # 2x2 to show how it tiles
        x, y = 16 + (i % cols) * (16 * S * 2 + 16), 28 + (i // cols) * (16 * S * 2 + 34)
        sheet.alpha_composite(tile.resize((32 * S, 32 * S), Image.NEAREST), (x, y)); d.text((x, y - 16), n[:22], fill=(255, 255, 255, 255))
    sheet.save("/tmp/dr/decor.png"); print("/tmp/dr/decor.png")
